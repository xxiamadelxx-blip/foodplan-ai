package com.foodplan.ai

import androidx.test.ext.junit.runners.AndroidJUnit4
import android.util.Log
import com.foodplan.domain.M3ActualWeekExport
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.SevenDayPlanner
import com.foodplan.domain.RetailerOfferMassEvidence
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.json.JSONArray
import org.json.JSONObject

/** Live read-only smoke against Lenta Tech's official MCP, without login/cart calls. */
@RunWith(AndroidJUnit4::class)
class LentaMcpPublicCatalogLiveAuditTest {
    @Test fun selectedStoreSearchesEveryProductionWeekIngredientWithoutInventingOffers() = runBlocking {
        // Public store id (aliasId) returned by storefront_resolve_store for the
        // public Saint Petersburg storefront at Yuri Gagarin Ave 71.
        val week = M3ActualWeekExport.extract()
        assertEquals(7, week.days)
        val productionNeeds = (SevenDayPlanner.plan(M3ActualWeekExport.fixtureProfile())
            as PlanningResult.Success).shopping.filter { it.grams > 0 }
        // Exercise the full production ingredient set. The adapter deduplicates
        // repeated ingredient IDs itself; sampling eight needs masked gaps in
        // coverage and was not a week-level parser audit.
        val weekNeeds = productionNeeds.distinctBy { it.ingredient.id }
            .sortedBy { it.ingredient.id }
        assertTrue("Expected a broad production-week ingredient set", weekNeeds.size > 8)
        val result = LentaMcpPublicCatalogAdapter().scan(
            weekNeeds,
            city = "Санкт-Петербург",
            storeAliasId = 704L
        )
        assertTrue("Official Lenta storefront search did not complete: ${result.message}; " +
            "completed ${result.queriedIngredients}/${weekNeeds.size} queries; " +
            "partial ingredient IDs: ${result.productsByIngredient.keys.sorted()}",
            result.complete)
        assertEquals(weekNeeds.size, result.queriedIngredients)
        assertTrue("Actual first-party search requests must include any fallback synonym calls",
            result.searchRequests >= result.queriedIngredients)
        val products = result.productsByIngredient.values.flatten()
        val countVolumeCandidates = products.filter {
            it.purchasePack != null && it.priceKopeks != null
        }
        assertTrue("Expected source-backed count pack prices for eggs",
            countVolumeCandidates.any { it.ingredientId == "egg" })
        assertTrue("Expected source-backed volume pack prices for cooking oil",
            countVolumeCandidates.any { it.ingredientId == "oil" })
        val offers = LentaMcpPublicCatalogAdapter().toPackageOffers(
            result, "Санкт-Петербург", System.currentTimeMillis()
        )
        val missingOfferIngredients = weekNeeds
            .filter { need -> offers.none { it.ingredientId == need.ingredient.id } }
            .map { it.ingredient.id }
        val weighedOffers = offers.filter {
            it.massEvidence == RetailerOfferMassEvidence.FIRST_PARTY_PRODUCT_DETAILS
        }
        val boundedWeighedOffers = weighedOffers.all { offer ->
            val minimumPacks = offer.minPurchasablePacks
            val maximumPacks = offer.maxPurchasablePacks
            offer.storeLocationId == "704" && minimumPacks != null && maximumPacks != null &&
                maximumPacks >= minimumPacks
        }
        assertTrue("No named-mass, visibly priced offers parsed", offers.isNotEmpty())
        assertTrue(offers.all { it.productUrl.startsWith("https://lenta.com/product/") })
        assertTrue(offers.all { it.packGrams > 0 && it.priceKopeks > 0 })
        assertTrue("A flavored ready-to-eat oat product was offered as plain oats",
            offers.filter { it.ingredientId == "oats" }.none {
                listOf("клубник", "молок", "со вкусом", "каша")
                    .any { marker -> marker in it.productName.lowercase() }
            })
        assertTrue("Banana-flavoured goods were offered as raw bananas",
            offers.filter { it.ingredientId == "banana" }.all {
                com.foodplan.domain.RetailerProductMatcher.matchesPriceIngredient(
                    "banana", it.productName
                )
            })
        assertTrue("Prepared broccoli goods were offered as raw/frozen broccoli",
            offers.filter { it.ingredientId == "broccoli" }.none {
                listOf("пюре", "детск", "микс", "смесь")
                    .any { marker -> marker in it.productName.lowercase() }
            })
        assertTrue("Prepared pepper goods were offered as fresh sweet pepper",
            offers.filter { it.ingredientId == "bell_pepper" }.none {
                listOf("брускетт", "закуск", "соус", "паст", "маринад", "фарширован", "консерв")
                    .any { marker -> marker in it.productName.lowercase() }
            })
        // These are false positives observed in the first full-week live run.
        // Keep the live test independent of the matcher implementation so a
        // broadening of lexical rules cannot silently re-admit them.
        val knownPreparedFalseMatches = mapOf(
            "carrot" to listOf("по-корейски"),
            "chicken" to listOf("для кошек", "манго-чили", "со вкусом"),
            "cod" to listOf("печень", "икра"),
            "lentils" to listOf("макароны", "закуска"),
            "millet" to listOf("дружба", "рис и пшено"),
            "mushroom" to listOf("французское блюдо"),
            "pear" to listOf("творожный", "йогурт", "с печеньем"),
            "salmon" to listOf("риет", "сухарики", "блинчик", "оливки", "корм", "кошек", "felix"),
            "tofu" to listOf("паштет"),
            "turkey" to listOf("ветчина"),
            "zucchini" to listOf("в аджике")
        )
        knownPreparedFalseMatches.forEach { (ingredientId, markers) ->
            val bad = offers.filter { offer ->
                offer.ingredientId == ingredientId && markers.any {
                    it in offer.productName.lowercase()
                }
            }
            assertTrue("Prepared or unrelated $ingredientId offers leaked: " +
                bad.joinToString { it.productName }, bad.isEmpty())
        }
        assertTrue("A weighed offer must retain the selected branch and bounded sale quantity",
            boundedWeighedOffers)
        val parsedOnly = JSONArray()
        products.take(10).forEach { product ->
            parsedOnly.put(JSONObject()
                .put("ingredient_id", product.ingredientId)
                .put("id", product.id)
                .put("name", product.name)
                .put("package_grams", product.packageGrams ?: JSONObject.NULL)
                .put("purchase_pack_unit", product.purchasePack?.unit?.name ?: JSONObject.NULL)
                .put("purchase_pack_quantity", product.purchasePack?.quantity ?: JSONObject.NULL)
                .put("price_kopeks", product.priceKopeks ?: JSONObject.NULL)
                .put("stock_count", product.stock ?: JSONObject.NULL)
                .put("url", product.url))
        }
        Log.i("LentaLive", JSONObject()
            .put("store_alias_id", 704)
            .put("store_city", "Санкт-Петербург")
            .put("production_need_count", productionNeeds.size)
            .put("unique_ingredient_count", weekNeeds.size)
            .put("query_count", result.queriedIngredients)
            .put("search_request_count", result.searchRequests)
            .put("production_need_ids", JSONArray(weekNeeds.map { it.ingredient.id }))
            .put("candidate_count", products.size)
            .put("exact_price_offer_count", offers.size)
            .put("ingredients_with_exact_price_offers_count", weekNeeds.size - missingOfferIngredients.size)
            .put("ingredients_without_exact_price_offers", JSONArray(missingOfferIngredients))
            .put("count_volume_pack_price_count", countVolumeCandidates.size)
            .put("ingredients_with_count_volume_pack_prices", JSONArray(
                countVolumeCandidates.map { it.ingredientId }.distinct().sorted()))
            .put("weighed_quantum_offer_count", weighedOffers.size)
            .put("weighed_quantum_offers", JSONArray(weighedOffers.map { offer ->
                JSONObject().put("ingredient_id", offer.ingredientId)
                    .put("product_name", offer.productName)
                    .put("quantum_grams", offer.packGrams)
                    .put("quantum_price_kopeks", offer.priceKopeks)
                    .put("minimum_quanta", offer.minPurchasablePacks)
                    .put("maximum_quanta", offer.maxPurchasablePacks)
                    .put("store_alias_id", offer.storeLocationId)
            }))
            .put("parsed_candidates", parsedOnly).toString())
        weekNeeds.forEach { need ->
            val ingredientOffers = offers.filter { it.ingredientId == need.ingredient.id }
            val offerFacts = JSONArray()
            val acceptedCandidateSamples = JSONArray()
            ingredientOffers.forEach { offer ->
                offerFacts.put(JSONObject()
                    .put("name", offer.productName)
                    .put("pack_grams", offer.packGrams)
                    .put("price_kopeks", offer.priceKopeks))
            }
            if (ingredientOffers.isEmpty()) {
                result.productsByIngredient[need.ingredient.id].orEmpty().take(8).forEach { candidate ->
                    acceptedCandidateSamples.put(JSONObject()
                        .put("name", candidate.name)
                        .put("package_grams", candidate.packageGrams ?: JSONObject.NULL)
                        .put("purchase_pack_unit", candidate.purchasePack?.unit?.name ?: JSONObject.NULL)
                        .put("purchase_pack_quantity", candidate.purchasePack?.quantity ?: JSONObject.NULL)
                        .put("price_kopeks", candidate.priceKopeks ?: JSONObject.NULL)
                        .put("stock_count", candidate.stock ?: JSONObject.NULL))
                }
            }
            Log.i("LentaLive", JSONObject()
                .put("ingredient_id", need.ingredient.id)
                .put("candidate_count", result.productsByIngredient[need.ingredient.id].orEmpty().size)
                .put("exact_price_offer_count", ingredientOffers.size)
                .put("offers", offerFacts)
                .put("accepted_candidate_samples", acceptedCandidateSamples).toString())
        }
        Unit
    }
}
