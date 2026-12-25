package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2TomatoStewedMassYieldSource20261206Test {
    @Test fun broadPublishedGroupSupportsOnlyAnApproximateTomatoComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_vegetable_chickpea_stew"
        }
        val review = M2PublishedMethodBulk20261024.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single {
            it.ingredientId == "tomato"
        }

        assertEquals(setOf(4), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.76, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains(
            "fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 19"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 30"))
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_TOMATO_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "a1eb2fb4c21251a9c834f396c45ac024618ea1be063fb355035df5f3177b3839",
            factor.sourceFactSha256
        )
        assertEquals(
            "Bognár (2002), Table 19 PDF p. 30: ‘Fruit vegetables, stew’; " +
                "raw state FR m.Z; cooking code c; edible-part yield " +
                "0.76 ± 0.09; n=3. Legend: FR=fresh/raw; m.Z=with ingredients " +
                "from common German recipe; c=stew, pressure stew, " +
                "microwave stew.",
            factor.sourceFactSnapshot
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertEquals(0.76, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("raw ripe red tomato"))
        assertTrue(factor.ingredientState.contains("170457"))
        assertTrue(factor.applicabilityNotes.contains("n=3"))
        assertTrue(factor.applicabilityNotes.contains("does not identify group members"))
        assertTrue(factor.applicabilityNotes.contains("component-only"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("tomato:steps=[4]:FINISHED_YIELD=0.76"))
        assertEquals(129.2, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "tomato", review.publishedCookingFactors
        )!!, 0.000001)
        assertEquals(81.4, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "bell_pepper", review.publishedCookingFactors
        )!!, 0.000001)
        assertEquals(131.4, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "zucchini", review.publishedCookingFactors
        )!!, 0.000001)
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
