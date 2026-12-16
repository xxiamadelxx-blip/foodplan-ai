package com.foodplan.ai

import androidx.test.ext.junit.runners.AndroidJUnit4
import android.util.Log
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.ShoppingNeed
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.json.JSONArray
import org.json.JSONObject

/** Live read-only smoke against Lenta Tech's official MCP, without login/cart calls. */
@RunWith(AndroidJUnit4::class)
class LentaMcpPublicCatalogLiveAuditTest {
    @Test fun selectedStoreSearchProducesOnlyExactNamedMassPriceOffers() = runBlocking {
        // Public store id (aliasId) returned by storefront_resolve_store for the
        // public Saint Petersburg storefront at Yuri Gagarin Ave 71.
        val result = LentaMcpPublicCatalogAdapter().scan(
            listOf(ShoppingNeed(OfflineRecipes.ingredients.getValue("oats"), 650, 1)),
            city = "Санкт-Петербург",
            storeAliasId = 704L
        )
        assertTrue("Official Lenta storefront search did not complete: ${result.message}",
            result.complete)
        assertEquals(1, result.queriedIngredients)
        val products = result.productsByIngredient["oats"].orEmpty()
        val offers = LentaMcpPublicCatalogAdapter().toPackageOffers(
            result, "Санкт-Петербург", System.currentTimeMillis()
        )
        assertTrue("No named-mass, visibly priced oats offers parsed", offers.isNotEmpty())
        assertTrue(offers.all { it.productUrl.startsWith("https://lenta.com/product/") })
        assertTrue(offers.all { it.packGrams > 0 && it.priceKopeks > 0 })
        assertTrue("A flavored ready-to-eat oat product was offered as plain oats",
            offers.none { listOf("клубник", "молок", "со вкусом", "каша")
                .any { marker -> marker in it.productName.lowercase() } })
        val parsedOnly = JSONArray()
        products.take(20).forEach { product ->
            parsedOnly.put(JSONObject()
                .put("id", product.id)
                .put("name", product.name)
                .put("package_grams", product.packageGrams ?: JSONObject.NULL)
                .put("price_kopeks", product.priceKopeks ?: JSONObject.NULL)
                .put("stock_count", product.stock ?: JSONObject.NULL)
                .put("url", product.url))
        }
        Log.i("LentaLive", JSONObject()
            .put("store_alias_id", 704)
            .put("store_city", "Санкт-Петербург")
            .put("query_count", result.queriedIngredients)
            .put("candidate_count", products.size)
            .put("exact_price_offer_count", offers.size)
            .put("parsed_candidates", parsedOnly).toString())
        Unit
    }
}
