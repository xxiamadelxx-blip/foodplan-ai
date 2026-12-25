package com.foodplan.domain

import java.security.MessageDigest
import kotlin.math.ceil

/** Quantities and idempotency keys for an explicitly confirmed cooking event. */
object PreparedMealAccounting {
    /**
     * Scale recipe quantities to the whole household and all portions prepared
     * by this batch. Duplicate ingredient lines are combined before rounding.
     */
    fun ingredientUsage(meal: PlannedMeal, householdCount: Int): Map<String, Int> {
        require(householdCount in 1..20) { "Invalid household size" }
        require(meal.servings.isFinite() && meal.servings in 0.25..20.0) {
            "Invalid meal servings"
        }
        require(meal.batchDays in 1..7) { "Invalid batch length" }
        require(meal.recipe.ingredients.isNotEmpty()) { "Recipe has no ingredients" }
        val scale = meal.servings * householdCount * meal.batchDays
        return meal.recipe.ingredients.groupBy { it.id }.mapValues { (_, parts) ->
            val recipeGrams = parts.sumOf { part ->
                require(part.grams > 0) { "Invalid recipe ingredient quantity" }
                part.grams.toLong()
            }
            val amount = ceil(recipeGrams * scale).toLong()
            require(amount in 1..500_000) { "Meal ingredient quantity exceeds supported range" }
            amount.toInt()
        }.toSortedMap()
    }

    /** One event key per planned day/slot; a batch is confirmed on its start day only. */
    fun confirmationKey(dayIndex: Int, mealIndex: Int, meal: PlannedMeal): String {
        require(dayIndex in 0..6) { "Invalid day" }
        require(mealIndex in 0..5) { "Invalid meal slot" }
        val batchStart = meal.batchStartDay
        if (meal.batchDays > 1) {
            require(batchStart != null && batchStart == dayIndex) {
                "A multi-day meal can only be confirmed on its cooking day"
            }
        }
        require(batchStart == null || batchStart in 0..6) { "Invalid batch start day" }
        require(meal.recipe.id.isNotBlank() && '|' !in meal.recipe.id) {
            "Invalid recipe id"
        }
        return "$dayIndex|$mealIndex|${meal.recipe.id}"
    }

    /**
     * Bind confirmation to the complete selected week. If the plan changes and
     * later returns to the same dish, it is a new cooking event.
     */
    fun confirmationKey(
        dayIndex: Int,
        mealIndex: Int,
        meal: PlannedMeal,
        selection: SavedWeekSelection
    ): String {
        val baseKey = confirmationKey(dayIndex, mealIndex, meal)
        val selected = selection.mealsByDay.getOrNull(dayIndex)?.getOrNull(mealIndex)
            ?: throw IllegalArgumentException("Meal is not part of the saved week")
        require(selected.recipeId == meal.recipe.id &&
            selected.servings == meal.servings &&
            selected.batchStartDay == meal.batchStartDay &&
            selected.batchDays == meal.batchDays) {
            "Saved week does not match the meal"
        }
        val identity = buildString {
            append(selection.profileFingerprint).append('|')
            selection.mealsByDay.forEachIndexed { day, meals ->
                append(day).append(':')
                meals.forEachIndexed { slot, item ->
                    append(slot).append(':').append(item.recipeId.length).append(':')
                        .append(item.recipeId).append(':').append(item.servings).append(':')
                        .append(item.batchStartDay ?: -1).append(':').append(item.batchDays)
                        .append(':').append(item.selectedEffort?.storageId.orEmpty()).append(';')
                }
            }
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(identity.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return "$digest|$baseKey"
    }
}
