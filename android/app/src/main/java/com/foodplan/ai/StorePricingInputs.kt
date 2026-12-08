package com.foodplan.ai

internal const val MANUAL_PRICE_MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000

internal data class FreshStoreManualPrices(
    val pricesByStore: Map<String, Map<String, Long>>,
    val packGramsByStore: Map<String, Map<String, Int>>
)

/** Keep user-entered estimates tied to their selected city and store. */
internal fun freshManualPricesByStore(
    city: String,
    stores: Set<String>,
    prices: Map<String, Long>,
    packGrams: Map<String, Int>,
    updatedAt: Map<String, Long>,
    nowEpochMs: Long
): FreshStoreManualPrices {
    val freshIdsByStore = stores.associateWith { store ->
        val prefix = "$city|$store|"
        val times = updatedAt.filterKeys { it.startsWith(prefix) }
            .mapKeys { it.key.removePrefix(prefix) }
        val packs = packGrams.filterKeys { it.startsWith(prefix) }
            .mapKeys { it.key.removePrefix(prefix) }
        prices.keys.filter { key ->
            val id = key.removePrefix(prefix)
            key.startsWith(prefix) && times[id]?.let { savedAt ->
                savedAt <= nowEpochMs && nowEpochMs - savedAt <= MANUAL_PRICE_MAX_AGE_MS &&
                    packs[id] != null
            } == true
        }.map { it.removePrefix(prefix) }.toSet()
    }
    val pricesByStore = stores.associateWith { store ->
        val prefix = "$city|$store|"
        val ids = freshIdsByStore[store].orEmpty()
        prices.filterKeys { it.startsWith(prefix) && it.removePrefix(prefix) in ids }
            .mapKeys { it.key.removePrefix(prefix) }
    }
    val packGramsByStore = stores.associateWith { store ->
        val prefix = "$city|$store|"
        val ids = freshIdsByStore[store].orEmpty()
        packGrams.filterKeys { it.startsWith(prefix) && it.removePrefix(prefix) in ids }
            .mapKeys { it.key.removePrefix(prefix) }
    }
    return FreshStoreManualPrices(pricesByStore, packGramsByStore)
}
