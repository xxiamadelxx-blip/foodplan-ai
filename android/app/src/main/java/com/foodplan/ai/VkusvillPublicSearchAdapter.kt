package com.foodplan.ai

import com.foodplan.domain.NeutralRetailQueries
import com.foodplan.domain.CatalogValueParser
import com.foodplan.domain.ListingAvailability
import com.foodplan.domain.RetailerOffer
import com.foodplan.domain.RetailerProductMatcher
import com.foodplan.domain.ShoppingNeed
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup

/**
 * Automated on-device read-only public search. No AI, credentials or private APIs.
 * Does NOT follow product detail /goods/ pages (the retailer can disallow those).
 * Results are candidate references with visible per-kg references or exact
 * per-item package quotes when mass is printed on the card; never checkout,
 * allergy or stock proof.
 */
internal data class PublicSearchCandidate(
    val ingredientId: String,
    val publicProductId: String,
    val title: String,
    val publicUrl: String,
    /** Visible catalogue unit price only; never used as a pack or weekly quote. */
    val pricePerKgKopeks: Long? = null,
    val packageGrams: Int? = null,
    /** Exact visible per-item price only when the card title also gives pack mass. */
    val packagePriceKopeks: Long? = null,
    /** Search-result URL that visibly contained this card and its unit price. */
    val sourceSearchUrl: String? = null
)
internal data class PublicSearchDiscovery(
    val candidates: Map<String, List<PublicSearchCandidate>>,
    val queriedIngredients: Int,
    val totalIngredients: Int,
    val complete: Boolean,
    val message: String?
)

/** Convert only exact visible per-item + named-mass search cards into pack offers. */
internal fun PublicSearchDiscovery.toPackageOffers(
    city: String,
    observedAtEpochMs: Long
): List<RetailerOffer> {
    if (city.isBlank() || observedAtEpochMs < 0) return emptyList()
    return candidates.values.flatten()
        .distinctBy { it.ingredientId to it.publicProductId }
        .mapNotNull { candidate ->
            val grams = candidate.packageGrams ?: return@mapNotNull null
            val price = candidate.packagePriceKopeks ?: return@mapNotNull null
            val source = runCatching { URI(candidate.sourceSearchUrl.orEmpty()) }
                .getOrNull() ?: return@mapNotNull null
            val productUrl = runCatching { URI(candidate.publicUrl) }
                .getOrNull() ?: return@mapNotNull null
            if (source.scheme != "https" || source.host != "vkusvill.ru" ||
                source.port != -1 || source.userInfo != null ||
                source.path != "/search/" || source.rawQuery?.startsWith("q=") != true ||
                source.rawFragment != null || productUrl.scheme != "https" ||
                productUrl.host != "vkusvill.ru" || productUrl.port != -1 ||
                productUrl.userInfo != null || productUrl.rawQuery != null ||
                productUrl.rawFragment != null ||
                !Regex("""^/goods/[a-z0-9-]+-[0-9]+/$""").matches(productUrl.path) ||
                grams !in 1..50_000 || price !in 1L..10_000_000L ||
                CatalogValueParser.packageGrams(candidate.title) != grams ||
                !RetailerProductMatcher.matchesPriceIngredient(candidate.ingredientId, candidate.title)
            ) return@mapNotNull null
            RetailerOffer(
                ingredientId = candidate.ingredientId,
                storeName = "ВкусВилл",
                city = city.trim(),
                productName = candidate.title,
                productUrl = candidate.publicUrl,
                packGrams = grams,
                priceKopeks = price,
                observedAtEpochMs = observedAtEpochMs,
                addressSelectedByUser = false,
                availability = ListingAvailability.UNKNOWN
            )
        }
}

