package com.foodplan.ai

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.foodplan.domain.ListingAvailability
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.ShoppingNeed
import com.foodplan.domain.RetailerOfferChecks
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LentaMcpPublicCatalogAdapterTest {
    private val oats = ShoppingNeed(OfflineRecipes.ingredients.getValue("oats"), 650, 1)

    private fun response(items: JSONArray, storeId: Long = 704): JSONObject {
        val text = JSONObject().put("ok", true).put("data", JSONObject()
            .put("storeId", storeId).put("channel", "lo").put("items", items)).toString()
        return rpcText(JSONObject(text))
    }

    private fun rpcText(payload: JSONObject): JSONObject = JSONObject()
        .put("jsonrpc", "2.0").put("id", 1).put("result",
            JSONObject().put("content", JSONArray().put(JSONObject()
                .put("type", "text").put("text", payload.toString()))))

    private fun item(id: Long, name: String, price: Any = 49.99,
                     packageText: String = "500г", stock: Any = 6,
                     priceType: String = "promo", priceRegular: Any = 59.99,
                     url: String = "https://lenta.com/product/hlopya-ovsyanye-500g-$id/") =
        JSONObject().put("id", id).put("name", name).put("url", url)
            .put("price", price).put("priceRegular", priceRegular)
            .put("priceType", priceType).put("package", packageText).put("stock", stock)

    @Test fun exactNamedPackPromoIsConvertedAndPreparedSweetCerealIsRejected() = runBlocking {
        val offers = JSONArray()
            .put(item(32248, "Хлопья овсяные ЯСНО СОЛНЫШКО №2, 500г"))
            .put(item(32249, "Хлопья овсяные хрустящие с медом, 500г"))
        var callCount = 0
        val adapter = LentaMcpPublicCatalogAdapter(
            postJson = { request ->
                callCount++
                assertEquals("tools/call", request.getString("method"))
                val args = request.getJSONObject("params").getJSONObject("arguments")
                assertEquals("овсяные хлопья", args.getString("query"))
                assertEquals(704L, args.getLong("storeId"))
                response(offers)
            },
            waitBetweenCalls = { fail("one ingredient should not throttle") }
        )
        val result = adapter.scan(listOf(oats), "Санкт-Петербург", 704)
        assertTrue(result.complete)
        assertEquals(1, callCount)
        assertEquals(listOf(32248L), result.productsByIngredient.getValue("oats").map { it.id })
        val quote = adapter.toPackageOffers(result, "Санкт-Петербург", 1_000L).single()
        assertEquals(500, quote.packGrams)
        assertEquals(4_999L, quote.priceKopeks)
        assertEquals("Лента", quote.storeName)
        assertEquals(ListingAvailability.IN_STOCK, quote.availability)
        assertTrue(RetailerOfferChecks.isUsable(
            quote, "oats", "Санкт-Петербург", "Лента", 1_001L
        ))
    }

    @Test fun loyaltyOnlyPriceUsesRegularPriceAndNeverAssumesCardMembership() = runBlocking {
        val item = item(11, "Хлопья овсяные, 500г", priceType = "card",
            price = 39.99, priceRegular = 59.99)
        val adapter = LentaMcpPublicCatalogAdapter(postJson = { response(JSONArray().put(item)) })
        val offer = adapter.toPackageOffers(
            adapter.scan(listOf(oats), "Санкт-Петербург", 704), "Санкт-Петербург", 1_000L
        ).single()
        assertEquals(5_999L, offer.priceKopeks)
    }

    @Test fun badMassUrlStoreAndUnpricedProductNeverBecomeOffers() = runBlocking {
        val items = JSONArray()
            .put(item(1, "Хлопья овсяные, 500г", packageText = "400г"))
            .put(item(2, "Хлопья овсяные, 500г", url = "https://evil.example/product/oats-2/"))
            .put(item(3, "Хлопья овсяные, 500г", price = JSONObject.NULL))
            .put(item(4, "Хлопья овсяные с шоколадом, 500г"))
            .put(item(5, "Хлопья овсяные БЫСТРОВ Клубника с молоком, 6х40г",
                packageText = "240г"))
        val adapter = LentaMcpPublicCatalogAdapter(postJson = { response(items) })
        val result = adapter.scan(listOf(oats), "Санкт-Петербург", 704)
        assertTrue(result.complete)
        assertTrue(adapter.toPackageOffers(result, "Санкт-Петербург", 1_000L).isEmpty())
    }

    @Test fun loyaltyPriceWithoutRegularPriceIsUnknown() = runBlocking {
        val loyalty = item(11, "Хлопья овсяные, 500г", priceType = "card")
            .put("priceRegular", JSONObject.NULL)
        val adapter = LentaMcpPublicCatalogAdapter(postJson = { response(JSONArray().put(loyalty)) })
        val result = adapter.scan(listOf(oats), "Санкт-Петербург", 704)
        assertTrue(adapter.toPackageOffers(result, "Санкт-Петербург", 1_000L).isEmpty())
    }

    @Test fun incompleteSearchCannotBeConvertedIntoACompleteBasketOfferSet() = runBlocking {
        var count = 0
        val adapter = LentaMcpPublicCatalogAdapter(postJson = {
            count++
            if (count == 1) response(JSONArray().put(item(1, "Хлопья овсяные, 500г")))
            else error("network denied")
        }, waitBetweenCalls = { })
        val result = adapter.scan(listOf(oats,
            ShoppingNeed(OfflineRecipes.ingredients.getValue("rice"), 400, 1)),
            "Санкт-Петербург", 704)
        assertFalse(result.complete)
        assertEquals(1, result.queriedIngredients)
        assertTrue(adapter.toPackageOffers(result, "Санкт-Петербург", 1_000L).isEmpty())
    }

    @Test fun selectedStoreMismatchAndMissingCityFailClosedBeforeNetwork() = runBlocking {
        var calls = 0
        val adapter = LentaMcpPublicCatalogAdapter(postJson = { calls++; response(JSONArray(), 704) })
        assertFalse(adapter.scan(listOf(oats), "", 704).complete)
        assertFalse(adapter.scan(listOf(oats), "СПб", 0).complete)
        assertEquals(0, calls)
        val wrongStore = LentaMcpPublicCatalogAdapter(postJson = { response(JSONArray(), 705) })
            .scan(listOf(oats), "СПб", 704)
        assertFalse(wrongStore.complete)
    }

    @Test fun publicStoreDirectoryRequiresCityMatchAndResolvesExactSelectedBranch() = runBlocking {
        val storesPayload = JSONObject().put("ok", true).put("data", JSONObject()
            .put("items", JSONArray()
                .put(JSONObject().put("id", "0704").put("city", "Санкт-Петербург")
                    .put("address", "пр-т Юрия Гагарина 71 лит.А").put("type", "supermarket"))
                .put(JSONObject().put("id", "bad").put("city", "Москва")
                    .put("address", "не тот город").put("type", "supermarket"))))
        val resolvedPayload = JSONObject().put("ok", true).put("data", JSONObject()
            .put("hubs", JSONArray().put(JSONObject()
                .put("aliasId", 704).put("distance", 30).put("shopType", "SM")
                .put("address", "ТК704"))))
        val directory = LentaMcpPublicCatalogAdapter(postJson = { request ->
            when (request.getJSONObject("params").getString("name")) {
                "storefront_stores_list" -> rpcText(storesPayload)
                "storefront_resolve_store" -> {
                    assertTrue(request.getJSONObject("params").getJSONObject("arguments")
                        .getString("address").contains("Санкт-Петербург"))
                    rpcText(resolvedPayload)
                }
                else -> error("unexpected MCP tool")
            }
        })
        val stores = directory.listStores("Санкт-Петербург")
        assertEquals(1, stores.size)
        assertEquals("0704", stores.single().code)
        val selected = directory.resolveStore(stores.single())
        assertNotNull(selected)
        assertEquals(704L, selected?.aliasId)
        assertEquals("0704", selected?.code)

        val tooFarPayload = JSONObject().put("ok", true).put("data", JSONObject()
            .put("hubs", JSONArray().put(JSONObject()
                .put("aliasId", 704).put("distance", 900).put("shopType", "SM"))))
        val tooFar = LentaMcpPublicCatalogAdapter(postJson = {
            rpcText(tooFarPayload)
        }).resolveStore(stores.single())
        assertNull(tooFar)
    }
}
