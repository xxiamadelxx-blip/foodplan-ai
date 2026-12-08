package com.foodplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MealRoutineTest {
    @Test fun weekdayAndWeekendCountsDriveDifferentNumbersOfMeals() {
        val profile = M3ActualWeekExport.fixtureProfile().copy(
            mealsPerDay = "2",
            foodPortrait = FoodPortrait(routine = MealRoutinePreferences(
                weekendMealsPerDay = 4
            ))
        )

        val result = SevenDayPlanner.plan(profile) as PlanningResult.Success

        assertEquals(listOf(2, 2, 2, 2, 2, 4, 4),
            result.days.map { it.meals.size })
        assertEquals(18, result.days.sumOf { it.meals.size })
    }

    @Test fun explicitMealRepetitionPreferenceChangesRankAfterSafetyFiltering() {
        val base = M3ActualWeekExport.fixtureProfile()
        val recipe = OfflineRecipes.curatedDrafts.first()
        val candidate = OfflineRecipes.toCandidate(recipe)
        val repeated = mapOf(recipe.id to 1)

        fun score(preference: MealRepetitionPreference): Int {
            val profile = base.copy(foodPortrait = FoodPortrait(
                routine = MealRoutinePreferences(repetitionPreference = preference)
            ))
            return RecipeRanker.rank(profile, listOf(candidate), emptyMap(), repeated)
                .ranked.single().score
        }

        assertTrue(score(MealRepetitionPreference.VARIETY_FIRST) <
            score(MealRepetitionPreference.BALANCED))
        assertTrue(score(MealRepetitionPreference.BALANCED) <
            score(MealRepetitionPreference.COMFORT_FOODS))
    }

    @Test fun firstCookAheadPreferenceIsSafeSingleMealAndCanExtendToFourDays() {
        assertEquals(1, MealRoutinePreferences().defaultCookAheadDays)
        assertTrue(ProfileValidator.errors(M3ActualWeekExport.fixtureProfile().copy(
            foodPortrait = FoodPortrait(routine = MealRoutinePreferences(
                defaultCookAheadDays = 5
            ))
        )).any { it.contains("готовки на несколько дней") })
    }
}
