package com.foodplan.domain

/**
 * Screening and ranking candidates before future week-planning.
 * No candidate is marked medically safe: free-text allergy normalization and label traceability
 * require separate production validation, as do caloric and price constraints.
 */
data class RecipeCandidate(
    val id: String,
    val title: String,
    val safety: RecipeSafety,
    val compatibleDiets: Set<String>,
    val preparation: RecipePreparation,
    val tags: Set<String>,
    val evidenceStatus: RecipeEvidenceStatus = RecipeEvidenceStatus.GENERATED_TEMPLATE
)
enum class CandidateRejection {
    ALLERGEN, EXCLUDED_INGREDIENT, UNKNOWN_COMPOSITION, UNKNOWN_RESTRICTION,
    DIET, EQUIPMENT_OR_TIME_OR_EFFORT
}
data class RankedCandidate(
    val recipe: RecipeCandidate,
    val score: Int,
    /** Direct user preferences sort ahead of pantry and retailer graph matches. */
    val explicitPreferenceScore: Int = 0,
    /** Explicit rejection penalty for this recipe only. */
    val feedbackPenalty: Int = 0,
    /** Bounded learned soft preference; never acts as an exclusion. */
    val adaptiveFeedbackPenalty: Int = 0,
    /** Small familiarity bonus after two separately confirmed preparations. */
    val cookingHistoryBonus: Int = 0,
    /** Soft score for the user's stated readiness to try unfamiliar dishes. */
    val noveltyPreferenceScore: Int = 0
)
data class RankedCandidates(
    val ranked: List<RankedCandidate>,
    val rejected: Map<String, CandidateRejection>
)

object RecipeRanker {
    private fun terms(value: String): Set<String> =
        value.split(',', ';', '\n').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()