/** Fail-closed reader for the retailer's explicit public-search robots rule. */
internal class VkusvillRobotsPolicy private constructor(
    private val rules: List<Pair<Boolean, String>>,
    val delayMs: Long
) {
    fun allows(requestTarget: String): Boolean {
        if (!requestTarget.startsWith("/search/?q=") ||
            requestTarget.contains('#') || requestTarget.contains('\\')) return false
        var bestSpecificity = -1
        var allowed = false
        for ((allow, rawPattern) in rules) {
            if (rawPattern.isEmpty()) continue
            val anchored = rawPattern.endsWith("$")
            val pattern = if (anchored) rawPattern.dropLast(1) else rawPattern
            val regex = buildString {
                append('^')
                for (character in pattern) {
                    if (character == '*') append(".*")
                    else append(Regex.escape(character.toString()))
                }
                if (anchored) append('$')
            }
            if (Regex(regex).containsMatchIn(requestTarget)) {
                val specificity = pattern.replace("*", "").length
                if (specificity > bestSpecificity ||
                    specificity == bestSpecificity && allow) {
                    bestSpecificity = specificity
                    allowed = allow
                }
            }
        }
        // This product discovery endpoint is used only when robots explicitly
        // permits this exact query path; a default allow is not sufficient.
        return bestSpecificity >= 0 && allowed
    }

    companion object {
        fun parse(data: ByteArray): VkusvillRobotsPolicy? {
            if (data.isEmpty() || data.size > 100_000) return null
            val text = data.toString(Charsets.UTF_8)
            if ('\uFFFD' in text) return null
            data class Group(
                val agents: MutableList<String> = mutableListOf(),
                val rules: MutableList<Pair<Boolean, String>> = mutableListOf(),
                var delaySeconds: Double = 2.0,
                var hasDirectives: Boolean = false
            )
            val groups = mutableListOf<Group>()
            var group = Group()
            for (line in text.lineSequence()) {
                val row = line.substringBefore('#').trim()
                val colon = row.indexOf(':')
                if (colon < 0) continue
                val field = row.substring(0, colon).trim().lowercase()
                val value = row.substring(colon + 1).trim()
                when (field) {
                    "user-agent" -> {
                        if (group.hasDirectives && group.agents.isNotEmpty()) {
                            groups += group
                            group = Group()
                        }
                        group.agents += value.lowercase()
                    }
                    "allow", "disallow" -> if (group.agents.isNotEmpty()) {
                        if (value.isNotEmpty()) group.rules += (field == "allow") to value
                        group.hasDirectives = true
                    }
                    "crawl-delay" -> if (group.agents.isNotEmpty()) {
                        val delay = value.toDoubleOrNull() ?: return null
                        if (!delay.isFinite() || delay !in 0.0..60.0) return null
                        group.delaySeconds = maxOf(group.delaySeconds, delay)
                        group.hasDirectives = true
                    }
                }
            }
            if (group.agents.isNotEmpty()) groups += group
            val wildcardGroups = groups.filter { "*" in it.agents }
            if (wildcardGroups.isEmpty()) return null
            val delay = maxOf(2.0, wildcardGroups.maxOf { it.delaySeconds })
            return VkusvillRobotsPolicy(wildcardGroups.flatMap { it.rules },
                (delay * 1000).toLong())
        }
    }
}

