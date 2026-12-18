package com.foodplan.domain

import kotlin.math.ceil

/**
 * A source-backed MODEL of purchase quantity. It is deliberately separate
 * from verified packages/costs: none of these population-level sources
 * measures the user's physical retail lot.
 */
data class ApproximatePurchaseConversion(
    val modelId: String,
    val minimumWholePackages: Long?,
    val maximumWholePackages: Long?,
    /** Used for produce sold by weight, not a fixed package count. */
    val approximateRetailGrams: Int?,
    val minimumCostKopeks: Long?,
    val maximumCostKopeks: Long?,
    val methodSummary: String,
    /** Short household-friendly caveat; keep source mechanics out of the UI. */
    val userCaveat: String,
    val sourceUrls: List<String>
) {
    init {
        require(modelId.isNotBlank())
        require((minimumWholePackages == null) == (maximumWholePackages == null))
        require(minimumWholePackages == null || minimumWholePackages > 0)
        require(maximumWholePackages == null || maximumWholePackages >= minimumWholePackages!!)
        require(approximateRetailGrams == null || approximateRetailGrams > 0)
        require((minimumCostKopeks == null) == (maximumCostKopeks == null))
        require(minimumCostKopeks == null || minimumCostKopeks >= 0)
        require(maximumCostKopeks == null || maximumCostKopeks >= minimumCostKopeks!!)
        require(methodSummary.isNotBlank())
        require(userCaveat.isNotBlank())
        require(sourceUrls.isNotEmpty() && sourceUrls.all { it.startsWith("https://") })
    }
}

/**
 * Independently sourced, explicitly approximate conversions for a small set
 * of price-only Magnit offers. These never change the exact quote's
 * `packages`, `estimatedCostKopeks`, completeness, or budget result.
 */
object ApproximatePurchaseConversions {
    const val BANANA_MODEL = "USDA_SR28_BANANA_36_PERCENT_PEEL"
    const val EGG_MODEL = "GOST_C1_AND_RUSSIAN_EGG_MORPHOMETRY_RANGE"
    const val OIL_MODEL = "WFP_REFINED_SUNFLOWER_DENSITY_RANGE"

    private const val BANANA_EDIBLE_FRACTION = 0.64
    private const val EGG_MIN_GROSS_GRAMS = 55.0
    private const val EGG_MAX_GROSS_GRAMS = 64.9
    private const val EGG_MIN_SHELL_SHARE = 0.114
    private const val EGG_MAX_SHELL_SHARE = 0.115
    private const val OIL_MIN_RELATIVE_DENSITY = 0.918
    private const val OIL_MAX_RELATIVE_DENSITY = 0.923
    private const val WATER_DENSITY_AT_20_G_PER_ML = 0.99820426

    private val bananaSources = listOf(
        "https://www.ars.usda.gov/ARSUserFiles/80400530/pdf/ficrcd/FICRCD%20Methodology%20and%20User%20Guide.pdf",
        "https://www.ars.usda.gov/ARSUserFiles/80400525/Data/SR/SR28/asc/FOOD_DES.txt"
    )
    private val eggSources = listOf(
        "https://protect.gost.ru/gost/details/3c98cc15-bf95-4baf-8e88-448176e80e03",
        "https://base.garant.ru/70650974/",
        "https://elib.timacad.ru/dl/full/17-2012-6.pdf/download/17-2012-6.pdf"
    )
    private val oilSources = listOf(
        "https://www.goalglobal.org/wp-content/uploads/2023/06/SUNFLOWER-OIL.pdf",
        "https://nvlpubs.nist.gov/nistpubs/ir/2013/NIST.IR.7383e2013.pdf"
    )

    /** Only the physical units with an existing source-backed model can be entered manually. */
    fun supportedPack(ingredientId: String): PurchasePack? = when (ingredientId) {
        "banana" -> PurchasePack(PurchaseUnit.UNPEELED_GRAM, 1_000)
        "egg" -> PurchasePack(PurchaseUnit.PIECE, 10)
        "oil" -> PurchasePack(PurchaseUnit.MILLILITRE, 900)
        else -> null
    }

    fun estimate(
        ingredientId: String,
        requiredEdibleGrams: Int,
        pack: PurchasePack,
        observedPackPriceKopeks: Long
    ): ApproximatePurchaseConversion? {
        require(requiredEdibleGrams > 0)
        require(observedPackPriceKopeks in 1L..10_000_000L)

        return when {
            ingredientId == "banana" && pack == PurchasePack(
                PurchaseUnit.UNPEELED_GRAM, 1000
            ) -> estimateBanana(requiredEdibleGrams, observedPackPriceKopeks)

            ingredientId == "egg" && pack == PurchasePack(PurchaseUnit.PIECE, 10) ->
                estimateEgg(requiredEdibleGrams, observedPackPriceKopeks)

            ingredientId == "oil" && pack == PurchasePack(PurchaseUnit.MILLILITRE, 900) ->
                estimateOil(requiredEdibleGrams, observedPackPriceKopeks)

            else -> null
        }
    }

