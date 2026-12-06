package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2BellPepperStewedMassYieldSource20261206Test {
    @Test fun publishedYieldSupportsOnlyAnApproximateStewedPepperComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_vegetable_chickpea_stew"
        }
        val review = M2PublishedMethodBulk20261024.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single {
            it.ingredientId == "bell_pepper"
        }

        assertEquals(setOf(4), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.74, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains(
            "fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 19"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 30"))
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_BELL_PEPPER_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "9d012b5621772e5270856d2e71418fc778a46952eb3beb7ec9ecbdd74809557a",
            factor.sourceFactSha256
        )
        assertEquals(
            "Bognár (2002), Table 19 PDF p. 30: “Paprika, stew”; raw state FR m.Z; " +
                "cooking code c; edible-part yield 0.74 ± 0.03; n=3. Legend: " +
                "FR=fresh/raw; m.Z=with ingredients from common German recipe; " +
                "c=stew, pressure stew, microwave stew.",
            factor.sourceFactSnapshot
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertEquals(0.74, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("red sweet bell pepper"))
        assertTrue(factor.ingredientState.contains("170108"))
        assertTrue(factor.applicabilityNotes.contains("n=3"))
        assertTrue(factor.applicabilityNotes.contains("component-only"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("bell_pepper:steps=[4]:FINISHED_YIELD=0.74"))
        assertEquals(81.4, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "bell_pepper", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "tomato", review.publishedCookingFactors
        ))
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "chickpeas", review.publishedCookingFactors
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