    fun rank(
        profile: FoodProfile,
        recipes: List<RecipeCandidate>,
        votes: Map<String, TasteRating>,
        repeatCounts: Map<String, Int> = emptyMap(),
        ingredientNetworkBonus: Map<String, Int> = emptyMap(),
        favoriteRecipeIds: Set<String> = emptySet(),
        feedback: List<RecipeFeedback> = emptyList()
    ): RankedCandidates {
        val intoleranceInput = profile.foodPortrait.restrictions.intoleranceTerms.joinToString(",")
        val allergies = AllergenTerms.parse(profile.allergens)
        val intolerances = AllergenTerms.parse(intoleranceInput)
        val unresolvedRestriction = allergies.unknown.isNotEmpty() || intolerances.unknown.isNotEmpty()
        val allergyTokens = terms(profile.allergens) + terms(intoleranceInput) +
            allergies.terms + intolerances.terms
        val parsedExclusions = IngredientRestrictions.parse(profile.disliked)
        val excluded = terms(profile.disliked) + parsedExclusions.ingredientIds +
            profile.foodPortrait.restrictions.excludedIngredientIds
        val weights = TasteSurvey.tasteWeights(votes)
        val preferredIngredients = profile.foodPortrait.preferences.likedIngredientIds
        val dislikedIngredients = profile.foodPortrait.preferences.dislikedIngredientIds
        val preferredTags = profile.foodPortrait.preferences.cuisineTags +
            profile.foodPortrait.preferences.tasteTags +
            profile.foodPortrait.preferences.cookingMethodTags
        val normalizedTags = preferredTags.map { it.lowercase() }.toSet()
        val explicitFavorites = favoriteRecipeIds
        val feedbackIngredientCatalog = buildMap {
            OfflineRecipes.recipes.forEach { recipe ->
                put(recipe.id, recipe.ingredients.map { it.id }.toSet())
            }
            recipes.forEach { recipe ->
                put(recipe.id, recipe.safety.ingredientIds)
            }
        }
        val feedbackAdaptation = RecipeFeedbackScoring.adapt(feedback, feedbackIngredientCatalog)
        val accepted = mutableListOf<RankedCandidate>()
        val rejections = linkedMapOf<String, CandidateRejection>()

        recipes.forEach { recipe ->
            // Fail closed for missing ingredient/allergen completeness.
            val allergens = recipe.safety.allergenIds.map { it.trim().lowercase() }.toSet()
            val ingredients = recipe.safety.ingredientIds.map { it.trim().lowercase() }.toSet()
            val knownIngredientAllergens = ingredients.flatMap { id ->
                OfflineRecipes.ingredients[id]?.allergens.orEmpty()
            }.map { it.lowercase() }.toSet()
            val skillCap = profile.foodPortrait.preferences.skillLevel.maxEffortRank
            val rejection = when {
                !recipe.safety.completeIngredientAndAllergenData ->
                    CandidateRejection.UNKNOWN_COMPOSITION
                unresolvedRestriction || parsedExclusions.unknown.isNotEmpty() ->
                    CandidateRejection.UNKNOWN_RESTRICTION
                // Ingredient names may appear without explicit allergen tags.
                allergyTokens.any { it in allergens || it in ingredients ||
                    it in knownIngredientAllergens } -> CandidateRejection.ALLERGEN
                excluded.any { it in ingredients } -> CandidateRejection.EXCLUDED_INGREDIENT
                profile.diet != "Всеядный" && profile.diet !in recipe.compatibleDiets ->
                    CandidateRejection.DIET
                !RecipePreparationRules.eligible(recipe.preparation, profile) ||
                    RecipePreparationRules.classify(recipe.preparation).rank > skillCap ->
                    CandidateRejection.EQUIPMENT_OR_TIME_OR_EFFORT
                else -> null
            }
            if (rejection != null) {
                rejections[recipe.id] = rejection
            } else {
                val preferenceScore = recipe.tags.sumOf { weights[it] ?: 0 }
                val difficulty = RecipePreparationRules.classify(recipe.preparation)
                val effortBonus = if (difficulty == profile.cookingEffort) 3 else 0
                val penalty = (repeatCounts[recipe.id] ?: 0).coerceAtLeast(0).coerceAtMost(10) *
                    profile.foodPortrait.routine.repetitionPreference.repeatPenaltyPoints
                // The authored drafts have distinct instructions; keep the generic templates
                // as fallbacks. Unverified is NOT equivalent to nutritionally safe.
                val draftBonus = if (recipe.evidenceStatus == RecipeEvidenceStatus.CURATED_DRAFT) 12 else 0
                // Pantry and retailer matches stay useful among recipes with
                // equal direct user preference; they never replace that signal.
                val productGraphBonus = (ingredientNetworkBonus[recipe.id] ?: 0)
                    .coerceIn(0,60)
                val favoriteBonus = if (recipe.id in explicitFavorites) 48 else 0
                val likedIngredientBonus = (preferredIngredients intersect ingredients).size * 14
                val dislikedIngredientPenalty = (dislikedIngredients intersect ingredients).size * 14
                val explicitTagBonus = (normalizedTags intersect recipe.tags
                    .map { it.lowercase() }.toSet()).size * 12
                val feedbackPenalty = RecipeFeedbackScoring.penalty(recipe.id, feedback)
                val adaptiveFeedbackPenalty = RecipeFeedbackScoring.adaptivePenalty(
                    recipe, feedbackAdaptation)
                val cookingHistoryBonus = RecipeFeedbackScoring.cookingHistoryBonus(
                    recipe.id, feedbackAdaptation)
                val hasCookingConfirmation = feedback.any {
                    it.recipeId == recipe.id && it.reason == FeedbackReason.COOKED
                }
                val noveltyPreference = profile.foodPortrait.routine.noveltyPreference
                val noveltyPreferenceScore = noveltyPreference.score(
                    isFamiliar = hasCookingConfirmation) +
                    TasteSurvey.noveltyPreferenceScore(recipe.tags, votes, noveltyPreference)
                val explicitPreferenceScore = preferenceScore * 4 + effortBonus + favoriteBonus +
                    likedIngredientBonus + explicitTagBonus - dislikedIngredientPenalty - penalty +
                    noveltyPreferenceScore
                accepted.add(RankedCandidate(recipe,
                    explicitPreferenceScore + draftBonus + productGraphBonus - feedbackPenalty -
                        adaptiveFeedbackPenalty + cookingHistoryBonus,
                    explicitPreferenceScore, feedbackPenalty, adaptiveFeedbackPenalty,
                    cookingHistoryBonus, noveltyPreferenceScore))
            }
        }
        // Stable deterministic ranking; identical scores do not cause random order shifts.
        return RankedCandidates(accepted.sortedWith(
            compareByDescending<RankedCandidate> { it.explicitPreferenceScore }
                .thenByDescending { it.score }
                .thenBy { it.recipe.id }
        ), rejections)
    }
}
