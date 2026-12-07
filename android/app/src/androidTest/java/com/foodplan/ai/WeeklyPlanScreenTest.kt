package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.RetailerOffer
import com.foodplan.domain.ListingAvailability
import org.junit.Rule
import org.junit.Test

class WeeklyPlanScreenTest {
    @get:Rule val rule = createComposeRule()
    private val profile = FoodProfile(
        sex="Женский", age="30", heightCm="165", weightKg="65",
        activity="Умеренная", budgetRub="5000", cookingMinutes="55",
        cookingEffort=CookingEffort.INVOLVED,
        appliances=setOf("Плита","Кастрюля","Сковорода","Духовка")
    )
    @Test fun recipeNetworkTabExplainsHomeStockVersusPlannedGroceries() {
        rule.setContent { MaterialTheme {
            WeeklyPlanScreen(profile, emptyMap(),
                pantryGrams = mapOf("rice" to 500, "chicken" to 500), onClose = {})
        } }
        rule.onNodeWithText("Из продуктов").performClick()
        rule.onNodeWithText("Рецепты из доступных продуктов").assertExists()
        rule.onNodeWithText("Ниточки от продуктов к рецептам").assertDoesNotExist()
        rule.onNodeWithText("Есть дома").assertExists()
        rule.onNodeWithText("Отмечено продуктов: 0 · показываются все").assertExists()
        rule.onNodeWithText("Рис").performClick()
        rule.onNodeWithText("Куриное филе").performClick()
        rule.onNodeWithText("Рис сухой").assertDoesNotExist()
        rule.onNodeWithText("Куриное филе сырое").assertDoesNotExist()
        rule.onNodeWithText("Отмечено продуктов: 2").assertExists()
        rule.onNodeWithText("Из плана покупок").performClick()
        rule.onNodeWithText("Это продукты, запланированные для покупки, а не подтверждённые покупки или наличие в магазине.").assertExists()
    }

    @Test fun catalogRecipeThreadsNeverPretendSkuIsPurchased() {
        val recent = System.currentTimeMillis()
        val productOffers = listOf(
            RetailerOffer("rice", "Магнит", "Санкт-Петербург",
                "Рис длиннозерный 900 г", "https://magnit.ru/product/rice-test",
                900, 12000L, recent, true),
            RetailerOffer("chicken", "Магнит", "Санкт-Петербург",
                "Филе куриной грудки охлажденное 800 г", "https://magnit.ru/product/chicken-test",
                800, 24000L, recent, true, ListingAvailability.UNKNOWN)
        )
        rule.setContent { MaterialTheme {
            WeeklyPlanScreen(profile.copy(stores = setOf("Магнит"),
                city = "Санкт-Петербург"), emptyMap(),
                retailerOffers = productOffers, onClose = {})
        } }
        rule.onNodeWithText("Из продуктов").performClick()
        rule.onNodeWithText("Товары магазина").performClick()
        rule.onNodeWithText(
            "Найденные на сайте товары · не куплены · состав упаковки и наличие по адресу не подтверждены."
        ).assertExists()
        rule.onAllNodesWithText("Название товара в каталоге не подтверждает его состав, безопасность или наличие.",
            substring = true).onFirst().assertExists()
        rule.onNodeWithText("SKU", substring = true).assertDoesNotExist()
        rule.onNodeWithText("M2", substring = true).assertDoesNotExist()
        rule.onNodeWithText("Рис").assertExists()
        rule.onNodeWithText("Куриное филе").assertExists()
        rule.onNodeWithText("Рис сухой").assertDoesNotExist()
        rule.onNodeWithText("Куриное филе сырое").assertDoesNotExist()
        rule.onAllNodesWithText("Наличие всех товаров по адресу не подтверждено.",
            substring = true).onFirst().assertExists()
    }

    @Test fun rendersSevenDaysAndShoppingListWithoutInventingRetailPrice() {
        rule.setContent { MaterialTheme {
            WeeklyPlanScreen(profile, emptyMap(), onClose={})
        } }
        rule.onNodeWithText("Черновик меню на 7 дней").assertExists()
        rule.onNodeWithText("День 1").assertExists()
        rule.onNodeWithText("Завтрак").assertExists()
        rule.onNodeWithText("Обед").assertExists()
        rule.onNodeWithText("Ужин").assertExists()
        rule.onNodeWithText("Корзина").performClick()
        rule.onNodeWithText("Общая корзина на 7 дней").assertExists()
        rule.onNodeWithText("Яйца").assertExists()
        rule.onNodeWithText("Куриное яйцо (съедобная часть)").assertDoesNotExist()
        rule.onNodeWithText("Недельный лимит на всю корзину: 5000 ₽. Если товаров или подтверждения наличия нет, нельзя заявлять, что бюджет выполнен.").assertExists()
    }

    @Test fun energyTargetWarningIsScopedToTheSelectedDay() {
        val highTargetProfile = profile.copy(
            heightCm = "250", weightKg = "400", activity = "Очень высокая",
            goal = "Набор массы"
        )
        rule.setContent { MaterialTheme {
            WeeklyPlanScreen(highTargetProfile, emptyMap(), onClose = {})
        } }

        rule.onNodeWithText("День 1: меню даёт", substring = true).assertExists()
        rule.onNodeWithText("День 2: меню даёт", substring = true).assertDoesNotExist()
    }

    @Test fun replacementDialogOffersProductFirstControlsAndNoFakeBudgetApproval() {
        rule.setContent { MaterialTheme {
            WeeklyPlanScreen(profile, emptyMap(), onClose = {})
        } }
        rule.onAllNodesWithText("Нажмите, чтобы открыть граммовки и рецепт")
            .onFirst().performClick()
        rule.onNodeWithText("Куриное яйцо (съедобная часть)").assertDoesNotExist()
        rule.onNodeWithText("Заменить блюдо").performClick()
        rule.onNodeWithText("Замена из продуктов").assertExists()
        rule.onNodeWithText("На сколько дней готовить").assertExists()
        rule.onNodeWithText("Минимум усилий").assertExists()
        rule.onNodeWithText("Обычная готовка").assertExists()
        rule.onNodeWithText("Сложная готовка").assertExists()
        rule.onNodeWithText("FAST").assertDoesNotExist()
        rule.onNodeWithText("INVOLVED").assertDoesNotExist()
        rule.onNodeWithText("ALL_OUT").assertDoesNotExist()
        rule.onNodeWithText("Продукты для подбора").assertExists()
        rule.onNodeWithText("Используется список покупок и продуктов дома.").assertExists()
        rule.onAllNodesWithText("Стоимость полной корзины пока неизвестна")
            .onFirst().assertExists()
    }

}
