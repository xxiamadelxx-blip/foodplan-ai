package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2BraisedBeefRetailYieldSource20261207Test {
    @Test fun broadBraisedRowSupportsOnlyAnApproximateBeefComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_beef_chickpea_braise"
        }
        val review = M2PublishedMethodBulkFourth20261025.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single {
            it.ingredientId == "beef"
        }

        assertEquals(setOf(2, 3), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.67, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.PERCENT, factor.sourceNumericUnit)
        assertEquals(67.0, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.sourceReference.contains("USDA_CookingYields_MeatPoultry.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("group 13"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p.32/printed p.30"))
        assertTrue(factor.ingredientState.contains("FDC 168609"))
        assertTrue(factor.cookingMethod.contains("85°C"))
        assertTrue(factor.applicabilityNotes.contains("not flank-specific"))
        assertTrue(factor.applicabilityNotes.contains("56–84%"))
        assertTrue(factor.applicabilityNotes.contains("allergen clearance"))
        assertEquals(
            "fe797f820d44d842b45447ae099c214a96e02a3d8e10fa720c78810dc83c9e01",
            factor.sourceFactSha256
        )
        assertTrue(factor.sourceFactSnapshot.contains("n=361"))
        assertTrue(factor.sourceFactSnapshot.contains("SD 7.4 pp"))
        assertTrue(factor.sourceFactSnapshot.contains("yield 67%"))
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))

        assertEquals(134.0, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "beef", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateFinishedYieldGrams(
            recipe, review.publishedCookingFactors
        ))
        assertNull(RecipeCookingFactorCalculator.estimateCookedNutrition(
            recipe, review.publishedCookingFactors
        ))
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(review.estimatedYieldSourceReference)
        assertNull(review.estimatedYieldEvidence)
        assertNull(review.independentlyRecalculatedCookedNutrition)
        assertEquals(RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE, review.nutritionBasis)
        assertNull(recipe.cookedYieldGrams)

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("beef:steps=[2, 3]:FINISHED_YIELD=0.67"))
        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertFalse(audit.physicalTrialDocumented)
        assertFalse(audit.skuLabelCleared)
    }
}
