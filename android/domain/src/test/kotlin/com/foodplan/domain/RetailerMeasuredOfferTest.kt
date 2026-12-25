package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class RetailerMeasuredOfferTest {
    private val apple = OfflineRecipes.ingredients.getValue("apple")
    private val offer = RetailerOffer(
        ingredientId = "apple",
        storeName = "Лента",
        city = "Санкт-Петербург",
        productName = "Яблоки Гала, весовые",
        productUrl = "https://lenta.com/product/yabloki-gala-ves-305270/",
        packGrams = 700,
        priceKopeks = 8_399,
        observedAtEpochMs = 100_000,
        addressSelectedByUser = false,
        availability = ListingAvailability.IN_STOCK,
        storeLocationId = "704",
        massEvidence = RetailerOfferMassEvidence.FIRST_PARTY_PRODUCT_DETAILS,
        minPurchasablePacks = 1,
        maxPurchasablePacks = 80
    )

    @Test fun firstPartyWeightDetailCanProveMassWhenSearchTitleHasNone() {
        assertNull(CatalogValueParser.packageGrams(offer.productName))
        assertTrue(RetailerOfferChecks.isUsable(
            offer, "apple", "Санкт-Петербург", "Лента", 101_000
        ))
        assertFalse(RetailerOfferChecks.isUsable(
            offer.copy(storeName = "Магнит", storeLocationId = null),
            "apple", "Санкт-Петербург", "Магнит", 101_000
        ))
        assertFalse(RetailerOfferChecks.isUsable(
            offer.copy(maxPurchasablePacks = 0),
            "apple", "Санкт-Петербург", "Лента", 101_000
        ))
        assertFalse(RetailerOfferChecks.isUsable(
            offer.copy(minPurchasablePacks = null),
            "apple", "Санкт-Петербург", "Лента", 101_000
        ))
    }

    @Test fun pricedWeightQuantumCalculatesWholePurchaseAndSurplusExactly() {
        val estimate = RetailerBasketPricing.estimate(
            listOf(ShoppingNeed(apple, 650, 1)), listOf(offer),
            "Санкт-Петербург", "Лента", "1000", 101_000
        )
        val line = estimate.lines.single()
        assertEquals(1L, line.packages)
        assertEquals(700, line.chosenPackGrams)
        assertEquals(8_399L, line.costKopeks)
        assertEquals(50L, line.remainderGrams)
        assertEquals("Лента", line.storeName)
        assertEquals(true, estimate.budgetEstimate)
    }

    @Test fun quoteStaysUnknownWhenNeedExceedsFirstPartySaleLimit() {
        val estimate = RetailerBasketPricing.estimate(
            listOf(ShoppingNeed(apple, 56_001, 1)), listOf(offer),
            "Санкт-Петербург", "Лента", "100000", 101_000
        )
        assertNull(estimate.lines.single().costKopeks)
        assertEquals(1, estimate.missingLines)
        assertNull(estimate.budgetEstimate)
    }

    @Test fun requiredMinimumSaleQuantaAreIncludedInCostAndSurplus() {
        val minimumTwo = offer.copy(minPurchasablePacks = 2)
        val line = RetailerBasketPricing.estimate(
            listOf(ShoppingNeed(apple, 650, 1)), listOf(minimumTwo),
            "Санкт-Петербург", "Лента", "1000", 101_000
        ).lines.single()
        assertEquals(2L, line.packages)
        assertEquals(16_798L, line.costKopeks)
        assertEquals(750L, line.remainderGrams)
    }

    @Test fun observationsFromDifferentBranchesAreNotCollapsedIntoOneOffer() {
        val otherBranch = offer.copy(storeLocationId = "705")
        assertTrue(RetailerOfferChecks.unambiguousOffers(
            listOf(offer, otherBranch), "Санкт-Петербург", "Лента", 101_000
        ).isEmpty())
    }
}
