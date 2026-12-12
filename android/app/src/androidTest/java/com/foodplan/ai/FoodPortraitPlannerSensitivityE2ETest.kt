package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.NutritionTargets
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.RecipeConstructor
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.ShoppingAggregation
import com.foodplan.domain.ShoppingDisplayNames
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Proves profile edits pass through production Compose, DataStore and week planning. */
@RunWith(AndroidJUnit4::class)
class FoodPortraitPlannerSensitivityE2ETest {
    @get:Rule val rule = createComposeRule()

    @Test fun editedPreferencesAndMacroTargetRebuildTheSavedWeekBehindStrictExclusions() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(
            target, "foodplan-profile-planner-sensitivity"
        )
        val profile = FoodProfile(
            sex = "Женский", age = "30", heightCm = "165", weightKg = "65",
            activity = "Умеренная", goal = "Поддержание",
            city = "Санкт-Петербург", stores = setOf("Пятёрочка"), diet = "Всеядный",
            cookingEffort = CookingEffort.INVOLVED,
            appliances = setOf("Плита", "Духовка", "Сковорода", "Кастрюля"),
            budgetRub = "5000", household = "1", mealsPerDay = "3", cookingMinutes = "55"
        )
        val initialPlan = RecipeConstructor.constructWeek(profile) as PlanningResult.Success
        val initialSelection = SavedWeekPlanner.capture(
            initialPlan, profile, emptyMap(), emptyMap()
        )
        runBlocking {
            store.save(profile)
            store.saveWeekSelection(initialSelection)
        }

        rule.setContent {
            MaterialTheme {
                FoodPlanApp(store, automaticCatalogReadingEnabled = false)
            }
        }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        rule.onNodeWithText("Рецепты").performClick()
        FoodPlanFlowTestSupport.awaitTag(rule, "home-meal-0")
        rule.onNodeWithTag("home-meal-0")
            .assertTextContains(initialPlan.days[0].meals[0].recipe.name, substring = true)

        // Change the real persisted profile through the production Settings wizard.
        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithText("Изменить настройки").performScrollTo().performClick()
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Тип питания и строгие ограничения").assertExists()

        rule.onNodeWithTag("portrait-excluded-salmon")
            .performScrollTo().performClick()
        rule.onNodeWithTag("portrait-liked-salmon")
            .performScrollTo().performClick()
        rule.onNodeWithText("итальянская").performScrollTo().performClick()
        rule.onNodeWithText("пряное").performScrollTo().performClick()
        rule.onNodeWithText("запечённое").performScrollTo().performClick()
        rule.onNodeWithTag("portrait-target-protein")
            .performScrollTo().performTextReplacement("1")

        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Привычки и кухня").assertExists()
        rule.onNodeWithText("Сохранить изменения").performClick()
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)

        val edited = FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "edited food portrait and its saved new week"
        ) { snapshot ->
            val preferences = snapshot.profile.foodPortrait.preferences
            preferences.cuisineTags == setOf("итальянская") &&
                preferences.tasteTags == setOf("пряное") &&
                preferences.cookingMethodTags == setOf("запечённое") &&
                preferences.likedIngredientIds == setOf("salmon") &&
                snapshot.profile.foodPortrait.restrictions.excludedIngredientIds ==
                    setOf("salmon") &&
                snapshot.profile.foodPortrait.nutritionTargets.proteinGrams == 1 &&
                snapshot.savedWeekSelection?.profileFingerprint ==
                    SavedWeekPlanner.profileFingerprint(
                        snapshot.profile, snapshot.tasteVotes, snapshot.pantryGrams
                    )
        }
        val actualSavedWeek = requireNotNull(edited.savedWeekSelection)
        val expectedPlan = RecipeConstructor.constructWeek(
            edited.profile, edited.tasteVotes, edited.pantryGrams,
            favoriteRecipeIds = edited.favoriteRecipeIds,
            feedback = edited.recipeFeedback
        ) as PlanningResult.Success
        val withoutMacroTarget = RecipeConstructor.constructWeek(
            edited.profile.copy(foodPortrait = edited.profile.foodPortrait.copy(
                nutritionTargets = NutritionTargets()
            )), edited.tasteVotes, edited.pantryGrams,
            favoriteRecipeIds = edited.favoriteRecipeIds,
            feedback = edited.recipeFeedback
        ) as PlanningResult.Success
        val expectedSelection = SavedWeekPlanner.capture(
            expectedPlan, edited.profile, edited.tasteVotes, edited.pantryGrams
        )

        assertEquals("The profile edit must save the planner's rebuilt week",
            expectedSelection, actualSavedWeek)
        assertNotEquals("Flexible settings must affect the week already shown to the user",
            initialSelection.mealsByDay.map { day -> day.map { it.recipeId } },
            actualSavedWeek.mealsByDay.map { day -> day.map { it.recipeId } })
        assertNotEquals("The user's personal protein target must affect recipe selection",
            withoutMacroTarget.days.flatMap { it.meals }.map { it.recipe.id },
            expectedPlan.days.flatMap { it.meals }.map { it.recipe.id })
        assertTrue("An unmet personal macro target must be surfaced in the week result",
            expectedPlan.warnings.any { it.contains("вашей цели 1 г") })
        assertEquals(7, expectedPlan.days.size)
        assertEquals(21, expectedPlan.days.sumOf { it.meals.size })
        assertTrue("A liked ingredient stays excluded when the user marked it as a hard restriction",
            expectedPlan.days.flatMap { it.meals }.all { meal ->
                meal.recipe.ingredients.none { it.id == "salmon" }
            })
        assertEquals(ShoppingAggregation.fromDays(
            expectedPlan.days, edited.profile.household.toInt(), edited.pantryGrams
        ), expectedPlan.shopping)

        rule.onNodeWithText("Рецепты").performClick()
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        rule.onNodeWithTag("home-meal-0")
            .assertTextContains(expectedPlan.days[0].meals[0].recipe.name, substring = true)
        rule.onNodeWithText("Продукты").performClick()
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        val firstNeed = expectedPlan.shopping.first { it.grams > 0 }
        rule.onNodeWithText(ShoppingDisplayNames.forIngredient(firstNeed.ingredient.id))
            .performScrollTo().assertExists()
    }
}
