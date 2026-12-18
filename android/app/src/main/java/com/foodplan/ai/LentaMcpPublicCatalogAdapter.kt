package com.foodplan.ai

import com.foodplan.domain.CatalogValueParser
import com.foodplan.domain.ListingAvailability
import com.foodplan.domain.NeutralRetailQueries
import com.foodplan.domain.RetailerOffer
import com.foodplan.domain.RetailerOfferMassEvidence
import com.foodplan.domain.RetailerProductMatcher
import com.foodplan.domain.PurchasePack
import com.foodplan.domain.ShoppingNeed
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.math.BigDecimal
import java.math.RoundingMode
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class LentaPublicProduct(
    val ingredientId: String,
    val id: Long,
    val name: String,
    val url: String,
    val packageGrams: Int?,
    val priceKopeks: Long?,
    val stock: Int?,
    /** Independently matching count/volume package; never treated as grams. */
    val purchasePack: PurchasePack? = null
)

/** First-party detail proving the sale weight and quantity quanta for a weighed SKU. */
data class LentaWeightedProduct(
    val ingredientId: String,
    val id: Long,
    val name: String,
    val url: String,
    val packGrams: Int,
    val priceKopeks: Long,
    val minimumPacks: Long,
    val maximumPacks: Long,
    val stock: Int?
)

data class LentaPublicSearchResult(
    val productsByIngredient: Map<String, List<LentaPublicProduct>>,
    val queriedIngredients: Int,
    val totalIngredients: Int,
    val complete: Boolean,
    val message: String?,
    val selectedStoreAliasId: Long? = null,
    val weighedProducts: List<LentaWeightedProduct> = emptyList(),
    /** Total first-party search calls, including a fallback synonym search. */
    val searchRequests: Int = 0
)

data class LentaStoreDirectoryEntry(
    val code: String,
    val city: String,
    val address: String,
    val type: String
)

data class SelectedLentaStore(
    val aliasId: Long,
    val code: String,
    val city: String,
    val address: String
)

/**
 * Read-only client for Lenta Tech's officially published MCP storefront.
 * It invokes only storefront_products_search; it does not read a user profile,
 * create a cart link, or use login credentials. Exact pack prices are created
 * only when both the listed package and product title expose the same mass.
 */
