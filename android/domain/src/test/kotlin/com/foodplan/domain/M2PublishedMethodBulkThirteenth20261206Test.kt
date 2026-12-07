package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

/** Thirteenth source-review batch: all remaining four authored dishes. */
class M2PublishedMethodBulkThirteenth20261206Test {
    private data class Frozen(
        val id: String,
        val recipeSha: String,
        val methodSha: String,
        val kcal: Double,
        val protein: Double,
        val fat: Double,
        val carbs: Double
    )

    private val admitted = listOf(
        Frozen("cur_beef_zucchini_rice", "12c633635066dfd698fac9a0f4b77397fdc267dcdf3518c2c3722aa02ce7174b", "d8998e991b7fc4c5104f4d09745a8f64b1abe486f30ea0f1b354358ce9bfc3f8", 737.29925, 51.0240225, 23.78105, 80.2431775),
        Frozen("cur_pork_buckwheat", "f16394421b6d8ae36aab7e238e48e5d38723845359439cf95e2f34d55c69b0ba", "f4258230a04063d12026f716d749a4c3a331eee3f3c991aec7679dd1e7751709", 829.06, 51.496, 34.801, 84.4),
        Frozen("b5_beef_millet_tomato_bake", "424d60b2e0508097ef6f0b729667885f25e22d30537125a69291c6e88ef209d1", "268b59cd4e1592f346fd35a68627e91b3e80ad1270ca432cc594be6eb674326e", 805.92, 62.317, 30.0475, 70.2615),
        Frozen("cur_turkey_potato_cheese_bake", "39f69bc1d8a73697197539cc82c7c128044f79892816751ac7e22aee50949380", "1bee5126ad11dadd8016d8b97efbb8df920910511e938535777452b0ce9f6e0b", 417.35, 51.5735, 12.3135, 26.2265)
    )

    @Test fun allFourRemainingMethodsArePinnedAndThe150RecipeQueueIsComplete() {
        assertEquals(4, admitted.size)
        assertEquals(4, M2PublishedMethodBulkThirteenth20261206.reviews.size)
        assertEquals(150, M2PublishedMethodReviews.reviews.size)

        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(f.id)
            assertEquals(f.recipeSha, RecipeEvidenceAudit.fingerprint(recipe))
            assertEquals(f.recipeSha, review.recipeFingerprintSha256)
            assertEquals(f.methodSha, review.methodSnapshotSha256)
            assertEquals(f.methodSha,
                RecipeEvidenceAudit.sha256Utf8(requireNotNull(review.methodSnapshotText)))
            assertTrue(review.publishedMethodSource.startsWith("https://"))
            assertTrue(review.methodApplicabilityNotes.length > 40)
            if (f.id == "cur_beef_zucchini_rice") {
                assertTrue(review.reviewRecordReference.endsWith(
                    "M2_GRILLED_BEEF_FLANK_YIELD_SOURCE_CHECK_20261207.md"
                ))
            } else {
                assertTrue(review.reviewRecordReference.endsWith("M2_YAR6_BULK20_THIRTEENTH_20261206.md"))
            }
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

        val lines = M2DocumentaryReviewQueue.generateCsv().trimEnd().lines()
        assertEquals(151, lines.size)
        assertEquals(150, lines.drop(1).count { it.endsWith("\"DOCUMENTARY_REVIEWED\"") })
        assertEquals(0, lines.drop(1).count { it.endsWith("\"PENDING_DOCUMENTARY_REVIEW\"") })
        val report = RecipeEvidenceAudit.report()
        assertEquals(150, report.documentedReviewed)
        assertEquals(150, report.distinctDrafts)
        assertEquals(200, report.generatedTemplates)
        assertTrue(report.meetsM2Gate)
        assertEquals(emptySet<String>(), OfflineRecipes.curatedDrafts
            .filterNot { M2PublishedMethodReviews.reviews.containsKey(it.id) }.map { it.id }.toSet())
        assertEquals(0, report.skuLabelsClearedByRecipes)
    }

