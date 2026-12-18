package com.foodplan.ai

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.ShoppingNeed
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real Android adapter audit. Only the manual M4 workflow compiles this source set. */
@RunWith(AndroidJUnit4::class)
class VkusvillPublicSearchLiveAuditTest {
    @Test
    fun liveChickenAndOatsSearchProducesAnExactPackageQuote() = runBlocking {
        val shopping = listOf(
            ShoppingNeed(OfflineRecipes.ingredients.getValue("chicken"), 900, 2),
            ShoppingNeed(OfflineRecipes.ingredients.getValue("oats"), 650, 2)
        )

        // The app's production adapter itself fetches robots.txt, enforces its
        // query-specific allow rule and crawl delay, then reads search pages only.
        val discovery = VkusvillPublicSearchAdapter().scan(shopping)
        val candidates = discovery.candidates.values.flatten()
        val packageOffers = discovery.toPackageOffers("Санкт-Петербург", System.currentTimeMillis())
        val oatCandidates = discovery.candidates["oats"].orEmpty()
        val oatOffers = packageOffers.filter { it.ingredientId == "oats" }

        Log.i("VkusvillLive", "complete=${discovery.complete}; queried=" +
            "${discovery.queriedIngredients}/${discovery.totalIngredients}; " +
            "candidateCount=${candidates.size}; packageOfferCount=${packageOffers.size}; " +
            "message=${discovery.message}")
        candidates.forEach { candidate ->
            Log.i("VkusvillLive", "candidate ingredient=${candidate.ingredientId}; " +
                "sku=${candidate.publicProductId}; title=${candidate.title}; " +
                "pricePerKgKopeks=${candidate.pricePerKgKopeks}; " +
                "packageGrams=${candidate.packageGrams}; " +
                "packagePriceKopeks=${candidate.packagePriceKopeks}")
        }

        assertTrue("Official VkusVill search did not complete: ${discovery.message}",
            discovery.complete)
        assertEquals(2, discovery.queriedIngredients)
        assertFalse("No readable public product cards were returned", candidates.isEmpty())
        assertTrue("No oat product candidates were found", oatCandidates.isNotEmpty())
        assertFalse("The app parser found no exact visible per-item + named-mass offer", oatOffers.isEmpty())
        assertTrue("A sweetened/crunchy oat cereal was misclassified as plain recipe oats",
            oatOffers.none { "с медом" in it.productName.lowercase() ||
                "хрустящ" in it.productName.lowercase() })
        oatOffers.forEach { offer ->
            assertNotNull(offer.productUrl)
            assertTrue(offer.packGrams in 1..50_000)
            assertTrue(offer.priceKopeks > 0)
            assertEquals(com.foodplan.domain.ListingAvailability.UNKNOWN, offer.availability)
        }
    }
}
