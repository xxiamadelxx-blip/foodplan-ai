package com.foodplan.domain

import kotlin.math.ceil

/** Retailer observations and user estimates are not an order confirmation. */
data class BudgetSelectedItem(
    val ingredientId: String,
    /** Null for a user estimate without a matched retailer SKU. */
    val productName: String?,
    val productUrl: String?,
    val gramsPerPack: Int,
    val packs: Long,
    val costKopeks: Long,
    val ratingStars: Double?,
    val reviewCount: Int?,
    val availability: ListingAvailability,
    val priceSource: BasketPriceSource = BasketPriceSource.RETAILER_OBSERVATION,
    val storeName: String? = null,
    val observedAtEpochMs: Long? = null
)
data class BudgetBasket(
    val items: List<BudgetSelectedItem>,
    val missingIngredientIds: List<String>,
    val budgetKopeks: Long,
    /** For an incomplete quote, this is only the known priced subtotal (a lower bound). */
    val estimatedTotalKopeks: Long,
    val cheapestCompleteBasketKopeks: Long?,
    /** True means a fully priced basket fits; false can be proven by a known subtotal above budget. */
    val fitsBudget: Boolean?,
    val stockConfirmed: Boolean,
    val ratingCoverageCount: Int,
    val budgetResponsiveUpgrades: Int
) {
    val complete get() = missingIngredientIds.isEmpty()
}

object BudgetBasketOptimizer {
    private data class Option(
        val ingredientId: String,
        val productName: String?,
        val productUrl: String?,
        val packGrams: Int,
        val packs: Long,
        val cost: Long,
        val ratingStars: Double?,
        val reviewCount: Int?,
        val availability: ListingAvailability,
        val priceSource: BasketPriceSource,
        val observedAtEpochMs: Long? = null
    )
    private data class Upgrade(
        val index: Int, val candidate: Option, val gain: Double, val extra: Long,
        val efficiency: Double
    )

    /**
     * Grocery quantities and nutrition constraints are fixed upstream.
     * This function chooses concrete product variants, never deletes a required ingredient
     * or "spends the budget" by choosing a worse-rated, unnecessarily expensive item.
     *
     * Incomplete quotes remain UNKNOWN unless their known-cost subtotal is
     * already greater than the budget. That lower bound proves the full
     * basket cannot fit, while never treating missing prices as zero.
     */
    fun choose(
        shopping: List<ShoppingNeed>, offers: List<RetailerOffer>,
        city: String, store: String, budgetRub: Long, nowEpochMs: Long,
        manualPriceKopeksByIngredient: Map<String, Long> = emptyMap(),
        manualPackGramsByIngredient: Map<String, Int> = emptyMap(),
        allowQualityUpgrades: Boolean = true,
        indicativePriceOnly: Boolean = false
    ): BudgetBasket {
        require(budgetRub in 0L..10_000_000L)
        val budget = Math.multiplyExact(budgetRub, 100L)
        val required = shopping.filter { it.grams > 0 }
        val validOffers = RetailerOfferChecks.unambiguousOffers(
            offers, city, store, nowEpochMs, indicativePriceOnly
        )
        val all = required.map { need ->
            val observed = validOffers.asSequence().filter { item ->
                item.ingredientId == need.ingredient.id
            }.mapNotNull { item ->
                val packs = RetailerOfferPackMath.packsForNeed(need.grams, item)
                    ?: return@mapNotNull null
                Option(item.ingredientId,item.productName,item.productUrl,item.packGrams,
                    packs,Math.multiplyExact(packs,item.priceKopeks),item.ratingStars,
                    item.reviewCount,item.availability,BasketPriceSource.RETAILER_OBSERVATION,
                    item.observedAtEpochMs)
            }.sortedWith(compareBy<Option> { it.cost }
                .thenByDescending { it.availability == ListingAvailability.IN_STOCK }
                .thenBy { it.productUrl.orEmpty() }).toList()
            // Current retailer observations take precedence. A user-entered
            // estimate fills a gap only when the selected store has no usable
            // offer for this ingredient; it is never converted into a SKU.
            val manual = if (observed.isNotEmpty() ||
                need.ingredient.id in ManualBasketPrices.packageMassNotComparable) emptyList()
            else {
                val id = need.ingredient.id
                val price = manualPriceKopeksByIngredient[id]
                    ?.takeIf { it in 1L..10_000_000L }
                val packGrams = manualPackGramsByIngredient[id]
                    ?.takeIf { it in 1..50_000 }
                if (price == null || packGrams == null) emptyList() else {
                    val packs = ceil(need.grams.toDouble() / packGrams).toLong()
                    listOf(Option(id,null,null,packGrams,packs,
                        Math.multiplyExact(packs,price),null,null,
                        ListingAvailability.UNKNOWN,BasketPriceSource.USER_ENTERED))
                }
            }
            (if (observed.isNotEmpty()) observed else manual)
        }
        val missing = required.indices.filter { all[it].isEmpty() }
            .map { required[it].ingredient.id }
        val baseline = all.mapNotNull { it.firstOrNull() }
        val baselineSum = baseline.fold(0L) { sum, opt -> Math.addExact(sum,opt.cost) }
        val selection = baseline.toMutableList()
        var improved = 0
        if (allowQualityUpgrades && missing.isEmpty() && baselineSum < budget && selection.isNotEmpty()) {
            val spendable = budget - baselineSum
            // Avoid consuming a whole weekly food budget on decorative SKU upgrades.
            // A generous budget allows more quality improvements, never forces spending.
            val maxUpgrade = minOf(spendable, budget / 2)
            var upgradeSpent = 0L
            while (true) {
                val candidates = selection.indices.flatMap { index ->
                    all[index].mapNotNull { option ->
                        val current = selection[index]
                        val extra = option.cost - current.cost
                        val gain = quality(option) - quality(current)
                        if (extra <= 0L || gain < 0.15 || extra > maxUpgrade-upgradeSpent) null
                        else Upgrade(index,option,gain,extra,gain / extra.toDouble())
                    }
                }
                // One upgrade at a time, highest credible quality improvement per ruble.
                val best = candidates.maxWithOrNull(compareBy<Upgrade> { it.efficiency }
                    .thenBy { it.gain }.thenBy { it.candidate.productUrl.orEmpty() }) ?: break
                selection[best.index] = best.candidate
                upgradeSpent += best.extra
                improved++
            }
        }
        val items = selection.map { option -> BudgetSelectedItem(
            option.ingredientId,option.productName,option.productUrl,
            option.packGrams,option.packs,option.cost,
            option.ratingStars,option.reviewCount,option.availability,option.priceSource,
            observedAtEpochMs = option.observedAtEpochMs
        ) }
        val total = items.fold(0L) { sum,item -> Math.addExact(sum,item.costKopeks) }
        val allPriced = missing.isEmpty()
        val fitsBudget = when {
            allPriced -> total <= budget
            total > budget -> false
            else -> null
        }
        return BudgetBasket(
            items,missing,budget,total,if(allPriced) baselineSum else null,
            fitsBudget,
            missing.isEmpty() && items.isNotEmpty() &&
                items.all { it.availability == ListingAvailability.IN_STOCK },
            items.count { it.ratingStars != null && (it.reviewCount ?: 0) >= 10 },
            improved
        )
    }

    private fun quality(o: Option): Double {
        val stars = o.ratingStars
        val count = o.reviewCount
        // User-entered estimates carry no product identity or ratings.
        if (stars == null || count == null || count < 10 || !stars.isFinite() ||
            stars !in 0.0..5.0) return 4.0
        return (stars * count + 4.0 * 30.0) / (count + 30.0)
    }

}
