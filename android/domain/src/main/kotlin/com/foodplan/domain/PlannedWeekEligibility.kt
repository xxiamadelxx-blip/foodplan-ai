package com.foodplan.domain

/**
 * Rechecks retained meals against the current profile before a local
 * replacement is committed. Per-meal effort overrides remain valid while
 * safety, diet, equipment, time, exclusions and skill use the shared ranker.
 */
object PlannedWeekEligibility {
    fun incompatibleRecipeIds(
        profile: FoodProfile,
        meals: List<PlannedMeal>,
        votes: Map<String, TasteRating> = emptyMap()
    ): Set<String> = meals.filter { meal ->
        val mealProfile = profile.copy(
            cookingEffort = meal.selectedEffort ?: profile.cookingEffort
        )
        RecipeRanker.rank(
            mealProfile,
            listOf(OfflineRecipes.toCandidate(meal.recipe)),
            votes
        ).ranked.isEmpty()
    }.mapTo(linkedSetOf()) { it.recipe.id }
}
