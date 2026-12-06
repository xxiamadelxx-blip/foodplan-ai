package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

/** Eleventh batch: four of the remaining eleven methods matched attributable publications. */
class M2PublishedMethodBulkEleventh20261205Test {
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
        Frozen("cur_cottage_banana_bowl", "d546812998b7ac87fd15140dcdd5db03097cb83823a32f0a238482493e6e1835", "87b91e2ebb8a27530281b75719c7149d360cd84563facd7f35ef44c4d918780f", 315.95, 21.3655, 7.513, 42.683),
        Frozen("cur_lemon_chicken_rice", "cb0af53b2767fc7bb12b9d162cdcaa1d60dcd0b444c87606c361d16bc56af1c8", "04ed11e7926f3aedca2b4b816f3cb97a28f14a39d21d39840ccff5421b887a44", 636.2469, 49.20723, 13.8029, 81.07352),
        Frozen("b4_pork_potato_roast_lemon", "77ac645561e4b15d497f4008804a61fb09b82c83a12a879ec7caae18afce6a9b", "a7eff1ad2907a0623c82db12701f4e037d806a234a13b80c01228349860b18b5", 715.59, 43.9144, 36.1896, 52.695),
        Frozen("cur_lemon_cod_millet_broccoli", "915d56a2e9824eca26c9b87ce447a1b7715cda71aab4746633cc655bf3e8289e", "56c2572b4c57682d9e3fe4652b5355a6e172e9a57e28672dd94f13c256dca799", 569.4881, 48.27925, 13.3885, 68.344)
    )

    private val currentPending = setOf(
        "b4_beef_broccoli_patties", "b4_cod_broccoli_yogurt_bake",
        "b5_beef_millet_tomato_bake", "cur_beef_zucchini_rice",
        "cur_pork_buckwheat", "cur_pork_millet_carrot_ragout",
        "cur_turkey_potato_cheese_bake"
    )

    @Test fun fourMethodsArePinnedAndTheCurrentQueueHasSevenPendingRecipes() {
        assertEquals(4, admitted.size)
        assertEquals(4, admitted.map { it.id }.toSet().size)
        assertEquals(4, M2PublishedMethodBulkEleventh20261205.reviews.size)
        assertEquals(143, M2PublishedMethodReviews.reviews.size)

        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkEleventh20261205.reviews.getValue(f.id)
            assertEquals(f.recipeSha, RecipeEvidenceAudit.fingerprint(recipe))
            assertEquals(f.recipeSha, review.recipeFingerprintSha256)
            assertEquals(f.excerptSha, review.methodSnapshotSha256)
            assertEquals(f.excerptSha, RecipeEvidenceAudit.sha256Utf8(requireNotNull(review.methodSnapshotText)))
            assertTrue(review.publishedMethodSource.startsWith("https://"))
            assertTrue(review.methodApplicabilityNotes.length > 40)
            assertTrue(review.reviewRecordReference.endsWith("M2_YAR6_BULK20_ELEVENTH_20261205.md"))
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
            assertTrue(RecipeAuditNotice.RAW_INPUT_NUTRITION_APPROXIMATE in audit.notices)
        }

        val report = RecipeEvidenceAudit.report()
        assertEquals(143, report.documentedReviewed)
        assertEquals(150, report.distinctDrafts)
        assertEquals(200, report.generatedTemplates)
        assertEquals(currentPending, OfflineRecipes.curatedDrafts
            .filterNot { it.id in M2PublishedMethodReviews.reviews }.map { it.id }.toSet())
        assertEquals(0, report.skuLabelsClearedByRecipes)
        assertFalse(report.meetsM2Gate)
    }

    @Test fun composedCodMethodPinsEachStepSourceAndTemperatureGate() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_lemon_cod_millet_broccoli" }
        val review = M2PublishedMethodBulkEleventh20261205.reviews.getValue(recipe.id)
        assertEquals(RecipeMethodBasis.COMPOSED_PUBLISHED_TECHNIQUES, review.methodBasis)
        assertEquals(recipe.steps.size, review.composedTechniqueSteps.size)
        assertEquals(setOf("cod", "millet", "broccoli", "oil"),
            review.composedTechniqueSteps.flatMap { it.coveredIngredientIds }.toSet())
        assertTrue(review.composedTechniqueSteps.all { part ->
            val step = recipe.steps[part.stepNumber - 1]
            part.authoredStepSha256 == RecipeEvidenceAudit.sha256Utf8(step) &&
                part.sourceExcerptSha256 == RecipeEvidenceAudit.sha256Utf8(part.sourceMethodExcerpt) &&
                part.sourceMethodExcerpt.length >= 80 && part.applicabilityNotes.length >= 40
        })
        assertEquals(63, review.requiredCoreTemperatureC)
        assertTrue(recipe.steps.any { "63 °C" in it })
        assertTrue(review.safeTemperatureSource!!.contains("fsis.usda.gov"))
        assertEquals(review.publishedMethodSource, review.composedTechniqueSteps[2].publishedMethodSource)
        assertTrue(review.composedTechniqueSteps[2].applicabilityNotes.contains("USDA FSIS"))
        assertTrue(RecipeEvidenceAudit.inspect(recipe, review).documentedReady)
        val unsafe = RecipeEvidenceAudit.inspect(recipe, review.copy(requiredCoreTemperatureC = 62))
        assertFalse(unsafe.documentedReady)
        assertTrue(RecipeAuditIssue.COMPOSED_TEMPERATURE_UNSUPPORTED in unsafe.issues)
    }

    @Test fun changedSourceRecipeOrRawArithmeticRevokesNewReviews() {
        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkEleventh20261205.reviews.getValue(f.id)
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
        }
    }

    @Test fun lemonJuiceBasedSourceMethodsDoNotKeepWholeFruitInputs() {
        for (id in admitted.map { it.id }.filter { it in setOf(
            "cur_lemon_chicken_rice", "b4_pork_potato_roast_lemon", "cur_lemon_cod_millet_broccoli"
        ) }) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == id }
            assertFalse("$id must not count juice as whole peeled lemon", recipe.ingredients.any { it.id == "lemon" })
        }
        val chicken = OfflineRecipes.curatedDrafts.single { it.id == "cur_lemon_chicken_rice" }
        val pork = OfflineRecipes.curatedDrafts.single { it.id == "b4_pork_potato_roast_lemon" }
        val cod = OfflineRecipes.curatedDrafts.single { it.id == "cur_lemon_cod_millet_broccoli" }
        assertTrue(chicken.steps.any { "74 °C" in it })
        assertTrue(pork.steps.any { "63 °C" in it })
        assertTrue(pork.steps.any { "3 минут" in it })
        assertTrue(cod.steps.any { "63 °C" in it })
        assertTrue(M2PublishedMethodBulkEleventh20261205.reviews.getValue(chicken.id)
            .methodApplicabilityNotes.contains("USDA FSIS"))
        assertTrue(M2PublishedMethodBulkEleventh20261205.reviews.getValue(pork.id)
            .methodApplicabilityNotes.contains("USDA FSIS"))
    }
}
