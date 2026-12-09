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

    @Test fun cookedPorkCompositionRemainsAnApproximateComponentEstimate() {
        val recipe = recipe
        val review = review
        val evidence = review.publishedCookedComponentNutritionEvidence.single {
            it.ingredientId == "pork"
        }

        assertEquals("https://fdc.nal.usda.gov/food-details/167819/nutrients", evidence.sourceReference)
        assertTrue(evidence.sourceRecordLocator.contains(
            "m2-cooked-pork-fdc-167819-sr-legacy-201804-20261207.json"
        ))
        assertEquals(setOf(4), evidence.coveredRecipeStepNumbers)
        assertEquals(Nutrition(239.0, 27.23, 13.62, 0.0), evidence.nutritionPer100g)
        assertEquals("ad1feb1104b07aa5e10cc2922fb08660ca64e4b5c103199003740985eaa18157",
            evidence.sourceFactSha256)
        assertTrue(evidence.sourceFactSnapshot.length in 20..500)
        assertEquals(evidence.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(evidence.sourceFactSnapshot))
        assertTrue(evidence.sourceFactSnapshot.contains("dp=0; d=49"))
        assertTrue(evidence.applicabilityNotes.contains("Do not treat the estimates as matched-batch"))

        val estimate = RecipeCookingFactorCalculator.estimateCookedComponentNutrition(
            recipe, evidence, review.publishedCookingFactors
        )!!
        assertEquals(128.16, estimate.estimatedCookedWeightGrams, 0.000001)
        assertEquals(306.3024, estimate.nutrition.kcal, 0.000001)
        assertEquals(34.897968, estimate.nutrition.protein, 0.000001)
        assertEquals(17.455392, estimate.nutrition.fat, 0.000001)
        assertEquals(0.0, estimate.nutrition.carbs, 0.000001)

        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertNull(review.independentlyRecalculatedCookedNutrition)
        assertNull(review.estimatedFinishedYieldGrams)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertFalse(audit.skuLabelCleared)
    }
}
