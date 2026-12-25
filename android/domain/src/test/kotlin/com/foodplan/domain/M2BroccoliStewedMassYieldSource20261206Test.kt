package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2BroccoliStewedMassYieldSource20261206Test {
    @Test fun publishedYieldSupportsOnlyAnApproximateStewedBroccoliComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_tofu_veg_rice" }
        val review = M2PublishedMethodBulk20261024.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single()

        assertEquals("broccoli", factor.ingredientId)
        assertEquals(setOf(3, 4), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(1.02, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 19"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 30"))
        assertTrue(factor.sourceRecordLocator.contains("M2_BROCCOLI_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "204cf0528da012395619f79bc708eca14a7a0e62153621b2ed9ff1329ddd1677",
            factor.sourceFactSha256
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("edible-part yield 1.02 ± 0.02"))
        assertTrue(factor.sourceFactSnapshot.contains("n=3"))
        assertTrue(factor.sourceFactSnapshot.contains("m.S=with salt and spice"))
        assertEquals(1.02, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("raw broccoli"))
        assertTrue(factor.ingredientState.contains("321900"))
        assertTrue(factor.cookingMethod.contains("stew", ignoreCase = true))
        assertTrue(factor.cookingMethod.contains("water", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("approximate component-only", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("salt and spice"))
        assertTrue(factor.applicabilityNotes.contains("n=3"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("broccoli:steps=[3, 4]:FINISHED_YIELD=1.02"))
        assertEquals(183.6, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "broccoli", review.publishedCookingFactors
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
