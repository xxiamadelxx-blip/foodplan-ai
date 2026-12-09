package com.foodplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PreparedMealAccountingTest {
    private fun meal() = PlannedMeal(
        recipe = OfflineRecipe(
            id = "rice_chicken_batch",
            name = "Домашнее блюдо",
            type = MealType.MAIN,
            ingredients = listOf(
                RecipeIngredient("rice", 100),
                RecipeIngredient("rice", 50),
                RecipeIngredient("chicken", 200)
            ),
            steps = listOf("Приготовьте и подайте."),
            preparation = RecipePreparation(emptySet(), 10, 20, 1, 1),
            tags = emptySet()
        ),
        servings = 1.5,
        nutrition = Nutrition.ZERO,
        batchStartDay = 2,
        batchDays = 3
    )

    @Test fun batchConsumptionScalesIngredientsByPeopleServingsAndDays() {
        assertEquals(mapOf("rice" to 1350, "chicken" to 1800),
            PreparedMealAccounting.ingredientUsage(meal(), householdCount = 2))
    }

    @Test fun cookingMarkerUsesBatchStartDayAndSelectedMealSlot() {
        val batch = meal()
        assertEquals("2|1|rice_chicken_batch",
            PreparedMealAccounting.confirmationKey(dayIndex = 2, mealIndex = 1, meal = batch))
        assertThrows(IllegalArgumentException::class.java) {
            PreparedMealAccounting.confirmationKey(dayIndex = 3, mealIndex = 1, meal = batch)
        }
    }

    @Test fun cookingMarkerChangesWhenAnotherMealInTheSelectedWeekChanges() {
        val profile = FoodProfile(
            sex = "Женский", age = "30", heightCm = "170", weightKg = "70",
            budgetRub = "5000", cookingMinutes = "90",
            appliances = KitchenEquipment.choices.toSet()
        )
        val plan = SevenDayPlanner.plan(profile) as PlanningResult.Success
        val selection = SavedWeekPlanner.capture(plan, profile, emptyMap(), emptyMap())
        val selectedMeal = plan.days[0].meals[0]
        val initial = PreparedMealAccounting.confirmationKey(0, 0, selectedMeal, selection)
        val changedDay = selection.mealsByDay[1].toMutableList()
        changedDay[0] = changedDay[0].copy(recipeId = "changed_week_recipe")
        val changedSelection = selection.copy(
            mealsByDay = selection.mealsByDay.toMutableList().also { it[1] = changedDay }
        )

        val afterWeekEdit = PreparedMealAccounting.confirmationKey(
            0, 0, selectedMeal, changedSelection
        )
        assertEquals(false, initial == afterWeekEdit)
    }
}
