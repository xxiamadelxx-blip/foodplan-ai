package com.foodplan.domain

import java.net.URI
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

/**
 * M2 evidence is documentary, not a demand to cook/weigh every recipe.
 * Source candidates are NOT accepted until a review record matches this
 * exact recipe fingerprint and provides auditable publication/calculation data.
 *
 * A recipe review can never certify the allergens/traces of an actual retail
 * SKU: that evidence belongs to the separate retailer/label safety gate.
 */
enum class RecipeNutritionBasis {
    /** Approximate input-edible-ingredient totals; NOT laboratory cooked values. */
    RAW_EDIBLE_INPUT_ESTIMATE,
    /** Estimated cooked macros calculated from numeric per-ingredient retention factors. */
    INGREDIENT_SPECIFIC_PUBLISHED_FACTORS
}

/** Published multipliers are normalized ratios, not percentages. */
enum class PublishedCookingFactorType {
    /** Cooked grams per gram of edible raw input; never a mixed-dish multiplier. */
    FINISHED_YIELD,
    ENERGY_RETENTION,
    PROTEIN_RETENTION,
    FAT_RETENTION,
    CARBOHYDRATE_RETENTION;

    companion object {
        val nutrientRetentionTypes: List<PublishedCookingFactorType> = listOf(
            ENERGY_RETENTION, PROTEIN_RETENTION, FAT_RETENTION, CARBOHYDRATE_RETENTION
        )
    }
}

enum class PublishedCookingFactorUnit { RATIO, PERCENT }

/**
 * Numeric, method-specific evidence with a locator and captured source fact.
 * The SHA protects the captured text; it does not authenticate the publisher
 * or establish that the source applies to the recipe.
 */
data class PublishedCookingFactorEvidence(
    val ingredientId: String,
    val coveredRecipeStepNumbers: Set<Int>,
    val factorType: PublishedCookingFactorType,
    val factorValue: Double,
    val sourceReference: String,
    val sourceRecordLocator: String,
    val ingredientState: String,
    val cookingMethod: String,
    val applicabilityNotes: String,
    val sourceFactSnapshot: String,
    val sourceFactSha256: String,
    /** Published or explicitly derived value and unit before normalization to a ratio. */
    val sourceNumericValue: Double = factorValue,
    val sourceNumericUnit: PublishedCookingFactorUnit = PublishedCookingFactorUnit.RATIO
)

/** Published composition for one cooked ingredient component, never a whole dish. */
data class PublishedCookedComponentNutritionEvidence(
    val ingredientId: String,
    val coveredRecipeStepNumbers: Set<Int>,
    val sourceReference: String,
    val sourceRecordLocator: String,
    val cookedIngredientState: String,
    val nutritionPer100g: Nutrition,
    val applicabilityNotes: String,
    val sourceFactSnapshot: String,
    val sourceFactSha256: String
)

data class EstimatedCookedComponentNutrition(
    val ingredientId: String,
    val estimatedCookedWeightGrams: Double,
    val nutrition: Nutrition
)

/** Coverage and arithmetic declaration for a recipe-level finished-yield estimate. */
data class FinishedYieldCalculationEvidence(
    val includedIngredientIds: Set<String>,
    /** Non-empty when a step adds mass not represented by recipe ingredients. */
    val untrackedMassInputs: Set<String>,
    val calculationNotes: String
)

/**
 * Existing M2 source review remains the default; composition is opt-in.
 * Source links are externally reviewed by a human/research workflow.
 * Local SHA verification alone does NOT authenticate the publisher page.
 */
enum class RecipeMethodBasis {
    SINGLE_PUBLISHED_METHOD,
    COMPOSED_PUBLISHED_TECHNIQUES
}

/**
 * Exact one-to-one binding from an authored recipe step to a published,
 * applicable cooking technique. This is not a statement that a publisher
 * endorsed or cooked the complete FoodPlan combination.
 */
data class PublishedTechniqueStep(
    val stepNumber: Int,
    val authoredStepSha256: String,
    val publishedMethodSource: String,
    val sourceMethodExcerpt: String,
    val sourceExcerptSha256: String,
    val applicabilityNotes: String,
    val coveredIngredientIds: Set<String>
)

