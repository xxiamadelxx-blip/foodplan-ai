package com.foodplan.domain

import kotlin.math.roundToLong

/** Cost assigned to ingredients actually used by a meal, separate from buying whole packs. */
data class MealCostEstimate(
    /** Null when any recipe ingredient has no comparable, sourced pack price. */
    val costKopeks: Long?,
    /** Subtotal for comparable ingredients only; never presented as a complete cost. */
    val knownSubtotalKopeks: Long,
    val missingIngredientIds: List<String>,
    val priceSources: Set<BasketPriceSource>
)

/** Deterministic allocation of current package prices to used recipe quantities. */
object MealCostEstimator {
    fun estimate(
        meal: PlannedMeal,
        household: Int,
        quote: RetailerBasketEstimate
    ): MealCostEstimate {
        require(household in 1..20)
        require(meal.servings.isFinite() && meal.servings in 0.75..2.5)

        val linesByIngredient = quote.lines.groupBy { it.ingredientId }
        var subtotal = 0L
        val missing = sortedSetOf<String>()
        val sources = mutableSetOf<BasketPriceSource>()

        meal.recipe.ingredients.forEach { ingredient ->
            val lines = linesByIngredient[ingredient.id].orEmpty()
            val line = lines.singleOrNull()
            val packGrams = line?.chosenPackGrams?.takeIf { it > 0 }
            val packages = line?.packages?.takeIf { it > 0 }
            val totalPackCost = line?.costKopeks?.takeIf { it > 0 }
            val source = line?.priceSource
            if (packGrams == null || packages == null || totalPackCost == null || source == null) {
                missing += ingredient.id
                return@forEach
            }

            // Basket prices are whole-pack amounts. Divide by purchased pack count first,
            // then allocate the documented package price by recipe grams consumed.
            val packPrice = totalPackCost / packages
            if (packPrice <= 0L) {
                missing += ingredient.id
                return@forEach
            }
            val usedGrams = ingredient.grams.toDouble() * meal.servings * household
            val usedCost = (usedGrams * packPrice / packGrams).roundToLong()
            subtotal = Math.addExact(subtotal, usedCost)
            sources += source
        }

        val missingIds = missing.toList()
        return MealCostEstimate(
            costKopeks = subtotal.takeIf { missingIds.isEmpty() },
            knownSubtotalKopeks = subtotal,
            missingIngredientIds = missingIds,
            priceSources = sources
        )
    }

    /** Sum consumed-ingredient costs without turning any unknown component into zero. */
    fun sum(estimates: List<MealCostEstimate>): MealCostEstimate {
        val subtotal = estimates.fold(0L) { total, estimate ->
            Math.addExact(total, estimate.knownSubtotalKopeks)
        }
        val missing = estimates.flatMap { it.missingIngredientIds }.distinct().sorted()
        return MealCostEstimate(
            costKopeks = subtotal.takeIf { missing.isEmpty() },
            knownSubtotalKopeks = subtotal,
            missingIngredientIds = missing,
            priceSources = estimates.flatMap { it.priceSources }.toSet()
        )
    }
}
