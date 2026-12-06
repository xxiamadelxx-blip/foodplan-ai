package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2BroccoliBoiledMassYieldSource20261206Test {
    @Test fun publishedYieldSupportsOnlyAnApproximateBoiledBroccoliComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_broccoli_cheese_pasta_sauce"
        }
        val review = M2PublishedMethodBulkFourth20261025.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single()

        assertEquals("broccoli", factor.ingredientId)
        assertEquals(setOf(2), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(1.11, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 19"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 30"))
        assertTrue(factor.sourceRecordLocator.contains("M2_BROCCOLI_BOILED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "b7af2d420b58ff4fc2bacf7d833771407ad24f0bb84f4fa34fab2aa0ede4746c",
            factor.sourceFactSha256
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("Edible-part yield factor 1.11 ± 0.02"))
        assertTrue(factor.sourceFactSnapshot.contains("n=3"))
        assertTrue(factor.sourceFactSnapshot.contains("m.S as with salt and spice"))
        assertEquals(1.11, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("raw broccoli"))
        assertTrue(factor.ingredientState.contains("321900"))
        assertTrue(factor.cookingMethod.contains("boiling"))
        assertTrue(factor.applicabilityNotes.contains("approximate component-only", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("n=3"))
        assertTrue(factor.applicabilityNotes.contains("salt and spice"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("broccoli:steps=[2]:FINISHED_YIELD=1.11"))
        assertEquals(260.85, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "broccoli", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "pasta", review.publishedCookingFactors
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
