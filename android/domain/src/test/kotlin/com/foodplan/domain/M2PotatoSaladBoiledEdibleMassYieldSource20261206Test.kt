package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2PotatoSaladBoiledEdibleMassYieldSource20261206Test {
    private val sourceSnapshot =
        "Bognár (2002), Table 21, PDF p. 32: “Potato, with peel, boiled” " +
            "(FR o.Z/m.S; cooking code a) and “Potato, with peel, steamed” " +
            "(FR o.Z/m.S; cooking code b) each report a yield factor with waste of " +
            "0.98 ± 0.01 and an edible-part factor of 0.80 ± 0.02. The data are reported " +
            "separately, not pooled: n=86 for boiled potato and n=50 for steamed potato. " +
            "The report defines yield factor as cooked weight divided by ready-to-cook " +
            "ingredient weight; cooking media are excluded from the input denominator."

    @Test fun boiledAndPeeledPotatoEvidenceEstimatesOnlyEdiblePotatoComponentMass() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_potato_egg_cucumber_salad"
        }
        assertEquals(
            "4369b651192d813daa58e3d65fa0daf0ee93aca0e3224dcb9a1d519e7627d523",
            RecipeEvidenceAudit.fingerprint(recipe)
        )
        assertTrue(recipe.steps[0].contains("Отварите картофель"))
        assertTrue(recipe.steps[1].contains("очистите"))

        val review = M2PublishedMethodBulkFourth20261025.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single()

        assertEquals("potato", factor.ingredientId)
        assertEquals(setOf(1, 2), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.80, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertEquals(0.80, factor.sourceNumericValue, 0.000001)
        assertEquals("https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
            factor.sourceReference)
        assertEquals(
            "1d2071e2451bc7c0523ff79e25af1013042aba0e7cb0d2ffeb783d3f07309fe0",
            factor.sourceFactSha256
        )
        assertTrue(factor.sourceRecordLocator.contains("Table 21"))
        assertTrue(factor.sourceRecordLocator.contains("edible-part factor"))
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_POTATO_SALAD_BOILED_EDIBLE_MASS_SOURCE_CHECK_20261206.md"
        ))
        assertEquals(sourceSnapshot, factor.sourceFactSnapshot)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.ingredientState.contains("skin-on"))
        assertTrue(factor.ingredientState.contains("170026"))
        assertTrue(factor.cookingMethod.contains("boil", ignoreCase = true))
        assertTrue(factor.cookingMethod.contains("peel", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("approximate edible-component-only", true))
        assertTrue(factor.applicabilityNotes.contains("0.98 factor with waste"))
        assertTrue(factor.applicabilityNotes.contains("208 g"))
        assertTrue(factor.applicabilityNotes.contains("whole-salad finished yield"))
        assertTrue(factor.applicabilityNotes.contains("cooked nutrition"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("potato:steps=[1, 2]:FINISHED_YIELD=0.8"))
        assertEquals(208.0, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "potato", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "egg", review.publishedCookingFactors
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
