package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

/** YAR-6 eighth batch: 25 pending recipes examined, 13 admitted, 12 left pending. */
class M2PublishedMethodBulkEighth20261205Test {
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
        Frozen("cur_cod_rice_fishballs", "01c9357860134e8d7db2d54f35ff1a9ec784ed788eac5450c299c3fb498d3d8e", "84ccfe5aae1c4dc37c315f338ea11da65df39055aed3093c56fd6a9026e1a069", 658.398075, 49.088835, 15.120175, 85.4031775),
        Frozen("b5_cod_zucchini_roulades", "ea6e6909ab46e082e52d295f23f81db6cb722dd0d42980a8d3ddbc8d31d74875", "d00ceb9dcc1ce864fc3018796d8658d4d1b2618a3dde713b7da7234516dd6e47", 459.32955, 44.142575, 11.75255, 50.08),
        Frozen("cur_cabbage_carrot_egg_nests", "d95c35b2972b876d1097e216712669cf922b05e586516ac4a0ad5de353a1b22b", "d9e0102d2ca94136a880554e00b3f7f36023aca0eb2a504ab6116a711f12bacb", 407.55675, 24.744625, 25.51875, 20.723375),
        Frozen("cur_millet_apple_fritters", "ca7f589e1f1a6bdd6da7af43df729d47620a2579b35cf447987d2f7fda418aee", "cdc94b6b910a846f30ddd4a14b6066f81a8463a35ba0d137f6afe41db5098dbd", 562.92, 17.954, 17.3735, 85.222),
        Frozen("cur_savory_oat_mushroom_flatbreads", "3ff4d26ad00e71911a1533a9feb9a0259d441ec79ef3c1b37809c830ba4975a7", "0a8e0503773031151731eddf25190f4c4aeeaec6b9165396ceb69a9c2f08a5a3", 582.88, 30.4835, 28.941, 52.929),
        Frozen("b4_lentil_pepper_millet_stuff", "9b5c737558d0ab8b5a3561131289d96bcacbaf84993a310e7446ed6b8f9a6134", "33ad7741d9e80294e2fb44ef7750bad37bd8c5bba714c60331aa6d59a2099ee7", 438.3, 18.9225, 7.994, 77.698),
        Frozen("cur_cabbage_lentil_lazy_rolls", "2b1c0a0820825c2e9ec7842c715d6e8f297c0ab9a0e60e77fc427667bc005337", "a507bd3cbfa89a2603d1f060fbe720102cd147255e5d02ebd654c954357fac05", 665.16325, 28.7089825, 10.33685, 118.3824175),
        Frozen("cur_yogurt_berries_oat", "37f1dfe0f3932df711e73b6084d36febb072c3954ed47027177628f57349346e", "56a2dcf56621f4bb28296e082fbe0e5fd7828896b693b6159f654748da92bff2", 301.85, 12.6665, 9.542, 43.077),
        Frozen("cur_salmon_fishcakes", "a8fd1ee8160c1d762dc61c853cbb257b22ec0af2ac30597759fcf32999607a69", "e7e5d54501a18416bb7302fcfcb476c6e595c60985ed957b78dbdee5431c5e49", 708.8185, 46.095125, 35.7725, 52.6785),
        Frozen("cur_cod_potato_tray", "b79890fa545300eae21f337c5e94b220d60e667f18fbdb716c2d9f945158ed98", "fecf2c42fc52f9dd4985e7a13ba5deb565245fc5452c49638383dcac8c46f6ad", 490.84955, 41.662375, 14.22975, 54.57),
        Frozen("cur_salmon_broccoli_tray", "3c0bab5a2763201f91961550f31db01f3af4c954f04112f77284a55cad24314d", "ad46fac77cc2ba788de5012419d5097b440441e77ac5cdb89b85e31d8134f230", 674.3292, 46.84175, 34.594, 50.076),
        Frozen("cur_greek_salad", "e11fee5caf4c1b211eceaadfa652444037779bb012b3c54dd864c89b096a900b", "351ef776e1ef85e9b7974c6db92077e7296c82acf8c743b73ec915405b6f356d", 469.9135, 22.855, 33.6695, 22.1705),
        Frozen("cur_cod_fish_soup", "74f75b3c351c90baefea4372e16c842492fa7072862a91687842ca73d6ea6d82", "92d0b03a4baa622b0a0ce31f0284444110d057b6344702aa0519c7ef5efcd2a5", 443.80955, 40.307375, 7.94775, 57.77)
    )

    private val rejected = setOf(
        "b4_beef_broccoli_patties",
        "b4_cod_broccoli_yogurt_bake",
        "b4_egg_cucumber_buckwheat_breakfast",
        "cur_chickpea_broccoli_skilet",
        "cur_chickpea_salad",
        "cur_chickpea_veg_patties",
        "cur_cottage_banana_bowl",
        "cur_lemon_chicken_rice",
        "cur_lemon_cod_millet_broccoli",
        "cur_salmon_lentil_salad",
        "cur_pork_buckwheat",
        "cur_lentil_cucumber_salad"
    )

    @Test fun allTwentyFiveOutcomesAreDistinctAndRejectedItemsFailClosed() {
        assertEquals(13, admitted.size)
        assertEquals(12, rejected.size)
        assertEquals(25, admitted.size + rejected.size)
        assertEquals(13, admitted.map { it.id }.toSet().size)
        assertTrue(admitted.none { it.id in rejected })
        assertEquals(13, M2PublishedMethodBulkEighth20261205.reviews.size)
        assertEquals(150, M2PublishedMethodReviews.reviews.size)
        for (id in rejected) {
            assertFalse("Eighth-batch pending recipe: $id",
                M2PublishedMethodBulkEighth20261205.reviews.containsKey(id))
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == id }
            assertFalse(RecipeEvidenceAudit.inspect(recipe).documentedReady)
        }
    }

    @Test fun sourceFingerprintsAndIndependentRawKcalProteinFatCarbsMatch() {
        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkEighth20261205.reviews.getValue(f.id)
            assertEquals(f.recipeSha, RecipeEvidenceAudit.fingerprint(recipe))
            assertEquals(f.recipeSha, review.recipeFingerprintSha256)
            assertEquals(f.excerptSha, review.methodSnapshotSha256)
            assertEquals(f.excerptSha, RecipeEvidenceAudit.sha256Utf8(requireNotNull(review.methodSnapshotText)))
            assertTrue(review.publishedMethodSource.startsWith("https://"))
            assertTrue(review.methodApplicabilityNotes.length > 40)
            assertTrue(review.reviewRecordReference.endsWith("M2_YAR6_BULK25_EIGHTH_20261205.md"))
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

    @Test fun editedSourceTextRecipeWeightsMacroOrDigestRevokesEvidence() {
        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkEighth20261205.reviews.getValue(f.id)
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

    @Test fun fishRecipesRetainSafeCenterTemperaturesAndSourceAttribution() {
        val fishIds = listOf(
            "cur_cod_rice_fishballs", "b5_cod_zucchini_roulades", "cur_salmon_fishcakes",
            "cur_cod_potato_tray", "cur_salmon_broccoli_tray", "cur_cod_fish_soup"
        )
        for (id in fishIds) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == id }
            assertTrue("$id must specify 63 °C", recipe.steps.any { "63 °C" in it })
            assertTrue("$id must attribute temperature guidance to USDA FSIS",
                M2PublishedMethodBulkEighth20261205.reviews.getValue(id).methodApplicabilityNotes.contains("USDA FSIS"))
        }
        val balls = OfflineRecipes.curatedDrafts.single { it.id == "cur_cod_rice_fishballs" }
        assertTrue(balls.steps.any { "74 °C" in it })
        val cakes = OfflineRecipes.curatedDrafts.single { it.id == "cur_salmon_fishcakes" }
        assertTrue(cakes.steps.any { "74 °C" in it })
    }

    @Test fun currentM2StatusIsOneHundredFiftyAndPassesTheDocumentaryGate() {
        val audit = RecipeEvidenceAudit.report()
        assertEquals(150, audit.distinctDrafts)
        assertEquals(200, audit.generatedTemplates)
        assertEquals(150, audit.documentedReviewed)
        assertEquals(0, OfflineRecipes.curatedDrafts.count { it.id !in M2PublishedMethodReviews.reviews })
        assertEquals(0, audit.skuLabelsClearedByRecipes)
        assertTrue(audit.meetsM2Gate)
    }
}
