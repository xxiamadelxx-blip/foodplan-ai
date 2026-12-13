package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.CookingSkill
import com.foodplan.domain.FoodPortrait
import com.foodplan.domain.FoodPortraitChoices
import com.foodplan.domain.FoodPreferences
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.KitchenEquipment
import com.foodplan.domain.MealRepetitionPreference
import com.foodplan.domain.MealRoutinePreferences
import com.foodplan.domain.NoveltyPreference
import com.foodplan.domain.NutritionTargets
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.RecipeConstructor
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.ShoppingAggregation
import com.foodplan.domain.ShoppingDisplayNames
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Real production UI/data flows for distinct household and cooking profiles. */
@RunWith(AndroidJUnit4::class)
class FoodPlanScenarioFlowTest {
    @get:Rule val rule = createComposeRule()

    @Test fun smallBudgetMinimalKitchenAndSoftDislikeReachTheProductionUi() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(target, "foodplan-profile-a")
        val profile = FoodProfile(
            age = "31", heightCm = "168", weightKg = "66", budgetRub = "356",
            city = "Санкт-Петербург", stores = setOf("Пятёрочка"), household = "2",
            mealsPerDay = "3", cookingMinutes = "60",
            cookingEffort = CookingEffort.INVOLVED,
            appliances = setOf("Плита", "Сковорода", "Кастрюля"),
            foodPortrait = FoodPortrait(preferences = FoodPreferences(
                dislikedIngredientIds = setOf("salmon")
            ))
        )
        runBlocking { store.save(profile) }
        val saved = runBlocking { store.snapshot.first() }
        assertEquals(profile, saved.profile)

        val productionWeek = RecipeConstructor.constructWeek(
            saved.profile, saved.tasteVotes, saved.pantryGrams
        ) as PlanningResult.Success
        assertEquals(7, productionWeek.days.size)
        assertEquals(21, productionWeek.days.sumOf { it.meals.size })
        assertTrue("Every recipe must fit the minimal available kitchen",
            productionWeek.days.flatMap { it.meals }.all { meal ->
                meal.recipe.preparation.requiredEquipment.all { it in profile.appliances }
            })
        assertEquals(setOf("salmon"),
            saved.profile.foodPortrait.preferences.dislikedIngredientIds)

