package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

/** Synthetic records exercise audit rules, not approval of real publisher pages. */
class RecipeDocumentaryGateTest {
    private val draft get() = OfflineRecipes.curatedDrafts.first()
    // Synthetic capture only. A matching hash is an integrity test, never
    // independent proof that example.org publishes this method.
    private val sourceCapture = "Test fixture only: whisk eggs with milk, heat tomatoes " +
        "in a skillet with oil, pour the egg mixture over them, cover the pan and " +
        "cook until fully set. This is not a real external publication."

    private fun example(
        recipe: OfflineRecipe = draft,
        basis: RecipeNutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE
    ) = RecipeDocumentaryReview(
        recipeId = recipe.id,
        recipeFingerprintSha256 = RecipeEvidenceAudit.fingerprint(recipe),
        publishedMethodSource = "https://example.org/recipes/method",
        methodSnapshotSha256 = RecipeEvidenceAudit.sha256Utf8(sourceCapture),
        methodSnapshotText = sourceCapture,
        methodApplicabilityNotes = "Fixture comparison of the same cooking steps and ingredients.",
        reviewRecordReference = "https://example.org/qa/checked-method",
        nutritionBasis = basis,
        nutritionCalculationNotes = "Sum of edible dry/raw grams times cited food values per 100 g.",
        independentlyRecalculatedRawNutrition = OfflineRecipes.nutrition(recipe)
    )

    private fun cookingFactors(
        recipe: OfflineRecipe,
        multiplier: Double = 0.75
    ): List<PublishedCookingFactorEvidence> = recipe.ingredients.flatMap { ingredient ->
        PublishedCookingFactorType.nutrientRetentionTypes.map { type ->
            val snapshot = "Test factor row ${ingredient.id} ${type.name} $multiplier for boiled food."
            PublishedCookingFactorEvidence(
                ingredientId = ingredient.id,
                coveredRecipeStepNumbers = setOf(1),
                factorType = type,
                factorValue = multiplier,
                sourceReference = "https://example.org/factors/${ingredient.id}/${type.name.lowercase()}",
                sourceRecordLocator = "Test row ${ingredient.id} ${type.name}",
                ingredientState = "Fixture raw edible ${ingredient.id}",
                cookingMethod = "Fixture boiled and drained",
                applicabilityNotes = "Synthetic fixture only; this does not prove source applicability.",
                sourceFactSnapshot = snapshot,
                sourceFactSha256 = RecipeEvidenceAudit.sha256Utf8(snapshot)
            )
        }
    }

    private fun componentYieldFactors(
        recipe: OfflineRecipe,
        multiplier: Double = 0.75
    ): List<PublishedCookingFactorEvidence> = recipe.ingredients.map { ingredient ->
        val snapshot = "Synthetic table row ${ingredient.id}: component cooking yield $multiplier."
        PublishedCookingFactorEvidence(
            ingredientId = ingredient.id,
            coveredRecipeStepNumbers = setOf(1),
            factorType = PublishedCookingFactorType.FINISHED_YIELD,
            factorValue = multiplier,
            sourceReference = "https://example.org/yield/${ingredient.id}",
            sourceRecordLocator = "Fixture yield row ${ingredient.id}",
            ingredientState = "Synthetic raw edible ${ingredient.id}",
            cookingMethod = "Synthetic fixture cooking method",
            applicabilityNotes = "Synthetic unit-test data; not a real source applicability claim.",
            sourceFactSnapshot = snapshot,
            sourceFactSha256 = RecipeEvidenceAudit.sha256Utf8(snapshot)
        )
    }

    @Test fun acceptedDocumentaryMethodNeedsNoRealCookedMeasurementOrSkuLabel() {
        val recipe = draft
        assertNull(recipe.cookedYieldGrams)
        val audit = RecipeEvidenceAudit.inspect(recipe, example(recipe))
        assertTrue(audit.issues.toString(), audit.documentedReady)
        assertTrue(audit.methodDocumented)
        assertTrue(audit.nutritionCalculationDocumented)
        assertFalse(audit.physicalTrialDocumented)
        assertFalse(audit.skuLabelCleared)
        assertTrue(RecipeAuditNotice.COOKED_YIELD_NOT_MEASURED in audit.notices)
        assertTrue(RecipeAuditNotice.FINISHED_YIELD_UNKNOWN in audit.notices)
        assertTrue(RecipeAuditNotice.RAW_INPUT_NUTRITION_APPROXIMATE in audit.notices)
        assertTrue(RecipeAuditNotice.SKU_LABEL_TRACES_UNKNOWN in audit.notices)
        assertFalse(RecipeAuditIssue.UNVERIFIED_COOKED_YIELD in audit.issues)
        val report = RecipeEvidenceAudit.report(
            listOf(recipe), mapOf(recipe.id to example(recipe)))
        assertEquals(1, report.documentedReviewed)
        assertEquals(0, report.physicalTrialsRecorded)
        assertEquals(0, report.skuLabelsClearedByRecipes)
        assertEquals(0, report.independentlyVerified)
        assertFalse(report.meetsM2Gate) // one fixture is not 150 real reviews
    }