    private fun estimateBanana(requiredGrams: Int, pricePerKgKopeks: Long) :
        ApproximatePurchaseConversion? {
        val retailGramsLong = ceil(requiredGrams / BANANA_EDIBLE_FRACTION).toLong()
        if (retailGramsLong > Int.MAX_VALUE) return null
        val retailGrams = retailGramsLong.toInt()
        val modeledCost = ceilProductRatio(pricePerKgKopeks, retailGramsLong, 1000L)
        return ApproximatePurchaseConversion(
            modelId = BANANA_MODEL,
            minimumWholePackages = null,
            maximumWholePackages = null,
            approximateRetailGrams = retailGrams,
            minimumCostKopeks = modeledCost,
            maximumCostKopeks = modeledCost,
            methodSummary = "Около 64% средней массы сырого банана приходится на съедобную часть; цена рассчитана по весовому тарифу за 1 кг. Это справочная средняя доля, не выход конкретного плода или партии.",
            userCaveat = "Вес кожуры у отдельных бананов отличается.",
            sourceUrls = bananaSources
        )
    }

    private fun estimateEgg(requiredGrams: Int, pricePerCartonKopeks: Long) :
        ApproximatePurchaseConversion {
        // ГОСТ sets the C1 shell-on mass interval. A Russian study measured
        // mean shell shares of 11.4% for 56–60g and 11.5% for 61–65g eggs.
        // Treat their overlap with C1 as a scenario interval, not lot bounds.
        val minEggEdibleGrams = EGG_MIN_GROSS_GRAMS * (1.0 - EGG_MAX_SHELL_SHARE)
        val maxEggEdibleGrams = EGG_MAX_GROSS_GRAMS * (1.0 - EGG_MIN_SHELL_SHARE)
        val minCapacityPerCarton = minEggEdibleGrams * 10.0
        val maxCapacityPerCarton = maxEggEdibleGrams * 10.0
        val minimumPacks = ceil(requiredGrams / maxCapacityPerCarton).toLong()
        val maximumPacks = ceil(requiredGrams / minCapacityPerCarton).toLong()
        return ApproximatePurchaseConversion(
            modelId = EGG_MODEL,
            minimumWholePackages = minimumPacks,
            maximumWholePackages = maximumPacks,
            approximateRetailGrams = null,
            minimumCostKopeks = Math.multiplyExact(minimumPacks, pricePerCartonKopeks),
            maximumCostKopeks = Math.multiplyExact(maximumPacks, pricePerCartonKopeks),
            methodSummary = "Ориентир смоделирован по массе яиц C1 со скорлупой из ГОСТ и средним долям скорлупы 11,4–11,5% для групп 56–65 г в исследовании российского кросса; это средние по выборке, конкретную коробку не взвешивали.",
            userCaveat = "Фактическая масса яиц в коробке и содержимого может отличаться.",
            sourceUrls = eggSources
        )
    }

    private fun estimateOil(requiredGrams: Int, pricePerBottleKopeks: Long) :
        ApproximatePurchaseConversion {
        // The WFP specification covers refined edible sunflower oil and gives
        // relative density against water at 20°C. Convert that ratio with the
        // NIST air-saturated water density; this still does not measure the SKU.
        val minBottleGrams = 900.0 * OIL_MIN_RELATIVE_DENSITY *
            WATER_DENSITY_AT_20_G_PER_ML
        val maxBottleGrams = 900.0 * OIL_MAX_RELATIVE_DENSITY *
            WATER_DENSITY_AT_20_G_PER_ML
        val minimumPacks = ceil(requiredGrams / maxBottleGrams).toLong()
        val maximumPacks = ceil(requiredGrams / minBottleGrams).toLong()
        return ApproximatePurchaseConversion(
            modelId = OIL_MODEL,
            minimumWholePackages = minimumPacks,
            maximumWholePackages = maximumPacks,
            approximateRetailGrams = null,
            minimumCostKopeks = Math.multiplyExact(minimumPacks, pricePerBottleKopeks),
            maximumCostKopeks = Math.multiplyExact(maximumPacks, pricePerBottleKopeks),
            methodSummary = "Ориентир использует спецификацию WFP для рафинированного фортифицированного подсолнечного масла (относительная плотность 0,918–0,923 при 20°C) и плотность воды по NIST; это SKU и марка не измерялись.",
            userCaveat = "Фактическая масса масла в бутылке зависит от марки.",
            sourceUrls = oilSources
        )
    }

    private fun ceilProductRatio(value: Long, multiplier: Long, divisor: Long): Long {
        require(value >= 0 && multiplier >= 0 && divisor > 0)
        val product = Math.multiplyExact(value, multiplier)
        return product / divisor + if (product % divisor == 0L) 0 else 1
    }
}
