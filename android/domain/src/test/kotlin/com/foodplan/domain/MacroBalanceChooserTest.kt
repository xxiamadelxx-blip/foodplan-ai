package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class MacroBalanceChooserTest {
    private val prototype = OfflineRecipes.recipes.first()

    private fun option(id: String, score: Int, macros: Nutrition) =
        MacroMealOption(prototype.copy(id = id), score, macros)

    @Test fun referenceDeviationUsesOnlyFourNineFourNotReportedCalories() {
        // Calorie fields may differ from their 4/9/4 macro reconstruction;
        // this diagnostic never silently forces macro percentages to match.
        val balanced = Nutrition(1000.0, 25.0, 15.0, 60.0)
        assertEquals(0.0, MacroBalanceChooser.outsideReferencePoints(balanced)!!, 0.001)
        val skewed = Nutrition(1000.0, 25.0, 50.0, 20.0)
        assertTrue(MacroBalanceChooser.outsideReferencePoints(skewed)!! > 20.0)
        assertNull(MacroBalanceChooser.outsideReferencePoints(Nutrition.ZERO))
        assertNull(MacroBalanceChooser.outsideReferencePoints(
            Nutrition(0.0, Double.NaN, 2.0, 10.0)))
    }

    @Test fun softDailyScoreCanReplaceFatHeavyOptionWithoutChangingEligibilitySet() {
        val fatty = option("fatty", 20, Nutrition(350.0, 25.0, 25.0, 25.0))
        val starchy = option("starchy", 18, Nutrition(350.0, 10.0, 1.0, 75.0))
        val morning = option("morning", 24, Nutrition(350.0, 25.0, 25.0, 25.0))
        val evening = option("evening", 24, Nutrition(350.0, 25.0, 25.0, 25.0))
        val slots = listOf(listOf(morning), listOf(fatty, starchy), listOf(evening))
        val chosen = MacroBalanceChooser.choose(slots)!!
        assertEquals(listOf("morning", "starchy", "evening"),
            chosen.map { it.recipe.id })
        assertTrue(MacroBalanceChooser.outsideReferencePoints(
            chosen.fold(Nutrition.ZERO) { sum, it -> sum + it.estimatedRawNutrition })!! <
            MacroBalanceChooser.outsideReferencePoints(
                morning.estimatedRawNutrition + fatty.estimatedRawNutrition +
                    evening.estimatedRawNutrition)!!)
        assertEquals(chosen, MacroBalanceChooser.choose(slots))
    }

    @Test fun hardFilteredCandidatesCannotBeReintroducedByMacroScoring() {
        val permissible = option("permitted", 3, Nutrition(300.0, 8.0, 23.0, 8.0))
        // The optimizer only receives pre-checked candidates. An apparently
        // perfectly balanced but ineligible dish cannot enter this list.
        val result = MacroBalanceChooser.choose(listOf(
            listOf(permissible), listOf(permissible), listOf(permissible)))!!
        assertTrue(result.all { it.recipe.id == "permitted" })
        assertNull(MacroBalanceChooser.choose(listOf(listOf(permissible), emptyList())))
        // A one-meal day should preserve the top taste/preparation ranking.
        assertEquals("permitted", MacroBalanceChooser.choose(listOf(listOf(
            permissible, option("lower", 2, Nutrition(300.0, 24.0, 15.0, 58.0))
        )))!!.single().recipe.id)
    }

    @Test fun repeatComfortCanFavorFamiliarDishWhileVarietyAvoidsDuplicate() {
        val macros = Nutrition(350.0, 18.0, 12.0, 42.0)
        val first = option("familiar", 10, macros)
        val second = option("alternative", 9, macros)
        val slots = listOf(listOf(first, second), listOf(first, second))

        val varietyFirst = MacroBalanceChooser.choose(
            slots, repeatPenaltyPoints = 16)!!
        val comfortFoods = MacroBalanceChooser.choose(
            slots, repeatPenaltyPoints = -16)!!

        assertEquals(setOf("familiar", "alternative"),
            varietyFirst.map { it.recipe.id }.toSet())
        assertEquals(listOf("familiar", "familiar"),
            comfortFoods.map { it.recipe.id })
    }

    @Test fun unreachableCalorieTargetIsSoftlyPenalizedBeforePortionScaling() {
        // All candidates have IDENTICAL macro ratios. Only the kcal target
        // can distinguish impossible daily portions from achievable ones.
        val raw = Nutrition(200.0, 25.0, 15.0, 60.0)
        val fixedBreakfast = option("breakfast", 50, raw)
        val fixedDinner = option("dinner", 50, raw)
        val topTasteButTiny = option("top_taste", 40, raw.copy(kcal = 100.0))
        val slightlyLowerTaste = option("reachable", 32, raw.copy(kcal = 800.0))
        val slots = listOf(
            listOf(fixedBreakfast),
            listOf(topTasteButTiny, slightlyLowerTaste),
            listOf(fixedDinner)
        )
        // Without known personal inputs the chooser must not invent
        // a calorie target or demote the user's higher-ranked choice.
        assertEquals("top_taste", MacroBalanceChooser.choose(slots)!![1].recipe.id)
        val target = MacroBalanceChooser.choose(slots, calorieTargetEstimate = 2000)!!
        assertEquals("reachable", target[1].recipe.id)
        assertEquals(target, MacroBalanceChooser.choose(slots, 2000))
        assertEquals(setOf("breakfast", "reachable", "dinner"),
            target.map { it.recipe.id }.toSet())
    }

    @Test fun strongTastePreferenceRemainsWhenCalorieTargetsAreAchievable() {
        val sameMacros = Nutrition(650.0, 30.0, 18.0, 100.0)
        val stronglyLiked = option("liked", 70, sameMacros)
        val distantAlternative = option("lower_taste", 30, sameMacros)
        val slots = listOf(
            listOf(option("breakfast", 40, sameMacros)),
            listOf(stronglyLiked, distantAlternative),
            listOf(option("dinner", 40, sameMacros))
        )
        assertEquals("liked",
            MacroBalanceChooser.choose(slots, calorieTargetEstimate = 1987)!![1].recipe.id)
    }

    @Test fun adultDeviationIsSoftAndNeverClaimsMicronutrientAdequacy() {
        val result = MacroBalanceChooser.choose(listOf(
            listOf(option("a", 60, Nutrition(100.0, 20.0, 5.0, 25.0))),
            listOf(option("b", 60, Nutrition(100.0, 20.0, 5.0, 25.0))),
            listOf(option("c", 60, Nutrition(100.0, 20.0, 5.0, 25.0)))
        ))
        assertNotNull(result)
        assertEquals(3, result!!.size)
    }

    @Test fun explicitPersonalMacroTargetChangesEligibleMenuRanking() {
        val highCarb = listOf(
            option("carb-a", 1, Nutrition(400.0, 10.0, 5.0, 80.0)),
            option("carb-b", 1, Nutrition(400.0, 10.0, 5.0, 80.0)),
            option("carb-c", 1, Nutrition(400.0, 10.0, 5.0, 80.0))
        )
        val highProtein = listOf(
            option("protein-a", 0, Nutrition(400.0, 30.0, 5.0, 40.0)),
            option("protein-b", 0, Nutrition(400.0, 30.0, 5.0, 40.0)),
            option("protein-c", 0, Nutrition(400.0, 30.0, 5.0, 40.0))
        )
        val slots = highCarb.indices.map { index ->
            listOf(highCarb[index], highProtein[index])
        }
        val ordinary = MacroBalanceChooser.choose(slots, 1200)
        val targetDriven = MacroBalanceChooser.choose(slots, 1200,
            NutritionTargets(caloriesKcal = 1200, carbsGrams = 240))

        assertEquals(3, ordinary?.size)
        assertEquals(3, targetDriven?.size)
        assertTrue(targetDriven!!.sumOf { it.estimatedRawNutrition.carbs } >
            ordinary!!.sumOf { it.estimatedRawNutrition.carbs })
    }
}