/** Injectable HTTP and delay are for independent Android tests; real scanner respects robots. */
internal class VkusvillPublicSearchAdapter(
    private val fetch: suspend (String) -> ByteArray = ::fetchAllowedPublicPage,
    private val waitBeforeRequest: suspend (Long) -> Unit = { delay(it) }
) {
    private val base = "https://vkusvill.ru"
    private val robotsUrl = "$base/robots.txt"
    private val skuPath = Regex("^/goods/[a-z0-9-]+-(\\d+)/$")
    private val pricePerKg = Regex(
        """^([0-9]{1,3}(?:[\s\u00a0\u2009\u202f][0-9]{3})*|[0-9]{1,7})(?:[.,][0-9]{1,2})?\s*₽\s*/\s*кг$""",
        RegexOption.IGNORE_CASE
    )
    private val pricePerItem = Regex(
        """^([0-9]{1,3}(?:[\s\u00a0\u2009\u202f][0-9]{3})*|[0-9]{1,7})(?:[.,][0-9]{1,2})?\s*₽\s*/\s*шт\.?$""",
        RegexOption.IGNORE_CASE
    )
    private val maxHtmlSize = 3_000_000

    private fun isVisible(element: org.jsoup.nodes.Element): Boolean {
        var node: org.jsoup.nodes.Element? = element
        while (node != null) {
            if (node.hasAttr("hidden") || node.attr("aria-hidden") == "true") return false
            if (node.tagName() in setOf("script", "style", "template", "del", "s", "strike"))
                return false
            if (node.className().split(Regex("\\s+")).any {
                    it.lowercase() in setOf("hidden", "d-none", "is-hidden", "visually-hidden", "sr-only")
                }) return false
            val style = node.attr("style").replace(" ", "").lowercase()
            if ("display:none" in style || "visibility:hidden" in style) return false
            if (node.className().split(Regex("\\s+")).any {
                    it.contains("old-price", ignoreCase = true) ||
                        it.contains("price-old", ignoreCase = true)
                }) return false
            node = node.parent()
        }
        return true
    }

    private fun productCard(element: org.jsoup.nodes.Element): org.jsoup.nodes.Element? {
        var node: org.jsoup.nodes.Element? = element
        while (node != null) {
            if ("ProductCard" in node.className().split(Regex("\\s+"))) return node
            node = node.parent()
        }
        return null
    }

    private fun visiblePricePerKg(card: org.jsoup.nodes.Element): Long? {
        val text = visiblePriceText(card) ?: return null
        if (!pricePerKg.matches(text)) return null
        return parseVisiblePrice(text)
    }

    private fun visiblePackagePrice(card: org.jsoup.nodes.Element, packGrams: Int?): Long? {
        if (packGrams == null) return null
        val text = visiblePriceText(card) ?: return null
        if (!pricePerItem.matches(text)) return null
        return parseVisiblePrice(text)
    }

    private fun visiblePriceText(card: org.jsoup.nodes.Element): String? = card
        .select(".ProductCard__price .Price--label")
        .firstOrNull { isVisible(it) }
        ?.text()?.replace(Regex("\\s+"), " ")?.trim()

    private fun parseVisiblePrice(text: String): Long? =
        CatalogValueParser.parseDisplayedRubles(text.substringBefore("₽").trim())
            ?.takeIf { it in 1L..10_000_000L }

    suspend fun scan(shopping: List<ShoppingNeed>): PublicSearchDiscovery {
        val ordered = NeutralRetailQueries.fromShopping(shopping)
            .distinctBy { it.ingredientId }
            .let { needs ->
                listOfNotNull(needs.firstOrNull { it.ingredientId == "chicken" }) +
                    needs.filterNot { it.ingredientId == "chicken" }
                        .sortedBy { it.ingredientId }
            }
        if (ordered.isEmpty()) return PublicSearchDiscovery(emptyMap(), 0, 0, true, null)
        val output = linkedMapOf<String, List<PublicSearchCandidate>>()
        val policyBytes = try { fetch(robotsUrl) } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return PublicSearchDiscovery(output, 0, ordered.size, false,
                "Магазин сейчас не предоставил доступ к своему поиску.")
        }
        val policy = VkusvillRobotsPolicy.parse(policyBytes)
            ?: return PublicSearchDiscovery(output, 0, ordered.size, false,
                "Автоматический поиск ограничен правилами магазина.")
        var attempted = 0
        for (need in ordered) {
            val url = "$base/search/?q=" + URLEncoder.encode(need.searchTerms.first(), "UTF-8")
            val target = URI(url).rawPath + "?" + URI(url).rawQuery
            if (!policy.allows(target)) return PublicSearchDiscovery(
                output, attempted, ordered.size, false,
                "Правила магазина не разрешают этот поисковый запрос.")
            waitBeforeRequest(policy.delayMs)
            val raw = try { fetch(url) } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                return PublicSearchDiscovery(output, attempted, ordered.size, false,
                    "Не удалось получить все предложения магазина. Цены не подтверждены.")
            }
            attempted++
            if (raw.size > maxHtmlSize) {
                return PublicSearchDiscovery(output, attempted, ordered.size, false,
                    "Ответ магазина слишком большой для безопасной обработки.")
            }
            val doc = Jsoup.parse(raw.toString(Charsets.UTF_8), base)
            val text = doc.body().text().lowercase()
            if (listOf("captcha", "access denied", "verify you are human",
                    "checking your browser", "доступ ограничен",
                    "проверьте, что вы не робот", "подозрительная активность")
                    .any { it in text }) {
                return PublicSearchDiscovery(output, attempted, ordered.size, false,
                    "Магазин ограничил автоматический поиск. Остальные запросы остановлены.")
            }
            val distinct = linkedMapOf<String, PublicSearchCandidate>()
            val ambiguousIds = mutableSetOf<String>()
            var readableProductLinks = 0
            for (anchor in doc.select("a[href]")) {
                val target = parseSkuLink(anchor.attr("href")) ?: continue
                val id = skuPath.matchEntire(target.path)?.groupValues?.get(1) ?: continue
                val name = anchor.text().replace(Regex("\\s+"), " ").trim()
                if (name.length !in 5..250) continue
                // A 200 response might be maintenance/login/placeholder HTML.
                // Seeing an official product link with visible title is a minimum
                // search-page structural check, not proof of any SKU properties.
                readableProductLinks++
                if (id in ambiguousIds) continue
                if (!RetailerProductMatcher.matchesIngredient(need.ingredientId, name))
                    continue
                val card = productCard(anchor)
                val packageGrams = CatalogValueParser.packageGrams(name)
                val candidate = PublicSearchCandidate(
                    need.ingredientId, id, name, base + target.path,
                    card?.let(::visiblePricePerKg), packageGrams,
                    card?.let { visiblePackagePrice(it, packageGrams) }, url
                )
                if (id in distinct && distinct[id]?.title != name) {
                    distinct.remove(id)
                    ambiguousIds.add(id)
                } else if (id !in distinct && distinct.size < 50) {
                    distinct[id] = candidate
                }
            }
            if (readableProductLinks == 0) {
                // Do not label an arbitrary HTTP 200 placeholder as a complete
                // retailer scan. Keep earlier successful categories as partial
                // candidates, without inventing missing product prices.
                return PublicSearchDiscovery(output, attempted, ordered.size, false,
                    "Поиск магазина вернул страницу без читаемых карточек товаров. " +
                        "Список неполный; цены и наличие неизвестны.")
            }
            output[need.ingredientId] = distinct.values.sortedWith(
                compareBy<PublicSearchCandidate> { it.title }.thenBy { it.publicProductId }
            )
        }
        return PublicSearchDiscovery(output, attempted, ordered.size, true, null)
    }

    private fun parseSkuLink(link: String): URI? {
        if (link.isBlank() || link.contains('\\') || link.contains('@')) return null
        val uri = try { URI(base).resolve(link) } catch (_: Exception) { return null }
        if (uri.scheme != "https" || uri.host != "vkusvill.ru" ||
            uri.port != -1 || uri.userInfo != null ||
            uri.rawQuery != null || uri.rawFragment != null) return null
        if (!skuPath.matches(uri.path)) return null
        return uri
    }

}

