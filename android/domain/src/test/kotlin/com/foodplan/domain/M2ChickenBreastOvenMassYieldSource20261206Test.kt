package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2ChickenBreastOvenMassYieldSource20261206Test {
    private val sourceSnapshot =
        "Savaş 2025 Table 1: chicken breast at 200 °C, cooking loss 34.65 ± 0.84%; " +
            "derived cooled mass yield 65.35% = 100% - 34.65%. Temperature marginal mean across " +
            "16/24/32 min. Methods: raw pectoralis major portions ~200 g, no additives, turned " +
            "halfway; weighed after cooling; three replications."

    @Test fun ovenStudySupportsOnlyAnApproximateChickenComponentMassEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_oven_chicken_vegetables"
        }
        val review = M2PublishedMethodBulk20261024.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single()

        assertEquals("chicken", factor.ingredientId)
        assertEquals(setOf(4), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.6535, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.PERCENT, factor.sourceNumericUnit)
        assertEquals(65.35, factor.sourceNumericValue, 0.000001)
        assertEquals("https://doi.org/10.3390/pr13051602", factor.sourceReference)
        assertEquals(
            "0615e838b712475477c03d5f62f6b62781aef0405193236c9e204125e9ce8050",
            factor.sourceFactSha256
        )
        assertTrue(factor.sourceRecordLocator.contains("Table 1"))
        assertTrue(factor.sourceRecordLocator.contains("200 °C"))
        assertTrue(factor.sourceRecordLocator.contains("M2_CHICKEN_BREAST_OVEN_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(sourceSnapshot, factor.sourceFactSnapshot)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("34.65 ± 0.84%"))
        assertTrue(factor.sourceFactSnapshot.contains("65.35% = 100% - 34.65%"))
        assertTrue(factor.sourceFactSnapshot.contains("16/24/32 min"))
        assertTrue(factor.sourceFactSnapshot.contains("three replications"))
        assertTrue(factor.ingredientState.contains("pectORalis", ignoreCase = true))
        assertTrue(factor.ingredientState.contains("2646170"))
        assertTrue(factor.cookingMethod.contains("oven", ignoreCase = true))
        assertTrue(factor.cookingMethod.contains("200 °C"))
        assertTrue(factor.applicabilityNotes.contains("approximate component-only", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("duration"))
        assertTrue(factor.applicabilityNotes.contains("mixed tray"))
        assertTrue(factor.applicabilityNotes.contains("cooked nutrition"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("chicken:steps=[4]:FINISHED_YIELD=0.6535"))
        assertEquals(130.7, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "chicken", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "potato", review.publishedCookingFactors
        ))
        assertNull(RecipeCookingFactorCalculator.estimateFinishedYieldGrams(
            recipe, review.publishedCookingFactors
        ))
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(review.estimatedYieldSourceReference)
        assertNull(review.estimatedYieldEvidence)
        assertNull(review.independentlyRecalculatedCookedNutrition)
        assertNull(review.requiredCoreTemperatureC)
        assertNull(recipe.cookedYieldGrams)

        assertTrue(recipe.steps.last().contains("74 °C"))
        assertTrue(review.methodApplicabilityNotes.contains("USDA FSIS"))
        assertTrue(review.methodApplicabilityNotes.contains(
            "https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart"
        ))

        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertFalse(audit.physicalTrialDocumented)
        assertFalse(audit.skuLabelCleared)
    }
}

