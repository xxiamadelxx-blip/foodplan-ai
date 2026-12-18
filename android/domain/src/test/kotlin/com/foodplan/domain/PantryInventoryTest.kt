package com.foodplan.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class PantryInventoryTest {
    @Test fun expiredStockDoesNotReduceShoppingButUndatedStockRemainsAvailable() {
        val today = LocalDate.parse("2026-12-08")
        val entries = listOf(
            PantryEntry("rice", 900, "2026-12-07"),
            PantryEntry("chicken", 500, "2026-12-08"),
            PantryEntry("buckwheat", 300)
        )

        assertEquals(mapOf("chicken" to 500, "buckwheat" to 300),
            PantryInventory.usableGrams(entries, today))
    }

    @Test fun laterBestBeforeDateIsStillUsableAndEntriesAggregateByIngredient() {
        val entries = listOf(
            PantryEntry("rice", 400, "2026-12-09"),
            PantryEntry("rice", 500, "2027-01-01")
        )

        assertEquals(mapOf("rice" to 900), PantryInventory.usableGrams(
            entries, LocalDate.parse("2026-12-08")))
    }

    @Test fun expiredGramsAggregatesOnlyPositiveLotsPastTheirInclusiveDate() {
        val today = LocalDate.parse("2026-12-08")
        val entries = listOf(
            PantryEntry("rice", 300, "2026-12-07"),
            PantryEntry("rice", 200, "2026-12-08"),
            PantryEntry("rice", 250),
            PantryEntry("chicken", 0, "2026-12-01"),
            PantryEntry("buckwheat", 125, "2026-12-09")
        )

        assertEquals(mapOf("rice" to 300), PantryInventory.expiredGrams(entries, today))
    }

    @Test fun rejectsUnknownIngredientsInvalidAmountsAndImpossibleDates() {
        assertFalse(PantryInventory.isValid(PantryEntry("unknown", 20)))
        assertFalse(PantryInventory.isValid(PantryEntry("rice", -1)))
        assertFalse(PantryInventory.isValid(PantryEntry("rice", 500_001)))
        assertFalse(PantryInventory.isValid(PantryEntry("rice", 20, "2026-02-30")))
        assertFalse(PantryInventory.isValid(PantryEntry("rice", 20, "08.12.2026")))
        assertFalse(PantryInventory.isValid(PantryEntry("rice", 20,
            lotId = "bad|receipt")))
        assertTrue(PantryInventory.isValid(PantryEntry("rice", 20, "2026-12-08")))
    }

    @Test fun confirmedUseConsumesEarliestUnexpiredLotsAndPreservesExpiredStock() {
        val today = LocalDate.parse("2026-12-08")
        val entries = listOf(
            PantryEntry("rice", 300, "2026-12-07"),
            PantryEntry("rice", 200, "2026-12-08"),
            PantryEntry("rice", 400, "2026-12-09"),
            PantryEntry("rice", 100)
        )

        val result = PantryInventory.consume(entries, mapOf("rice" to 250), today)

        assertEquals(listOf(
            PantryEntry("rice", 300, "2026-12-07"),
            PantryEntry("rice", 350, "2026-12-09"),
            PantryEntry("rice", 100)
        ), result.updatedEntries)
        assertEquals(mapOf("rice" to 250), result.consumedGrams)
        assertTrue(result.untrackedGrams.isEmpty())
        assertEquals(700, PantryInventory.usableGrams(entries, today)["rice"])
    }

    @Test fun confirmedUseNeverGoesBelowStockAndReportsMissingUntrackedAmount() {
        val today = LocalDate.parse("2026-12-08")
        val entries = listOf(PantryEntry("rice", 300, "2026-12-07"),
            PantryEntry("rice", 125, "2026-12-12"))

        val result = PantryInventory.consume(entries, mapOf("rice" to 400), today)

        assertEquals(listOf(PantryEntry("rice", 300, "2026-12-07")), result.updatedEntries)
        assertEquals(mapOf("rice" to 125), result.consumedGrams)
        assertEquals(mapOf("rice" to 275), result.untrackedGrams)
    }

    @Test fun confirmedPurchaseLotKeepsItsIdentityUntilTheStockIsCooked() {
        val today = LocalDate.parse("2026-12-08")
        val purchased = PantryEntry("rice", 900, null, "receipt-123")
        val result = PantryInventory.consume(
            listOf(PantryEntry("rice", 200), purchased),
            mapOf("rice" to 300), today
        )

        assertEquals(listOf(PantryEntry("rice", 800, null, "receipt-123")),
            result.updatedEntries)
        assertEquals("receipt-123", result.updatedEntries.single().lotId)
    }

    @Test fun confirmedUseRejectsInvalidRequestsAndLeavesZeroRequestsUntouched() {
        val entries = listOf(PantryEntry("rice", 250))
        val result = PantryInventory.consume(entries, mapOf("rice" to 0),
            LocalDate.parse("2026-12-08"))
        assertEquals(entries, result.updatedEntries)
        assertTrue(result.consumedGrams.isEmpty())
        assertTrue(result.untrackedGrams.isEmpty())

        assertThrows(IllegalArgumentException::class.java) {
            PantryInventory.consume(entries, mapOf("rice" to -1))
        }
        assertThrows(IllegalArgumentException::class.java) {
            PantryInventory.consume(entries, mapOf("not-a-food" to 20))
        }
    }
}