    @Test fun arbitraryHexHashOrTamperedSourceExcerptNeverCountsAsEvidence() {
        val recipe = draft
        val arbitrary = example(recipe).copy(methodSnapshotSha256 = "a".repeat(64))
        val tampered = example(recipe).copy(
            methodSnapshotText = sourceCapture.replace("tomatoes", "potatoes"))
        val absent = example(recipe).copy(methodSnapshotText = null)
        val tooShort = example(recipe).copy(methodSnapshotText = "eggs, tomatoes")
        for (case in listOf(arbitrary, tampered, absent, tooShort)) {
            val audit = RecipeEvidenceAudit.inspect(recipe, case)
            assertFalse("A fabricated or missing snapshot must fail", audit.documentedReady)
            assertTrue(RecipeAuditIssue.METHOD_SNAPSHOT_MISMATCHED in audit.issues)
        }
        // Explicitly distinguish a syntactically well-formed hash from
        // cryptographic agreement with actual captured text.
        assertEquals(64, example(recipe).methodSnapshotSha256.length)
        assertTrue(RecipeEvidenceAudit.inspect(recipe, example(recipe)).documentedReady)
    }

    @Test fun changedIngredientsOrStepsInvalidatePreviousDocumentaryReview() {
        val recipe = draft
        val approvedInFixture = example(recipe)
        for (changed in listOf(
            recipe.copy(ingredients = recipe.ingredients.mapIndexed { idx, item ->
                if (idx == 0) item.copy(grams = item.grams + 1) else item
            }),
            recipe.copy(steps = recipe.steps + "Add a new preparation step."),
            recipe.copy(preparation = recipe.preparation.copy(totalMinutes =
                recipe.preparation.totalMinutes + 1))
        )) {
            val audit = RecipeEvidenceAudit.inspect(changed, approvedInFixture)
            assertFalse(audit.documentedReady)
            assertTrue(RecipeAuditIssue.DOCUMENTARY_REVIEW_STALE in audit.issues)
        }
    }

    @Test fun candidateLinksAndSelfVerifiedBooleanWithoutReviewNeverPass() {
        val recipe = draft.copy(
            nutritionVerified = true,
            sourceReference = "https://example.org/recipes/method",
            evidenceStatus = RecipeEvidenceStatus.INDEPENDENTLY_VERIFIED
        )
        val audit = RecipeEvidenceAudit.inspect(recipe)
        assertFalse(audit.documentedReady)
        assertTrue(RecipeAuditIssue.DOCUMENTARY_REVIEW_MISSING in audit.issues)
        assertFalse(audit.skuLabelCleared)
    }

    @Test fun invalidPublishedSourcesAndCookingFactorsFailClosed() {
        val recipe = draft
        val badUrl = example(recipe).copy(publishedMethodSource = "https://example.org")
        val badHash = example(recipe).copy(methodSnapshotSha256 = "placeholder")
        val badNotes = example(recipe).copy(methodApplicabilityNotes = "similar")
        val badReview = example(recipe).copy(reviewRecordReference = "http://example.org/qa")
        for (review in listOf(badUrl, badHash, badNotes, badReview)) {
            assertFalse(RecipeEvidenceAudit.inspect(recipe, review).documentedReady)
        }
        val badFactor = example(recipe, RecipeNutritionBasis.INGREDIENT_SPECIFIC_PUBLISHED_FACTORS)
        assertTrue(RecipeAuditIssue.COOKING_FACTORS_UNSOURCED in
            RecipeEvidenceAudit.inspect(recipe, badFactor).issues)
        val correctIngredient = recipe.ingredients.first().id
        val withUrlOnly = badFactor.copy(
            publishedCookingFactorSources = mapOf(
                correctIngredient to "https://example.org/research/retention-tables"))
        assertFalse(RecipeEvidenceAudit.inspect(recipe, withUrlOnly).documentedReady)
        assertTrue(RecipeAuditIssue.COOKING_FACTORS_UNSOURCED in
            RecipeEvidenceAudit.inspect(recipe, withUrlOnly).issues)

        val factors = cookingFactors(recipe)
        val calculated = RecipeCookingFactorCalculator.estimateCookedNutrition(recipe, factors)
        assertNotNull(calculated)
        val withNumericFactors = badFactor.copy(
            publishedCookingFactors = factors,
            independentlyRecalculatedCookedNutrition = calculated
        )
        assertTrue(RecipeEvidenceAudit.inspect(recipe, withNumericFactors).documentedReady)

        val componentYield = factors + factors.first().copy(
            factorType = PublishedCookingFactorType.FINISHED_YIELD,
            factorValue = 2.0
        )
        assertEquals(calculated,
            RecipeCookingFactorCalculator.estimateCookedNutrition(recipe, componentYield))

        val unrelated = badFactor.copy(
            publishedCookingFactorSources = mapOf(
                "not_an_ingredient" to "https://example.org/research/retention-tables"))
        assertFalse(RecipeEvidenceAudit.inspect(recipe, unrelated).documentedReady)
    }

