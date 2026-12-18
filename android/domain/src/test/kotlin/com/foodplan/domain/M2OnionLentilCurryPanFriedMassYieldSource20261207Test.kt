package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2OnionLentilCurryPanFriedMassYieldSource20261207Test {
    @Test fun publishedYieldSupportsOnlyAnApproximatePanFriedOnionComponentAtStepTwo() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_lentil_vegetable_curry"
        }
        val review = M2PublishedMethodBulk20261024.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single {
            it.ingredientId == "onion"
        }

        assertEquals(setOf(2), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.83, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 17"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 28"))
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_ONION_LENTIL_CURRY_PAN_FRY_MASS_YIELD_SOURCE_CHECK_20261207.md"))
        assertEquals(
            "ba3cb290384006c5b1bc5fc904f668759533b89311a468bdd88d6eb60458854c",
            factor.sourceFactSha256
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("edible-part yield 0.83 ± 0.02"))
        assertTrue(factor.sourceFactSnapshot.contains("n=3"))
        assertTrue(factor.sourceFactSnapshot.contains("m.F=with ingredients and fat uptake"))
        assertTrue(factor.sourceFactSnapshot.contains("d=pan-frying"))
        assertEquals(0.83, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("raw onion"))
        assertTrue(factor.ingredientState.contains("170000"))
        assertTrue(factor.cookingMethod.contains("pan-fry", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("approximate component-only", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("intermediate"))
        assertTrue(factor.applicabilityNotes.contains("bell pepper"))
        assertTrue(factor.applicabilityNotes.contains("fat uptake"))
        assertTrue(factor.applicabilityNotes.contains("n=3"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("onion:steps=[2]:FINISHED_YIELD=0.83"))
        assertEquals(62.25, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "onion", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "bell_pepper", review.publishedCookingFactors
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
