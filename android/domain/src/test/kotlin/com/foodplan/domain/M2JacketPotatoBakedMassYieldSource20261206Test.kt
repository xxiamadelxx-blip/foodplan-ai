package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2JacketPotatoBakedMassYieldSource20261206Test {
    private val sourceSnapshot =
        "Bognár (2002), Table 21: “Potato, with peel, baked, barbecue”; raw product FR o.Z; " +
            "cooking e/g. Yield factor including waste 0.81 ± 0.03; edible-part yield " +
            "0.68 ± 0.03; n=4. The report defines the yield factor as cooked weight divided " +
            "by ready-to-cook ingredient weight, excluding cooking medium. Codes: e = oven " +
            "hot-air cooking; g = grill/broil/barbecue."

    @Test fun bakedSkinOnPotatoEvidenceEstimatesOnlyThePotatoComponentMass() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_baked_potato_cottage_cucumber"
        }
        assertEquals(
            "e7a3d2111762a6d29edcb4b40f1ffb9249efedc005f82c2a90154300dc178a62",
            RecipeEvidenceAudit.fingerprint(recipe)
        )
        assertTrue(recipe.steps[0].contains("кожуру"))
        assertTrue(recipe.steps[1].contains("Запекайте картофель"))

        val review = M2PublishedMethodBulkFourth20261025.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single()

        assertEquals("potato", factor.ingredientId)
        assertEquals(setOf(1, 2), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.81, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertEquals(0.81, factor.sourceNumericValue, 0.000001)
        assertEquals("https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
            factor.sourceReference)
        assertEquals(
            "f32fb8362dcaf276098aefd84a5196653c36b377a90f6a38452f200c541fa727",
            factor.sourceFactSha256
        )
        assertTrue(factor.sourceRecordLocator.contains("Table 21"))
        assertTrue(factor.sourceRecordLocator.contains("M2_JACKET_POTATO_BAKED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(sourceSnapshot, factor.sourceFactSnapshot)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.ingredientState.contains("skin-on"))
        assertTrue(factor.ingredientState.contains("170026"))
        assertTrue(factor.cookingMethod.contains("whole"))
        assertTrue(factor.cookingMethod.contains("bake", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("approximate potato-component only", true))
        assertTrue(factor.applicabilityNotes.contains("0.68 edible-part factor"))
        assertTrue(factor.applicabilityNotes.contains("259.2 g"))
        assertTrue(factor.applicabilityNotes.contains("whole-dish finished yield"))
        assertTrue(factor.applicabilityNotes.contains("cooked nutrition"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("potato:steps=[1, 2]:FINISHED_YIELD=0.81"))
        assertEquals(259.2, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "potato", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "cottage_cheese", review.publishedCookingFactors
        ))
        assertNull(RecipeCookingFactorCalculator.estimateFinishedYieldGrams(
            recipe, review.publishedCookingFactors
        ))
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(review.estimatedYieldSourceReference)
        assertNull(review.estimatedYieldEvidence)
        assertNull(review.independentlyRecalculatedCookedNutrition)
        assertNull(recipe.cookedYieldGrams)

        val cookedEvidence = review.publishedCookedComponentNutritionEvidence.single()
        assertEquals("potato", cookedEvidence.ingredientId)
        assertEquals(setOf(1, 2), cookedEvidence.coveredRecipeStepNumbers)
        assertEquals("https://fdc.nal.usda.gov/food-details/170093/nutrients",
            cookedEvidence.sourceReference)
        assertTrue(cookedEvidence.sourceRecordLocator.contains("FDC 170093"))
        assertTrue(cookedEvidence.sourceFactSnapshot.length in 501..800)
        assertTrue(cookedEvidence.sourceFactSnapshot.contains("NDB 11674"))
        assertTrue(cookedEvidence.sourceFactSnapshot.contains("published 2019-04-01"))
        assertTrue(cookedEvidence.sourceFactSnapshot.contains("row 1494294; dp=0; d=49"))
        assertTrue(cookedEvidence.sourceFactSnapshot.contains("row 1494271; dp=21; d=1"))
        assertEquals("ade7ffb0fe02361518748a7ef17ea88155f29da920bf378109272ab435a82113",
            cookedEvidence.sourceFactSha256)
        assertEquals(cookedEvidence.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(cookedEvidence.sourceFactSnapshot))
        assertEquals(Nutrition(93.0, 2.5, 0.13, 21.15), cookedEvidence.nutritionPer100g)
        val cookedComponent = RecipeCookingFactorCalculator.estimateCookedComponentNutrition(
            recipe, cookedEvidence, review.publishedCookingFactors
        )!!
        assertEquals(259.2, cookedComponent.estimatedCookedWeightGrams, 0.000001)
        assertEquals(241.056, cookedComponent.nutrition.kcal, 0.000001)
        assertEquals(6.48, cookedComponent.nutrition.protein, 0.000001)
        assertEquals(0.33696, cookedComponent.nutrition.fat, 0.000001)
        assertEquals(54.8208, cookedComponent.nutrition.carbs, 0.000001)

        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertFalse(RecipeAuditIssue.COOKED_COMPONENT_NUTRITION_EVIDENCE_INVALID in audit.issues)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertFalse(audit.physicalTrialDocumented)
        assertFalse(audit.skuLabelCleared)
    }
}
