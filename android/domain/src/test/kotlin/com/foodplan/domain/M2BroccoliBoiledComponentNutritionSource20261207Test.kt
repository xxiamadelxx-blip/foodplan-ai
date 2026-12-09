package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2BroccoliBoiledComponentNutritionSource20261207Test {
    private val recipe get() = OfflineRecipes.curatedDrafts.single {
        it.id == "cur_broccoli_cheese_pasta_sauce"
    }
    private val review get() = M2PublishedMethodReviews.reviews.getValue(recipe.id)
    private val broccoliYield get() = review.publishedCookingFactors.single {
        it.ingredientId == "broccoli" &&
            it.factorType == PublishedCookingFactorType.FINISHED_YIELD
    }
    private val broccoliComposition get() = review.publishedCookedComponentNutritionEvidence.single {
        it.ingredientId == "broccoli"
    }

    @Test fun cookedNutritionAppliesOnlyToTheBoiledBroccoliComponent() {
        val recipe = recipe
        val review = review
        val factor = broccoliYield
        val composition = broccoliComposition

        assertEquals("https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
            factor.sourceReference)
        assertEquals(setOf(2), factor.coveredRecipeStepNumbers)
        assertEquals(1.11, factor.factorValue, 0.000001)
        assertTrue(factor.sourceFactSnapshot.contains("1.11 ± 0.02"))
        assertTrue(factor.sourceFactSnapshot.contains("n=3"))
        assertTrue(factor.sourceFactSnapshot.contains("with salt and spice"))

        assertEquals("https://fdc.nal.usda.gov/food-details/169967/nutrients",
            composition.sourceReference)
        assertTrue(composition.sourceRecordLocator.contains("FDC 169967 (NDB 11091)"))
        assertTrue(composition.sourceRecordLocator.contains(
            "m2-cooked-broccoli-fdc-169967-sr-legacy-201804-20261207.json"
        ))
        assertEquals(setOf(2), composition.coveredRecipeStepNumbers)
        assertEquals(Nutrition(35.0, 2.38, 0.41, 7.18), composition.nutritionPer100g)
        assertEquals("b96d14acc7b669f6d1e7443ad37a004494e9cc886f29a187fe1066f22dd42718",
            composition.sourceFactSha256)
        assertEquals(composition.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(composition.sourceFactSnapshot))
        assertTrue(composition.sourceFactSnapshot.contains("energy 35.0 kcal"))
        assertTrue(composition.sourceFactSnapshot.contains("row 1483810; dp=0; d=49"))
        assertTrue(composition.sourceFactSnapshot.contains("row 1483745; dp=7; d=42"))
        assertTrue(composition.applicabilityNotes.contains("does not specify draining"))
        assertTrue(composition.applicabilityNotes.contains("n=3"))

        assertEquals(235, recipe.ingredients.single { it.id == "broccoli" }.grams)
        val cookedMass = RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "broccoli", review.publishedCookingFactors
        )!!
        assertEquals(260.85, cookedMass, 0.000001)
        val cookedComponent = RecipeCookingFactorCalculator.estimateCookedComponentNutrition(
            recipe, composition, review.publishedCookingFactors
        )!!
        assertEquals("broccoli", cookedComponent.ingredientId)
        assertEquals(260.85, cookedComponent.estimatedCookedWeightGrams, 0.000001)
        assertEquals(91.2975, cookedComponent.nutrition.kcal, 0.000001)
        assertEquals(6.20823, cookedComponent.nutrition.protein, 0.000001)
        assertEquals(1.069485, cookedComponent.nutrition.fat, 0.000001)
        assertEquals(18.72903, cookedComponent.nutrition.carbs, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateCookedComponentNutrition(
            recipe, composition, review.publishedCookingFactors.filterNot { it.ingredientId == "broccoli" }
        ))
        assertNull(RecipeCookingFactorCalculator.estimateCookedNutrition(
            recipe, review.publishedCookingFactors
        ))
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(recipe.cookedYieldGrams)
        assertNull(review.independentlyRecalculatedCookedNutrition)
        assertEquals(RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE, review.nutritionBasis)

        val queue = M2DocumentaryReviewQueue.generateCsv()
        assertTrue(queue.contains("broccoli:steps=[2]:FINISHED_YIELD=1.11"))
        assertTrue(queue.contains("per100g=Nutrition(kcal=35.0, protein=2.38, fat=0.41, carbs=7.18)"))
        assertTrue(queue.contains("component_kcal=91.2975"))
        assertTrue(queue.contains("component_carbs_g=18.72903"))

        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(RecipeAuditIssue.COOKED_COMPONENT_NUTRITION_EVIDENCE_INVALID in audit.issues)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertTrue(RecipeAuditNotice.RAW_INPUT_NUTRITION_APPROXIMATE in audit.notices)
    }

    @Test fun sourceNutritionTamperingInvalidatesComponentEvidence() {
        val original = review
        val altered = original.copy(
            publishedCookedComponentNutritionEvidence = original.publishedCookedComponentNutritionEvidence
                .map { evidence ->
                    if (evidence.ingredientId == "broccoli") evidence.copy(
                        nutritionPer100g = evidence.nutritionPer100g.copy(carbs = 7.17)
                    ) else evidence
                }
        )
        val audit = RecipeEvidenceAudit.inspect(recipe, altered)
        assertTrue(RecipeAuditIssue.COOKED_COMPONENT_NUTRITION_EVIDENCE_INVALID in audit.issues)
        assertFalse(audit.documentedReady)
    }
}
