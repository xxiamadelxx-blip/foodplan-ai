package com.foodplan.ai

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.foodplan.domain.ListingAvailability
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.ShoppingNeed
import com.foodplan.domain.RetailerOfferChecks
import com.foodplan.domain.RetailerOfferMassEvidence
import com.foodplan.domain.RetailerBasketPricing
import com.foodplan.domain.PurchasePack
import com.foodplan.domain.PurchaseUnit
import java.io.IOException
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

    @Test fun transientTransportFailureRetriesReadOnlySearchWithBackoff() = runBlocking {
        var callCount = 0
        val waits = mutableListOf<Long>()
        val adapter = LentaMcpPublicCatalogAdapter(
            postJson = {
                callCount++
                if (callCount == 1) throw IOException("temporary network failure")
                response(JSONArray().put(item(32248, "Хлопья овсяные ЯСНО СОЛНЫШКО №2, 500г")))
            },
            waitBetweenCalls = { waits += it }
        )

        val result = adapter.scan(listOf(oats), "Санкт-Петербург", 704)

        assertTrue("A one-off network interruption must recover without inventing data",
            result.complete)
        assertEquals(2, callCount)
        assertEquals(listOf(1_000L), waits)
        assertEquals(1, result.productsByIngredient.getValue("oats").size)
    }

    @Test fun emptyPrimarySearchUsesNeutralSynonymAndCountsBothCalls() = runBlocking {
        val zucchini = ShoppingNeed(OfflineRecipes.ingredients.getValue("zucchini"), 500, 1)
        val queries = mutableListOf<String>()
        val waits = mutableListOf<Long>()
        val adapter = LentaMcpPublicCatalogAdapter(
            postJson = { request ->
                val query = request.getJSONObject("params").getJSONObject("arguments")
                    .getString("query")
                queries += query
                if (query == "кабачок") response(JSONArray())
                else response(JSONArray().put(item(17001,
                    "Кабачки ЛЕНТА FRESH, 600г", packageText = "600г",
                    url = "https://lenta.com/product/kabachki-600g-17001/")))
            },
            waitBetweenCalls = { waits += it }
        )

        val result = adapter.scan(listOf(zucchini), "Санкт-Петербург", 704)

        assertTrue(result.complete)
        assertEquals(1, result.queriedIngredients)
        assertEquals(2, result.searchRequests)
        assertEquals(listOf("кабачок", "кабачки"), queries)
        assertEquals(listOf(500L), waits)
        assertEquals(17001L, result.productsByIngredient.getValue("zucchini").single().id)
    }

    @Test fun countAndVolumePacksAreObservedWithoutBecomingGramOffers() = runBlocking {
        val eggNeed = ShoppingNeed(OfflineRecipes.ingredients.getValue("egg"), 120, 1)
        val oilNeed = ShoppingNeed(OfflineRecipes.ingredients.getValue("oil"), 30, 1)
        val products = JSONArray()
            .put(item(601, "Яйцо куриное 365 ДНЕЙ С1, 10шт", packageText = "10 шт",
                url = "https://lenta.com/product/egg-601/"))
            .put(item(602, "Масло подсолнечное ЛЕНТА, 900мл", packageText = "900 мл",
                url = "https://lenta.com/product/oil-602/"))
            .put(item(603, "Масло подсолнечное ЛЕНТА, 1л", packageText = "900 мл",
                url = "https://lenta.com/product/oil-603/"))
        val adapter = LentaMcpPublicCatalogAdapter(
            postJson = { request ->
                val params = request.getJSONObject("params")
                if (params.getString("name") == "storefront_products_search") {
                    val query = params.getJSONObject("arguments").getString("query")
                    assertTrue(query == "яйца куриные" || query == "масло подсолнечное")
                    response(products)
                } else response(JSONArray())
            },
            waitBetweenCalls = { }
        )

        val result = adapter.scan(listOf(eggNeed, oilNeed), "Санкт-Петербург", 704)
        val egg = result.productsByIngredient.getValue("egg").single()
        val oil = result.productsByIngredient.getValue("oil")
        val verifiedOil = oil.single { it.id == 602L }
        val conflictingOil = oil.single { it.id == 603L }

        assertEquals(PurchasePack(PurchaseUnit.PIECE, 10), egg.purchasePack)
        assertEquals(PurchasePack(PurchaseUnit.MILLILITRE, 900), verifiedOil.purchasePack)
        assertNull("Conflicting title/package amounts must not create a pack price",
            conflictingOil.purchasePack)
        assertTrue("Count/volume price must not be assigned a fabricated gram mass",
            adapter.toPackageOffers(result, "Санкт-Петербург", 1_000L).isEmpty())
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

    @Test fun firstPartyWeightDetailsUseRegularPriceWithoutCardAndCreateExactQuantum() = runBlocking {
        val appleNeed = ShoppingNeed(OfflineRecipes.ingredients.getValue("apple"), 650, 1)
        val apple = JSONObject().put("id", 305270L).put("name", "Яблоки Гала, весовые")
            .put("url", "https://lenta.com/product/yabloki-gala-ves-305270/")
            .put("price", 83.99).put("priceRegular", 83.99).put("priceType", "promo")
            .put("package", "Весовой товар").put("stock", 80)
        val detail = JSONObject().put("ok", true).put("data", JSONObject()
            .put("storeId", 704).put("item", JSONObject()
                .put("id", 305270L).put("name", "Яблоки Гала, весовые")
                .put("url", "https://lenta.com/product/yabloki-gala-ves-305270/")
                .put("isWeight", true).put("quantityUnit", "g").put("weightGrams", 700)
                .put("price", 70.00).put("priceRegular", 83.99).put("priceType", "card")
                .put("pricePerKg", 100.00).put("pricePerKgRegular", 119.99).put("stock", 80)
                .put("saleLimit", JSONObject().put("min", 1).put("max", 80).put("step", 1))))
        val adapter = LentaMcpPublicCatalogAdapter(postJson = { request ->
            when (request.getJSONObject("params").getString("name")) {
                "storefront_products_search" -> response(JSONArray().put(apple))
                "storefront_product_details" -> rpcText(detail)
                else -> error("unexpected MCP tool")
            }
        }, waitBetweenCalls = { })

        val result = adapter.scan(listOf(appleNeed), "Санкт-Петербург", 704)
        assertTrue(result.complete)
        val weighted = result.weighedProducts.single()
        assertEquals(700, weighted.packGrams)
        assertEquals(8_399L, weighted.priceKopeks)
        assertEquals(1L, weighted.minimumPacks)
        assertEquals(80L, weighted.maximumPacks)
        val offer = adapter.toPackageOffers(result, "Санкт-Петербург", 100_000).single()
        assertEquals(RetailerOfferMassEvidence.FIRST_PARTY_PRODUCT_DETAILS, offer.massEvidence)

        val basket = RetailerBasketPricing.estimate(listOf(appleNeed), listOf(offer),
            "Санкт-Петербург", "Лента", "1000", 101_000)
        assertEquals(1L, basket.lines.single().packages)
        assertEquals(50L, basket.lines.single().remainderGrams)
        assertEquals(8_399L, basket.lines.single().costKopeks)
    }

    @Test fun saleLimitStepIsAQuantityQuantumAndNotAWeightInGrams() = runBlocking {
        val appleNeed = ShoppingNeed(OfflineRecipes.ingredients.getValue("apple"), 650, 1)
        val apple = JSONObject().put("id", 305270L).put("name", "Яблоки Гала, весовые")
            .put("url", "https://lenta.com/product/yabloki-gala-ves-305270/")
            .put("price", 83.99).put("priceRegular", 83.99).put("priceType", "promo")
            .put("package", "Весовой товар").put("stock", 40)
        val detail = JSONObject().put("ok", true).put("data", JSONObject()
            .put("storeId", 704).put("item", JSONObject()
                .put("id", 305270L).put("name", "Яблоки Гала, весовые")
                .put("url", "https://lenta.com/product/yabloki-gala-ves-305270/")
                .put("isWeight", true).put("quantityUnit", "g").put("weightGrams", 700)
                .put("price", 83.99).put("priceRegular", 83.99).put("priceType", "promo")
                .put("pricePerKg", 119.99).put("pricePerKgRegular", 119.99).put("stock", 40)
                .put("saleLimit", JSONObject().put("min", 2).put("max", 40).put("step", 2))))
        val adapter = LentaMcpPublicCatalogAdapter(postJson = { request ->
            if (request.getJSONObject("params").getString("name") == "storefront_products_search")
                response(JSONArray().put(apple)) else rpcText(detail)
        }, waitBetweenCalls = { })
        val result = adapter.scan(listOf(appleNeed), "Санкт-Петербург", 704)
        val offer = adapter.toPackageOffers(result, "Санкт-Петербург", 100_000).single()
        assertEquals(1_400, offer.packGrams)
        assertEquals(16_798L, offer.priceKopeks)
        assertEquals(1L, offer.minPurchasablePacks)
        assertEquals(20L, offer.maxPurchasablePacks)
        val quote = RetailerBasketPricing.estimate(listOf(appleNeed), listOf(offer),
            "Санкт-Петербург", "Лента", "1000", 101_000).lines.single()
        assertEquals(1_400, quote.chosenPackGrams)
        assertEquals(750L, quote.remainderGrams)
    }

    @Test fun branchStockClampsWeightedSaleQuantaBeforeApplyingStep() = runBlocking {
        val appleNeed = ShoppingNeed(OfflineRecipes.ingredients.getValue("apple"), 650, 1)
        val apple = JSONObject().put("id", 305270L).put("name", "Яблоки Гала, весовые")
            .put("url", "https://lenta.com/product/yabloki-gala-ves-305270/")
            .put("price", 83.99).put("priceRegular", 83.99).put("priceType", "promo")
            .put("package", "Весовой товар").put("stock", 6)
        val detail = JSONObject().put("ok", true).put("data", JSONObject()
            .put("storeId", 704).put("item", JSONObject()
                .put("id", 305270L).put("name", "Яблоки Гала, весовые")
                .put("url", "https://lenta.com/product/yabloki-gala-ves-305270/")
                .put("isWeight", true).put("quantityUnit", "g").put("weightGrams", 700)
                .put("price", 83.99).put("priceRegular", 83.99).put("priceType", "promo")
                .put("pricePerKg", 119.99).put("pricePerKgRegular", 119.99).put("stock", 6)
                .put("saleLimit", JSONObject().put("min", 2).put("max", 40).put("step", 2))))
        val adapter = LentaMcpPublicCatalogAdapter(postJson = { request ->
            if (request.getJSONObject("params").getString("name") == "storefront_products_search")
                response(JSONArray().put(apple)) else rpcText(detail)
        }, waitBetweenCalls = { })

        val result = adapter.scan(listOf(appleNeed), "Санкт-Петербург", 704)
        val offer = adapter.toPackageOffers(result, "Санкт-Петербург", 100_000).single()
        assertEquals(1L, offer.minPurchasablePacks)
        assertEquals(3L, offer.maxPurchasablePacks)
    }

    @Test fun incompleteFirstWeightDetailsDoNotHideNextValidCandidate() = runBlocking {
        val appleNeed = ShoppingNeed(OfflineRecipes.ingredients.getValue("apple"), 650, 1)
        fun searchItem(id: Long) = JSONObject().put("id", id).put("name", "Яблоки Гала, весовые")
            .put("url", "https://lenta.com/product/yabloki-gala-ves-$id/")
            .put("price", 83.99).put("priceRegular", 83.99).put("priceType", "promo")
            .put("package", "Весовой товар").put("stock", 80)
        fun detail(id: Long) = JSONObject().put("ok", true).put("data", JSONObject()
            .put("storeId", 704).put("item", JSONObject()
                .put("id", id).put("name", "Яблоки Гала, весовые")
                .put("url", "https://lenta.com/product/yabloki-gala-ves-$id/")
                .put("isWeight", true).put("quantityUnit", "g").put("weightGrams", 700)
                .put("price", 83.99).put("priceRegular", 83.99).put("priceType", "promo")
                .put("pricePerKg", 119.99).put("pricePerKgRegular", 119.99).put("stock", 80)
                .put("saleLimit", JSONObject().put("min", 1).put("max", 80).put("step", 1))))
        var details = 0
        val adapter = LentaMcpPublicCatalogAdapter(postJson = { request ->
            when (request.getJSONObject("params").getString("name")) {
                "storefront_products_search" -> response(JSONArray()
                    .put(searchItem(305270)).put(searchItem(305271)))
                "storefront_product_details" -> rpcText(detail(if (details++ == 0) 999 else 305271))
                else -> error("unexpected MCP tool")
            }
        }, waitBetweenCalls = { })

        val result = adapter.scan(listOf(appleNeed), "Санкт-Петербург", 704)
        assertEquals(2, details)
        assertEquals(305271L, result.weighedProducts.single().id)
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
