package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class MultiStoreBasketOptimizerTest {
    // Synthetic fixtures for the optimiser only; these are not retailer quotes.
    private val needs = listOf(
        ShoppingNeed(OfflineRecipes.ingredients.getValue("rice"), 900, 1),
        ShoppingNeed(OfflineRecipes.ingredients.getValue("chicken"), 700, 1)
    )
    private val now = 1_800_000_000_000L
    private val offers = listOf(
        RetailerOffer("rice", "Магнит", "Санкт-Петербург", "Рис 1000г",
            "https://magnit.ru/product/rice-1000", 1000, 3_500L, now,
            false, ListingAvailability.UNKNOWN),
        RetailerOffer("chicken", "ВкусВилл", "Санкт-Петербург", "Филе куриной грудки 800г",
            "https://vkusvill.ru/goods/file-grudki-800-123", 800, 2_500L, now,
            false, ListingAvailability.UNKNOWN)
    )

    @Test fun twoStoreLimitCompletesBasketAndGroupsEachItemAtItsPriceSource() {
        val oneStore = MultiStoreBasketOptimizer.choose(
            needs, offers, "Санкт-Петербург", setOf("Магнит", "ВкусВилл"),
            maxStoreVisits = 1, budgetRub = 700, nowEpochMs = now
        )
        assertFalse("One permitted shop must not mix two stores", oneStore.estimate.lines
            .all { it.storeName != null })
        assertEquals(1, oneStore.estimate.missingLines)
        assertNull(oneStore.estimate.budgetEstimate)

        val twoStores = MultiStoreBasketOptimizer.choose(
            needs, offers, "Санкт-Петербург", setOf("Магнит", "ВкусВилл"),
            maxStoreVisits = 2, budgetRub = 700, nowEpochMs = now
        )
        assertEquals(0, twoStores.estimate.missingLines)
        assertEquals(6_000L, twoStores.estimate.knownTotalKopeks)
        assertEquals(true, twoStores.estimate.budgetEstimate)
        assertEquals(setOf("Магнит", "ВкусВилл"), twoStores.storesVisited)
        assertEquals(mapOf("rice" to "Магнит", "chicken" to "ВкусВилл"),
            twoStores.estimate.lines.associate { it.ingredientId to it.storeName })
        assertTrue(twoStores.estimate.lines.all { it.observedAtEpochMs == now })

        val smallerBudget = MultiStoreBasketOptimizer.choose(
            needs, offers, "Санкт-Петербург", setOf("Магнит", "ВкусВилл"),
            maxStoreVisits = 2, budgetRub = 50, nowEpochMs = now
        )
        assertEquals(false, smallerBudget.estimate.budgetEstimate)
    }

    @Test fun manualEstimateRemainsScopedToItsStoreAndMarkedAsUserEntered() {
        val quote = MultiStoreBasketOptimizer.choose(
            needs, offers.filterNot { it.ingredientId == "chicken" },
            "Санкт-Петербург", setOf("Магнит", "ВкусВилл"),
            maxStoreVisits = 1, budgetRub = 700, nowEpochMs = now,
            manualPricesByStore = mapOf("Магнит" to mapOf("chicken" to 2_500L)),
            manualPackGramsByStore = mapOf("Магнит" to mapOf("chicken" to 800))
        )

        val chicken = quote.estimate.lines.single { it.ingredientId == "chicken" }
        assertEquals(BasketPriceSource.USER_ENTERED, chicken.priceSource)
        assertEquals("Магнит", chicken.storeName)
        assertEquals(1, quote.storesVisited.size)
        assertEquals(true, quote.estimate.budgetEstimate)
    }

    @Test fun unknownProductsStayUnknownEvenWithMultipleAllowedStores() {
        val quote = MultiStoreBasketOptimizer.choose(
            needs, offers.filterNot { it.ingredientId == "chicken" },
            "Санкт-Петербург", setOf("Магнит", "ВкусВилл"),
            maxStoreVisits = 2, budgetRub = 700, nowEpochMs = now
        )

        assertEquals(listOf("chicken"), quote.estimate.lines
            .filter { it.costKopeks == null }.map { it.ingredientId })
        assertEquals(3_500L, quote.estimate.knownTotalKopeks)
        assertNull(quote.estimate.budgetEstimate)
        assertFalse(quote.estimate.knownSubtotalExceedsBudget)
    }
}
