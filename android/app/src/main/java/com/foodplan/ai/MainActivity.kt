package com.foodplan.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.ProfileValidator
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.SavedWeekSelection
import com.foodplan.domain.PurchasePack
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.CancellationException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = ProfileStore(applicationContext)
        setContent { MaterialTheme { FoodPlanApp(store) } }
    }
}

/** One-time setup -> taste survey -> normal app. Settings can reopen setup later. */
@Composable
fun FoodPlanApp(
    store: ProfileStore,
    automaticCatalogReadingEnabled: Boolean = true
) {
    val snapshot by store.snapshot.collectAsState(initial = null)
    if (snapshot == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val loaded = requireNotNull(snapshot)
    var draft by remember(loaded.profile) { mutableStateOf(loaded.profile) }
    var step by remember { mutableIntStateOf(0) }
    var problems by remember { mutableStateOf(emptyList<String>()) }
    var editingSettings by remember { mutableStateOf(false) }
    var showTasteSurvey by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (showTasteSurvey) {
        TasteSurveyScreen(
            votes = loaded.tasteVotes,
            onVote = { id, rating -> scope.launch { store.saveTasteVote(id,rating) } },
            onClose = { showTasteSurvey = false },
            onCompleted = { showTasteSurvey = false }
        )
        return
    }

    if (loaded.previouslySaved && !editingSettings) {
        FoodPlanHomeScreen(
            profile = loaded.profile,
            votes = loaded.tasteVotes,
            recipeFeedback = loaded.recipeFeedback,
            onRecordRecipeFeedback = { id, reason ->
                scope.launch { store.recordRecipeFeedback(id, reason) }
            },
            favoriteRecipeIds = loaded.favoriteRecipeIds,
            onSetRecipeFavorite = { id, value ->
                scope.launch { store.setRecipeFavorite(id, value) }
            },
            pantryGrams = loaded.pantryGrams,
            pantryItems = loaded.pantryItems,
            selectedLentaStore = loaded.selectedLentaStore,
            onSaveLentaStoreSelection = { selection, completed ->
                scope.launch {
                    completed(runCatching { store.saveSelectedLentaStore(selection) }.isSuccess)
                }
            },
            onSavePantryGrams = { ingredientId, grams ->
                scope.launch { store.savePantryGrams(ingredientId, grams) }
            },
            onSavePantryItem = { ingredientId, grams, bestBefore, completed ->
                scope.launch {
                    val saved = runCatching {
                        store.savePantryItem(ingredientId, grams, bestBefore)
                    }.isSuccess
                    completed(saved)
                }
            },
            onSavePantryLotItem = { ingredientId, lotId, grams, bestBefore, completed ->
                scope.launch {
                    val saved = runCatching {
                        store.savePantryLotItem(ingredientId, lotId, grams, bestBefore)
                    }.isSuccess
                    completed(saved)
                }
            },
            onRemovePantryLotItem = { ingredientId, lotId, completed ->
                scope.launch {
                    val saved = runCatching {
                        store.removePantryLotItem(ingredientId, lotId)
                    }.isSuccess
                    completed(saved)
                }
            },
            onAddConfirmedPurchaseToPantry = { purchaseId, ingredientId, grams, completed ->
                scope.launch {
                    val saved = try {
                        store.addConfirmedPurchaseToPantry(purchaseId, ingredientId, grams)
                        // DataStore's next emission is authoritative. Wait for the
                        // exact lot rather than treating a stale initial snapshot as
                        // a failed purchase.
                        withTimeoutOrNull(5_000) {
                            store.snapshot.first { snapshot ->
                                snapshot.pantryItems.any {
                                    it.lotId == purchaseId &&
                                        it.ingredientId == ingredientId &&
                                        it.grams == grams
                                } && (snapshot.pantryGrams[ingredientId] ?: 0) >= grams
                            }
                        } != null
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        false
                    }
                    completed(saved)
                }
            },
            retailerOffers = loaded.retailerOffers,
            automaticCatalogReadingEnabled = automaticCatalogReadingEnabled,
            onSaveRetailerOffer = { offer ->
                scope.launch { store.saveRetailerOffer(offer) }
            },
            manualPrices = loaded.manualPrices,
            manualPricePackGrams = loaded.manualPricePackGrams,
            manualPricePackUnits = loaded.manualPricePackUnits,
            manualPriceUpdatedAtEpochMs = loaded.manualPriceUpdatedAtEpochMs,
            onSaveManualPrice = { city, storeName, ingredientId, kopeks, packGrams, completed ->
                scope.launch {
                    val key = "$city|$storeName|$ingredientId"
                    val saved = try {
                        store.saveManualPrice(city, storeName, ingredientId, kopeks, packGrams)
                        withTimeoutOrNull(5_000) {
                            store.snapshot.first { snapshot ->
                                snapshot.manualPrices[key] == kopeks &&
                                    snapshot.manualPricePackGrams[key] == packGrams &&
                                    snapshot.manualPriceUpdatedAtEpochMs[key] != null
                            }
                        } != null
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        false
                    }
                    completed(saved)
                }
            },
            onSaveManualApproximatePrice = { city, storeName, ingredientId, kopeks, pack, completed ->
                scope.launch {
                    val key = "$city|$storeName|$ingredientId"
                    val saved = try {
                        store.saveManualPrice(city, storeName, ingredientId, kopeks, pack)
                        withTimeoutOrNull(5_000) {
                            store.snapshot.first { snapshot ->
                                snapshot.manualPrices[key] == kopeks &&
                                    snapshot.manualPricePackUnits[key] == pack &&
                                    snapshot.manualPriceUpdatedAtEpochMs[key] != null
                            }
                        } != null
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        false
                    }
                    completed(saved)
                }
            },
            onSaveProfile = { profile, completed ->
                scope.launch {
                    val saved = try {
                        store.save(profile)
                        true
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        false
                    }
                    completed(saved)
                }
            },
            onOpenSettings = {
                draft = loaded.profile
                editingSettings = true
                step = 0
                problems = emptyList()
            },
            onReviewTastes = { showTasteSurvey = true },
            savedWeekSelection = loaded.savedWeekSelection,
            persistInitialWeekSelection = true,
            preparedMealKeys = loaded.preparedMealKeys,
            onConfirmMealCooked = { key, usageGrams, selection, completed ->
                scope.launch {
                    val saved = try {
                        store.confirmMealCooked(key, usageGrams, selection)
                        true
                    } catch (_: Exception) {
                        false
                    }
                    completed(saved)
                }
            },
            onSaveWeekSelection = { selected, completed ->
                scope.launch {
                    val saved = try {
                        val current = store.snapshot.first()
                        val fingerprint = SavedWeekPlanner.profileFingerprint(
                            current.profile, current.tasteVotes, current.pantryGrams
                        )
                        if (selected.profileFingerprint != fingerprint) {
                            false
                        } else {
                            store.saveWeekSelection(selected)
                            withTimeoutOrNull(5_000) {
                                store.snapshot.first {
                                    it.savedWeekSelection == selected &&
                                        SavedWeekPlanner.profileFingerprint(
                                            it.profile, it.tasteVotes, it.pantryGrams
                                        ) == selected.profileFingerprint
                                }
                            } != null
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        false
                    }
                    completed(saved)
                }
            },
            onStartNewWeek = { onCleared ->
                scope.launch {
                    val cleared = try {
                        store.clearWeekSelection()
                        true
                    } catch (_: Exception) {
                        false
                    }
                    onCleared(cleared)
                }
            }
        )
        return
    }

    // Budget and store are NOT setup steps. Those are week-by-week choices under Products.
    val setupSteps = listOf(0,1,3,4)
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text(if (editingSettings) "Настройки" else "FoodPlan AI",
                style = MaterialTheme.typography.headlineMedium)
            Text(if (editingSettings) "Измените параметры питания"
                else "Настроим питание один раз, затем перейдём к выбору блюд.",
                style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (step + 1) / setupSteps.size.toFloat() },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text("Шаг ${step + 1} из ${setupSteps.size}",
                style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.weight(1f)) {
                ProfileFormStep(setupSteps[step], draft) {
                    draft = it
                    problems = emptyList()
                }
            }
            if (problems.isNotEmpty()) {
                Text(problems.joinToString("\n"),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = {
                    if (step == 0 && editingSettings) {
                        draft = loaded.profile
                        editingSettings = false
                    }
                    else step = (step - 1).coerceAtLeast(0)
                    problems = emptyList()
                }, enabled = step > 0 || editingSettings) {
                    Text(if (step == 0 && editingSettings) "Отмена" else "Назад")
                }
                if (step < setupSteps.lastIndex) {
                    Button(onClick = { step += 1; problems = emptyList() }) {
                        Text("Далее")
                    }
                } else {
                    Button(onClick = {
                        problems = ProfileValidator.onboardingErrors(draft)
                        if (problems.isEmpty()) {
                            scope.launch {
                                store.save(draft)
                                if (editingSettings) {
                                    editingSettings = false
                                } else {
                                    showTasteSurvey = true
                                }
                                step = 0
                            }
                        }
                    }) {
                        Text(if (editingSettings) "Сохранить изменения"
                            else "Продолжить к выбору блюд")
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
