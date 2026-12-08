package com.foodplan.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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

    @Test fun rejectsUnknownIngredientsInvalidAmountsAndImpossibleDates() {
        assertFalse(PantryInventory.isValid(PantryEntry("unknown", 20)))
        assertFalse(PantryInventory.isValid(PantryEntry("rice", -1)))
        assertFalse(PantryInventory.isValid(PantryEntry("rice", 500_001)))
        assertFalse(PantryInventory.isValid(PantryEntry("rice", 20, "2026-02-30")))
        assertFalse(PantryInventory.isValid(PantryEntry("rice", 20, "08.12.2026")))
        assertTrue(PantryInventory.isValid(PantryEntry("rice", 20, "2026-12-08")))
    }
}
