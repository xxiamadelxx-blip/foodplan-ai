package com.foodplan.domain

/** Explicit replacement reasons and idempotent, user-confirmed cooking events. */
enum class FeedbackReason(
    val title: String,
    internal val rankPenalty: Int,
    val selectableOnReplacement: Boolean = true
) {
    TASTE("Не понравился вкус", 36),
    COST("Слишком дорого", 28),
    TIME("Долго готовить", 22),
    EFFORT("Сложно готовить", 22),
    EQUIPMENT("Нет нужной техники", 28),
    AVAILABILITY("Не нашёл продукты", 28),
    COOKED("Подтверждено приготовление", 0, selectableOnReplacement = false)
}

data class RecipeFeedback(
    val recipeId: String,
    val reason: FeedbackReason,
    val createdAtEpochMs: Long
)

/**
 * Small, reversible signals inferred from repeated, explicit reports. These
 * affect ranking only; they never become hard dietary exclusions.
 */
data class RecipeFeedbackAdaptation(
    val sharedTasteIngredientIds: Set<String> = emptySet(),
    val prefersShorterCooking: Boolean = false,
    val prefersLowerEffort: Boolean = false,
    val repeatedlyCookedRecipeIds: Set<String> = emptySet()
)

object RecipeFeedbackScoring {
    /** Recent explicit reports de-prioritize the named dish, never its ingredients. */
    fun penalty(recipeId: String, feedback: List<RecipeFeedback>): Int =
        feedback.asSequence()
            .filter { it.recipeId == recipeId && it.reason != FeedbackReason.COOKED }
            .sortedByDescending { it.createdAtEpochMs }
            .take(3)
            .sumOf { it.reason.rankPenalty }
            .coerceAtMost(90)

    /**
     * Require reports about at least two distinct recipes before broadening a
     * reason. Taste only infers ingredients shared by multiple dishes; repeated
     * taps on one dish remain a recipe-specific signal.
     */
    fun adapt(
        feedback: List<RecipeFeedback>,
        ingredientIdsByRecipe: Map<String, Set<String>>
    ): RecipeFeedbackAdaptation {
        fun distinctRecipeCount(reason: FeedbackReason): Int = feedback.asSequence()
            .filter { it.reason == reason }
            .map { it.recipeId }
            .distinct()
            .count()

        val tastedRecipeIds = feedback.asSequence()
            .filter { it.reason == FeedbackReason.TASTE }
            .map { it.recipeId }
            .distinct()
            .toList()
        val sharedTasteIngredients = if (tastedRecipeIds.size < 2) emptySet() else
            tastedRecipeIds.mapNotNull { ingredientIdsByRecipe[it] }
                .flatten()
                .groupingBy { it.lowercase() }
                .eachCount()
                .filterValues { it >= 2 }
                .keys

        val repeatedlyCookedRecipeIds = feedback.asSequence()
            .filter { it.reason == FeedbackReason.COOKED }
            .groupingBy { it.recipeId }
            .eachCount()
            .filterValues { it >= 2 }
            .keys

        return RecipeFeedbackAdaptation(
            sharedTasteIngredientIds = sharedTasteIngredients,
            prefersShorterCooking = distinctRecipeCount(FeedbackReason.TIME) >= 2,
            prefersLowerEffort = distinctRecipeCount(FeedbackReason.EFFORT) >= 2,
            repeatedlyCookedRecipeIds = repeatedlyCookedRecipeIds
        )
    }

    /** Two independently confirmed preparations provide a small, soft familiarity bonus. */
    fun cookingHistoryBonus(
        recipeId: String,
        adaptation: RecipeFeedbackAdaptation
    ): Int = if (recipeId in adaptation.repeatedlyCookedRecipeIds) 8 else 0

    /** Bounded soft ranking adjustment; explicit profile preferences sort first. */
    fun adaptivePenalty(
        recipe: RecipeCandidate,
        adaptation: RecipeFeedbackAdaptation
    ): Int {
        val tastePenalty = recipe.safety.ingredientIds
            .map { it.lowercase() }
            .intersect(adaptation.sharedTasteIngredientIds)
            .size * 8
        val timePenalty = if (adaptation.prefersShorterCooking) when {
            recipe.preparation.totalMinutes > 40 -> 18
            recipe.preparation.totalMinutes > 25 -> 10
            recipe.preparation.totalMinutes > 15 -> 4
            else -> 0
        } else 0
        val effortPenalty = if (adaptation.prefersLowerEffort)
            RecipePreparationRules.classify(recipe.preparation).rank * 6
        else 0
        return (tastePenalty + timePenalty + effortPenalty).coerceAtMost(36)
    }

