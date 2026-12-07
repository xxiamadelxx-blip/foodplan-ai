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
    private val milletComposition get() = review.publishedCookedComponentNutritionEvidence.single {
        it.ingredientId == "millet"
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

        val composition = milletComposition
        assertEquals("https://fdc.nal.usda.gov/food-details/168871/nutrients",
            composition.sourceReference)
        assertTrue(composition.sourceRecordLocator.contains("FDC 168871"))
        assertTrue(composition.sourceRecordLocator.contains(
            "m2-cooked-millet-fdc-168871-20261207.json"
        ))
        assertEquals(setOf(1), composition.coveredRecipeStepNumbers)
        assertEquals(Nutrition(119.0, 3.51, 1.0, 23.67), composition.nutritionPer100g)
        assertEquals("9b0084dcac53f817467d7e12d06fcf7c88d4c7533bc4d4ece584c50ef4796f50",
            composition.sourceFactSha256)
        assertEquals(composition.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(composition.sourceFactSnapshot))
        assertTrue(composition.sourceFactSnapshot.contains("calculated/imputed, 0 data points"))
        assertTrue(composition.applicabilityNotes.contains("not a FoodPlan batch measurement"))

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
        val componentNutrition = RecipeCookingFactorCalculator.estimateCookedComponentNutrition(
            recipe, composition, review.publishedCookingFactors
        )!!
        assertEquals("millet", componentNutrition.ingredientId)
        assertEquals(192.0, componentNutrition.estimatedCookedWeightGrams, 0.000001)
        assertEquals(228.48, componentNutrition.nutrition.kcal, 0.000001)
        assertEquals(6.7392, componentNutrition.nutrition.protein, 0.000001)
        assertEquals(1.92, componentNutrition.nutrition.fat, 0.000001)
        assertEquals(45.4464, componentNutrition.nutrition.carbs, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateCookedComponentNutrition(
            recipe, composition, review.publishedCookingFactors.filterNot { it.ingredientId == "millet" }
        ))
        assertNull(RecipeCookingFactorCalculator.estimateCookedNutrition(
            recipe, review.publishedCookingFactors
        ))
        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("millet:steps=[1]:FINISHED_YIELD=2.4"))
        val queue = M2DocumentaryReviewQueue.generateCsv()
        assertTrue(queue.contains("per100g=Nutrition(kcal=119.0, protein=3.51, fat=1.0, carbs=23.67)"))
        assertTrue(queue.contains("component_kcal=228.48"))
        assertTrue(queue.contains("component_carbs_g=45.4464"))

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
        assertFalse(RecipeAuditIssue.COOKED_COMPONENT_NUTRITION_EVIDENCE_INVALID in audit.issues)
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

        val componentTamper = original.copy(
            publishedCookedComponentNutritionEvidence = original
                .publishedCookedComponentNutritionEvidence.map { evidence ->
                    if (evidence.ingredientId == "millet") evidence.copy(
                        nutritionPer100g = evidence.nutritionPer100g.copy(carbs = 23.66)
                    ) else evidence
                }
        )
        val componentAudit = RecipeEvidenceAudit.inspect(recipe, componentTamper)
        assertTrue(RecipeAuditIssue.COOKED_COMPONENT_NUTRITION_EVIDENCE_INVALID in
            componentAudit.issues)
        assertFalse(componentAudit.documentedReady)
    }
}
