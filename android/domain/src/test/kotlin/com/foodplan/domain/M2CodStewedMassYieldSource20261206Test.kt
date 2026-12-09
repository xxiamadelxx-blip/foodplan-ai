package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2CodStewedMassYieldSource20261206Test {
    @Test fun publishedCodInSauceYieldSupportsOnlyAnApproximateComponentEstimate() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_cod_tomato_pan"
        }
        val review = M2PublishedMethodBulkSecond20261024.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single {
            it.ingredientId == "cod"
        }

        assertEquals(setOf(4), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.67, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertEquals(0.67, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.sourceReference.contains(
            "fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 13"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 24"))
        assertTrue(factor.sourceRecordLocator.contains("fish part"))
        assertTrue(factor.sourceRecordLocator.contains(
            "M2_COD_TOMATO_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "dff991cd145b268a7e5ade9666c1ad016c6905bf9206f661f6a942f781f07f0d",
            factor.sourceFactSha256
        )
        assertEquals(
            "Bognár (2002), Table 13, PDF p. 24: Cod fillet, with sauce, stewed; " +
                "raw state FR m.Z; cooking code c; edible-part yield of total " +
                "dish 1.60 ± 0.03, n=2; fish component 0.67 ± 0.03; sauce " +
                "component 0.93 ± 0.02. Legend: FR=fresh/raw; m.Z=prepared " +
                "with ingredients from a common German recipe; c=stew, pressure " +
                "stew or microwave stew.",
            factor.sourceFactSnapshot
        )
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertEquals(0.67, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.ingredientState.contains("raw Atlantic cod", ignoreCase = true))
        assertTrue(factor.ingredientState.contains("2684444"))
        assertTrue(factor.cookingMethod.contains("stew", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains(
            "approximate component-only", ignoreCase = true))
        assertTrue(factor.applicabilityNotes.contains("n=2"))

        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("cod:steps=[4]:FINISHED_YIELD=0.67"))
        assertEquals(140.7, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "cod", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "tomato", review.publishedCookingFactors
        ))
        assertNull(RecipeCookingFactorCalculator.estimateFinishedYieldGrams(
            recipe, review.publishedCookingFactors
        ))
        assertNull(RecipeCookingFactorCalculator.estimateCookedNutrition(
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
