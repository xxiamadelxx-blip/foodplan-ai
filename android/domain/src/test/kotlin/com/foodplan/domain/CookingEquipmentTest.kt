package com.foodplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CookingEquipmentTest {
    @Test fun effortChoicesUseClearLabelsWithoutChangingStoredIds() {
        assertEquals(
            listOf("FAST", "INVOLVED", "ALL_OUT"),
            CookingEffort.entries.map { it.storageId }
        )
        assertEquals(
            listOf("Минимум усилий", "Обычная готовка", "Сложная готовка"),
            CookingEffort.entries.map { it.title }
        )
        assertTrue(CookingEffort.entries.all { it.description.isNotBlank() })
    }
}