    @Test fun publishedFactorEvidenceMustCoverEveryIngredientAndMacroAndMatchCalculation() {
        val recipe = draft
        val basis = example(recipe, RecipeNutritionBasis.INGREDIENT_SPECIFIC_PUBLISHED_FACTORS)
        val factors = cookingFactors(recipe)
        val calculated = RecipeCookingFactorCalculator.estimateCookedNutrition(recipe, factors)
        assertNotNull(calculated)
        val complete = basis.copy(
            publishedCookingFactors = factors,
            independentlyRecalculatedCookedNutrition = calculated
        )
        assertTrue(RecipeEvidenceAudit.inspect(recipe, complete).documentedReady)

        val missingOneFactor = complete.copy(publishedCookingFactors = factors.dropLast(1))
        assertTrue(RecipeAuditIssue.COOKING_FACTOR_COVERAGE_INCOMPLETE in
            RecipeEvidenceAudit.inspect(recipe, missingOneFactor).issues)
        assertNull(RecipeCookingFactorCalculator.estimateCookedNutrition(
            recipe, missingOneFactor.publishedCookingFactors))

        val incorrectIndependentResult = complete.copy(
            independentlyRecalculatedCookedNutrition = calculated!!.copy(kcal = calculated.kcal + 1.0)
        )
        assertTrue(RecipeAuditIssue.COOKED_NUTRITION_RECALCULATION_MISMATCHED in
            RecipeEvidenceAudit.inspect(recipe, incorrectIndependentResult).issues)
    }

    @Test fun invalidPublishedFactorValuesAndTamperedSourceSnapshotsFailClosed() {
        val recipe = draft
        val basis = example(recipe, RecipeNutritionBasis.INGREDIENT_SPECIFIC_PUBLISHED_FACTORS)
        val factors = cookingFactors(recipe)
        val validCooked = RecipeCookingFactorCalculator.estimateCookedNutrition(recipe, factors)!!
        val validReview = basis.copy(
            publishedCookingFactors = factors,
            independentlyRecalculatedCookedNutrition = validCooked
        )

        val badValue = factors.toMutableList().also {
            it[0] = it[0].copy(factorValue = Double.NaN)
        }
        val tamperedSnapshot = factors.toMutableList().also {
            it[0] = it[0].copy(sourceFactSnapshot = "tampered factor source text")
        }
        val mismatchedSourceNumber = factors.toMutableList().also {
            it[0] = it[0].copy(sourceNumericValue = 0.8)
        }
        val unmappedStep = factors.toMutableList().also {
            it[0] = it[0].copy(coveredRecipeStepNumbers = setOf(recipe.steps.size + 1))
        }
        for (invalidFactors in listOf(
            badValue, tamperedSnapshot, mismatchedSourceNumber, unmappedStep
        )) {
            val audit = RecipeEvidenceAudit.inspect(recipe,
                validReview.copy(publishedCookingFactors = invalidFactors))
            assertTrue(RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID in audit.issues)
            assertFalse(audit.documentedReady)
        }
    }

    @Test fun percentSourceNumbersMustNormalizeToTheCapturedRatio() {
        val recipe = draft
        val basis = example(recipe, RecipeNutritionBasis.INGREDIENT_SPECIFIC_PUBLISHED_FACTORS)
        val factors = cookingFactors(recipe).toMutableList()
        val sourceText = "Source row publishes ${factors[0].factorValue * 100}% retention."
        factors[0] = factors[0].copy(
            sourceFactSnapshot = sourceText,
            sourceFactSha256 = RecipeEvidenceAudit.sha256Utf8(sourceText),
            sourceNumericValue = factors[0].factorValue * 100,
            sourceNumericUnit = PublishedCookingFactorUnit.PERCENT
        )
        val estimate = RecipeCookingFactorCalculator.estimateCookedNutrition(recipe, factors)!!
        val review = basis.copy(
            publishedCookingFactors = factors,
            independentlyRecalculatedCookedNutrition = estimate
        )
        assertTrue(RecipeEvidenceAudit.inspect(recipe, review).issues.toString(),
            RecipeEvidenceAudit.inspect(recipe, review).documentedReady)
    }

