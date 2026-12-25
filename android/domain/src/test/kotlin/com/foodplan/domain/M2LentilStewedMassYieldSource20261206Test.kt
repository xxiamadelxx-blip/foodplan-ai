package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2LentilStewedMassYieldSource20261206Test {
    @Test fun publishedYieldSupportsOnlyAnApproximateCookedLentilComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_lentil_vegetable_curry"
        }
        val review = M2PublishedMethodBulk20261024.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single {
            it.ingredientId == "lentils"
        }

        assertEquals(setOf(4), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(2.73, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains(
            "fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 20"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 31"))
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_LENTIL_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "2eb748dccf2babc2f9b81d6f2bb500b3f81a5f9584e6f61bfc247b36f42a71ff",
            factor.sourceFactSha256
        )
        assertEquals(
            "Bognár (2002), Table 20 PDF p. 31: ‘Lentils, boiled / stewed’; " +
                "raw state TP m.S; cooking codes a/c; edible-part yield " +
                "2.73 ± 0.06; n=6. Legend: TP=dried product; m.S=with salt " +
                "and spice; a=boil, pressure boil; c=stew, pressure stew, " +
                "microwave stew.",
            factor.sourceFactSnapshot
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertEquals(2.73, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("dry lentils"))
        assertTrue(factor.ingredientState.contains("172420"))
        assertTrue(factor.applicabilityNotes.contains("n=6"))
        assertTrue(factor.applicabilityNotes.contains("component-only"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("lentils:steps=[4]:FINISHED_YIELD=2.73"))
        assertEquals(273.0, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "lentils", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "tomato", review.publishedCookingFactors
        ))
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
