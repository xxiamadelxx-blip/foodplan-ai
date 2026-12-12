package com.foodplan.domain

/**
 * Uses a user's own price only with the narrowly scoped pack units that have
 * an existing, source-backed approximate conversion. These estimates never
 * become exact package counts or an exact budget decision.
 */
object ManualApproximateBasketPrices {
    fun supportedPack(ingredientId: String): PurchasePack? =
        ApproximatePurchaseConversions.supportedPack(ingredientId)

    fun estimate(
        ingredientId: String,
        requiredGrams: Int,
        pack: PurchasePack,
        priceKopeks: Long
    ): ApproximatePurchaseConversion? {
        if (requiredGrams <= 0 || priceKopeks !in 1L..10_000_000L) return null
        if (supportedPack(ingredientId) != pack) return null
        return ApproximatePurchaseConversions.estimate(
            ingredientId, requiredGrams, pack, priceKopeks
        )
    }

    /**
     * Builds a whole-week advisory range only when every required purchase is
     * covered by an exact line or an explicit source-backed model. An unknown
     * item keeps the total unknown and no budget-fit boolean is produced.
     */
    fun weeklyRange(
        needs: List<ShoppingNeed>,
        exactLineCostsKopeks: Map<String, Long>,
        manualEstimatesByIngredient: Map<String, ApproximatePurchaseConversion>,
        retailerEstimatesByIngredient: Map<String, ApproximatePurchaseConversion>
    ): ModeledWeeklyCostRange? {
        if (needs.isEmpty()) return null

        var minimum = 0L
        var maximum = 0L
        var includedApproximateLine = false
        for (need in needs) {
            if (need.packsToBuy == 0) continue
            val exact = exactLineCostsKopeks[need.ingredient.id]
            if (exact != null) {
                if (exact < 0L) return null
                minimum = Math.addExact(minimum, exact)
                maximum = Math.addExact(maximum, exact)
                continue
            }

            val estimate = manualEstimatesByIngredient[need.ingredient.id]
                ?: retailerEstimatesByIngredient[need.ingredient.id]
                ?: return null
            val lineMinimum = estimate.minimumCostKopeks ?: return null
            val lineMaximum = estimate.maximumCostKopeks ?: return null
            minimum = Math.addExact(minimum, lineMinimum)
            maximum = Math.addExact(maximum, lineMaximum)
            includedApproximateLine = true
        }

        return if (includedApproximateLine)
            ModeledWeeklyCostRange(minimum, maximum)
        else null
    }
}
