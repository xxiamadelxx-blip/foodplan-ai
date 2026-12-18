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

    @Test fun cookAheadPreferenceAllowsSevenDaysButNeverAnOutOfRangeValue() {
        assertEquals(1, MealRoutinePreferences().defaultCookAheadDays)
        val week = M3ActualWeekExport.fixtureProfile()
        assertTrue(ProfileValidator.errors(week.copy(
            refrigeratorAvailable = true,
            freezerAvailable = true,
            foodPortrait = FoodPortrait(routine = MealRoutinePreferences(
                defaultCookAheadDays = 7
            ))
        )).isEmpty())
        val refrigeratorOnly = week.copy(
            refrigeratorAvailable = true,
            freezerAvailable = false,
            foodPortrait = FoodPortrait(routine = MealRoutinePreferences(
                defaultCookAheadDays = 5
            ))
        )
        assertTrue(ProfileValidator.errors(refrigeratorOnly).any {
            it.contains("морозильник", ignoreCase = true)
        })
        assertTrue(ProfileValidator.errors(week.copy(
            refrigeratorAvailable = false,
            foodPortrait = FoodPortrait(routine = MealRoutinePreferences(
                defaultCookAheadDays = 2
            ))
        )).any { it.contains("холодильник", ignoreCase = true) })
        assertTrue(ProfileValidator.errors(week.copy(
            foodPortrait = FoodPortrait(routine = MealRoutinePreferences(
                defaultCookAheadDays = 8
            ))
        )).any { it.contains("готовки на несколько дней") })
    }
}
