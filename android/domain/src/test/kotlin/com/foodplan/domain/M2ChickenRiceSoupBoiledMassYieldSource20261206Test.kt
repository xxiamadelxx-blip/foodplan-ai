package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2ChickenRiceSoupBoiledMassYieldSource20261206Test {
    private val sourceSnapshot =
        "Głuchowski et al. (2020), Table 1: boiled boneless, skinless chicken breast yield " +
            "69.49%; table SEM for the yield row is 0.71. Yield = cooked/raw weight × 100. " +
            "Methods: 262 ± 10 g portions in a covered 14 cm pot with 750 mL hot water, " +
            "until 70 °C core (20 ± 2.5 min). Yield-specific ± and sample n are not stated."

    @Test fun boilingStudySupportsOnlyAnApproximateChickenComponentMassEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_chicken_rice_soup" }
        assertEquals("471f583dccaba45440653a9cf626206dc9773b7d7ff0bf0f837cbc29f95a793a",
            RecipeEvidenceAudit.fingerprint(recipe))
        val review = M2PublishedMethodBulkFourth20261025.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single()

        assertEquals("chicken", factor.ingredientId)
        assertEquals(setOf(2, 3, 4), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.6949, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.PERCENT, factor.sourceNumericUnit)
        assertEquals(69.49, factor.sourceNumericValue, 0.000001)
        assertEquals("https://doi.org/10.3390/su12187606", factor.sourceReference)
        assertEquals(
            "f7285a59a25c2ac46593795f2116ff98864e43507f880734ef799695cbd83830",
            factor.sourceFactSha256
        )
        assertTrue(factor.sourceRecordLocator.contains("Table 1"))
        assertTrue(factor.sourceRecordLocator.contains("BP 100"))
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_CHICKEN_RICE_SOUP_BOILED_MASS_YIELD_SOURCE_CHECK_20261206.md"
        ))
        assertEquals(sourceSnapshot, factor.sourceFactSnapshot)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("69.49%"))
        assertTrue(factor.sourceFactSnapshot.contains("SEM for the yield row is 0.71"))
        assertTrue(factor.sourceFactSnapshot.contains("n are not stated"))
        assertTrue(factor.ingredientState.contains("skinless"))
        assertTrue(factor.ingredientState.contains("2646170"))
        assertTrue(factor.cookingMethod.contains("Covered-pot boiling"))
        assertTrue(factor.applicabilityNotes.contains("approximate component-only", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("diced"))
        assertTrue(factor.applicabilityNotes.contains("whole-soup finished yield"))
        assertTrue(factor.applicabilityNotes.contains("cooked nutrition"))

        assertTrue(recipe.steps.last().contains("74 °C"))
        assertTrue(review.methodApplicabilityNotes.contains("USDA FSIS"))
        assertTrue(review.methodApplicabilityNotes.contains(
            "https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart"
        ))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("chicken:steps=[2, 3, 4]:FINISHED_YIELD=0.6949"))
        assertEquals(107.7095, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "chicken", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "rice", review.publishedCookingFactors
        ))
        assertNull(RecipeCookingFactorCalculator.estimateFinishedYieldGrams(
            recipe, review.publishedCookingFactors
        ))
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(review.estimatedYieldSourceReference)
        assertNull(review.estimatedYieldEvidence)
        assertNull(review.independentlyRecalculatedCookedNutrition)
        assertNull(recipe.cookedYieldGrams)

        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertFalse(audit.physicalTrialDocumented)
        assertFalse(audit.skuLabelCleared)
    }
}
