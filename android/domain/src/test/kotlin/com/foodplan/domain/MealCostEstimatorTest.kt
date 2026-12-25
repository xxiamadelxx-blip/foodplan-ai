package com.foodplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MealCostEstimatorTest {
    private val recipe = OfflineRecipes.recipes.first {
        it.id == "breakfast_oats_apple_water"
    }
    private val packageQuote = RetailerBasketEstimate(
        lines = listOf(
            RetailerLineEstimate(
                ingredientId = "oats", requiredGrams = 910,
                productName = "Овсяные хлопья 500 г",
                productUrl = "https://magnit.ru/product/oats-500",
                chosenPackGrams = 500, packages = 2, costKopeks = 800,
                priceSource = BasketPriceSource.RETAILER_OBSERVATION
            ),
            RetailerLineEstimate(
                ingredientId = "apple", requiredGrams = 1_400,
                productName = "Яблоки 1 кг",
                productUrl = "https://magnit.ru/product/apple-1000",
                chosenPackGrams = 1_000, packages = 2, costKopeks = 6_000,
                priceSource = BasketPriceSource.USER_ENTERED
            )
        ),
        coveredLines = 2,
        missingLines = 0,
        knownTotalKopeks = 6_800,
        budgetEstimate = null
    )

    @Test fun mealUsesPackageUnitPricesButDoesNotReportTheWholePackagePurchaseAsMealCost() {
        val meal = PlannedMeal(
            recipe = recipe,
            servings = 1.25,
            nutrition = OfflineRecipes.nutrition(recipe) * 1.25
        )

        val estimate = MealCostEstimator.estimate(meal, household = 2, quote = packageQuote)

        // 65 g oats × 1.25 × 2 at 4 ₽/500 g = 1.30 ₽.
        // 100 g apple × 1.25 × 2 at 30 ₽/1 kg = 7.50 ₽.
        assertEquals(880L, estimate.costKopeks)
        assertEquals(880L, estimate.knownSubtotalKopeks)
        assertTrue(estimate.missingIngredientIds.isEmpty())
        assertEquals(setOf(
            BasketPriceSource.RETAILER_OBSERVATION,
            BasketPriceSource.USER_ENTERED
        ), estimate.priceSources)
        assertTrue("Consumed meal value must remain distinct from weekly package outlay",
            estimate.costKopeks!! < packageQuote.knownTotalKopeks)
        assertEquals(6_800L, packageQuote.knownTotalKopeks)
    }

    @Test fun missingIngredientPriceMakesMealAndDayTotalsUnknown() {
        val incompleteQuote = packageQuote.copy(
            lines = packageQuote.lines.filterNot { it.ingredientId == "apple" },
            missingLines = 1
        )
        val meal = PlannedMeal(recipe, 1.0, OfflineRecipes.nutrition(recipe))

        val estimate = MealCostEstimator.estimate(meal, household = 1, quote = incompleteQuote)

        assertNull(estimate.costKopeks)
        assertEquals(listOf("apple"), estimate.missingIngredientIds)
        assertEquals(52L, estimate.knownSubtotalKopeks)
        val day = MealCostEstimator.sum(listOf(estimate))
        assertNull(day.costKopeks)
        assertEquals(listOf("apple"), day.missingIngredientIds)
        assertEquals(52L, day.knownSubtotalKopeks)
    }

    @Test fun fullyPricedDaySumsConsumedIngredientsAcrossMeals() {
        val oneMeal = PlannedMeal(recipe, 1.0, OfflineRecipes.nutrition(recipe))
        val estimate = MealCostEstimator.estimate(oneMeal, household = 1, quote = packageQuote)

        val day = MealCostEstimator.sum(listOf(estimate, estimate))

        assertEquals(352L, estimate.costKopeks)
        assertEquals(704L, day.costKopeks)
        assertTrue(day.missingIngredientIds.isEmpty())
    }
}
