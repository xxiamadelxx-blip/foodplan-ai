package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

/** Tenth batch: six of the 17 exact-SHA documentary queue items were matched. */
class M2PublishedMethodBulkTenth20261205Test {
    private data class Frozen(
        val id: String,
        val recipeSha: String,
        val excerptSha: String,
        val kcal: Double,
        val protein: Double,
        val fat: Double,
        val carbs: Double
    )

    private val admitted = listOf(
        Frozen("cur_chickpea_salad", "fb9c97249ea88db2d6e38110dcaf74f97cdf5a411dcd83964bc18c3667b182e4", "5673ba141791da48e24e138d6fa47bf8b93fc732cb8ff18c0bbf530f09e37339", 427.56125, 16.8865, 16.34325, 56.79875),
        Frozen("cur_chickpea_broccoli_skilet", "c3149fa9a8ee8929f3dbe69f017f94f297cf45c1646fb58324d1b724daaa3002", "3cec8cf42270d96da1ebe5908e546e5206d20ab8e31f4968a3c8389728cc10db", 515.03, 22.3324, 20.1456, 67.631),
        Frozen("cur_chickpea_veg_patties", "6e3b33657284019f87725ead1962e33a57c2097cf008df9c46eb659b6084047d", "ef1e98fd4d9a24c79f9318a9def8252f9c4ebfb7cda4cef1d5dbfa77900f4d20", 662.22, 23.618, 20.854, 99.511),
        Frozen("cur_lentil_cucumber_salad", "98df2bcfa543ecb73d01ef3e65e97e7d07a57e724d23fc1651d2462103e65c5e", "a0d68ad4b1dcf02d6ad4c5d3d0c077a32ddb6f83e938c67369035633599c7532", 465.9935, 25.6675, 10.5865, 70.554),
        Frozen("cur_salmon_lentil_salad", "58266380c9035fcc983f2bfb6527d17a418443461415bde52c097c82c63210bd", "03b3967b9fa75dc476849401caa6b93f8e7438d1ad96257c67d40b0ae1110711", 799.0397, 59.61625, 36.0275, 63.427),
        Frozen("b4_egg_cucumber_buckwheat_breakfast", "6532cb7bb1bbb393fcb5cc42dd8a8c519866e49471f0c3ad5f546a4c813b02f8", "62d0d1b69f112c620b2faa647f3123b33c43b62087039e306107c7362bead4ee", 452.2705, 24.461, 14.7265, 59.9845)
    )

    private val pending = setOf(
        "b4_beef_broccoli_patties", "b4_cod_broccoli_yogurt_bake",
        "b4_pork_potato_roast_lemon", "b5_beef_millet_tomato_bake",
        "cur_beef_zucchini_rice", "cur_cottage_banana_bowl",
        "cur_lemon_chicken_rice", "cur_lemon_cod_millet_broccoli",
        "cur_pork_buckwheat", "cur_pork_millet_carrot_ragout",
        "cur_turkey_potato_cheese_bake"
    )

    @Test fun sixReviewsAreDistinctAndElevenRemainPending() {
        assertEquals(6, admitted.size)
        assertEquals(6, admitted.map { it.id }.toSet().size)
        assertEquals(6, M2PublishedMethodBulkTenth20261205.reviews.size)
        assertEquals(139, M2PublishedMethodReviews.reviews.size)
        assertEquals(139, RecipeEvidenceAudit.report().documentedReviewed)
        val outstanding = OfflineRecipes.curatedDrafts
            .filterNot { it.id in M2PublishedMethodReviews.reviews }
            .map { it.id }.toSet()
        assertEquals(11, outstanding.size)
        assertEquals(pending, outstanding)
        assertFalse(RecipeEvidenceAudit.report().meetsM2Gate)
    }

    @Test fun frozenSourcesFingerprintsAndRawNutritionMatchProduction() {
        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkTenth20261205.reviews.getValue(f.id)
            assertEquals(f.recipeSha, RecipeEvidenceAudit.fingerprint(recipe))
            assertEquals(f.recipeSha, review.recipeFingerprintSha256)
            assertEquals(f.excerptSha, review.methodSnapshotSha256)
            assertEquals(f.excerptSha, RecipeEvidenceAudit.sha256Utf8(requireNotNull(review.methodSnapshotText)))
            assertTrue(review.publishedMethodSource.startsWith("https://"))
            assertTrue(review.methodApplicabilityNotes.length > 40)
            assertTrue(review.reviewRecordReference.endsWith("M2_YAR6_BULK20_TENTH_20261205.md"))
            assertEquals(RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE, review.nutritionBasis)
            val raw = requireNotNull(review.independentlyRecalculatedRawNutrition)
            val production = OfflineRecipes.nutrition(recipe)
            assertEquals(f.kcal, raw.kcal, 0.000001)
            assertEquals(f.protein, raw.protein, 0.000001)
            assertEquals(f.fat, raw.fat, 0.000001)
            assertEquals(f.carbs, raw.carbs, 0.000001)
            assertEquals(f.kcal, production.kcal, 0.00001)
            assertEquals(f.protein, production.protein, 0.00001)
            assertEquals(f.fat, production.fat, 0.00001)
            assertEquals(f.carbs, production.carbs, 0.00001)
            val audit = RecipeEvidenceAudit.inspect(recipe, review)
            assertTrue("${f.id}: ${audit.issues}", audit.documentedReady)
            assertFalse(audit.skuLabelCleared)
            assertFalse(audit.physicalTrialDocumented)
            assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        }
    }

    @Test fun sourceEditRecipeEditOrNutritionEditRevokesEachReview() {
        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkTenth20261205.reviews.getValue(f.id)
            assertTrue(RecipeAuditIssue.METHOD_SNAPSHOT_MISMATCHED in RecipeEvidenceAudit.inspect(
                recipe, review.copy(methodSnapshotText = requireNotNull(review.methodSnapshotText) + " edited")
            ).issues)
            val alteredRecipe = recipe.copy(ingredients = recipe.ingredients.mapIndexed { i, item ->
                if (i == 0) item.copy(grams = item.grams + 1) else item
            })
            assertTrue(RecipeAuditIssue.DOCUMENTARY_REVIEW_STALE in RecipeEvidenceAudit.inspect(alteredRecipe, review).issues)
            val raw = requireNotNull(review.independentlyRecalculatedRawNutrition)
            assertTrue(RecipeAuditIssue.NUTRITION_RECALCULATION_MISMATCHED in RecipeEvidenceAudit.inspect(
                recipe, review.copy(independentlyRecalculatedRawNutrition = raw.copy(kcal = raw.kcal + 9.0))
            ).issues)
            assertTrue(RecipeAuditIssue.METHOD_SNAPSHOT_MISMATCHED in RecipeEvidenceAudit.inspect(
                recipe, review.copy(methodSnapshotSha256 = "0".repeat(64))
            ).issues)
        }
    }

    @Test fun lemonJuiceMismatchIsRemovedAndSalmonEndpointIsExplicit() {
        for (id in admitted.map { it.id }) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == id }
            assertFalse("$id must not count juice as whole peeled lemon", recipe.ingredients.any { it.id == "lemon" })
        }
        val salmon = OfflineRecipes.curatedDrafts.single { it.id == "cur_salmon_lentil_salad" }
        assertTrue(salmon.steps.any { "63 °C" in it })
        assertTrue(M2PublishedMethodBulkTenth20261205.reviews.getValue(salmon.id)
            .methodApplicabilityNotes.contains("USDA FSIS"))
    }
}
