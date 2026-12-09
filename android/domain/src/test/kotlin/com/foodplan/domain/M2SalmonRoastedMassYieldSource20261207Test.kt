package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2SalmonRoastedMassYieldSource20261207Test {
    private val recipe get() = OfflineRecipes.curatedDrafts.single {
        it.id == "cur_salmon_tomato_millet_bake"
    }
    private val review get() = M2PublishedMethodReviews.reviews.getValue(recipe.id)
    private val salmonYield get() = review.publishedCookingFactors.single {
        it.ingredientId == "salmon" &&
            it.factorType == PublishedCookingFactorType.FINISHED_YIELD
    }

    @Test fun roastedSalmonYieldIsAnApproximateComponentOnlyEstimate() {
        val recipe = recipe
        val review = review
        val factor = salmonYield

        assertEquals("https://doi.org/10.3390/molecules25235661", factor.sourceReference)
        assertEquals(88.4, factor.sourceNumericValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.PERCENT, factor.sourceNumericUnit)
        assertEquals(0.884, factor.factorValue, 0.000001)
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_SALMON_ROASTED_COMPONENT_YIELD_SOURCE_CHECK_20261207.md"
        ))
        assertEquals("dd8056f3f3d3b7130276d72c2571901c24d2b37813e5a1cebe922bb4887aa1dc",
            factor.sourceFactSha256)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("cooking loss 11.6 ± 1.1%"))
        assertTrue(factor.sourceFactSnapshot.contains("Table 1 n is ambiguous"))
        assertEquals(setOf(3), factor.coveredRecipeStepNumbers)
        assertEquals(167.96, RecipeCookingFactorCalculator
            .estimateIngredientCookedWeightGrams(recipe, "salmon", review.publishedCookingFactors)!!,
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
                if (factor.ingredientId == "salmon") factor.copy(sourceNumericValue = 88.3)
                else factor
            })

        val audit = RecipeEvidenceAudit.inspect(recipe, tampered)
        assertTrue(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertFalse(audit.documentedReady)
    }
}
