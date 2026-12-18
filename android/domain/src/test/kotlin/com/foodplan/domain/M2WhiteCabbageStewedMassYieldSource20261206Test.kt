package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2WhiteCabbageStewedMassYieldSource20261206Test {
    @Test fun publishedYieldSupportsOnlyAnApproximateStewedCabbageComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_pork_cabbage" }
        val review = M2PublishedMethodBulk20261024.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single { it.ingredientId == "cabbage" }

        assertEquals(setOf(3), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.93, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 18"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 29"))
        assertTrue(factor.sourceRecordLocator.contains("M2_CABBAGE_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "4566830bb5766c7ef0da194e071a2a9558aa0f2bea2b646f3bfba88983f51730",
            factor.sourceFactSha256
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("edible-part yield 0.93 ± 0.11"))
        assertTrue(factor.sourceFactSnapshot.contains("n=3"))
        assertTrue(factor.sourceFactSnapshot.contains("o.Z=without any ingredients"))
        assertEquals(0.93, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("raw white cabbage"))
        assertTrue(factor.ingredientState.contains("2346407"))
        assertTrue(factor.cookingMethod.contains("stew", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("approximate component-only", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("n=3"))
        assertTrue(factor.applicabilityNotes.contains("without any ingredients"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("cabbage:steps=[3]:FINISHED_YIELD=0.93"))
        assertEquals(232.5, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "cabbage", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "pork", review.publishedCookingFactors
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