    @Test fun independentArithmeticCannotBeReplacedByProseOrWrongNumbers() {
        val recipe = draft
        val withoutNumbers = example(recipe).copy(
            independentlyRecalculatedRawNutrition = null)
        val wronglyRecalculated = example(recipe).copy(
            independentlyRecalculatedRawNutrition =
                OfflineRecipes.nutrition(recipe).copy(kcal = 0.0))
        for (review in listOf(withoutNumbers, wronglyRecalculated)) {
            val audit = RecipeEvidenceAudit.inspect(recipe, review)
            assertFalse(audit.documentedReady)
            assertTrue(RecipeAuditIssue.NUTRITION_RECALCULATION_MISMATCHED in audit.issues)
        }
    }

    @Test fun optionalEstimatedYieldCannotMasqueradeAsMeasuredCookedMass() {
        val recipe = draft
        val invalid = example(recipe).copy(estimatedFinishedYieldGrams = 500)
        assertTrue(RecipeAuditIssue.INVALID_ESTIMATED_YIELD in
            RecipeEvidenceAudit.inspect(recipe, invalid).issues)
        val factors = componentYieldFactors(recipe)
        val calculatedGrams = RecipeCookingFactorCalculator
            .estimateFinishedYieldGrams(recipe, factors)!!
        val evidence = FinishedYieldCalculationEvidence(
            includedIngredientIds = recipe.ingredients.map { it.id }.toSet(),
            untrackedMassInputs = emptySet(),
            calculationNotes = "Sum each listed ingredient's grams times its separately sourced component-yield factor."
        )
        val proseOnlyEstimate = example(recipe).copy(
            estimatedFinishedYieldGrams = calculatedGrams,
            estimatedYieldSourceReference = "https://example.org/research/published-yields",
            estimatedYieldEvidence = evidence
        )
        assertTrue(RecipeAuditIssue.INVALID_ESTIMATED_YIELD in
            RecipeEvidenceAudit.inspect(recipe, proseOnlyEstimate).issues)

        val supportedEstimate = proseOnlyEstimate.copy(publishedCookingFactors = factors)
        val tamperedEstimate = supportedEstimate.copy(
            estimatedFinishedYieldGrams = calculatedGrams + 1
        )
        val incompleteEstimate = supportedEstimate.copy(
            publishedCookingFactors = factors.dropLast(1)
        )
        val uncoveredMassEstimate = supportedEstimate.copy(
            estimatedYieldEvidence = evidence.copy(untrackedMassInputs = setOf("added water"))
        )
        for (rejected in listOf(tamperedEstimate, incompleteEstimate, uncoveredMassEstimate)) {
            assertTrue(RecipeAuditIssue.INVALID_ESTIMATED_YIELD in
                RecipeEvidenceAudit.inspect(recipe, rejected).issues)
        }

        val audited = RecipeEvidenceAudit.inspect(recipe, supportedEstimate)
        assertTrue(audited.documentedReady)
        assertNull(recipe.cookedYieldGrams)
        assertFalse(audited.physicalTrialDocumented)
        assertFalse(audited.skuLabelCleared)
    }

    @Test fun generatedTemplatesCannotCountAsReviewedAuthoredDishes() {
        val prototype = OfflineRecipes.generatedPrototypes.first()
        val reviewed = RecipeEvidenceAudit.inspect(prototype, example(prototype))
        assertFalse(reviewed.documentedReady)
        assertTrue(RecipeAuditIssue.UNVERIFIED_RECIPE in reviewed.issues)
        assertEquals(0, RecipeEvidenceAudit.report(
            listOf(prototype), mapOf(prototype.id to example(prototype))
        ).documentedReviewed)
    }

    @Test fun currentDocumentaryReviewsDoNotPromoteUnreviewedRecipes() {
        val report = RecipeEvidenceAudit.report()
        assertEquals(350, report.total)
        assertEquals(150, report.distinctDrafts)
        assertEquals(150,report.documentedReviewed)
        assertEquals(0, report.physicalTrialsRecorded)
        assertTrue(report.meetsM2Gate)
    }
}
