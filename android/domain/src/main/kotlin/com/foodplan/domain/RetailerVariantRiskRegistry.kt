package com.foodplan.domain

/**
 * Public retailer product cards with multiple possible manufacturers.
 *
 * Their published nutrition/trace disclosures are supplier-dependent.
 * A URL and displayed price cannot identify the package's actual producer.
 * Reject these known cases from generic-nutrient shopping until the exact
 * manufacturer's SKU, net edible mass and package label are independently checked.
 *
 * This is a narrowly reviewed risk list, NOT proof that other product cards
 * have only one supplier or are safe for allergies.
 */
data class RetailerVariantRisk(
    val ingredientId: String,
    val retailerProductUrl: String,
    val reason: String,
    val observedSupplierCount: Int
)

object RetailerVariantRiskRegistry {
    private val known = listOf(
        RetailerVariantRisk(
            "oats",
            "https://vkusvill.ru/goods/gerkules-ovsyanye-khlopya-1248/",
            "Открытая карточка от 13.12.2026 перечисляет 3 поставщика с разными КБЖУ; у одного указаны орехи, у всех — предприятия, где используются глютенсодержащие злаки.",
            3
        ),
        RetailerVariantRisk(
            "buckwheat",
            "https://vkusvill.ru/goods/krupa-grechnevaya-yadritsa-17699/",
            "Открытая карточка от 13.12.2026 перечисляет 4 поставщика гречки с разными КБЖУ (335,4 и 346,5 ккал/100 г); у всех указаны предприятия, где используются глютенсодержащие злаки.",
            4
        ),
        RetailerVariantRisk(
            "egg",
            "https://vkusvill.ru/goods/yaytso-kurinoe-s1-15544/",
            "Публичная карточка на 13.12.2026 перечисляет 7 птицефабрик и разные КБЖУ на 100 г; выбранный поставщик и масса съедобной части 10 яиц неизвестны.",
            7
        )
    )

    /** Query strings can be tracking metadata; never derive a new retailer host. */
    fun riskFor(productUrl: String): RetailerVariantRisk? {
        val canonical = productUrl.substringBefore('?').trimEnd('/') + "/"
        return known.firstOrNull { it.retailerProductUrl == canonical }
    }

    fun needsManufacturerReview(offer: RetailerOffer): Boolean =
        riskFor(offer.productUrl)?.ingredientId == offer.ingredientId
}
