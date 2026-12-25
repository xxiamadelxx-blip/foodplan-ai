package com.foodplan.domain

import kotlin.math.ceil

enum class ListingAvailability { IN_STOCK, OUT_OF_STOCK, UNKNOWN }
enum class RetailerOfferMassEvidence { TITLE_AND_CATALOG_PACKAGE, FIRST_PARTY_PRODUCT_DETAILS }

/**
 * Prices captured from a visible retailer catalogue page in an Android WebView.
 * They are public display observations, NOT price/stock at final checkout.
 * These are approximate chain catalogue prices, not address-specific quotes.
 * A shop/delivery address is not required for a weekly spending estimate.
 */
data class RetailerOffer(
    val ingredientId: String,
    val storeName: String,
    val city: String,
    val productName: String,
    val productUrl: String,
    val packGrams: Int,
    val priceKopeks: Long,
    val observedAtEpochMs: Long,
    /** Legacy storage field only; chain-wide price estimates do not require an address. */
    val addressSelectedByUser: Boolean,
    val availability: ListingAvailability = ListingAvailability.UNKNOWN,
    val ratingStars: Double? = null,
    val reviewCount: Int? = null,
    /** Public store alias used by retailer APIs; null for chain-wide observations. */
    val storeLocationId: String? = null,
    /** Product-detail mass is accepted only for the first-party Lenta adapter. */
    val massEvidence: RetailerOfferMassEvidence =
        RetailerOfferMassEvidence.TITLE_AND_CATALOG_PACKAGE,
    /** Minimum whole sale increments implied by the first-party saleLimit. */
    val minPurchasablePacks: Long? = null,
    /** Maximum whole sale increments implied by saleLimit and branch stock. */
    val maxPurchasablePacks: Long? = null,
    /** Public retailer disclosure from the exact product card; not a physical label. */
    val manufacturer: String? = null,
    val ingredientsText: String? = null,
    val labelSourceUrl: String? = null,
    val labelDisclosureComplete: Boolean = false,
    /** Deliberately remains false until the exact physical package label is reviewed. */
    val explicitAllergenReview: Boolean = false,
    val publicCardSupplierAmbiguity: Boolean = false
)

data class ObservedProduct(
    val productName: String,
    val productUrl: String,
    val packGrams: Int?,
    val priceKopeks: Long,
    val availability: ListingAvailability = ListingAvailability.UNKNOWN,
    val ratingStars: Double? = null,
    val reviewCount: Int? = null,
    /** Retailer count/volume pack; NEVER assume it has the same mass as recipe grams. */
    val purchasePack: PurchasePack? = null
)

data class RetailerLineEstimate(
    val ingredientId: String,
    val requiredGrams: Int,
    val productName: String?,
    val productUrl: String?,
    val chosenPackGrams: Int?,
    val packages: Long,
    val costKopeks: Long?,
    /** User estimates are never confused with a retailer catalogue observation. */
    val priceSource: BasketPriceSource? = null,
    /** Estimated grams left after buying whole packages and using this week's need. */
    val remainderGrams: Long? = null,
    /** Populated when a basket is allowed to source items from multiple stores. */
    val storeName: String? = null,
    /** Timestamp of the selected retailer observation; null for user-entered estimates. */
    val observedAtEpochMs: Long? = null
)
enum class BasketPriceSource { RETAILER_OBSERVATION, USER_ENTERED }
data class RetailerBasketEstimate(
    val lines: List<RetailerLineEstimate>,
    val coveredLines: Int,
    val missingLines: Int,
    val knownTotalKopeks: Long,
    val budgetEstimate: Boolean?,
    val verifiedForCheckout: Boolean = false,
    /** Known priced lines already exceed budget even if others lack a price. */
    val knownSubtotalExceedsBudget: Boolean = false
)

object CatalogValueParser {
    /** Accepts prices such as `89,99 ₽`, but never a crossed-out discount value. */
    fun parseDisplayedRubles(raw: String): Long? {
        val cleaned = raw.replace(Regex("[\\s\\u00A0\\u2009\\u202F\\u200A\\u200B\\u200C\\u200D\\u2060 ₽]"), "")
            .trim().replace(',','.')
        if (!cleaned.matches(Regex("[0-9]{1,7}(\\.[0-9]{1,2})?"))) return null
        val parts = cleaned.split('.')
        val whole = parts[0].toLongOrNull() ?: return null
        val kopeks = if (parts.size == 1) 0L else parts[1].padEnd(2,'0').toLong()
        return whole*100L + kopeks
    }

