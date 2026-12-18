package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class M2BognarLentilYieldCrossCheck20261206Test {
    @Test fun dryLentilBoilingRowIndependentlyCorroboratesTheExistingComponentEstimate() {
        val boiledLentilsFact = "Bognár (2002), Table 20, PDF p. 31: Lentils, boiled /stewed; " +
            "raw product TP m.S; cooking a/c; edible-part yield 2.73 ± 0.06; n=6. " +
            "Legend: TP=dried product; a=boil/pressure boil; c=stew, pressure stew, " +
            "microwave stew; m.S=with salt and spice."

        assertEquals(241, boiledLentilsFact.length)
        assertEquals(
            "a8d9f41bd7d77c5ecba35f60011a7b21589a7a2f31285c5eb37f27685f6c92dd",
            RecipeEvidenceAudit.sha256Utf8(boiledLentilsFact)
        )

        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_lentil_cucumber_salad"
        }
        val review = M2PublishedMethodBulkTenth20261205.reviews.getValue(recipe.id)
        val primaryFactor = review.publishedCookingFactors.single()
        assertEquals(2.72, primaryFactor.factorValue, 0.000001)
        assertTrue(primaryFactor.sourceReference.contains("10.12957/demetra.2025.84700"))
        assertTrue(boiledLentilsFact.contains("2.73 ± 0.06"))
        assertTrue(boiledLentilsFact.contains("n=6"))
        assertTrue(boiledLentilsFact.contains("m.S=with salt and spice"))

        val primaryEstimate = RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "lentils", review.publishedCookingFactors
        )!!
        val crossCheckEstimate = recipe.ingredients.single { it.id == "lentils" }.grams * 2.73
        assertEquals(258.4, primaryEstimate, 0.000001)
        assertEquals(259.35, crossCheckEstimate, 0.000001)
        assertEquals(0.95, abs(crossCheckEstimate - primaryEstimate), 0.000001)

        assertNull(RecipeCookingFactorCalculator.estimateFinishedYieldGrams(
            recipe, review.publishedCookingFactors
        ))
        assertNull(review.independentlyRecalculatedCookedNutrition)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in
            RecipeEvidenceAudit.inspect(recipe, review).notices)
    }

    @Test fun wholeLentilStewRowIsPinnedButRejectedForIngredientFactorTransfer() {
        val lentilStewFact = "Bognár (2002), Table 20, PDF p. 31: Lentils, stew; raw product TP m.Z; " +
            "cooking c; edible-part yield 2.81; no ± interval reported; n=1. " +
            "Legend: TP=dried product; c=stew, pressure stew, microwave stew; " +
            "m.Z=with ingredients from a common German recipe."

        assertEquals(249, lentilStewFact.length)
        assertEquals(
            "7754e447b934f27e3a0eeb445f7512691122fa6a9c586cb423b4a13c8ab40208",
            RecipeEvidenceAudit.sha256Utf8(lentilStewFact)
        )
        assertTrue(lentilStewFact.contains("Lentils, stew"))
        assertTrue(lentilStewFact.contains("m.Z=with ingredients"))
        assertTrue(lentilStewFact.contains("n=1"))

        val review = M2PublishedMethodBulkTenth20261205.reviews.getValue(
            "cur_lentil_cucumber_salad"
        )
        assertEquals(1, review.publishedCookingFactors.size)
        assertEquals("https://doi.org/10.12957/demetra.2025.84700",
            review.publishedCookingFactors.single().sourceReference)
        assertEquals(2.72, review.publishedCookingFactors.single().factorValue, 0.000001)
    }
}
