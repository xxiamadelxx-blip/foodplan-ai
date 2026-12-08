package com.foodplan.ai

import android.content.Context
import android.content.ContextWrapper
import androidx.datastore.preferences.core.edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.RecipeConstructor
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.NoveltyPreference
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.ShoppingAggregation
import com.foodplan.domain.ShoppingDisplayNames
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.concurrent.atomic.AtomicReference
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

    private fun selectMaxStoreVisits(rule: ComposeContentTestRule, visits: Int) {
        val selector = rule.onNodeWithTag("home-max-store-visits-$visits")
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithTag("home-max-store-visits-$visits")
                .fetchSemanticsNodes().isNotEmpty()
        }
        selector.performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
            .assertIsSelected()
        rule.waitUntil(timeoutMillis = 5_000) {
            rule.onAllNodesWithText("максимум $visits", substring = true,
                useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun awaitSnapshot(
        rule: ComposeContentTestRule,
        store: ProfileStore,
        stage: String,
        predicate: (ProfileSnapshot) -> Boolean
    ): ProfileSnapshot {
        val latest = AtomicReference<ProfileSnapshot?>(null)
        val observer = CoroutineScope(Dispatchers.IO).launch {
            store.snapshot.collect { latest.set(it) }
        }
        try {
            rule.waitUntil(timeoutMillis = 30_000) {
                latest.get()?.let(predicate) == true
            }
        } catch (timeout: Throwable) {
            val state = latest.get()
            throw AssertionError(
                "Timed out waiting for $stage; latest snapshot: " +
                    "saved=${state?.previouslySaved}, votes=${state?.tasteVotes?.size}, " +
                    "budget=${state?.profile?.budgetRub}, " +
                "allergens=${state?.profile?.allergens}, pantry=${state?.pantryGrams}, " +
                "pantryItems=${state?.pantryItems}, " +
                    "weekSaved=${state?.savedWeekSelection != null}, " +
                    "feedback=${state?.recipeFeedback?.joinToString { "${it.recipeId}:${it.reason}" }}, " +
                    "preparedKeys=${state?.preparedMealKeys}, " +
                    "pinnedSlots=${state?.savedWeekSelection?.mealsByDay?.mapIndexedNotNull { day, meals ->
                        meals.mapIndexedNotNull { slot, meal ->
                            if (meal.isPinned) "$day/$slot:${meal.recipeId}" else null
                        }.takeIf { it.isNotEmpty() }
                    }}",
                timeout
            )
        } finally {
            observer.cancel()
        }
        return checkNotNull(latest.get())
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
        runBlocking { isolatedContext.profileDataStore.edit { it.clear() } }
        val store = ProfileStore(isolatedContext)
        val initialSnapshot = runBlocking { store.snapshot.first() }
        assertTrue("A new flow test must start with an empty DataStore",
            !initialSnapshot.previouslySaved)
        rule.setContent { MaterialTheme { FoodPlanApp(store,
            automaticCatalogReadingEnabled = false) } }

        // First run: personal details, goal, restrictions/preferences and kitchen.
        // DataStore loads asynchronously on the first run. Wait for the actual
        // onboarding screen instead of racing the initial progress indicator.
        try {
            rule.waitUntil(timeoutMillis = 45_000) {
                rule.onAllNodesWithText("Возраст, лет", useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
        } catch (timeout: Throwable) {
            runCatching { ScreenshotEvidence.capture("foodplan-onboarding-timeout.png") }
            val ageLabelNodes = rule.onAllNodesWithText("Возраст, лет",
                useUnmergedTree = true).fetchSemanticsNodes().size
            throw AssertionError("New user did not reach onboarding; " +
                "previouslySaved=${initialSnapshot.previouslySaved}; " +
                "ageLabelNodes=$ageLabelNodes", timeout)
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
        rule.onNodeWithText(NoveltyPreference.EXPLORE.title)
            .performScrollTo().performClick()
        rule.onNodeWithText("Продолжить к выбору блюд").performClick()

        // The visual taste survey records all 25 real choices, not a seeded fixture.
        rule.onNodeWithText("Блюдо 1 из 25 · оценено 0 из 25").assertExists()
        rule.waitForIdle()
        ScreenshotEvidence.capture("foodplan-tastes.png")
        val observedVotes = AtomicReference<ProfileSnapshot?>(null)
        val voteObserver = CoroutineScope(Dispatchers.IO).launch {
            store.snapshot.collect { observedVotes.set(it) }
        }
        try {
            for (index in 0 until 25) {
                rule.onNodeWithTag(
                    if (index == 0) "taste-choice-LIKE" else "taste-choice-NEVER_TRIED"
                ).performClick()
                // The UI invokes persistence asynchronously. Wait for this real
                // DataStore write before tapping the next card so completion of
                // card 25 cannot race the test's final snapshot assertion.
                rule.waitUntil(timeoutMillis = 10_000) {
                    observedVotes.get()?.tasteVotes?.size == index + 1
                }
            }
        } finally {
            voteObserver.cancel()
        }
        val surveyed = awaitSnapshot(rule, store, "all 25 taste votes") {
            it.tasteVotes.size == 25
        }
        // The independent DataStore observer can see the final write before
        // Compose has processed its snapshot and switched away from the survey.
        rule.waitForIdle()
        ScreenshotEvidence.capture("foodplan-after-votes.png")
        assertTrue("The saved portrait must include the selected flexible preference",
            "rice" in surveyed.profile.foodPortrait.preferences.likedIngredientIds)
        assertEquals("The selected willingness to try new dishes must reach DataStore",
            NoveltyPreference.EXPLORE,
            surveyed.profile.foodPortrait.routine.noveltyPreference)
        rule.onNodeWithText("Покупки на неделю").assertIsDisplayed()

        // Set an exact arbitrary budget and store through the actual Products section.
        val exactBudgetInput = rule.onNodeWithTag("home-weekly-budget-exact-input")
        exactBudgetInput.assertIsDisplayed()
        exactBudgetInput.performTextReplacement("356")
        exactBudgetInput.assertTextContains("356")
        rule.onNodeWithText("Собрать список на неделю")
            .assertIsEnabled()
            .performScrollTo()
            .performClick()
        rule.waitForIdle()
        val configured = awaitSnapshot(rule, store, "the exact weekly budget") {
            it.profile.budgetRub == "356"
        }
        ScreenshotEvidence.capture("foodplan-after-budget.png")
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
        assertTrue("Every planned recipe must fit the kitchen profile saved in onboarding",
            baseline.days.flatMap { it.meals }.all { meal ->
                meal.recipe.preparation.requiredEquipment.all {
                    it in configured.profile.appliances
                }
            })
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
        rule.onNodeWithTag("home-feedback-COST").performScrollTo().performClick()
        rule.onNodeWithTag("home-replacement-${selected.recipe.id}")
            .performScrollTo()
        ScreenshotEvidence.capture("foodplan-replace.png")
        rule.onNodeWithTag("home-replacement-${selected.recipe.id}").performClick()
        rule.onNodeWithText(selected.recipe.name).assertExists()

        val replacedRecipeId = baseline.days[0].meals[0].recipe.id
        val saved = awaitSnapshot(rule, store, "the replacement week and explicit feedback") {
            it.savedWeekSelection != null && it.recipeFeedback.any {
                feedback -> feedback.recipeId == replacedRecipeId && feedback.reason.name == "COST"
            }
        }
        ScreenshotEvidence.capture("foodplan-after-replacement.png")
        val restored = SavedWeekPlanner.restore(
            saved.profile, saved.tasteVotes, saved.pantryGrams,
            baseline, saved.savedWeekSelection
        ) as PlanningResult.Success
        assertEquals(selected.recipe.id, restored.days[0].meals[0].recipe.id)
        assertTrue(saved.recipeFeedback.any {
            it.recipeId == replacedRecipeId && it.reason.name == "COST"
        })
        assertEquals(selected.previewShopping, restored.shopping)
        assertTrue("Replacing one dish must recalculate whole-week purchases",
            baseline.shopping != restored.shopping)

        rule.onNodeWithTag("home-meal-0").performClick()
        rule.onNodeWithTag("home-confirm-cooked").performScrollTo().performClick()
        rule.onNodeWithText("Подтвердить приготовление?").assertExists()
        // AlertDialog's confirm button sits outside the scrollable body.
        rule.onNodeWithTag("home-cooking-confirm").assertIsEnabled().performClick()
        val cookingErrorText = "Не удалось сохранить приготовление. Домашние запасы не изменены; попробуйте ещё раз."
        rule.waitUntil(timeoutMillis = 30_000) {
            val errorShown = rule.onAllNodesWithText(cookingErrorText, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
            val dialogClosed = rule.onAllNodesWithText("Подтвердить приготовление?",
                useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
            errorShown || dialogClosed
        }
        assertTrue("Cooking save failed in the real UI: $cookingErrorText",
            rule.onAllNodesWithText(cookingErrorText, useUnmergedTree = true)
                .fetchSemanticsNodes().isEmpty())
        val cookedRecipeId = restored.days[0].meals[0].recipe.id
        val cookingConfirmed = awaitSnapshot(rule, store, "the cooking confirmation history") {
            it.recipeFeedback.any { feedback ->
                feedback.recipeId == cookedRecipeId && feedback.reason.name == "COOKED"
            }
        }
        assertTrue("The cooking confirmation remains tied to this saved meal slot",
            cookingConfirmed.preparedMealKeys.any {
                it.endsWith("|0|0|$cookedRecipeId")
            })

        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithText("День 2").performClick()
        rule.onNodeWithTag("home-meal-0").performClick()
        rule.onNodeWithTag("home-pin-meal").performScrollTo().assertIsEnabled().performClick()
        rule.onNodeWithText("Открепить на эту неделю").assertExists()
        val pinnedSnapshot = awaitSnapshot(rule, store, "the pinned selected meal") {
            it.savedWeekSelection?.mealsByDay?.getOrNull(1)?.getOrNull(0)?.isPinned == true
        }
        rule.onNodeWithText("Закрыть").performClick()
        val regenerationBaseline = SavedWeekPlanner.restore(
            pinnedSnapshot.profile, pinnedSnapshot.tasteVotes,
            pinnedSnapshot.pantryGrams,
            RecipeConstructor.constructWeek(
                profile = pinnedSnapshot.profile,
                votes = pinnedSnapshot.tasteVotes,
                pantryGrams = pinnedSnapshot.pantryGrams,
                favoriteRecipeIds = pinnedSnapshot.favoriteRecipeIds,
                feedback = pinnedSnapshot.recipeFeedback),
            pinnedSnapshot.savedWeekSelection
        ) as PlanningResult.Success
        rule.onNodeWithTag("home-regenerate-day").performScrollTo().performClick()
        val regeneratedSnapshot = awaitSnapshot(rule, store, "the regenerated day selection") {
            it.savedWeekSelection != null &&
                it.savedWeekSelection != pinnedSnapshot.savedWeekSelection
        }
        val regeneratedWeek = SavedWeekPlanner.restore(
            regeneratedSnapshot.profile, regeneratedSnapshot.tasteVotes,
            regeneratedSnapshot.pantryGrams,
            RecipeConstructor.constructWeek(
                profile = regeneratedSnapshot.profile,
                votes = regeneratedSnapshot.tasteVotes,
                pantryGrams = regeneratedSnapshot.pantryGrams,
                favoriteRecipeIds = regeneratedSnapshot.favoriteRecipeIds,
                feedback = regeneratedSnapshot.recipeFeedback),
            regeneratedSnapshot.savedWeekSelection
        ) as PlanningResult.Success
        assertEquals("A pinned meal must survive its day refresh",
            regenerationBaseline.days[1].meals[0].recipe.id,
            regeneratedWeek.days[1].meals[0].recipe.id)
        assertTrue(regeneratedWeek.days[1].meals[0].isPinned)
        assertTrue("Every unpinned meal on the selected day should change",
            regeneratedWeek.days[1].meals.drop(1).zip(
                regenerationBaseline.days[1].meals.drop(1))
                .all { (next, old) -> next.recipe.id != old.recipe.id })
        for (day in regeneratedWeek.days.indices) {
            if (day == 1) continue
            assertEquals("A day refresh must preserve every other day's dishes",
                regenerationBaseline.days[day].meals.map { it.recipe.id },
                regeneratedWeek.days[day].meals.map { it.recipe.id })
        }
        assertEquals(21, regeneratedWeek.days.sumOf { it.meals.size })
        assertEquals("Shopping must be re-aggregated from the edited week and saved pantry",
            ShoppingAggregation.fromDays(
                regeneratedWeek.days,
                regeneratedSnapshot.profile.household.toInt(),
                regeneratedSnapshot.pantryGrams
            ),
            regeneratedWeek.shopping
        )
        rule.onNodeWithTag("home-regenerate-day-message")
            .assertTextContains("Список покупок пересчитан", substring = true)
        ScreenshotEvidence.capture("foodplan-regenerated-day.png")

        // The added cost/reason rows can place the second meal below the
        // viewport after a day refresh. Bring the real card into view before
        // clicking so the following dialog assertion tests app behavior,
        // not an off-screen pointer.
        rule.onNodeWithTag("home-meal-1").performScrollTo().performClick()
        rule.waitUntil(timeoutMillis = 5_000) {
            rule.onAllNodesWithTag("home-serving-increase")
                .fetchSemanticsNodes().isNotEmpty()
        }
        val originalPortion = regeneratedWeek.days[1].meals[1].servings
        rule.onNodeWithTag("home-serving-increase").performScrollTo().performClick()
        val updatedPortionText = "${(originalPortion + 0.25).toString().replace('.', ',')}×"
        rule.onNodeWithTag("home-serving-count").assertTextContains(updatedPortionText)
        val portionSnapshot = awaitSnapshot(rule, store, "the updated serving size") {
            it.savedWeekSelection?.mealsByDay?.getOrNull(1)?.getOrNull(1)
                ?.servings == originalPortion + 0.25
        }
        val portionWeek = SavedWeekPlanner.restore(
            portionSnapshot.profile, portionSnapshot.tasteVotes,
            portionSnapshot.pantryGrams,
            RecipeConstructor.constructWeek(
                profile = portionSnapshot.profile,
                votes = portionSnapshot.tasteVotes,
                pantryGrams = portionSnapshot.pantryGrams,
                favoriteRecipeIds = portionSnapshot.favoriteRecipeIds,
                feedback = portionSnapshot.recipeFeedback),
            portionSnapshot.savedWeekSelection
        ) as PlanningResult.Success
        assertEquals(originalPortion + 0.25,
            portionWeek.days[1].meals[1].servings, 0.0)
        assertTrue("Changing one portion must update weekly purchases",
            portionWeek.shopping != regeneratedWeek.shopping)
        assertEquals(ShoppingAggregation.fromDays(portionWeek.days,
            portionSnapshot.profile.household.toInt(), portionSnapshot.pantryGrams),
            portionWeek.shopping)
        for (day in portionWeek.days.indices) {
            for (slot in portionWeek.days[day].meals.indices) {
                if (day == 1 && slot == 1) continue
                assertEquals("Other meal selections must survive a portion change",
                    regeneratedWeek.days[day].meals[slot].recipe.id,
                    portionWeek.days[day].meals[slot].recipe.id)
            }
        }
        ScreenshotEvidence.capture("foodplan-portion-updated.png")
        rule.onNodeWithText("Закрыть").performClick()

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

        // Enter a real home-stock quantity through Settings. The selected week
        // stays the same while the covered ingredient disappears from the live
        // Products list after DataStore emits the updated inventory.
        val stockedNeed = portionWeek.shopping.first { it.grams > 0 }
        val stockedIngredientId = stockedNeed.ingredient.id
        val stockedName = ShoppingDisplayNames.forIngredient(stockedIngredientId)
        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithTag("home-pantry-add").performScrollTo().performClick()
        rule.onNodeWithTag("pantry-choice-$stockedIngredientId")
            .performScrollTo().performClick()
        val pantryAmount = rule.onNodeWithTag("home-pantry-amount")
        pantryAmount.performTextReplacement(stockedNeed.grams.toString())
        pantryAmount.assertTextContains(stockedNeed.grams.toString())
        rule.onNodeWithTag("home-pantry-save").assertIsEnabled().performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithTag("home-pantry-save").fetchSemanticsNodes().isEmpty() ||
                rule.onAllNodesWithTag("home-pantry-save-error")
                    .fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue("The app should report a failed pantry write in the editor",
            rule.onAllNodesWithTag("home-pantry-save-error").fetchSemanticsNodes().isEmpty())
        val stocked = awaitSnapshot(rule, store, "the pantry stock used by this week") {
            it.pantryGrams[stockedIngredientId] == stockedNeed.grams &&
                it.savedWeekSelection == portionSnapshot.savedWeekSelection
        }
        assertEquals(stockedNeed.grams, stocked.pantryGrams[stockedIngredientId])
        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        assertTrue("A fully stocked ingredient must disappear from required purchases",
            rule.onAllNodesWithText(stockedName).fetchSemanticsNodes().isEmpty())
        ScreenshotEvidence.capture("foodplan-pantry-applied.png")

        // Editing strict restrictions after onboarding must invalidate the old
        // week in the real UI. Until the selected store has verified package
        // labels and traces, the planner must fail closed instead of showing
        // yesterday's unconstrained meals as if they were safe.
        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithText("Изменить настройки").performScrollTo().performClick()
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Аллергены (через запятую)")
            .performScrollTo().performTextReplacement("молоко")
        // TextField exposes the typed value through both EditableText and
        // InputText semantics, so a text-only selector is ambiguous here.
        // The saved DataStore assertion below verifies the exact value.
        ScreenshotEvidence.capture("foodplan-allergy-form.png")
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Привычки и кухня").assertExists()
        rule.onNodeWithText("Сохранить изменения").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithText("Измените параметры питания")
                .fetchSemanticsNodes().isEmpty()
        }
        rule.onNodeWithText("Покупки на неделю").assertExists()
        val allergic = awaitSnapshot(rule, store, "the edited milk allergy") {
            it.profile.allergens == "молоко" && it.savedWeekSelection != null
        }
        assertEquals("Editing profile must retain the stored meal selection for safe validation",
            portionSnapshot.savedWeekSelection, allergic.savedWeekSelection)
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithText("Пока не получилось составить меню").assertIsDisplayed()
        rule.onNodeWithText("Рацион при пищевой аллергии или непереносимости пока недоступен",
            substring = true).assertIsDisplayed()
        assertTrue("An old, unconstrained meal must not remain visible after adding an allergy",
            rule.onAllNodesWithTag("home-meal-0").fetchSemanticsNodes().isEmpty())
        ScreenshotEvidence.capture("foodplan-allergy-blocked.png")
    }

    @Test fun editedVeganDietAndStrictExclusionConstrainTheProductionWeek() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedFiles = File(target.cacheDir, "foodplan-vegan-flow-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val isolatedContext = object : ContextWrapper(target) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = isolatedFiles
        }
        val store = ProfileStore(isolatedContext)
        rule.setContent { MaterialTheme { FoodPlanApp(store,
            automaticCatalogReadingEnabled = false) } }

        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText("Возраст, лет", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Возраст, лет").performTextReplacement("30")
        rule.onNodeWithText("Рост, см").performScrollTo().performTextReplacement("170")
        rule.onNodeWithText("Вес, кг").performScrollTo().performTextReplacement("70")
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Тип питания и строгие ограничения").assertExists()
        rule.onNodeWithText("Веганский").performScrollTo().performClick()
        rule.onNodeWithTag("portrait-excluded-mushroom")
            .performScrollTo().performClick()
        rule.onNodeWithText("Далее").performClick()
        rule.onNodeWithText("Привычки и кухня").assertExists()
        rule.onNodeWithText("Максимум минут на приготовление")
            .performScrollTo().performTextReplacement("55")
        rule.onNodeWithText("Обычная готовка").performScrollTo().performClick()
        rule.onNodeWithText("Продолжить к выбору блюд").performClick()
        rule.onNodeWithText("Блюдо 1 из 25 · оценено 0 из 25").assertExists()

        val latest = AtomicReference<ProfileSnapshot?>(null)
        val observer = CoroutineScope(Dispatchers.IO).launch {
            store.snapshot.collect { latest.set(it) }
        }
        try {
            for (index in 0 until 25) {
                rule.onNodeWithTag("taste-choice-NEVER_TRIED").performClick()
                rule.waitUntil(timeoutMillis = 10_000) {
                    latest.get()?.tasteVotes?.size == index + 1
                }
            }
        } finally {
            observer.cancel()
        }

        rule.onNodeWithText("Покупки на неделю").assertIsDisplayed()
        rule.onNodeWithTag("home-store-choice-1").performScrollTo().performClick()
        selectMaxStoreVisits(rule, 2)
        rule.onNodeWithTag("home-store-visit-summary")
            .assertTextContains("максимум 2", substring = true)
        rule.onNodeWithTag("home-weekly-budget-exact-input")
            .performTextReplacement("25000")
        rule.onNodeWithText("Собрать список на неделю")
            .performScrollTo().assertIsEnabled().performClick()
        val saved = awaitSnapshot(rule, store, "the strict vegan portrait") {
            it.profile.budgetRub == "25000" && it.profile.diet == "Веганский" &&
                "mushroom" in it.profile.foodPortrait.restrictions.excludedIngredientIds &&
                it.tasteVotes.size == 25
        }
        assertEquals(setOf("Пятёрочка", "Магнит"), saved.profile.stores)
        assertEquals(2, saved.profile.maxStoreVisits)
        assertEquals(setOf("Плита", "Сковорода", "Кастрюля"), saved.profile.appliances)

        val result = RecipeConstructor.constructWeek(
            saved.profile, saved.tasteVotes, saved.pantryGrams,
            favoriteRecipeIds = saved.favoriteRecipeIds,
            feedback = saved.recipeFeedback
        )
        assertTrue("The actual saved portrait should produce a constrained week",
            result is PlanningResult.Success)
        val week = result as PlanningResult.Success
        val meals = week.days.flatMap { it.meals }
        val manuallyPricedIngredient = week.shopping.first { need ->
            need.grams > 0 && need.ingredient.id !in setOf("banana", "egg", "oil", "chickpeas")
        }.ingredient.id
        assertEquals(7, week.days.size)
        assertEquals(21, meals.size)
        assertTrue("Every selected recipe must satisfy the strict vegan diet",
            meals.all { "Веганский" in OfflineRecipes.diets(it.recipe) })
        assertTrue("A categorically excluded product must not reach any meal",
            meals.none { meal -> meal.recipe.ingredients.any { it.id == "mushroom" } })
        assertTrue("Recipes requiring an unavailable tool must be removed",
            meals.all { meal -> meal.recipe.preparation.requiredEquipment.all {
                it in saved.profile.appliances
            } })
        assertTrue("The shopping list must come from the constrained week",
            week.shopping.any { it.grams > 0 })

        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithText("Стоимость всей корзины неизвестна", substring = true)
            .assertExists()
        rule.onNodeWithTag("home-multistore-assignment").assertExists()
        rule.onNodeWithTag("home-toggle-manual-price-$manuallyPricedIngredient")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-manual-price-$manuallyPricedIngredient")
            .performScrollTo().performTextReplacement("49.99")
        rule.onNodeWithTag("home-manual-pack-$manuallyPricedIngredient")
            .performScrollTo().performTextReplacement("500")
        rule.onNodeWithTag("home-save-manual-price-$manuallyPricedIngredient")
            .performScrollTo().performClick()
        val manualPriceStore = saved.profile.stores.sorted().first()
        val priceKey = "${saved.profile.city}|$manualPriceStore|$manuallyPricedIngredient"
        awaitSnapshot(rule, store, "the explicit user price and package size") {
            it.manualPrices[priceKey] != null &&
                it.manualPricePackGrams[priceKey] == 500
        }
        rule.onNodeWithTag("home-manual-quote-$manuallyPricedIngredient")
            .assertTextContains("Оценка по вашей цене", substring = true)

        // A user price belongs to one retailer. Removing that retailer from
        // the selected set must make the same item UNKNOWN, then restoring the
        // retailer must recover the saved estimate through the production UI.
        rule.onNodeWithTag("home-edit-shopping").performScrollTo().performClick()
        rule.onNodeWithTag("home-store-choice-1").performScrollTo().performClick()
        rule.onNodeWithText("Собрать список на неделю")
            .performScrollTo().performClick()
        val pyaterochkaOnly = awaitSnapshot(rule, store,
            "the retailer changed to Pyaterochka only") {
            it.profile.stores == setOf("Пятёрочка") && it.profile.maxStoreVisits == 1
        }
        assertEquals(setOf("Пятёрочка"), pyaterochkaOnly.profile.stores)
        rule.waitForIdle()
        rule.onNodeWithText("Пятёрочка", substring = true).assertExists()
        rule.onNodeWithTag("home-manual-quote-$manuallyPricedIngredient")
            .assertDoesNotExist()
        rule.onNodeWithTag("home-unknown-purchase-needs")
            .assertExists()

        rule.onNodeWithTag("home-edit-shopping").performScrollTo().performClick()
        rule.onNodeWithTag("home-store-choice-1").performScrollTo().performClick()
        selectMaxStoreVisits(rule, 2)
        rule.onNodeWithText("Собрать список на неделю")
            .performScrollTo().performClick()
        val bothStores = awaitSnapshot(rule, store, "the saved retailer choice restored") {
            it.profile.stores == setOf("Пятёрочка", "Магнит") &&
                it.profile.maxStoreVisits == 2
        }
        assertEquals(setOf("Пятёрочка", "Магнит"), bothStores.profile.stores)
        rule.waitForIdle()
        rule.onNodeWithTag("home-manual-quote-$manuallyPricedIngredient")
            .assertTextContains("Оценка по вашей цене", substring = true)
        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-day-nutrition").assertExists()
        rule.onNodeWithTag("home-meal-0").assertExists()
        ScreenshotEvidence.capture("foodplan-vegan-week.png")
    }

    @Test fun confirmedPurchaseFlowsThroughTheRealAppIntoPantryAndShopping() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedFiles = File(target.cacheDir, "foodplan-purchase-flow-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val isolatedContext = object : ContextWrapper(target) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = isolatedFiles
        }
        val store = ProfileStore(isolatedContext)
        val profile = FoodProfile(
            age = "30", heightCm = "170", weightKg = "70", budgetRub = "63218",
            city = "Санкт-Петербург", stores = setOf("Пятёрочка"), household = "1",
            mealsPerDay = "3", cookingMinutes = "60"
        )
        val planned = RecipeConstructor.constructWeek(profile, emptyMap())
            as PlanningResult.Success
        val purchasedNeed = planned.shopping.first { it.grams in 1..500_000 }
        val originalWeekSelection = SavedWeekPlanner.capture(
            planned, profile, emptyMap(), emptyMap())
        runBlocking {
            store.save(profile)
            store.saveWeekSelection(originalWeekSelection)
        }
        val beforeUi = runBlocking { store.snapshot.first() }
        assertEquals("The test's initial week must survive DataStore round-trip",
            originalWeekSelection, beforeUi.savedWeekSelection)
        assertEquals("DataStore must preserve the profile that selected this week",
            profile, beforeUi.profile)
        assertTrue("An isolated purchase flow must not inherit taste votes",
            beforeUi.tasteVotes.isEmpty())
        assertTrue("An isolated purchase flow must not inherit pantry stock",
            beforeUi.pantryGrams.isEmpty())
        assertEquals("DataStore round-trip must preserve the saved week fingerprint",
            originalWeekSelection.profileFingerprint,
            SavedWeekPlanner.profileFingerprint(beforeUi.profile, beforeUi.tasteVotes,
                beforeUi.pantryGrams))
        val beforeUiPlan = SavedWeekPlanner.restore(
            beforeUi.profile, beforeUi.tasteVotes, beforeUi.pantryGrams,
            RecipeConstructor.constructWeek(beforeUi.profile, beforeUi.tasteVotes,
                beforeUi.pantryGrams, favoriteRecipeIds = beforeUi.favoriteRecipeIds,
                feedback = beforeUi.recipeFeedback),
            beforeUi.savedWeekSelection
        ) as PlanningResult.Success
        assertEquals("Restoring the initial DataStore week must not rerank its meals",
            planned.days.flatMap { it.meals }.map { it.recipe.id },
            beforeUiPlan.days.flatMap { it.meals }.map { it.recipe.id })

        rule.setContent { MaterialTheme {
            FoodPlanApp(store, automaticCatalogReadingEnabled = false)
        } }
        val purchaseTag = "home-confirm-purchase-${purchasedNeed.ingredient.id}"
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithTag(purchaseTag).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag(purchaseTag).performScrollTo().performClick()
        rule.onNodeWithTag("home-purchase-grams")
            .performTextReplacement(purchasedNeed.grams.toString())
        rule.onNodeWithTag("home-purchase-confirm").assertIsEnabled().performClick()

        val saved = awaitSnapshot(rule, store, "the confirmed package in household stock") {
            it.pantryGrams[purchasedNeed.ingredient.id] == purchasedNeed.grams &&
                it.savedWeekSelection != null
        }
        assertEquals(purchasedNeed.grams, saved.pantryItems.single {
            it.ingredientId == purchasedNeed.ingredient.id && it.lotId != null
        }.grams)
        assertEquals("A stock-only purchase must preserve the selected week",
            originalWeekSelection, saved.savedWeekSelection)
        val recomputed = SavedWeekPlanner.restore(
            saved.profile, saved.tasteVotes, saved.pantryGrams,
            RecipeConstructor.constructWeek(saved.profile, saved.tasteVotes,
                saved.pantryGrams, favoriteRecipeIds = saved.favoriteRecipeIds,
                feedback = saved.recipeFeedback),
            saved.savedWeekSelection
        ) as PlanningResult.Success
        val recomputedNeed = recomputed.shopping.firstOrNull {
            it.ingredient.id == purchasedNeed.ingredient.id
        }
        assertEquals("The confirmed purchase must not rerank the selected week",
            originalWeekSelection.mealsByDay.flatten().map { it.recipeId },
            recomputed.days.flatMap { it.meals }.map { it.recipe.id })
        assertNotNull("The unchanged week should retain its ingredient demand",
            recomputedNeed)
        assertEquals("The confirmed quantity must cover the unchanged week's full need; " +
            "initial=$purchasedNeed, after=$recomputedNeed, stock=${saved.pantryGrams}",
            0, recomputedNeed!!.grams)
        assertEquals(purchasedNeed.grams, recomputedNeed.pantryUsed)
        assertEquals(planned.days.flatMap { it.meals }.map { it.recipe.id },
            recomputed.days.flatMap { it.meals }.map { it.recipe.id })
        rule.waitForIdle()
        ScreenshotEvidence.capture("foodplan-after-purchase.png")
        rule.onNodeWithTag(purchaseTag).assertDoesNotExist()
    }

}
