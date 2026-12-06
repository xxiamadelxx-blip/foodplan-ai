package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2PotatoMassYieldSource20261206Test {
    @Test fun publishedYieldIsLimitedToAnApproximatePotatoComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_turkey_potato_cheese_bake"
        }
        val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single()

        assertEquals("potato", factor.ingredientId)
        assertEquals(setOf(1, 2), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.81, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 21"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 32"))
        assertTrue(factor.sourceRecordLocator.contains("M2_POTATO_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "f32fb8362dcaf276098aefd84a5196653c36b377a90f6a38452f200c541fa727",
            factor.sourceFactSha256
        )
        assertTrue(factor.sourceFactSha256 ==
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("including waste 0.81 ± 0.03"))
        assertTrue(factor.sourceFactSnapshot.contains("0.68 ± 0.03 edible-part yield"))
        assertTrue(factor.sourceFactSnapshot.contains("n=4"))
        assertEquals(0.81, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("raw skin-on potato"))
        assertTrue(factor.cookingMethod.contains("grill/broil/barbecue"))
        assertTrue(factor.applicabilityNotes.contains("approximate", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("potato-component only"))
        assertTrue(factor.applicabilityNotes.contains("mixed tray"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("potato:steps=[1, 2]:FINISHED_YIELD=0.81"))
        assertEquals(93.15, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "potato", review.publishedCookingFactors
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
