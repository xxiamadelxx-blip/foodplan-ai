package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2PorkLoinBraisedMassYieldSource20261207Test {
    private val recipe get() = OfflineRecipes.curatedDrafts.single {
        it.id == "cur_pork_buckwheat"
    }
    private val review get() = M2PublishedMethodReviews.reviews.getValue(recipe.id)
    private val porkYield get() = review.publishedCookingFactors.single {
        it.ingredientId == "pork" &&
            it.factorType == PublishedCookingFactorType.FINISHED_YIELD
    }

    @Test fun braisedPorkLoinYieldIsAnApproximateComponentOnlyEstimate() {
        val recipe = recipe
        val review = review
        val factor = porkYield

        assertEquals("https://digitalcommons.unl.edu/coopext_swine/192", factor.sourceReference)
        assertEquals(71.2, factor.sourceNumericValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.PERCENT, factor.sourceNumericUnit)
        assertEquals(0.712, factor.factorValue, 0.000001)
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_PORK_LOIN_BRAISE_COMPONENT_YIELD_SOURCE_CHECK_20261207.md"
        ))
        assertEquals("4ebd1f6241df70fab0fd439bd8a4e7f405e881c1585b39af7b670c2024764107",
            factor.sourceFactSha256)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("71.2% ± 2.42 percentage points"))
        assertEquals(setOf(4), factor.coveredRecipeStepNumbers)
        assertEquals(128.16, RecipeCookingFactorCalculator
            .estimateIngredientCookedWeightGrams(recipe, "pork", review.publishedCookingFactors)!!,
            0.000001)

        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(audit.skuLabelCleared)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertTrue(RecipeAuditNotice.RAW_INPUT_NUTRITION_APPROXIMATE in audit.notices)
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(review.independentlyRecalculatedCookedNutrition)
        assertNull(RecipeCookingFactorCalculator
            .estimateFinishedYieldGrams(recipe, review.publishedCookingFactors))
    }

    @Test fun sourceNumberTamperingInvalidatesTheFactorEvidence() {
        val original = review
        val tampered = original.copy(publishedCookingFactors =
            original.publishedCookingFactors.map { factor ->
                if (factor.ingredientId == "pork") factor.copy(sourceNumericValue = 72.0)
                else factor
            })

        val audit = RecipeEvidenceAudit.inspect(recipe, tampered)
        assertTrue(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertFalse(audit.documentedReady)
    }
}
