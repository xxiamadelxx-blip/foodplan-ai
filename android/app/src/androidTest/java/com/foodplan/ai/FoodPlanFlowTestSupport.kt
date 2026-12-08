package com.foodplan.ai

import android.content.Context
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.atomic.AtomicReference

/** Real on-device DataStore files keep production flows isolated between E2E scenarios. */
internal object FoodPlanFlowTestSupport {
    private val dataStoreScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun isolatedStore(context: Context, label: String): ProfileStore {
        val directory = File(context.cacheDir, "$label-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val dataStore = PreferenceDataStoreFactory.create(scope = dataStoreScope) {
            File(directory, "foodplan_profile.preferences_pb")
        }
        return ProfileStore(context, dataStore)
    }

    fun awaitTag(rule: ComposeContentTestRule, tag: String) {
        if (tag == "home-meal-0" || tag == "home-unknown-purchase-needs") {
            awaitPlanSettled(rule)
        }
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun awaitPlanSettled(rule: ComposeContentTestRule) {
        try {
            rule.waitUntil(timeoutMillis = 90_000) {
                rule.onAllNodesWithTag("home-plan-settled")
                    .fetchSemanticsNodes().isNotEmpty()
            }
        } catch (timeout: Throwable) {
            val stages = listOf("home-plan-needs-budget", "home-plan-computing",
                "home-plan-settled").filter { tag ->
                rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
            }
            throw AssertionError("Planner did not settle; visible state: $stages", timeout)
        }
    }

    fun awaitText(rule: ComposeContentTestRule, text: String, substring: Boolean = false) {
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText(text, substring = substring,
                useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun awaitSnapshot(
        rule: ComposeContentTestRule,
        store: ProfileStore,
        stage: String,
        predicate: (ProfileSnapshot) -> Boolean
    ): ProfileSnapshot {
        val latest = AtomicReference<ProfileSnapshot?>(null)
        val observedStates = mutableListOf<String>()
        val observer = CoroutineScope(Dispatchers.IO).launch {
            store.snapshot.collect { snapshot ->
                latest.set(snapshot)
                synchronized(observedStates) {
                    observedStates += snapshot.persistenceDiagnostic()
                    if (observedStates.size > 8) observedStates.removeAt(0)
                }
            }
        }
        try {
            rule.waitUntil(timeoutMillis = 30_000) {
                latest.get()?.let(predicate) == true
            }
        } catch (timeout: Throwable) {
            val state = latest.get()
            val diagnosticTags = listOf(
                "home-recipe-problem", "home-save-meal-selection", "home-meal-0",
                "home-store-choice-0", "home-store-choice-1",
                "home-max-store-visits-1", "home-max-store-visits-2",
                "home-store-visit-summary", "home-save-shopping-choices",
                "home-edit-shopping", "home-plan-settled", "home-purchase-error",
                "home-purchase-saved", "home-purchase-confirm", "home-purchase-grams",
                "home-week-save-pending", "home-week-save-saved", "home-week-save-error",
                "home-manual-price-error", "home-manual-price-saved"
            )
            val uiState = diagnosticTags.mapNotNull { tag ->
                val nodes = rule.onAllNodesWithTag(tag, useUnmergedTree = true)
                    .fetchSemanticsNodes()
                nodes.takeIf { it.isNotEmpty() }?.let { found ->
                    "$tag=${found.take(3).joinToString { it.config.toString() }}"
                }
            }
            runCatching { ScreenshotEvidence.capture("foodplan-android-test-failure.png") }
            throw AssertionError(
                "Timed out waiting for $stage; latest snapshot: " +
                    "saved=${state?.previouslySaved}, votes=${state?.tasteVotes?.size}, " +
                    "budget=${state?.profile?.budgetRub}, " +
                    "diet=${state?.profile?.diet}, stores=${state?.profile?.stores}, " +
                    "maxStoreVisits=${state?.profile?.maxStoreVisits}, " +
                    "excluded=${state?.profile?.foodPortrait?.restrictions?.excludedIngredientIds}, " +
                    "allergens=${state?.profile?.allergens}, pantry=${state?.pantryGrams}, " +
                    "pantryItems=${state?.pantryItems}, " +
                    "weekSaved=${state?.savedWeekSelection != null}, " +
                    "manualPrices=${state?.manualPrices}, " +
                    "manualPricePacks=${state?.manualPricePackGrams}, " +
                    "weekSelection=${state?.savedWeekSelection?.mealsByDay?.map { day ->
                        day.map { meal -> "${meal.recipeId}:${meal.batchDays}" }
                    }}, " +
                    "feedback=${state?.recipeFeedback?.joinToString { "${it.recipeId}:${it.reason}" }}, " +
                    "preparedKeys=${state?.preparedMealKeys}, " +
                    "pinnedSlots=${state?.savedWeekSelection?.mealsByDay?.mapIndexedNotNull { day, meals ->
                        meals.mapIndexedNotNull { slot, meal ->
                            if (meal.isPinned) "$day/$slot:${meal.recipeId}" else null
                        }.takeIf { it.isNotEmpty() }
                    }}, observed states=${synchronized(observedStates) {
                        observedStates.toList()
                    }}, UI diagnostics: ${uiState.joinToString("; ")}",
                timeout
            )
        } finally {
            observer.cancel()
        }
        return checkNotNull(latest.get())
    }

    private fun ProfileSnapshot.persistenceDiagnostic(): String =
        "week=${savedWeekSelection?.mealsByDay?.map { day ->
            day.map { meal -> "${meal.recipeId}:${meal.batchDays}" }
        }}, manualPrices=${manualPrices}, packs=${manualPricePackGrams}"
}
