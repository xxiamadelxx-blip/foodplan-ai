package com.foodplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeStorageTest {
    @Test fun everyCatalogRecipeHasPublicLeftoverHandlingGuidance() {
        assertTrue(OfflineRecipes.recipes.isNotEmpty())
        OfflineRecipes.recipes.forEach { recipe ->
            val guidance = recipe.storageGuidance
            assertEquals(2, guidance.refrigerateWithinHours)
            assertEquals(4, guidance.refrigeratorMaxTemperatureC)
            assertEquals(4, guidance.refrigeratorDays)
            assertEquals(74, guidance.reheatingTargetC)
            assertTrue(guidance.sourceReference.startsWith("https://www.fsis.usda.gov/"))
        }
    }

    @Test fun sevenDayBatchRequiresBothColdStorageOptions() {
        val p = M3ActualWeekExport.fixtureProfile().copy(
            refrigeratorAvailable = true,
            freezerAvailable = false
        )
        assertEquals(4, RecipeBatchStoragePolicy.maxSafeBatchDays(p))
        assertTrue(RecipeBatchStoragePolicy.rejectionMessage(p, 5)
            ?.contains("морозильник", ignoreCase = true) == true)
        assertEquals(1, RecipeBatchStoragePolicy.maxSafeBatchDays(
            p.copy(refrigeratorAvailable = false, freezerAvailable = true)))
        assertEquals(7, RecipeBatchStoragePolicy.maxSafeBatchDays(
            p.copy(freezerAvailable = true)))
    }

    @Test fun leftoverInstructionsDoNotRequireReheatingColdServedMeals() {
        val instructions = RecipeBatchStoragePolicy.leftoverInstructions(RecipeStorageGuidance())
        assertTrue(instructions.contains("Если блюдо подают горячим"))
        assertFalse(instructions.contains("Перед подачей разогрейте"))
    }

    @Test fun recipeStorageLimitIsShownAndCannotExceedGeneralFourDayGuidance() {
        val instructions = RecipeBatchStoragePolicy.leftoverInstructions(
            RecipeStorageGuidance(refrigeratorDays = 2)
        )
        assertTrue(instructions.contains("не позднее чем через 2 дня"))
        assertTrue(runCatching {
            RecipeStorageGuidance(refrigeratorDays = 5)
        }.isFailure)
    }
}