internal class LentaMcpPublicCatalogAdapter(
    private val postJson: suspend (JSONObject) -> JSONObject = ::postLentaMcpJson,
    private val waitBetweenCalls: suspend (Long) -> Unit = { delay(it) }
) {
    private val productUrlPattern = Regex("""^https://lenta\.com/product/[a-z0-9-]+-([0-9]+)/?$""")
    private val maxToolTextChars = 1_000_000
    private companion object {
        const val MAX_WEIGHT_DETAIL_CANDIDATES = 3
        const val MAX_TRANSPORT_ATTEMPTS = 3
    }

    /** List public city stores; query can narrow the official address search. */
    suspend fun listStores(city: String, query: String = "", page: Int = 1): List<LentaStoreDirectoryEntry> {
        if (city.isBlank() || page !in 1..100) return emptyList()
        val args = JSONObject().put("city", city.trim()).put("page", page)
        if (query.isNotBlank()) args.put("query", query.trim().take(120))
        val payload = try {
            callTool(101, "storefront_stores_list", args)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            return emptyList()
        }
        if (!payload.optBoolean("ok")) return emptyList()
        val items = payload.optJSONObject("data")?.optJSONArray("items") ?: return emptyList()
        return (0 until items.length()).mapNotNull { index ->
            val item = items.optJSONObject(index) ?: return@mapNotNull null
            val code = item.optString("id").trim()
            val itemCity = item.optString("city").trim()
            val address = item.optString("address").trim()
            val type = item.optString("type").trim().lowercase()
            if (code.isBlank() || itemCity.isBlank() || address.isBlank() ||
                !itemCity.equals(city.trim(), ignoreCase = true) ||
                type !in setOf("supermarket", "hypermarket", "econom", "zoo", "alcohol", "al"))
                null
            else LentaStoreDirectoryEntry(code, itemCity, address, type)
        }.distinctBy { it.code }.take(10)
    }

    /** Resolve the selected public shop address to the alias required by the catalog tool. */
    suspend fun resolveStore(entry: LentaStoreDirectoryEntry): SelectedLentaStore? {
        if (entry.city.isBlank() || entry.address.isBlank() || entry.code.isBlank()) return null
        val payload = try {
            callTool(102, "storefront_resolve_store",
                JSONObject().put("address", "${entry.address}, ${entry.city}"))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            return null
        }
        if (!payload.optBoolean("ok")) return null
        val hubs = payload.optJSONObject("data")?.optJSONArray("hubs") ?: return null
        val expectedTypes = when (entry.type) {
            "supermarket" -> setOf("SM", "MM")
            "hypermarket" -> setOf("HM")
            "econom" -> setOf("EC")
            "zoo" -> setOf("ZO")
            "alcohol", "al" -> setOf("AL")
            else -> emptySet()
        }
        val match = (0 until hubs.length()).mapNotNull { index ->
            val hub = hubs.optJSONObject(index) ?: return@mapNotNull null
            val aliasId = hub.optLong("aliasId", -1L)
            val distance = hub.optInt("distance", Int.MAX_VALUE)
            val type = hub.optString("shopType")
            if (aliasId <= 0L || distance !in 0..250 || type !in expectedTypes) null
            else Triple(aliasId, distance, hub.optString("address").trim())
        }.minByOrNull { it.second } ?: return null
        return SelectedLentaStore(match.first, entry.code, entry.city, match.third.ifBlank { entry.address })
    }

    private suspend fun callTool(id: Int, name: String, arguments: JSONObject): JSONObject {
        val response = postJsonWithRetry(JSONObject()
            .put("jsonrpc", "2.0").put("id", id).put("method", "tools/call")
            .put("params", JSONObject().put("name", name).put("arguments", arguments)))
        val result = response.optJSONObject("result") ?: error("MCP tool response missing")
        if (result.optBoolean("isError")) error("MCP tool returned error")
        val content = result.optJSONArray("content") ?: error("MCP tool content missing")
        val text = content.optJSONObject(0)?.optString("text")
            ?.takeIf { it.isNotBlank() && it.length <= maxToolTextChars }
            ?: error("MCP tool response is not a bounded text result")
        return JSONObject(text)
    }

    /** Retry only transport failures; malformed or mismatched catalog data still fails closed. */
    private suspend fun postJsonWithRetry(payload: JSONObject): JSONObject {
        var lastFailure: Exception? = null
        repeat(MAX_TRANSPORT_ATTEMPTS) { attempt ->
            try {
                return postJson(payload)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                if (!isRetryableTransportFailure(failure) ||
                    attempt == MAX_TRANSPORT_ATTEMPTS - 1) throw failure
                lastFailure = failure
                waitBetweenCalls(1_000L shl attempt)
            }
        }
        throw lastFailure ?: IOException("Lenta MCP transport failed")
    }

    private fun isRetryableTransportFailure(failure: Exception): Boolean = when (failure) {
        is LentaMcpHttpException -> failure.statusCode == 408 || failure.statusCode == 429 ||
            failure.statusCode in 500..599
        is IOException -> true
        else -> false
    }

    suspend fun scan(
        shopping: List<ShoppingNeed>,
        city: String,
        storeAliasId: Long
    ): LentaPublicSearchResult {
        if (city.isBlank() || storeAliasId <= 0L) {
            return LentaPublicSearchResult(emptyMap(), 0, 0, false,
                "Для магазина Лента выберите город и конкретный магазин.")
        }
        val ordered = NeutralRetailQueries.fromShopping(shopping)
            .distinctBy { it.ingredientId }
            .sortedBy { it.ingredientId }
        if (ordered.isEmpty()) return LentaPublicSearchResult(emptyMap(), 0, 0, true, null, storeAliasId)

        val output = linkedMapOf<String, List<LentaPublicProduct>>()
        var searchRequests = 0
        for ((index, need) in ordered.withIndex()) {
            var ingredientProducts = emptyList<LentaPublicProduct>()
            for ((termIndex, term) in need.searchTerms.withIndex()) {
                if (index > 0 || termIndex > 0) waitBetweenCalls(500L)
                val response = try {
                    postJsonWithRetry(JSONObject()
                        .put("jsonrpc", "2.0")
                        .put("id", searchRequests + 1)
                        .put("method", "tools/call")
                        .put("params", JSONObject()
                            .put("name", "storefront_products_search")
                            .put("arguments", JSONObject()
                                .put("query", term)
                                .put("storeId", storeAliasId)
                                .put("channel", "lo")
                                .put("page", 1))))
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    return LentaPublicSearchResult(output, index, ordered.size, false,
                        "Каталог Ленты не ответил на все запросы; неполные цены не считаются итогом недели.")
                }
                searchRequests++
                val responseResult = response.optJSONObject("result")
                if (responseResult == null || responseResult.optBoolean("isError")) {
                    return LentaPublicSearchResult(output, index + 1, ordered.size, false,
                        "Каталог Ленты не подтвердил данные для выбранного магазина.")
                }
                val toolText = responseResult.optJSONArray("content")?.firstOrNullObject()
                    ?.optString("text")?.takeIf { it.isNotBlank() && it.length <= maxToolTextChars }
                    ?: return LentaPublicSearchResult(output, index + 1, ordered.size, false,
                        "Каталог Ленты вернул ответ, который нельзя безопасно разобрать.")
                val payload = runCatching { JSONObject(toolText) }.getOrNull()
                    ?: return LentaPublicSearchResult(output, index + 1, ordered.size, false,
                        "Каталог Ленты вернул ответ, который нельзя безопасно разобрать.")
                val data = payload.optJSONObject("data")
                if (!payload.optBoolean("ok") || data == null ||
                    data.optLong("storeId", -1L) != storeAliasId) {
                    return LentaPublicSearchResult(output, index + 1, ordered.size, false,
                        "Каталог Ленты не подтвердил выбранный магазин.")
                }
                val parsed = mutableListOf<LentaPublicProduct>()
                val items = data.optJSONArray("items") ?: JSONArray()
                for (position in 0 until items.length()) {
                    val item = items.optJSONObject(position) ?: continue
                    val id = item.optLong("id", -1L).takeIf { it > 0L } ?: continue
                    val name = item.optString("name").trim()
                    if (name.length !in 5..250 ||
                        !RetailerProductMatcher.matchesPriceIngredient(need.ingredientId, name)) continue
                    val url = item.optString("url")
                    val urlMatch = productUrlPattern.matchEntire(url) ?: continue
                    if (urlMatch.groupValues[1].toLongOrNull() != id) continue
                    val titleGrams = CatalogValueParser.packageGrams(name)
                    val packageLabel = item.optString("package")
                    val listedPackageGrams = CatalogValueParser.packageGrams(packageLabel)
                    val exactMass = titleGrams?.takeIf { listedPackageGrams == it }
                    val exactUnitPack = if (exactMass == null)
                        CatalogValueParser.purchasePack(name, packageLabel) else null
                    val rawPrice = when (item.optString("priceType")) {
                        // price is loyalty-card-only; no card is assumed for users.
                        "card" -> item.opt("priceRegular")
                        else -> item.opt("price")
                    }
                    val price = parseRublesKopeks(rawPrice)
                    val stockValue = item.opt("stock")
                    val stock = when (stockValue) {
                        is Number -> stockValue.toInt().takeIf { it >= 0 }
                        is String -> stockValue.toIntOrNull()?.takeIf { it >= 0 }
                        else -> null
                    }
                    parsed += LentaPublicProduct(need.ingredientId, id, name, url,
                        exactMass, price, stock, exactUnitPack)
                }
                ingredientProducts = parsed.distinctBy { it.id }.take(50)
                if (ingredientProducts.isNotEmpty()) break
            }
            output[need.ingredientId] = ingredientProducts
        }
        val weighed = mutableListOf<LentaWeightedProduct>()
        var detailIndex = 0
        for (need in ordered) {
            // Search order does not guarantee that the first loose item has
            // complete sale metadata. Probe a small bounded set and accept
            // only a detail record that validates the exact search result.
            val candidates = output[need.ingredientId].orEmpty()
                .filter {
                    it.packageGrams == null && CatalogValueParser.packageGrams(it.name) == null
                }.take(MAX_WEIGHT_DETAIL_CANDIDATES)
            for (candidate in candidates) {
                waitBetweenCalls(500L)
                val payload = try {
                    callTool(1_000 + detailIndex++, "storefront_product_details",
                        JSONObject().put("id", candidate.id).put("storeId", storeAliasId)
                            .put("channel", "lo"))
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    continue
                }
                val parsed = parseWeighedProductDetail(payload, need.ingredientId,
                    candidate, storeAliasId) ?: continue
                weighed += parsed
                break
            }
        }
        return LentaPublicSearchResult(output, ordered.size, ordered.size, true, null,
            storeAliasId, weighed, searchRequests)
    }

    fun toPackageOffers(
        result: LentaPublicSearchResult,
        city: String,
        observedAtEpochMs: Long
    ): List<RetailerOffer> {
        if (city.isBlank() || observedAtEpochMs < 0L || !result.complete ||
            result.selectedStoreAliasId == null) return emptyList()
        val packageOffers = result.productsByIngredient.values.flatten()
            .distinctBy { it.ingredientId to it.id }
            .mapNotNull { product ->
                val grams = product.packageGrams ?: return@mapNotNull null
                val price = product.priceKopeks ?: return@mapNotNull null
                if (grams !in 1..50_000 || price !in 1L..10_000_000L ||
                    CatalogValueParser.packageGrams(product.name) != grams ||
                    !RetailerProductMatcher.matchesPriceIngredient(product.ingredientId, product.name))
                    return@mapNotNull null
                RetailerOffer(
                    ingredientId = product.ingredientId,
                    storeName = "Лента",
                    city = city.trim(),
                    productName = product.name,
                    productUrl = product.url,
                    packGrams = grams,
                    priceKopeks = price,
                    observedAtEpochMs = observedAtEpochMs,
                    addressSelectedByUser = false,
                    availability = when (product.stock) {
                        null -> ListingAvailability.UNKNOWN
                        0 -> ListingAvailability.OUT_OF_STOCK
                        else -> ListingAvailability.IN_STOCK
                    },
                    storeLocationId = result.selectedStoreAliasId?.toString()
                )
            }
        val weighedOffers = result.weighedProducts.mapNotNull { product ->
            if (product.packGrams !in 1..50_000 || product.priceKopeks !in 1L..10_000_000L ||
                product.minimumPacks < 1L || product.maximumPacks < product.minimumPacks ||
                CatalogValueParser.packageGrams(product.name) != null ||
                !RetailerProductMatcher.matchesPriceIngredient(product.ingredientId, product.name))
                return@mapNotNull null
            RetailerOffer(
                ingredientId = product.ingredientId,
                storeName = "Лента",
                city = city.trim(),
                productName = product.name,
                productUrl = product.url,
                packGrams = product.packGrams,
                priceKopeks = product.priceKopeks,
                observedAtEpochMs = observedAtEpochMs,
                addressSelectedByUser = false,
                availability = when (product.stock) {
                    null -> ListingAvailability.UNKNOWN
                    0 -> ListingAvailability.OUT_OF_STOCK
                    else -> ListingAvailability.IN_STOCK
                },
                storeLocationId = result.selectedStoreAliasId?.toString(),
                massEvidence = RetailerOfferMassEvidence.FIRST_PARTY_PRODUCT_DETAILS,
                minPurchasablePacks = product.minimumPacks,
                maxPurchasablePacks = product.maximumPacks
            )
        }
        return (packageOffers + weighedOffers).distinctBy { it.ingredientId to it.productUrl }
    }

    private fun parseWeighedProductDetail(
        payload: JSONObject,
        ingredientId: String,
        searchProduct: LentaPublicProduct,
        storeAliasId: Long
    ): LentaWeightedProduct? {
        if (!payload.optBoolean("ok")) return null
        val data = payload.optJSONObject("data") ?: return null
        if (data.optLong("storeId", -1L) != storeAliasId) return null
        val item = data.optJSONObject("item") ?: return null
        if (item.optLong("id", -1L) != searchProduct.id ||
            item.optString("name").trim() != searchProduct.name ||
            item.optString("url") != searchProduct.url ||
            !item.optBoolean("isWeight") || item.optString("quantityUnit") != "g") return null
        if (CatalogValueParser.packageGrams(searchProduct.name) != null) return null
        if (!RetailerProductMatcher.matchesPriceIngredient(ingredientId, searchProduct.name)) return null

        val weightGrams = item.optInt("weightGrams", -1)
            .takeIf { it in 1..50_000 } ?: return null
        val saleLimit = item.optJSONObject("saleLimit") ?: return null
        val minQuanta = saleLimit.optInt("min", -1).takeIf { it > 0 } ?: return null
        val maxQuanta = saleLimit.optInt("max", -1).takeIf { it >= minQuanta } ?: return null
        val stepQuanta = saleLimit.optInt("step", -1).takeIf { it > 0 } ?: return null
        val minimumPacks = (minQuanta.toLong() + stepQuanta - 1L) / stepQuanta
        val totalStockQuanta = item.optInt("stock", -1).takeIf { it >= 0 }
        val availableQuanta = minOf(maxQuanta, totalStockQuanta ?: maxQuanta)
        val maximumPacks = availableQuanta.toLong() / stepQuanta
        if (maximumPacks < minimumPacks) return null
        val packGrams = weightGrams.toLong() * stepQuanta
        if (packGrams !in 1L..50_000L) return null

        val priceType = item.optString("priceType")
        val perQuantumPrice = parseRublesKopeks(
            if (priceType == "card") item.opt("priceRegular") else item.opt("price")
        ) ?: return null
        val perKgPrice = parseRublesKopeks(
            if (priceType == "card") item.opt("pricePerKgRegular") else item.opt("pricePerKg")
        ) ?: return null
        val perKgQuantumPrice = BigDecimal(perKgPrice).multiply(BigDecimal(weightGrams))
            .divide(BigDecimal(1_000), 0, RoundingMode.HALF_UP).longValueExact()
        if (kotlin.math.abs(perKgQuantumPrice - perQuantumPrice) > 1L) return null
        val packPrice = Math.multiplyExact(perQuantumPrice, stepQuanta.toLong())
        if (packPrice !in 1L..10_000_000L) return null

        return LentaWeightedProduct(
            ingredientId = ingredientId,
            id = searchProduct.id,
            name = searchProduct.name,
            url = searchProduct.url,
            packGrams = packGrams.toInt(),
            priceKopeks = packPrice,
            minimumPacks = minimumPacks,
            maximumPacks = maximumPacks,
            stock = totalStockQuanta?.let { availableQuanta / stepQuanta }
        )
    }

    private fun parseRublesKopeks(raw: Any?): Long? {
        val decimal = when (raw) {
            is Number -> runCatching { BigDecimal(raw.toString()) }.getOrNull()
            is String -> runCatching { BigDecimal(raw.trim()) }.getOrNull()
            else -> null
        } ?: return null
        if (decimal <= BigDecimal.ZERO || decimal > BigDecimal("100000")) return null
        return runCatching {
            decimal.movePointRight(2).setScale(0, RoundingMode.UNNECESSARY).longValueExact()
        }.getOrNull()
    }
}

