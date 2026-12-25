package com.foodplan.ai

import com.foodplan.domain.ManualApproximateBasketPrices
import com.foodplan.domain.PurchasePack

internal const val MANUAL_PRICE_MAX_AGE_MS = 30L * 24 * 60 * 60 * 1000

internal data class FreshStoreManualPrices(
    val pricesByStore: Map<String, Map<String, Long>>,
    val packGramsByStore: Map<String, Map<String, Int>>
)

internal data class ManualApproximatePriceInput(
    val priceKopeks: Long,
    val pack: PurchasePack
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

/** Fresh physical-unit estimates stay out of the exact gram-pack optimizer. */
internal fun freshManualApproximatePricesByStore(
    city: String,
    stores: Set<String>,
    prices: Map<String, Long>,
    packs: Map<String, PurchasePack>,
    updatedAt: Map<String, Long>,
    nowEpochMs: Long
): Map<String, Map<String, ManualApproximatePriceInput>> = stores.associateWith { store ->
    val prefix = "$city|$store|"
    prices.mapNotNull { (key, price) ->
        if (!key.startsWith(prefix) || price !in 1L..10_000_000L) return@mapNotNull null
        val ingredientId = key.removePrefix(prefix)
        val pack = packs[key] ?: return@mapNotNull null
        val savedAt = updatedAt[key] ?: return@mapNotNull null
        if (ManualApproximateBasketPrices.supportedPack(ingredientId) != pack ||
            savedAt > nowEpochMs || nowEpochMs - savedAt > MANUAL_PRICE_MAX_AGE_MS) {
            return@mapNotNull null
        }
        ingredientId to ManualApproximatePriceInput(price, pack)
    }.toMap()
}
