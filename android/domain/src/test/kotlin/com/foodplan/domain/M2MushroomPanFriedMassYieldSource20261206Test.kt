package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2MushroomPanFriedMassYieldSource20261206Test {
    @Test fun publishedCookingLossSupportsOnlyThePanFriedMushroomComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_mushroom_pasta" }
        val review = M2PublishedMethodReviewBatch3_20261024.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single { it.ingredientId == "mushroom" }

        assertEquals(setOf(2), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.547, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.PERCENT, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("doi.org/10.1111/ijfs.16666"))
        assertTrue(factor.sourceRecordLocator.contains("Table 1"))
        assertTrue(factor.sourceRecordLocator.contains("M2_MUSHROOM_PAN_FRY_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "cc0659ce99dbcae5a9dfd190c740994a853b84c2a21dda4a5aa71c4a71e381f0",
            factor.sourceFactSha256
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("Agaricus bisporus"))
        assertTrue(factor.sourceFactSnapshot.contains("cooking loss 45.30 ± 1.78%"))
        assertTrue(factor.sourceFactSnapshot.contains("n=3"))
        assertTrue(factor.sourceFactSnapshot.contains("200 °C for 10 min"))
        assertEquals(54.70, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("FDC 169251"))
        assertTrue(factor.ingredientState.contains("raw"))
        assertTrue(factor.cookingMethod.contains("pan-fry", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("approximate component-only", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("oil", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("n=3"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("mushroom:steps=[2]:FINISHED_YIELD=0.547"))
        assertEquals(98.46, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "mushroom", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "tomato", review.publishedCookingFactors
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