    /**
     * Parses solid-product pack sizes. Loose per-kg goods, unit-based products,
     * and liquids (mL/L, where density is unknown) need a different quote type.
     */
    fun packageGrams(title: String): Int? {
        // Multi-packs (for example 5х80 г or 2 по 500 г) have a total
        // physical mass different from the one-bag quantity.
        val multipacks = Regex(
            """(?<![\p{L}\d])(\d{1,2})\s*(?:[xх×*]|по)\s*(\d{1,5}(?:[.,]\d{1,3})?)\s*(кг|г|гр|грамм)(?![\p{L}])""",
            RegexOption.IGNORE_CASE
        ).findAll(title).toList()
        val multipack = multipacks.lastOrNull()
        if (multipack != null) {
            val count = multipack.groupValues[1].toIntOrNull() ?: return null
            val unitSize = multipack.groupValues[2].replace(',','.').toDoubleOrNull() ?: return null
            val factor = if (multipack.groupValues[3].lowercase() == "кг") 1000.0 else 1.0
            val grams = count * unitSize * factor
            return if (count > 0 && grams in 1.0..50000.0 && grams % 1.0 == 0.0)
                grams.toInt() else null
        }
        val matches = Regex("(?<![\\p{L}\\d])(\\d{1,5}(?:[.,]\\d{1,3})?)\\s*(кг|г|гр|грамм)(?![\\p{L}])",
            RegexOption.IGNORE_CASE).findAll(title).toList()
        val m = matches.lastOrNull() ?: return null
        val quantity = m.groupValues[1].replace(',','.').toDoubleOrNull() ?: return null
        val multiplier = if (m.groupValues[2].lowercase() == "кг") 1000.0 else 1.0
        val grams = quantity * multiplier
        return if (grams in 1.0..50000.0 && grams % 1.0 == 0.0) grams.toInt() else null
    }

    /**
     * Parse a published count/volume pack only when the product title and the
     * retailer's package field independently state the same unit quantity.
     * This preserves physical package price without converting it to recipe
     * grams or implying edible yield.
     */
    fun purchasePack(title: String, catalogPackage: String): PurchasePack? {
        if (title.isBlank() || catalogPackage.isBlank() ||
            packageGrams(title) != null || packageGrams(catalogPackage) != null) return null
        val titlePack = parseUnitPack(title) ?: return null
        val listedPack = parseUnitPack(catalogPackage) ?: return null
        return titlePack.takeIf { it == listedPack }
    }

    private fun parseUnitPack(value: String): PurchasePack? {
        val countMatches = Regex(
            """(?<![\p{L}\d])(\d{1,3})\s*(?:шт\.?|штук)(?![\p{L}])""",
            RegexOption.IGNORE_CASE
        ).findAll(value).toList()
        val volumeMatches = Regex(
            """(?<![\p{L}\d])(\d{1,5}(?:[.,]\d{1,3})?)\s*(мл|ml|л|l)(?![\p{L}])""",
            RegexOption.IGNORE_CASE
        ).findAll(value).toList()
        if (countMatches.size + volumeMatches.size != 1) return null
        countMatches.singleOrNull()?.let { match ->
            val count = match.groupValues[1].toIntOrNull()?.takeIf { it in 1..500 } ?: return null
            return PurchasePack(PurchaseUnit.PIECE, count)
        }
        val volume = volumeMatches.singleOrNull() ?: return null
        val amount = volume.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
        val multiplier = when (volume.groupValues[2].lowercase()) {
            "л", "l" -> 1000.0
            else -> 1.0
        }
        val millilitres = amount * multiplier
        if (millilitres !in 1.0..50_000.0 || millilitres % 1.0 != 0.0) return null
        return PurchasePack(PurchaseUnit.MILLILITRE, millilitres.toInt())
    }
}

/**
 * One fail-closed policy for retailer-observed offers across weekly basket,
 * premium-SKU optimization and extreme-budget fallback.
 * A displayed price is never proof of checkout price or allergy safety.
 */
