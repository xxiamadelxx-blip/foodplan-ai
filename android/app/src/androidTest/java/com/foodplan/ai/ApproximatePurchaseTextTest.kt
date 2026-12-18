package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.foodplan.domain.ApproximatePurchaseConversions
import com.foodplan.domain.ModeledWeeklyCostRange
import com.foodplan.domain.PurchasePack
import com.foodplan.domain.PurchaseUnit
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ApproximatePurchaseTextTest {
    @get:Rule val rule = createComposeRule()

    @Test fun manualChickpeaPurchaseShowsCanCountAndDeclaredDrainedMass() {
        assertEquals("1 банка по 240 г слитого нута",
            manualPackageQuantityText("chickpeas", 1, 240))
        assertEquals("2 банки по 240 г слитого нута",
            manualPackageQuantityText("chickpeas", 2, 240))
        assertEquals("5 банок по 240 г слитого нута",
            manualPackageQuantityText("chickpeas", 5, 240))
        assertEquals("11 банок по 240 г слитого нута",
            manualPackageQuantityText("chickpeas", 11, 240))
        assertEquals("21 банка по 240 г слитого нута",
            manualPackageQuantityText("chickpeas", 21, 240))
        assertEquals("2 уп. по 500 г", manualPackageQuantityText("rice", 2, 500))
    }

    @Test fun modeledPurchaseQuantitiesUseFamiliarPackageUnits() {
        val eggsPack = PurchasePack(PurchaseUnit.PIECE, 10)
        val eggs = requireNotNull(ApproximatePurchaseConversions.estimate(
            "egg", 717, eggsPack, 9_999L))
        assertEquals("≈2 коробки по 10 шт.",
            approximatePurchaseQuantityText(eggs, eggsPack))

        val rangedEggs = requireNotNull(ApproximatePurchaseConversions.estimate(
            "egg", 500, eggsPack, 9_999L))
        assertEquals("≈1–2 коробки по 10 шт.",
            approximatePurchaseQuantityText(rangedEggs, eggsPack))

        val oilPack = PurchasePack(PurchaseUnit.MILLILITRE, 900)
        val oil = requireNotNull(ApproximatePurchaseConversions.estimate(
            "oil", 119, oilPack, 9_999L))
        assertEquals("≈1 бутылка по 900 мл",
            approximatePurchaseQuantityText(oil, oilPack))

        val bananaPack = PurchasePack(PurchaseUnit.UNPEELED_GRAM, 1000)
        val bananas = requireNotNull(ApproximatePurchaseConversions.estimate(
            "banana", 142, bananaPack, 15_999L))
        assertEquals("≈222 г бананов с кожурой",
            approximatePurchaseQuantityText(bananas, bananaPack))
    }

    @Test fun weeklyCostRangeUsesSingleAmountOrReadableInterval() {
        assertEquals(
            "8138.45 ₽",
            modeledWeeklyCostRangeText(ModeledWeeklyCostRange(813845L, 813845L))
        )
        assertEquals(
            "419.97–519.96 ₽",
            modeledWeeklyCostRangeText(ModeledWeeklyCostRange(41997L, 51996L))
        )
    }

    @Test fun wholeWeekSummaryKeepsEstimateAndBudgetStatusExplicit() {
        val range = ModeledWeeklyCostRange(813845L, 813845L)
        assertEquals(
            "Ориентир на всю неделю: 8138.45 ₽ по найденным ценам и " +
                "справочным оценкам. Точная сумма и соответствие бюджету " +
                "пока неизвестны.",
            modeledWeeklyCostSummaryText(range)
        )
        rule.setContent {
            MaterialTheme {
                ModeledWeeklyCostSummary(
                    range,
                    "modeled-week-cost-summary-test"
                )
            }
        }
        rule.onNodeWithTag("modeled-week-cost-summary-test")
            .assertExists()
            .assertIsDisplayed()
    }
}
