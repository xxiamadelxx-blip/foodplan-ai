package com.foodplan.domain

import kotlin.math.roundToInt

/**
 * Calculates approximate cooked macros only when every recipe ingredient has
 * a published retention multiplier for every tracked macro. Missing evidence
 * returns UNKNOWN; no yield multiplier is applied to the mixed dish.
 */
object RecipeCookingFactorCalculator {
    /** Estimates one cooked component from its own cooked-food composition record. */
    fun estimateCookedComponentNutrition(
        recipe: OfflineRecipe,
        evidence: PublishedCookedComponentNutritionEvidence,
        factors: List<PublishedCookingFactorEvidence>
    ): EstimatedCookedComponentNutrition? {
        if (evidence.ingredientId !in recipe.ingredients.map { it.id }) return null
        val yieldFactor = factors.singleOrNull {
            it.ingredientId == evidence.ingredientId &&
                it.factorType == PublishedCookingFactorType.FINISHED_YIELD
        } ?: return null
        if (yieldFactor.coveredRecipeStepNumbers != evidence.coveredRecipeStepNumbers ||
            !isValidFactorValue(yieldFactor.factorType, yieldFactor.factorValue)
        ) return null
        val componentMass = estimateIngredientCookedWeightGrams(
            recipe, evidence.ingredientId, factors
        ) ?: return null
        val per100g = evidence.nutritionPer100g
        val nutrition = per100g * (componentMass / 100.0)
        if (listOf(nutrition.kcal, nutrition.protein, nutrition.fat, nutrition.carbs)
                .any { !it.isFinite() || it < 0.0 }
        ) return null
        return EstimatedCookedComponentNutrition(
            evidence.ingredientId,
            componentMass,
            nutrition
        )
    }

    /**
     * Returns an approximate component weight only. It must not be summed into
     * a finished mixed-recipe mass unless all recipe mass changes are evidenced.
     */
    fun estimateIngredientCookedWeightGrams(
        recipe: OfflineRecipe,
        ingredientId: String,
        factors: List<PublishedCookingFactorEvidence>
    ): Double? {
        val ingredient = recipe.ingredients.singleOrNull { it.id == ingredientId } ?: return null
        val evidence = factors.singleOrNull {
            it.ingredientId == ingredientId &&
                it.factorType == PublishedCookingFactorType.FINISHED_YIELD
        } ?: return null
        if (!isValidFactorValue(evidence.factorType, evidence.factorValue)) return null
        return ingredient.grams * evidence.factorValue
    }

    /**
     * Estimates a full dish only when every listed ingredient has a numeric
     * component-yield factor. Unlisted added mass must be ruled out by the
     * documentary calculation record in the audit.
     */
    fun estimateFinishedYieldGrams(
        recipe: OfflineRecipe,
        factors: List<PublishedCookingFactorEvidence>
    ): Int? {
        val ingredients = recipe.ingredients
        if (ingredients.isEmpty() ||
            ingredients.map { it.id }.distinct().size != ingredients.size ||
            ingredients.any { it.grams !in 1..2000 }
        ) return null

        val ingredientIds = ingredients.map { it.id }.toSet()
        val yieldFactors = factors.filter {
            it.factorType == PublishedCookingFactorType.FINISHED_YIELD
        }
        if (yieldFactors.size != ingredients.size ||
            yieldFactors.map { it.ingredientId }.toSet() != ingredientIds ||
            yieldFactors.map { it.ingredientId }.distinct().size != yieldFactors.size ||
            yieldFactors.any {
                !isValidFactorValue(it.factorType, it.factorValue)
            }
        ) return null

        val byIngredient = yieldFactors.associateBy { it.ingredientId }
        val total = ingredients.sumOf { ingredient ->
            ingredient.grams * byIngredient.getValue(ingredient.id).factorValue
        }
        if (!total.isFinite() || total !in 1.0..15000.0) return null
        return total.roundToInt().takeIf { it in 1..15000 }
    }

    fun estimateCookedNutrition(
        recipe: OfflineRecipe,
        factors: List<PublishedCookingFactorEvidence>
    ): Nutrition? {
        val ingredients = recipe.ingredients
        if (ingredients.isEmpty() ||
            ingredients.map { it.id }.distinct().size != ingredients.size ||
            ingredients.any { it.grams !in 1..2000 }
        ) return null

        val ingredientIds = ingredients.map { it.id }.toSet()
        if (ingredientIds.any { it !in OfflineRecipes.ingredients }) return null

        val retentionFactors = factors.filter {
            it.factorType in PublishedCookingFactorType.nutrientRetentionTypes
        }
        val factorByKey = mutableMapOf<Pair<String, PublishedCookingFactorType>, Double>()
        for (evidence in retentionFactors) {
            if (evidence.ingredientId !in ingredientIds ||
                !isValidFactorValue(evidence.factorType, evidence.factorValue)
            ) return null
            val key = evidence.ingredientId to evidence.factorType
            if (factorByKey.put(key, evidence.factorValue) != null) return null
        }

        val requiredTypes = PublishedCookingFactorType.nutrientRetentionTypes
        if (ingredients.any { ingredient ->
                requiredTypes.any { type -> (ingredient.id to type) !in factorByKey }
            }
        ) return null

        var total = Nutrition.ZERO
        for (ingredient in ingredients) {
            val food = OfflineRecipes.ingredients.getValue(ingredient.id)
            val grams = ingredient.grams / 100.0
            fun factor(type: PublishedCookingFactorType) =
                factorByKey.getValue(ingredient.id to type)
            total += Nutrition(
                kcal = food.kcal100 * grams * factor(PublishedCookingFactorType.ENERGY_RETENTION),
                protein = food.protein100 * grams * factor(PublishedCookingFactorType.PROTEIN_RETENTION),
                fat = food.fat100 * grams * factor(PublishedCookingFactorType.FAT_RETENTION),
                carbs = food.carbs100 * grams * factor(PublishedCookingFactorType.CARBOHYDRATE_RETENTION)
            )
        }
        return total.takeIf {
            listOf(it.kcal, it.protein, it.fat, it.carbs).all { value ->
                value.isFinite() && value >= 0.0
            }
        }
    }

    internal fun isValidFactorValue(
        type: PublishedCookingFactorType,
        value: Double
    ): Boolean {
        if (!value.isFinite()) return false
        return when (type) {
            PublishedCookingFactorType.FINISHED_YIELD -> value in 0.01..10.0
            PublishedCookingFactorType.ENERGY_RETENTION,
            PublishedCookingFactorType.PROTEIN_RETENTION,
            PublishedCookingFactorType.FAT_RETENTION,
            PublishedCookingFactorType.CARBOHYDRATE_RETENTION -> value in 0.0..2.0
        }
    }
}