object RetailerOfferChecks {
    /**
     * One retailer URL must not become two contradictory prices, package sizes,
     * ingredient identities or stock claims. An ambiguous observed SKU is
     * excluded from ALL planning paths, rather than taking its cheapest quote.
     *
     * Identical repeated observations are okay: prefer the latest timestamp
     * and use rating metadata only for a deterministic tie-break.
     * This verifies consistency of observations, NOT the package label or
     * final checkout price.
     */
    fun unambiguousOffers(
        offers: List<RetailerOffer>,
        city: String, store: String, nowEpochMs: Long,
        indicativePriceOnly: Boolean = false
    ): List<RetailerOffer> =
        offers.asSequence()
            .filter {
                isUsable(it, it.ingredientId, city, store, nowEpochMs,
                    indicativePriceOnly)
            }
            .groupBy { it.productUrl }
            .values.mapNotNull { observations ->
                val first = observations.first()
                val signature = { o: RetailerOffer ->
                    listOf(
                        o.ingredientId,
                        o.productName.trim().lowercase().replace('ё','е')
                            .replace(Regex("\\s+")," "),
                        o.packGrams.toString(),
                        o.priceKopeks.toString(),
                        o.availability.name,
                        o.massEvidence.name,
                        o.storeLocationId.orEmpty(),
                        o.minPurchasablePacks?.toString().orEmpty(),
                        o.maxPurchasablePacks?.toString().orEmpty()
                    )
                }
                if (observations.any { signature(it) != signature(first) }) null
                else observations.maxWithOrNull(
                    compareBy<RetailerOffer> { it.observedAtEpochMs }
                        .thenBy { it.reviewCount ?: -1 }
                        .thenBy { it.ratingStars ?: -1.0 }
                )
            }
            .sortedWith(compareBy<RetailerOffer> { it.ingredientId }
                .thenBy { it.productUrl })

    fun isUsable(
        offer: RetailerOffer, ingredientId: String,
        city: String, store: String, nowEpochMs: Long,
        indicativePriceOnly: Boolean = false
    ): Boolean {
        // A prefix alone admits query-string substitutions and non-SKU paths.
        // Only canonical retailer product routes may enter ANY price/pack optimizer.
        val officialProductUrl = when (store) {
            "Магнит" -> Regex("""^https://magnit\.ru/product/[A-Za-z0-9_-]+/?$""")
            "ВкусВилл" -> Regex("""^https://vkusvill\.ru/goods/[a-z0-9-]+-[0-9]+/?$""")
            "Лента" -> Regex("""^https://lenta\.com/product/[a-z0-9-]+-[0-9]+/?$""")
            else -> return false // Only reviewed adapters; no arbitrary domains.
        }
        val massMatches = when (offer.massEvidence) {
            RetailerOfferMassEvidence.TITLE_AND_CATALOG_PACKAGE ->
                CatalogValueParser.packageGrams(offer.productName) == offer.packGrams
            RetailerOfferMassEvidence.FIRST_PARTY_PRODUCT_DETAILS ->
                store == "Лента" && offer.storeLocationId?.toLongOrNull()?.let { it > 0L } == true &&
                    CatalogValueParser.packageGrams(offer.productName) == null &&
                    offer.minPurchasablePacks != null && offer.maxPurchasablePacks != null
        }
        return offer.ingredientId == ingredientId &&
            offer.storeName == store &&
            // Local availability is irrelevant for price-only benchmarking,
            // but stock status still matters for food and meal selection.
            (indicativePriceOnly || offer.availability != ListingAvailability.OUT_OF_STOCK) &&
            officialProductUrl.matches(offer.productUrl) &&
            offer.packGrams in 1..50000 &&
            // A quoted full-pack price must never be used with a different mass.
            // Unclear or unit-count-only titles require explicit mass evidence.
            massMatches &&
            offer.minPurchasablePacks?.let { it > 0L } != false &&
            offer.maxPurchasablePacks?.let { it > 0L } != false &&
            (offer.minPurchasablePacks == null || offer.maxPurchasablePacks == null ||
                offer.minPurchasablePacks <= offer.maxPurchasablePacks) &&
            // Recipe chickpea needs are drained edible grams. A can's gross
            // mass includes liquid unless the title explicitly names drained mass.
            (ingredientId != "chickpeas" || Regex(
                """(?i)(масса\s+основного\s+продукта|масса\s+без\s+жидкости|масса\s+слитого\s+продукта|слитая\s+масса)"""
            ).containsMatchIn(offer.productName)) &&
            offer.priceKopeks in 1L..10_000_000L &&
            offer.ratingStars?.let { it.isFinite() && it in 0.0..5.0 } != false &&
            offer.reviewCount?.let { it >= 0 } != false &&
            nowEpochMs >= offer.observedAtEpochMs &&
            nowEpochMs - offer.observedAtEpochMs <=
                (if (indicativePriceOnly) RetailerBasketPricing.MAX_INDICATIVE_AGE_MS
                 else RetailerBasketPricing.MAX_OFFER_AGE_MS) &&
            (if (indicativePriceOnly)
                RetailerProductMatcher.matchesPriceIngredient(ingredientId, offer.productName)
             else RetailerProductMatcher.matchesIngredient(ingredientId, offer.productName)) &&
            // Multiple possible producers are fine for a *price estimate* only.
            // They are NOT fine for trusting the generic nutrient reference
            // in meal optimization or allergy-related selection.
            (indicativePriceOnly ||
                !RetailerVariantRiskRegistry.needsManufacturerReview(offer))
    }
}