        rule.setContent { MaterialTheme { FoodPlanApp(store,
            automaticCatalogReadingEnabled = false) } }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        rule.onNodeWithText("На неделю: 356 ₽", substring = true).assertExists()
        rule.onNodeWithText("Стоимость всей корзины неизвестна", substring = true)
            .assertExists()
        rule.onNodeWithText("Пока нет достаточных актуальных цен", substring = true)
            .assertExists()
        rule.onNodeWithText("Рецепты").performClick()
        FoodPlanFlowTestSupport.awaitTag(rule, "home-meal-0")
        rule.onNodeWithTag("home-meal-0")
            .assertTextContains(productionWeek.days[0].meals[0].recipe.name, substring = true)
        ScreenshotEvidence.capture("foodplan-profile-a-week.png")
        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithText("Стоимость всей корзины неизвестна", substring = true)
            .assertExists()
        ScreenshotEvidence.capture("foodplan-profile-a-shopping.png")
    }

    @Test fun highBudgetFullKitchenAndWeekendRoutineReachTheProductionMenu() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(target, "foodplan-profile-b")
        val profile = FoodProfile(
            age = "42", heightCm = "176", weightKg = "78", budgetRub = "63218",
            city = "Санкт-Петербург", stores = setOf("Пятёрочка", "Магнит"),
            maxStoreVisits = 2, household = "4", mealsPerDay = "3",
            cookingMinutes = "90", cookingEffort = CookingEffort.ALL_OUT,
            appliances = KitchenEquipment.choices.toSet(),
            foodPortrait = FoodPortrait(
                preferences = FoodPreferences(
                    likedIngredientIds = setOf("rice", "chicken"),
                    cuisineTags = FoodPortraitChoices.cuisineTags.toSet(),
                    tasteTags = FoodPortraitChoices.tasteTags.toSet(),
                    cookingMethodTags = FoodPortraitChoices.cookingMethodTags.toSet(),
                    skillLevel = CookingSkill.EXPERIENCED
                ),
                nutritionTargets = NutritionTargets(
                    caloriesKcal = 2200, proteinGrams = 120, fatGrams = 70,
                    carbsGrams = 260
                ),
                routine = MealRoutinePreferences(
                    weekendMealsPerDay = 4,
                    repetitionPreference = MealRepetitionPreference.VARIETY_FIRST,
                    defaultCookAheadDays = 1,
                    noveltyPreference = NoveltyPreference.EXPLORE
                )
            )
        )
        runBlocking {
            store.save(profile)
            store.saveTasteVote("chicken_soup_v2", com.foodplan.domain.TasteRating.LIKE)
        }
        val saved = runBlocking { store.snapshot.first() }
        assertEquals(profile, saved.profile)
        val week = RecipeConstructor.constructWeek(
            saved.profile, saved.tasteVotes, saved.pantryGrams
        ) as PlanningResult.Success
        assertEquals(23, week.days.sumOf { it.meals.size })
        assertEquals("Weekend meal count must use the saved routine", 4,
            week.days[5].meals.size)
        assertTrue("A full kitchen must satisfy each planned recipe's required tools",
            week.days.flatMap { it.meals }.all { meal ->
                meal.recipe.preparation.requiredEquipment.all { it in saved.profile.appliances }
            })

        rule.setContent { MaterialTheme { FoodPlanApp(store,
            automaticCatalogReadingEnabled = false) } }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        rule.onNodeWithText("На неделю: 63218 ₽", substring = true).assertExists()
        rule.onNodeWithText("Рецепты").performClick()
        FoodPlanFlowTestSupport.awaitTag(rule, "home-meal-0")
        rule.onNodeWithTag("home-day-chip-5").performScrollTo().performClick()
        rule.onNodeWithTag("home-day-chip-5").assertIsSelected()
        rule.onNodeWithTag("home-weekend-meal-count")
            .assertTextContains("В выходные — 4", substring = true)
        rule.onNodeWithTag("home-meal-3").performScrollTo().assertExists()
        rule.onNodeWithTag("home-meal-0").assertExists()
        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithText("Покупки распределены по", substring = true).assertExists()
        rule.onNodeWithText("Стоимость всей корзины неизвестна", substring = true)
            .assertExists()
    }

    @Test fun limitedCookingTimeCanBatchMealsAndPersistsRecalculatedWeek() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(target, "foodplan-profile-d")
        val profile = FoodProfile(
            age = "34", heightCm = "172", weightKg = "69", budgetRub = "25000",
            city = "Санкт-Петербург", stores = setOf("Магнит"), household = "2",
            mealsPerDay = "3", cookingMinutes = "30", cookingEffort = CookingEffort.FAST,
            appliances = setOf("Плита", "Сковорода", "Кастрюля"),
            foodPortrait = FoodPortrait(routine = MealRoutinePreferences(
                defaultCookAheadDays = 3,
                repetitionPreference = MealRepetitionPreference.BALANCED
            ))
        )
        runBlocking { store.save(profile) }
        // Observe the real DataStore snapshot before the Save action so the E2E
        // assertion covers the transition instead of subscribing after the callback.
        val observation = FoodPlanFlowTestSupport.observeSnapshots(store)
        assertTrue("The profile store must emit its initial snapshot",
            observation.awaitInitial())
        try {
            val initial = RecipeConstructor.constructWeek(profile, emptyMap()) as
                PlanningResult.Success
            assertTrue("Short-time profile must receive only recipes within its cap",
                initial.days.flatMap { it.meals }.all {
                    it.recipe.preparation.totalMinutes <= 30
                })

            rule.setContent { MaterialTheme { FoodPlanApp(store,
                automaticCatalogReadingEnabled = false) } }
            FoodPlanFlowTestSupport.awaitPlanSettled(rule)
            rule.onNodeWithText("Рецепты").performClick()
            FoodPlanFlowTestSupport.awaitTag(rule, "home-meal-0")
            rule.onNodeWithTag("home-meal-0").performScrollTo().performClick()
            rule.onNodeWithText("Выбрано: готовить на 3 дн.").performScrollTo().assertExists()
            rule.onNodeWithTag("home-save-meal-selection")
                .assertIsDisplayed().assertIsEnabled().performClick()
            val batched = FoodPlanFlowTestSupport.awaitSnapshot(
                rule, observation, "the three-day cooked-ahead selection"
            ) { snapshot ->
                snapshot.savedWeekSelection?.mealsByDay?.getOrNull(0)?.getOrNull(0)
                    ?.batchDays == 3
            }
            FoodPlanFlowTestSupport.awaitText(
                rule, "Изменения меню сохранены на устройстве", substring = true)
            rule.onNodeWithTag("home-week-save-saved")
                .assertTextContains("Изменения меню сохранены", substring = true)
            val selection = requireNotNull(batched.savedWeekSelection)
            assertEquals("The first day must anchor the batch", 0,
                selection.mealsByDay[0][0].batchStartDay)
            assertTrue("The same cooked dish must occupy that meal slot for three days",
                (0..2).all { day ->
                    selection.mealsByDay[day][0].recipeId == selection.mealsByDay[0][0].recipeId &&
                        selection.mealsByDay[day][0].batchStartDay == 0 &&
                        selection.mealsByDay[day][0].batchDays == 3
                })
            val restored = SavedWeekPlanner.restore(
                batched.profile, batched.tasteVotes, batched.pantryGrams,
                RecipeConstructor.constructWeek(batched.profile, batched.tasteVotes,
                    batched.pantryGrams), selection
            ) as PlanningResult.Success
            assertEquals(ShoppingAggregation.fromDays(
                restored.days, batched.profile.household.toInt(), batched.pantryGrams
            ), restored.shopping)
        } finally {
            observation.cancel()
        }
    }

    @Test fun substantialPantryStockReducesPurchasesWithoutChangingTheSelectedWeek() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(target, "foodplan-profile-e")
        val profile = FoodProfile(
            age = "39", heightCm = "169", weightKg = "74", budgetRub = "15000",
            city = "Санкт-Петербург", stores = setOf("Пятёрочка"), maxStoreVisits = 1,
            household = "3", mealsPerDay = "3", cookingMinutes = "60",
            cookingEffort = CookingEffort.INVOLVED
        )
        val baseline = RecipeConstructor.constructWeek(profile, emptyMap()) as
            PlanningResult.Success
        val stockNeeds = baseline.shopping.filter { it.grams in 1..250_000 }.take(3)
        assertEquals("The stock scenario needs several real planned ingredients", 3,
            stockNeeds.size)
        val selection = SavedWeekPlanner.capture(baseline, profile, emptyMap(), emptyMap())
        runBlocking {
            store.save(profile)
            store.saveWeekSelection(selection)
        }
        val initialSnapshot = runBlocking { store.snapshot.first() }
        assertEquals("Profile E must start with an empty pantry", emptyMap<String, Int>(),
            initialSnapshot.pantryGrams)
        assertEquals(setOf("Пятёрочка"), initialSnapshot.profile.stores)

        rule.setContent { MaterialTheme { FoodPlanApp(store,
            automaticCatalogReadingEnabled = false) } }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)

        val observation = FoodPlanFlowTestSupport.observeSnapshots(store)
        assertTrue("The production profile store must emit before pantry edits",
            observation.awaitInitial())
        try {
            rule.onNodeWithText("Настройки").performClick()
            stockNeeds.forEachIndexed { index, need ->
                val ingredientId = need.ingredient.id
                rule.onNodeWithTag("home-pantry-add").performScrollTo().performClick()
                rule.onNodeWithTag("pantry-choice-$ingredientId")
                    .performScrollTo().performClick()
                rule.onNodeWithTag("home-pantry-amount")
                    .performTextReplacement(need.grams.toString())
                rule.onNodeWithTag("home-pantry-save")
                    .performScrollTo().assertIsEnabled().performClick()

                val afterEdit = FoodPlanFlowTestSupport.awaitSnapshot(
                    rule, observation, "profile E pantry ingredient ${index + 1}"
                ) { snapshot ->
                    snapshot.pantryGrams[ingredientId] == need.grams &&
                        snapshot.savedWeekSelection == selection &&
                        stockNeeds.take(index).all { stocked ->
                            snapshot.pantryGrams[stocked.ingredient.id] == stocked.grams
                        }
                }
                assertEquals("Only the user-entered stock should be persisted",
                    need.grams, afterEdit.pantryGrams[ingredientId])
                rule.onNodeWithTag("home-pantry-line-$ingredientId")
                    .performScrollTo().assertExists()
            }
        } finally {
            observation.cancel()
        }

        val stockedSnapshot = runBlocking { store.snapshot.first() }
        assertEquals("Settings edits must preserve the selected store",
            setOf("Пятёрочка"), stockedSnapshot.profile.stores)
        assertEquals("The complete saved week must not change when pantry stock is added",
            selection, stockedSnapshot.savedWeekSelection)
        stockNeeds.forEach { need ->
            assertEquals(need.grams, stockedSnapshot.pantryGrams[need.ingredient.id])
        }
        val recalculated = SavedWeekPlanner.restore(
            stockedSnapshot.profile, stockedSnapshot.tasteVotes,
            stockedSnapshot.pantryGrams,
            RecipeConstructor.constructWeek(stockedSnapshot.profile,
                stockedSnapshot.tasteVotes, stockedSnapshot.pantryGrams),
            stockedSnapshot.savedWeekSelection
        ) as PlanningResult.Success
        assertEquals(selection.mealsByDay.flatten().map { it.recipeId },
            recalculated.days.flatMap { it.meals }.map { it.recipe.id })
        stockNeeds.forEach { stocked ->
            assertEquals("Available home stock should fully cover this ingredient",
                0, recalculated.shopping.first {
                    it.ingredient.id == stocked.ingredient.id
                }.grams)
        }
        assertEquals(ShoppingAggregation.fromDays(
            recalculated.days, stockedSnapshot.profile.household.toInt(),
            stockedSnapshot.pantryGrams
        ), recalculated.shopping)

        rule.onNodeWithText("Продукты").performClick()
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        FoodPlanFlowTestSupport.awaitTag(rule, "home-unknown-purchase-needs")
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithText("На неделю: 15000 ₽", substring = true).assertExists()
        rule.onNodeWithTag("home-unknown-purchase-needs").assertExists()
        stockNeeds.forEach { stocked ->
            assertTrue("Stocked ingredient must be absent from the live shopping list",
                rule.onAllNodesWithText(
                    ShoppingDisplayNames.forIngredient(stocked.ingredient.id)
                ).fetchSemanticsNodes().isEmpty())
        }
    }
}