data class RecipeDocumentaryReview(
    val recipeId: String,
    val recipeFingerprintSha256: String,
    val publishedMethodSource: String,
    val methodSnapshotSha256: String,
    /** Captured factual source-method excerpt, NOT a copied full copyrighted page. */
    val methodSnapshotText: String? = null,
    val methodApplicabilityNotes: String,
    val reviewRecordReference: String,
    val nutritionBasis: RecipeNutritionBasis,
    val nutritionCalculationNotes: String,
    /** Independently recomputed edible-raw input totals; not laboratory cooked values. */
    val independentlyRecalculatedRawNutrition: Nutrition? = null,
    /** Legacy URL-only field; it cannot satisfy published-factor evidence. */
    @Deprecated("URL-only factors are not evidence; use publishedCookingFactors")
    val publishedCookingFactorSources: Map<String, String> = emptyMap(),
    val publishedCookingFactors: List<PublishedCookingFactorEvidence> = emptyList(),
    /** Optional source-backed composition for a cooked ingredient component. */
    val publishedCookedComponentNutritionEvidence: List<PublishedCookedComponentNutritionEvidence> = emptyList(),
    /** Independent arithmetic using the numeric factors above. */
    val independentlyRecalculatedCookedNutrition: Nutrition? = null,
    /** OPTIONAL documented estimate, never a measured physical cooked yield. */
    val estimatedFinishedYieldGrams: Int? = null,
    val estimatedYieldSourceReference: String? = null,
    val estimatedYieldEvidence: FinishedYieldCalculationEvidence? = null,
    /** OPTIONAL genuine cooking-trial report; unrelated to release eligibility. */
    val physicalTrialSourceReference: String? = null,
    val methodBasis: RecipeMethodBasis = RecipeMethodBasis.SINGLE_PUBLISHED_METHOD,
    val composedTechniqueSteps: List<PublishedTechniqueStep> = emptyList(),
    val requiredCoreTemperatureC: Int? = null,
    val safeTemperatureSource: String? = null
)

enum class RecipeAuditIssue {
    UNKNOWN_INGREDIENT, INVALID_WEIGHT, INCOMPLETE_STEPS, UNKNOWN_EQUIPMENT,
    INVALID_PREPARATION, DUPLICATE_INGREDIENT,
    NUTRIENTS_UNSOURCED, RECIPE_SOURCE_MISSING,
    UNKNOWN_WEIGHT_BASIS, UNVERIFIED_RECIPE, INVALID_EVIDENCE_REFERENCE,
    DOCUMENTARY_REVIEW_MISSING, DOCUMENTARY_REVIEW_STALE,
    METHOD_SNAPSHOT_MISSING, METHOD_SNAPSHOT_MISMATCHED, METHOD_COMPARISON_MISSING,
    NUTRITION_CALCULATION_UNDOCUMENTED, NUTRITION_RECALCULATION_MISMATCHED,
    COOKING_FACTORS_UNSOURCED, COOKING_FACTOR_EVIDENCE_INVALID,
    COOKING_FACTOR_COVERAGE_INCOMPLETE, COOKED_NUTRITION_RECALCULATION_MISMATCHED,
    COOKED_COMPONENT_NUTRITION_EVIDENCE_INVALID,
    INVALID_ESTIMATED_YIELD, INVALID_PHYSICAL_TRIAL,
    UNVERIFIED_COOKED_YIELD,
    COMPOSED_TECHNIQUE_COVERAGE_MISSING,
    COMPOSED_TECHNIQUE_EVIDENCE_INVALID,
    COMPOSED_TEMPERATURE_UNSUPPORTED
}

/** Informational flags only. Neither requires 150 cooking trials nor clears SKU safety. */
enum class RecipeAuditNotice {
    COOKED_YIELD_NOT_MEASURED, FINISHED_YIELD_UNKNOWN,
    RAW_INPUT_NUTRITION_APPROXIMATE, SKU_LABEL_TRACES_UNKNOWN
}

data class AuditedRecipe(
    val id: String,
    val issues: Set<RecipeAuditIssue>,
    val notices: Set<RecipeAuditNotice> = emptySet(),
    val methodDocumented: Boolean = false,
    val nutritionCalculationDocumented: Boolean = false,
    val physicalTrialDocumented: Boolean = false,
    val skuLabelCleared: Boolean = false
) {
    /** A cookbook/documentary review, NOT a lab certificate or SKU allergen sign-off. */
    val documentedReady: Boolean get() =
        issues.isEmpty() && methodDocumented && nutritionCalculationDocumented

    /** Backward compatibility for existing audit clients; documentary only. */
    val verified: Boolean get() = documentedReady
}

