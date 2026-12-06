package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

/** Ninth YAR-6 batch: 20 pending authored recipes examined, 15 admitted. */
class M2PublishedMethodBulkNinth20261205Test {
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
        Frozen("b4_lentil_zucchini_cakes", "2b346797e310391aeff55767dd5d3ee494dbc91b7e4784769bcdac2447560362", "4402df55903023badd8d0969be650c6d8f748d3f381db30a86622f7db43de33b", 658.58, 32.8055, 16.538, 98.8825),
        Frozen("b4_mushroom_buckwheat_cream_soup", "1b38347bfaf794c3439d3286119992e4e3f5282a175810f2b2f284027f77a290", "e33835a6d0afc85d83b8466fbc7842644bfdaf82808c46851c1045cf2a4cd964", 483.71, 21.1627, 14.5233, 76.058),
        Frozen("b4_salmon_millet_fish_soup", "93221002a2626f88982a88ccfe0c54c025032d6b89d38a0553ddd06e93382b31", "bfb570709c4b6ec1a2e4e37c19e0eae0cec717161cc64f0f201afa3824382960", 847.6645, 48.3098125, 31.318, 95.3495),
        Frozen("b4_salmon_zucchini_oven_fritters", "4ff11d1d268481eee74c4be5fa1951a22edf6c55458d3850272910c4b86e4ee1", "a19c648bd136704b0655819b6b96b3d41c17f7a6580f69e85cfb33d22184c155", 705.9592, 52.33275, 39.25, 38.451),
        Frozen("b5_baked_tomato_eggs_cottage", "7bd8e0e8d290d36dac8d851a807e3f761731ec74c0993af41fb3deb371809dff", "037d85e0506deb024fcaf99781a76bcf5327adeaadb8ae779f1971c701f4f088", 443.09, 38.4465, 24.331, 21.4225),
        Frozen("b5_cod_lentil_cucumber_salad", "d6f0b63bf3767b28623729c9ce6117a49ae179c07b7deb9332efbd27bf1afbc7", "8d2b547ba2abb2163eb11327c4f733572c694085fb231ffcae74390b54f3f562", 555.383725, 54.3695625, 11.736625, 63.434),
        Frozen("b5_pork_apple_rice_skillet", "48e07d34d7349948cb013da69ee91877bb0292c5e2f8684f5bb09a499280a5fa", "3bea19d017157d1e7d9827286bec1dd6bb1abf461b6ef17c6afc0273f9e0c413", 841.424, 43.32308, 33.4329, 92.19402),
        Frozen("b5_salmon_mushroom_rice_milk_soup", "5b8f74d5c3cca2947f1186eebb46f0a873ffcacc548761995c97485802489d77", "70a7b8dc682cf0785bd93cf9609f0c69f1a4f4e6e0442c00dd02179985c7109d", 758.908, 51.0555075, 29.4701, 76.508205),
        Frozen("b5_warm_chickpea_mushroom_broccoli_salad", "3acda3b61953d672744df1534efa4d2fd2965d26ac8066f880ba59326e98b39d", "31b306b599b2e2473b8878a1997c220a73e7e98667c8a4e1b294c423d42759ad", 528.3, 27.477, 17.845, 74.023),
        Frozen("cur_salmon_potato_salad", "f138f1c0aba849afe20b0b270f6eddb7c1c88aa6d9362670bf917aa485188afc", "dd7efe12e7acb1d0d1bc1675cdd3baca4899721e109f4179d704a178cd9f972f", 717.72515, 47.1536875, 35.84125, 54.32975),
        Frozen("cur_salmon_tomato_millet_bake", "28b08cbdef460a75ce18c8a245387292a5b9daf16c63b1fdddf9bd4a9ceeab65", "3fa374b81ce004a5faf4e50a99472905ae4a83bc30d859cb80d77fe10e534e36", 777.8386, 49.313625, 35.715, 66.6435),
        Frozen("cur_salmon_zucchini_pasta", "7cb271dd120d9cdcf10a4901b5cc07c9a06ffb6e3bd8504e827735ea409596eb", "7ca0d292c289aaee1feaaf6b3b86b3ede89637bdab1e4e1e847e0383f6a764dc", 790.3492, 50.48775, 33.533, 72.801),
        Frozen("cur_tofu_garlic_rice_cucumber", "7cc19769754f47cac72c8cda1a7f98389cf5a5011728026ca6e410ddb34ca0e8", "319a7cbeb9a80c923e829ce9cb0f797143ec0e39287c38079ca69e439802cc8c", 567.876625, 25.5576725, 17.537525, 80.8118025),
        Frozen("cur_turkey_millet_soup", "d7c4f79dead2bc60fadb4f852877f4ff828b876166f5ab782558fc4d39e9de91", "f7d3452febc31a86951297a4c07097b7db53e9e1d1597e040ba47420cc5620da", 644.65, 50.5225, 10.575, 85.8165),
        Frozen("cur_turkey_potato_roast", "f7b2c05da86e4d4276deb2a26be49ffb8c8778b12e4b6be5ace6a8daf278c7d5", "268794cffcf8868cfbad229553af722e952ffca62411f1cf1885611e1085070a", 632.94, 55.985, 14.764, 70.549)
    )

    private val rejected = setOf(
        "b4_pork_potato_roast_lemon",
        "b5_beef_millet_tomato_bake",
        "cur_beef_zucchini_rice",
        "cur_pork_millet_carrot_ragout",
        "cur_turkey_potato_cheese_bake"
    )

    @Test fun allTwentyCandidateOutcomesAreDistinctAndRejectedRecipesFailClosed() {
        assertEquals(15, admitted.size)
        assertEquals(5, rejected.size)
        assertEquals(20, admitted.size + rejected.size)
        assertEquals(15, admitted.map { it.id }.toSet().size)
        assertTrue(admitted.none { it.id in rejected })
        assertEquals(15, M2PublishedMethodBulkNinth20261205.reviews.size)
        assertEquals(150, M2PublishedMethodReviews.reviews.size)
        for (id in rejected) {
            assertFalse("Ninth-batch pending recipe: $id",
                M2PublishedMethodBulkNinth20261205.reviews.containsKey(id))
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == id }
            assertFalse(RecipeEvidenceAudit.inspect(recipe).documentedReady)
        }
    }

    @Test fun frozenSourcesRecipeFingerprintsAndRawNutritionMatch() {
        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkNinth20261205.reviews.getValue(f.id)
            assertEquals(f.recipeSha, RecipeEvidenceAudit.fingerprint(recipe))
            assertEquals(f.recipeSha, review.recipeFingerprintSha256)
            assertEquals(f.excerptSha, review.methodSnapshotSha256)
            assertEquals(f.excerptSha, RecipeEvidenceAudit.sha256Utf8(requireNotNull(review.methodSnapshotText)))
            assertTrue(review.publishedMethodSource.startsWith("https://"))
            assertTrue(review.methodApplicabilityNotes.length > 40)
            assertTrue(review.reviewRecordReference.endsWith("M2_YAR6_BULK20_NINTH_20261205.md"))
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

    @Test fun editedRecipesSourcesAndArithmeticInvalidateEvidence() {
        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkNinth20261205.reviews.getValue(f.id)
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

    @Test fun composedTomatoMethodCoversEveryStepAndRequiresSafeEggTemperature() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "b5_baked_tomato_eggs_cottage" }
        val review = M2PublishedMethodBulkNinth20261205.reviews.getValue(recipe.id)
        assertEquals(RecipeMethodBasis.COMPOSED_PUBLISHED_TECHNIQUES, review.methodBasis)
        assertEquals(4, review.composedTechniqueSteps.size)
        assertEquals(74, review.requiredCoreTemperatureC)
        assertTrue(recipe.steps.any { "74 °C" in it })
        assertTrue(RecipeEvidenceAudit.inspect(recipe, review).documentedReady)
    }

    @Test fun newRawFishAndPoultryRecipesStateSafeTemperatures() {
        val fishIds = listOf(
            "b4_salmon_millet_fish_soup", "b4_salmon_zucchini_oven_fritters",
            "b5_cod_lentil_cucumber_salad", "b5_salmon_mushroom_rice_milk_soup",
            "cur_salmon_potato_salad", "cur_salmon_tomato_millet_bake", "cur_salmon_zucchini_pasta"
        )
        for (id in fishIds) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == id }
            assertTrue("$id must specify 63 °C", recipe.steps.any { "63 °C" in it })
            assertTrue("$id must cite USDA FSIS", M2PublishedMethodBulkNinth20261205.reviews.getValue(id)
                .methodApplicabilityNotes.contains("USDA FSIS"))
        }
        for (id in listOf("cur_turkey_millet_soup", "cur_turkey_potato_roast")) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == id }
            assertTrue("$id must specify 74 °C", recipe.steps.any { "74 °C" in it })
            assertTrue("$id must cite USDA FSIS", M2PublishedMethodBulkNinth20261205.reviews.getValue(id)
                .methodApplicabilityNotes.contains("USDA FSIS"))
        }
        val pork = OfflineRecipes.curatedDrafts.single { it.id == "b5_pork_apple_rice_skillet" }
        assertTrue(pork.steps.any { "63 °C" in it })
        assertTrue(pork.steps.any { "трёх минут" in it })
        assertTrue(M2PublishedMethodBulkNinth20261205.reviews.getValue(pork.id).methodApplicabilityNotes.contains("USDA FSIS"))
        val fritters = OfflineRecipes.curatedDrafts.single { it.id == "b4_salmon_zucchini_oven_fritters" }
        assertTrue(fritters.steps.any { "74 °C" in it })
    }

    @Test fun publishedBoiledPotatoYieldIsLimitedToTheSkinOnComponent() {
        val recipe = OfflineRecipes.curatedDrafts.single {
            it.id == "cur_salmon_potato_salad"
        }
        val review = M2PublishedMethodBulkNinth20261205.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single()

        assertTrue(recipe.steps.first().contains("Не очищая картофель"))
        assertEquals("potato", factor.ingredientId)
        assertEquals(setOf(1), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(0.98, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("fao.org/uploads/media/bognar_bfe-r-02-03.pdf"))
        assertTrue(factor.sourceRecordLocator.contains("Table 21"))
        assertTrue(factor.sourceRecordLocator.contains("PDF p. 32"))
        assertTrue(factor.sourceRecordLocator.contains("M2_POTATO_BOILED_MASS_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals(
            "1d2071e2451bc7c0523ff79e25af1013042aba0e7cb0d2ffeb783d3f07309fe0",
            factor.sourceFactSha256
        )
        assertEquals(factor.sourceFactSha256, RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertTrue(factor.sourceFactSnapshot.contains("0.98 ± 0.01"))
        assertTrue(factor.sourceFactSnapshot.contains("n=86"))
        assertTrue(factor.sourceFactSnapshot.contains("n=50"))
        assertTrue(factor.applicabilityNotes.contains("not pooled"))
        assertEquals(254.8, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "potato", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "salmon", review.publishedCookingFactors
        ))
        assertNull(RecipeCookingFactorCalculator.estimateFinishedYieldGrams(
            recipe, review.publishedCookingFactors
        ))
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(review.estimatedYieldSourceReference)
        assertNull(review.estimatedYieldEvidence)
        assertNull(review.independentlyRecalculatedCookedNutrition)

        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertFalse(audit.physicalTrialDocumented)
        assertFalse(audit.skuLabelCleared)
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
