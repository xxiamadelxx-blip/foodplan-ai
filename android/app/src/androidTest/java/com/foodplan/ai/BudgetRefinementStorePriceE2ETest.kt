package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.foodplan.domain.BudgetBasketOptimizer
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.PlannedDay
import com.foodplan.domain.PlannedMeal
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.ShoppingAggregation
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Exercises fresh user price → budget refiner → saved week in the real app. */
@RunWith(AndroidJUnit4::class)
class BudgetRefinementStorePriceE2ETest {
    @get:Rule val rule = createComposeRule()

    @Test fun priceEnteredInShoppingUiRefinesUnlockedMealsAndKeepsPinnedMeal() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(
            target, "foodplan-user-price-budget-refinement"
        )
        val profile = FoodProfile(
            age = "34", heightCm = "170", weightKg = "70", budgetRub = "2500",
            city = "Санкт-Петербург", stores = setOf("Магнит"), household = "1",
            mealsPerDay = "2", cookingMinutes = "240",
            cookingEffort = CookingEffort.ALL_OUT,
            appliances = com.foodplan.domain.KitchenEquipment.choices.toSet()
        )
        val recipes = OfflineRecipes
        val breakfast = recipes.recipes.first { it.id == "breakfast_oats_apple_water" }
        val chicken = recipes.recipes.first { it.id == "main_chicken_rice_broccoli_pan" }
        val initialDays = (0..6).map { day ->
            PlannedDay(day, listOf(
                PlannedMeal(breakfast, 1.0, recipes.nutrition(breakfast)),
                PlannedMeal(chicken, 1.0, recipes.nutrition(chicken))
            ))
        }
        val initialPlan = PlanningResult.Success(
            initialDays,
            ShoppingAggregation.fromDays(initialDays, 1),
            null,
            emptyList()
        )
        val captured = SavedWeekPlanner.capture(initialPlan, profile, emptyMap(), emptyMap())
        val pinnedStart = captured.copy(mealsByDay = captured.mealsByDay.mapIndexed { day, meals ->
            meals.mapIndexed { slot, meal ->
                if (day == 0 && slot == 0) meal.copy(isPinned = true) else meal
            }
        })

        // These are synthetic user-estimate fixtures, not observed market prices.
        // Leave the chicken pack unpriced until the user enters it in the app.
        val excludedFromGramPricing = setOf("banana", "egg", "oil", "chickpeas", "chicken")
        val fixturePrices = recipes.ingredients.values.filterNot {
            it.id in excludedFromGramPricing
        }.associate { it.id to 100L }
        val fixturePacks = recipes.ingredients.values.filterNot {
            it.id in excludedFromGramPricing
        }.associate { it.id to it.packGrams }
        runBlocking {
            store.save(profile)
            fixturePrices.forEach { (ingredientId, priceKopeks) ->
                store.saveManualPrice(
                    profile.city, "Магнит", ingredientId, priceKopeks,
                    requireNotNull(fixturePacks[ingredientId])
                )
            }
            store.saveWeekSelection(pinnedStart)
        }

        val now = System.currentTimeMillis()
        val beforeQuote = BudgetBasketOptimizer.choose(
            initialPlan.shopping, emptyList(), profile.city, "Магнит", 2500L, now,
            fixturePrices, fixturePacks
        )
        assertNull("Before the chicken price, budget fit must remain unknown",
            beforeQuote.fitsBudget)
        assertEquals(7, pinnedStart.mealsByDay.count { day ->
            day.any { it.recipeId == chicken.id }
        })

