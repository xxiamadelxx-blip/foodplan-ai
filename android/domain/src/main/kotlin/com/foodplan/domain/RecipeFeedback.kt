package com.foodplan.domain

/**
 * An explicit reason supplied when the user replaces a recipe. It applies only
 * to that recipe; the engine never turns a missed meal into an ingredient dislike.
 */
enum class FeedbackReason(val title: String, internal val rankPenalty: Int) {
    TASTE("Не понравился вкус", 36),
    COST("Слишком дорого", 28),
    TIME("Долго готовить", 22),
    EFFORT("Сложно готовить", 22),
    EQUIPMENT("Нет нужной техники", 28),
    AVAILABILITY("Не нашёл продукты", 28)
}

data class RecipeFeedback(
    val recipeId: String,
    val reason: FeedbackReason,
    val createdAtEpochMs: Long
)

object RecipeFeedbackScoring {
    /** Recent explicit reports de-prioritize the named dish, never its ingredients. */
    fun penalty(recipeId: String, feedback: List<RecipeFeedback>): Int =
        feedback.asSequence()
            .filter { it.recipeId == recipeId }
            .sortedByDescending { it.createdAtEpochMs }
            .take(3)
            .sumOf { it.reason.rankPenalty }
            .coerceAtMost(90)
}

    /** User-readable, deterministic reasons; no model or hidden safety inference. */
    fun explain(
        profile: FoodProfile,
        recipe: OfflineRecipe,
        votes: Map<String, TasteRating>,
        pantryIngredientIds: Set<String> = emptySet(),
        favoriteRecipeIds: Set<String> = emptySet()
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
        if (ingredients.intersect(pantryIngredientIds).isNotEmpty())
            return "Часть нужных продуктов уже есть дома."
        return "Подошло по вашим ограничениям, времени и доступной кухне."
    }
}
