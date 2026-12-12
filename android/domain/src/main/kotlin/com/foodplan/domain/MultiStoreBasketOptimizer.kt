package com.foodplan.domain

/** A whole-package basket line assigned to one of the user's selected stores. */
data class MultiStoreBasketQuote(
    val estimate: RetailerBasketEstimate,
    val basket: BudgetBasket,
    val storesVisited: Set<String>,
    val maxStoreVisits: Int
)

/**
 * Chooses comparable, current shop offers across a bounded set of stores.
 * Every required ingredient remains in the quote; missing price/pack data is
 * reported as UNKNOWN. User-entered estimates are accepted only for the store
 * to which they were saved and remain labeled as estimates.
 */
object MultiStoreBasketOptimizer {
    private data class AssignedItem(
        val store: String,
        val item: BudgetSelectedItem,
        val requiredGrams: Int
    ) {
        fun asEstimate() = RetailerLineEstimate(
            ingredientId = item.ingredientId,
            requiredGrams = requiredGrams,
            productName = item.productName,
            productUrl = item.productUrl,
            chosenPackGrams = item.gramsPerPack,
            packages = item.packs,
            costKopeks = item.costKopeks,
            priceSource = item.priceSource,
            remainderGrams = item.packs * item.gramsPerPack - requiredGrams,
            storeName = store,
            observedAtEpochMs = item.observedAtEpochMs
        )
    }

    private data class Candidate(
        val linesByIngredient: Map<String, AssignedItem>,
        val missing: List<String>,
        val totalKopeks: Long,
        val stores: Set<String>
    ) {
        val complete: Boolean get() = missing.isEmpty()
    }

