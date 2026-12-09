package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.FeedbackReason
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.KitchenEquipment
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.RecipeConstructor
import com.foodplan.domain.RecipeFeedback
import com.foodplan.domain.RecipeFeedbackScoring
import com.foodplan.domain.SavedWeekPlanner
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private data class FeedbackMealSlot(
    val dayIndex: Int,
    val mealIndex: Int,
    val recipeId: String
)

private data class FeedbackAdaptationScenario(
    val profile: FoodProfile,
    val baseline: PlanningResult.Success,
    val feedbackReason: FeedbackReason,
    val sourceMeals: List<FeedbackMealSlot>,
    val adapted: PlanningResult.Success,
    val explanationMeal: FeedbackMealSlot,
    val explanation: String
)

@RunWith(AndroidJUnit4::class)
class RecipeFeedbackAdaptationE2ETest {
    @get:Rule val rule = createComposeRule()

    @Test fun repeatedFeedbackForDistinctDishesChangesTheNextProductionWeek() {
        val scenario = findObservableAdaptationScenario()
        assertTrue("The fixture must contain two distinct user-reported dishes",
            scenario.sourceMeals.map { it.recipeId }.toSet().size == 2)
        assertTrue("Repeated feedback must alter a future plan instead of only its explanation",
            weekRecipeIds(scenario.baseline) != weekRecipeIds(scenario.adapted))
        assertTrue("The explained recommendation must not be one of the declined dishes",
            scenario.explanationMeal.recipeId !in scenario.sourceMeals.map { it.recipeId })

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = FoodPlanFlowTestSupport.isolatedStore(context, "foodplan-feedback-adaptation")
        runBlocking {
            store.save(scenario.profile)
            store.saveWeekSelection(SavedWeekPlanner.capture(
                scenario.baseline, scenario.profile, emptyMap(), emptyMap()
            ))
        }

        rule.setContent {
            MaterialTheme {
                FoodPlanApp(store, automaticCatalogReadingEnabled = false)
            }
        }
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)
        rule.onNodeWithText("Рецепты").performClick()

        scenario.sourceMeals.forEachIndexed { index, source ->
            var snapshot = runBlocking { store.snapshot.first() }
            val current = SavedWeekPlanner.restore(
                snapshot.profile,
                snapshot.tasteVotes,
                snapshot.pantryGrams,
                scenario.baseline,
                snapshot.savedWeekSelection
            ) as? PlanningResult.Success
            assertNotNull("The current persisted week must remain restorable", current)
            val week = requireNotNull(current)
            val meal = week.days[source.dayIndex].meals[source.mealIndex]
            assertTrue("The selected source meal must still match the intended feedback target",
                meal.recipe.id == source.recipeId)

            val remainingDays = (week.days.size - source.dayIndex).coerceAtLeast(1)
            val cookDays = meal.batchDays.takeIf {
                meal.batchStartDay == source.dayIndex && it > 1
            }?.coerceIn(1, remainingDays)
                ?: snapshot.profile.foodPortrait.routine.defaultCookAheadDays
                    .coerceIn(1, remainingDays)
            val previews = RecipeConstructor.suggestReplacements(
                snapshot.profile,
                snapshot.tasteVotes,
                week,
                source.dayIndex,
                source.mealIndex,
                meal.selectedEffort ?: snapshot.profile.cookingEffort,
                cookingDays = cookDays,
                pantryGrams = snapshot.pantryGrams,
                offers = snapshot.retailerOffers,
                maxResults = 12,
                favoriteRecipeIds = snapshot.favoriteRecipeIds,
                feedback = snapshot.recipeFeedback
            )
            val replacement = previews.firstOrNull { it.recipe.id != source.recipeId }
            assertNotNull("The real planner must provide a compatible replacement", replacement)
            val selectedReplacement = requireNotNull(replacement)
            val sourceRecipeName = OfflineRecipes.recipes.single {
                it.id == source.recipeId
            }.name

            rule.onNodeWithTag("home-day-chip-${source.dayIndex}")
                .performScrollTo().performClick()
            rule.waitForIdle()
            rule.onNodeWithTag("home-day-chip-${source.dayIndex}")
                .assertIsSelected()
            rule.onNodeWithTag("home-meal-${source.mealIndex}")
                .performScrollTo()
                .assertTextContains(sourceRecipeName, substring = true)
                .performClick()
            rule.onNodeWithTag("home-open-replacement").performClick()
            rule.onNodeWithTag("home-feedback-${scenario.feedbackReason.name}")
                .performScrollTo().performClick()
                .assertIsSelected()
            rule.onNodeWithTag("home-replacement-${selectedReplacement.recipe.id}")
                .performScrollTo().performClick()
            rule.waitForIdle()
            rule.onNodeWithTag("home-meal-${source.mealIndex}")
                .assertTextContains(selectedReplacement.recipe.name, substring = true)

            val confirmedRecipeIds = scenario.sourceMeals
                .take(index + 1).map { it.recipeId }.toSet()
            snapshot = FoodPlanFlowTestSupport.awaitSnapshot(
                rule, store,
                "the ${scenario.feedbackReason.name} report for " +
                    "${source.recipeId} at ${source.dayIndex}/${source.mealIndex} " +
                    "replaced with ${selectedReplacement.recipe.id}"
            ) {
                it.savedWeekSelection != null &&
                    it.recipeFeedback.any { event ->
                        event.recipeId == source.recipeId &&
                            event.reason == scenario.feedbackReason
                    } &&
                    it.savedWeekSelection.mealsByDay[source.dayIndex][source.mealIndex]
                        .recipeId == selectedReplacement.recipe.id &&
                    it.recipeFeedback.filter { event ->
                        event.reason == scenario.feedbackReason &&
                            event.recipeId in confirmedRecipeIds
                    }.map { it.recipeId }.toSet().size == index + 1
            }
            rule.waitForIdle()
        }