        rule.setContent {
            MaterialTheme {
                FoodPlanApp(store, automaticCatalogReadingEnabled = false)
            }
        }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        val originalSnapshot = FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "the seeded week before adding the chicken price"
        ) { it.savedWeekSelection == pinnedStart }
        assertEquals(pinnedStart, originalSnapshot.savedWeekSelection)

        // Save the selected store through the production shopping editor, then
        // enter a deliberately high user estimate for the chicken pack.
        rule.onNodeWithTag("home-edit-shopping").performScrollTo().performClick()
        rule.onNodeWithTag("home-save-shopping-choices")
            .performScrollTo().performClick()
        FoodPlanFlowTestSupport.awaitText(rule, "Настройки покупок сохранены")
        rule.onNodeWithTag("home-toggle-manual-price-chicken")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-manual-price-chicken")
            .performScrollTo().performTextReplacement("1500.00")
        val chickenPackGrams = requireNotNull(recipes.ingredients["chicken"]).packGrams
        rule.onNodeWithTag("home-manual-pack-chicken")
            .performScrollTo().performTextReplacement(chickenPackGrams.toString())
        rule.onNodeWithTag("home-save-manual-price-chicken")
            .performScrollTo().performClick()
        FoodPlanFlowTestSupport.awaitText(
            rule, "Сохранили вашу цену и фасовку", substring = true
        )

        val priceKey = "${profile.city}|Магнит|chicken"
        val observation = FoodPlanFlowTestSupport.observeSnapshots(store)
        try {
            assertTrue("DataStore observer should receive its initial state",
                observation.awaitInitial())
            rule.waitUntil(timeoutMillis = 90_000) {
                val snapshot = observation.latest.get() ?: return@waitUntil false
                snapshot.manualPrices[priceKey] == 150_000L &&
                    snapshot.manualPricePackGrams[priceKey] == chickenPackGrams &&
                    snapshot.savedWeekSelection?.mealsByDay != pinnedStart.mealsByDay
            }
        } finally {
            observation.cancel()
        }

        val refinedSnapshot = requireNotNull(observation.latest.get())
        val refinedSelection = requireNotNull(refinedSnapshot.savedWeekSelection)
        assertEquals("The pinned meal must survive automatic budget changes",
            breakfast.id, refinedSelection.mealsByDay[0][0].recipeId)
        assertTrue("The pinned flag must remain saved",
            refinedSelection.mealsByDay[0][0].isPinned)
        val changedUnlockedMeals = refinedSelection.mealsByDay.indices.sumOf { day ->
            refinedSelection.mealsByDay[day].indices.count { slot ->
                !(day == 0 && slot == 0) &&
                    refinedSelection.mealsByDay[day][slot].recipeId !=
                    pinnedStart.mealsByDay[day][slot].recipeId
            }
        }
        assertTrue("The high price must change at least one unlocked meal",
            changedUnlockedMeals > 0)
        assertNotEquals("Unpinned choices should differ after the cost change",
            pinnedStart.mealsByDay.map { day -> day.map { it.recipeId } },
            refinedSelection.mealsByDay.map { day -> day.map { it.recipeId } })

        val rebuilt = requireNotNull(
            com.foodplan.domain.SavedWeekPlanner.restore(
                refinedSnapshot.profile, refinedSnapshot.tasteVotes,
                refinedSnapshot.pantryGrams,
                com.foodplan.domain.RecipeConstructor.constructWeek(
                    refinedSnapshot.profile, refinedSnapshot.tasteVotes,
                    refinedSnapshot.pantryGrams,
                    favoriteRecipeIds = refinedSnapshot.favoriteRecipeIds,
                    feedback = refinedSnapshot.recipeFeedback
                ),
                refinedSelection
            ) as? PlanningResult.Success
        )
        assertEquals("The saved meal choices must rebuild the shopping list",
            ShoppingAggregation.fromDays(rebuilt.days, 1, refinedSnapshot.pantryGrams),
            rebuilt.shopping)
        val allPrices = fixturePrices + ("chicken" to 150_000L)
        val allPacks = fixturePacks + ("chicken" to chickenPackGrams)
        val expensiveOriginalQuote = BudgetBasketOptimizer.choose(
            initialPlan.shopping, emptyList(), profile.city, "Магнит", 2500L,
            System.currentTimeMillis(), allPrices, allPacks
        )
        assertEquals("The entered estimate makes the original basket exceed budget",
            false, expensiveOriginalQuote.fitsBudget)
        val afterQuote = BudgetBasketOptimizer.choose(
            rebuilt.shopping, emptyList(), profile.city, "Магнит", 2500L,
            System.currentTimeMillis(), allPrices, allPacks
        )
        assertTrue("A changed plan must reduce the known weekly basket subtotal",
            afterQuote.estimatedTotalKopeks < expensiveOriginalQuote.estimatedTotalKopeks)
        assertTrue("Optimization must not introduce new unknown purchase needs",
            (beforeQuote.missingIngredientIds.toSet() - setOf("chicken"))
                .containsAll(afterQuote.missingIngredientIds))

        FoodPlanFlowTestSupport.awaitTag(rule, "home-budget-auto-refined")
        rule.onNodeWithTag("home-budget-auto-refined").assertExists()
        rule.onNodeWithTag("home-manual-quote-chicken")
            .assertTextContains("Оценка по вашей цене", substring = true)
    }


    @Test fun addingCheaperSelectedStoreReassignsQuoteAndKeepsPinnedPlan() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(
            target, "foodplan-store-selection-price-scope"
        )
        val profile = FoodProfile(
            age = "34", heightCm = "170", weightKg = "70", budgetRub = "2500",
            city = "Санкт-Петербург", stores = setOf("Магнит"),
            maxStoreVisits = 1, household = "1", mealsPerDay = "2",
            cookingMinutes = "240", cookingEffort = CookingEffort.ALL_OUT,
            appliances = com.foodplan.domain.KitchenEquipment.choices.toSet()
        )
        val recipes = OfflineRecipes
        val breakfast = recipes.recipes.first { it.id == "breakfast_oats_apple_water" }
        val chicken = recipes.recipes.first { it.id == "main_chicken_rice_broccoli_pan" }
        val initialDays = (0..6).map { day ->
            PlannedDay(day, listOf(
                PlannedMeal(breakfast, 1.0, recipes.nutrition(breakfast)),
                PlannedMeal(chicken, 1.0, recipes.nutrition(chicken))
            ))
        }
        val initialPlan = PlanningResult.Success(
            initialDays, ShoppingAggregation.fromDays(initialDays, 1), null, emptyList()
        )
        val capturedWeek = SavedWeekPlanner.capture(
            initialPlan, profile, emptyMap(), emptyMap()
        )
        val fixedWeek = capturedWeek.copy(
            mealsByDay = capturedWeek.mealsByDay.map { day ->
                day.map { it.copy(isPinned = true) }
            }
        )
        // These are synthetic user-estimate fixtures, not observed market prices.
        // Leave physical-unit items without gram-equivalent prices.
        val notComparableByMass = setOf("banana", "egg", "oil", "chickpeas")
        val pricedNeeds = initialPlan.shopping.filterNot {
            it.ingredient.id in notComparableByMass
        }
        runBlocking {
            store.save(profile)
            pricedNeeds.forEach { need ->
                store.saveManualPrice(
                    profile.city, "Магнит", need.ingredient.id, 50_000L,
                    need.ingredient.packGrams
                )
                store.saveManualPrice(
                    profile.city, "Пятёрочка", need.ingredient.id,
                    if (need.ingredient.id == "chicken") 10_000L else 100_000L,
                    need.ingredient.packGrams
                )
            }
            store.saveWeekSelection(fixedWeek)
        }

        rule.setContent {
            MaterialTheme { FoodPlanApp(store, automaticCatalogReadingEnabled = false) }
        }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        val beforeSnapshot = FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "the Magnet-only scoped-price week"
        ) {
            it.profile.stores == setOf("Магнит") &&
                it.savedWeekSelection == fixedWeek
        }
        assertEquals(fixedWeek, beforeSnapshot.savedWeekSelection)
        FoodPlanFlowTestSupport.awaitTag(rule, "home-manual-quote-chicken")
        rule.onNodeWithTag("home-manual-quote-chicken")
            .assertTextContains("Оценка по вашей цене", substring = true)
        assertTrue("The single selected store should supply a visible quote",
            rule.onAllNodesWithText("Магазин: Магнит")
                .fetchSemanticsNodes().isNotEmpty())

        // Confirm that the inline editor accepts a value before entering the
        // store configuration form. That form replaces the grocery list, so
        // unsaved text is intentionally not expected to survive leaving it.
        rule.onNodeWithTag("home-toggle-manual-price-chicken")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-manual-price-chicken")
            .performScrollTo().performTextReplacement("123.45")
        rule.onNodeWithTag("home-manual-price-chicken")
            .assertTextContains("123.45", substring = true)

        fun chickenQuoteText(): String =
            rule.onNodeWithTag("home-manual-quote-chicken")
                .fetchSemanticsNode().config[SemanticsProperties.Text]
                .joinToString(" ") { it.text }
        val magnetQuote = chickenQuoteText()

        rule.onNodeWithTag("home-edit-shopping").performScrollTo().performClick()
        // GroceryStoreChoices index 0 is Пятёрочка; add it to the saved chain set.
        rule.onNodeWithTag("home-store-choice-0").performScrollTo().performClick()
        // Permit both stores so the optimizer can assign chicken to the cheap
        // Пятёрочка and the remaining basket to Магнит, reordering grocery rows.
        rule.onNodeWithTag("home-max-store-visits-2").performScrollTo().performClick()
        rule.onNodeWithTag("home-save-shopping-choices")
            .performScrollTo().performClick()
        FoodPlanFlowTestSupport.awaitText(rule, "Настройки покупок сохранены")

        val updatedSnapshot = FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "both selected stores after saving"
        ) {
            it.profile.stores == setOf("Магнит", "Пятёрочка") &&
                it.savedWeekSelection == fixedWeek
        }
        assertEquals("Changing the store set must not rewrite pinned meals",
            fixedWeek, updatedSnapshot.savedWeekSelection)
        FoodPlanFlowTestSupport.awaitTag(rule, "home-multistore-assignment")
        rule.onNodeWithTag("home-multistore-assignment")
            .assertTextContains("Пятёрочка", substring = true)
        rule.waitUntil(timeoutMillis = 30_000) {
            runCatching { chickenQuoteText() }.getOrNull()?.let {
                it.isNotBlank() && it != magnetQuote
            } == true
        }
        val multiStoreQuote = chickenQuoteText()
        assertNotEquals("The selected-store quote must use the cheaper scoped price",
            magnetQuote, multiStoreQuote)
        rule.onNodeWithTag("home-manual-quote-chicken")
            .assertTextContains("Оценка по вашей цене", substring = true)
        assertTrue("The cheaper selected store should supply the changed quote",
            rule.onAllNodesWithText("Магазин: Пятёрочка")
                .fetchSemanticsNodes().isNotEmpty())
    }

    @Test fun switchingToUnsupportedStoreKeepsMagnetEstimateUnknown() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(
            target, "foodplan-unsupported-store-price-scope"
        )
        val profile = FoodProfile(
            age = "34", heightCm = "170", weightKg = "70", budgetRub = "2500",
            city = "Санкт-Петербург", stores = setOf("Магнит", "Пятёрочка"),
            maxStoreVisits = 1, household = "1", mealsPerDay = "2",
            cookingMinutes = "240", cookingEffort = CookingEffort.ALL_OUT,
            appliances = com.foodplan.domain.KitchenEquipment.choices.toSet()
        )
        val recipes = OfflineRecipes
        val breakfast = recipes.recipes.first { it.id == "breakfast_oats_apple_water" }
        val chicken = recipes.recipes.first { it.id == "main_chicken_rice_broccoli_pan" }
        val days = (0..6).map { day ->
            PlannedDay(day, listOf(
                PlannedMeal(breakfast, 1.0, recipes.nutrition(breakfast)),
                PlannedMeal(chicken, 1.0, recipes.nutrition(chicken))
            ))
        }
        val plan = PlanningResult.Success(
            days, ShoppingAggregation.fromDays(days, 1), null, emptyList()
        )
        val captured = SavedWeekPlanner.capture(plan, profile, emptyMap(), emptyMap())
        val pinnedWeek = captured.copy(mealsByDay = captured.mealsByDay.map { day ->
            day.map { it.copy(isPinned = true) }
        })
        val chickenPackGrams = requireNotNull(recipes.ingredients["chicken"]?.packGrams)
        val magnetPriceKey = "${profile.city}|Магнит|chicken"
        val estimateKopeks = 32_000L
        runBlocking {
            store.save(profile)
            store.saveManualPrice(
                profile.city, "Магнит", "chicken", estimateKopeks, chickenPackGrams
            )
            store.saveWeekSelection(pinnedWeek)
        }

        rule.setContent {
            MaterialTheme { FoodPlanApp(store, automaticCatalogReadingEnabled = false) }
        }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "the Magnet estimate before changing stores"
        ) {
            it.profile.stores == setOf("Магнит", "Пятёрочка") &&
                it.savedWeekSelection == pinnedWeek &&
                it.manualPrices[magnetPriceKey] == estimateKopeks &&
                it.manualPricePackGrams[magnetPriceKey] == chickenPackGrams
        }
        rule.onNodeWithTag("home-manual-quote-chicken")
            .performScrollTo().assertTextContains("Оценка по вашей цене", substring = true)

        // Keep both choices while editing, then remove only the supported chain.
        // This avoids an empty-store intermediate state and verifies that the
        // unsupported chain is the sole persisted choice.
        rule.onNodeWithTag("home-edit-shopping").performScrollTo().performClick()
        rule.onNodeWithTag("home-store-choice-1").performScrollTo().performClick()
        rule.onNodeWithTag("home-store-choice-0").assertIsSelected()
        rule.onNodeWithTag("home-store-choice-1").assertIsNotSelected()
        rule.onNodeWithTag("home-save-shopping-choices").assertIsEnabled()
        rule.onNodeWithTag("home-save-shopping-choices")
            .performScrollTo().performClick()
        FoodPlanFlowTestSupport.awaitText(rule, "Настройки покупок сохранены")
        val changedSnapshot = FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "the unsupported-store week with the old Magnet quote retained"
        ) {
            it.profile.stores == setOf("Пятёрочка") &&
                it.savedWeekSelection == pinnedWeek &&
                it.manualPrices[magnetPriceKey] == estimateKopeks &&
                it.manualPricePackGrams[magnetPriceKey] == chickenPackGrams
        }
        assertEquals("Changing the store must not rewrite the pinned week",
            pinnedWeek, changedSnapshot.savedWeekSelection)

        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        FoodPlanFlowTestSupport.awaitTag(rule, "home-retailer-price-not-supported")
        rule.onNodeWithTag("home-retailer-price-not-supported")
            .assertTextContains("Пятёрочка", substring = true)
        // The previously stored estimate remains attached to Magnit but must
        // not become a Lenta quote or make the complete basket look priced.
        rule.onNodeWithTag("home-unknown-quote-chicken")
            .performScrollTo().assertTextContains("Цена магазина неизвестна", substring = true)
        rule.onNodeWithTag("home-manual-quote-chicken").assertDoesNotExist()
        assertTrue("The unsupported selected chain must have no priced chicken assignment",
            rule.onAllNodesWithText("Магазин: Магнит")
                .fetchSemanticsNodes().isEmpty())
        rule.onNodeWithText("Стоимость всей корзины неизвестна", substring = true)
            .assertExists()
    }

}
