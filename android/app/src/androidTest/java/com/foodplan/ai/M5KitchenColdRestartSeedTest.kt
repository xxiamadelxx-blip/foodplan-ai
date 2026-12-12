package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.KitchenEquipment
import com.foodplan.domain.MealReplacement
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.RecipePreparationRules
import com.foodplan.domain.RecipeConstructor
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.ShoppingAggregation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * M5 host ADB probe: edit kitchen in the production Compose flow, then kill the
 * app process and verify MainActivity restores this exact safe week and its
 * shopping needs. The synthetic fixture runs only when explicitly requested.
 */
@RunWith(AndroidJUnit4::class)
class M5KitchenColdRestartSeedTest {
    @get:Rule val rule = createComposeRule()

    @Test fun editKitchenAndPersistSafeWeekForExternalColdRelaunch() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val arguments = InstrumentationRegistry.getArguments()
        if (arguments.getString("foodplan_m5_kitchen_seed") != "1") {
            assertNotNull(runBlocking { ProfileStore(target).snapshot.first().profile })
            return
        }

        val store = ProfileStore(target)
        val fullKitchen = KitchenEquipment.choices.toSet()
        val profile = FoodProfile(
            sex = "Мужской", age = "30", heightCm = "175", weightKg = "75",
            goal = "Поддержание", budgetRub = "63 218", city = "Санкт-Петербург",
            stores = setOf("Пятёрочка"), household = "2", mealsPerDay = "3",
            cookingMinutes = "120", cookingEffort = CookingEffort.ALL_OUT,
            appliances = fullKitchen
        )
        val initial = RecipeConstructor.constructWeek(profile) as PlanningResult.Success
        val ovenBreakfast = MealReplacement.alternatives(
            profile, emptyMap(), initial, 0, 0,
            maxResults = OfflineRecipes.recipes.size
        ).first { "Духовка" in it.preparation.requiredEquipment }
        val compatibleMain = MealReplacement.alternatives(
            profile, emptyMap(), initial, 0, 1,
            maxResults = OfflineRecipes.recipes.size
        ).first { "Духовка" !in it.preparation.requiredEquipment }
        val compatibleWeek = MealReplacement.replace(
            profile, emptyMap(), initial, 0, 1, compatibleMain.id
        ) as PlanningResult.Success
        val staleWeek = compatibleWeek.copy(days = compatibleWeek.days.mapIndexed { dayIndex, day ->
            if (dayIndex != 0) day else day.copy(meals = day.meals.mapIndexed { slot, meal ->
                when (slot) {
                    0 -> meal.copy(
                        recipe = ovenBreakfast,
                        nutrition = OfflineRecipes.nutrition(ovenBreakfast) * meal.servings,
                        isPinned = true
                    )
                    1 -> meal.copy(isPinned = true)
                    else -> meal
                }
            })
        })
        runBlocking {
            store.save(profile)
            store.saveWeekSelection(SavedWeekPlanner.capture(
                staleWeek, profile, emptyMap(), emptyMap()))
        }

        rule.setContent { MaterialTheme {
            FoodPlanApp(store, automaticCatalogReadingEnabled = false)
        } }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithText("Изменить настройки").performScrollTo().performClick()
        repeat(3) { rule.onNodeWithText("Далее").performClick() }
        rule.onNodeWithText("Привычки и кухня").assertExists()
        rule.onNodeWithText("Духовка").performScrollTo().performClick()
        rule.onNodeWithText("Сохранить изменения").performClick()

        val updated = FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "the kitchen edit and reconciled saved week"
        ) { snapshot ->
            "Духовка" !in snapshot.profile.appliances &&
                snapshot.savedWeekSelection?.profileFingerprint ==
                SavedWeekPlanner.profileFingerprint(
                    snapshot.profile, snapshot.tasteVotes, snapshot.pantryGrams)
        }
        val saved = requireNotNull(updated.savedWeekSelection)
        assertEquals(compatibleMain.id, saved.mealsByDay[0][1].recipeId)
        assertTrue("The oven-dependent pin must be removed before app shutdown",
            saved.mealsByDay.flatten().none { it.recipeId == ovenBreakfast.id })
        assertTrue("Every persisted recipe must match the edited kitchen",
            saved.mealsByDay.flatten().all { selection ->
                val recipe = OfflineRecipes.recipes.first { it.id == selection.recipeId }
                RecipePreparationRules.eligible(recipe.preparation, updated.profile)
            })

        val restored = SavedWeekPlanner.restore(
            updated.profile, updated.tasteVotes, updated.pantryGrams,
            RecipeConstructor.constructWeek(
                updated.profile, updated.tasteVotes, updated.pantryGrams,
                favoriteRecipeIds = updated.favoriteRecipeIds,
                feedback = updated.recipeFeedback
            ), saved
        ) as PlanningResult.Success
        assertEquals(7, restored.days.size)
        assertEquals(compatibleMain.id, restored.days[0].meals[1].recipe.id)
        val shoppingCount = restored.shopping.count { it.grams > 0 }
        assertEquals(ShoppingAggregation.fromDays(
            restored.days, updated.profile.household.toInt(), updated.pantryGrams
        ), restored.shopping)

        rule.onNodeWithText("Рецепты").performClick()
        FoodPlanFlowTestSupport.awaitTag(rule, "home-meal-0")
        rule.onNodeWithText(ovenBreakfast.name).assertDoesNotExist()
        rule.onNodeWithTag("home-meal-1")
            .assertExists().assertTextContains(compatibleMain.name, substring = true)
        rule.waitForIdle()

        writeMarker(target, "m5-kitchen-stale-recipe-name.txt", ovenBreakfast.name)
        writeMarker(target, "m5-kitchen-retained-recipe-name.txt", compatibleMain.name)
        writeMarker(target, "m5-kitchen-shopping-product-count.txt", shoppingCount.toString())
    }

    private fun writeMarker(context: android.content.Context, name: String, value: String) {
        context.openFileOutput(name, android.content.Context.MODE_PRIVATE).use { output ->
            output.write(value.toByteArray(Charsets.UTF_8))
        }
    }
}