    /** Explanations shown only when a repeated signal actually affected this dish's score. */
    fun adaptationExplanation(
        recipe: OfflineRecipe,
        feedback: List<RecipeFeedback>,
        ingredientIdsByRecipe: Map<String, Set<String>>
    ): String? {
        val adaptation = adapt(feedback, ingredientIdsByRecipe)
        val candidate = OfflineRecipes.toCandidate(recipe)
        if (cookingHistoryBonus(recipe.id, adaptation) > 0)
            return "Вы несколько раз подтверждали приготовление этого блюда."
        if (adaptivePenalty(candidate, adaptation) == 0) return null
        return when {
            adaptation.sharedTasteIngredientIds.any { id -> recipe.ingredients.any { it.id == id } } ->
                "В прошлых заменах вы несколько раз отмечали вкус похожих блюд; этот вариант получил меньший приоритет."
            adaptation.prefersShorterCooking && recipe.preparation.totalMinutes > 15 ->
                "После повторных отметок «долго готовить» этот рецепт получил меньший приоритет."
            adaptation.prefersLowerEffort &&
                RecipePreparationRules.classify(recipe.preparation).rank > 0 ->
                "После повторных отметок сложности этот рецепт получил меньший приоритет."
            else -> null
        }
    }

    /** User-readable, deterministic reasons; no model or hidden safety inference. */
    fun explain(
        profile: FoodProfile,
        recipe: OfflineRecipe,
        votes: Map<String, TasteRating>,
        pantryIngredientIds: Set<String> = emptySet(),
        favoriteRecipeIds: Set<String> = emptySet(),
        feedback: List<RecipeFeedback> = emptyList()
    ): String {
        if (recipe.id in favoriteRecipeIds) return "Вы добавили это блюдо в избранное."
        val ingredients = recipe.ingredients.map { it.id }.toSet()
        if (ingredients.intersect(profile.foodPortrait.preferences.likedIngredientIds).isNotEmpty())
            return "В составе есть продукты, которые вы отметили как любимые."
        val explicitTags = (profile.foodPortrait.preferences.cuisineTags +
            profile.foodPortrait.preferences.tasteTags +
            profile.foodPortrait.preferences.cookingMethodTags).map { it.lowercase() }.toSet()
        if (recipe.tags.any { it.lowercase() in explicitTags })
            return "Совпадает с выбранным вкусом, кухней или способом приготовления."
        val surveyWeights = TasteSurvey.tasteWeights(votes)
        if (recipe.tags.any { (surveyWeights[it] ?: 0) > 0 })
            return "Похоже на блюда, которые вам понравились в опросе."
        val novelty = profile.foodPortrait.routine.noveltyPreference
        if (TasteSurvey.noveltyPreferenceScore(recipe.tags, votes, novelty) > 0) {
            return when (novelty) {
                NoveltyPreference.EXPLORE ->
                    "Похоже на блюдо, которое вы отметили как непробованное."
                NoveltyPreference.FAMILIAR ->
                    "Похоже на знакомые блюда, которые вам понравились."
                NoveltyPreference.BALANCED -> ""
            }
        }
        val previouslyCooked = feedback.any {
            it.recipeId == recipe.id && it.reason == FeedbackReason.COOKED
        }
        if (novelty.score(previouslyCooked) > 0) {
            return if (previouslyCooked)
                "Вы выбрали знакомые блюда; вы отметили, что уже готовили это."
            else
                "Вы выбрали чаще пробовать новое; этот рецепт не отмечен как приготовленный."
        }
        val allIngredientsByRecipe = OfflineRecipes.recipes.associate { candidate ->
            candidate.id to candidate.ingredients.map { it.id }.toSet()
        }
        adaptationExplanation(recipe, feedback, allIngredientsByRecipe)?.let { return it }
        if (ingredients.intersect(pantryIngredientIds).isNotEmpty())
            return "Часть нужных продуктов уже есть дома."
        return "Подошло по вашим ограничениям, времени и доступной кухне."
    }
}
