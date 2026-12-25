package com.foodplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ManualApproximateBasketPricesTest {
    @Test fun supportedUserEnteredEggPackProducesOnlyAnApproximateCostRange() {
        val pack = ManualApproximateBasketPrices.supportedPack("egg")
        val estimate = ManualApproximateBasketPrices.estimate(
            ingredientId = "egg",
            requiredGrams = 1_125,
            pack = requireNotNull(pack),
            priceKopeks = 10_000
        )

        assertEquals(PurchasePack(PurchaseUnit.PIECE, 10), pack)
        assertEquals(2L, estimate?.minimumWholePackages)
        assertEquals(3L, estimate?.maximumWholePackages)
        assertEquals(20_000L, estimate?.minimumCostKopeks)
        assertEquals(30_000L, estimate?.maximumCostKopeks)
    }

    @Test fun onlySourceBackedFixedUnitsCanUseManualApproximatePricing() {
        assertEquals(PurchasePack(PurchaseUnit.UNPEELED_GRAM, 1_000),
            ManualApproximateBasketPrices.supportedPack("banana"))
        assertEquals(PurchasePack(PurchaseUnit.PIECE, 10),
            ManualApproximateBasketPrices.supportedPack("egg"))
        assertEquals(PurchasePack(PurchaseUnit.MILLILITRE, 900),
            ManualApproximateBasketPrices.supportedPack("oil"))
        assertNull(ManualApproximateBasketPrices.supportedPack("chickpeas"))
        assertNull(ManualApproximateBasketPrices.supportedPack("rice"))
        assertNull(ManualApproximateBasketPrices.estimate(
            "egg", 1_125, PurchasePack(PurchaseUnit.PIECE, 12), 10_000
        ))
        assertNull(ManualApproximateBasketPrices.estimate(
            "chickpeas", 220, PurchasePack(PurchaseUnit.NET_WITH_LIQUID_GRAM, 400), 10_000
        ))
        assertNull(ManualApproximateBasketPrices.estimate(
            "oil", 112, PurchasePack(PurchaseUnit.MILLILITRE, 900), 0
        ))
    }

    @Test fun weeklyRangeCombinesExactAndApproximateLinesButUnknownLinesBlockTotal() {
        val eggNeed = ShoppingNeed(OfflineRecipes.ingredients.getValue("egg"), 1_125, 3)
        val oilNeed = ShoppingNeed(OfflineRecipes.ingredients.getValue("oil"), 112, 1)
        val riceNeed = ShoppingNeed(OfflineRecipes.ingredients.getValue("rice"), 900, 1)
        val eggEstimate = ManualApproximateBasketPrices.estimate(
            "egg", 1_125, requireNotNull(ManualApproximateBasketPrices.supportedPack("egg")),
            10_000
        )!!
        val oilEstimate = ApproximatePurchaseConversions.estimate(
            "oil", 112, PurchasePack(PurchaseUnit.MILLILITRE, 900), 12_599
        )!!

        assertEquals(ModeledWeeklyCostRange(36_099, 46_099),
            ManualApproximateBasketPrices.weeklyRange(
                needs = listOf(eggNeed, oilNeed, riceNeed),
                exactLineCostsKopeks = mapOf("rice" to 3_500),
                manualEstimatesByIngredient = mapOf("egg" to eggEstimate),
                retailerEstimatesByIngredient = mapOf("oil" to oilEstimate)
            ))

        assertNull(ManualApproximateBasketPrices.weeklyRange(
            needs = listOf(eggNeed, oilNeed, riceNeed,
                ShoppingNeed(OfflineRecipes.ingredients.getValue("banana"), 400, 1)),
            exactLineCostsKopeks = mapOf("rice" to 3_500),
            manualEstimatesByIngredient = mapOf("egg" to eggEstimate),
            retailerEstimatesByIngredient = mapOf("oil" to oilEstimate)
        ))
    }
}
