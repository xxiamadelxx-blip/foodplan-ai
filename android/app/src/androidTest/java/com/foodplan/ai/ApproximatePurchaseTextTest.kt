package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.foodplan.domain.ModeledWeeklyCostRange
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ApproximatePurchaseTextTest {
    @get:Rule val rule = createComposeRule()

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
        rule.setContent {
            MaterialTheme {
                ModeledWeeklyCostSummary(
                    ModeledWeeklyCostRange(813845L, 813845L),
                    "modeled-week-cost-summary-test"
                )
            }
        }
        rule.onNodeWithTag("modeled-week-cost-summary-test")
            .assertTextContains("Ориентир на всю неделю: 8138.45 ₽")
            .assertTextContains("Точная сумма и соответствие бюджету пока неизвестны.")
    }
}
