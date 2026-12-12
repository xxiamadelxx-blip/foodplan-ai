package com.foodplan.domain

import java.security.MessageDigest
import kotlin.math.abs

/**
 * One on-device saved *selection* of meals. No prices, URLs, nutrient totals,
 * retailer status or derived shopping list are stored as persistent truth.
 * All these values must be recalculated using current recipe data and profile.
 */
data class SavedMealSelection(
    val recipeId: String,
    val servings: Double,
    val batchStartDay: Int?,
    val batchDays: Int,
    val selectedEffort: CookingEffort? = null,
    val isPinned: Boolean = false
)

data class SavedWeekSelection(
    val version: Int,
    val profileFingerprint: String,
    val mealsByDay: List<List<SavedMealSelection>>
)

object SavedWeekPlanner {
    const val VERSION = 1
    private const val pinnedConflictWarning =
        "Закреплённое блюдо снято: после изменения профиля оно больше не подходит по ограничениям, времени или кухонному оборудованию."
    private const val pinnedBatchWarning =
        "Закреплённые блюда сохранены, но режим готовки на несколько дней сброшен после изменения профиля."

    /**
     * Changing only shop/city/weekly budget or pantry quantities should NOT
     * erase chosen dishes. Inventory changes affect purchase quantities, not
     * the user's meal decisions. Safety, goals, equipment, household size and
     * taste votes still invalidate a stale plan.
     */
    fun profileFingerprint(
        profile: FoodProfile,
        votes: Map<String, TasteRating>,
        pantryGrams: Map<String, Int>
    ): String {
        require(pantryGrams.values.all { it >= 0 })
        // Preferences DataStore may deserialize Sets in a different order after
        // a cold restart. Canonical ordering keeps the same plan fingerprint.
        val portrait = profile.foodPortrait.copy(
            restrictions = profile.foodPortrait.restrictions.copy(
                intoleranceTerms = profile.foodPortrait.restrictions.intoleranceTerms.toSortedSet(),
                excludedIngredientIds = profile.foodPortrait.restrictions.excludedIngredientIds
                    .toSortedSet()
            ),
            preferences = profile.foodPortrait.preferences.copy(
                likedIngredientIds = profile.foodPortrait.preferences.likedIngredientIds
                    .toSortedSet(),
                dislikedIngredientIds = profile.foodPortrait.preferences.dislikedIngredientIds
                    .toSortedSet(),
                cuisineTags = profile.foodPortrait.preferences.cuisineTags.toSortedSet(),
                tasteTags = profile.foodPortrait.preferences.tasteTags.toSortedSet(),
                cookingMethodTags = profile.foodPortrait.preferences.cookingMethodTags
                    .toSortedSet()
            )
        )
        val identity = profile.copy(budgetRub = "", city = "",
            stores = emptySet(), appliances = profile.appliances.toSortedSet(),
            foodPortrait = portrait)
        val input = buildString {
            append("foodplan-week-v1:")
            append(identity.toString())
            append("|votes:")
            votes.toSortedMap().forEach { (id, vote) ->
                append(id.length).append(':').append(id)
                append('=').append(vote.name).append(';')
            }
        }
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun capture(
        plan: PlanningResult.Success,
        profile: FoodProfile,
        votes: Map<String, TasteRating>,
        pantryGrams: Map<String, Int>
    ): SavedWeekSelection {
        require(plan.days.size == 7)
        return SavedWeekSelection(
            VERSION, profileFingerprint(profile,votes,pantryGrams),
            plan.days.map { day ->
                day.meals.map { meal ->
                    SavedMealSelection(
                        meal.recipe.id, meal.servings, meal.batchStartDay, meal.batchDays,
                        meal.selectedEffort, meal.isPinned)
                }
            }
        )
    }

    /**
     * Restore never overrides a blocked baseline, and is all-or-nothing.
     * Any unknown recipe, changed setup, corrupt batch or ineligible replacement
     * invalidates the complete snapshot without resurrecting unsafe meals.
     */
    fun restore(
        profile: FoodProfile,
        votes: Map<String, TasteRating>,
        pantryGrams: Map<String, Int>,
        base: PlanningResult,
        saved: SavedWeekSelection?
    ): PlanningResult {
        if (saved == null || saved.version != VERSION) return base
        if (saved.mealsByDay.size != 7) return base
        val hasPinnedMeals = saved.mealsByDay.flatten().any { it.isPinned }
        if (base !is PlanningResult.Success) return if (hasPinnedMeals)
            withPinnedWarning(base, pinnedConflictWarning) else base
        if (saved.mealsByDay.size != base.days.size) return if (hasPinnedMeals)
            withPinnedWarning(base, pinnedConflictWarning) else base
        if (saved.profileFingerprint != profileFingerprint(profile,votes,pantryGrams))
            return restoreCompatiblePins(profile, votes, pantryGrams, base, saved)

        val allergies = AllergenTerms.parse(profile.allergens)
        val dislikes = IngredientRestrictions.parse(profile.disliked)
        if (allergies.unknown.isNotEmpty() || allergies.terms.isNotEmpty() ||
            dislikes.unknown.isNotEmpty()) return if (hasPinnedMeals)
            withPinnedWarning(base, pinnedConflictWarning) else base
        val normalized = profile.copy(allergens = "",
            disliked = dislikes.ingredientIds.joinToString(","))

        val recipesById = OfflineRecipes.recipes.associateBy { it.id }
        val newDays = mutableListOf<PlannedDay>()
        saved.mealsByDay.forEachIndexed { dayIndex, savedMeals ->
            val originals = base.days[dayIndex].meals
            if (savedMeals.size != originals.size) return if (savedMeals.any { it.isPinned })
                withPinnedWarning(base, pinnedConflictWarning) else base
            val reconstructed = mutableListOf<PlannedMeal>()
            savedMeals.forEachIndexed { mealIndex, selection ->
                val recipe = recipesById[selection.recipeId] ?: return if (selection.isPinned)
                    withPinnedWarning(base, pinnedConflictWarning) else base
                val original = originals[mealIndex]
                if (recipe.type != original.recipe.type ||
                    !selection.servings.isFinite() ||
                    selection.servings !in 0.75..2.5 ||
                    selection.batchDays !in 1..7 ||
                    RecipeBatchStoragePolicy.rejectionMessage(profile, selection.batchDays) != null ||
                    selection.batchStartDay != null &&
                        (selection.batchStartDay !in 0..dayIndex ||
                            selection.batchStartDay + selection.batchDays > base.days.size ||
                            dayIndex >= selection.batchStartDay + selection.batchDays) ||
                    selection.batchStartDay == null && selection.batchDays != 1)
                    return if (selection.isPinned)
                        withPinnedWarning(base, pinnedConflictWarning) else base

                val perMealProfile = normalized.copy(
                    cookingEffort = selection.selectedEffort ?: normalized.cookingEffort)
                val eligible = RecipeRanker.rank(perMealProfile,
                    listOf(OfflineRecipes.toCandidate(recipe)),votes)
                if (eligible.ranked.size != 1) return if (selection.isPinned)
                    withPinnedWarning(base, pinnedConflictWarning) else base
                reconstructed += PlannedMeal(recipe,selection.servings,
                    OfflineRecipes.nutrition(recipe)*selection.servings,
                    selection.batchStartDay, selection.batchDays,
                    selection.selectedEffort, selection.isPinned)
            }
            newDays += PlannedDay(dayIndex,reconstructed)
        }
        // Every meal in a batch must point to the same start and have identical
        // recipe, scaling and span. No orphaned or phantom "cook for N days" UI.
        saved.mealsByDay.forEachIndexed { day, meals ->
            meals.forEachIndexed mealCheck@{ slot, chosen ->
                val start = chosen.batchStartDay ?: return@mealCheck
                for (otherDay in start until start + chosen.batchDays) {
                    val other = saved.mealsByDay[otherDay][slot]
                    if (other.recipeId != chosen.recipeId ||
                        other.batchStartDay != start || other.batchDays != chosen.batchDays ||
                        abs(other.servings - chosen.servings) > 1e-9 ||
                        other.selectedEffort != chosen.selectedEffort ||
                        other.isPinned != chosen.isPinned)
                        return if (hasPinnedMeals)
                            withPinnedWarning(base, pinnedConflictWarning) else base
                }
            }
        }
        val shopping = ShoppingAggregation.fromDays(newDays,
            profile.household.toInt(),pantryGrams)
        val warnings = SevenDayPlanner.refreshEnergyTargetWarnings(
            base.warnings, newDays, base.calorieTargetEstimate)
        return PlanningResult.Success(newDays,shopping,
            base.calorieTargetEstimate,warnings)
    }

    /** Preserve week-locked dishes across flexible profile edits when still eligible. */
    private fun restoreCompatiblePins(
        profile: FoodProfile,
        votes: Map<String, TasteRating>,
        pantryGrams: Map<String, Int>,
        base: PlanningResult.Success,
        saved: SavedWeekSelection
    ): PlanningResult {
        val pinnedCount = saved.mealsByDay.sumOf { meals -> meals.count { it.isPinned } }
        if (pinnedCount == 0) return base

        val allergies = AllergenTerms.parse(profile.allergens)
        val intolerances = AllergenTerms.parse(
            profile.foodPortrait.restrictions.intoleranceTerms.joinToString(","))
        val dislikes = IngredientRestrictions.parse(profile.disliked)
        val excluded = dislikes.ingredientIds +
            profile.foodPortrait.restrictions.excludedIngredientIds
        if (allergies.terms.isNotEmpty() || allergies.unknown.isNotEmpty() ||
            intolerances.terms.isNotEmpty() || intolerances.unknown.isNotEmpty() ||
            dislikes.unknown.isNotEmpty() || excluded.any { it !in OfflineRecipes.ingredients })
            return withPinnedWarning(base, pinnedConflictWarning)

        val normalized = profile.copy(allergens = "", disliked = excluded.joinToString(","))
        val recipesById = OfflineRecipes.recipes.associateBy { it.id }
        var restoredPins = 0
        var hadPinnedBatch = false
        val updatedDays = base.days.mapIndexed { dayIndex, day ->
            day.copy(meals = day.meals.mapIndexed { slot, ordinaryMeal ->
                val selection = saved.mealsByDay.getOrNull(dayIndex)?.getOrNull(slot)
                    ?.takeIf { it.isPinned } ?: return@mapIndexed ordinaryMeal
                val recipe = recipesById[selection.recipeId]
                if (recipe == null || recipe.type != ordinaryMeal.recipe.type ||
                    !selection.servings.isFinite() || selection.servings !in 0.75..2.5) {
                    return@mapIndexed ordinaryMeal
                }
                val selectedEffort = selection.selectedEffort
                val selectedProfile = selectedEffort?.let {
                    normalized.copy(cookingEffort = it)
                }
                val selectedIsEligible = selectedProfile?.let {
                    RecipeRanker.rank(it, listOf(OfflineRecipes.toCandidate(recipe)), votes)
                        .ranked.isNotEmpty()
                } == true
                val defaultIsEligible = RecipeRanker.rank(normalized,
                    listOf(OfflineRecipes.toCandidate(recipe)), votes).ranked.isNotEmpty()
                if (!selectedIsEligible && !defaultIsEligible) return@mapIndexed ordinaryMeal

                restoredPins++
                if (selection.batchDays > 1) hadPinnedBatch = true
                PlannedMeal(recipe, selection.servings,
                    OfflineRecipes.nutrition(recipe) * selection.servings,
                    batchStartDay = null, batchDays = 1,
                    selectedEffort = selectedEffort.takeIf { selectedIsEligible },
                    isPinned = true)
            })
        }
        if (restoredPins == 0) return withPinnedWarning(base, pinnedConflictWarning)
        val merged = PlanningResult.Success(updatedDays,
            ShoppingAggregation.fromDays(updatedDays, profile.household.toInt(), pantryGrams),
            base.calorieTargetEstimate,
            SevenDayPlanner.refreshEnergyTargetWarnings(base.warnings, updatedDays,
                base.calorieTargetEstimate))
        val snapshot = capture(merged, profile, votes, pantryGrams)
        val restored = restore(profile, votes, pantryGrams, merged, snapshot)
        val withBatchNotice = if (hadPinnedBatch)
            withPinnedWarning(restored, pinnedBatchWarning) else restored
        return if (restoredPins < pinnedCount)
            withPinnedWarning(withBatchNotice, pinnedConflictWarning) else withBatchNotice
    }

    private fun withPinnedWarning(result: PlanningResult, warning: String): PlanningResult =
        when (result) {
            is PlanningResult.Success -> result.copy(warnings =
                (result.warnings + warning).distinct())
            is PlanningResult.Blocked -> result.copy(reasons =
                (result.reasons + warning).distinct())
        }
}
