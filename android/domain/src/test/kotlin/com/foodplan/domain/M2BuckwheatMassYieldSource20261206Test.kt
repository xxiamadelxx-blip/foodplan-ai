package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2BuckwheatMassYieldSource20261206Test {
    @Test fun publishedYieldIsLimitedToAnApproximateBuckwheatComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_pork_buckwheat" }
        val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single { it.ingredientId == "buckwheat" }
        val cookedComposition = review.publishedCookedComponentNutritionEvidence.single {
            it.ingredientId == "buckwheat"
        }

        assertEquals("buckwheat", factor.ingredientId)
        assertEquals(setOf(1), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(2.65, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("ageconsearch.umn.edu/record/257642"))
        assertTrue(factor.sourceRecordLocator.contains("Table 2"))
        assertTrue(factor.sourceRecordLocator.contains("M2_BUCKWHEAT_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "3f6af529ef555b372016278f2331098c3d9f986485141513e7e700680023ea98",
            factor.sourceFactSha256
        )
        assertTrue(factor.sourceFactSnapshot.length <= 500)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("264.52 g"))
        assertTrue(factor.sourceFactSnapshot.contains("three trials"))
        assertEquals(2.65, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("dry roasted buckwheat"))
        assertTrue(factor.cookingMethod.contains("7–10 min"))
        assertTrue(factor.cookingMethod.contains("20 min"))
        assertTrue(factor.applicabilityNotes.contains("approximate", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("component only"))
        assertTrue(factor.applicabilityNotes.contains("not the same cooking method"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("buckwheat:steps=[1]:FINISHED_YIELD=2.65"))
        assertEquals(212.0, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "buckwheat", review.publishedCookingFactors
        )!!, 0.000001)
        assertEquals("https://fdc.nal.usda.gov/food-details/170686/nutrients",
            cookedComposition.sourceReference)
        assertTrue(cookedComposition.sourceRecordLocator.contains("FDC 170686"))
        assertTrue(cookedComposition.sourceRecordLocator.contains(
            "m2-cooked-buckwheat-fdc-170686-20261207.json"
        ))
        assertTrue(cookedComposition.cookedIngredientState.contains("Fagopyrum esculentum"))
        assertTrue(cookedComposition.applicabilityNotes.contains("not a matched batch"))
        assertEquals(Nutrition(92.0, 3.38, 0.62, 19.94), cookedComposition.nutritionPer100g)
        assertEquals("e80e86645d46edf22642405477f017b1be805cf97ae7d55872718201e453d894",
            cookedComposition.sourceFactSha256)
        assertEquals(cookedComposition.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(cookedComposition.sourceFactSnapshot))
        assertTrue(cookedComposition.sourceFactSnapshot.contains("calculated/imputed, 0 data points"))
        val cookedComponentNutrition = RecipeCookingFactorCalculator
            .estimateCookedComponentNutrition(recipe, cookedComposition, review.publishedCookingFactors)!!
        assertEquals(212.0, cookedComponentNutrition.estimatedCookedWeightGrams, 0.000001)
        assertEquals(195.04, cookedComponentNutrition.nutrition.kcal, 0.000001)
        assertEquals(7.1656, cookedComponentNutrition.nutrition.protein, 0.000001)
        assertEquals(1.3144, cookedComponentNutrition.nutrition.fat, 0.000001)
        assertEquals(42.2728, cookedComponentNutrition.nutrition.carbs, 0.000001)
        val queue = M2DocumentaryReviewQueue.generateCsv()
        assertTrue(queue.contains("per100g=Nutrition(kcal=92.0, protein=3.38, fat=0.62, carbs=19.94)"))
        assertTrue(queue.contains("component_kcal=195.04"))
        assertTrue(queue.contains("component_carbs_g=42.2728"))
        assertEquals(128.16, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "pork", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateFinishedYieldGrams(
            recipe, review.publishedCookingFactors
        ))
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(review.estimatedYieldSourceReference)
        assertNull(review.estimatedYieldEvidence)
        assertNull(review.independentlyRecalculatedCookedNutrition)
        assertNull(RecipeCookingFactorCalculator.estimateCookedNutrition(
            recipe, review.publishedCookingFactors
        ))
        assertNull(recipe.cookedYieldGrams)

        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertFalse(audit.physicalTrialDocumented)
        assertFalse(audit.skuLabelCleared)
    }
}