private fun JSONArray.firstOrNullObject(): JSONObject? = optJSONObject(0)

private class LentaMcpHttpException(val statusCode: Int) :
    IOException("Lenta MCP HTTP $statusCode")

private suspend fun postLentaMcpJson(payload: JSONObject): JSONObject = withContext(Dispatchers.IO) {
    val connection = (URL("https://mcp.lenta.com/mcp").openConnection() as HttpURLConnection)
    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 10_000
        connection.readTimeout = 20_000
        connection.instanceFollowRedirects = false
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("MCP-Protocol-Version", "2025-03-26")
        connection.setRequestProperty("User-Agent", "FoodPlanAI/0.4 read-only catalog")
        val body = payload.toString().toByteArray(Charsets.UTF_8)
        require(body.size <= 16_384) { "MCP request too large" }
        connection.outputStream.use { it.write(body) }
        val responseCode = connection.responseCode
        if (responseCode !in 200..299) throw LentaMcpHttpException(responseCode)
        require(connection.contentType?.substringBefore(';')
            ?.equals("application/json", ignoreCase = true) == true) {
            "Unexpected Lenta MCP content type"
        }
        val output = ByteArrayOutputStream()
        connection.inputStream.use { input ->
            val buffer = ByteArray(4096)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                require(output.size() + count <= 1_000_000) { "MCP response too large" }
                output.write(buffer, 0, count)
            }
        }
        JSONObject(output.toByteArray().toString(Charsets.UTF_8))
    } finally {
        connection.disconnect()
    }
}
