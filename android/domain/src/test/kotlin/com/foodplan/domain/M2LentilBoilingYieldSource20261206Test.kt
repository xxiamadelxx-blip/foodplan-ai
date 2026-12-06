package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2LentilBoilingYieldSource20261206Test {
    @Test fun publishedBoilingYieldIsLimitedToTheDrainedLentilComponent() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_lentil_cucumber_salad" }
        val review = M2PublishedMethodBulkTenth20261205.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single()

        assertEquals("lentils", factor.ingredientId)
        assertEquals(setOf(1), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(2.72, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("10.12957/demetra.2025.84700"))
        assertTrue(factor.sourceRecordLocator.contains("Table 2"))
        assertTrue(factor.sourceRecordLocator.contains("M2_LENTIL_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals("95a8648e291ca646020eeee3c4702a337b9ed3c78ee92df561581e86a83abb25",
            factor.sourceFactSha256)
        assertTrue(factor.sourceFactSnapshot.length <= 500)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("2.72"))
        assertTrue(factor.sourceFactSnapshot.contains("100 g"))
        assertEquals(2.72, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("generic"))
        assertTrue(factor.cookingMethod.contains("boil"))
        assertTrue(factor.applicabilityNotes.contains("approximate"))
        assertTrue(factor.applicabilityNotes.contains("lentil component only"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("lentils:steps=[1]:FINISHED_YIELD=2.72"))
        assertEquals(258.4, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "lentils", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "cucumber", review.publishedCookingFactors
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
    }
}