        val reported = scenario.sourceMeals.map { it.recipeId }.toSet()
        val beforeNewWeek = runBlocking { store.snapshot.first() }
        assertTrue("The UI must persist each reason for a different recipe",
            beforeNewWeek.recipeFeedback.filter {
                it.reason == scenario.feedbackReason && it.recipeId in reported
            }.map { it.recipeId }.toSet() == reported)

        rule.onNodeWithText("Настройки").performClick()
        rule.onNodeWithTag("home-start-new-week").performScrollTo().performClick()
        rule.onNodeWithText("Начать новую неделю?").assertTextContains("Начать новую неделю", substring = true)
        rule.onNodeWithText("Начать заново").performClick()
        FoodPlanFlowTestSupport.awaitPlanSettled(rule)

        val afterNewWeek = FoodPlanFlowTestSupport.awaitSnapshot(
            rule, store, "the regenerated week after persisted feedback"
        ) {
            it.savedWeekSelection == null &&
                it.recipeFeedback.filter { event ->
                    event.reason == scenario.feedbackReason && event.recipeId in reported
                }.map { it.recipeId }.toSet() == reported
        }
        val reloadedPlan = RecipeConstructor.constructWeek(
            afterNewWeek.profile,
            afterNewWeek.tasteVotes,
            afterNewWeek.pantryGrams,
            favoriteRecipeIds = afterNewWeek.favoriteRecipeIds,
            feedback = afterNewWeek.recipeFeedback
        ) as? PlanningResult.Success
        assertNotNull("The persisted portrait and feedback must produce a real week", reloadedPlan)
        val expected = requireNotNull(reloadedPlan)
        assertTrue("The following week must reflect repeated feedback",
            weekRecipeIds(scenario.baseline) != weekRecipeIds(expected))
        assertTrue("The production UI week must agree with the deterministic planner",
            weekRecipeIds(scenario.adapted) == weekRecipeIds(expected))

        val explanation = RecipeFeedbackScoring.explain(
            afterNewWeek.profile,
            OfflineRecipes.recipes.first { it.id == scenario.explanationMeal.recipeId },
            afterNewWeek.tasteVotes,
            pantryIngredientIds = afterNewWeek.pantryGrams.keys,
            favoriteRecipeIds = afterNewWeek.favoriteRecipeIds,
            feedback = afterNewWeek.recipeFeedback
        )
        assertTrue("The later recipe must explain which repeated signal affected its ranking",
            explanation == scenario.explanation)

