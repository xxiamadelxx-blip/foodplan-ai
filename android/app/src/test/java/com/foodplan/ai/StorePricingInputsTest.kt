package com.foodplan.ai

import com.foodplan.domain.PurchasePack
import com.foodplan.domain.PurchaseUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StorePricingInputsTest {
    @Test fun approximateManualPricesStayStoreScopedFreshAndLimitedToSupportedPacks() {
        val now = 1_800_000_000_000L
        val eggKey = "Санкт-Петербург|Магнит|egg"
        val bananaKey = "Санкт-Петербург|Лента|banana"
        val chickpeaKey = "Санкт-Петербург|Магнит|chickpeas"
        val oilKey = "Санкт-Петербург|Лента|oil"
        val prices = mapOf(
            eggKey to 8_539L,
            bananaKey to 14_999L,
            chickpeaKey to 9_900L,
            oilKey to 11_499L
        )
        val packs = mapOf(
            eggKey to PurchasePack(PurchaseUnit.PIECE, 10),
            bananaKey to PurchasePack(PurchaseUnit.UNPEELED_GRAM, 1_000),
            chickpeaKey to PurchasePack(PurchaseUnit.NET_WITH_LIQUID_GRAM, 400),
            oilKey to PurchasePack(PurchaseUnit.MILLILITRE, 900)
        )
        val updated = mapOf(
            eggKey to now - MANUAL_PRICE_MAX_AGE_MS,
            bananaKey to now - MANUAL_PRICE_MAX_AGE_MS + 1,
            chickpeaKey to now,
            oilKey to now - MANUAL_PRICE_MAX_AGE_MS - 1
        )

        val fresh = freshManualApproximatePricesByStore(
            city = "Санкт-Петербург",
            stores = setOf("Магнит", "Лента"),
            prices = prices,
            packs = packs,
            updatedAt = updated,
            nowEpochMs = now
        )

        assertEquals(ManualApproximatePriceInput(8_539L,
            PurchasePack(PurchaseUnit.PIECE, 10)), fresh["Магнит"]?.get("egg"))
        assertEquals(ManualApproximatePriceInput(14_999L,
            PurchasePack(PurchaseUnit.UNPEELED_GRAM, 1_000)), fresh["Лента"]?.get("banana"))
        val availableIds = fresh.values.flatMap { it.keys }.toSet()
        assertTrue("Expired entries must not enter price estimates", "oil" !in availableIds)
        assertTrue("Unsupported packs must not enter price estimates", "chickpeas" !in availableIds)
    }
}
