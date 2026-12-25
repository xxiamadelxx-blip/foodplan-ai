package com.foodplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MealPortionPlannerTest {
    private fun profile() = M3ActualWeekExport.fixtureProfile().copy(
        household = "2", mealsPerDay = "3", cookingMinutes = "120",
        cookingEffort = CookingEffort.ALL_OUT
    )

    private fun week(profile: FoodProfile) = SevenDayPlanner.plan(profile)
        as? PlanningResult.Success ?: error("Expected a valid seven-day week")

    @Test fun changingOneMealPortionRecalculatesMacrosAndWholeWeekPurchases() {
        val profile = profile()
        val original = week(profile)
        val target = original.days[2].meals[1]

        val result = MealPortionPlanner.changeServings(
            profile, original, dayIndex = 2, mealIndex = 1,
            servings = 1.5
        ) as? PlanningResult.Success ?: error("Expected updated week")

        val changed = result.days[2].meals[1]
        assertEquals(1.5, changed.servings, 0.0)
        assertEquals(OfflineRecipes.nutrition(target.recipe) * 1.5,
            changed.nutrition)
        assertNotEquals(original.shopping, result.shopping)
        assertEquals(ShoppingAggregation.fromDays(result.days, 2), result.shopping)
        assertEquals(original.days.filterIndexed { day, _ -> day != 2 },
            result.days.filterIndexed { day, _ -> day != 2 })
    }

    @Test fun changingBatchPortionUpdatesEveryPreparedDayAndKeepsPins() {
        val profile = profile()
        val original = week(profile)
        val recipeId = original.days[0].meals[1].recipe.id
        val batch = RecipeBatchPlanner.apply(profile, emptyMap(), original,
            startDay = 0, mealIndex = 1, recipeId = recipeId, cookingDays = 3,
            effort = CookingEffort.ALL_OUT) as PlanningResult.Success
        val pinned = batch.copy(days = batch.days.mapIndexed { day, plannedDay ->
            if (day !in 0..2) plannedDay else plannedDay.copy(
                meals = plannedDay.meals.mapIndexed { slot, meal ->
                    if (slot == 1) meal.copy(isPinned = true) else meal
                })
        })

        val result = MealPortionPlanner.changeServings(
            profile, pinned, dayIndex = 1, mealIndex = 1, servings = 1.75
        ) as? PlanningResult.Success ?: error("Expected updated batch")

        for (day in 0..2) {
            val meal = result.days[day].meals[1]
            assertEquals(recipeId, meal.recipe.id)
            assertEquals(1.75, meal.servings, 0.0)
            assertEquals(0, meal.batchStartDay)
            assertEquals(3, meal.batchDays)
            assertTrue(meal.isPinned)
            assertEquals(OfflineRecipes.nutrition(meal.recipe) * 1.75,
                meal.nutrition)
        }
        assertEquals(pinned.days[3].meals, result.days[3].meals)
        assertEquals(ShoppingAggregation.fromDays(result.days, 2), result.shopping)
    }

    @Test fun invalidPortionsAndMissingMealsAreRejectedWithoutChangingTheWeek() {
        val profile = profile()
        val original = week(profile)
        for (value in listOf(Double.NaN, 0.0, 2.75)) {
            val result = MealPortionPlanner.changeServings(
                profile, original, 0, 0, value)
            assertTrue(result is PlanningResult.Blocked)
        }
        val missing = MealPortionPlanner.changeServings(
            profile, original, dayIndex = 8, mealIndex = 0, servings = 1.5)
        assertTrue(missing is PlanningResult.Blocked)
        assertEquals(week(profile).days, original.days)
    }
}
