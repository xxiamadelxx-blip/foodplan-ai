package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class M2PublishedMethodReviewBatch3_20261024Test {
    private data class Expected(
        val id: String, val recipeSha: String, val excerptSha: String,
        val kcal: Double, val protein: Double, val fat: Double, val carbs: Double
    )

    // Frozen independently calculated evidence. Never generate these SHA
    // expectations or nutrients by calling the code under test.
    private val checks = listOf(
        Expected("cur_oat_pancakes",
            "18f82cf2b6ad8865df6499d99f06841c6d5c83f97a89242da522771dbccce179",
            "93bc08b734f88835aa302757b18947c8e92eaae08e008aeda9fd306719cb5917",
            500.77, 17.1865, 18.577, 69.705),
        Expected("cur_mushroom_pasta",
            "52160b8976d3f5f49ecf6bc626aece5d818ef31794844ae3ab465c4ab5ee45b7",
            "ce90189ec5572e856107d271838671269f687f4cb704a5a76dc1768146d432dd",
            504.31, 19.3454, 12.3576, 82.047),
        Expected("cur_rice_egg_veg",
            "df28e9b221b20192f3d2884d27b0573d77f678c625dc59a203c11c9e725441dc",
            "5a5030ac804b3c83a63e306de294a80e103e1707d3c994df3b5d7913ebe89156",
            611.164, 23.44908, 22.4404, 82.10552)
    )

    @Test fun threePublishedMethodsHaveFrozenRawArithmeticAndCapturedEvidence() {
        assertEquals(3, M2PublishedMethodReviewBatch3_20261024.reviews.size)
        assertEquals(150,M2PublishedMethodReviews.reviews.size)
        assertEquals(3, checks.map { it.id }.distinct().size)
        for (expected in checks) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == expected.id }
            val review = M2PublishedMethodReviews.reviews.getValue(expected.id)
            assertEquals(expected.recipeSha, RecipeEvidenceAudit.fingerprint(recipe))
            assertEquals(expected.recipeSha, review.recipeFingerprintSha256)
            assertEquals(expected.excerptSha, review.methodSnapshotSha256)
            assertEquals(expected.excerptSha,
                RecipeEvidenceAudit.sha256Utf8(requireNotNull(review.methodSnapshotText)))
            assertTrue(review.publishedMethodSource.startsWith("https://"))
            assertEquals(RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE, review.nutritionBasis)
            val raw = requireNotNull(review.independentlyRecalculatedRawNutrition)
            val actual = OfflineRecipes.nutrition(recipe)
            assertEquals("${expected.id} recorded kcal", expected.kcal, raw.kcal, 0.000001)
            assertEquals("${expected.id} recorded protein", expected.protein, raw.protein, 0.000001)
            assertEquals("${expected.id} recorded fat", expected.fat, raw.fat, 0.000001)
            assertEquals("${expected.id} recorded carbs", expected.carbs, raw.carbs, 0.000001)
            assertEquals("${expected.id} generated kcal", expected.kcal, actual.kcal, 0.00001)
            assertEquals("${expected.id} generated protein", expected.protein, actual.protein, 0.00001)
            assertEquals("${expected.id} generated fat", expected.fat, actual.fat, 0.00001)
            assertEquals("${expected.id} generated carbs", expected.carbs, actual.carbs, 0.00001)
            val audit = RecipeEvidenceAudit.inspect(recipe, review)
            assertTrue("${expected.id}: ${audit.issues}", audit.documentedReady)
            assertFalse(audit.physicalTrialDocumented)
            assertFalse(audit.skuLabelCleared)
            assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
            assertTrue(RecipeAuditNotice.RAW_INPUT_NUTRITION_APPROXIMATE in audit.notices)
        }
    }

    @Test fun alteredRecipeExcerptOrMacrosRevokesEachReview() {
        for (expected in checks) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == expected.id }
            val evidence = M2PublishedMethodReviews.reviews.getValue(expected.id)
            val alteredExcerpt = evidence.copy(
                methodSnapshotText = requireNotNull(evidence.methodSnapshotText) + " Altered.")
            assertTrue(RecipeAuditIssue.METHOD_SNAPSHOT_MISMATCHED in
                RecipeEvidenceAudit.inspect(recipe, alteredExcerpt).issues)
            assertFalse(RecipeEvidenceAudit.inspect(recipe, alteredExcerpt).documentedReady)
            val stale = recipe.copy(ingredients = recipe.ingredients.mapIndexed { i, ingredient ->
                if (i == 0) ingredient.copy(grams = ingredient.grams + 3) else ingredient
            })
            assertTrue(RecipeAuditIssue.DOCUMENTARY_REVIEW_STALE in
                RecipeEvidenceAudit.inspect(stale, evidence).issues)
            val numbers = requireNotNull(evidence.independentlyRecalculatedRawNutrition)
            val alteredMath = evidence.copy(independentlyRecalculatedRawNutrition =
                numbers.copy(kcal = numbers.kcal + 10.0))
            assertTrue(RecipeAuditIssue.NUTRITION_RECALCULATION_MISMATCHED in
                RecipeEvidenceAudit.inspect(recipe, alteredMath).issues)
        }
    }

    @Test fun chickpeaSaladAndYogurtBowlHaveReviewedMethods() {
        val chickpeaSalad = OfflineRecipes.curatedDrafts.single { it.id == "cur_chickpea_salad" }
        val saladReview = M2PublishedMethodReviews.reviews.getValue(chickpeaSalad.id)
        assertTrue(RecipeEvidenceAudit.inspect(chickpeaSalad, saladReview).documentedReady)
        val yogurtBowl = OfflineRecipes.curatedDrafts.single { it.id == "cur_yogurt_berries_oat" }
        assertTrue(M2PublishedMethodReviews.reviews.containsKey(yogurtBowl.id))
        assertTrue(RecipeEvidenceAudit.inspect(yogurtBowl,
            M2PublishedMethodReviews.reviews.getValue(yogurtBowl.id)).documentedReady)
        val report = RecipeEvidenceAudit.report()
        assertEquals(150,report.documentedReviewed)
        assertEquals(0, OfflineRecipes.curatedDrafts.count {
            it.id !in M2PublishedMethodReviews.reviews
        })
        assertTrue(report.meetsM2Gate)
    }

    @Test fun durumSpaghettiStudySupportsAnApproximatePastaComponentYield() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_mushroom_pasta" }
        val review = M2PublishedMethodReviews.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single { it.ingredientId == "pasta" }

        assertEquals("pasta", factor.ingredientId)
        assertEquals(setOf(1), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(2.45, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("10.3389/frfst.2024.1416654"))
        assertTrue(factor.sourceRecordLocator.contains("Table 6"))
        assertEquals("2459133fe91eccfa6745de444c27a10bcca58ccbfa1437d8966be4123399af26",
            factor.sourceFactSha256)
        assertTrue(factor.sourceFactSnapshot.length <= 500)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertEquals(2.45, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.applicabilityNotes.contains("durum"))
        assertTrue(factor.applicabilityNotes.contains("shape"))
        assertTrue(review.reviewRecordReference.endsWith("M2_METHOD_BATCH3_20261024.md"))
        assertTrue(factor.sourceRecordLocator.contains("M2_PASTA_YIELD_SOURCE_CHECK_20261206.md"))
        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("pasta:steps=[1]:FINISHED_YIELD=2.45"))
        assertEquals(220.5, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "pasta", review.publishedCookingFactors
        )!!, 0.000001)
        assertEquals(98.46, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "mushroom", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateFinishedYieldGrams(
            recipe, review.publishedCookingFactors
        ))
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(review.estimatedYieldSourceReference)
        assertNull(review.estimatedYieldEvidence)
        assertNull(recipe.cookedYieldGrams)

        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertFalse(audit.physicalTrialDocumented)
        assertFalse(audit.skuLabelCleared)
    }
}
