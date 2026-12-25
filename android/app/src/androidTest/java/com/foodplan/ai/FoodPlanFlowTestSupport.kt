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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Real on-device DataStore files keep production flows isolated between E2E scenarios. */
internal class ProfileSnapshotObservation(store: ProfileStore) {
    internal val latest = AtomicReference<ProfileSnapshot?>(null)
    internal val observedStates = mutableListOf<String>()
    private val firstEmission = CountDownLatch(1)
    private val observer = CoroutineScope(Dispatchers.IO).launch {
        store.snapshot.collect { snapshot ->
            latest.set(snapshot)
            firstEmission.countDown()
            synchronized(observedStates) {
                observedStates += snapshot.persistenceDiagnostic()
                if (observedStates.size > 16) observedStates.removeAt(0)
            }
        }
    }

    fun awaitInitial(timeoutMillis: Long = 5_000): Boolean =
        firstEmission.await(timeoutMillis, TimeUnit.MILLISECONDS)

    fun cancel() {
        observer.cancel()
    }

    private fun ProfileSnapshot.persistenceDiagnostic(): String =
        "pantry=$pantryGrams, lots=${pantryItems.map { "${it.ingredientId}:${it.grams}:${it.lotId}" }}, " +
            "week=${savedWeekSelection?.mealsByDay?.map { day -> day.map { "${it.recipeId}:${it.batchDays}" } }}, " +
            "manualPrices=$manualPrices, packs=$manualPricePackGrams"
}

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

    fun awaitPlanSettled(
        rule: ComposeContentTestRule,
        timeoutMillis: Long = 90_000L
    ) {
        try {
            rule.waitUntil(timeoutMillis = timeoutMillis) {
                rule.onAllNodesWithTag("home-plan-settled")
                    .fetchSemanticsNodes().isNotEmpty()
            }
        } catch (timeout: Throwable) {
            val stages = listOf("home-plan-needs-budget", "home-plan-computing",
                "home-plan-settled").filter { tag ->
                rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
            }
            val defaultDispatcherSnapshot = runCatching {
                Thread.getAllStackTraces().entries
                    .filter { it.key.name.startsWith("DefaultDispatcher") }
                    .sortedBy { it.key.name }
                    .joinToString(separator = "\n") { entry ->
                        val frames = entry.value.take(12).joinToString(" <- ") { frame ->
                            "${frame.className}.${frame.methodName}"
                        }
                        "${entry.key.name} state=${entry.key.state} $frames"
                    }
                    .ifBlank { "No DefaultDispatcher threads observed." }
            }.getOrElse { "Snapshot failed: ${it.javaClass.simpleName}" }
            android.util.Log.i("FoodPlanPlanTrace",
                "stage=dispatcher-snapshot $defaultDispatcherSnapshot")
            // The workflow captures this exact stuck screen after instrumentation.
            runCatching {
                ScreenshotEvidence.capture("foodplan-android-test-failure.png")
            }
            if ("home-plan-settled" in stages) {
                throw AssertionError(
                    "home-plan-settled is visible, but Compose UI inspection failed: " +
                        "${timeout.javaClass.simpleName}: ${timeout.message}",
                    timeout
                )
            }
            throw AssertionError(
                "Planner did not settle within ${timeoutMillis}ms; visible state: $stages",
                timeout
            )
        }
    }

    fun awaitText(rule: ComposeContentTestRule, text: String, substring: Boolean = false) {
        rule.waitUntil(timeoutMillis = 30_000) {
            rule.onAllNodesWithText(text, substring = substring,
                useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    fun observeSnapshots(store: ProfileStore): ProfileSnapshotObservation =
        ProfileSnapshotObservation(store)

    fun awaitSnapshot(
        rule: ComposeContentTestRule,
        store: ProfileStore,
        stage: String,
        predicate: (ProfileSnapshot) -> Boolean
    ): ProfileSnapshot {
        val observation = observeSnapshots(store)
        try {
            return awaitSnapshot(rule, observation, stage, predicate)
        } finally {
            observation.cancel()
        }
    }

    /** Await snapshots from an observer that can start before the UI action. */
    fun awaitSnapshot(
        rule: ComposeContentTestRule,
        observation: ProfileSnapshotObservation,
        stage: String,
        predicate: (ProfileSnapshot) -> Boolean
    ): ProfileSnapshot {
        val latest = observation.latest
        val observedStates = observation.observedStates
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
                    "appliances=${state?.profile?.appliances}, " +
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
        }
        return checkNotNull(latest.get())
    }
}