        rule.onNodeWithText("Рецепты").performClick()
        rule.onNodeWithTag("home-day-chip-${scenario.explanationMeal.dayIndex}")
            .performScrollTo().performClick()
        rule.onNodeWithTag("home-meal-${scenario.explanationMeal.mealIndex}")
            .performScrollTo()
            .assertTextContains(
                expected.days[scenario.explanationMeal.dayIndex]
                    .meals[scenario.explanationMeal.mealIndex].recipe.name
            )
        rule.onNodeWithTag("home-meal-reason-${scenario.explanationMeal.mealIndex}", useUnmergedTree = true)
            .performScrollTo().assertTextContains(scenario.explanation, substring = true)
        ScreenshotEvidence.capture("foodplan-repeated-feedback-adaptation.png")
    }

    private fun findObservableAdaptationScenario(): FeedbackAdaptationScenario {
        val fullKitchenProfile = FoodProfile(
            age = "34",
            heightCm = "170",
            weightKg = "70",
            budgetRub = "100000",
            city = "Санкт-Петербург",
            stores = setOf("Пятёрочка"),
            household = "1",
            mealsPerDay = "3",
            cookingMinutes = "90",
            cookingEffort = CookingEffort.ALL_OUT,
            appliances = KitchenEquipment.choices.toSet()
        )
        val profiles = listOf(
            fullKitchenProfile,
            fullKitchenProfile.copy(cookingMinutes = "60"),
            fullKitchenProfile.copy(cookingMinutes = "45", cookingEffort = CookingEffort.INVOLVED)
        )
        val reasons = listOf(
            FeedbackReason.TIME,
            FeedbackReason.EFFORT,
            FeedbackReason.TASTE
        )

        for (profile in profiles) {
            val baseline = RecipeConstructor.constructWeek(
                profile, emptyMap(), emptyMap()
            ) as? PlanningResult.Success ?: continue
            val sourceMeals = baseline.days.flatMapIndexed { dayIndex, day ->
                day.meals.mapIndexed { mealIndex, meal ->
                    FeedbackMealSlot(dayIndex, mealIndex, meal.recipe.id)
                }
            }.distinctBy { it.recipeId }.take(8)
            if (sourceMeals.size < 2) continue

            for (reason in reasons) {
                for (firstIndex in sourceMeals.indices) {
                    for (secondIndex in firstIndex + 1 until sourceMeals.size) {
                        val pair = listOf(sourceMeals[firstIndex], sourceMeals[secondIndex])
                        val feedback = pair.mapIndexed { index, slot ->
                            RecipeFeedback(slot.recipeId, reason, index.toLong() + 1L)
                        }
                        val adapted = RecipeConstructor.constructWeek(
                            profile, emptyMap(), emptyMap(), feedback = feedback
                        ) as? PlanningResult.Success ?: continue
                        if (weekRecipeIds(adapted) == weekRecipeIds(baseline)) continue

                        val declinedIds = pair.map { it.recipeId }.toSet()
                        val explained = adapted.days.withIndex().flatMap { (dayIndex, day) ->
                            day.meals.mapIndexedNotNull { mealIndex, meal ->
                                if (meal.recipe.id in declinedIds) return@mapIndexedNotNull null
                                val message = RecipeFeedbackScoring.explain(
                                    profile, meal.recipe, emptyMap(), feedback = feedback
                                )
                                if (message.contains("повторных", ignoreCase = true) ||
                                    message.contains("несколько раз", ignoreCase = true)) {
                                    FeedbackMealSlot(dayIndex, mealIndex, meal.recipe.id) to message
                                } else null
                            }
                        }.firstOrNull() ?: continue

                        return FeedbackAdaptationScenario(
                            profile = profile,
                            baseline = baseline,
                            feedbackReason = reason,
                            sourceMeals = pair,
                            adapted = adapted,
                            explanationMeal = explained.first,
                            explanation = explained.second
                        )
                    }
                }
            }
        }
        throw AssertionError(
            "No source-backed production week produced a distinct-dish feedback adaptation"
        )
    }

    private fun weekRecipeIds(plan: PlanningResult.Success): List<String> =
        plan.days.flatMap { day -> day.meals.map { it.recipe.id } }
}
