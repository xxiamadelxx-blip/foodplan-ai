package com.foodplan.ai

import com.foodplan.domain.SavedMealSelection
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.SavedWeekSelection
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertFalse
import org.junit.Test

class SavedWeekSelectionCodecTest {
    @Test fun previousSavedWeeksWithoutPinFieldsRemainUnlocked() {
        val previous = SavedWeekSelection(
            SavedWeekPlanner.VERSION,
            "a".repeat(64),
            List(7) { listOf(SavedMealSelection(
                "recipe-$it", 1.0, null, 1)) }
        )
        val legacyJson = JSONObject(SavedWeekSelectionCodec.encode(previous))
        val week = legacyJson.getJSONArray("week")
        for (dayIndex in 0 until week.length()) {
            val meals = week.getJSONArray(dayIndex)
            for (mealIndex in 0 until meals.length()) {
                meals.getJSONObject(mealIndex).remove("pinned")
            }
        }

        val decoded = SavedWeekSelectionCodec.decode(legacyJson.toString())
        assertNotNull(decoded)
        assertEquals(previous, decoded)
        assertFalse(requireNotNull(decoded).mealsByDay[0][0].isPinned)
    }
}
