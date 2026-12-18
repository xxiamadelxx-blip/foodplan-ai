package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

/** Twelfth batch: two direct dinner methods and a separately sourced millet side. */
class M2PublishedMethodBulkTwelfth20261206Test {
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
        Frozen("b4_beef_broccoli_patties", "0cc143c62e104a9fadb8f35ab701bbb815624925a857ae1eecf182529927a1bb", "0a73547b8ed74974d923962661a5c51e1ee2d47e9f8c176435abfbb48a612831", 653.47, 53.912, 23.9095, 56.833),
        Frozen("b4_cod_broccoli_yogurt_bake", "cd5a162abe57ff5e900888b21e05c18717ecf15d47aded5bed05f21088c19fca", "0e11d94d0904b5941e85c9205f21f1812793380876213e22e76864dcc37a447b", 414.78955, 42.393875, 10.20175, 44.8675),
        Frozen("cur_pork_millet_carrot_ragout", "018e83f6420899e47f5921709d81191b2aff4614311f5f970366e9e2cd0ad48c", "41a8f7627217f1267e3a0b15c4b86bf470880f49b4cac02e12c2607ce2c2f577", 846.13, 48.7845, 34.362, 84.8165)
    )

    private val finalFourResolvedByThirteenthBatch = setOf(
        "b5_beef_millet_tomato_bake", "cur_beef_zucchini_rice",
        "cur_pork_buckwheat", "cur_turkey_potato_cheese_bake"
    )

    @Test fun threeMethodsArePinnedAndTheFinalFourAreResolvedByNextBatch() {
        assertEquals(3, admitted.size)
        assertEquals(3, admitted.map { it.id }.toSet().size)
        assertEquals(3, M2PublishedMethodBulkTwelfth20261206.reviews.size)
        assertEquals(150, M2PublishedMethodReviews.reviews.size)

        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkTwelfth20261206.reviews.getValue(f.id)
            assertEquals(f.recipeSha, RecipeEvidenceAudit.fingerprint(recipe))
            assertEquals(f.recipeSha, review.recipeFingerprintSha256)
            assertEquals(f.excerptSha, review.methodSnapshotSha256)
            assertEquals(f.excerptSha,
                RecipeEvidenceAudit.sha256Utf8(requireNotNull(review.methodSnapshotText)))
            assertTrue(review.publishedMethodSource.startsWith("https://"))
            assertTrue(review.methodApplicabilityNotes.length > 40)
            assertTrue(review.reviewRecordReference.endsWith("M2_YAR6_BULK20_TWELFTH_20261206.md"))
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
        assertEquals(150, report.documentedReviewed)
        assertEquals(150, report.distinctDrafts)
        assertEquals(200, report.generatedTemplates)
        assertTrue(OfflineRecipes.curatedDrafts
            .filterNot { it.id in M2PublishedMethodReviews.reviews }.isEmpty())
        assertTrue(finalFourResolvedByThirteenthBatch.all {
            M2PublishedMethodBulkThirteenth20261206.reviews.containsKey(it)
        })
        assertEquals(0, report.skuLabelsClearedByRecipes)
        assertTrue(report.meetsM2Gate)
    }

    @Test fun directSteakAndCodMethodsKeepTheirSafetyEndpoints() {
        val beef = OfflineRecipes.curatedDrafts.single { it.id == "b4_beef_broccoli_patties" }
        val cod = OfflineRecipes.curatedDrafts.single { it.id == "b4_cod_broccoli_yogurt_bake" }
        assertTrue(beef.steps.any { "63 °C" in it && "3 минут" in it })
        assertTrue(cod.steps.any { "63 °C" in it })
        assertTrue(M2PublishedMethodBulkTwelfth20261206.reviews.getValue(beef.id)
            .methodApplicabilityNotes.contains("USDA FSIS"))
        assertTrue(M2PublishedMethodBulkTwelfth20261206.reviews.getValue(cod.id)
            .methodApplicabilityNotes.contains("USDA FSIS"))
        assertEquals(RecipeMethodBasis.SINGLE_PUBLISHED_METHOD,
            M2PublishedMethodBulkTwelfth20261206.reviews.getValue(beef.id).methodBasis)
        assertEquals(RecipeMethodBasis.SINGLE_PUBLISHED_METHOD,
            M2PublishedMethodBulkTwelfth20261206.reviews.getValue(cod.id).methodBasis)
    }

    @Test fun composedPorkAndMilletMethodsPinEveryStepAndTemperatureGate() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_pork_millet_carrot_ragout" }
        val review = M2PublishedMethodBulkTwelfth20261206.reviews.getValue(recipe.id)
        assertEquals(RecipeMethodBasis.COMPOSED_PUBLISHED_TECHNIQUES, review.methodBasis)
        assertEquals(recipe.steps.size, review.composedTechniqueSteps.size)
        assertEquals(recipe.ingredients.map { it.id }.toSet(),
            review.composedTechniqueSteps.flatMap { it.coveredIngredientIds }.toSet())
        assertTrue(review.composedTechniqueSteps.all { part ->
            val step = recipe.steps[part.stepNumber - 1]
            part.authoredStepSha256 == RecipeEvidenceAudit.sha256Utf8(step) &&
                part.sourceExcerptSha256 == RecipeEvidenceAudit.sha256Utf8(part.sourceMethodExcerpt) &&
                part.sourceMethodExcerpt.length >= 80 && part.applicabilityNotes.length >= 40
        })
        assertEquals(setOf(
            "https://www.tinavesic.com/2018/03/hearty-pork-stew.html",
            "https://www.marthastewart.com/1527703/how-cook-millet"
        ), review.composedTechniqueSteps.map { it.publishedMethodSource }.toSet())
        assertEquals(71, review.requiredCoreTemperatureC)
        assertTrue(recipe.steps[3].contains("Пока рагу тушится"))
        assertTrue(recipe.steps.any { "71 °C" in it })
        assertTrue(review.safeTemperatureSource!!.contains("fsis.usda.gov"))
        assertTrue(RecipeEvidenceAudit.inspect(recipe, review).documentedReady)
        val unsafe = RecipeEvidenceAudit.inspect(recipe, review.copy(requiredCoreTemperatureC = 70))
        assertFalse(unsafe.documentedReady)
        assertTrue(RecipeAuditIssue.COMPOSED_TEMPERATURE_UNSUPPORTED in unsafe.issues)
    }

    @Test fun editedSourceRecipeOrRawArithmeticRevokesNewReviews() {
        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkTwelfth20261206.reviews.getValue(f.id)
            assertTrue(RecipeAuditIssue.METHOD_SNAPSHOT_MISMATCHED in RecipeEvidenceAudit.inspect(
                recipe, review.copy(methodSnapshotText = requireNotNull(review.methodSnapshotText) + " edited")
            ).issues)
            val alteredRecipe = recipe.copy(ingredients = recipe.ingredients.mapIndexed { i, item ->
                if (i == 0) item.copy(grams = item.grams + 1) else item
            })
            assertTrue(RecipeAuditIssue.DOCUMENTARY_REVIEW_STALE in
                RecipeEvidenceAudit.inspect(alteredRecipe, review).issues)
            val raw = requireNotNull(review.independentlyRecalculatedRawNutrition)
            assertTrue(RecipeAuditIssue.NUTRITION_RECALCULATION_MISMATCHED in RecipeEvidenceAudit.inspect(
                recipe, review.copy(independentlyRecalculatedRawNutrition = raw.copy(kcal = raw.kcal + 9.0))
            ).issues)
        }
    }
}
