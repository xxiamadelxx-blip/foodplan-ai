package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2ZucchiniStewedMassYieldSource20261206Test {
    @Test fun publishedYieldSupportsOnlyAnApproximateStewedZucchiniComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_vegetable_chickpea_stew"
        }
        val review = M2PublishedMethodBulk20261024.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single { it.ingredientId == "zucchini" }

        assertEquals(setOf(4), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.73, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains(
            "fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 19"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 30"))
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_ZUCCHINI_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "c026a16580fc6f7ee6c3af4ae01842ec42eb353db269577d72ae486b6dee1c25",
            factor.sourceFactSha256
        )
        assertEquals(
            "Bognár (2002), Table 19 PDF p. 30: Zucchini, stew; raw state FR m.Z; cooking code c; edible-part yield 0.73 ± 0.03; n=3. Legend: FR=fresh/raw; m.Z=with ingredients from common German recipe; c=stew, pressure stew, microwave stew.",
            factor.sourceFactSnapshot
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("Zucchini, stew"))
        assertTrue(factor.sourceFactSnapshot.contains("edible-part yield 0.73 ± 0.03"))
        assertTrue(factor.sourceFactSnapshot.contains("n=3"))
        assertTrue(factor.sourceFactSnapshot.contains("m.Z=with ingredients"))
        assertTrue(factor.sourceFactSnapshot.contains("c=stew"))
        assertEquals(0.73, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("raw zucchini"))
        assertTrue(factor.ingredientState.contains("169291"))
        assertTrue(factor.cookingMethod.contains("stew", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("approximate component-only", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("n=3"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("zucchini:steps=[4]:FINISHED_YIELD=0.73"))
        assertEquals(131.4, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "zucchini", review.publishedCookingFactors
        )!!, 0.000001)
        assertEquals(129.2, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "tomato", review.publishedCookingFactors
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