    fun choose(
        shopping: List<ShoppingNeed>,
        offers: List<RetailerOffer>,
        city: String,
        selectedStores: Set<String>,
        maxStoreVisits: Int,
        budgetRub: Long,
        nowEpochMs: Long,
        manualPricesByStore: Map<String, Map<String, Long>> = emptyMap(),
        manualPackGramsByStore: Map<String, Map<String, Int>> = emptyMap()
    ): MultiStoreBasketQuote {
        require(selectedStores.isNotEmpty()) { "Choose at least one store" }
        require(selectedStores.size <= 12) { "At most 12 stores can be compared" }
        require(maxStoreVisits in 1..selectedStores.size)
        require(budgetRub in 0L..10_000_000L)
        require(shopping.map { it.ingredient.id }.distinct().size == shopping.size)

        val stores = selectedStores.sorted()
        val usableNeeds = shopping.filter { it.grams > 0 }
        val perStoreLines = stores.associateWith { store ->
            val estimate = BudgetBasketOptimizer.choose(
                shopping = usableNeeds,
                offers = offers,
                city = city,
                store = store,
                budgetRub = budgetRub,
                nowEpochMs = nowEpochMs,
                manualPriceKopeksByIngredient = manualPricesByStore[store].orEmpty(),
                manualPackGramsByIngredient = manualPackGramsByStore[store].orEmpty(),
                allowQualityUpgrades = false,
                indicativePriceOnly = true
            )
            estimate.items.associateBy { it.ingredientId }
        }

        // A selected store with no comparable price for any required item can
        // never improve coverage or cost, so it does not belong in the subset
        // search. This also keeps ordinary 1–2 retailer quotes cheap even when
        // the user has many preferred chains saved.
        val pricedStores = stores.filter { perStoreLines[it].orEmpty().isNotEmpty() }
        val candidates = mutableListOf<Candidate>()
        val subsets = if (pricedStores.isNotEmpty() && maxStoreVisits >= pricedStores.size) {
            sequenceOf(pricedStores.toSet())
        } else storeSubsets(pricedStores, maxStoreVisits)
        for (subset in subsets) {
            val chosen = linkedMapOf<String, AssignedItem>()
            val missing = mutableListOf<String>()
            for (need in usableNeeds) {
                val line = subset.mapNotNull { store ->
                    perStoreLines[store]?.get(need.ingredient.id)
                        ?.takeIf { it.costKopeks > 0L }
                        ?.let { store to it }
                }.minWithOrNull(
                    compareBy<Pair<String, BudgetSelectedItem>> { it.second.costKopeks }
                        .thenBy { it.first }
                )?.let { (store, item) -> AssignedItem(store, item, need.grams) }
                if (line == null) missing += need.ingredient.id
                else chosen[need.ingredient.id] = line
            }
            val usedStores = chosen.values.map { it.store }.toSortedSet()
            val total = chosen.values.fold(0L) { sum, line ->
                Math.addExact(sum, line.item.costKopeks)
            }
            candidates += Candidate(chosen, missing, total, usedStores)
        }

        val winner = candidates.minWithOrNull(
            compareByDescending<Candidate> { it.complete }
                .thenBy { if (it.complete) it.totalKopeks else it.missing.size }
                .thenBy { if (it.complete) 0L else it.totalKopeks }
                .thenBy { it.stores.size }
                .thenBy { it.stores.joinToString("|") }
        ) ?: Candidate(emptyMap(), usableNeeds.map { it.ingredient.id }, 0L, emptySet())

        val budgetKopeks = Math.multiplyExact(budgetRub, 100L)
        val lines = usableNeeds.map { need ->
            winner.linesByIngredient[need.ingredient.id]?.asEstimate() ?: RetailerLineEstimate(
                ingredientId = need.ingredient.id,
                requiredGrams = need.grams,
                productName = null,
                productUrl = null,
                chosenPackGrams = null,
                packages = 0,
                costKopeks = null
            )
        }
        val missing = winner.missing
        val withinBudget = when {
            missing.isEmpty() -> winner.totalKopeks <= budgetKopeks
            winner.totalKopeks > budgetKopeks -> false
            else -> null
        }
        val estimate = RetailerBasketEstimate(
            lines = lines,
            coveredLines = winner.linesByIngredient.size,
            missingLines = missing.size,
            knownTotalKopeks = winner.totalKopeks,
            budgetEstimate = withinBudget,
            verifiedForCheckout = false,
            knownSubtotalExceedsBudget = budgetRub > 0 && winner.totalKopeks > budgetKopeks
        )
        val items = winner.linesByIngredient.values.map { assigned ->
            assigned.item.copy(storeName = assigned.store)
        }
        val basket = BudgetBasket(
            items = items,
            missingIngredientIds = missing,
            budgetKopeks = budgetKopeks,
            estimatedTotalKopeks = winner.totalKopeks,
            cheapestCompleteBasketKopeks = winner.totalKopeks.takeIf { missing.isEmpty() },
            fitsBudget = withinBudget,
            stockConfirmed = missing.isEmpty() && items.isNotEmpty() &&
                items.all { it.availability == ListingAvailability.IN_STOCK },
            ratingCoverageCount = items.count {
                it.ratingStars != null && (it.reviewCount ?: 0) >= 10
            },
            budgetResponsiveUpgrades = 0
        )
        return MultiStoreBasketQuote(estimate, basket, winner.stores, maxStoreVisits)
    }

    private fun storeSubsets(stores: List<String>, limit: Int): Sequence<Set<String>> = sequence {
        for (size in 1..minOf(limit, stores.size)) {
            fun visit(start: Int, picked: MutableList<String>): Sequence<Set<String>> = sequence {
                if (picked.size == size) {
                    yield(picked.toSet())
                    return@sequence
                }
                val remaining = size - picked.size
                for (index in start..stores.size - remaining) {
                    picked += stores[index]
                    yieldAll(visit(index + 1, picked))
                    picked.removeAt(picked.lastIndex)
                }
            }
            yieldAll(visit(0, mutableListOf()))
        }
    }
}
