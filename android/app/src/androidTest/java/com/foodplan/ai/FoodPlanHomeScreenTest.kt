package com.foodplan.ai

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import java.util.concurrent.atomic.AtomicInteger
import com.foodplan.domain.SavedWeekSelection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.PantryEntry
import com.foodplan.domain.ManualApproximateBasketPrices
import com.foodplan.domain.ManualBasketPrices
import com.foodplan.domain.PurchasePack
import com.foodplan.domain.PurchaseUnit
import com.foodplan.domain.RetailerOfferMassEvidence
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.RecipeConstructor
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue

class FoodPlanHomeScreenTest {
    @get:Rule val rule = createComposeRule()
    private fun awaitPlanSettled() = FoodPlanFlowTestSupport.awaitPlanSettled(rule)
    private val profile = FoodProfile(
        sex="Мужской", age="30",heightCm="175",weightKg="75",
        budgetRub="5000", city="Санкт-Петербург", stores=setOf("Пятёрочка"),
        household="2",mealsPerDay="3",cookingMinutes="90",
        cookingEffort=CookingEffort.ALL_OUT,
        appliances=setOf("Плита","Кастрюля","Сковорода","Духовка")
    )

    @Test fun onlyThreeUserSectionsNoExposedSkuOrRecipeGraphNavigation() {
        rule.setContent { MaterialTheme { FoodPlanHomeScreen(profile,emptyMap()) } }
        rule.onNodeWithText("Продукты").assertExists()
        rule.onNodeWithText("Рецепты").assertExists()
        rule.onNodeWithText("Настройки").assertExists()
        rule.onNodeWithText("Из продуктов").assertDoesNotExist()
        rule.onNodeWithText("Ниточки от продуктов к рецептам").assertDoesNotExist()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithText("День 1").assertExists()
        rule.onNodeWithTag("home-day-nutrition").assertExists()
        rule.onNodeWithTag("home-household-nutrition-basis")
            .assertTextContains("КБЖУ на 1 чел.", substring = true)
            .assertTextContains("На 2 чел.", substring = true)
        rule.onNodeWithText("Завтрак").assertExists()
        rule.onNodeWithTag("home-meal-reason-0", useUnmergedTree = true).assertExists()
        rule.onNodeWithText("Обед").assertExists()
        rule.onNodeWithText("Ужин").assertExists()
        ScreenshotEvidence.capture("foodplan-week.png")
        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithText("Изменить настройки").assertExists()
        rule.onNodeWithText("Пересмотреть пищевые предпочтения").assertExists()
    }

