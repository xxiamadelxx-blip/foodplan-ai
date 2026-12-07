package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2MilletBoiledComponentYieldSource20261207Test {
    private val recipe get() = OfflineRecipes.curatedDrafts.single {
        it.id == "cur_salmon_tomato_millet_bake"
    }
    private val review get() = M2PublishedMethodReviews.reviews.getValue(recipe.id)
    private val milletYield get() = review.publishedCookingFactors.single {
        it.ingredientId == "millet" &&
            it.factorType == PublishedCookingFactorType.FINISHED_YIELD
    }

    @Test fun bognarYieldAppliesOnlyToSeparatelyBoiledMilletComponent() {
        val recipe = recipe
        val review = review
        val factor = milletYield

        assertEquals("https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
            factor.sourceReference)
        assertTrue(factor.sourceRecordLocator.contains("Table 29"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 38"))
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_MILLET_BOILED_COMPONENT_YIELD_SOURCE_CHECK_20261207.md"
        ))
        assertEquals("millet", factor.ingredientId)
        assertEquals(setOf(1), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(2.40, factor.factorValue, 0.000001)
        assertEquals(2.40, factor.sourceNumericValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertEquals("0855408890d86f7d60f943c3a78f2225a942ba22482a7bb234466d1a7fef14f8",
            factor.sourceFactSha256)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("2.40 ± 0.02"))
        assertTrue(factor.sourceFactSnapshot.contains("n=3"))
        assertTrue(factor.sourceFactSnapshot.contains("m.S=with salt and spice"))
        assertTrue(factor.sourceFactSnapshot.contains("without boiling water"))
        assertTrue(factor.ingredientState.contains("FDC 169702"))
        assertTrue(factor.cookingMethod.contains("step 1"))
        assertTrue(factor.applicabilityNotes.contains("does not specify FoodPlan species"))

        assertEquals(80, recipe.ingredients.single { it.id == "millet" }.grams)
        assertEquals(192.0, RecipeCookingFactorCalculator
            .estimateIngredientCookedWeightGrams(recipe, "millet", review.publishedCookingFactors)!!,
            0.000001)
        assertEquals(167.96, RecipeCookingFactorCalculator
            .estimateIngredientCookedWeightGrams(recipe, "salmon", review.publishedCookingFactors)!!,
            0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "tomato", review.publishedCookingFactors
        ))
        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("millet:steps=[1]:FINISHED_YIELD=2.4"))

        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(review.estimatedYieldSourceReference)
        assertNull(review.estimatedYieldEvidence)
        assertNull(recipe.cookedYieldGrams)
        assertNull(review.independentlyRecalculatedCookedNutrition)
        assertEquals(RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE, review.nutritionBasis)
        assertNull(RecipeCookingFactorCalculator
            .estimateFinishedYieldGrams(recipe, review.publishedCookingFactors))

        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertTrue(RecipeAuditNotice.RAW_INPUT_NUTRITION_APPROXIMATE in audit.notices)
    }

    @Test fun sourceNumericValueAndCapturedFactTamperingInvalidateEvidence() {
        val original = review

        val numericTamper = original.copy(publishedCookingFactors =
            original.publishedCookingFactors.map { factor ->
                if (factor.ingredientId == "millet") factor.copy(sourceNumericValue = 2.39)
                else factor
            })
        val numericAudit = RecipeEvidenceAudit.inspect(recipe, numericTamper)
        assertTrue(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in numericAudit.issues)
        assertFalse(numericAudit.documentedReady)

        val capturedFactTamper = original.copy(publishedCookingFactors =
            original.publishedCookingFactors.map { factor ->
                if (factor.ingredientId == "millet") {
                    factor.copy(sourceFactSnapshot = factor.sourceFactSnapshot.replace("2.40", "2.41"))
                } else factor
            })
        val capturedFactAudit = RecipeEvidenceAudit.inspect(recipe, capturedFactTamper)
        assertTrue(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in capturedFactAudit.issues)
        assertFalse(capturedFactAudit.documentedReady)
    }
}
