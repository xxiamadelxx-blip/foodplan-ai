package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2CarrotStewedMassYieldSource20261206Test {
    @Test fun publishedYieldSupportsOnlyAnApproximateStewedCarrotComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_turkey_buckwheat" }
        val review = M2PublishedMethodBulkThird20261025.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single { it.ingredientId == "carrot" }

        assertEquals(setOf(3), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.96, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 17"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 28"))
        assertTrue(factor.sourceRecordLocator.contains("M2_CARROT_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "19292f96e5449f690f14523e3dedb08e8fc5052899f01b9bfefab8a59f1c78ee",
            factor.sourceFactSha256
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("edible-part yield 0.96 ± 0.01"))
        assertTrue(factor.sourceFactSnapshot.contains("n=18"))
        assertTrue(factor.sourceFactSnapshot.contains("m.S=with salt and spice"))
        assertEquals(0.96, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("raw carrot"))
        assertTrue(factor.ingredientState.contains("170393"))
        assertTrue(factor.cookingMethod.contains("stew", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("approximate component-only", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("salt and spice"))
        assertTrue(factor.applicabilityNotes.contains("sauté"))
        assertTrue(factor.applicabilityNotes.contains("n=18"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("carrot:steps=[3]:FINISHED_YIELD=0.96"))
        assertEquals(134.4, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "carrot", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "turkey", review.publishedCookingFactors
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