private suspend fun fetchAllowedPublicPage(url: String): ByteArray = withContext(Dispatchers.IO) {
    val uri = URI(url)
    val path = uri.path
    if (uri.scheme != "https" || uri.host != "vkusvill.ru" ||
        uri.port != -1 || uri.userInfo != null ||
        !(path == "/robots.txt" && uri.query == null ||
          path == "/search/" && uri.rawQuery?.startsWith("q=") == true))
        throw IllegalArgumentException("Only official robots and public search are permitted")
    val conn = URL(url).openConnection() as HttpURLConnection
    try {
        conn.instanceFollowRedirects = false
        conn.connectTimeout = 12_000
        conn.readTimeout = 12_000
        conn.setRequestProperty("User-Agent", "FoodPlanAI-public-search-audit/0.1 (read-only)")
        if (conn.responseCode != 200) throw IllegalStateException("Public endpoint unavailable")
        val buffer = ByteArray(8192)
        val output = ByteArrayOutputStream()
        val max = if (path == "/robots.txt") 100_000 else 3_000_000
        conn.inputStream.use { stream ->
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                if (output.size() + count > max)
                    throw IllegalStateException("Public response size limit exceeded")
                output.write(buffer, 0, count)
            }
        }
        output.toByteArray()
    } finally {
        conn.disconnect()
    }
}