object RetailerBasketPricing {
    // Price quotes and food/nutrient selection have different freshness gates.
    const val MAX_OFFER_AGE_MS = 6L * 60 * 60 * 1000
    const val MAX_INDICATIVE_AGE_MS = 7L * 24 * 60 * 60 * 1000
    // These recipe quantities cannot be compared to a generic package mass:
    // pieces, peel, can liquid, and liquid volume require their own evidence.
    fun estimate(
        shopping: List<ShoppingNeed>, prices: List<RetailerOffer>,
        city: String, shop: String, budgetRub: String, nowEpochMs: Long,
        indicativePriceOnly: Boolean = false,
        manualPriceKopeksByIngredient: Map<String, Long> = emptyMap(),
        manualPackGramsByIngredient: Map<String, Int> = emptyMap()
    ): RetailerBasketEstimate {
        val validOffers = RetailerOfferChecks.unambiguousOffers(
            prices, city, shop, nowEpochMs, indicativePriceOnly
        )
        val lines = shopping.map { needed ->
            if (needed.grams == 0) {
                RetailerLineEstimate(needed.ingredient.id,0,null,null,null,0,0)
            } else {
                val offers = validOffers.filter {
                    it.ingredientId == needed.ingredient.id
                }
                val best = offers.mapNotNull { offer ->
                    val count = RetailerOfferPackMath.packsForNeed(needed.grams, offer)
                        ?: return@mapNotNull null
                    Triple(offer,count,Math.multiplyExact(count,offer.priceKopeks))
                }.minWithOrNull(compareBy<Triple<RetailerOffer,Long,Long>> { it.third }
                    .thenBy { it.first.productUrl })
                if (best == null)
                    manualEstimate(needed, manualPriceKopeksByIngredient,
                        manualPackGramsByIngredient)
                else
                    RetailerLineEstimate(needed.ingredient.id,needed.grams,
                        best.first.productName,best.first.productUrl,
                        best.first.packGrams,best.second,best.third,
                        BasketPriceSource.RETAILER_OBSERVATION,
                        best.second * best.first.packGrams - needed.grams,
                        storeName = best.first.storeName,
                        observedAtEpochMs = best.first.observedAtEpochMs)
            }
        }
        val missing = lines.count { it.costKopeks == null }
        val sum = lines.fold(0L) { amount,line ->
            Math.addExact(amount,line.costKopeks?:0L)
        }
        val budget = WeeklyBudget.parse(budgetRub)?.let { it * 100L }
        return RetailerBasketEstimate(lines,
            lines.count { it.costKopeks != null && it.requiredGrams>0 },missing,sum,
            if (missing==0 && budget != null) sum<=budget else null,
            knownSubtotalExceedsBudget = budget != null && sum > budget)
    }

    private fun manualEstimate(
        needed: ShoppingNeed,
        prices: Map<String, Long>,
        packageGrams: Map<String, Int>
    ): RetailerLineEstimate {
        val id = needed.ingredient.id
        if (id in ManualBasketPrices.packageMassNotComparable) {
            return RetailerLineEstimate(id, needed.grams, null, null, null, 0, null)
        }
        val price = prices[id]?.takeIf { it in 1L..10_000_000L }
        val packGrams = packageGrams[id]?.takeIf { it in 1..50_000 }
        if (price == null || packGrams == null) {
            return RetailerLineEstimate(id, needed.grams, null, null, null, 0, null)
        }
        val packages = kotlin.math.ceil(needed.grams.toDouble() / packGrams).toLong()
        return RetailerLineEstimate(
            id, needed.grams, null, null, packGrams, packages,
            Math.multiplyExact(packages, price), BasketPriceSource.USER_ENTERED,
            packages * packGrams - needed.grams
        )
    }
}

/** Converts recipe grams to valid retailer sale increments without guessing units. */
object RetailerOfferPackMath {
    fun packsForNeed(requiredGrams: Int, offer: RetailerOffer): Long? =
        packsForNeed(requiredGrams.toLong(), offer)

    fun packsForNeed(requiredGrams: Long, offer: RetailerOffer): Long? {
        if (requiredGrams <= 0L || offer.packGrams <= 0) return null
        val packGrams = offer.packGrams.toLong()
        val rounded = requiredGrams / packGrams +
            if (requiredGrams % packGrams == 0L) 0L else 1L
        val packs = maxOf(rounded, offer.minPurchasablePacks ?: 1L)
        if (offer.maxPurchasablePacks?.let { packs > it } == true) return null
        return packs
    }
}