    @Test fun steakBowlUsesFlankAndARealGrillWithTheSafeRest() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_beef_zucchini_rice" }
        val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(recipe.id)
        assertTrue(recipe.preparation.requiredEquipment.contains("Электрогриль"))
        assertTrue(recipe.steps.any { "63 °C" in it })
        assertTrue(recipe.steps.any { "не менее 3 минут" in it })
        assertEquals(RecipeMethodBasis.SINGLE_PUBLISHED_METHOD, review.methodBasis)
        assertTrue(review.methodApplicabilityNotes.contains("USDA FSIS"))
        assertTrue(review.methodSnapshotText!!.contains("flank steak"))
    }

    @Test fun riceAndFlankYieldEstimatesAreComponentOnlyAndKeepWholeDishUnknown() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_beef_zucchini_rice" }
        val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(recipe.id)
        val riceFactor = review.publishedCookingFactors.single { it.ingredientId == "rice" }
        val beefFactor = review.publishedCookingFactors.single { it.ingredientId == "beef" }
        assertEquals("rice", riceFactor.ingredientId)
        assertEquals(setOf(1), riceFactor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, riceFactor.factorType)
        assertEquals(3.01, riceFactor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, riceFactor.sourceNumericUnit)
        assertTrue(riceFactor.sourceReference.contains("10.1016/j.afres.2026.102104"))
        assertEquals("48b6b8cdb85778f0c7c58cbf033de4439fb0ea9105b0fc3ffca2c04145fa2e64",
            riceFactor.sourceFactSha256)
        assertEquals(riceFactor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(riceFactor.sourceFactSnapshot))
        assertEquals(3.01, riceFactor.sourceNumericValue, 0.000001)
        assertTrue(riceFactor.applicabilityNotes.contains("Sri Lankan Indica"))
        assertTrue(riceFactor.applicabilityNotes.contains("cultivar"))
        assertEquals(255.85, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "rice", review.publishedCookingFactors
        )!!, 0.000001)
        assertEquals(153.9, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "beef", review.publishedCookingFactors
        )!!, 0.000001)
        assertEquals(setOf(3, 4), beefFactor.coveredRecipeStepNumbers)
        assertEquals(0.81, beefFactor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, beefFactor.factorType)
        assertEquals(81.0, beefFactor.sourceNumericValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.PERCENT, beefFactor.sourceNumericUnit)
        assertTrue(beefFactor.sourceRecordLocator.contains("NDB 23654"))
        assertTrue(beefFactor.sourceFactSnapshot.contains("separable lean only"))
        assertTrue(beefFactor.sourceFactSnapshot.contains("n=20"))
        assertEquals(beefFactor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(beefFactor.sourceFactSnapshot))
        assertTrue(beefFactor.applicabilityNotes.contains("Approximate cooked beef-component"))
        assertTrue(beefFactor.applicabilityNotes.contains("not a FoodPlan batch measurement"))
        assertEquals(RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE, review.nutritionBasis)
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(review.estimatedYieldSourceReference)
        assertNull(review.estimatedYieldEvidence)
        assertNull(recipe.cookedYieldGrams)
        val audit = RecipeEvidenceAudit.inspect(recipe, review)
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertFalse(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("beef:steps=[3, 4]:FINISHED_YIELD=0.81"))
    }

    @Test fun grilledZucchiniCandidateDoesNotBecomeARecipeYieldFactor() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_beef_zucchini_rice" }
        val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(recipe.id)

        assertEquals(210, recipe.ingredients.single { it.id == "zucchini" }.grams)
        assertTrue(review.publishedCookingFactors.none { it.ingredientId == "zucchini" })
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "zucchini", review.publishedCookingFactors
        ))
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(recipe.cookedYieldGrams)
        assertEquals(RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE, review.nutritionBasis)
    }

    @Test fun grilledTomatoCandidateDoesNotBecomeARecipeYieldFactor() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_beef_zucchini_rice" }
        val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(recipe.id)

        assertEquals(140, recipe.ingredients.single { it.id == "tomato" }.grams)
        assertTrue(review.publishedCookingFactors.none { it.ingredientId == "tomato" })
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "tomato", review.publishedCookingFactors
        ))
        assertNull(review.estimatedFinishedYieldGrams)
        assertNull(recipe.cookedYieldGrams)
        assertEquals(RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE, review.nutritionBasis)
    }

    @Test fun riceRetentionSourceDoesNotSupportCookedMacroFactors() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_beef_zucchini_rice" }
        val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(recipe.id)

        assertEquals(RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE, review.nutritionBasis)
        assertFalse(review.publishedCookingFactors.any {
            it.factorType in PublishedCookingFactorType.nutrientRetentionTypes
        })
        val cookedRice = review.publishedCookedComponentNutritionEvidence.single {
            it.ingredientId == "rice"
        }
        assertTrue(cookedRice.applicabilityNotes.contains("not a matched cooking batch"))
        assertTrue(cookedRice.sourceFactSnapshot.contains("does not specify its cooking method"))
        assertNull(review.estimatedFinishedYieldGrams)
        assertTrue(review.reviewRecordReference.endsWith(
            "M2_RICE_MACRONUTRIENT_RETENTION_SOURCE_CHECK_20261207.md"
        ))
    }

    @Test fun pearlMilletStudySupportsOnlyAnApproximateMilletComponentYield() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "b5_beef_millet_tomato_bake" }
        val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(recipe.id)
        val factor = review.publishedCookingFactors.single()

        assertEquals("millet", factor.ingredientId)
        assertEquals(setOf(1), factor.coveredRecipeStepNumbers)
        assertEquals(PublishedCookingFactorType.FINISHED_YIELD, factor.factorType)
        assertEquals(2.0, factor.factorValue, 0.000001)
        assertEquals(PublishedCookingFactorUnit.RATIO, factor.sourceNumericUnit)
        assertTrue(factor.sourceReference.contains("10.1002/cche.10227"))
        assertTrue(factor.sourceRecordLocator.contains("Section 2.4"))
        assertTrue(factor.sourceRecordLocator.contains("M2_MILLET_YIELD_SOURCE_CHECK_20261206.md"))
        assertEquals("940adeb4221bbde96c8a4b4bc2002d1b47c80fc384317f045be14fba7a3b73f4",
            factor.sourceFactSha256)
        assertTrue(factor.sourceFactSnapshot.length <= 500)
        assertEquals(factor.sourceFactSha256,
            RecipeEvidenceAudit.sha256Utf8(factor.sourceFactSnapshot))
        assertEquals(2.0, factor.sourceNumericValue, 0.000001)
        assertTrue(factor.applicabilityNotes.contains("pearl millet"))
        assertTrue(factor.applicabilityNotes.contains("generic"))
        assertTrue(factor.cookingMethod.contains("pressure"))
        assertTrue(M2DocumentaryReviewQueue.generateCsv()
            .contains("millet:steps=[1]:FINISHED_YIELD=2.0"))
        assertEquals(150.0, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "millet", review.publishedCookingFactors
        )!!, 0.000001)
        assertNull(RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            recipe, "beef", review.publishedCookingFactors
        ))
        assertNull(RecipeCookingFactorCalculator.estimateFinishedYieldGrams(
            recipe, review.publishedCookingFactors
        ))
        assertEquals(RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE, review.nutritionBasis)
        assertNull(review.independentlyRecalculatedCookedNutrition)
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

        val buckwheatRecipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_pork_buckwheat" }
        val buckwheatReview = M2PublishedMethodBulkThirteenth20261206.reviews
            .getValue(buckwheatRecipe.id)
        assertTrue(buckwheatReview.publishedCookingFactors.any {
            it.ingredientId == "buckwheat"
        })
        assertEquals(212.0, RecipeCookingFactorCalculator.estimateIngredientCookedWeightGrams(
            buckwheatRecipe, "buckwheat", buckwheatReview.publishedCookingFactors
        )!!, 0.000001)
    }

    @Test fun composedMethodsCoverEveryAuthoredStepAndEnforceTheirTemperatureEndpoints() {
        val cases = listOf(
            "cur_pork_buckwheat" to 71,
            "b5_beef_millet_tomato_bake" to 71,
            "cur_turkey_potato_cheese_bake" to 74
        )
        for ((id, temperature) in cases) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == id }
            val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(id)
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
            assertTrue(review.composedTechniqueSteps.map { it.publishedMethodSource }.distinct().size >= 2)
            assertEquals(temperature, review.requiredCoreTemperatureC)
            assertTrue(recipe.steps.any { "$temperature °C" in it })
            assertTrue(review.safeTemperatureSource!!.contains("fsis.usda.gov"))
            assertTrue(RecipeEvidenceAudit.inspect(recipe, review).documentedReady)
            assertFalse(RecipeEvidenceAudit.inspect(recipe,
                review.copy(requiredCoreTemperatureC = temperature - 1)).documentedReady)
        }
    }

    @Test fun turkeyRecipeUsesTheSyndicatedEverydayFoodBroilerMethod() {
        val recipe = OfflineRecipes.curatedDrafts.single { it.id == "cur_turkey_potato_cheese_bake" }
        val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(recipe.id)
        assertEquals("Индейка с сыром, картофелем и шампиньонами", recipe.name)
        assertEquals(setOf("potato", "mushroom", "turkey", "cheese", "oil"),
            recipe.ingredients.map { it.id }.toSet())
        assertEquals(74, review.requiredCoreTemperatureC)
        assertTrue(review.publishedMethodSource.contains("post-gazette.com"))
        assertTrue(review.methodSnapshotText!!.contains("Associated Press"))
        assertTrue(recipe.steps.any { "74 °C" in it })
    }

    @Test fun editedRecipeOrSourceEvidenceRevokesTheNewReviews() {
        for (f in admitted) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == f.id }
            val review = M2PublishedMethodBulkThirteenth20261206.reviews.getValue(f.id)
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