    @Test fun recipeScreenBlocksUnsafeBatchLengthAndShowsLeftoverGuidance() {
        val noFreezer = profile.copy(
            refrigeratorAvailable = true,
            freezerAvailable = false
        )
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(noFreezer, emptyMap(), automaticCatalogReadingEnabled = false)
        } }
        awaitPlanSettled()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-meal-1").performScrollTo().performClick()

        rule.onNodeWithText("Готовить на сколько дней?").assertExists()
        rule.onAllNodesWithTag("home-batch-days-5").assertCountEquals(0)
        rule.onNodeWithTag("home-batch-days-4").assertIsEnabled()
        rule.onNodeWithTag("home-batch-storage-warning")
            .assertTextContains("морозильник", substring = true)
        rule.onNodeWithText("Как хранить остатки").assertExists()
        rule.onNodeWithTag("home-batch-days-4").performClick()
        rule.onNodeWithTag("home-batch-storage-guidance")
            .assertTextContains("холодильнике", substring = true)
        rule.onNodeWithText("74 °C", substring = true).assertExists()
    }

    @Test fun settingFirstBudgetAfterOnboardingBuildsAProductionShoppingList() {
        val currentProfile = mutableStateOf(profile.copy(budgetRub = ""))
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                currentProfile.value,
                emptyMap(),
                automaticCatalogReadingEnabled = false,
                onSaveProfile = { updated, complete ->
                    currentProfile.value = updated
                    complete(true)
                }
            )
        } }

        rule.onNodeWithTag("home-weekly-budget-exact-input")
            .performTextReplacement("356")
        rule.onNodeWithTag("home-weekly-budget-exact-input").performImeAction()
        rule.waitForIdle()
        rule.onNodeWithText("Собрать список на неделю")
            .performScrollTo()
            .assertIsEnabled()
            .performClick()
        assertEquals("The first budget must be persisted before building the week",
            "356", currentProfile.value.budgetRub)
        FoodPlanFlowTestSupport.awaitPlanSettled(rule, timeoutMillis = 30_000L)
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithTag("home-unknown-purchase-needs").assertExists()
    }

    @Test fun failedShoppingProfileSaveKeepsTheEditorOpenAndExplainsTheFailure() {
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile, emptyMap(), automaticCatalogReadingEnabled = false,
                onSaveProfile = { _, complete -> complete(false) }
            )
        } }
        awaitPlanSettled()
        rule.onNodeWithTag("home-edit-shopping").performClick()
        rule.onNodeWithTag("home-store-choice-1").performScrollTo().performClick()
        rule.onNodeWithTag("home-save-shopping-choices")
            .performScrollTo().assertIsEnabled().performClick()
        rule.onNodeWithTag("home-shopping-choice-save-error")
            .assertExists().assertTextContains("Не удалось сохранить", substring = true)
        rule.onNodeWithTag("home-save-shopping-choices").assertExists()
    }

    @Test fun editingHomeStockRecalculatesPurchasesAndKeepsTheChosenWeek() {
        val baseline = com.foodplan.domain.RecipeConstructor.constructWeek(
            profile, emptyMap()) as com.foodplan.domain.PlanningResult.Success
        val replacement = com.foodplan.domain.RecipeConstructor.suggestReplacements(
            profile, emptyMap(), baseline, 0, 1, CookingEffort.ALL_OUT
        ).first { it.previewShopping != baseline.shopping }
        val selectedWeek = com.foodplan.domain.RecipeBatchPlanner.apply(
            profile, emptyMap(), baseline, 0, 1, replacement.recipe.id, 1,
            CookingEffort.ALL_OUT) as com.foodplan.domain.PlanningResult.Success
        val savedSelection = com.foodplan.domain.SavedWeekPlanner.capture(
            selectedWeek, profile, emptyMap(), emptyMap())
        val stockedNeed = selectedWeek.shopping.first { it.grams > 0 }
        val stockedName = com.foodplan.domain.ShoppingDisplayNames.forIngredient(
            stockedNeed.ingredient.id)
        val stock = mutableStateOf(emptyMap<String, Int>())

        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile, emptyMap(),
                pantryGrams = stock.value,
                savedWeekSelection = savedSelection,
                automaticCatalogReadingEnabled = false,
                onSavePantryGrams = { id, grams ->
                    stock.value = if (grams == 0) stock.value - id
                        else stock.value + (id to grams)
                }
            )
        } }
        awaitPlanSettled()

        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithTag("home-pantry-add").performScrollTo().performClick()
        rule.onNodeWithTag("pantry-choice-${stockedNeed.ingredient.id}")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-pantry-amount").performTextReplacement("500000")
        rule.onNodeWithTag("home-pantry-save").performClick()
        rule.onNodeWithTag("home-pantry-line-${stockedNeed.ingredient.id}")
            .performScrollTo().assertExists()
        // Updating inventory invalidates the displayed plan while the real
        // planner rebuilds purchase quantities. Wait for that recomputation
        // before asserting which recipe is still selected.
        awaitPlanSettled()

        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithText(replacement.recipe.name, useUnmergedTree = true).assertExists()
        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithText(stockedName).assertDoesNotExist()
    }

    @Test fun homePantryEditorSavesTheUsersExplicitBestBeforeDate() {
        val saved = mutableStateOf(PantryEntry("rice", 800, "2099-01-01"))
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile, emptyMap(), pantryGrams = mapOf("rice" to 800),
                pantryItems = listOf(saved.value),
                automaticCatalogReadingEnabled = false,
                onSavePantryItem = { id, grams, bestBefore, completed ->
                    saved.value = PantryEntry(id, grams, bestBefore)
                    completed(true)
                }
            )
        } }

        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithTag("home-pantry-line-rice").performScrollTo().assertExists()
        rule.onNodeWithText("Изменить").performClick()
        rule.onNodeWithTag("home-pantry-expiry")
            .performTextReplacement("2099-12-31")
        rule.onNodeWithTag("home-pantry-save").performClick()

        assertEquals(PantryEntry("rice", 800, "2099-12-31"), saved.value)
        rule.onNodeWithTag("home-pantry-line-rice").assertExists()
    }

    @Test fun failedPantryWriteKeepsEditorOpenAndShowsAnError() {
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile, emptyMap(),
                automaticCatalogReadingEnabled = false,
                onSavePantryItem = { _, _, _, completed -> completed(false) }
            )
        } }

        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithTag("home-pantry-add").performScrollTo().performClick()
        rule.onNodeWithTag("pantry-choice-rice").performScrollTo().performClick()
        rule.onNodeWithTag("home-pantry-amount").performTextReplacement("500")
        rule.onNodeWithTag("home-pantry-save").assertIsEnabled().performClick()

        rule.onNodeWithTag("home-pantry-save-error").assertExists()
        rule.onNodeWithTag("home-pantry-amount").assertExists()
    }

    @Test fun pantryIsOnlyConsumedAfterTheUserConfirmsCooking() {
        val callbacks = mutableListOf<Triple<String, Map<String, Int>, SavedWeekSelection>>()
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile = profile,
                votes = emptyMap(),
                automaticCatalogReadingEnabled = false,
                onConfirmMealCooked = { key, usage, selection, completed ->
                    callbacks += Triple(key, usage, selection)
                    completed(true)
                }
            )
        } }
        awaitPlanSettled()

        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-meal-0").performClick()
        rule.onNodeWithTag("home-confirm-cooked").performScrollTo().performClick()
        rule.runOnIdle { assertTrue("Opening the prompt must not change stock", callbacks.isEmpty()) }
        rule.onNodeWithTag("home-cooking-confirm").assertExists()
        ScreenshotEvidence.capture("foodplan-cooking-confirmation.png")
        rule.onNodeWithTag("home-cooking-confirm").performClick()
        rule.runOnIdle {
            assertEquals(1, callbacks.size)
            assertTrue(callbacks.single().second.isNotEmpty())
            assertTrue(callbacks.single().first.isNotBlank())
            assertEquals(7, callbacks.single().third.mealsByDay.size)
        }
    }

    @Test fun activeProductsScreenSavesAndUsesUserPriceWithExplicitPackWeight() {
        val planned = com.foodplan.domain.RecipeConstructor.constructWeek(
            profile, emptyMap()) as com.foodplan.domain.PlanningResult.Success
        val need = planned.shopping.first {
            it.grams > 0 && it.ingredient.id !in setOf("banana", "egg", "oil", "milk", "chickpeas")
        }
        val prices = mutableStateOf(emptyMap<String, Long>())
        val packs = mutableStateOf(emptyMap<String, Int>())
        val updated = mutableStateOf(emptyMap<String, Long>())
        var callbackValue: Triple<String, Long, Int>? = null

        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile, emptyMap(),
                manualPrices = prices.value,
                manualPricePackGrams = packs.value,
                manualPriceUpdatedAtEpochMs = updated.value,
                automaticCatalogReadingEnabled = false,
                onSaveManualPrice = { city, store, ingredientId, kopeks, packGrams, completed ->
                    val key = "$city|$store|$ingredientId"
                    callbackValue = Triple(ingredientId, kopeks, packGrams)
                    prices.value = prices.value + (key to kopeks)
                    packs.value = packs.value + (key to packGrams)
                    updated.value = updated.value + (key to System.currentTimeMillis())
                    completed(true)
                }
            )
        } }
        awaitPlanSettled()

        rule.onNodeWithTag("home-toggle-manual-price-${need.ingredient.id}")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-manual-price-${need.ingredient.id}")
            .performScrollTo().performTextReplacement("10")
        rule.onNodeWithTag("home-manual-pack-${need.ingredient.id}")
            .performScrollTo().performTextReplacement(need.grams.toString())
        rule.onNodeWithTag("home-save-manual-price-${need.ingredient.id}")
            .performScrollTo().performClick()

        assertEquals(Triple(need.ingredient.id, 1_000L, need.grams), callbackValue)
        rule.onNodeWithTag("home-manual-price-saved")
            .assertTextContains("Сохранили вашу цену", substring = true)
        rule.onNodeWithTag("home-manual-price-${need.ingredient.id}").assertDoesNotExist()
        rule.onNodeWithTag("home-manual-quote-${need.ingredient.id}")
            .performScrollTo().assertExists()
        rule.onNodeWithText("Оценка по вашей цене: 1 уп. по ${need.grams} г · ~10.00 ₽")
            .performScrollTo().assertExists()
    }

    @Test fun productsScreenAcceptsDrainedMassForAUserPricedChickpeaCan() {
        val testProfile = profile.copy(stores = setOf("Магнит"))
        val baseline = RecipeConstructor.constructWeek(testProfile, emptyMap())
            as PlanningResult.Success
        val day = 0
        val meal = baseline.days[day].meals.indexOfFirst {
            it.recipe.type == com.foodplan.domain.MealType.MAIN
        }
        assertTrue("The generated day must include a main-meal slot", meal >= 0)
        val weekWithChickpeas = com.foodplan.domain.RecipeBatchPlanner.apply(
            testProfile, emptyMap(), baseline, day, meal, "cur_chickpea_salad", 1,
            CookingEffort.ALL_OUT
        ) as PlanningResult.Success
        val need = weekWithChickpeas.shopping.first { it.ingredient.id == "chickpeas" }
        val savedWeek = com.foodplan.domain.SavedWeekPlanner.capture(
            weekWithChickpeas, testProfile, emptyMap(), emptyMap()
        )
        val prices = mutableStateOf(emptyMap<String, Long>())
        val packs = mutableStateOf(emptyMap<String, Int>())
        val updated = mutableStateOf(emptyMap<String, Long>())
        var callbackValue: Triple<String, Long, Int>? = null

        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                testProfile, emptyMap(),
                manualPrices = prices.value,
                manualPricePackGrams = packs.value,
                manualPriceUpdatedAtEpochMs = updated.value,
                savedWeekSelection = savedWeek,
                // Synthetic retailer row with gross mass only. Production
                // quotes must remain UNKNOWN for drained grams until a label
                // or the user supplies the drained amount.
                retailerOffers = listOf(com.foodplan.domain.RetailerOffer(
                    "chickpeas", "Магнит", testProfile.city,
                    "Нут консервированный 400 г",
                    "https://magnit.ru/product/test-chickpeas-400",
                    400, 50_000L, System.currentTimeMillis(), false
                )),
                automaticCatalogReadingEnabled = false,
                onSaveManualPrice = { city, store, ingredientId, kopeks, packGrams, completed ->
                    val key = "$city|$store|$ingredientId"
                    callbackValue = Triple(ingredientId, kopeks, packGrams)
                    prices.value = prices.value + (key to kopeks)
                    packs.value = packs.value + (key to packGrams)
                    updated.value = updated.value + (key to System.currentTimeMillis())
                    completed(true)
                }
            )
        } }
        awaitPlanSettled()

        rule.onNodeWithTag("home-manual-price-unit-gap-chickpeas")
            .assertDoesNotExist()
        rule.onNodeWithTag("home-toggle-manual-price-chickpeas")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-manual-price-chickpeas")
            .performScrollTo().performTextReplacement("59.99")
        rule.onNodeWithTag("home-manual-pack-chickpeas")
            .performScrollTo().performTextReplacement("240")
        rule.onNodeWithText("Слитая масса нута по этикетке, г", substring = true)
            .assertExists()
        rule.onNodeWithTag("home-save-manual-price-chickpeas")
            .performScrollTo().assertIsEnabled().performClick()

        assertEquals(Triple("chickpeas", 5_999L, 240), callbackValue)
        val packsToBuy = (need.grams + 239) / 240
        val expectedCost = ManualBasketPrices.formatKopeks(packsToBuy * 5_999L)
        rule.onNodeWithTag("home-manual-quote-chickpeas")
            .performScrollTo()
            .assertTextContains("$packsToBuy бан", substring = true)
            .assertTextContains("по 240 г слитого нута", substring = true)
            .assertTextContains("~$expectedCost ₽", substring = true)
        rule.onNodeWithText("Остаток слитого нута после недели", substring = true)
            .assertExists()
        rule.onNodeWithText("Введённые фасовка и цена не подтверждены магазином.",
            substring = true).assertExists()
        rule.onNodeWithTag("home-retailer-product-name-chickpeas").assertDoesNotExist()
    }

    @Test fun productsScreenAcceptsAndClearlyLabelsAUserPriceForASupportedUnitPack() {
        val planned = RecipeConstructor.constructWeek(profile, emptyMap())
            as PlanningResult.Success
        val need = planned.shopping.first {
            ManualApproximateBasketPrices.supportedPack(it.ingredient.id) != null
        }
        val pack = requireNotNull(
            ManualApproximateBasketPrices.supportedPack(need.ingredient.id)
        )
        val prices = mutableStateOf(emptyMap<String, Long>())
        val packs = mutableStateOf(emptyMap<String, PurchasePack>())
        val updated = mutableStateOf(emptyMap<String, Long>())
        var savedInput: Triple<String, Long, PurchasePack>? = null

        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile, emptyMap(),
                manualPrices = prices.value,
                manualPricePackUnits = packs.value,
                manualPriceUpdatedAtEpochMs = updated.value,
                automaticCatalogReadingEnabled = false,
                onSaveManualApproximatePrice = {
                        city, store, ingredientId, kopeks, enteredPack, completed ->
                    val key = "$city|$store|$ingredientId"
                    savedInput = Triple(ingredientId, kopeks, enteredPack)
                    prices.value = prices.value + (key to kopeks)
                    packs.value = packs.value + (key to enteredPack)
                    updated.value = updated.value + (key to System.currentTimeMillis())
                    completed(true)
                }
            )
        } }
        awaitPlanSettled()

        rule.onNodeWithTag("home-manual-price-unit-gap-${need.ingredient.id}")
            .assertDoesNotExist()
        rule.onNodeWithTag("home-toggle-manual-price-${need.ingredient.id}")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-manual-price-${need.ingredient.id}")
            .performScrollTo().performTextReplacement("12.50")
        rule.onNodeWithTag("home-manual-pack-${need.ingredient.id}").assertDoesNotExist()
        rule.onNodeWithTag("home-save-manual-price-${need.ingredient.id}")
            .performScrollTo().assertIsEnabled().performClick()

        assertEquals(Triple(need.ingredient.id, 1_250L, pack), savedInput)
        rule.onNodeWithTag("home-manual-price-saved")
            .assertTextContains("Сохранили вашу цену", substring = true)
        rule.onNodeWithTag("home-manual-approx-quote-${need.ingredient.id}")
            .performScrollTo().assertTextContains("ориентир по вашей цене", substring = true)
        rule.onNodeWithText("Стоимость всей корзины неизвестна", substring = true)
            .assertExists()
    }

    @Test fun failedManualPriceWriteKeepsTheEditorOpenAndExplainsTheFailure() {
        val plan = com.foodplan.domain.RecipeConstructor.constructWeek(profile, emptyMap())
            as com.foodplan.domain.PlanningResult.Success
        val need = plan.shopping.first {
            it.grams > 0 && it.ingredient.id !in setOf("banana", "egg", "oil", "milk", "chickpeas")
        }
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile, emptyMap(), automaticCatalogReadingEnabled = false,
                onSaveManualPrice = { _, _, _, _, _, completed -> completed(false) }
            )
        } }
        awaitPlanSettled()

        rule.onNodeWithTag("home-toggle-manual-price-${need.ingredient.id}")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-manual-price-${need.ingredient.id}")
            .performScrollTo().performTextReplacement("10")
        rule.onNodeWithTag("home-manual-pack-${need.ingredient.id}")
            .performScrollTo().performTextReplacement(need.grams.toString())
        rule.onNodeWithTag("home-save-manual-price-${need.ingredient.id}")
            .performScrollTo().assertIsEnabled().performClick()

        rule.onNodeWithTag("home-manual-price-error")
            .assertTextContains("Не удалось сохранить", substring = true)
        rule.onNodeWithTag("home-manual-price-${need.ingredient.id}").assertExists()
        rule.onNodeWithTag("home-manual-pack-${need.ingredient.id}").assertExists()
    }

    @Test fun addingPurchasedQuantityRequiresConfirmationAndUsesTheTypedAmount() {
        val plan = com.foodplan.domain.RecipeConstructor.constructWeek(profile, emptyMap())
            as com.foodplan.domain.PlanningResult.Success
        val need = plan.shopping.first { it.grams > 0 }
        var saved: Triple<String, String, Int>? = null
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile, emptyMap(), automaticCatalogReadingEnabled = false,
                onAddConfirmedPurchaseToPantry = { purchaseId, ingredientId, grams, complete ->
                    saved = Triple(purchaseId, ingredientId, grams)
                    complete(true)
                }
            )
        } }
        awaitPlanSettled()

        rule.onNodeWithTag("home-confirm-purchase-${need.ingredient.id}")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-purchase-grams")
            .performTextReplacement("900")
        rule.onNodeWithTag("home-purchase-confirm")
            .assertIsEnabled().performClick()

        assertEquals(need.ingredient.id, saved?.second)
        assertEquals(900, saved?.third)
        assertTrue("The receipt identity makes retrying the purchase write safe",
            !saved?.first.isNullOrBlank())
    }

    @Test fun recipesScreenExplainsWhenDailyEnergyEstimateMissesProfileTarget() {
        val highTargetProfile = profile.copy(
            heightCm = "250", weightKg = "400", activity = "Очень высокая",
            goal = "Набор массы"
        )
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                highTargetProfile, emptyMap(), automaticCatalogReadingEnabled = false
            )
        } }
        awaitPlanSettled()

        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-energy-target-gap")
            .performScrollTo()
            .assertExists()
        rule.onNodeWithText("День 1: меню даёт", substring = true).assertExists()
    }

    @Test fun cancelNewWeekKeepsExistingMenuAndConfirmClearsOnlyWeek() {
        var clears = 0
        var savedProfile = 0
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile,emptyMap(),
                onSaveProfile = { _, complete -> savedProfile++; complete(true) },
                onStartNewWeek = { done -> clears++; done(true) }
            )
        } }
        awaitPlanSettled()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-meal-0").performClick()
        rule.onNodeWithText("3 дн.").performClick()
        rule.onNodeWithText("Сохранить").performClick()
        rule.onNodeWithText("Приготовить сразу на 3 дня").assertExists()

        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithTag("home-start-new-week").performScrollTo().performClick()
        rule.onNodeWithText("Начать новую неделю?").assertExists()
        rule.onNodeWithText("Отмена").performClick()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithText("Приготовить сразу на 3 дня").assertExists()

        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithTag("home-start-new-week").performScrollTo().performClick()
        rule.onNodeWithText("Начать заново").performClick()
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("День 1").fetchSemanticsNodes().isNotEmpty()
        }
        awaitPlanSettled()
        rule.onNodeWithText("День 1").assertExists()
        rule.onNodeWithText("Приготовить сразу на 3 дня").assertDoesNotExist()
        rule.runOnIdle {
            org.junit.Assert.assertEquals(1,clears)
            org.junit.Assert.assertEquals(0,savedProfile)
        }
    }

    @Test fun failedNewWeekStorageResetDoesNotDeleteCurrentMealChoices() {
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(profile,emptyMap(),onStartNewWeek = { done ->
                done(false)
            })
        } }
        awaitPlanSettled()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-meal-0").performClick()
        rule.onNodeWithText("3 дн.").performClick()
        rule.onNodeWithText("Сохранить").performClick()
        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithTag("home-start-new-week").performScrollTo().performClick()
        rule.onNodeWithText("Начать заново").performClick()
        rule.onNodeWithText(
            "Не получилось очистить предыдущую неделю. Данные сохранены; попробуйте ещё раз."
        ).assertExists()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithText("Приготовить сразу на 3 дня").assertExists()
    }


    @Test fun compatibleFreshStorePricesTriggerAutomaticMealOptimizationWithoutAi() {
        val options=profile.copy(
            budgetRub="25000",stores=setOf("Магнит"),mealsPerDay="2",
            cookingMinutes="240",cookingEffort=CookingEffort.ALL_OUT,
            appliances=com.foodplan.domain.KitchenEquipment.choices.toSet()
        )
        val breakfast=com.foodplan.domain.OfflineRecipes.recipes.first {
            it.id=="breakfast_oats_apple_water"
        }
        val chicken=com.foodplan.domain.OfflineRecipes.recipes.first {
            it.id=="main_chicken_rice_broccoli_pan"
        }
        val days=(0..6).map { index ->
            com.foodplan.domain.PlannedDay(index,listOf(
                com.foodplan.domain.PlannedMeal(breakfast,1.0,
                    com.foodplan.domain.OfflineRecipes.nutrition(breakfast)),
                com.foodplan.domain.PlannedMeal(chicken,1.0,
                    com.foodplan.domain.OfflineRecipes.nutrition(chicken))
            ))
        }
        val plan=com.foodplan.domain.PlanningResult.Success(
            days,com.foodplan.domain.ShoppingAggregation.fromDays(days,2),
            null, emptyList()
        )
        val saved=com.foodplan.domain.SavedWeekPlanner.capture(
            plan,options,emptyMap(),emptyMap())
        val now=System.currentTimeMillis()
        val offers=com.foodplan.domain.OfflineRecipes.ingredients.values.map { ingredient ->
            val cost=when(ingredient.id) {
                "salmon" -> 110000L
                "beef" -> 75000L
                "chicken" -> 30000L
                "turkey" -> 40000L
                "cod" -> 60000L
                "pork" -> 46000L
                "tofu" -> 23000L
                else -> 11000L
            }
            com.foodplan.domain.RetailerOffer(
                ingredient.id,"Магнит","Санкт-Петербург",
                (if (ingredient.id == "chicken") "Филе куриной грудки"
                    else ingredient.name.replace(" сухой","").replace(" сырое",""))+
                    " ${ingredient.packGrams}г",
                "https://magnit.ru/product/test-${ingredient.id}",
                ingredient.packGrams,cost,now,true,
                com.foodplan.domain.ListingAvailability.IN_STOCK,4.5,100
            )
        }
        var savedAutomatically=false
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(options,emptyMap(),retailerOffers=offers,
                savedWeekSelection=saved,
                automaticCatalogReadingEnabled = false,
                onSaveWeekSelection={ _, completed ->
                    savedAutomatically=true
                    completed(true)
                })
        } }
        rule.waitUntil(timeoutMillis=90_000) {
            rule.onAllNodesWithTag("home-budget-auto-refined")
                .fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("home-budget-auto-refined").assertExists()
        rule.runOnIdle {
            org.junit.Assert.assertTrue("Automatic refinement must persist",savedAutomatically)
        }
    }

    @Test fun freshUserPackageEstimatesReachTheActiveAutomaticMenuRefiner() {
        val options=profile.copy(
            budgetRub="2500",stores=setOf("Магнит"),household="1",mealsPerDay="2",
            cookingMinutes="240",cookingEffort=CookingEffort.ALL_OUT,
            appliances=com.foodplan.domain.KitchenEquipment.choices.toSet()
        )
        val recipes=com.foodplan.domain.OfflineRecipes
        val breakfast=recipes.recipes.first { it.id=="breakfast_oats_apple_water" }
        val chicken=recipes.recipes.first { it.id=="main_chicken_rice_broccoli_pan" }
        val days=(0..6).map { index ->
            com.foodplan.domain.PlannedDay(index,listOf(
                com.foodplan.domain.PlannedMeal(breakfast,1.0,recipes.nutrition(breakfast)),
                com.foodplan.domain.PlannedMeal(chicken,1.0,recipes.nutrition(chicken))
            ))
        }
        val plan=com.foodplan.domain.PlanningResult.Success(
            days,com.foodplan.domain.ShoppingAggregation.fromDays(days,1),null,emptyList()
        )
        val saved=com.foodplan.domain.SavedWeekPlanner.capture(plan,options,emptyMap(),emptyMap())
        val now=System.currentTimeMillis()
        val unsupported=setOf("banana","egg","oil","chickpeas")
        val scopedPrices=recipes.ingredients.values.filterNot { it.id in unsupported }
            .associate { ingredient ->
                "${options.city}|Магнит|${ingredient.id}" to
                    if (ingredient.id=="chicken") 150_000L else 100L
            }
        val scopedPacks=recipes.ingredients.values.filterNot { it.id in unsupported }
            .associate { "${options.city}|Магнит|${it.id}" to it.packGrams }
        val scopedUpdated=recipes.ingredients.values.filterNot { it.id in unsupported }
            .associate { "${options.city}|Магнит|${it.id}" to now }
        val nonComparableOffers=recipes.ingredients.values.filter { it.id in unsupported }
            .map { ingredient ->
                com.foodplan.domain.RetailerOffer(
                    ingredient.id,"Магнит",options.city,
                    "${ingredient.name} ${ingredient.packGrams}г",
                    "https://magnit.ru/product/user-price-fixture-${ingredient.id}",
                    ingredient.packGrams,11_000L,now,true,
                    com.foodplan.domain.ListingAvailability.IN_STOCK
                )
            }
        var savedAutomatically=false

        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                options,emptyMap(),retailerOffers=nonComparableOffers,
                manualPrices=scopedPrices,manualPricePackGrams=scopedPacks,
                manualPriceUpdatedAtEpochMs=scopedUpdated,
                savedWeekSelection=saved,automaticCatalogReadingEnabled=false,
                onSaveWeekSelection={ _, completed ->
                    savedAutomatically=true
                    completed(true)
                }
            )
        } }

        rule.waitUntil(timeoutMillis=90_000) {
            rule.onAllNodesWithTag("home-budget-auto-refined")
                .fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("home-budget-auto-refined")
            .assertExists()
        rule.onNodeWithText("по вашим оценкам и ценам каталога",substring=true)
            .assertExists()
        rule.runOnIdle {
            org.junit.Assert.assertTrue("Automatic user-price refinement must persist",
                savedAutomatically)
        }
    }

    @Test fun groceriesUseEmbeddedAutomaticStoreScannerNotManualCatalogScreen() {
        val options = profile.copy(stores = setOf("Магнит"))
        rule.setContent {
            MaterialTheme {
                // UI contract is isolated from the real network; separately
                // tested scan policy proves automatic source handling.
                FoodPlanHomeScreen(options, emptyMap(),
                    automaticCatalogReadingEnabled = false)
            }
        }
        awaitPlanSettled()
        rule.onNodeWithTag("home-auto-price-status").assertExists()
        rule.onNodeWithTag("home-magnit-prices").assertDoesNotExist()
        rule.onNodeWithText("Каталог Магнита · Санкт-Петербург").assertDoesNotExist()
        rule.onNodeWithText("Продукты").assertExists()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithText("День 1").assertExists()
        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithTag("home-auto-price-status").assertExists()
    }

    @Test fun weeklyBudgetAcceptsExactUnroundedRubleAmountsDuringUse() {
        rule.setContent { MaterialTheme { FoodPlanHomeScreen(profile,emptyMap()) } }
        rule.onNodeWithTag("home-edit-shopping").performClick()
        val field=rule.onNodeWithTag("home-weekly-budget-exact-input")
        for (value in listOf("100","356","2500","5000","63 218","100000")) {
            field.performTextReplacement(value)
            val expectedDisplay = value.replace(" ", "")
            rule.onAllNodesWithText("$expectedDisplay ₽").onFirst().assertExists()
        }
        rule.onNodeWithTag("home-weekly-budget-slider").assertExists()
        rule.onNodeWithText("Магазин").assertExists()
        rule.onNodeWithText("Собрать список на неделю").assertExists()
    }

    @Test fun homeRestoresSelectedMealsAfterComposableRecreation() {
        val generation = mutableIntStateOf(0)
        val snapshot = mutableStateOf<SavedWeekSelection?>(null)
        rule.setContent { MaterialTheme {
            key(generation.intValue) {
                FoodPlanHomeScreen(profile, emptyMap(),
                    savedWeekSelection = snapshot.value,
                    onSaveWeekSelection = { selected, completed ->
                        snapshot.value = selected
                        generation.intValue++
                        completed(true)
                    })
            }
        } }
        awaitPlanSettled()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-meal-0").performClick()
        rule.onNodeWithText("3 дн.").performClick()
        rule.onNodeWithText("Сохранить").performClick()
        // Simulates destroy/recreate: all remember state gone, only a captured
        // profile-scoped saved selection survives.
        rule.onNodeWithText("Рецепты").performClick()
        awaitPlanSettled()
        rule.onNodeWithText("Приготовить сразу на 3 дня").assertExists()
        rule.onNodeWithText("День 2").performClick()
        rule.onNodeWithText("Блюдо готовится заранее на 3 дня").assertExists()
        rule.runOnIdle { org.junit.Assert.assertNotNull(snapshot.value) }
    }

    @Test fun mealCanBePreparedForThreeDaysWithoutShowingEngineDetails() {
        rule.setContent { MaterialTheme { FoodPlanHomeScreen(profile,emptyMap()) } }
        awaitPlanSettled()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-meal-0").performClick()
        rule.onNodeWithText("Готовить на сколько дней?").assertExists()
        rule.onNodeWithText("3 дн.").performClick()
        rule.onNodeWithText("Выбрано: готовить на 3 дн.").assertExists()
        rule.onNodeWithText("Сохранить").performClick()
        rule.onNodeWithText("Готовить на сколько дней?").assertDoesNotExist()
        rule.onNodeWithText("Приготовить сразу на 3 дня").assertExists()
        rule.onNodeWithText("День 2").performClick()
        rule.onNodeWithText("Блюдо готовится заранее на 3 дня").assertExists()
    }

    @Test fun coreOfflineFlowShowsRealShoppingThenSevenDaysWithoutRetailerService() {
        // This is the product's primary journey, NOT a source-parser test.
        // No retailer prices, no network, no API key, no extra engineering pages.
        rule.setContent {
            MaterialTheme {
                FoodPlanHomeScreen(profile, emptyMap(), retailerOffers = emptyList())
            }
        }
        awaitPlanSettled()
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithTag("home-edit-shopping").assertExists()
        rule.onNodeWithText("Собрать список на неделю").assertDoesNotExist()
        rule.onAllNodesWithText("Фасовка уточняется", substring = true)
            .onFirst().assertExists()
        rule.onAllNodesWithText("Купить ", substring = true)
            .onFirst().assertExists()
        rule.onNodeWithTag("home-open-week-recipes").performScrollTo().performClick()
        rule.onNodeWithText("День 1").assertExists()
        rule.onNodeWithText("День 7").performScrollTo().performClick()
        rule.onNodeWithText("Завтрак").assertExists()
        rule.onNodeWithText("Обед").assertExists()
        rule.onNodeWithText("Ужин").assertExists()
        rule.onNodeWithTag("home-week-used-cost")
            .assertTextContains("неизвестна", substring = true)
        rule.onNodeWithTag("home-day-used-cost")
            .assertTextContains("неизвестна", substring = true)
        rule.onNodeWithTag("home-day-used-cost-missing").assertExists()
        rule.onNodeWithText(
            "Пищевая ценность рассчитана по продуктам до приготовления и может отличаться.",
            substring = true
        ).assertExists()
        rule.onNodeWithTag("home-meal-0").performClick()
        rule.onNodeWithText("Приготовление:").assertExists()
        rule.onNodeWithText("Сохранить").assertExists()
        rule.onNodeWithText("Закрыть").performClick()
        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
    }

    @Test fun menuShowsUsedIngredientValuesSeparatelyFromWholePackageShoppingCost() {
        val pricedProfile = profile.copy(stores = setOf("Магнит"))
        val plan = com.foodplan.domain.RecipeConstructor.constructWeek(
            pricedProfile, emptyMap()) as com.foodplan.domain.PlanningResult.Success
        val selectedWeek = com.foodplan.domain.SavedWeekPlanner.capture(
            plan, pricedProfile, emptyMap(), emptyMap())
        val now = System.currentTimeMillis()
        val offers = plan.shopping.filter { it.grams > 0 }.map { need ->
            com.foodplan.domain.RetailerOffer(
                ingredientId = need.ingredient.id,
                storeName = "Магнит",
                city = pricedProfile.city,
                productName = (if (need.ingredient.id == "chicken")
                    "Филе куриной грудки"
                else need.ingredient.name) + " ${need.ingredient.packGrams} г",
                productUrl = "https://magnit.ru/product/meal-${need.ingredient.id}",
                packGrams = need.ingredient.packGrams,
                priceKopeks = 1_000L,
                observedAtEpochMs = now,
                addressSelectedByUser = true,
                availability = com.foodplan.domain.ListingAvailability.IN_STOCK,
                ratingStars = 4.5,
                reviewCount = 20
            )
        }
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                pricedProfile, emptyMap(), retailerOffers = offers,
                savedWeekSelection = selectedWeek,
                automaticCatalogReadingEnabled = false
            )
        } }
        awaitPlanSettled()

        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithText("Рецепты").performClick()

        rule.onNodeWithTag("home-week-used-cost")
            .assertTextContains(" ₽", substring = true)
        rule.onNodeWithTag("home-day-used-cost")
            .assertTextContains(" ₽", substring = true)
        // The meal card intentionally merges its child semantics for normal
        // screen-reader navigation; inspect the nested cost label explicitly.
        rule.onNodeWithTag("home-meal-used-cost-0", useUnmergedTree = true)
            .assertTextContains(" ₽", substring = true)
        rule.onNodeWithTag("home-day-used-cost-missing").assertDoesNotExist()
    }


    @Test fun zeroRetailPricesStillShowsShoppingListAndRealRecipesAtMinimumBudget() {
        val offlineProfile = profile.copy(
            budgetRub = "100", stores = setOf("Магнит"))
        rule.setContent {
            MaterialTheme {
                FoodPlanHomeScreen(offlineProfile, emptyMap(),
                    retailerOffers = emptyList(),
                    automaticCatalogReadingEnabled = false)
            }
        }
        awaitPlanSettled()
        // The entire user journey works without a single official SKU price.
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithText("Стоимость всей корзины неизвестна.",
            substring = true).assertExists()
        rule.onNodeWithTag("home-retailer-product-name-rice")
            .assertDoesNotExist()
        rule.onAllNodesWithText("Купить ", substring = true)
            .onFirst().assertExists()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithText("День 1").assertExists()
        listOf(0, 1, 2).forEach { slot ->
            rule.onNodeWithTag("home-meal-$slot").assertExists()
        }
        rule.onNodeWithTag("home-meal-1").performScrollTo().performClick()
        rule.onNodeWithText("Приготовление:").assertExists()
        rule.onNodeWithText("Другое блюдо").assertExists()
        rule.onNodeWithText("Готовить на сколько дней?").assertExists()
        rule.onNodeWithText("Закрыть").performClick()
        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
    }


    @Test fun productsScreenExplainsUnknownNeedsAndEnergyGapForLimitedBudget() {
        val lowBudgetProfile = profile.copy(
            budgetRub = "100", stores = setOf("Магнит"))
        val potatoOffer = com.foodplan.domain.RetailerOffer(
            "potato", "Магнит", "Санкт-Петербург", "Картофель 1000г",
            "https://magnit.ru/product/limited-budget-potato",
            1000, 10_000L, System.currentTimeMillis(), true,
            com.foodplan.domain.ListingAvailability.IN_STOCK, 4.5, 100
        )
        rule.setContent {
            MaterialTheme {
                FoodPlanHomeScreen(
                    lowBudgetProfile, emptyMap(),
                    retailerOffers = listOf(potatoOffer),
                    automaticCatalogReadingEnabled = false
                )
            }
        }
        awaitPlanSettled()

        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithTag("home-unknown-purchase-needs").assertExists()
        rule.onNodeWithText("Не удалось подтвердить цену или фасовку для:",
            substring = true).assertExists()
        rule.onNodeWithText("Что можно купить в пределах бюджета").assertExists()
        rule.onNodeWithTag("limited-budget-uncovered-needs").assertExists()
        rule.onNodeWithText("Потребности списка на неделю, которые не покрывает эта частичная корзина:")
            .assertExists()
        rule.onNodeWithText("Это пробел только текущей корзины;", substring=true).assertExists()
        rule.onNodeWithTag("home-limited-budget-energy-gap").assertExists()
        rule.onNodeWithText("По одной только энергии до расчётного ориентира",
            substring = true).assertExists()
        rule.onNodeWithText("В доступном наборе не представлены группы:").assertExists()
        rule.onNodeWithText("продукты с белком", substring = true).assertExists()
        rule.onNodeWithText("овощи", substring = true).assertExists()
        rule.onNodeWithTag("limited-budget-missing-food-groups").assertExists()
        rule.onNodeWithText("Это частичный набор продуктов, не полноценный рацион на 7 дней.")
            .assertExists()
    }


    @Test fun productsScreenShowsVkusvillPackPriceAndUnknownAvailability() {
        val options = profile.copy(
            budgetRub = "25000", stores = setOf("ВкусВилл"), household = "1", mealsPerDay = "2",
            cookingMinutes = "240", cookingEffort = CookingEffort.ALL_OUT,
            appliances = com.foodplan.domain.KitchenEquipment.choices.toSet()
        )
        val recipes = com.foodplan.domain.OfflineRecipes
        val breakfast = recipes.recipes.first { it.id == "breakfast_oats_apple_water" }
        val chicken = recipes.recipes.first { it.id == "main_chicken_rice_broccoli_pan" }
        val days = (0..6).map { index ->
            com.foodplan.domain.PlannedDay(index, listOf(
                com.foodplan.domain.PlannedMeal(breakfast, 1.0, recipes.nutrition(breakfast)),
                com.foodplan.domain.PlannedMeal(chicken, 1.0, recipes.nutrition(chicken))
            ))
        }
        val week = com.foodplan.domain.PlanningResult.Success(
            days, com.foodplan.domain.ShoppingAggregation.fromDays(days, 1), null, emptyList()
        )
        val saved = com.foodplan.domain.SavedWeekPlanner.capture(
            week, options, emptyMap(), emptyMap()
        )
        val offer = com.foodplan.domain.RetailerOffer(
            "oats", "ВкусВилл", "Санкт-Петербург", "Хлопья овсяные 400 г",
            "https://vkusvill.ru/goods/khlopya-ovsyanye-64315/",
            400, 6_500L, System.currentTimeMillis(), false,
            com.foodplan.domain.ListingAvailability.UNKNOWN
        )
        rule.setContent {
            MaterialTheme {
                FoodPlanHomeScreen(
                    options, emptyMap(), retailerOffers = listOf(offer),
                    savedWeekSelection = saved,
                    automaticCatalogReadingEnabled = false
                )
            }
        }
        awaitPlanSettled()

        rule.onNodeWithTag("home-retailer-product-name-oats").performScrollTo().assertExists()
        rule.onNodeWithTag("home-retailer-unknown-stock-oats").performScrollTo().assertExists()
        rule.onNodeWithText("Цена каталога; наличие в магазине неизвестно.")
            .performScrollTo().assertExists()
        rule.onNodeWithText("уп. по 400 г", substring = true).performScrollTo().assertExists()
    }

    @Test fun manualPriceEditorStaysWithIngredientWhenQuoteChangesShoppingOrder() {
        val pricedProfile = profile.copy(
            stores = setOf("Магнит", "Пятёрочка"), maxStoreVisits = 2,
            budgetRub = "25000"
        )
        val base = com.foodplan.domain.RecipeConstructor.constructWeek(
            pricedProfile, emptyMap()
        ) as com.foodplan.domain.PlanningResult.Success
        val captured = com.foodplan.domain.SavedWeekPlanner.capture(
            base, pricedProfile, emptyMap(), emptyMap()
        )
        val pinnedWeek = captured.copy(mealsByDay = captured.mealsByDay.map { day ->
            day.map { it.copy(isPinned = true) }
        })
        val now = System.currentTimeMillis()
        val initialOffers = base.shopping.filter {
            it.grams > 0 && it.ingredient.packGrams != null
        }.map { need ->
            val packGrams = requireNotNull(need.ingredient.packGrams)
            com.foodplan.domain.RetailerOffer(
                ingredientId = need.ingredient.id,
                storeName = "Пятёрочка",
                city = pricedProfile.city,
                productName = "${need.ingredient.name} $packGrams г",
                productUrl = "https://5ka.ru/product/compose-row-${need.ingredient.id}",
                packGrams = packGrams,
                priceKopeks = 50_000L,
                observedAtEpochMs = now,
                addressSelectedByUser = true
            )
        }
        val chickenNeed = requireNotNull(base.shopping.firstOrNull {
            it.ingredient.id == "chicken" && it.grams > 0
        })
        val chickenPack = requireNotNull(chickenNeed.ingredient.packGrams)
        val initialChickenOffer = com.foodplan.domain.RetailerOffer(
            ingredientId = "chicken",
            storeName = "Магнит",
            city = pricedProfile.city,
            productName = "Филе куриной грудки $chickenPack г",
            productUrl = "https://magnit.ru/product/compose-row-chicken",
            packGrams = chickenPack,
            priceKopeks = 10_000L,
            observedAtEpochMs = now,
            addressSelectedByUser = true
        )
        val updatedMagnetOffers = base.shopping.filter {
            it.grams > 0 && it.ingredient.packGrams != null
        }.map { need ->
            val packGrams = requireNotNull(need.ingredient.packGrams)
            com.foodplan.domain.RetailerOffer(
                ingredientId = need.ingredient.id,
                storeName = "Магнит",
                city = pricedProfile.city,
                productName = "${need.ingredient.name} $packGrams г",
                productUrl = "https://magnit.ru/product/compose-row-updated-${need.ingredient.id}",
                packGrams = packGrams,
                priceKopeks = 50_000L,
                observedAtEpochMs = now,
                addressSelectedByUser = true
            )
        }
        val updatedChickenOffer = initialChickenOffer.copy(
            storeName = "Пятёрочка",
            productUrl = "https://5ka.ru/product/compose-row-chicken-updated"
        )
        val rowIds = base.shopping.filter { it.grams > 0 }
            .map { it.ingredient.id }

        fun currentRowOrder(): List<String> = rowIds.mapNotNull { id ->
            runCatching {
                id to rule.onNodeWithTag("home-shopping-ingredient-$id")
                    .fetchSemanticsNode().boundsInRoot.top
            }.getOrNull()
        }.sortedBy { it.second }.map { it.first }

        rule.setContent {
            var offers by remember { mutableStateOf(initialOffers) }
            MaterialTheme {
                Column(Modifier.fillMaxSize()) {
                    Button(
                        onClick = {
                            offers = updatedMagnetOffers + updatedChickenOffer
                        },
                        modifier = Modifier.testTag("home-trigger-retailer-row-reorder")
                    ) { androidx.compose.material3.Text("Обновить цены магазинов") }
                    Box(Modifier.weight(1f)) {
                        FoodPlanHomeScreen(
                            pricedProfile, emptyMap(),
                            retailerOffers = offers + initialChickenOffer,
                            savedWeekSelection = pinnedWeek,
                            automaticCatalogReadingEnabled = false
                        )
                    }
                }
            }
        }
        awaitPlanSettled()
        rule.onNodeWithTag("home-toggle-manual-price-chicken")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-manual-price-chicken")
            .performScrollTo().performTextReplacement("123.45")
        rule.onNodeWithTag("home-manual-price-chicken")
            .assertTextContains("123.45", substring = true)
        val beforeOrder = currentRowOrder()

        rule.onNodeWithTag("home-trigger-retailer-row-reorder").performClick()
        rule.waitUntil(timeoutMillis = 30_000) {
            currentRowOrder().let { it.isNotEmpty() && it != beforeOrder }
        }
        val afterOrder = currentRowOrder()
        assertTrue("The live quote update must actually reorder grocery rows",
            beforeOrder != afterOrder)
        rule.onNodeWithTag("home-manual-price-chicken").performScrollTo()
            .assertTextContains("123.45", substring = true)
    }

    @Test fun actualProductsScreenAutomaticallyReadsPriceAndShowsPackCount() {
        // A full UI integration test: no tap-to-scan, no special catalog tab,
        // no AI and no live retailer dependency. The adapter parsing and
        // robots protocol have separate fixture-based Android tests.
        val options = profile.copy(stores = setOf("Магнит"), budgetRub = "63218")
        val observedOffers = mutableStateOf(emptyList<com.foodplan.domain.RetailerOffer>())
        val networkPasses = AtomicInteger(0)
        rule.setContent {
            MaterialTheme {
                FoodPlanHomeScreen(
                    options, emptyMap(),
                    retailerOffers = observedOffers.value,
                    onSaveRetailerOffer = { offer ->
                        observedOffers.value =
                            observedOffers.value.filterNot { it.ingredientId == offer.ingredientId } +
                                offer
                    },
                    automaticPriceSource = { shopping, city ->
                        networkPasses.incrementAndGet()
                        val rice = shopping.firstOrNull { it.ingredient.id == "rice" }
                            ?: error("Seven-day fixture must include rice")
                        val product = com.foodplan.domain.ObservedProduct(
                            "Рис длиннозерный 800г",
                            requireNotNull(MagnitKnownProductPaths.urlFor("rice")),
                            800, 4999L
                        )
                        MagnitAutoPriceResult(
                            observations = listOf(com.foodplan.domain.RetailProductEvidence(
                                product, "Магнит", city, System.currentTimeMillis(), false)),
                            requestedCount = shopping.size,
                            unavailableIngredientIds = shopping.map {
                                it.ingredient.id
                            }.filter { it != rice.ingredient.id }.toSet(),
                            message = "Неполные цены",
                            sourceAccessBlocked = false
                        )
                    }
                )
            }
        }
        rule.waitUntil(timeoutMillis = 45_000) {
            observedOffers.value.any { it.ingredientId == "rice" }
        }
        rule.onNodeWithTag("home-auto-price-status").assertExists()
        rule.onNodeWithTag("home-retailer-price-freshness-rice")
            .assertTextContains("наблюдалась", substring = true)
        rule.onNodeWithTag("home-retailer-product-name-rice")
            .assertTextContains("Рис длиннозерный 800г", substring = true)
        rule.onAllNodesWithText("уп. по 800 г", substring = true).onFirst().assertExists()
        rule.onNodeWithTag("home-magnit-prices").assertDoesNotExist()
        rule.runOnIdle {
            org.junit.Assert.assertTrue("The built-in price adapter must run",
                networkPasses.get() >= 1)
            org.junit.Assert.assertEquals(4999L,
                observedOffers.value.single { it.ingredientId == "rice" }.priceKopeks)
        }
    }

    @Test fun otherSelectedStoreNeverInheritsMagnitPricesOrPretendsToHaveAdapter() {
        val requested = profile.copy(stores = setOf("Пятёрочка"))
        val now = System.currentTimeMillis()
        val unsafeMagnit = com.foodplan.domain.RetailerOffer(
            "rice","Магнит","Санкт-Петербург","Рис длиннозерный 800г",
            requireNotNull(MagnitKnownSkuCatalog.urlFor("rice")),
            800,4999L,now,false
        )
        rule.setContent {
            MaterialTheme {
                FoodPlanHomeScreen(
                    requested, emptyMap(), retailerOffers = listOf(unsafeMagnit),
                    automaticCatalogReadingEnabled = false)
            }
        }
        awaitPlanSettled()
        rule.onNodeWithTag("home-retailer-price-not-supported").assertExists()
        rule.onNodeWithText("Автоматическое чтение цен для магазина «Пятёрочка» пока",
            substring = true).assertExists()
        rule.onNodeWithText("Стоимость всей корзины неизвестна.",
            substring = true).assertExists()
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
    }

    @Test fun selectedLentaBranchFeedsOnlyItsTypedPackQuoteIntoGroceries() {
        val lentaProfile = profile.copy(stores = setOf("Лента"))
        val branch = SelectedLentaStore(704, "0704", "Санкт-Петербург",
            "пр-т Юрия Гагарина 71 лит.А")
        val saved = mutableStateOf(emptyList<com.foodplan.domain.RetailerOffer>())
        val live = LentaPublicSearchResult(
            productsByIngredient = mapOf("oats" to listOf(LentaPublicProduct(
                ingredientId = "oats", id = 32248,
                name = "Хлопья овсяные ЯСНО СОЛНЫШКО, 500г",
                url = "https://lenta.com/product/hlopya-ovsyanye-500g-32248/",
                packageGrams = 500, priceKopeks = 4_999, stock = 6
            ))),
            queriedIngredients = 1,
            totalIngredients = 1,
            complete = true,
            message = null,
            selectedStoreAliasId = 704
        )
        rule.setContent {
            MaterialTheme {
                FoodPlanHomeScreen(
                    lentaProfile,
                    emptyMap(),
                    retailerOffers = saved.value,
                    selectedLentaStore = branch,
                    onSaveRetailerOffer = { offer ->
                        saved.value = saved.value.filterNot { it.productUrl == offer.productUrl } + offer
                    },
                    automaticCatalogReadingEnabled = true,
                    lentaSearchSource = { _, _, aliasId ->
                        assertEquals(704L, aliasId)
                        live
                    }
                )
            }
        }
        awaitPlanSettled()
        rule.waitUntil(timeoutMillis = 45_000) {
            saved.value.any { it.storeName == "Лента" && it.storeLocationId == "704" }
        }
        rule.onNodeWithTag("home-lenta-search-complete")
            .assertTextContains("точной массой и ценой", substring = true)
        rule.onNodeWithTag("home-lenta-price-status")
            .assertTextContains("выбранного магазина Ленты", substring = true)
        rule.runOnIdle {
            assertEquals(4_999L, saved.value.single { it.storeName == "Лента" }.priceKopeks)
        }
    }

    @Test fun selectedLentaBranchShowsWeightSaleQuantumWithoutCallingItAPack() {
        val lentaProfile = profile.copy(stores = setOf("Лента"))
        val branch = SelectedLentaStore(704, "0704", "Санкт-Петербург", "ТК704")
        val saved = mutableStateOf(emptyList<com.foodplan.domain.RetailerOffer>())
        val live = LentaPublicSearchResult(
            productsByIngredient = mapOf("apple" to listOf(LentaPublicProduct(
                ingredientId = "apple", id = 305270,
                name = "Яблоки Гала, весовые",
                url = "https://lenta.com/product/yabloki-gala-ves-305270/",
                packageGrams = null, priceKopeks = 8_399, stock = 80
            ))),
            queriedIngredients = 1,
            totalIngredients = 1,
            complete = true,
            message = null,
            selectedStoreAliasId = 704,
            weighedProducts = listOf(LentaWeightedProduct(
                ingredientId = "apple", id = 305270,
                name = "Яблоки Гала, весовые",
                url = "https://lenta.com/product/yabloki-gala-ves-305270/",
                packGrams = 700, priceKopeks = 8_399,
                minimumPacks = 1, maximumPacks = 80, stock = 80
            ))
        )
        rule.setContent {
            MaterialTheme {
                FoodPlanHomeScreen(
                    lentaProfile,
                    emptyMap(),
                    retailerOffers = saved.value,
                    selectedLentaStore = branch,
                    onSaveRetailerOffer = { offer ->
                        saved.value = saved.value.filterNot { it.productUrl == offer.productUrl } + offer
                    },
                    automaticCatalogReadingEnabled = true,
                    lentaSearchSource = { _, _, aliasId ->
                        assertEquals(704L, aliasId)
                        live
                    }
                )
            }
        }
        awaitPlanSettled()
        rule.waitUntil(timeoutMillis = 45_000) {
            saved.value.any { it.massEvidence == RetailerOfferMassEvidence.FIRST_PARTY_PRODUCT_DETAILS }
        }
        rule.onNodeWithTag("home-retailer-product-name-apple").performScrollTo()
            .assertTextContains("Яблоки Гала", substring = true)
        rule.onNodeWithTag("home-retailer-quantity-apple").performScrollTo()
            .assertTextContains("× 700 г", substring = true)
        rule.onAllNodesWithText("уп. по 700 г", substring = true).assertCountEquals(0)
    }

    @Test fun selectedLentaBranchShowsUnitPricesAndSourceBackedPackEstimates() {
        val lentaProfile = profile.copy(stores = setOf("Лента"))
        val branch = SelectedLentaStore(704, "0704", "Санкт-Петербург", "ТК704")
        val live = LentaPublicSearchResult(
            productsByIngredient = mapOf(
                "egg" to listOf(LentaPublicProduct(
                    ingredientId = "egg", id = 601,
                    name = "Яйцо куриное 365 ДНЕЙ С1, 10шт",
                    url = "https://lenta.com/product/egg-601/",
                    packageGrams = null, priceKopeks = 8_499, stock = 3,
                    purchasePack = PurchasePack(PurchaseUnit.PIECE, 10)
                )),
                "oil" to listOf(LentaPublicProduct(
                    ingredientId = "oil", id = 602,
                    name = "Масло подсолнечное ЛЕНТА, 900мл",
                    url = "https://lenta.com/product/oil-602/",
                    packageGrams = null, priceKopeks = 14_999, stock = 12,
                    purchasePack = PurchasePack(PurchaseUnit.MILLILITRE, 900)
                ))
            ),
            queriedIngredients = 2,
            totalIngredients = 2,
            complete = true,
            message = null,
            selectedStoreAliasId = 704
        )
        rule.setContent {
            MaterialTheme {
                FoodPlanHomeScreen(
                    lentaProfile,
                    emptyMap(),
                    selectedLentaStore = branch,
                    automaticCatalogReadingEnabled = true,
                    lentaSearchSource = { _, _, aliasId ->
                        assertEquals(704L, aliasId)
                        live
                    }
                )
            }
        }
        awaitPlanSettled()
        rule.waitUntil(timeoutMillis = 45_000) {
            rule.onAllNodesWithTag("home-lenta-unit-pack-price-egg")
                .fetchSemanticsNodes().isNotEmpty()
        }

        rule.onNodeWithTag("home-lenta-unit-pack-price-egg").performScrollTo()
            .assertTextContains("10 шт", substring = true)
            .assertTextContains("84.99 ₽", substring = true)
        rule.onNodeWithTag("home-lenta-unit-pack-price-oil").performScrollTo()
            .assertTextContains("900 мл", substring = true)
            .assertTextContains("149.99 ₽", substring = true)
        rule.onNodeWithTag("home-lenta-unit-pack-price-egg")
            .assertTextContains("не включена", substring = true)

        // A public physical-pack price can be translated only through the
        // existing source-backed egg/oil quantity model. Keep this line an
        // advisory range, separate from the exact weekly basket total.
        rule.onNodeWithTag("home-lenta-modeled-unit-estimate-egg").performScrollTo()
            .assertTextContains("Ориентир по источникам", substring = true)
            .assertTextContains("уп.", substring = true)
            .assertTextContains("модель", substring = true)
        rule.onNodeWithTag("home-lenta-modeled-unit-estimate-oil").performScrollTo()
            .assertTextContains("Ориентир по источникам", substring = true)
            .assertTextContains("уп.", substring = true)
            .assertTextContains("модель", substring = true)
    }

    @Test fun replacementShowsExistingGroceriesAndRecalculatedNewItems() {
        rule.setContent {
            MaterialTheme {
                FoodPlanHomeScreen(profile, emptyMap(), retailerOffers = emptyList(),
                    automaticCatalogReadingEnabled = false)
            }
        }
        awaitPlanSettled()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-meal-1").performScrollTo().performClick()
        rule.onNodeWithText("Другое блюдо").performClick()
        rule.waitForIdle()
        // Dialog content is scrollable; verify its stable interaction node.
        rule.onAllNodesWithTag("home-feedback-COOKED").assertCountEquals(0)
        rule.onNodeWithTag("home-replacement-products").assertExists()
        rule.onNodeWithTag("home-replacement-products").assertExists()
        rule.onNodeWithTag("home-replacement-products").assertExists()
        rule.onNodeWithText("Выберите продукты из покупок или того, что есть дома:").assertExists()
        rule.onNodeWithText("К рецепту").assertExists()
        rule.onAllNodesWithText("Уже в списке:", substring = true)
            .onFirst().performScrollTo().assertExists()
        rule.onAllNodesWithText("Бюджетная проверка учитывает доступные цены: " +
            "полную сумму определить нельзя: найдены не все цены",
            substring = true).onFirst().performScrollTo().assertExists()
    }

    @Test fun freshUserEstimateReachesIndividualReplacementBudgetPreview() {
        val nonComparablePackages = setOf("banana", "egg", "oil", "chickpeas")
        val comparableIngredients = com.foodplan.domain.OfflineRecipes.ingredients.values
            .filter { it.packGrams > 0 && it.id !in nonComparablePackages }
        val scope = "${profile.city}|${profile.stores.single()}|"
        val savedAt = System.currentTimeMillis()
        // Deliberately high synthetic user estimates make the preview's
        // known subtotal exceed budget without posing as live retailer data.
        val scopedPrices = comparableIngredients.associate { "${scope}${it.id}" to 10_000_000L }
        val scopedPacks = comparableIngredients.associate { "${scope}${it.id}" to it.packGrams }
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile, emptyMap(),
                manualPrices = scopedPrices,
                manualPricePackGrams = scopedPacks,
                manualPriceUpdatedAtEpochMs = scopedPrices.keys.associateWith { savedAt },
                automaticCatalogReadingEnabled = false
            )
        } }
        awaitPlanSettled()

        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-meal-1").performScrollTo().performClick()
        rule.onNodeWithText("Другое блюдо").performClick()
        rule.onAllNodesWithText(
            "Бюджетная проверка учитывает пользовательские оценки: уже выше лимита",
            substring = true
        ).onFirst().performScrollTo().assertExists()
    }

    @Test fun offlineReplacementRecalculatesAndRestoresEntireShoppingWeek() {
        // One end-to-end Android UI scenario: recipes and grocery math work
        // with zero retailer prices, zero network calls, and no generative AI.
        val baseline = com.foodplan.domain.RecipeConstructor.constructWeek(
            profile, emptyMap()) as com.foodplan.domain.PlanningResult.Success
        val previews = com.foodplan.domain.RecipeConstructor.suggestReplacements(
            profile, emptyMap(), baseline, 0, 1, CookingEffort.ALL_OUT)
        val selected = previews.firstOrNull { it.previewShopping != baseline.shopping }
            ?: throw AssertionError("Fixture must contain a real basket-changing replacement")
        val persisted = mutableStateOf<SavedWeekSelection?>(null)
        val recreation = mutableIntStateOf(0)
        rule.setContent { MaterialTheme {
            key(recreation.intValue) {
                FoodPlanHomeScreen(profile, emptyMap(),
                    retailerOffers = emptyList(),
                    automaticCatalogReadingEnabled = false,
                    savedWeekSelection = persisted.value,
                    onSaveWeekSelection = { selected, completed ->
                        persisted.value = selected
                        // Completely discard Compose state, as at a fresh entry.
                        recreation.intValue++
                        completed(true)
                    }
                )
            }
        } }
        awaitPlanSettled()

        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-meal-1").performScrollTo().performClick()
        rule.onNodeWithText("Другое блюдо").performClick()
        rule.onNodeWithTag("home-replacement-${selected.recipe.id}")
            .performScrollTo().performClick()
        rule.waitForIdle()

        rule.runOnIdle {
            val saved = requireNotNull(persisted.value) {
                "Applying replacement must persist the changed seven-day selection"
            }
            val rebuilt = com.foodplan.domain.SavedWeekPlanner.restore(
                profile, emptyMap(), emptyMap(), baseline, saved
            ) as com.foodplan.domain.PlanningResult.Success
            org.junit.Assert.assertEquals(7, rebuilt.days.size)
            org.junit.Assert.assertEquals(21, rebuilt.days.sumOf { it.meals.size })
            org.junit.Assert.assertEquals(selected.recipe.id,
                rebuilt.days[0].meals[1].recipe.id)
            org.junit.Assert.assertEquals(selected.previewShopping, rebuilt.shopping)
            org.junit.Assert.assertNotEquals(baseline.shopping, rebuilt.shopping)
            org.junit.Assert.assertEquals(
                com.foodplan.domain.ShoppingAggregation.fromDays(rebuilt.days, 2),
                rebuilt.shopping)
        }

        // After a full composable recreation the ordinary Products screen,
        // not a technical debug tab, still renders the updated basket.
        awaitPlanSettled()
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithText("Стоимость всей корзины неизвестна.",
            substring = true).assertExists()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onAllNodesWithText(selected.recipe.name).onFirst().assertExists()
    }

    @Test fun actualHomeReplacementFiltersByChosenProductsAndRemembersFavorites() {
        val starting = com.foodplan.domain.RecipeConstructor.constructWeek(
            profile, emptyMap()) as com.foodplan.domain.PlanningResult.Success
        val first = com.foodplan.domain.RecipeConstructor.suggestReplacements(
            profile, emptyMap(), starting, 0, 1, CookingEffort.ALL_OUT
        ).first()
        val connectedProduct = first.reusedIngredientIds.first()
        val favorites = mutableStateOf(emptySet<String>())
        rule.setContent { MaterialTheme {
            FoodPlanHomeScreen(
                profile, emptyMap(), automaticCatalogReadingEnabled = false,
                favoriteRecipeIds = favorites.value,
                onSetRecipeFavorite = { id, value ->
                    favorites.value = if (value) favorites.value + id
                        else favorites.value - id
                }
            )
        } }
        awaitPlanSettled()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-meal-1").performScrollTo().performClick()
        rule.onNodeWithText("Другое блюдо").performClick()
        rule.waitForIdle()
        // Dialog content is scrollable; verify its stable interaction node.
        rule.onNodeWithTag("home-replacement-products").assertExists()
        rule.onNodeWithTag("home-replacement-products").assertExists()
        rule.onNodeWithTag("home-favorite-${first.recipe.id}")
            .performScrollTo().performClick()
        rule.runOnIdle {
            org.junit.Assert.assertTrue(first.recipe.id in favorites.value)
        }
        rule.onNodeWithTag("home-replacement-products").assertExists()
        rule.onNodeWithTag("home-replacement-product-$connectedProduct")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-replacement-products").assertExists()
        rule.onNodeWithTag("home-replacement-${first.recipe.id}")
            .performScrollTo().assertExists()
        rule.onNodeWithText("Сбросить выбор продуктов").performClick()
        rule.onNodeWithText("Подбираем из недельных покупок и продуктов дома",
            substring = true).assertExists()
    }

}
