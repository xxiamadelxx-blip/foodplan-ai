package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.RecipeConstructor
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.KitchenEquipment
import com.foodplan.domain.MealReplacement
import com.foodplan.domain.NoveltyPreference
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.RecipePreparationRules
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.ShoppingAggregation
import com.foodplan.domain.ShoppingDisplayNames
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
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

    @Test fun newUserCanSetProfileChooseBudgetGenerateWeekReplaceMealAndSeeShopping() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(target, "foodplan-flow")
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
        val surveyed = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "all 25 taste votes") {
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

        // Profile A: set its 100 ₽ limit through the actual Products section.
        val exactBudgetInput = rule.onNodeWithTag("home-weekly-budget-exact-input")
        exactBudgetInput.assertIsDisplayed()
        exactBudgetInput.performTextReplacement("100")
        exactBudgetInput.assertTextContains("100")
        exactBudgetInput.performImeAction()
        rule.onNodeWithText("Собрать список на неделю")
            .assertIsEnabled()
            .performScrollTo()
            .performClick()
        rule.waitForIdle()
        val configured = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "profile A's exact minimum weekly budget") {
            it.profile.budgetRub == "100" && it.savedWeekSelection != null
        }
        ScreenshotEvidence.capture("foodplan-after-budget.png")
        assertEquals(setOf("Пятёрочка"), configured.profile.stores)
        assertEquals(setOf("Плита", "Сковорода", "Кастрюля"),
            configured.profile.appliances)
        assertTrue("Soft dislikes must reach the persisted portrait",
            "salmon" in configured.profile.foodPortrait.preferences.dislikedIngredientIds)
        FoodPlanFlowTestSupport.awaitTag(rule, "home-unknown-purchase-needs")
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithText("На неделю: 100 ₽", substring = true).assertExists()
        rule.onNodeWithText("Стоимость всей корзины неизвестна", substring = true)
            .assertExists()
        rule.onNodeWithText("Пока нет достаточных актуальных цен", substring = true)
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
        val persistedIds = requireNotNull(configured.savedWeekSelection)
            .mealsByDay.flatten().map { it.recipeId }
        assertEquals("DataStore must persist the exact deterministic profile A week",
            baseline.days.flatMap { it.meals }.map { it.recipe.id }, persistedIds)
        assertTrue("Profile A's disliked salmon preference must reach deterministic ranking",
            "salmon" in configured.profile.foodPortrait.preferences.dislikedIngredientIds)
        val neutralTasteProfile = configured.profile.copy(
            foodPortrait = configured.profile.foodPortrait.copy(
                preferences = configured.profile.foodPortrait.preferences.copy(
                    dislikedIngredientIds = configured.profile.foodPortrait.preferences
                        .dislikedIngredientIds - "salmon"
                )
            )
        )
        val neutralTasteResult = RecipeConstructor.constructWeek(
            neutralTasteProfile, configured.tasteVotes, configured.pantryGrams
        )
        assertTrue("The control profile must remain plannable",
            neutralTasteResult is PlanningResult.Success)
        val neutralTasteWeek = neutralTasteResult as PlanningResult.Success
        assertTrue("Disliking salmon must change the week ranking when safe alternatives exist",
            baseline.days.flatMap { it.meals }.map { it.recipe.id } !=
                neutralTasteWeek.days.flatMap { it.meals }.map { it.recipe.id })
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
        FoodPlanFlowTestSupport.awaitTag(rule, "home-meal-0")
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
        val saved = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "the replacement week and explicit feedback") {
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
        val cookingConfirmed = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "the cooking confirmation history") {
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
        val pinnedSnapshot = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "the pinned selected meal") {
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
        val regeneratedSnapshot = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "the regenerated day selection") {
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
        val portionSnapshot = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "the updated serving size") {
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
        FoodPlanFlowTestSupport.awaitTag(rule, "home-unknown-purchase-needs")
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
        val stocked = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "the pantry stock used by this week") {
            it.pantryGrams[stockedIngredientId] == stockedNeed.grams &&
                it.savedWeekSelection == portionSnapshot.savedWeekSelection
        }
        assertEquals(stockedNeed.grams, stocked.pantryGrams[stockedIngredientId])
        rule.onNodeWithText("Продукты").performClick()
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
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
        val allergic = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "the edited milk allergy") {
            it.profile.allergens == "молоко" && it.savedWeekSelection != null
        }
        assertEquals("Editing profile must retain the stored meal selection for safe validation",
            portionSnapshot.savedWeekSelection, allergic.savedWeekSelection)
        rule.onNodeWithText("Рецепты").performClick()
        FoodPlanFlowTestSupport.awaitText(rule, "Пока не получилось составить меню")
        rule.onNodeWithText("Пока не получилось составить меню").assertIsDisplayed()
        rule.onNodeWithText("Рацион при пищевой аллергии или непереносимости пока недоступен",
            substring = true).assertIsDisplayed()
        assertTrue("An old, unconstrained meal must not remain visible after adding an allergy",
            rule.onAllNodesWithTag("home-meal-0").fetchSemanticsNodes().isEmpty())
        ScreenshotEvidence.capture("foodplan-allergy-blocked.png")
    }

    @Test fun editedVeganDietAndStrictExclusionConstrainTheProductionWeek() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(target, "foodplan-vegan-flow")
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
            .performTextReplacement("5000")
        rule.onNodeWithTag("home-weekly-budget-exact-input")
            .assertTextContains("5000")
        rule.onNodeWithTag("home-weekly-budget-exact-input").performImeAction()
        rule.waitForIdle()
        rule.onNodeWithText("Собрать список на неделю")
            .performScrollTo().assertIsEnabled().performClick()
        FoodPlanFlowTestSupport.awaitText(rule, "На неделю: 5000 ₽", substring = true)
        val saved = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "the strict vegan portrait") {
            it.profile.budgetRub == "5000" && it.profile.diet == "Веганский" &&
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

        FoodPlanFlowTestSupport.awaitTag(rule, "home-unknown-purchase-needs")
        rule.onNodeWithText("Продукты на 7 дней").assertExists()
        rule.onNodeWithText("Стоимость всей корзины неизвестна", substring = true)
            .assertExists()
        rule.onNodeWithText("Пока нет достаточных актуальных цен", substring = true)
            .assertExists()
        rule.onNodeWithTag("home-multistore-assignment").assertExists()
        val manualPriceStore = saved.profile.stores.sorted().first()
        rule.onNodeWithTag("home-edit-shopping").performScrollTo().performClick()
        rule.onNodeWithTag("home-price-entry-store-$manualPriceStore")
            .performScrollTo().performClick().assertIsSelected()
        rule.onNodeWithTag("home-save-shopping-choices")
            .performScrollTo().assertIsEnabled().performClick()
        FoodPlanFlowTestSupport.awaitText(rule, "Настройки покупок сохранены")
        rule.waitForIdle()
        rule.onNodeWithTag("home-toggle-manual-price-$manuallyPricedIngredient")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-manual-price-$manuallyPricedIngredient")
            .performScrollTo().performTextReplacement("49.99")
        rule.onNodeWithTag("home-manual-pack-$manuallyPricedIngredient")
            .performScrollTo().performTextReplacement("500")
        rule.onNodeWithTag("home-save-manual-price-$manuallyPricedIngredient")
            .performScrollTo().assertIsEnabled().performClick()
        FoodPlanFlowTestSupport.awaitText(
            rule, "Сохранили вашу цену и фасовку", substring = true
        )
        val priceKey = "${saved.profile.city}|$manualPriceStore|$manuallyPricedIngredient"
        FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "the explicit user price and package size") {
            it.manualPrices[priceKey] != null &&
                it.manualPricePackGrams[priceKey] == 500
        }
        rule.onNodeWithTag("home-manual-price-saved")
            .assertTextContains("Сохранили вашу цену", substring = true)
        rule.onNodeWithTag("home-manual-quote-$manuallyPricedIngredient")
            .assertTextContains("Оценка по вашей цене", substring = true)

        // A user price belongs to one retailer. Removing that retailer from
        // the selected set must make the same item UNKNOWN, then restoring the
        // retailer must recover the saved estimate through the production UI.
        rule.onNodeWithTag("home-edit-shopping").performScrollTo().performClick()
        rule.onNodeWithTag("home-store-choice-1").performScrollTo().assertIsSelected()
            .performClick()
        rule.onNodeWithTag("home-store-choice-1").assertIsNotSelected()
        rule.onNodeWithTag("home-save-shopping-choices")
            .performScrollTo().assertIsEnabled().performClick()
        FoodPlanFlowTestSupport.awaitText(rule, "Настройки покупок сохранены")
        val pyaterochkaOnly = FoodPlanFlowTestSupport.awaitSnapshot(rule, store,
            "the retailer changed to Pyaterochka only") {
            it.profile.stores == setOf("Пятёрочка") && it.profile.maxStoreVisits == 1
        }
        assertEquals(setOf("Пятёрочка"), pyaterochkaOnly.profile.stores)
        rule.waitForIdle()
        rule.onNodeWithTag("home-retailer-price-not-supported")
            .assertIsDisplayed().assertTextContains("Пятёрочка", substring = true)
        rule.onNodeWithTag("home-manual-quote-$manuallyPricedIngredient")
            .assertDoesNotExist()
        rule.onNodeWithTag("home-unknown-purchase-needs")
            .assertExists()

        rule.onNodeWithTag("home-edit-shopping").performScrollTo().performClick()
        rule.onNodeWithTag("home-store-choice-1").performScrollTo().assertIsNotSelected()
            .performClick()
        rule.onNodeWithTag("home-store-choice-1").assertIsSelected()
        selectMaxStoreVisits(rule, 2)
        rule.onNodeWithTag("home-save-shopping-choices")
            .performScrollTo().assertIsEnabled().performClick()
        FoodPlanFlowTestSupport.awaitText(rule, "Настройки покупок сохранены")
        val bothStores = FoodPlanFlowTestSupport.awaitSnapshot(rule, store, "the saved retailer choice restored") {
            it.profile.stores == setOf("Пятёрочка", "Магнит") &&
                it.profile.maxStoreVisits == 2
        }
        assertEquals(setOf("Пятёрочка", "Магнит"), bothStores.profile.stores)
        rule.waitForIdle()
        rule.onNodeWithTag("home-manual-quote-$manuallyPricedIngredient")
            .assertTextContains("Оценка по вашей цене", substring = true)
        rule.onNodeWithText("Рецепты").performClick()
        FoodPlanFlowTestSupport.awaitTag(rule, "home-meal-0")
        rule.onNodeWithTag("home-day-nutrition").assertExists()
        rule.onNodeWithTag("home-meal-0").assertExists()
        ScreenshotEvidence.capture("foodplan-vegan-week.png")
    }

    @Test fun removingOvenFromEditedKitchenDropsIncompatiblePinAndPersistsReplannedWeek() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(target, "foodplan-kitchen-counterfactual")
        val fullKitchen = KitchenEquipment.choices.toSet()
        val profile = FoodProfile(
            age = "30", heightCm = "170", weightKg = "70", budgetRub = "5000",
            city = "Санкт-Петербург", stores = setOf("Магнит"), household = "2",
            mealsPerDay = "3", cookingMinutes = "120", cookingEffort = CookingEffort.ALL_OUT,
            appliances = fullKitchen
        )
        val base = RecipeConstructor.constructWeek(profile) as PlanningResult.Success
        val ovenBreakfast = MealReplacement.alternatives(
            profile, emptyMap(), base, 0, 0, maxResults = OfflineRecipes.recipes.size
        ).first { "Духовка" in it.preparation.requiredEquipment }
        val compatibleMain = MealReplacement.alternatives(
            profile, emptyMap(), base, 0, 1, maxResults = OfflineRecipes.recipes.size
        ).first { "Духовка" !in it.preparation.requiredEquipment }
        val withCompatiblePin = MealReplacement.replace(
            profile, emptyMap(), base, 0, 1, compatibleMain.id
        ) as PlanningResult.Success
        val selectedWeek = withCompatiblePin.copy(days = withCompatiblePin.days.mapIndexed { day, plannedDay ->
            if (day != 0) plannedDay else plannedDay.copy(meals = plannedDay.meals.mapIndexed { slot, meal ->
                when (slot) {
                    0 -> meal.copy(recipe = ovenBreakfast,
                        nutrition = OfflineRecipes.nutrition(ovenBreakfast) * meal.servings,
                        isPinned = true)
                    1 -> meal.copy(isPinned = true)
                    else -> meal
                }
            })
        })
        val oldSelection = SavedWeekPlanner.capture(selectedWeek, profile, emptyMap(), emptyMap())
        runBlocking {
            store.save(profile)
            store.saveWeekSelection(oldSelection)
        }
        val initial = runBlocking { store.snapshot.first() }
        assertEquals(ovenBreakfast.id, initial.savedWeekSelection?.mealsByDay?.get(0)?.get(0)?.recipeId)

        val appCompositionGeneration = mutableIntStateOf(0)
        rule.setContent { MaterialTheme {
            key(appCompositionGeneration.intValue) {
                FoodPlanApp(store, automaticCatalogReadingEnabled = false)
            }
        } }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithText("Изменить настройки").performScrollTo().performClick()
        repeat(3) { rule.onNodeWithText("Далее").performClick() }
        rule.onNodeWithText("Привычки и кухня").assertExists()
        rule.onNodeWithText("Духовка").performScrollTo().assertIsSelected().performClick()
        rule.onNodeWithText("Духовка").assertIsNotSelected()
        rule.onNodeWithText("Сохранить изменения").performClick()

        val expectedKitchen = fullKitchen - "Духовка"
        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithText(
            "Техника: ${expectedKitchen.sorted().joinToString(", ")}"
        ).assertExists()

        val editedProfile = FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "the oven was removed from the saved kitchen profile"
        ) { "Духовка" !in it.profile.appliances }
        rule.onNodeWithText("Рецепты").performClick()
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        FoodPlanFlowTestSupport.awaitTag(rule, "home-meal-0")
        rule.onNodeWithTag("home-pinned-warning").assertExists()
        rule.onNodeWithText(ovenBreakfast.name).assertDoesNotExist()
        rule.onNodeWithTag("home-meal-1")
            .assertTextContains(compatibleMain.name, substring = true)
        ScreenshotEvidence.capture("foodplan-kitchen-without-oven.png")

        val updated = FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "profile change must persist the repaired weekly selection"
        ) { snapshot ->
            snapshot.profile == editedProfile.profile &&
                snapshot.savedWeekSelection?.profileFingerprint ==
                SavedWeekPlanner.profileFingerprint(
                    snapshot.profile, snapshot.tasteVotes, snapshot.pantryGrams
                )
        }
        val saved = requireNotNull(updated.savedWeekSelection)
        assertEquals(compatibleMain.id, saved.mealsByDay[0][1].recipeId)
        assertTrue("Only recipes that meet the edited kitchen profile may be saved",
            saved.mealsByDay.flatten().all { selection ->
                val recipe = OfflineRecipes.recipes.first { it.id == selection.recipeId }
                RecipePreparationRules.eligible(recipe.preparation, updated.profile)
            })

        val recomputed = SavedWeekPlanner.restore(
            updated.profile, updated.tasteVotes, updated.pantryGrams,
            RecipeConstructor.constructWeek(
                updated.profile, updated.tasteVotes, updated.pantryGrams,
                favoriteRecipeIds = updated.favoriteRecipeIds,
                feedback = updated.recipeFeedback
            ), saved
        ) as PlanningResult.Success
        assertEquals(7, recomputed.days.size)
        assertTrue(recomputed.days.flatMap { it.meals }.all { meal ->
            RecipePreparationRules.eligible(meal.recipe.preparation, updated.profile)
        })
        assertEquals(ShoppingAggregation.fromDays(
            recomputed.days, updated.profile.household.toInt(), updated.pantryGrams
        ), recomputed.shopping)
        assertEquals(compatibleMain.id, recomputed.days[0].meals[1].recipe.id)

        // Dispose the entire production app composition, then reconstruct it
        // from DataStore exactly as after relaunch. The repaired week must not
        // resurrect the oven recipe or lose the compatible pin.
        rule.runOnIdle { appCompositionGeneration.intValue++ }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        val relaunched = runBlocking { store.snapshot.first() }
        assertEquals(saved, relaunched.savedWeekSelection)
        assertEquals(recomputed.shopping, ShoppingAggregation.fromDays(
            recomputed.days, relaunched.profile.household.toInt(), relaunched.pantryGrams
        ))
        rule.onNodeWithText("Рецепты").performClick()
        FoodPlanFlowTestSupport.awaitTag(rule, "home-meal-0")
        rule.onNodeWithText(ovenBreakfast.name).assertDoesNotExist()
        rule.onNodeWithTag("home-meal-1").assertTextContains(
            compatibleMain.name, substring = true
        )
        rule.onNodeWithTag("home-pinned-warning").assertDoesNotExist()

        rule.onNodeWithText("Продукты").performClick()
        rule.onNodeWithText("На 2 чел. · ${recomputed.shopping.count { it.grams > 0 }} продуктов")
            .assertExists()
    }

    @Test fun loweringBudgetShowsKnownPriceShortfallWithoutUnpinningMeals() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(target, "foodplan-budget-counterfactual")
        val profile = FoodProfile(
            age = "34", heightCm = "170", weightKg = "70", budgetRub = "63218",
            city = "Санкт-Петербург", stores = setOf("Пятёрочка"), household = "1",
            mealsPerDay = "3", cookingMinutes = "90",
            appliances = setOf("Плита", "Сковорода", "Кастрюля")
        )
        val baseline = RecipeConstructor.constructWeek(profile, emptyMap(), emptyMap())
            as PlanningResult.Success
        val quotedNeed = baseline.shopping.first { need ->
            need.grams > 0 &&
                need.ingredient.id !in setOf("banana", "egg", "oil", "chickpeas")
        }
        val capturedSelection = SavedWeekPlanner.capture(
            baseline, profile, emptyMap(), emptyMap()
        )
        val pinnedSelection = capturedSelection.copy(mealsByDay =
            capturedSelection.mealsByDay.map { day -> day.map { it.copy(isPinned = true) } })

        runBlocking {
            store.save(profile)
            // These are explicit user estimates in the test account, not live
            // retailer observations or evidence of actual market prices.
            OfflineRecipes.ingredients.values.forEach { ingredient ->
                store.saveManualPrice(
                    profile.city, "Пятёрочка", ingredient.id, 10_000L,
                    ingredient.packGrams
                )
            }
            store.saveWeekSelection(pinnedSelection)
        }
        val seeded = runBlocking { store.snapshot.first() }
        val scope = "${profile.city}|Пятёрочка|"
        val scopedPrices = seeded.manualPrices.filterKeys { it.startsWith(scope) }
            .mapKeys { it.key.removePrefix(scope) }
        val scopedPacks = seeded.manualPricePackGrams.filterKeys { it.startsWith(scope) }
            .mapKeys { it.key.removePrefix(scope) }
        val estimatedAtMinimumBudget = com.foodplan.domain.ManualBasketPrices.estimate(
            baseline.shopping, scopedPrices, "100", scopedPacks
        )
        assertTrue("The user estimate fixture must prove that the known subtotal exceeds 100 ₽",
            estimatedAtMinimumBudget.knownTotalKopeks > 10_000L)

        rule.setContent { MaterialTheme { FoodPlanApp(store,
            automaticCatalogReadingEnabled = false) } }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        rule.onNodeWithText("На неделю: 63218 ₽", substring = true).assertExists()
        rule.onNodeWithTag("home-edit-shopping").performClick()
        rule.onNodeWithTag("home-weekly-budget-exact-input")
            .performScrollTo().performTextReplacement("100")
        rule.onNodeWithTag("home-weekly-budget-exact-input").performImeAction()
        rule.onNodeWithTag("home-save-shopping-choices")
            .performScrollTo().assertIsEnabled().performClick()
        FoodPlanFlowTestSupport.awaitText(rule, "Настройки покупок сохранены")
        val lowered = FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "the lower weekly budget"
        ) { it.profile.budgetRub == "100" }
        assertEquals("Changing budget alone must preserve the user's pinned week",
            pinnedSelection, lowered.savedWeekSelection)
        FoodPlanFlowTestSupport.awaitTag(rule, "home-budget-exceeded")
        rule.onNodeWithTag("home-budget-exceeded").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("home-manual-quote-${quotedNeed.ingredient.id}")
            .assertTextContains("Оценка по вашей цене", substring = true)
        if (estimatedAtMinimumBudget.missingLines > 0) {
            rule.onNodeWithText("Стоимость всей корзины неизвестна", substring = true)
                .assertExists()
        } else {
            rule.onNodeWithText("Корзина превышает бюджет", substring = true).assertExists()
        }
        ScreenshotEvidence.capture("foodplan-budget-shortfall.png")
    }

    @Test fun confirmedPurchaseFlowsThroughTheRealAppIntoPantryAndShopping() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(target, "foodplan-purchase-flow")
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
        val purchaseObservation = FoodPlanFlowTestSupport.observeSnapshots(store)
        val saved = try {
            assertTrue("DataStore observer must start before purchase confirmation",
                purchaseObservation.awaitInitial())
            rule.waitUntil(timeoutMillis = 30_000) {
                rule.onAllNodesWithTag(purchaseTag).fetchSemanticsNodes().isNotEmpty()
            }
            rule.onNodeWithTag(purchaseTag).performScrollTo().performClick()
            rule.onNodeWithTag("home-purchase-grams")
                .performTextReplacement(purchasedNeed.grams.toString())
            rule.onNodeWithTag("home-purchase-confirm").assertIsEnabled().performClick()

            FoodPlanFlowTestSupport.awaitSnapshot(
                rule, purchaseObservation, "the confirmed package in household stock"
            ) {
                it.pantryGrams[purchasedNeed.ingredient.id] == purchasedNeed.grams &&
                    it.savedWeekSelection != null
            }
        } finally {
            purchaseObservation.cancel()
        }
        rule.onNodeWithTag("home-purchase-saved").performScrollTo()
            .assertTextContains("Добавили", substring = true)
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

    @Test fun wholeRicePackageQuoteAndSurplusFlowThroughRealShoppingUi() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(target, "foodplan-whole-pack-surplus")
        val profile = FoodProfile(
            age = "30", heightCm = "170", weightKg = "70", budgetRub = "63218",
            city = "Санкт-Петербург", stores = setOf("Пятёрочка"), household = "1",
            mealsPerDay = "3", cookingMinutes = "60",
            cookingEffort = CookingEffort.ALL_OUT,
            appliances = KitchenEquipment.choices.toSet()
        )
        val baseline = RecipeConstructor.constructWeek(profile, emptyMap())
            as PlanningResult.Success
        val riceRecipe = OfflineRecipes.recipes.first {
            it.id == "main_chicken_rice_broccoli_pan"
        }
        val selectedDays = baseline.days.map { day ->
            val mainSlot = day.meals.indexOfFirst { it.recipe.type == riceRecipe.type }
            assertTrue("Every day must have a main-meal slot", mainSlot >= 0)
            day.copy(meals = day.meals.mapIndexed { index, meal ->
                if (index == mainSlot) meal.copy(
                    recipe = riceRecipe,
                    servings = 0.75,
                    nutrition = OfflineRecipes.nutrition(riceRecipe) * 0.75,
                    isPinned = true
                ) else meal
            })
        }
        val initialPlan = PlanningResult.Success(
            selectedDays,
            ShoppingAggregation.fromDays(selectedDays, household = 1),
            baseline.calorieTargetEstimate,
            baseline.warnings
        )
        val originalWeekSelection = SavedWeekPlanner.capture(
            initialPlan, profile, emptyMap(), emptyMap()
        )
        val riceNeed = initialPlan.shopping.single { it.ingredient.id == "rice" }
        val purchasedPackGrams = 900
        assertTrue("The fixed week must need less than one 900 g rice package",
            riceNeed.grams in 1 until purchasedPackGrams)
        val expectedSurplus = purchasedPackGrams - riceNeed.grams
        runBlocking {
            store.save(profile)
            store.saveWeekSelection(originalWeekSelection)
        }

        rule.setContent { MaterialTheme {
            FoodPlanApp(store, automaticCatalogReadingEnabled = false)
        } }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        val observation = FoodPlanFlowTestSupport.observeSnapshots(store)
        try {
            assertTrue("The production DataStore observer must start before edits",
                observation.awaitInitial())
            rule.onNodeWithTag("home-toggle-manual-price-rice")
                .performScrollTo().performClick()
            rule.onNodeWithTag("home-manual-price-rice")
                .performScrollTo().performTextReplacement("89.90")
            rule.onNodeWithTag("home-manual-pack-rice")
                .performScrollTo().performTextReplacement(purchasedPackGrams.toString())
            rule.onNodeWithTag("home-save-manual-price-rice")
                .performScrollTo().assertIsEnabled().performClick()
            FoodPlanFlowTestSupport.awaitText(
                rule, "Сохранили вашу цену и фасовку", substring = true
            )

            val priceKey = "${profile.city}|Пятёрочка|rice"
            val pricedSnapshot = FoodPlanFlowTestSupport.awaitSnapshot(
                rule, observation, "the synthetic 900 g rice package estimate"
            ) { snapshot ->
                snapshot.manualPrices[priceKey] == 8_990L &&
                    snapshot.manualPricePackGrams[priceKey] == purchasedPackGrams &&
                    snapshot.savedWeekSelection == originalWeekSelection
            }
            assertEquals("The fixed selected week must survive price entry",
                originalWeekSelection, pricedSnapshot.savedWeekSelection)
            rule.onNodeWithTag("home-manual-quote-rice")
                .performScrollTo().assertTextContains("1 уп. по 900 г", substring = true)
                .assertTextContains("~89.90 ₽", substring = true)
            rule.onNodeWithText(
                "Введённые фасовка и цена не подтверждены магазином.", substring = true
            ).assertExists()
            rule.onNodeWithText(
                "Остаток после недели: ~$expectedSurplus г.", substring = true
            ).performScrollTo().assertExists()
            ScreenshotEvidence.capture("foodplan-whole-rice-package-surplus.png")

            val purchaseTag = "home-confirm-purchase-rice"
            rule.onNodeWithTag(purchaseTag).performScrollTo().performClick()
            val purchaseAmount = rule.onNodeWithTag("home-purchase-grams")
                .fetchSemanticsNode().config[SemanticsProperties.EditableText].text
            assertEquals("The whole package should be prefilled in the editable field",
                "900", purchaseAmount)
            ScreenshotEvidence.capture("foodplan-rice-package-confirmation.png")
            rule.onNodeWithTag("home-purchase-confirm").assertIsEnabled().performClick()
            val saved = FoodPlanFlowTestSupport.awaitSnapshot(
                rule, observation, "the confirmed full rice package"
            ) { snapshot ->
                snapshot.pantryGrams["rice"] == purchasedPackGrams &&
                    snapshot.savedWeekSelection == originalWeekSelection
            }

            rule.waitUntil(timeoutMillis = 90_000) {
                rule.onAllNodesWithTag("home-plan-settled")
                    .fetchSemanticsNodes().isNotEmpty() &&
                    rule.onAllNodesWithTag(purchaseTag)
                        .fetchSemanticsNodes().isEmpty()
            }
            assertEquals("The full package quantity must be persisted in home stock",
                purchasedPackGrams, saved.pantryGrams["rice"])
            assertEquals("The receipt lot must retain the package amount",
                purchasedPackGrams, saved.pantryItems.single {
                    it.ingredientId == "rice" && it.lotId != null
                }.grams)
            assertEquals("Purchasing must not replace the selected week",
                originalWeekSelection, saved.savedWeekSelection)
            val recomputed = SavedWeekPlanner.restore(
                saved.profile, saved.tasteVotes, saved.pantryGrams,
                RecipeConstructor.constructWeek(saved.profile, saved.tasteVotes,
                    saved.pantryGrams, favoriteRecipeIds = saved.favoriteRecipeIds,
                    feedback = saved.recipeFeedback),
                saved.savedWeekSelection
            ) as PlanningResult.Success
            val remainingRice = recomputed.shopping.single { it.ingredient.id == "rice" }
            assertEquals("The stored package must cover the fixed week's rice demand",
                0, remainingRice.grams)
            assertEquals(riceNeed.grams, remainingRice.pantryUsed)
            assertEquals("Unused rice should remain in pantry after the week's demand",
                expectedSurplus, saved.pantryGrams.getValue("rice") - remainingRice.pantryUsed)
            assertEquals("The exact recipe sequence must remain selected",
                originalWeekSelection.mealsByDay.flatten().map { it.recipeId },
                recomputed.days.flatMap { day -> day.meals.map { it.recipe.id } })

            rule.onNodeWithTag("home-purchase-saved").performScrollTo()
                .assertTextContains("Добавили", substring = true)
            rule.onNodeWithTag("home-plan-settled").assertExists()
            rule.onNodeWithTag(purchaseTag).assertDoesNotExist()
            ScreenshotEvidence.capture("foodplan-rice-purchase-saved.png")
        } finally {
            observation.cancel()
        }
    }

    @Test fun expiredPantryLotDoesNotReduceShoppingUntilItsDateIsCorrectedInSettings() {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(
            target, "foodplan-expired-pantry"
        )
        val profile = FoodProfile(
            age = "30", heightCm = "170", weightKg = "70", budgetRub = "63218",
            city = "Санкт-Петербург", stores = setOf("Пятёрочка"), household = "1",
            mealsPerDay = "3", cookingMinutes = "60",
            cookingEffort = CookingEffort.ALL_OUT,
            appliances = KitchenEquipment.choices.toSet()
        )
        val baseline = RecipeConstructor.constructWeek(profile, emptyMap())
            as PlanningResult.Success
        val riceRecipe = OfflineRecipes.recipes.first {
            it.id == "main_chicken_rice_broccoli_pan"
        }
        val selectedDays = baseline.days.map { day ->
            val mainSlot = day.meals.indexOfFirst { it.recipe.type == riceRecipe.type }
            assertTrue("Every day must have a main-meal slot", mainSlot >= 0)
            day.copy(meals = day.meals.mapIndexed { index, meal ->
                if (index == mainSlot) meal.copy(
                    recipe = riceRecipe,
                    servings = 0.75,
                    nutrition = OfflineRecipes.nutrition(riceRecipe) * 0.75,
                    isPinned = true
                ) else meal
            })
        }
        val initialPlan = PlanningResult.Success(
            selectedDays,
            ShoppingAggregation.fromDays(selectedDays, household = 1),
            baseline.calorieTargetEstimate,
            baseline.warnings
        )
        val originalWeekSelection = SavedWeekPlanner.capture(
            initialPlan, profile, emptyMap(), emptyMap()
        )
        val riceNeed = initialPlan.shopping.single { it.ingredient.id == "rice" }
        val today = java.time.LocalDate.now()
        val expiredDate = today.minusDays(1).toString()
        val correctedDate = today.plusDays(1).toString()
        runBlocking {
            store.save(profile)
            store.savePantryItem("rice", riceNeed.grams, expiredDate)
            store.saveWeekSelection(originalWeekSelection)
        }
        val beforeUi = runBlocking { store.snapshot.first() }
        assertEquals("Expired rice should remain visible as inventory, not usable stock",
            emptyMap<String, Int>(), beforeUi.pantryGrams)
        assertEquals(riceNeed.grams, beforeUi.pantryItems.single {
            it.ingredientId == "rice"
        }.grams)
        assertEquals(originalWeekSelection, beforeUi.savedWeekSelection)

        val observation = FoodPlanFlowTestSupport.observeSnapshots(store)
        try {
            assertTrue("The production DataStore observer must start before editing expiry",
                observation.awaitInitial())
            rule.setContent { MaterialTheme {
                FoodPlanApp(store, automaticCatalogReadingEnabled = false)
            } }
            FoodPlanFlowTestSupport.awaitPlanSettled(rule)
            rule.onNodeWithTag("home-unknown-quote-rice")
                .performScrollTo().assertExists()
            rule.onNodeWithTag("home-expired-stock-warning-rice")
                .performScrollTo()
                .assertTextContains("${riceNeed.grams} г", substring = true)
                .assertTextContains("срок годности истёк", substring = true)
            ScreenshotEvidence.capture("foodplan-expired-rice-shopping.png")

            rule.onNodeWithText("Настройки").performClick()
            rule.onNodeWithTag("home-pantry-line-rice")
                .performScrollTo().assertTextContains(
                    "просрочено $expiredDate", substring = true
                )
            ScreenshotEvidence.capture("foodplan-expired-rice-in-pantry.png")
            rule.onNodeWithText("Изменить").performScrollTo().performClick()
            rule.onNodeWithTag("home-pantry-expiry")
                .performTextReplacement(correctedDate)
            rule.onNodeWithTag("home-pantry-save").assertIsEnabled().performClick()

            val corrected = FoodPlanFlowTestSupport.awaitSnapshot(
                rule, observation, "the corrected rice expiry date"
            ) { snapshot ->
                snapshot.pantryGrams["rice"] == riceNeed.grams &&
                    snapshot.pantryItems.singleOrNull {
                        it.ingredientId == "rice"
                    }?.bestBeforeIsoDate == correctedDate &&
                    snapshot.savedWeekSelection != null
            }
            assertEquals("Correcting inventory metadata must keep the selected week",
                originalWeekSelection, corrected.savedWeekSelection)
            assertEquals(riceNeed.grams, corrected.pantryGrams["rice"])

            rule.onNodeWithText("Продукты").performClick()
            FoodPlanFlowTestSupport.awaitPlanSettled(rule)
            assertTrue("Unexpired rice must cover this week's purchase need",
                rule.onAllNodesWithTag("home-unknown-quote-rice")
                    .fetchSemanticsNodes().isEmpty())
            assertTrue("The expired-stock warning must disappear after date correction",
                rule.onAllNodesWithTag("home-expired-stock-warning-rice")
                    .fetchSemanticsNodes().isEmpty())
            val restored = SavedWeekPlanner.restore(
                corrected.profile, corrected.tasteVotes, corrected.pantryGrams,
                RecipeConstructor.constructWeek(corrected.profile, corrected.tasteVotes,
                    corrected.pantryGrams,
                    favoriteRecipeIds = corrected.favoriteRecipeIds,
                    feedback = corrected.recipeFeedback),
                corrected.savedWeekSelection
            ) as PlanningResult.Success
            assertEquals("The same pinned week must remain selected",
                originalWeekSelection.mealsByDay.flatten().map { it.recipeId },
                restored.days.flatMap { it.meals }.map { it.recipe.id })
            assertEquals("The corrected in-date stock should cover the full recipe demand",
                0, restored.shopping.single { it.ingredient.id == "rice" }.grams)
            ScreenshotEvidence.capture("foodplan-expiry-corrected-shopping.png")
        } finally {
            observation.cancel()
        }
    }

}