data class CatalogAudit(
    val total: Int,
    val generatedTemplates: Int,
    val distinctDrafts: Int,
    /** Historical physical/independently attested field; NOT the M2 gate. */
    val independentlyVerified: Int,
    val issues: Map<String, Set<RecipeAuditIssue>>,
    /** M2 documentary-method subgate only; this is NOT overall M2 acceptance. */
    val documentedReviewed: Int = 0,
    val physicalTrialsRecorded: Int = 0,
    val skuLabelsClearedByRecipes: Int = 0
) {
    val meetsM2Gate: Boolean get() = documentedReviewed >= 150
}

object RecipeEvidenceAudit {
    fun fingerprint(recipe: OfflineRecipe): String {
        // A stale cookbook review must never be reused after edits to amounts,
        // cooking steps, kitchen equipment, active/total time or dish identity.
        val stable = buildString {
            append(recipe.id).append('\n')
            append(recipe.name).append('\n')
            append(recipe.type.name).append('\n')
            recipe.ingredients.forEach { append(it.id).append(':').append(it.grams).append('\n') }
            recipe.steps.forEach { append(it).append('\n') }
            append(recipe.preparation.requiredEquipment.sorted().joinToString("|")).append('\n')
            append(recipe.preparation.activeMinutes).append(':')
            append(recipe.preparation.totalMinutes).append('\n')
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(stable.toByteArray(StandardCharsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    /** Hash the exact UTF-8 evidence excerpt bytes; never trust a typed 64-hex placeholder. */
    fun sha256Utf8(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(StandardCharsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    private fun validSha(value: String?): Boolean =
        value != null && Regex("[0-9a-fA-F]{64}").matches(value)

    /** Syntax only: a URL is NOT proof that the external document matches. */
    private fun validEvidenceLink(value: String?): Boolean {
        if (value.isNullOrBlank() || value != value.trim()) return false
        return try {
            val uri = URI(value)
            uri.scheme == "https" && !uri.host.isNullOrBlank() &&
                uri.userInfo == null && uri.fragment == null &&
                uri.host!!.contains('.') && !uri.rawPath.isNullOrBlank()
        } catch (_: Exception) { false }
    }

    private fun validCapturedSourceFact(
        locator: String,
        snapshot: String,
        snapshotSha256: String
    ): Boolean = locator.trim() == locator && locator.length in 3..200 &&
        // Full USDA nutrient row captures can exceed 500 chars once their row
        // IDs, data-point counts, derivation IDs and method limits are retained.
        snapshot.length in 20..800 && validSha(snapshotSha256) &&
        sha256Utf8(snapshot).equals(snapshotSha256, ignoreCase = true)

    private fun sourceSnapshotContainsNumericValue(
        value: Double,
        snapshot: String
    ): Boolean {
        if (!value.isFinite()) return false
        val hasValue = Regex("[-+]?\\d+(?:[.,]\\d+)?")
            .findAll(snapshot)
            .mapNotNull { it.value.replace(',', '.').toDoubleOrNull() }
            .any { kotlin.math.abs(it - value) <= 0.000001 }
        return hasValue
    }

    private fun validCookingFactorEvidence(
        evidence: PublishedCookingFactorEvidence,
        recipe: OfflineRecipe
    ): Boolean {
        val normalizedSourceValue = when (evidence.sourceNumericUnit) {
            PublishedCookingFactorUnit.RATIO -> evidence.sourceNumericValue
            PublishedCookingFactorUnit.PERCENT -> evidence.sourceNumericValue / 100.0
        }
        val unitCaptured = evidence.sourceNumericUnit != PublishedCookingFactorUnit.PERCENT ||
            Regex("%|\\bpercent(?:age)?\\b|\\bpct\\b", RegexOption.IGNORE_CASE)
                .containsMatchIn(evidence.sourceFactSnapshot)
        return evidence.ingredientId in recipe.ingredients.map { it.id }.toSet() &&
        evidence.coveredRecipeStepNumbers.isNotEmpty() &&
        evidence.coveredRecipeStepNumbers.all { it in 1..recipe.steps.size } &&
        RecipeCookingFactorCalculator.isValidFactorValue(
            evidence.factorType, evidence.factorValue
        ) && normalizedSourceValue.isFinite() &&
        kotlin.math.abs(normalizedSourceValue - evidence.factorValue) <= 0.000001 &&
        sourceSnapshotContainsNumericValue(evidence.sourceNumericValue, evidence.sourceFactSnapshot) &&
        unitCaptured && validEvidenceLink(evidence.sourceReference) &&
        validCapturedSourceFact(
            evidence.sourceRecordLocator,
            evidence.sourceFactSnapshot,
            evidence.sourceFactSha256
        ) && evidence.ingredientState.trim() == evidence.ingredientState &&
        evidence.ingredientState.length in 3..200 &&
        evidence.cookingMethod.trim() == evidence.cookingMethod &&
        evidence.cookingMethod.length in 3..200 &&
        evidence.applicabilityNotes.trim().length >= 20
    }

    private fun validCookedComponentNutritionEvidence(
        evidence: PublishedCookedComponentNutritionEvidence,
        recipe: OfflineRecipe,
        factors: List<PublishedCookingFactorEvidence>
    ): Boolean {
        val ingredientExists = recipe.ingredients.any { it.id == evidence.ingredientId }
        val yieldFactor = factors.singleOrNull {
            it.ingredientId == evidence.ingredientId &&
                it.factorType == PublishedCookingFactorType.FINISHED_YIELD
        }
        val values = listOf(
            evidence.nutritionPer100g.kcal,
            evidence.nutritionPer100g.protein,
            evidence.nutritionPer100g.fat,
            evidence.nutritionPer100g.carbs
        )
        return ingredientExists &&
            evidence.coveredRecipeStepNumbers.isNotEmpty() &&
            evidence.coveredRecipeStepNumbers.all { it in 1..recipe.steps.size } &&
            yieldFactor != null &&
            yieldFactor.coveredRecipeStepNumbers == evidence.coveredRecipeStepNumbers &&
            values.all { it.isFinite() && it >= 0.0 } &&
            evidence.nutritionPer100g.kcal <= 1000.0 &&
            listOf(evidence.nutritionPer100g.protein, evidence.nutritionPer100g.fat,
                evidence.nutritionPer100g.carbs).all { it <= 100.0 } &&
            validEvidenceLink(evidence.sourceReference) &&
            validCapturedSourceFact(
                evidence.sourceRecordLocator,
                evidence.sourceFactSnapshot,
                evidence.sourceFactSha256
            ) && values.all { sourceSnapshotContainsNumericValue(it, evidence.sourceFactSnapshot) } &&
            evidence.cookedIngredientState.trim() == evidence.cookedIngredientState &&
            evidence.cookedIngredientState.length in 3..200 &&
            evidence.applicabilityNotes.trim().length >= 20
    }

    private fun validFinishedYieldEvidence(
        evidence: FinishedYieldCalculationEvidence?,
        recipe: OfflineRecipe
    ): Boolean = evidence != null &&
        evidence.includedIngredientIds == recipe.ingredients.map { it.id }.toSet() &&
        evidence.untrackedMassInputs.isEmpty() &&
        evidence.calculationNotes.trim().length >= 40

    /**
     * An arbitrary HTTPS page cannot claim to be authoritative cooking-safety
     * temperature guidance. This is a syntactic authority gate; source content
     * still needs a factual external review when captured.
     */
    private fun validSafetyTemperatureSource(value: String?): Boolean {
        if (!validEvidenceLink(value)) return false
        val host = try { URI(value).host?.lowercase()?.removePrefix("www.") }
            catch (_: Exception) { null }
        return host in setOf(
            "fsis.usda.gov", "fda.gov", "foodsafety.gov", "cdc.gov",
            "food.gov.uk"
        )
    }

    fun inspect(
        recipe: OfflineRecipe,
        review: RecipeDocumentaryReview? = null
    ): AuditedRecipe {
        val issues = mutableSetOf<RecipeAuditIssue>()
        val notices = mutableSetOf<RecipeAuditNotice>()
        if (recipe.ingredients.isEmpty() || recipe.ingredients.any {
                it.id !in OfflineRecipes.ingredients
            }) issues += RecipeAuditIssue.UNKNOWN_INGREDIENT
        if (recipe.ingredients.any { it.grams !in 1..2000 })
            issues += RecipeAuditIssue.INVALID_WEIGHT
        if (recipe.ingredients.map { it.id }.distinct().size != recipe.ingredients.size)
            issues += RecipeAuditIssue.DUPLICATE_INGREDIENT
        if (recipe.steps.size < 3 || recipe.steps.any { it.length < 20 })
            issues += RecipeAuditIssue.INCOMPLETE_STEPS
        if (recipe.preparation.requiredEquipment.any { it !in KitchenEquipment.choices })
            issues += RecipeAuditIssue.UNKNOWN_EQUIPMENT
        if (recipe.preparation.totalMinutes <= 0 || recipe.preparation.activeMinutes < 0)
            issues += RecipeAuditIssue.INVALID_PREPARATION
        if (recipe.ingredients.any { IngredientWeightBasisRegistry.basisFor(it.id) == null })
            issues += RecipeAuditIssue.UNKNOWN_WEIGHT_BASIS
        if (recipe.ingredients.any {
                OfflineRecipes.ingredients[it.id]?.nutrientSourceReference.isNullOrBlank()
            }) issues += RecipeAuditIssue.NUTRIENTS_UNSOURCED

        // Existing exact measured data remains meaningful when it is supplied,
        // but its ABSENCE never blocks ordinary documentary M2 acceptance.
        if (recipe.cookedYieldGrams == null && recipe.cookedYieldSourceReference == null) {
            notices += RecipeAuditNotice.COOKED_YIELD_NOT_MEASURED
        } else if (recipe.cookedYieldGrams == null ||
            recipe.cookedYieldGrams !in 1..15000 ||
            !validEvidenceLink(recipe.cookedYieldSourceReference)) {
            issues += RecipeAuditIssue.UNVERIFIED_COOKED_YIELD
        }
        if (recipe.sourceReference != null && !validEvidenceLink(recipe.sourceReference))
            issues += RecipeAuditIssue.INVALID_EVIDENCE_REFERENCE

        // A generated template is never part of the 150 reviewed authored dishes.
        if (recipe.evidenceStatus == RecipeEvidenceStatus.GENERATED_TEMPLATE)
            issues += RecipeAuditIssue.UNVERIFIED_RECIPE

        var methodDocumented = false
        var calculationDocumented = false
        var physicalTrial = false

        if (review == null) {
            issues += RecipeAuditIssue.DOCUMENTARY_REVIEW_MISSING
            issues += RecipeAuditIssue.RECIPE_SOURCE_MISSING
            issues += RecipeAuditIssue.NUTRITION_CALCULATION_UNDOCUMENTED
            notices += RecipeAuditNotice.FINISHED_YIELD_UNKNOWN
            notices += RecipeAuditNotice.RAW_INPUT_NUTRITION_APPROXIMATE
        } else {
            if (review.recipeId != recipe.id ||
                review.recipeFingerprintSha256 != fingerprint(recipe))
                issues += RecipeAuditIssue.DOCUMENTARY_REVIEW_STALE

            val factorKeys = review.publishedCookingFactors.map {
                it.ingredientId to it.factorType
            }
            if (review.publishedCookingFactors.any {
                    !validCookingFactorEvidence(it, recipe)
                } || factorKeys.distinct().size != factorKeys.size) {
                issues += RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID
            }
            val componentNutritionKeys = review.publishedCookedComponentNutritionEvidence
                .map { it.ingredientId }
            if (review.publishedCookedComponentNutritionEvidence.any {
                    !validCookedComponentNutritionEvidence(
                        it, recipe, review.publishedCookingFactors
                    ) || RecipeCookingFactorCalculator.estimateCookedComponentNutrition(
                        recipe, it, review.publishedCookingFactors
                    ) == null
                } || componentNutritionKeys.distinct().size != componentNutritionKeys.size) {
                issues += RecipeAuditIssue.COOKED_COMPONENT_NUTRITION_EVIDENCE_INVALID
            }

            if (!validEvidenceLink(review.publishedMethodSource) ||
                !validEvidenceLink(review.reviewRecordReference))
                issues += RecipeAuditIssue.INVALID_EVIDENCE_REFERENCE
            if (!validSha(review.methodSnapshotSha256))
                issues += RecipeAuditIssue.METHOD_SNAPSHOT_MISSING
            // The source excerpt must be present and digest-matched, not just
            // a plausibly formatted SHA. This verifies local evidence integrity,
            // NOT that the publisher authored the recorded claims.
            val captured = review.methodSnapshotText
            if (captured.isNullOrBlank() || captured.trim().length < 80 ||
                !validSha(review.methodSnapshotSha256) ||
                sha256Utf8(captured) != review.methodSnapshotSha256.lowercase())
                issues += RecipeAuditIssue.METHOD_SNAPSHOT_MISMATCHED
            if (review.methodApplicabilityNotes.trim().length < 20)
                issues += RecipeAuditIssue.METHOD_COMPARISON_MISSING
            // The single-publication path is unchanged. A composed method must
            // cite EACH current authored step independently and explicitly pass
            // all its source and ingredient integrity gates before it can count.
            if (review.methodBasis == RecipeMethodBasis.COMPOSED_PUBLISHED_TECHNIQUES) {
                val steps = review.composedTechniqueSteps
                val expected = (1..recipe.steps.size).toSet()
                val observed = steps.map { it.stepNumber }
                if (steps.size != recipe.steps.size ||
                    observed.toSet() != expected ||
                    observed.distinct().size != observed.size
                ) issues += RecipeAuditIssue.COMPOSED_TECHNIQUE_COVERAGE_MISSING

                val allowed = recipe.ingredients.map { it.id }.toSet()
                val used = steps.flatMap { it.coveredIngredientIds }.toSet()
                if (steps.isEmpty() || used != allowed ||
                    steps.map { it.publishedMethodSource }.distinct().size < 2
                ) issues += RecipeAuditIssue.COMPOSED_TECHNIQUE_EVIDENCE_INVALID

                for (part in steps) {
                    val authored = recipe.steps.getOrNull(part.stepNumber - 1)
                    if (authored == null ||
                        !validSha(part.authoredStepSha256) ||
                        sha256Utf8(authored) != part.authoredStepSha256.lowercase() ||
                        !validEvidenceLink(part.publishedMethodSource) ||
                        part.sourceMethodExcerpt.trim().length < 80 ||
                        !validSha(part.sourceExcerptSha256) ||
                        sha256Utf8(part.sourceMethodExcerpt) !=
                            part.sourceExcerptSha256.lowercase() ||
                        part.applicabilityNotes.trim().length < 40 ||
                        part.coveredIngredientIds.isEmpty() ||
                        !allowed.containsAll(part.coveredIngredientIds)
                    ) issues += RecipeAuditIssue.COMPOSED_TECHNIQUE_EVIDENCE_INVALID
                }

                // Mixing separately sourced operations does not exempt the
                // finished dish from temperature safety, especially with egg,
                // poultry, fish, or raw meat. This is a conservative authored
                // instructions gate, NOT a laboratory food safety certificate.
                val ids = recipe.ingredients.map { it.id }.toSet()
                val minC = when {
                    ids.any { it == "chicken" || it == "turkey" } -> 74
                    "egg" in ids && "Духовка" in recipe.preparation.requiredEquipment -> 74
                    "egg" in ids -> 71
                    ids.any { it == "cod" || it == "salmon" } -> 63
                    ids.any { it == "beef" || it == "pork" } -> 71
                    else -> null
                }
                if (minC != null) {
                    val declared = review.requiredCoreTemperatureC
                    if (declared == null || declared < minC ||
                        !validSafetyTemperatureSource(review.safeTemperatureSource) ||
                        recipe.steps.none { step ->
                            step.contains("${declared} °C") ||
                                step.contains("${declared}°C")
                        }
                    ) issues += RecipeAuditIssue.COMPOSED_TEMPERATURE_UNSUPPORTED
                }
            } else if (review.composedTechniqueSteps.isNotEmpty() ||
                review.requiredCoreTemperatureC != null ||
                review.safeTemperatureSource != null
            ) {
                // No ambiguous hybrid record: reviewers must pick one basis.
                issues += RecipeAuditIssue.COMPOSED_TECHNIQUE_EVIDENCE_INVALID
            }

            methodDocumented =
                RecipeAuditIssue.DOCUMENTARY_REVIEW_STALE !in issues &&
                RecipeAuditIssue.INVALID_EVIDENCE_REFERENCE !in issues &&
                RecipeAuditIssue.METHOD_SNAPSHOT_MISSING !in issues &&
                RecipeAuditIssue.METHOD_SNAPSHOT_MISMATCHED !in issues &&
                RecipeAuditIssue.METHOD_COMPARISON_MISSING !in issues &&
                RecipeAuditIssue.COMPOSED_TECHNIQUE_COVERAGE_MISSING !in issues &&
                RecipeAuditIssue.COMPOSED_TECHNIQUE_EVIDENCE_INVALID !in issues &&
                RecipeAuditIssue.COMPOSED_TEMPERATURE_UNSUPPORTED !in issues

            if (review.nutritionCalculationNotes.trim().length < 20)
                issues += RecipeAuditIssue.NUTRITION_CALCULATION_UNDOCUMENTED
            // Independent arithmetic must agree with the production planner's
            // raw ingredient totals. Merely typing "calculated" is not evidence.
            // This proves ARITHMETIC ONLY, never cooking retention or diet safety.
            val checked = review.independentlyRecalculatedRawNutrition
            if (checked == null || recipe.ingredients.any {
                    it.id !in OfflineRecipes.ingredients
                }) {
                issues += RecipeAuditIssue.NUTRITION_RECALCULATION_MISMATCHED
            } else {
                val actual = OfflineRecipes.nutrition(recipe)
                val expected = listOf(actual.kcal, actual.protein, actual.fat, actual.carbs)
                val observed = listOf(checked.kcal, checked.protein, checked.fat, checked.carbs)
                if (observed.any { !it.isFinite() || it < 0.0 } ||
                    expected.zip(observed).any { (a, b) ->
                        kotlin.math.abs(a - b) > 0.001
                    }) issues += RecipeAuditIssue.NUTRITION_RECALCULATION_MISMATCHED
            }
            when (review.nutritionBasis) {
                RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE ->
                    notices += RecipeAuditNotice.RAW_INPUT_NUTRITION_APPROXIMATE
                RecipeNutritionBasis.INGREDIENT_SPECIFIC_PUBLISHED_FACTORS -> {
                    if (review.publishedCookingFactors.isEmpty()) {
                        issues += RecipeAuditIssue.COOKING_FACTORS_UNSOURCED
                    }
                    val available = review.publishedCookingFactors
                        .filter { validCookingFactorEvidence(it, recipe) }
                        .map { it.ingredientId to it.factorType }
                        .toSet()
                    val required = recipe.ingredients.flatMap { ingredient ->
                        PublishedCookingFactorType.nutrientRetentionTypes.map {
                            ingredient.id to it
                        }
                    }.toSet()
                    if (required.isEmpty() || !available.containsAll(required)) {
                        issues += RecipeAuditIssue.COOKING_FACTOR_COVERAGE_INCOMPLETE
                    }
                    val cookedEstimate = RecipeCookingFactorCalculator
                        .estimateCookedNutrition(recipe, review.publishedCookingFactors)
                    if (cookedEstimate == null) {
                        issues += RecipeAuditIssue.COOKING_FACTOR_COVERAGE_INCOMPLETE
                    } else {
                        val cookedChecked = review.independentlyRecalculatedCookedNutrition
                        val expectedValues = listOf(
                            cookedEstimate.kcal, cookedEstimate.protein,
                            cookedEstimate.fat, cookedEstimate.carbs
                        )
                        val observedValues = cookedChecked?.let {
                            listOf(it.kcal, it.protein, it.fat, it.carbs)
                        }
                        if (observedValues == null ||
                            observedValues.any { !it.isFinite() || it < 0.0 } ||
                            expectedValues.zip(observedValues).any { (expectedValue, observedValue) ->
                                kotlin.math.abs(expectedValue - observedValue) > 0.001
                            }) {
                            issues += RecipeAuditIssue.COOKED_NUTRITION_RECALCULATION_MISMATCHED
                        }
                    }
                }
            }
            calculationDocumented =
                RecipeAuditIssue.NUTRITION_CALCULATION_UNDOCUMENTED !in issues &&
                RecipeAuditIssue.COOKING_FACTORS_UNSOURCED !in issues &&
                RecipeAuditIssue.COOKING_FACTOR_EVIDENCE_INVALID !in issues &&
                RecipeAuditIssue.COOKING_FACTOR_COVERAGE_INCOMPLETE !in issues &&
                RecipeAuditIssue.COOKED_NUTRITION_RECALCULATION_MISMATCHED !in issues &&
                RecipeAuditIssue.COOKED_COMPONENT_NUTRITION_EVIDENCE_INVALID !in issues &&
                RecipeAuditIssue.NUTRITION_RECALCULATION_MISMATCHED !in issues &&
                RecipeAuditIssue.DOCUMENTARY_REVIEW_STALE !in issues

            // An estimated result must NEVER be placed into the physical
            // recipe.cookedYieldGrams field. A URL or prose claim alone is not
            // a calculation: every recipe ingredient needs a numeric, sourced
            // component factor, and the total must match their sum.
            if (review.estimatedFinishedYieldGrams == null &&
                review.estimatedYieldSourceReference == null &&
                review.estimatedYieldEvidence == null) {
                notices += RecipeAuditNotice.FINISHED_YIELD_UNKNOWN
            } else {
                val calculatedYield = RecipeCookingFactorCalculator
                    .estimateFinishedYieldGrams(recipe, review.publishedCookingFactors)
                if (review.estimatedFinishedYieldGrams == null ||
                    review.estimatedFinishedYieldGrams !in 1..15000 ||
                    (review.estimatedYieldSourceReference != null &&
                        !validEvidenceLink(review.estimatedYieldSourceReference)) ||
                    !validFinishedYieldEvidence(review.estimatedYieldEvidence, recipe) ||
                    calculatedYield != review.estimatedFinishedYieldGrams) {
                    issues += RecipeAuditIssue.INVALID_ESTIMATED_YIELD
                }
            }
            if (review.physicalTrialSourceReference != null) {
                if (validEvidenceLink(review.physicalTrialSourceReference))
                    physicalTrial = true
                else issues += RecipeAuditIssue.INVALID_PHYSICAL_TRIAL
            }
        }

        // "Known ingredient allergens" != supplier label clearance.
        // A recipe audit must never promote a real physical SKU to safe.
        if (recipe.ingredients.any {
                OfflineRecipes.ingredients[it.id]?.allergenCompositionReviewed != true
            }) notices += RecipeAuditNotice.SKU_LABEL_TRACES_UNKNOWN

        return AuditedRecipe(
            recipe.id, issues, notices, methodDocumented,
            calculationDocumented, physicalTrial, skuLabelCleared = false
        )
    }

    fun report(
        recipes: List<OfflineRecipe> = OfflineRecipes.recipes,
        documentaryReviews: Map<String, RecipeDocumentaryReview> =
            M2PublishedMethodReviews.reviews
    ): CatalogAudit {
        require(recipes.map { it.id }.distinct().size == recipes.size)
        val inspected = recipes.map { recipe ->
            recipe to inspect(recipe, documentaryReviews[recipe.id])
        }
        val authoredIds = OfflineRecipes.curatedDrafts.map { it.id }.toSet()
        return CatalogAudit(
            total = recipes.size,
            generatedTemplates = recipes.count {
                it.evidenceStatus == RecipeEvidenceStatus.GENERATED_TEMPLATE
            },
            distinctDrafts = recipes.count {
                it.evidenceStatus == RecipeEvidenceStatus.CURATED_DRAFT
            },
            // Old independently verified status does not substitute for source
            // review. Physical testing is OPTIONAL for new M2 acceptance.
            independentlyVerified = inspected.count { (recipe, audit) ->
                recipe.evidenceStatus == RecipeEvidenceStatus.INDEPENDENTLY_VERIFIED &&
                    audit.documentedReady && audit.physicalTrialDocumented
            },
            issues = inspected.associate { (recipe, audit) -> recipe.id to audit.issues },
            documentedReviewed = inspected.count { (recipe, audit) ->
                recipe.id in authoredIds &&
                    recipe.evidenceStatus != RecipeEvidenceStatus.GENERATED_TEMPLATE &&
                    audit.documentedReady
            },
            physicalTrialsRecorded = inspected.count { it.second.physicalTrialDocumented },
            skuLabelsClearedByRecipes = 0
        )
    }
}
