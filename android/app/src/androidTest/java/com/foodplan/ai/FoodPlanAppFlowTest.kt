package com.foodplan.ai

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.RecipeConstructor
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.ShoppingDisplayNames
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The production Compose entry point and DataStore, hosted by the emulator UI test runner. */
@RunWith(AndroidJUnit4::class)
class FoodPlanAppFlowTest {
    @get:Rule val rule = createComposeRule()

    private fun awaitSnapshot(
        store: ProfileStore,
        stage: String,
        predicate: (ProfileSnapshot) -> Boolean
    ): ProfileSnapshot = runBlocking {
        try {
            withTimeout(30_000) { store.snapshot.first(predicate) }
        } catch (timeout: kotlinx.coroutines.TimeoutCancellationException) {
            val latest = withTimeoutOrNull(1_000) { store.snapshot.first() }
            throw AssertionError(
                "Timed out waiting for $stage; latest snapshot: " +
                    "saved=${latest?.previouslySaved}, votes=${latest?.tasteVotes?.size}, " +
                    "budget=${latest?.profile?.budgetRub}, " +
                    "weekSaved=${latest?.savedWeekSelection != null}",
                timeout
            )
        }
    }

    @Test fun newUserCanSetProfileChooseBudgetGenerateWeekReplaceMealAndSeeShopping() {
        // Isolate the real DataStore file from the installed app. Returning
        // this wrapper as applicationContext is essential: the Preferences
        // delegate otherwise resolves the target app's filesDir and pollutes
        // other Activity / persistence tests in the same emulator process.
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedFiles = File(target.cacheDir, "foodplan-flow-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val isolatedContext = object : ContextWrapper(target) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = isolatedFiles
        }
        val store = ProfileStore(isolatedContext)
        rule.setContent { MaterialTheme { FoodPlanApp(store) } }

        // First run: personal details, goal, restrictions/preferences and kitchen.
        // DataStore loads asynchronously on the first run. Wait for the actual
        // onboarding screen instead of racing the initial progress indicator.
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("FoodPlan AI", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("FoodPlan AI", useUnmergedTree = true).assertExists()
        rule.onNodeWithText("Возраст, лет").performTextReplacement("30")
        rule.onNodeWithText("Рост, см").performScrollTo().performTextReplacement("170")
        rule.onNodeWithText("Вес, кг").performScrollTo().performTextReplacement("70")
        ScreenshotEvidence.capture("foodplan-profile.png")
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Цель питания").assertExists()
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Тип питания и строгие ограничения").assertExists()
        rule.onNodeWithTag("portrait-liked-rice").performScrollTo().performClick()
        rule.onNodeWithTag("portrait-disliked-salmon").performScrollTo().performClick()
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Привычки и кухня").assertExists()
        rule.onNodeWithTag("routine-weekends").performScrollTo().assertExists()
        rule.onNodeWithText("Духовка").performScrollTo().assertExists()
        rule.onNodeWithText("Продолжить к выбору блюд").performClick()

        // The visual taste survey records all 25 real choices, not a seeded fixture.
        rule.onNodeWithText("Блюдо 1 из 25 · оценено 0 из 25").assertExists()
        ScreenshotEvidence.capture("foodplan-tastes.png")
        for (index in 0 until 25) {
            rule.onNodeWithTag(
                if (index == 0) "taste-choice-LIKE" else "taste-choice-NEVER_TRIED"
            ).performClick()
        }
        ScreenshotEvidence.capture("foodplan-after-votes.png")
        val surveyed = awaitSnapshot(store, "all 25 taste votes") {
            it.tasteVotes.size == 25
        }
        assertTrue("The saved portrait must include the selected flexible preference",
            "rice" in surveyed.profile.foodPortrait.preferences.likedIngredientIds)
        rule.onNodeWithText("Продукты").assertExists()

        // Set an exact arbitrary budget and store through the actual Products section.
        rule.onNodeWithTag("home-weekly-budget-exact-input")
            .performTextReplacement("356")
        rule.onNodeWithText("Собрать список на неделю").performClick()
        ScreenshotEvidence.capture("foodplan-after-budget.png")
        val configured = awaitSnapshot(store, "the exact weekly budget") {
            it.profile.budgetRub == "356"
        }
        assertEquals(setOf("Пятёрочка"), configured.profile.stores)
        assertEquals(setOf("Плита", "Сковорода", "Кастрюля"),
            configured.profile.appliances)
        assertTrue("Soft dislikes must reach the persisted portrait",
            "salmon" in configured.profile.foodPortrait.preferences.dislikedIngredientIds)
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithText("Стоимость всей корзины неизвестна", substring = true)
            .assertExists()

        // Check the production planner result for this saved UI profile, then use the UI to edit one meal.
        val baselineResult = RecipeConstructor.constructWeek(
            configured.profile, configured.tasteVotes, configured.pantryGrams
        )
        assertTrue("A valid profile must produce a plan rather than a mock week",
            baselineResult is PlanningResult.Success)
        val baseline = baselineResult as PlanningResult.Success
        assertEquals(7, baseline.days.size)
        assertEquals(21, baseline.days.sumOf { it.meals.size })
        val previews = RecipeConstructor.suggestReplacements(
            configured.profile, configured.tasteVotes, baseline, 0, 0,
            configured.profile.cookingEffort,
            configured.profile.foodPortrait.routine.defaultCookAheadDays,
            configured.pantryGrams,
            maxResults = 12
        )
        val replacement = previews.firstOrNull { it.previewShopping != baseline.shopping }
        assertNotNull("The current profile must have a compatible single-meal replacement",
            replacement)
        val selected = requireNotNull(replacement)

        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithText("День 1").assertExists()
        rule.onNodeWithTag("home-day-nutrition").assertExists()
        ScreenshotEvidence.capture("foodplan-menu.png")
        rule.onNodeWithTag("home-meal-0").performClick()
        rule.onNodeWithTag("home-open-replacement").performClick()
        rule.onNodeWithTag("home-replacement-${selected.recipe.id}")
            .performScrollTo()
        ScreenshotEvidence.capture("foodplan-replace.png")
        rule.onNodeWithTag("home-replacement-${selected.recipe.id}").performClick()
        rule.onNodeWithText(selected.recipe.name).assertExists()

        ScreenshotEvidence.capture("foodplan-after-replacement.png")
        val saved = awaitSnapshot(store, "the replacement week selection") {
            it.savedWeekSelection != null
        }
        val restored = SavedWeekPlanner.restore(
            saved.profile, saved.tasteVotes, saved.pantryGrams,
            baseline, saved.savedWeekSelection
        ) as PlanningResult.Success
        assertEquals(selected.recipe.id, restored.days[0].meals[0].recipe.id)
        assertEquals(selected.previewShopping, restored.shopping)
        assertTrue("Replacing one dish must recalculate whole-week purchases",
            baseline.shopping != restored.shopping)

        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        ScreenshotEvidence.capture("foodplan-shopping.png")
        val addedProduct = selected.newIngredientIds.firstOrNull()
        if (addedProduct != null) {
            rule.onNodeWithText(ShoppingDisplayNames.forIngredient(addedProduct))
                .performScrollTo().assertExists()
        }
        assertEquals("A public page was not read for the selected unsupported store", 0,
            saved.retailerOffers.size)
    }

}
