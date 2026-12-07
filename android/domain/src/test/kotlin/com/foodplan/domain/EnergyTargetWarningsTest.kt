package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.roundToInt

class EnergyTargetWarningsTest {
    private fun highTargetProfile() = FoodProfile(
        sex = "Мужской", age = "30", heightCm = "250", weightKg = "400",
        goal = "Набор массы", budgetRub = "5000", mealsPerDay = "3",
        cookingMinutes = "120", cookingEffort = CookingEffort.ALL_OUT,
        appliances = KitchenEquipment.choices.toSet()
    )

    private fun assertWarningsDescribeCurrentWeek(plan: PlanningResult.Success) {
        val warnings = plan.warnings.filter { it.startsWith("День ") }
        assertEquals(plan.days.size, warnings.size)
        plan.days.forEach { day ->
            val warning = warnings.firstOrNull { it.startsWith("День ${day.index + 1}:") }
            assertNotNull("Missing energy warning for day ${day.index + 1}", warning)
            assertTrue(
                "Warning should describe current ${day.nutrition.kcal} kcal estimate: $warning",
                warning!!.contains("меню даёт около ${day.nutrition.kcal.roundToInt()} ккал")
            )
        }
    }

    @Test fun replacingMealRefreshesItsDailyEnergyWarning() {
        val profile = highTargetProfile()
        val initial = SevenDayPlanner.plan(profile) as PlanningResult.Success
        val oldKcal = initial.days[2].meals[1].nutrition.kcal.roundToInt()
        val alternative = MealReplacement.alternatives(profile, emptyMap(), initial, 2, 1)
            .first { OfflineRecipes.nutrition(it).kcal.roundToInt() != oldKcal }

        val updated = MealReplacement.replace(profile, emptyMap(), initial, 2, 1,
            alternative.id) as PlanningResult.Success

        assertNotEquals(oldKcal, updated.days[2].meals[1].nutrition.kcal.roundToInt())
        assertWarningsDescribeCurrentWeek(updated)
    }

    @Test fun batchCookingRefreshesWarningsForEveryChangedDay() {
        val profile = highTargetProfile()
        val initial = SevenDayPlanner.plan(profile) as PlanningResult.Success
        val alternatives = MealReplacement.alternatives(profile, emptyMap(), initial, 1, 1)
        val candidate = alternatives.first { alternative ->
            (2..3).any { day ->
                initial.days[day].meals[1].recipe.id != alternative.id
            }
        }

        val updated = RecipeBatchPlanner.apply(profile, emptyMap(), initial, 1, 1,
            candidate.id, 3, CookingEffort.ALL_OUT) as PlanningResult.Success

        assertWarningsDescribeCurrentWeek(updated)
    }

    @Test fun restoredMealsRecalculateWarningsAgainstRestoredSelection() {
        val profile = highTargetProfile()
        val initial = SevenDayPlanner.plan(profile) as PlanningResult.Success
        val alternative = MealReplacement.alternatives(profile, emptyMap(), initial, 2, 1)
            .first { it.id != initial.days[2].meals[1].recipe.id }
        val changed = MealReplacement.replace(profile, emptyMap(), initial, 2, 1,
            alternative.id) as PlanningResult.Success
        val saved = SavedWeekPlanner.capture(changed, profile, emptyMap(), emptyMap())

        val restored = SavedWeekPlanner.restore(profile, emptyMap(), emptyMap(),
            initial, saved) as PlanningResult.Success

        assertEquals(alternative.id, restored.days[2].meals[1].recipe.id)
        assertWarningsDescribeCurrentWeek(restored)
    }
}
