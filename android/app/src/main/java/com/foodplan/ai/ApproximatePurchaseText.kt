package com.foodplan.ai

import com.foodplan.domain.ApproximatePurchaseConversion
import com.foodplan.domain.ManualBasketPrices
import com.foodplan.domain.ModeledWeeklyCostRange
import com.foodplan.domain.PurchasePack
import com.foodplan.domain.PurchaseUnit

internal fun approximatePurchaseQuantityText(
    estimate: ApproximatePurchaseConversion,
    pack: PurchasePack
): String {
    estimate.approximateRetailGrams?.let { grams ->
        return "≈$grams г бананов с кожурой"
    }
    val minimum = requireNotNull(estimate.minimumWholePackages)
    val maximum = requireNotNull(estimate.maximumWholePackages)
    val count = if (minimum == maximum) minimum.toString() else "$minimum–$maximum"
    val nounNumber = if (minimum == maximum) minimum else maximum
    val noun = when (pack.unit) {
        PurchaseUnit.PIECE -> "$count ${russianCountNoun(nounNumber, "коробка", "коробки", "коробок")} по ${pack.quantity} шт."
        PurchaseUnit.MILLILITRE -> "$count ${russianCountNoun(nounNumber, "бутылка", "бутылки", "бутылок")} по ${pack.quantity} мл"
        PurchaseUnit.GRAM -> "$count ${russianCountNoun(nounNumber, "упаковка", "упаковки", "упаковок")} по ${pack.quantity} г"
        PurchaseUnit.UNPEELED_GRAM -> "$count кг с кожурой"
        PurchaseUnit.NET_WITH_LIQUID_GRAM -> "$count банок по ${pack.quantity} г с заливкой"
    }
    return "≈$noun"
}

/** A user-priced chickpea pack is counted by declared drained mass, not gross can mass. */
internal fun manualPackageQuantityText(
    ingredientId: String,
    count: Long,
    gramsPerPack: Int
): String {
    require(count > 0)
    require(gramsPerPack > 0)
    if (ingredientId == "chickpeas") {
        val noun = russianCountNoun(count, "банка", "банки", "банок")
        return "$count $noun по $gramsPerPack г слитого нута"
    }
    return "$count уп. по $gramsPerPack г"
}

private fun russianCountNoun(value: Long, one: String, few: String, many: String): String {
    val lastTwo = value % 100
    val last = value % 10
    return when {
        lastTwo in 11L..14L -> many
        last == 1L -> one
        last in 2L..4L -> few
        else -> many
    }
}

internal fun approximatePurchaseCostText(estimate: ApproximatePurchaseConversion): String? {
    val minimum = estimate.minimumCostKopeks ?: return null
    val maximum = requireNotNull(estimate.maximumCostKopeks)
    val low = ManualBasketPrices.formatKopeks(minimum)
    return if (minimum == maximum) low
    else "$low–${ManualBasketPrices.formatKopeks(maximum)}"
}

internal fun modeledWeeklyCostRangeText(range: ModeledWeeklyCostRange): String {
    val minimum = ManualBasketPrices.formatKopeks(range.minimumKopeks)
    val maximum = ManualBasketPrices.formatKopeks(range.maximumKopeks)
    return if (range.minimumKopeks == range.maximumKopeks) "$minimum ₽"
    else "$minimum–$maximum ₽"
}

internal fun modeledWeeklyCostSummaryText(range: ModeledWeeklyCostRange): String =
    "Ориентир на всю неделю: ${modeledWeeklyCostRangeText(range)} по " +
        "найденным ценам и справочным оценкам. Точная сумма и " +
        "соответствие бюджету пока неизвестны."
