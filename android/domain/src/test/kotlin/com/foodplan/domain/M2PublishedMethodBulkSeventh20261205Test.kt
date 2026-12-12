package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

/** YAR-6 seventh batch: 25 pending recipes examined, 14 admitted, 11 left pending. */
class M2PublishedMethodBulkSeventh20261205Test {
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
        Frozen("cur_beef_cabbage_shchi", "b7142d7b8b99f71ffa38dc4f49a2fadb87b2ec0de3368ae7ef5903a7c5abc0f4", "66bc60ce2f1bb7060cabbde7b8e6843bc1df485b9727a1e2bab219ac240abeaf", 558.57325, 43.827375, 17.60525, 55.922625),
        Frozen("cur_beef_mushroom_yogurt_buckwheat", "3b3add5ce396c4cbb77fb0c2cd88c1839d60a7ecb2e6861e3111024348e52ba8", "847183e2acbaff3924cf9df3a92d19bbd7ae0a1a38a922a2586f8d590b5c2e6e", 698.77, 54.9335, 24.215, 70.9015),
        Frozen("cur_rice_pear_pudding", "6cae94b4663827f2c5a039622d6207246a48797bf2eca3526afb90bb0face440", "c5cda4dfd7eb6c40b637ce2670ee34efc29210570a3a784f40bef91e90f7dfd2", 533.267135, 18.7683775, 13.725835, 83.7522775),
        Frozen("cur_tomato_baked_eggs_cheese", "7f63cdb6376bd66b9a7788cc3671f1f155e82ba7dd214a31a012067408901e8e", "4db1dd1f83e213978b85ad1459e0003bda36a763f5626278e331177d4bd54033", 510.03, 32.939, 36.544, 14.961),
        Frozen("cur_turkey_stuffed_peppers", "95403775d1bce8f6edfedef5b2dbb41529529d5fb1d62430b9e42421440d8941", "a03acea709ebf7b26a62406046211a2c125f2e85521e0827ca8a30f7e6e14fb4", 657.0935, 51.893195, 14.4721, 82.090205),
        Frozen("cur_chickpea_roasted_carrot_pepper", "01035077e6ff3fdec7fcb00e3e6014c1284e090f572678bc89717f341cbb8cc7", "5b5190c9cb208f11d0e4e1730e0da72270a13c581eb6ffea5e857c7892a5f6ed", 496.87, 19.4045, 16.8775, 72.454),
        Frozen("b4_banana_cottage_oven_pancakes", "45f53535ca289272fbf5eef3dd922ae838f957c46412e4e5c75f90a667af47ef", "e7e322d3a2d0c67e8925a5eaeac34221be1ada58be187c239f1ab91b166d4487", 568.6, 41.404, 18.211, 63.205),
        Frozen("b4_turkey_millet_cabbage_soup", "d279e2befc3c8f3b1cd31177180da007571fe7d989fff4b9b80be7113e5f98f4", "169a134d4ecd8ffda968513e773b4cf696b75dbed691ce80fbb7872354481b56", 581.848125, 49.2916875, 6.214125, 80.2710625),
        Frozen("b4_cod_stuffed_tomatoes", "97da4e359513529b144ce29ce9cd85fd3e1ad11d140b8b392d489458df113f0a", "3b158d92d196401a6fed7f7d194e9db3aa1a3ade84c18b076ecf5cdcd8f8dcbe", 520.5845, 39.902695, 10.6281, 71.003205),
        Frozen("b4_tofu_mushroom_millet_soup", "c981fdec2133d4d9722c87387154ad3c068fdbcf2536666766717379f2ca89da", "ea4dd670fed8895c069705a04aa1c05ee521903bae222b2b6ce595df631fa872", 556.92, 29.5335, 18.5815, 74.695),
        Frozen("b4_tofu_cabbage_rolls", "559d97487240f03c1574c51e644534523db3664d041d309ba0af68de8bc8f64b", "25476111ac5f6e7daca9904ea5eac81657c8537fbaf270a43f8a9d7d95e10526", 379.524625, 23.2244375, 17.669125, 37.8908125),
        Frozen("b5_chicken_pepper_skewers", "407fbe4b0baf9e1dc6ca4e95fb57cb79e4d72f469376c1734a78d7cd53f38b7f", "b9aacbbbf9f49eb1291ddcf5221bc5dda9947a8da70d346bb3d630866cb02b2b", 681.5037, 56.83583, 16.1836, 80.87452),
        Frozen("b5_salmon_stuffed_peppers", "5fc0de5470bce719683f4c7a19dd0ac725726ba65416de65d8194ae549ad4d6a", "3471a38e6b3dac0c9b0157bd735e5bc16eb8b233c8e3e2647330e49c8d9336ee", 932.6674, 57.6008825, 45.4046, 78.750705),
        Frozen("b5_tofu_broccoli_oat_cutlets", "1a501d35be616e1af4b8c27259e21ae053babc1b608cacf58a7dbbfb773c4e92", "2ec838a448b573751998521e653c84167aafe5fc593bee665cae37c2428219f0", 561.3, 31.819, 23.207, 64.601)
    )

    private val rejected = setOf(
        "b4_lentil_zucchini_cakes",
        "b4_salmon_zucchini_oven_fritters",
        "b4_mushroom_buckwheat_cream_soup",
        "b4_pork_potato_roast_lemon",
        "b4_salmon_millet_fish_soup",
        "b5_baked_tomato_eggs_cottage",
        "b5_beef_millet_tomato_bake",
        "b5_cod_lentil_cucumber_salad",
        "b5_pork_apple_rice_skillet",
        "b5_salmon_mushroom_rice_milk_soup",
        "b5_warm_chickpea_mushroom_broccoli_salad"
    )

    @Test fun allTwentyFiveOutcomesAreDistinctAndRejectedItemsFailClosed() {
        assertEquals(14, admitted.size)
        assertEquals(11, rejected.size)
        assertEquals(25, admitted.size + rejected.size)
        assertEquals(14, admitted.map { it.id }.toSet().size)
        assertTrue(admitted.none { it.id in rejected })
        assertEquals(14, M2PublishedMethodBulkSeventh20261205.reviews.size)
        assertEquals(150, M2PublishedMethodReviews.reviews.size)
        for (id in rejected) {
            assertFalse("Seventh-batch rejected recipe: $id",
                M2PublishedMethodBulkSeventh20261205.reviews.containsKey(id))
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == id }
            assertFalse(RecipeEvidenceAudit.inspect(recipe).documentedReady)
        }
    }

    @Test fun sourceFingerprintsAndIndependentRawKcalProteinFatCarbsMatch() {
        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkSeventh20261205.reviews.getValue(f.id)
            assertEquals(f.recipeSha, RecipeEvidenceAudit.fingerprint(recipe))
            assertEquals(f.recipeSha, review.recipeFingerprintSha256)
            assertEquals(f.excerptSha, review.methodSnapshotSha256)
            assertEquals(f.excerptSha, RecipeEvidenceAudit.sha256Utf8(requireNotNull(review.methodSnapshotText)))
            assertTrue(review.publishedMethodSource.startsWith("https://"))
            assertTrue(review.methodApplicabilityNotes.length > 40)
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
            val review = M2PublishedMethodBulkSeventh20261205.reviews.getValue(f.id)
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

    @Test fun rawPoultryAndFishMethodsKeepExplicitSafeCenterTemperatures() {
        val turkey = OfflineRecipes.curatedDrafts.single { it.id == "b4_turkey_millet_cabbage_soup" }
        val cod = OfflineRecipes.curatedDrafts.single { it.id == "b4_cod_stuffed_tomatoes" }
        assertTrue(turkey.steps.any { "74 °C" in it })
        assertTrue(cod.steps.any { "63 °C" in it })
        assertTrue(M2PublishedMethodBulkSeventh20261205.reviews.getValue(turkey.id)
            .methodApplicabilityNotes.contains("USDA FSIS"))
        assertTrue(M2PublishedMethodBulkSeventh20261205.reviews.getValue(cod.id)
            .methodApplicabilityNotes.contains("USDA FSIS"))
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
