package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.ShoppingNeed
import org.junit.Rule
import org.junit.Test

class LimitedBudgetPanelTest {
    @get:Rule val rule=createComposeRule()
    @Test fun shows100RublesAsIncompleteFoodAndDoesNotInventPrices() {
        rule.setContent { MaterialTheme {
            LimitedBudgetPanel(
                profile=FoodProfile(budgetRub="100",age="30",heightCm="165",
                    weightKg="65",sex="Женский",city="Санкт-Петербург"),
                store="Магнит",offers=emptyList(),
                manualPricesKopeks=mapOf("potato" to 10000L),
                calorieTargetPerPerson=2000
            )
        } }
        rule.onNodeWithText("Что доступно на мой бюджет").assertExists()
        rule.onNodeWithText("Оценка: 100.00 ₽ из 100.00 ₽").assertExists()
        rule.onNodeWithText("НЕ означает",substring=true).assertExists()
        rule.onNodeWithText("В доступном наборе не представлены группы:").assertExists()
        rule.onNodeWithText("продукты с белком", substring = true).assertExists()
        rule.onNodeWithText("овощи", substring = true).assertExists()
        rule.onNodeWithTag("limited-budget-missing-food-groups").assertExists()
    }

    @Test fun namesWeeklyNeedsNotCoveredByTheCurrentPartialBasket() {
        val potatoOffer = com.foodplan.domain.RetailerOffer(
            "potato", "Магнит", "Санкт-Петербург", "Картофель 1 кг",
            "https://magnit.ru/product/limited-budget-one-kilo-potato",
            1000, 10_000L, System.currentTimeMillis(), true,
            com.foodplan.domain.ListingAvailability.IN_STOCK, null, null
        )
        rule.setContent { MaterialTheme {
            LimitedBudgetPanel(
                profile=FoodProfile(budgetRub="100",age="30",heightCm="165",
                    weightKg="65",sex="Женский",city="Санкт-Петербург"),
                store="Магнит",offers=listOf(potatoOffer),
                manualPricesKopeks=emptyMap(),
                calorieTargetPerPerson=2_000,
                plannedNeeds=listOf(
                    ShoppingNeed(OfflineRecipes.ingredients.getValue("potato"),1_200,2),
                    ShoppingNeed(OfflineRecipes.ingredients.getValue("chicken"),400,1),
                    ShoppingNeed(OfflineRecipes.ingredients.getValue("egg"),120,1)
                )
            )
        } }

        rule.onNodeWithTag("limited-budget-uncovered-needs").assertExists()
        rule.onNodeWithText("Потребности списка на неделю, которые не покрывает эта частичная корзина:")
            .assertExists()
        rule.onNodeWithText("Картофель: по подтверждённым упаковкам корзина покрывает 1000 г из 1200 г по списку; не покрыто 200 г.",
            substring=true)
            .assertExists()
        rule.onNodeWithText("Куриное филе: не покрыто; актуальная цена или подходящая фасовка неизвестна.",
            substring=true)
            .assertExists()
        rule.onNodeWithText("Яйца: количество по плану нельзя надёжно сопоставить с фасовкой продуктов.",
            substring=true)
            .assertExists()
        rule.onNodeWithText("Это пробел только текущей корзины;", substring=true).assertExists()
    }
}
