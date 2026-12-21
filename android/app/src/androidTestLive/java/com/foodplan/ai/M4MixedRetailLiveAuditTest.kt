package com.foodplan.ai

import android.content.ContextWrapper
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.foodplan.domain.M3ActualWeekExport
import com.foodplan.domain.MultiStoreBasketOptimizer
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.RetailerOffer
import com.foodplan.domain.SevenDayPlanner
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real Android adapter observations passed through the production multi-store optimizer. */
@RunWith(AndroidJUnit4::class)
class M4MixedRetailLiveAuditTest {
    @Test
    fun publicLentaAndMagnitOffersRemainTraceableThroughTheActualWeekBasket() = runBlocking {
        val week = M3ActualWeekExport.extract()
        assertEquals(7, week.days)
        val needs = ((SevenDayPlanner.plan(M3ActualWeekExport.fixtureProfile())
            as PlanningResult.Success).shopping)
            .filter { it.grams > 0 }
            .distinctBy { it.ingredient.id }
            .sortedBy { it.ingredient.id }
        assertTrue("Expected full production week ingredient needs", needs.size > 20)
        val city = "Санкт-Петербург"
        val now = System.currentTimeMillis()

        // Both adapters fetch current public retailer data. No recorded fixture,
        // checkout request, private endpoint, login, or address is used.
        val lentaResult = LentaMcpPublicCatalogAdapter().scan(needs, city, 704L)
        assertTrue("Lenta source did not complete: ${lentaResult.message}; " +
            "${lentaResult.queriedIngredients}/${needs.size} needs",
            lentaResult.complete)
        val lentaOffers = LentaMcpPublicCatalogAdapter()
            .toPackageOffers(lentaResult, city, now)
        assertFalse("Lenta produced no exact package offers", lentaOffers.isEmpty())
        assertTrue(lentaOffers.all { it.storeLocationId == "704" })

        val magnitResult = MagnitAutomaticPriceAdapter().scan(needs, city)
        val magnitOffers = AutomaticRetailScanPolicy.verifiedMassOffers(
            needs, magnitResult.observations, city, 100_000L, System.currentTimeMillis())
        assertFalse("Magnit produced no current exact gram-priced offers; " +
            (magnitResult.message ?: "no parser message"), magnitOffers.isEmpty())

        val sourceOffers = lentaOffers + magnitOffers
        val selectedStores = setOf("Лента", "Магнит")
        // Use the real Android DataStore codec and a fresh repository instance
        // before asking the optimizer for the saved user's basket.
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedFiles = File(target.cacheDir, "mixed-retail-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val isolated = object : ContextWrapper(target) {
            override fun getApplicationContext(): android.content.Context = this
            override fun getFilesDir(): File = isolatedFiles
        }
        val persistence = ProfileStore(isolated)
        persistence.saveSelectedLentaStore(SelectedLentaStore(
            704L, "0704", city, "пр-т Юрия Гагарина 71 лит.А"))
        for (offer in sourceOffers) persistence.saveRetailerOffer(offer)
        val reloaded = ProfileStore(isolated).snapshot.first()
        assertEquals("Actual selected-store observations must survive DataStore reload",
            sourceOffers.size, reloaded.retailerOffers.size)
        sourceOffers.forEach { offer ->
            assertEquals("Persisted source identity must stay unchanged: ${offer.productUrl}",
                offer, reloaded.retailerOffers.single { it.productUrl == offer.productUrl })
        }
        assertEquals(704L, reloaded.selectedLentaStore?.aliasId)
        val offers = reloaded.retailerOffers

        val combined = MultiStoreBasketOptimizer.choose(
            shopping = needs,
            offers = offers,
            city = city,
            selectedStores = selectedStores,
            maxStoreVisits = 2,
            budgetRub = 100_000L,
            nowEpochMs = System.currentTimeMillis()
        )
        val lentaOnly = MultiStoreBasketOptimizer.choose(
            needs, offers, city, setOf("Лента"), 1, 100_000L,
            System.currentTimeMillis())
        val magnitOnly = MultiStoreBasketOptimizer.choose(
            needs, offers, city, setOf("Магнит"), 1, 100_000L,
            System.currentTimeMillis())

        assertTrue("Combining two selected chains must not lose known line coverage",
            combined.estimate.coveredLines >= maxOf(
                lentaOnly.estimate.coveredLines, magnitOnly.estimate.coveredLines))
        assertFalse("Public chain prices must never claim checkout verification",
            combined.estimate.verifiedForCheckout)
        val sourcedLines = combined.estimate.lines.filter { it.productUrl != null }
        val missingIngredientIds = combined.estimate.lines
            .filter { it.productUrl == null }
            .map { it.ingredientId }
        assertFalse("The optimizer produced no source-backed basket lines", sourcedLines.isEmpty())
        sourcedLines.forEach { line ->
            assertNotNull("Selected line must retain retailer attribution", line.storeName)
            val sourceOffer = offers.singleOrNull { offer ->
                offer.ingredientId == line.ingredientId &&
                    offer.storeName == line.storeName &&
                    offer.productUrl == line.productUrl &&
                    offer.productName == line.productName
            }
            assertNotNull("Selected basket line has no exact live adapter observation: " +
                "${line.ingredientId}/${line.storeName}/${line.productUrl}", sourceOffer)
        }

        val lentaIds = lentaOffers.map { it.ingredientId }.toSet()
        val magnitIds = magnitOffers.map { it.ingredientId }.toSet()
        val lentaOnlyIds = lentaIds - magnitIds
        val magnitOnlyIds = magnitIds - lentaIds
        val liveCrossStorePair = lentaOnlyIds.firstOrNull()?.let { lentaId ->
            magnitOnlyIds.firstOrNull()?.let { magnitId -> listOf(lentaId, magnitId) }
        }
        if (liveCrossStorePair != null) {
            val pairNeeds = needs.filter { it.ingredient.id in liveCrossStorePair }
            val pairQuote = MultiStoreBasketOptimizer.choose(
                pairNeeds, offers, city, selectedStores, 2, 100_000L,
                System.currentTimeMillis())
            assertEquals("Actual source-exclusive needs should use both selected chains",
                selectedStores, pairQuote.storesVisited)
            assertEquals(0, pairQuote.estimate.missingLines)
        }

        Log.i("MixedRetailLive", JSONObject()
            .put("week_days", week.days)
            .put("week_meals", week.mealCount)
            .put("need_count", needs.size)
            .put("week_ingredient_ids", JSONArray(needs.map { it.ingredient.id }))
            .put("lenta_offer_count", lentaOffers.size)
            .put("lenta_ingredient_ids", JSONArray(lentaIds.sorted()))
            .put("magnit_offer_count", magnitOffers.size)
            .put("magnit_ingredient_ids", JSONArray(magnitIds.sorted()))
            .put("persisted_offer_count", offers.size)
            .put("unique_lenta_ids", JSONArray(lentaOnlyIds.sorted()))
            .put("unique_magnit_ids", JSONArray(magnitOnlyIds.sorted()))
            .put("selected_stores", JSONArray(combined.storesVisited.sorted()))
            .put("combined_covered_lines", combined.estimate.coveredLines)
            .put("combined_missing_lines", combined.estimate.missingLines)
            .put("missing_ingredient_ids", JSONArray(missingIngredientIds))
            .put("combined_known_total_kopeks", combined.estimate.knownTotalKopeks)
            .put("complete_package_estimate_kopeks",
                combined.estimate.lines.takeIf { combined.estimate.missingLines == 0 }
                    ?.sumOf { it.costKopeks ?: 0L })
            .put("live_unique_source_pair_verified", liveCrossStorePair != null)
            .put("prices_are_checkout_verified", combined.estimate.verifiedForCheckout)
            .put("sourced_lines", JSONArray(sourcedLines.map { line ->
                JSONObject()
                    .put("ingredient_id", line.ingredientId)
                    .put("store", line.storeName)
                    .put("product", line.productName)
                    .put("package_grams", line.chosenPackGrams)
                    .put("packages", line.packages)
                    .put("cost_kopeks", line.costKopeks)
                    .put("url", line.productUrl)
            }))
            .toString())
        Unit
    }
}
