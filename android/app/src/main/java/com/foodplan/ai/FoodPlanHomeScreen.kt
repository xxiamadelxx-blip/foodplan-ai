package com.foodplan.ai

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.foodplan.domain.*
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

private const val PLANNER_TRACE_TAG = "FoodPlanPlanTrace"

private val manualMassUnsupportedIngredients = setOf("banana", "egg", "oil")

private data class InitialWeekPlanInput(
    val profile: FoodProfile,
    val votes: Map<String, TasteRating>,
    val pantryGrams: Map<String, Int>
)

/**
 * Ordinary FoodPlan experience. Three screens only: shopping, meals, settings.
 * Search/graph/SKU comparators remain internal engine services, not UI features.
 *
 * The app is still an engineering preview: real retailer completeness and the
 * independent M2 recipe evidence gate are not yet met.
 */
@Composable
fun FoodPlanHomeScreen(
    profile: FoodProfile,
    votes: Map<String, TasteRating>,
    pantryGrams: Map<String, Int> = emptyMap(),
    onSavePantryGrams: (String, Int) -> Unit = { _, _ -> },
    pantryItems: List<PantryEntry> = pantryGrams.map { (id, grams) -> PantryEntry(id, grams) },
    onSavePantryItem: (String, Int, String?, (Boolean) -> Unit) -> Unit = { id, grams, _, saved ->
        onSavePantryGrams(id, grams)
        saved(true)
    },
    onSavePantryLotItem: (String, String?, Int, String?, (Boolean) -> Unit) -> Unit =
        { id, _, grams, expiry, completed -> onSavePantryItem(id, grams, expiry, completed) },
    onRemovePantryLotItem: (String, String?, (Boolean) -> Unit) -> Unit =
        { id, lotId, completed -> onSavePantryLotItem(id, lotId, 0, null, completed) },
    onAddConfirmedPurchaseToPantry: (
        String, String, Int, (Boolean) -> Unit
    ) -> Unit = { _, _, _, completed -> completed(false) },
    selectedLentaStore: SelectedLentaStore? = null,
    onSaveLentaStoreSelection: (SelectedLentaStore, (Boolean) -> Unit) -> Unit = { _, done -> done(false) },
    retailerOffers: List<RetailerOffer> = emptyList(),
    manualPrices: Map<String, Long> = emptyMap(),
    manualPricePackGrams: Map<String, Int> = emptyMap(),
    manualPricePackUnits: Map<String, PurchasePack> = emptyMap(),
    manualPriceUpdatedAtEpochMs: Map<String, Long> = emptyMap(),
    onSaveManualPrice: (
        String, String, String, Long, Int, (Boolean) -> Unit
    ) -> Unit = { _, _, _, _, _, completed -> completed(false) },
    onSaveManualApproximatePrice: (
        String, String, String, Long, PurchasePack, (Boolean) -> Unit
    ) -> Unit = { _, _, _, _, _, completed -> completed(false) },
    onSaveProfile: (FoodProfile, (Boolean) -> Unit) -> Unit = { _, completed ->
        completed(false)
    },
    onOpenSettings: () -> Unit = {},
    onReviewTastes: () -> Unit = {},
    savedWeekSelection: SavedWeekSelection? = null,
    preparedMealKeys: Set<String> = emptySet(),
    onConfirmMealCooked: (
        String, Map<String, Int>, SavedWeekSelection, (Boolean) -> Unit
    ) -> Unit = { _, _, _, completed -> completed(false) },
    onSaveWeekSelection: (SavedWeekSelection, (Boolean) -> Unit) -> Unit =
        { _, completed -> completed(false) },
    /** Persist the first generated production week; previews can leave this off. */
    persistInitialWeekSelection: Boolean = false,
    /** Persisted user favorite IDs, separate from general taste-survey tags. */
    favoriteRecipeIds: Set<String> = emptySet(),
    /** Explicit reasons for replaced recipes; never treated as ingredient exclusions. */
    recipeFeedback: List<RecipeFeedback> = emptyList(),
    onRecordRecipeFeedback: (String, FeedbackReason) -> Unit = { _, _ -> },
    onSetRecipeFavorite: (String, Boolean) -> Unit = { _, _ -> },
    /** Clear only persisted weekly selections, never saved profile, taste votes or pantry. */
    onStartNewWeek: (((Boolean) -> Unit) -> Unit)? = null,
    onSaveRetailerOffer: (RetailerOffer) -> Unit = {},
    /** Allows isolated UI instrumentation with no public network request. */
    automaticCatalogReadingEnabled: Boolean = true,
    /** Injectable only for isolated UI tests; ordinary users always get
     * the real built-in HTTP/robots adapter, no manual catalog action. */
    automaticPriceSource: suspend (List<ShoppingNeed>, String) -> MagnitAutoPriceResult =
        { needs, selectedCity -> MagnitAutomaticPriceAdapter().scan(needs, selectedCity) },
    /** Isolated UI tests inject parsed data; normal users use the official read-only MCP. */
    lentaSearchSource: suspend (List<ShoppingNeed>, String, Long) -> LentaPublicSearchResult =
        { needs, selectedCity, aliasId ->
            LentaMcpPublicCatalogAdapter().scan(needs, selectedCity, aliasId)
        }
) {
    var page by remember { mutableIntStateOf(0) }
    val expiredPantryGrams = PantryInventory.expiredGrams(pantryItems)
    val planningFingerprint = profile.copy(
        budgetRub = "", city = "", stores = emptySet(), maxStoreVisits = 1)
    val readyForPlanning = WeeklyBudget.parse(profile.budgetRub) != null
    val initialPlanInput = remember(
        planningFingerprint, readyForPlanning, votes, pantryGrams
    ) {
        // Keep the full profile captured at the first render for legacy saved
        // week fingerprint validation. The remember keys still ignore only
        // weekly shopping settings after the first budget has been saved. A
        // new profile must build its first plan once it becomes plan-ready.
        InitialWeekPlanInput(profile, votes, pantryGrams)
    }
    // A favorite is a preference for future plans and replacements. Toggling it
    // must not regenerate or otherwise disturb the user's already chosen week.
    // A new week is rebuilt only through the explicit reset flow below.
    var planned by remember {
        mutableStateOf<PlanningResult>(PlanningResult.Blocked(emptyList()))
    }
    var completedInitialPlanInput by remember {
        mutableStateOf<InitialWeekPlanInput?>(null)
    }
    var weekSelectionSaving by remember { mutableStateOf(false) }
    var weekSelectionSaveError by remember { mutableStateOf<String?>(null) }
    var weekSelectionSaveMessage by remember { mutableStateOf<String?>(null) }
    var weekSelectionSaveRequest by remember { mutableIntStateOf(0) }
    val planningInProgress = completedInitialPlanInput != initialPlanInput
    val visiblePlan = if (planningInProgress) {
        PlanningResult.Blocked(listOf("Составляем меню…"))
    } else planned
    LaunchedEffect(initialPlanInput) {
        val traceId = Integer.toHexString(System.identityHashCode(initialPlanInput))
        val startedAtNanos = System.nanoTime()
        fun trace(stage: String) {
            val elapsedMs = (System.nanoTime() - startedAtNanos) / 1_000_000L
            Log.i(PLANNER_TRACE_TAG,
                "stage=$stage id=$traceId ready=$readyForPlanning elapsedMs=$elapsedMs " +
                    "thread=${Thread.currentThread().name}/${Thread.currentThread().id}")
        }
        fun outcome(result: PlanningResult) =
            if (result is PlanningResult.Success) "success" else "blocked"

        weekSelectionSaveRequest++
        weekSelectionSaving = false
        weekSelectionSaveError = null
        weekSelectionSaveMessage = null
        trace("effect-start")
        val restored = try {
            withContext(Dispatchers.Default) {
                trace("construct-start")
                val initial = RecipeConstructor.constructWeek(
                    initialPlanInput.profile, initialPlanInput.votes,
                    initialPlanInput.pantryGrams,
                    favoriteRecipeIds = favoriteRecipeIds, feedback = recipeFeedback
                )
                trace("construct-end-${outcome(initial)}")
                SavedWeekPlanner.restore(initialPlanInput.profile, initialPlanInput.votes,
                    initialPlanInput.pantryGrams, initial, savedWeekSelection).also {
                    trace("restore-end-${outcome(it)}")
                }
            }
        } catch (cancelled: CancellationException) {
            trace("cancelled")
            throw cancelled
        } catch (failure: Exception) {
            trace("exception-${failure.javaClass.simpleName}")
            PlanningResult.Blocked(listOf(
                "Не удалось собрать меню. Проверьте настройки питания и попробуйте ещё раз."
            ))
        }
        withContext(Dispatchers.Main.immediate) {
            trace("state-commit-${outcome(restored)}")
            planned = restored
            completedInitialPlanInput = initialPlanInput
            val savedSelection = savedWeekSelection
            val updatedProfileFingerprint = SavedWeekPlanner.profileFingerprint(
                initialPlanInput.profile, initialPlanInput.votes,
                initialPlanInput.pantryGrams
            )
            val selectionNeedsSaving = restored is PlanningResult.Success &&
                (savedSelection == null && persistInitialWeekSelection ||
                    savedSelection != null &&
                    savedSelection.profileFingerprint != updatedProfileFingerprint)
            if (selectionNeedsSaving) {
                val selection = SavedWeekPlanner.capture(
                    restored as PlanningResult.Success, initialPlanInput.profile,
                    initialPlanInput.votes, initialPlanInput.pantryGrams
                )
                weekSelectionSaveRequest++
                val request = weekSelectionSaveRequest
                weekSelectionSaving = true
                weekSelectionSaveError = null
                weekSelectionSaveMessage = null
                onSaveWeekSelection(selection) { saved ->
                    if (request == weekSelectionSaveRequest) {
                        weekSelectionSaving = false
                        if (saved) {
                            weekSelectionSaveMessage = if (savedSelection == null)
                                "Меню на неделю сохранено."
                            else "Меню обновлено под новые настройки и сохранено."
                        } else {
                            weekSelectionSaveError = if (savedSelection == null)
                                "Не удалось сохранить меню на неделю. Повторите попытку."
                            else "Не удалось сохранить обновлённое меню. Повторите попытку."
                        }
                    }
                }
            }
        }
    }
    var weekRevision by remember { mutableIntStateOf(0) }
    var newWeekSequence by remember { mutableIntStateOf(0) }
    var automaticMealChanges by remember { mutableIntStateOf(0) }
    var automaticMealChangesUsedManualPrices by remember { mutableStateOf(false) }
    var automaticMealChangesUsedRetailerPrices by remember { mutableStateOf(false) }
    fun commitWeekPlan(
        updated: PlanningResult.Success,
        automaticChanges: Int = 0,
        usedManualPriceEstimates: Boolean = false,
        usedRetailerPrices: Boolean = false
    ) {
        weekRevision++
        automaticMealChanges = automaticChanges
        automaticMealChangesUsedManualPrices = usedManualPriceEstimates
        automaticMealChangesUsedRetailerPrices = usedRetailerPrices
        planned = updated
        weekSelectionSaveRequest++
        val request = weekSelectionSaveRequest
        weekSelectionSaving = true
        weekSelectionSaveError = null
        weekSelectionSaveMessage = null
        val selection = SavedWeekPlanner.capture(updated, profile, votes, pantryGrams)
        onSaveWeekSelection(selection) { saved ->
            if (request == weekSelectionSaveRequest) {
                weekSelectionSaving = false
                if (saved) {
                    weekSelectionSaveMessage = "Изменения меню сохранены на устройстве."
                } else {
                    weekSelectionSaveError = "Не удалось сохранить изменения меню. " +
                        "Повторите действие."
                }
            }
        }
    }
    var dayIndex by remember { mutableIntStateOf(0) }
    var selectedSlot by remember { mutableStateOf<Int?>(null) }
    var recipeEffort by remember { mutableStateOf(profile.cookingEffort) }
    var cookDays by remember(profile.foodPortrait.routine.defaultCookAheadDays) {
        mutableIntStateOf(profile.foodPortrait.routine.defaultCookAheadDays)
    }
    var choosingAnother by remember { mutableStateOf(false) }
    var replacementFeedbackReason by remember { mutableStateOf<FeedbackReason?>(null) }
    var selectedReplacementProducts by remember { mutableStateOf<Set<String>>(emptySet()) }
    var recipeProblem by remember { mutableStateOf<String?>(null) }
    var showNewWeekConfirmation by remember { mutableStateOf(false) }
    var resettingWeek by remember { mutableStateOf(false) }
    var newWeekError by remember { mutableStateOf<String?>(null) }
    var showCookConfirmation by remember { mutableStateOf(false) }
    var savingCookConfirmation by remember { mutableStateOf(false) }
    var cookingError by remember { mutableStateOf<String?>(null) }
    var regeneratingDay by remember { mutableStateOf(false) }
    var dayRegenerationMessage by remember { mutableStateOf<String?>(null) }
    val screenScope = rememberCoroutineScope()

    // M4: anonymous public search directly on Android, independent from AI.
    // Name-based candidates only. No price, stock or allergy assertions.
    // Price collection is part of ordinary Products, never a separate
    // manual catalog workspace. Only source-confirmed offers enter DataStore.
    var autoObservations by remember { mutableStateOf<List<RetailProductEvidence>>(emptyList()) }
    var autoQuoteKey by remember { mutableStateOf<String?>(null) }
    var autoRunning by remember { mutableStateOf(false) }
    var autoFinished by remember { mutableStateOf(false) }
    var autoStatus by remember { mutableStateOf("") }
    var activeAutoKey by remember { mutableStateOf<String?>(null) }
    val attemptedAutoKeys = remember { mutableStateListOf<String>() }
    var publicSearchResult by remember { mutableStateOf<PublicSearchDiscovery?>(null) }
    var publicSearchLoading by remember { mutableStateOf(false) }
    var completedSearchKey by remember { mutableStateOf<String?>(null) }
    var lastSearchFinishedAtMs by remember { mutableLongStateOf(0L) }
    var lastSearchComplete by remember { mutableStateOf(false) }
    var lentaSearchResult by remember { mutableStateOf<LentaPublicSearchResult?>(null) }
    var lentaSearchLoading by remember { mutableStateOf(false) }
    var completedLentaSearchKey by remember { mutableStateOf<String?>(null) }
    var lastLentaSearchFinishedAtMs by remember { mutableLongStateOf(0L) }
    var lastLentaSearchComplete by remember { mutableStateOf(false) }
    val currentShopping = (visiblePlan as? PlanningResult.Success)?.shopping.orEmpty()
    val automaticShoppingKey = AutomaticRetailScanPolicy.shoppingKey(
        profile.city, currentShopping
    )
    // After the network scan finishes the noninteractive scanner unmounts.
    // Rebuild the quoted counts and totals from observed source facts whenever
    // the current recipe quantities or exact weekly budget change. No GET.
    val autoQuote = if (autoQuoteKey != null &&
        autoQuoteKey == automaticShoppingKey &&
        "Магнит" in profile.stores) {
        RetailWeekQuoter.build(
            AnonymousRetailPlanner.build(currentShopping), autoObservations,
            "Магнит", profile.city,
            WeeklyBudget.parse(profile.budgetRub)?.toLong() ?: 100L,
            System.currentTimeMillis(), profile.allergens.isNotBlank()
        )
    } else null
    val refinementStore = profile.stores.sorted().firstOrNull()
    val refinementPriceNow = remember(page, profile.city, profile.stores,
        retailerOffers, manualPrices, manualPricePackGrams,
        manualPriceUpdatedAtEpochMs) {
        System.currentTimeMillis()
    }
    val refinementManualInputs = freshManualPricesByStore(profile.city,
        profile.stores, manualPrices, manualPricePackGrams,
        manualPriceUpdatedAtEpochMs, refinementPriceNow)
    val refinementPricePrefix = refinementStore?.let { "${profile.city}|$it|" }
    val scopedRefinementPrices = refinementPricePrefix?.let { prefix ->
        manualPrices.filterKeys { it.startsWith(prefix) }
            .mapKeys { it.key.removePrefix(prefix) }
    }.orEmpty()
    val scopedRefinementPackGrams = refinementPricePrefix?.let { prefix ->
        manualPricePackGrams.filterKeys { it.startsWith(prefix) }
            .mapKeys { it.key.removePrefix(prefix) }
    }.orEmpty()
    val scopedRefinementUpdatedAt = refinementPricePrefix?.let { prefix ->
        manualPriceUpdatedAtEpochMs.filterKeys { it.startsWith(prefix) }
            .mapKeys { it.key.removePrefix(prefix) }
    }.orEmpty()
    val freshRefinementPriceIds = scopedRefinementPrices.keys.filter { id ->
        val savedAt = scopedRefinementUpdatedAt[id]
        savedAt != null && savedAt <= refinementPriceNow &&
            refinementPriceNow - savedAt <= MANUAL_PRICE_MAX_AGE_MS &&
            scopedRefinementPackGrams[id] != null
    }.toSet()
    val freshRefinementPrices = scopedRefinementPrices.filterKeys {
        it in freshRefinementPriceIds
    }
    val freshRefinementPackGrams = scopedRefinementPackGrams.filterKeys {
        it in freshRefinementPriceIds
    }
    LaunchedEffect(page, profile.stores, automaticShoppingKey,
        automaticCatalogReadingEnabled) {
        if ("Магнит" !in profile.stores ||
            !automaticCatalogReadingEnabled) {
            activeAutoKey = null
            autoRunning = false
            return@LaunchedEffect
        }
        // Once started, keep the coroutine alive when the user opens Recipes
        // or Settings. Changing tabs is not a cancelled shopping request.
        if (page != 0) return@LaunchedEffect
        if (AutomaticRetailScanPolicy.canStart(
                "Магнит", true, automaticShoppingKey,
                attemptedAutoKeys.toSet(), attemptedAutoKeys.size)) {
            val key = requireNotNull(automaticShoppingKey)
            // Only a finished source pass consumes a completed-key slot.
            // A canceled pass must retry automatically next time.
            activeAutoKey = key
            autoQuoteKey = null
            autoFinished = false
            autoRunning = true
            autoStatus = "Обновляем цены по вашему списку из каталога Магнита"
        } else if (activeAutoKey != automaticShoppingKey) {
            activeAutoKey = null
        }
    }
    LaunchedEffect(page, profile.city, profile.stores, currentShopping) {
        val selectedStore = profile.stores.singleOrNull()
        val key = if (selectedStore == "ВкусВилл") {
            profile.city + "|" + currentShopping.filter { it.grams > 0 }
                .joinToString(";") { it.ingredient.id + ":" + it.grams }
        } else null
        if (page != 0) return@LaunchedEffect
        if (!automaticCatalogReadingEnabled) {
            publicSearchResult = null
            publicSearchLoading = false
            return@LaunchedEffect
        }
        if (key == null || currentShopping.none { it.grams > 0 }) {
            publicSearchResult = null
            completedSearchKey = null
            lastSearchFinishedAtMs = 0L
            lastSearchComplete = false
            publicSearchLoading = false
            return@LaunchedEffect
        }
        if (!PublicSearchRefreshPolicy.shouldRescan(
                shoppingKey = key,
                previousKey = completedSearchKey,
                lastFinishedEpochMs = lastSearchFinishedAtMs,
                previousComplete = lastSearchComplete,
                nowEpochMs = System.currentTimeMillis()
            )) return@LaunchedEffect
        publicSearchResult = null
        publicSearchLoading = true
        try {
            val result = withContext(Dispatchers.IO) {
                VkusvillPublicSearchAdapter().scan(currentShopping)
            }
            withContext(Dispatchers.Main.immediate) {
                val observedAt = System.currentTimeMillis()
                result.toPackageOffers(profile.city, observedAt)
                    .forEach(onSaveRetailerOffer)
                publicSearchResult = result
                // Avoid repeated requests on every tab switch within a session.
                completedSearchKey = key
                lastSearchFinishedAtMs = System.currentTimeMillis()
                lastSearchComplete = result.complete
            }
        } finally {
            withContext(NonCancellable + Dispatchers.Main.immediate) {
                publicSearchLoading = false
            }
        }
    }


    LaunchedEffect(page, profile.city, profile.stores, currentShopping, selectedLentaStore) {
        val selected = selectedLentaStore?.takeIf {
            it.city.equals(profile.city.trim(), ignoreCase = true) && it.aliasId > 0L
        }
        val key = selected?.let {
            "${it.city}|${it.aliasId}|" + currentShopping.filter { need -> need.grams > 0 }
                .joinToString(";") { need -> "${need.ingredient.id}:${need.grams}" }
        }
        if (page != 0 || !automaticCatalogReadingEnabled || "Лента" !in profile.stores ||
            selected == null || currentShopping.none { it.grams > 0 }) {
            lentaSearchResult = null
            lentaSearchLoading = false
            if (selected == null || "Лента" !in profile.stores) {
                completedLentaSearchKey = null
                lastLentaSearchFinishedAtMs = 0L
                lastLentaSearchComplete = false
            }
            return@LaunchedEffect
        }
        val shoppingKey = requireNotNull(key)
        if (!PublicSearchRefreshPolicy.shouldRescan(
                shoppingKey = shoppingKey,
                previousKey = completedLentaSearchKey,
                lastFinishedEpochMs = lastLentaSearchFinishedAtMs,
                previousComplete = lastLentaSearchComplete,
                nowEpochMs = System.currentTimeMillis()
            )) return@LaunchedEffect
        lentaSearchResult = null
        lentaSearchLoading = true
        try {
            val result = withContext(Dispatchers.IO) {
                lentaSearchSource(currentShopping, profile.city, selected.aliasId)
            }
            withContext(Dispatchers.Main.immediate) {
                val observedAt = System.currentTimeMillis()
                LentaMcpPublicCatalogAdapter()
                    .toPackageOffers(result, profile.city, observedAt)
                    .forEach(onSaveRetailerOffer)
                lentaSearchResult = result
                completedLentaSearchKey = shoppingKey
                lastLentaSearchFinishedAtMs = System.currentTimeMillis()
                lastLentaSearchComplete = result.complete
            }
        } finally {
            withContext(NonCancellable + Dispatchers.Main.immediate) {
                lentaSearchLoading = false
            }
        }
    }


    // M3: deterministic, offline-friendly budget refinement without AI or an API
    // key. It can use eligible retailer observations and fresh, scoped user
    // estimates; the two price sources stay distinct in the returned basket.
    // User-selected meals / batch cooking are hard locks in BudgetWeekRefiner.
    // Run CPU-heavy multi-recipe search off the UI thread. A concurrent manual
    // change or new-week reset invalidates the in-flight result.
    LaunchedEffect(profile.budgetRub, profile.city, profile.stores,
        profile.maxStoreVisits,
        planningFingerprint, votes, pantryGrams, retailerOffers, manualPrices,
        manualPricePackGrams, manualPriceUpdatedAtEpochMs, newWeekSequence,
        planningInProgress) {
        automaticMealChanges = 0
        automaticMealChangesUsedManualPrices = false
        automaticMealChangesUsedRetailerPrices = false
        val current = visiblePlan as? PlanningResult.Success ?: return@LaunchedEffect
        val store = profile.stores.sorted().firstOrNull() ?: return@LaunchedEffect
        if ((retailerOffers.isEmpty() &&
                refinementManualInputs.pricesByStore.values.all { it.isEmpty() }) ||
            WeeklyBudget.parse(profile.budgetRub) == null)
            return@LaunchedEffect
        val revisionAtStart = weekRevision
        val calculated = withContext(Dispatchers.Default) {
            val context = currentCoroutineContext()
            BudgetWeekRefiner.refine(current, profile, votes, retailerOffers,
                store, refinementPriceNow, pantryGrams,
                manualPriceKopeksByIngredient = freshRefinementPrices,
                manualPackGramsByIngredient = freshRefinementPackGrams,
                feedback = recipeFeedback,
                selectedStores = profile.stores,
                maxStoreVisits = profile.maxStoreVisits.coerceIn(1, profile.stores.size),
                manualPricesByStore = refinementManualInputs.pricesByStore,
                manualPackGramsByStore = refinementManualInputs.packGramsByStore,
                checkCancellation = { context.ensureActive() })
        }
        withContext(Dispatchers.Main.immediate) {
            if (calculated.numberOfMealChanges > 0 &&
                weekRevision == revisionAtStart && planned === current) {
                commitWeekPlan(calculated.plan, calculated.numberOfMealChanges,
                    calculated.basket.items.any {
                        it.priceSource == BasketPriceSource.USER_ENTERED
                    }, calculated.basket.items.any {
                        it.priceSource == BasketPriceSource.RETAILER_OBSERVATION
                    })
            }
        }
    }

    // Automatic on-device parser; a different week may require different
    // actual generic ingredient IDs. Never expose the browser as a fourth page.
    val activePlan = visiblePlan as? PlanningResult.Success
    val householdForCost = profile.household.toIntOrNull()?.takeIf { it in 1..20 }
    val usedFoodCostQuote = remember(activePlan, profile, pantryGrams, retailerOffers,
        manualPrices, manualPricePackGrams, manualPriceUpdatedAtEpochMs,
        refinementPriceNow) {
        activePlan?.let { week ->
            if (profile.stores.isEmpty() || householdForCost == null) null else {
                val consumedIngredients = ShoppingAggregation.fromDays(
                    week.days, householdForCost, pantryGrams = emptyMap())
                val inputs = freshManualPricesByStore(profile.city, profile.stores,
                    manualPrices, manualPricePackGrams, manualPriceUpdatedAtEpochMs,
                    refinementPriceNow)
                MultiStoreBasketOptimizer.choose(
                    consumedIngredients, retailerOffers, profile.city, profile.stores,
                    profile.maxStoreVisits.coerceIn(1, profile.stores.size),
                    WeeklyBudget.parse(profile.budgetRub)?.toLong() ?: 0L,
                    refinementPriceNow, inputs.pricesByStore, inputs.packGramsByStore
                ).estimate
            }
        }
    }
    val usedFoodWeekCost = usedFoodCostQuote?.let { quote ->
        activePlan?.let { week ->
            MealCostEstimator.sum(week.days.flatMap { day ->
                day.meals.map { meal ->
                    MealCostEstimator.estimate(meal, householdForCost!!, quote)
                }
            })
        }
    }

    Column(Modifier.fillMaxSize()) {
        val activeKey = activeAutoKey
        if (activeKey != null && activeKey == automaticShoppingKey &&
            activePlan != null && "Магнит" in profile.stores) {
            key(activeKey) {
                MagnitAutomaticPriceUpdater(
                    shopping = activePlan.shopping,
                    city = profile.city,
                    budgetRub = WeeklyBudget.parse(profile.budgetRub)?.toLong() ?: 100L,
                    strictAllergenVerification = profile.allergens.isNotBlank(),
                    onProgress = { autoStatus = it },
                    onObserved = { quote, problems ->
                        // Only completed scans are remembered. Switching
                        // tabs or changing the actual ingredient set mid-scan
                        // cannot permanently suppress the next automatic read.
                        if (activeAutoKey == activeKey &&
                            activeKey !in attemptedAutoKeys) {
                            attemptedAutoKeys += activeKey
                        }
                        // Published prices cannot guarantee SKU labels/allergens.
                        autoQuoteKey = automaticShoppingKey
                        autoRunning = false
                        autoFinished = true
                        // Release the noninteractive browser as soon as the
                        // scan finishes; results remain in the ordinary basket.
                        activeAutoKey = null
                        autoStatus = if (quote.pricedIngredientCount > 0)
                            "Цены обновлены автоматически: " +
                                "${quote.pricedIngredientCount} из " +
                                "${quote.requiredIngredientCount} продуктов"
                        else if (problems.isNotEmpty())
                            "Каталог магазина сейчас недоступен. Цены неизвестны."
                        else "Не получилось прочитать цены. Повторим при новом списке."
                    },
                    onMassOffers = { fresh ->
                        fresh.forEach(onSaveRetailerOffer)
                    },
                    onEvidence = { fresh -> autoObservations = fresh },
                    scanSource = automaticPriceSource
                )
            }
        }
        Text("FoodPlan AI", style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp))
        Text(when (page) {
            0 -> "Покупки на неделю"
            1 -> "Меню и рецепты"
            else -> "Ваши настройки"
        }, style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp))

        Box(Modifier.weight(1f).testTag(when {
            !readyForPlanning -> "home-plan-needs-budget"
            planningInProgress -> "home-plan-computing"
            else -> "home-plan-settled"
        })) {
            when (page) {
                0 -> GroceriesHome(
                    profile, pantryGrams, retailerOffers, visiblePlan,
                    onSaveProfile, automaticMealChanges,
                    publicSearchResult, publicSearchLoading,
                    selectedLentaStore = selectedLentaStore,
                    onSaveLentaStoreSelection = onSaveLentaStoreSelection,
                    lentaSearchResult = lentaSearchResult,
                    lentaSearchLoading = lentaSearchLoading,
                    manualPrices = manualPrices,
                    manualPricePackGrams = manualPricePackGrams,
                    manualPricePackUnits = manualPricePackUnits,
                    manualPriceUpdatedAtEpochMs = manualPriceUpdatedAtEpochMs,
                    onSaveManualPrice = onSaveManualPrice,
                    onSaveManualApproximatePrice = onSaveManualApproximatePrice,
                    onAddConfirmedPurchaseToPantry = onAddConfirmedPurchaseToPantry,
                    automaticMealChangesUsedManualPrices =
                        automaticMealChangesUsedManualPrices,
                    automaticMealChangesUsedRetailerPrices =
                        automaticMealChangesUsedRetailerPrices,
                    autoQuote = autoQuote.takeIf {
                        "Магнит" in profile.stores &&
                            autoQuoteKey == automaticShoppingKey
                    },
                    autoRunning = autoRunning,
                    autoFinished = autoFinished,
                    autoStatus = autoStatus,
                    onOpenRecipes = { page = 1 },
                    planIsLoading = planningInProgress,
                    expiredPantryGrams = expiredPantryGrams
                )
                1 -> {
                    if (planningInProgress) {
                        Column(Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator()
                            Text("Подбираем блюда с учётом ваших ограничений…",
                                modifier = Modifier.testTag("home-plan-loading"))
                        }
                    } else when (val result = visiblePlan) {
                        is PlanningResult.Blocked -> {
                            Column(Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Пока не получилось составить меню",
                                    style = MaterialTheme.typography.titleMedium)
                                if (!readyForPlanning) {
                                    Text("Сначала выберите недельный бюджет в разделе «Продукты».")
                                    Button(onClick = { page = 0 }) {
                                        Text("Выбрать бюджет")
                                    }
                                } else {
                                    result.reasons.forEach { Text(it) }
                                    TextButton(onClick = { page = 2 }) {
                                        Text("Перейти в настройки")
                                    }
                                }
                            }
                        }
                        is PlanningResult.Success -> {
                            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (weekSelectionSaving) Text(
                                    "Сохраняем изменения меню…",
                                    modifier = Modifier.testTag("home-week-save-pending"),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                weekSelectionSaveMessage?.let { message ->
                                    Text(message,
                                        modifier = Modifier.testTag("home-week-save-saved"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary)
                                }
                                weekSelectionSaveError?.let { message ->
                                    Text(message,
                                        modifier = Modifier.testTag("home-week-save-error"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error)
                                }
                                Row(Modifier.fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .testTag("home-day-selector"),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    (0 until result.days.size).forEach { idx ->
                                        FilterChip(selected = dayIndex == idx,
                                            onClick = { dayIndex = idx },
                                            label = { Text("День ${idx + 1}") },
                                            modifier = Modifier.testTag("home-day-chip-$idx"))
                                    }
                                }
                                Text(
                                    "На ${profile.household} чел. · ${profile.mealsPerDay} приёма/день · КБЖУ на 1 чел.",
                                    modifier = Modifier.testTag("home-household-nutrition-basis"),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                profile.foodPortrait.routine.weekendMealsPerDay
                                    ?.takeIf { it != profile.mealsPerDay.toIntOrNull() }
                                    ?.let { weekendMeals ->
                                        Text("В выходные — $weekendMeals приёма пищи",
                                            modifier = Modifier.testTag("home-weekend-meal-count"),
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    val day = result.days[dayIndex]
                                    val dayUsedFoodCost = usedFoodCostQuote?.let { quote ->
                                        day.meals.map { meal ->
                                            MealCostEstimator.estimate(
                                                meal, householdForCost!!, quote)
                                        }.let(MealCostEstimator::sum)
                                    }
                                    Text(
                                        "За неделю по использованным количествам: " +
                                            formatUsedFoodCost(usedFoodWeekCost),
                                        modifier = Modifier.testTag("home-week-used-cost"),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        usedFoodCostBasis(usedFoodWeekCost) +
                                            " Полная стоимость покупок упаковками — " +
                                            "в разделе «Продукты».",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    OutlinedButton(
                                        enabled = !regeneratingDay,
                                        modifier = Modifier.fillMaxWidth()
                                            .testTag("home-regenerate-day"),
                                        onClick = {
                                            if (regeneratingDay) return@OutlinedButton
                                            regeneratingDay = true
                                            dayRegenerationMessage = null
                                            val startingPlan = result
                                            val requestedDay = dayIndex
                                            val revisionAtStart = weekRevision
                                            screenScope.launch {
                                                val updated = withContext(Dispatchers.Default) {
                                                    RecipeConstructor.regenerateDay(
                                                        profile, votes, startingPlan, requestedDay,
                                                        pantryGrams, retailerOffers,
                                                        refinementPriceNow,
                                                        favoriteRecipeIds,
                                                        freshRefinementPrices,
                                                        freshRefinementPackGrams,
                                                        recipeFeedback
                                                    )
                                                }
                                                withContext(Dispatchers.Main.immediate) {
                                                    regeneratingDay = false
                                                    if (weekRevision != revisionAtStart ||
                                                        planned !== startingPlan) return@withContext
                                                    when (updated) {
                                                        is PlanningResult.Success -> {
                                                            commitWeekPlan(updated)
                                                            dayRegenerationMessage =
                                                                "Меню дня обновлено. Список покупок пересчитан."
                                                            selectedSlot = null
                                                        }
                                                        is PlanningResult.Blocked ->
                                                            dayRegenerationMessage =
                                                                updated.reasons.joinToString(" ")
                                                    }
                                                }
                                            }
                                        }
                                    ) {
                                        Text(if (regeneratingDay) "Подбираем блюда…"
                                            else "Подобрать другие блюда на день")
                                    }
                                    dayRegenerationMessage?.let { message ->
                                        Text(message, style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.testTag("home-regenerate-day-message"))
                                    }
                                    Text(
                                        "День: ~${day.nutrition.kcal.roundToInt()} ккал · " +
                                            "Б ${day.nutrition.protein.roundToInt()} г · " +
                                            "Ж ${day.nutrition.fat.roundToInt()} г · " +
                                            "У ${day.nutrition.carbs.roundToInt()} г",
                                        modifier = Modifier.testTag("home-day-nutrition"),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        "Использованные продукты за день: " +
                                            formatUsedFoodCost(dayUsedFoodCost),
                                        modifier = Modifier.testTag("home-day-used-cost"),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    dayUsedFoodCost?.missingIngredientIds
                                        ?.takeIf { it.isNotEmpty() }?.let { missing ->
                                            Text(
                                                "Нет цены для: " + missing.map(
                                                    ShoppingDisplayNames::forIngredient
                                                ).joinToString(", "),
                                                modifier = Modifier.testTag(
                                                    "home-day-used-cost-missing"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    result.warnings.filter { it.startsWith("Закреплён") }
                                        .distinct().forEach { warning ->
                                            Text(warning,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.testTag("home-pinned-warning"))
                                        }
                                    val targets = profile.foodPortrait.nutritionTargets
                                    if (targets.caloriesKcal != null || targets.proteinGrams != null ||
                                        targets.fatGrams != null || targets.carbsGrams != null) {
                                        Text(
                                            "Ваши дневные ориентиры: " + listOfNotNull(
                                                targets.caloriesKcal?.let { "$it ккал" },
                                                targets.proteinGrams?.let { "Б $it г" },
                                                targets.fatGrams?.let { "Ж $it г" },
                                                targets.carbsGrams?.let { "У $it г" }
                                            ).joinToString(" · ") +
                                                ". Это примерный расчёт, а не подтверждение полноценности.",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    day.meals.forEachIndexed { slot, meal ->
                                        key(dayIndex, slot) {
                                        OutlinedCard(Modifier.fillMaxWidth().testTag("home-meal-$slot").clickable {
                                            selectedSlot = slot
                                            recipeEffort = meal.selectedEffort ?: profile.cookingEffort
                                            val remainingDays =
                                                (result.days.size - dayIndex).coerceAtLeast(1)
                                            val safeBatchDays = RecipeBatchStoragePolicy
                                                .maxSafeBatchDays(profile,
                                                    remainingDays.coerceIn(1, 7))
                                            cookDays = meal.batchDays.takeIf {
                                                meal.batchStartDay == dayIndex && it > 1
                                            }?.coerceIn(1, safeBatchDays)
                                                ?: profile.foodPortrait.routine.defaultCookAheadDays
                                                    .coerceIn(1, safeBatchDays)
                                            choosingAnother = false
                                            replacementFeedbackReason = null
                                            selectedReplacementProducts = emptySet()
                                            recipeProblem = null
                                            cookingError = null
                                        }) {
                                            Column(Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                Text(mealLabel(slot),
                                                    style = MaterialTheme.typography.labelLarge)
                                                Text(meal.recipe.name,
                                                    style = MaterialTheme.typography.titleMedium)
                                                if (meal.isPinned) Text("Закреплено на эту неделю",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary)
                                                Text(RecipeFeedbackScoring.explain(profile,
                                                    meal.recipe, votes, pantryGrams.keys,
                                                    favoriteRecipeIds, recipeFeedback),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.testTag("home-meal-reason-$slot"))
                                                Text("${meal.recipe.preparation.totalMinutes} мин · " +
                                                    "~${meal.nutrition.kcal.roundToInt()} ккал · " +
                                                    "Б ${meal.nutrition.protein.roundToInt()} г · " +
                                                    "Ж ${meal.nutrition.fat.roundToInt()} г · " +
                                                    "У ${meal.nutrition.carbs.roundToInt()} г",
                                                    style = MaterialTheme.typography.bodySmall)
                                                val mealUsedCost = dayUsedFoodCost?.let {
                                                    usedFoodCostQuote?.let { quote ->
                                                        MealCostEstimator.estimate(
                                                            meal, householdForCost!!, quote)
                                                    }
                                                }
                                                Text(
                                                    "Использованные продукты: " +
                                                        formatUsedFoodCost(mealUsedCost),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    modifier = Modifier.testTag(
                                                        "home-meal-used-cost-$slot")
                                                )
                                                if (meal.batchDays > 1) Text(
                                                    if (meal.batchStartDay == dayIndex)
                                                        "Приготовить сразу на ${meal.batchDays} дня"
                                                    else "Блюдо готовится заранее на ${meal.batchDays} дня",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary)
                                                Text("Рецепт · изменить блюдо · готовить на несколько дней",
                                                    style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                        }
                                    }
                                    Text("Пищевая ценность рассчитана по продуктам до приготовления и может отличаться. " +
                                        "Полноценность недели не подтверждена. При аллергии проверяйте состав упаковки.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error)
                                    result.warnings.filter { warning ->
                                        warning.startsWith("День ${dayIndex + 1}:")
                                    }.forEach { warning ->
                                        Text(warning,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.testTag("home-energy-target-gap"))
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Личные данные и питание",
                            style = MaterialTheme.typography.titleLarge)
                        Text("Цель: ${profile.goal}")
                        Text("Тип питания: ${profile.diet}")
                        Text("Аллергии: ${profile.allergens.ifBlank { "не указаны" }}")
                        Text("Не люблю: ${profile.disliked.ifBlank { "не указано" }}")
                        Text("Человек: ${profile.household}")
                        Text("Техника: ${profile.appliances.sorted().joinToString(", ")}")
                        HomePantryStockSection(pantryItems, onSavePantryLotItem,
                            onRemovePantryLotItem)
                        Text("Оценено блюд: ${votes.size} из 25")
                        Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                            Text("Изменить настройки")
                        }
                        OutlinedButton(onClick = onReviewTastes,
                            modifier = Modifier.fillMaxWidth()) {
                            Text("Пересмотреть пищевые предпочтения")
                        }
                        HorizontalDivider()
                        Text("Новая неделя", style = MaterialTheme.typography.titleMedium)
                        Text("Можно составить исходное меню заново, сохранив профиль, оценки блюд, домашние продукты, бюджет и выбранный магазин.",
                            style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(
                            enabled = !resettingWeek && onStartNewWeek != null,
                            modifier = Modifier.fillMaxWidth().testTag("home-start-new-week"),
                            onClick = {
                                newWeekError = null
                                showNewWeekConfirmation = true
                            }
                        ) { Text("Начать новую неделю") }
                        newWeekError?.let { message ->
                            Text(message, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error)
                        }
                        Text("Параметры сохраняются на телефоне. Изменения применяются к меню и продуктам.",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        NavigationBar {
            listOf("Продукты", "Рецепты", "Настройки").forEachIndexed { idx, label ->
                NavigationBarItem(
                    selected = page == idx,
                    onClick = { page = idx },
                    icon = { Text(listOf("🛒","🍽","⚙")[idx]) },
                    label = { Text(label) },
                    alwaysShowLabel = true
                )
            }
        }
    }

    if (showNewWeekConfirmation) {
        AlertDialog(
            onDismissRequest = {
                if (!resettingWeek) showNewWeekConfirmation = false
            },
            title = { Text("Начать новую неделю?") },
            text = { Text("Заменённые блюда и настройки приготовления для текущей недели будут сброшены. " +
                "Новое меню на семь дней будет рассчитано из ваших настроек. " +
                "Профиль, вкусы, запасы продуктов, бюджет и магазин останутся.") },
            confirmButton = {
                Button(
                    enabled = !resettingWeek && onStartNewWeek != null,
                    onClick = {
                        resettingWeek = true
                        newWeekError = null
                        onStartNewWeek?.invoke { persisted ->
                            resettingWeek = false
                            if (persisted) {
                                // Clear in memory only after DataStore confirms deletion.
                                screenScope.launch {
                                    val next = withContext(Dispatchers.Default) {
                                        RecipeConstructor.constructWeek(profile, votes,
                                            pantryGrams, favoriteRecipeIds = favoriteRecipeIds,
                                            feedback = recipeFeedback)
                                    }
                                    withContext(Dispatchers.Main.immediate) {
                                        planned = next
                                        completedInitialPlanInput = initialPlanInput
                                        weekRevision++
                                        newWeekSequence++
                                        automaticMealChanges = 0
                                        dayIndex = 0
                                        selectedSlot = null
                                        showNewWeekConfirmation = false
                                        recipeProblem = null
                                        page = 1
                                    }
                                }
                            } else {
                                showNewWeekConfirmation = false
                                newWeekError = "Не получилось очистить предыдущую неделю. Данные сохранены; попробуйте ещё раз."
                            }
                        }
                    }
                ) {
                    Text(if (resettingWeek) "Сохраняем изменения" else "Начать заново")
                }
            },
            dismissButton = {
                TextButton(enabled = !resettingWeek,
                    onClick = { showNewWeekConfirmation = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    val slot = selectedSlot
    val current = visiblePlan as? PlanningResult.Success
    if (slot != null && current != null) {
        val remainingCookDays = (current.days.size - dayIndex).coerceIn(1, 7)
        val allowedCookDays = RecipeBatchStoragePolicy.maxSafeBatchDays(
            profile, remainingCookDays)
        val effectiveCookDays = cookDays.coerceIn(1, allowedCookDays)
        LaunchedEffect(slot, allowedCookDays) {
            if (cookDays != effectiveCookDays) cookDays = effectiveCookDays
        }
        val meal = current.days.getOrNull(dayIndex)?.meals?.getOrNull(slot)
        if (meal != null) {
            // Keep the transition action outside scrollable recipe content:
            // replacing the content in the middle of a pointer gesture can
            // dismiss the platform dialog before the next screen is shown.
            val recipeDialogScroll = rememberScrollState()
            LaunchedEffect(choosingAnother) { recipeDialogScroll.scrollTo(0) }
            AlertDialog(
                onDismissRequest = {
                    selectedSlot = null
                    replacementFeedbackReason = null
                },
                title = { Text(if (choosingAnother) "Продукты текущей недели"
                    else mealLabel(slot)) },
                text = {
                    Column(Modifier.verticalScroll(recipeDialogScroll),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (choosingAnother) "Выберите другое блюдо" else meal.recipe.name,
                            style = MaterialTheme.typography.titleMedium)
                        if (!choosingAnother) {
                            OutlinedButton(
                                modifier = Modifier.fillMaxWidth().testTag("home-pin-meal"),
                                onClick = {
                                    val isPinned = !meal.isPinned
                                    val pinStartDay = meal.batchStartDay ?: dayIndex
                                    val pinEndDay = pinStartDay + meal.batchDays
                                    val updatedDays = current.days.mapIndexed { day, plannedDay ->
                                        if (day !in pinStartDay until pinEndDay) plannedDay
                                        else plannedDay.copy(
                                            meals = plannedDay.meals.mapIndexed { mealIndex, item ->
                                                if (mealIndex == slot) item.copy(
                                                    isPinned = isPinned) else item
                                            })
                                    }
                                    commitWeekPlan(current.copy(days = updatedDays))
                                }
                            ) {
                                Text(if (meal.isPinned) "Открепить на эту неделю"
                                    else "Закрепить на эту неделю")
                            }
                            Text(if (meal.batchDays > 1)
                                "Порция на человека для ${meal.batchDays} дней готовки"
                                else "Порция на человека",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.testTag("home-serving-help"))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                OutlinedButton(
                                    modifier = Modifier.testTag("home-serving-decrease"),
                                    enabled = meal.servings > 0.75,
                                    onClick = {
                                        when (val updated = MealPortionPlanner.changeServings(
                                            profile, current, dayIndex, slot,
                                            (meal.servings - 0.25).coerceAtLeast(0.75),
                                            pantryGrams)) {
                                            is PlanningResult.Success -> {
                                                recipeProblem = null
                                                commitWeekPlan(updated)
                                            }
                                            is PlanningResult.Blocked ->
                                                recipeProblem = updated.reasons.joinToString("; ")
                                        }
                                    }
                                ) { Text("−") }
                                Text("${meal.servings.toString().replace('.', ',')}×",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.testTag("home-serving-count"))
                                OutlinedButton(
                                    modifier = Modifier.testTag("home-serving-increase"),
                                    enabled = meal.servings < 2.5,
                                    onClick = {
                                        when (val updated = MealPortionPlanner.changeServings(
                                            profile, current, dayIndex, slot,
                                            (meal.servings + 0.25).coerceAtMost(2.5),
                                            pantryGrams)) {
                                            is PlanningResult.Success -> {
                                                recipeProblem = null
                                                commitWeekPlan(updated)
                                            }
                                            is PlanningResult.Blocked ->
                                                recipeProblem = updated.reasons.joinToString("; ")
                                        }
                                    }
                                ) { Text("+") }
                            }
                            Text("КБЖУ и покупки пересчитаются сразу.",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        if (choosingAnother) {
                            Text("Почему хотите заменить? Необязательно — блюдо можно заменить без оценки.",
                                style = MaterialTheme.typography.labelLarge)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FeedbackReason.entries.filter { it.selectableOnReplacement }
                                    .forEach { reason ->
                                    FilterChip(
                                        selected = replacementFeedbackReason == reason,
                                        onClick = {
                                            replacementFeedbackReason =
                                                if (replacementFeedbackReason == reason) null else reason
                                        },
                                        label = { Text(reason.title) },
                                        modifier = Modifier.testTag("home-feedback-${reason.name}")
                                    )
                                }
                            }
                            val shoppingProductIds = current.shopping
                                .filter { it.requiredGrams > 0 }
                                .map { it.ingredient.id }.toSet()
                            val selectableProducts = (shoppingProductIds +
                                pantryGrams.filterValues { it > 0 }.keys).toSortedSet()
                            Text("Выберите продукты из покупок или того, что есть дома:",
                                style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .testTag("home-replacement-products"),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                selectableProducts.forEach { ingredientId ->
                                    FilterChip(
                                        selected = ingredientId in selectedReplacementProducts,
                                        onClick = {
                                            selectedReplacementProducts =
                                                if (ingredientId in selectedReplacementProducts)
                                                    selectedReplacementProducts - ingredientId
                                                else selectedReplacementProducts + ingredientId
                                        },
                                        label = {
                                            Text(ShoppingDisplayNames.forIngredient(ingredientId) +
                                                if (ingredientId !in shoppingProductIds) " · дома" else "")
                                        },
                                        modifier = Modifier.testTag(
                                            "home-replacement-product-$ingredientId"
                                        )
                                    )
                                }
                            }
                            // Keep this control mounted during the click gesture.
                            // Removing a clicked button immediately can drop
                            // Compose semantics and cancel the dialog transition.
                            TextButton(
                                enabled = selectedReplacementProducts.isNotEmpty(),
                                onClick = { selectedReplacementProducts = emptySet() }
                            ) { Text("Сбросить выбор продуктов") }
                            Text(if (selectedReplacementProducts.isEmpty())
                                "Подбираем из недельных покупок и продуктов дома с учётом диеты, вкусов и новых покупок."
                                else "Показываем варианты с выбранными продуктами: ${selectedReplacementProducts.size}.",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Text("Сколько усилий хотите потратить?",
                            style = MaterialTheme.typography.labelLarge)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            CookingEffort.entries.forEach { level ->
                                FilterChip(selected = recipeEffort == level,
                                    onClick = { recipeEffort = level },
                                    label = { Text(level.title) })
                            }
                        }
                        Text("Готовить на сколько дней?",
                            style = MaterialTheme.typography.labelLarge)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..allowedCookDays).forEach { count ->
                                FilterChip(selected = effectiveCookDays == count,
                                    modifier = Modifier.testTag("home-batch-days-$count"),
                                    onClick = { cookDays = count },
                                    label = { Text("$count дн.") })
                            }
                        }
                        Text("Выбрано: готовить на $effectiveCookDays дн.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary)
                        if (remainingCookDays > allowedCookDays) {
                            RecipeBatchStoragePolicy.rejectionMessage(
                                profile, allowedCookDays + 1)?.let { message ->
                                Text(message, color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.testTag("home-batch-storage-warning"))
                            }
                        }
                        Text("На ${profile.household} чел. Потребность в продуктах пересчитается.",
                            style = MaterialTheme.typography.bodySmall)
                        if (!choosingAnother) {
                            Text("Ингредиенты на 1 человека до приготовления:",
                                style = MaterialTheme.typography.labelLarge)
                            meal.recipe.ingredients.forEach { part ->
                                Text("• ${ShoppingDisplayNames.forIngredient(part.id)}: " +
                                    "${(part.grams * meal.servings).roundToInt()} г",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                            Text("Приготовление:", style = MaterialTheme.typography.labelLarge)
                            meal.recipe.steps.forEachIndexed { idx, step ->
                                Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("Как хранить остатки", style = MaterialTheme.typography.labelLarge)
                            Text(RecipeBatchStoragePolicy.leftoverInstructions(
                                meal.recipe.storageGuidance),
                                style = MaterialTheme.typography.bodySmall)
                            RecipeBatchStoragePolicy.batchInstructions(effectiveCookDays)?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.testTag("home-batch-storage-guidance"))
                            }
                            val canConfirmCooking = meal.batchDays <= 1 ||
                                meal.batchStartDay == dayIndex
                            val selectionForCooking = remember(current, profile, votes, pantryGrams) {
                                SavedWeekPlanner.capture(current, profile, votes, pantryGrams)
                            }
                            val cookingKey = if (canConfirmCooking) {
                                PreparedMealAccounting.confirmationKey(
                                    dayIndex, slot, meal, selectionForCooking
                                )
                            } else null
                            val alreadyCooked = cookingKey?.let(preparedMealKeys::contains) == true
                            TextButton(
                                enabled = canConfirmCooking && !alreadyCooked &&
                                    !savingCookConfirmation,
                                modifier = Modifier.fillMaxWidth()
                                    .testTag("home-confirm-cooked"),
                                onClick = {
                                    cookingError = null
                                    showCookConfirmation = true
                                }
                            ) {
                                Text(when {
                                    alreadyCooked -> "Отмечено приготовленным"
                                    meal.batchDays > 1 -> "Отметить приготовленным · на ${meal.batchDays} дня"
                                    else -> "Отметить приготовленным"
                                })
                            }
                            if (meal.batchDays > 1 && !canConfirmCooking) {
                                Text("Для блюда на несколько дней подтвердите приготовление в день начала готовки.",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                            cookingError?.let {
                                Text(it, color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        if (choosingAnother) {
                            val previews = remember(current, profile, votes, pantryGrams,
                                retailerOffers, dayIndex, slot, recipeEffort, effectiveCookDays,
                                selectedReplacementProducts, favoriteRecipeIds,
                                freshRefinementPrices, freshRefinementPackGrams, recipeFeedback) {
                                RecipeConstructor.suggestReplacements(
                                    profile, votes, current, dayIndex, slot, recipeEffort,
                                    cookingDays = effectiveCookDays, pantryGrams = pantryGrams,
                                    offers = retailerOffers, nowEpochMs = System.currentTimeMillis(),
                                    maxResults = 12,
                                    selectedIngredientIds = selectedReplacementProducts,
                                    favoriteRecipeIds = favoriteRecipeIds,
                                    manualPriceKopeksByIngredient = freshRefinementPrices,
                                    manualPackGramsByIngredient = freshRefinementPackGrams,
                                    feedback = recipeFeedback
                                )
                            }
                            if (previews.isEmpty()) Text(
                                "Нет других блюд с выбранными ограничениями.",
                                style = MaterialTheme.typography.bodySmall)
                            previews.forEach { option ->
                                Row(Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(modifier = Modifier.weight(1f)
                                    .testTag("home-replacement-${option.recipe.id}"),
                                    onClick = {
                                        val updated = RecipeBatchPlanner.apply(profile,
                                            votes, current, dayIndex, slot, option.recipe.id,
                                            effectiveCookDays, recipeEffort, pantryGrams)
                                        when (updated) {
                                            is PlanningResult.Success -> {
                                                replacementFeedbackReason?.let { reason ->
                                                    onRecordRecipeFeedback(meal.recipe.id, reason)
                                                }
                                                commitWeekPlan(updated)
                                                selectedSlot = null
                                            }
                                            is PlanningResult.Blocked ->
                                                recipeProblem = updated.reasons.joinToString("; ")
                                        }
                                    }) {
                                    Column(Modifier.fillMaxWidth()) {
                                        Text(option.recipe.name)
                                        val reusable = option.reusedIngredientIds.size
                                        val extras = option.newIngredientIds.size
                                        Text("Уже в списке: $reusable · новых продуктов: $extras",
                                            style = MaterialTheme.typography.bodySmall)
                                        if (extras > 0) Text(
                                            "Добавить: " + option.newIngredientIds.sorted()
                                                .joinToString(", ") { ShoppingDisplayNames.forIngredient(it) },
                                            style = MaterialTheme.typography.bodySmall)
                                        if (option.increasedPurchaseGrams.isNotEmpty()) Text(
                                            "Понадобится больше: " +
                                                option.increasedPurchaseGrams.keys.sorted()
                                                    .joinToString(", ") { ShoppingDisplayNames.forIngredient(it) },
                                            style = MaterialTheme.typography.bodySmall)
                                        val budgetBasis = when {
                                            BasketPriceSource.USER_ENTERED in option.budgetPriceSources &&
                                                BasketPriceSource.RETAILER_OBSERVATION in option.budgetPriceSources ->
                                                "пользовательские оценки и данные каталога"
                                            BasketPriceSource.USER_ENTERED in option.budgetPriceSources ->
                                                "пользовательские оценки"
                                            BasketPriceSource.RETAILER_OBSERVATION in option.budgetPriceSources ->
                                                "данные каталога"
                                            else -> "доступные цены"
                                        }
                                        Text("Бюджетная проверка учитывает $budgetBasis: " + when(option.fitsBudget) {
                                            true -> "укладывается в бюджет"
                                            false -> "уже выше лимита"
                                            null -> "полную сумму определить нельзя: найдены не все цены"
                                        }, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                TextButton(
                                    modifier = Modifier.testTag("home-favorite-${option.recipe.id}"),
                                    onClick = {
                                        onSetRecipeFavorite(
                                            option.recipe.id,
                                            option.recipe.id !in favoriteRecipeIds
                                        )
                                    }
                                ) {
                                    Text(if (option.recipe.id in favoriteRecipeIds) "♥" else "♡",
                                        style = MaterialTheme.typography.titleLarge)
                                }
                                }
                            }
                        }
                        recipeProblem?.let { Text(it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("home-recipe-problem")) }
                    }
                },
                confirmButton = {
                    if (choosingAnother) {
                        TextButton(onClick = { choosingAnother = false }) {
                            Text("К рецепту")
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(
                                modifier = Modifier.testTag("home-open-replacement"),
                                onClick = {
                                    choosingAnother = true
                                    replacementFeedbackReason = null
                                    selectedReplacementProducts = emptySet()
                                    recipeProblem = null
                                }
                            ) { Text("Другое блюдо") }
                            Button(enabled = !weekSelectionSaving,
                                modifier = Modifier.testTag("home-save-meal-selection"),
                                onClick = {
                                val updated = RecipeBatchPlanner.apply(profile,votes,
                                    current,dayIndex,slot,meal.recipe.id,effectiveCookDays,recipeEffort,pantryGrams)
                                when (updated) {
                                    is PlanningResult.Success -> {
                                        commitWeekPlan(updated)
                                        selectedSlot = null
                                    }
                                    is PlanningResult.Blocked ->
                                        recipeProblem = updated.reasons.joinToString("; ")
                                }
                            }) { Text(if (weekSelectionSaving) "Сохраняем…" else "Сохранить") }
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        selectedSlot = null
                        replacementFeedbackReason = null
                    }) { Text("Закрыть") }
                }
            )
            if (showCookConfirmation && !choosingAnother) {
                val selection = SavedWeekPlanner.capture(current, profile, votes, pantryGrams)
                val key = PreparedMealAccounting.confirmationKey(
                    dayIndex, slot, meal, selection
                )
                val usage = PreparedMealAccounting.ingredientUsage(
                    meal, profile.household.toIntOrNull() ?: 1
                )
                AlertDialog(
                    onDismissRequest = {
                        if (!savingCookConfirmation) showCookConfirmation = false
                    },
                    title = { Text("Подтвердить приготовление?") },
                    text = {
                        Column(Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Списание произойдёт только после подтверждения. Учтём только имеющиеся дома продукты с действующим сроком хранения; недостающий объём не спишется.")
                            Text("Количество на ${profile.household} чел." +
                                if (meal.batchDays > 1) " на ${meal.batchDays} дня:" else ":",
                                style = MaterialTheme.typography.labelLarge)
                            usage.forEach { (id, grams) ->
                                Text("• ${ShoppingDisplayNames.forIngredient(id)} — $grams г")
                            }
                            if (savingCookConfirmation) LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth())
                            cookingError?.let {
                                Text(it, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            enabled = !savingCookConfirmation,
                            modifier = Modifier.testTag("home-cooking-confirm"),
                            onClick = {
                                savingCookConfirmation = true
                                onConfirmMealCooked(key, usage, selection) { saved ->
                                    savingCookConfirmation = false
                                    if (saved) {
                                        showCookConfirmation = false
                                        selectedSlot = null
                                        cookingError = null
                                    } else {
                                        cookingError = "Не удалось сохранить приготовление. Домашние запасы не изменены; попробуйте ещё раз."
                                    }
                                }
                            }
                        ) { Text("Да, приготовлено") }
                    },
                    dismissButton = {
                        TextButton(
                            enabled = !savingCookConfirmation,
                            modifier = Modifier.testTag("home-cooking-cancel"),
                            onClick = { showCookConfirmation = false }
                        ) { Text("Отмена") }
                    }
                )
            }
        }
    }
}

private fun mealLabel(index: Int): String = when(index) {
    0 -> "Завтрак"
    1 -> "Обед"
    2 -> "Ужин"
    3 -> "Полдник"
    else -> "Приём пищи ${index + 1}"
}

private fun formatUsedFoodCost(estimate: MealCostEstimate?): String =
    estimate?.costKopeks?.let { "${ManualBasketPrices.formatKopeks(it)} ₽" }
        ?: "неизвестна"

private fun usedFoodCostBasis(estimate: MealCostEstimate?): String {
    val sources = estimate?.priceSources.orEmpty()
    val basis = when {
        sources == setOf(BasketPriceSource.RETAILER_OBSERVATION,
            BasketPriceSource.USER_ENTERED) -> "по каталогу магазина и вашим ценам"
        BasketPriceSource.RETAILER_OBSERVATION in sources -> "по каталогу магазина"
        BasketPriceSource.USER_ENTERED in sources -> "по вашим оценкам упаковок"
        else -> "Стоимость использованных продуктов неизвестна: нет цен"
    }
    return "Ориентировочная стоимость $basis " +
        "(каталог до 7 дней, ваши оценки до 30 дней)."
}

@Composable
private fun GroceriesHome(
    profile: FoodProfile,
    pantryGrams: Map<String, Int>,
    retailerOffers: List<RetailerOffer>,
    plan: PlanningResult,
    onSaveProfile: (FoodProfile, (Boolean) -> Unit) -> Unit,
    automaticMealChanges: Int = 0,
    publicSearchResult: PublicSearchDiscovery? = null,
    publicSearchLoading: Boolean = false,
    selectedLentaStore: SelectedLentaStore? = null,
    onSaveLentaStoreSelection: (SelectedLentaStore, (Boolean) -> Unit) -> Unit = { _, done -> done(false) },
    lentaSearchResult: LentaPublicSearchResult? = null,
    lentaSearchLoading: Boolean = false,
    manualPrices: Map<String, Long> = emptyMap(),
    manualPricePackGrams: Map<String, Int> = emptyMap(),
    manualPricePackUnits: Map<String, PurchasePack> = emptyMap(),
    manualPriceUpdatedAtEpochMs: Map<String, Long> = emptyMap(),
    onSaveManualPrice: (
        String, String, String, Long, Int, (Boolean) -> Unit
    ) -> Unit = { _, _, _, _, _, completed -> completed(false) },
    onSaveManualApproximatePrice: (
        String, String, String, Long, PurchasePack, (Boolean) -> Unit
    ) -> Unit = { _, _, _, _, _, completed -> completed(false) },
    onAddConfirmedPurchaseToPantry: (
        String, String, Int, (Boolean) -> Unit
    ) -> Unit = { _, _, _, completed -> completed(false) },
    automaticMealChangesUsedManualPrices: Boolean = false,
    automaticMealChangesUsedRetailerPrices: Boolean = false,
    autoQuote: RetailWeekQuote? = null,
    autoRunning: Boolean = false,
    autoFinished: Boolean = false,
    autoStatus: String = "",
    onOpenRecipes: () -> Unit = {},
    planIsLoading: Boolean = false,
    expiredPantryGrams: Map<String, Int> = emptyMap()
) {
    val saveScope = rememberCoroutineScope()
    var savingShoppingChoices by remember { mutableStateOf(false) }
    var shoppingChoiceSaveError by remember { mutableStateOf<String?>(null) }
    var shoppingChoiceSaveMessage by remember { mutableStateOf<String?>(null) }
    var editingShoppingChoices by remember {
        mutableStateOf(WeeklyBudget.parse(profile.budgetRub) == null)
    }
    var expandedManualPriceIngredientId by remember { mutableStateOf<String?>(null) }
    var purchaseDialogIngredientId by remember { mutableStateOf<String?>(null) }
    var purchaseAmountText by remember { mutableStateOf("") }
    var purchaseConfirmationId by remember { mutableStateOf("") }
    var purchaseSaving by remember { mutableStateOf(false) }
    var purchaseError by remember { mutableStateOf<String?>(null) }
    var purchaseSavedMessage by remember { mutableStateOf<String?>(null) }
    var manualPriceSavingIngredientId by remember { mutableStateOf<String?>(null) }
    var manualPriceError by remember { mutableStateOf<String?>(null) }
    var manualPriceSavedMessage by remember { mutableStateOf<String?>(null) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val shoppingScrollState = rememberScrollState()
    LaunchedEffect(profile.budgetRub, profile.city, profile.stores,
        profile.maxStoreVisits) {
        // After the first save, start on the actual groceries instead of
        // forcing users through the configuration form every visit. When a
        // saved retailer or budget changes, show the updated price status and
        // basket summary at the top instead of leaving the user at the old
        // form's scroll position.
        if (WeeklyBudget.parse(profile.budgetRub) != null) {
            editingShoppingChoices = false
            shoppingScrollState.scrollTo(0)
        }
    }
    var budgetInput by remember(profile.budgetRub) { mutableStateOf(profile.budgetRub) }
    var cityInput by remember(profile.city) { mutableStateOf(profile.city) }
    var selectedStores by remember(profile.stores) {
        mutableStateOf(profile.stores.filter { it in GroceryStoreChoices.stores }.toSet()
            .ifEmpty { setOf("Пятёрочка") })
    }
    var maxStoreVisits by remember(profile.maxStoreVisits, profile.stores) {
        mutableIntStateOf(profile.maxStoreVisits.coerceIn(1, profile.stores.size.coerceAtLeast(1)))
    }
    var shop by remember(profile.stores) {
        mutableStateOf(profile.stores.sorted().firstOrNull() ?: "Пятёрочка")
    }
    val chosenReady = WeeklyBudget.parse(budgetInput) != null &&
        cityInput.trim().length >= 2 && selectedStores.isNotEmpty() &&
        maxStoreVisits in 1..selectedStores.size && shop in selectedStores &&
        ("Лента" !in selectedStores || selectedLentaStore?.city.equals(cityInput.trim(), true))
    val profileMatches = profile.budgetRub == budgetInput &&
        profile.city == cityInput.trim() && profile.stores == selectedStores &&
        profile.maxStoreVisits == maxStoreVisits
    val canReadPlan = chosenReady && profileMatches

    Column(Modifier.fillMaxSize().verticalScroll(shoppingScrollState)
        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        shoppingChoiceSaveMessage?.let { message ->
            if (!editingShoppingChoices) Text(message,
                modifier = Modifier.testTag("home-shopping-choice-save-status"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary)
        }
        purchaseSavedMessage?.let { message ->
            Text(message, modifier = Modifier.testTag("home-purchase-saved"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary)
        }
        manualPriceSavedMessage?.let { message ->
            Text(message, modifier = Modifier.testTag("home-manual-price-saved"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary)
        }
        if (!editingShoppingChoices && canReadPlan) {
            Text("На неделю: ${profile.budgetRub} ₽ · " +
                "${selectedStores.sorted().joinToString(", ")} · не более " +
                "$maxStoreVisits ${when (maxStoreVisits) {
                    1 -> "магазина"
                    in 2..4 -> "магазина"
                    else -> "магазинов"
                }}",
                style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { editingShoppingChoices = true },
                modifier = Modifier.testTag("home-edit-shopping")) {
                Text("Изменить бюджет и магазины")
            }
        } else {
        Text("Бюджет на неделю", style = MaterialTheme.typography.titleMedium)
        val amount = WeeklyBudget.parse(budgetInput)
        Text(if (amount == null) "Укажите сумму" else "$amount ₽",
            style = MaterialTheme.typography.headlineSmall)
        Slider(
            value = (amount?.toFloat() ?: 100f).coerceIn(100f,100000f),
            onValueChange = { budgetInput = it.roundToInt().coerceIn(100,100000).toString() },
            valueRange = 100f..100000f,
            modifier = Modifier.fillMaxWidth().testTag("home-weekly-budget-slider")
        )
        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
            Text("100 ₽", style = MaterialTheme.typography.labelSmall)
            Text("100 000 ₽", style = MaterialTheme.typography.labelSmall)
        }
        OutlinedTextField(
            value = budgetInput, onValueChange = { text ->
                if (WeeklyBudget.acceptsInput(text))
                    budgetInput = text
            },
            label = { Text("Точная сумма, например 63 218 ₽") },
            modifier = Modifier.fillMaxWidth().testTag("home-weekly-budget-exact-input"),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
            isError = budgetInput.isNotBlank() && amount == null,
            singleLine = true
        )
        OutlinedTextField(value = cityInput, onValueChange = { cityInput = it },
            label = { Text("Город") }, singleLine = true,
            modifier = Modifier.fillMaxWidth())
        ShoppingStoreSelection(
            selectedStores = selectedStores,
            maxStoreVisits = maxStoreVisits,
            priceEntryStore = shop,
            onToggleStore = { name ->
                val updated = if (name in selectedStores) selectedStores - name
                    else selectedStores + name
                selectedStores = updated
                maxStoreVisits = maxStoreVisits.coerceIn(1, updated.size.coerceAtLeast(1))
                if (shop !in updated) shop = updated.sorted().firstOrNull().orEmpty()
            },
            onMaxStoreVisits = { maxStoreVisits = it },
            onPriceEntryStore = { shop = it }
        )
        if ("Лента" in selectedStores) {
            Spacer(Modifier.height(8.dp))
            LentaStorePicker(
                city = cityInput,
                selectedStore = selectedLentaStore,
                onSelected = onSaveLentaStoreSelection
            )
        }
        Button(
            enabled = chosenReady && !savingShoppingChoices,
            onClick = {
                if (chosenReady && !savingShoppingChoices) {
                    savingShoppingChoices = true
                    shoppingChoiceSaveError = null
                    shoppingChoiceSaveMessage = null
                    val updatedProfile = profile.copy(
                        budgetRub = budgetInput, city = cityInput.trim(),
                        stores = selectedStores, maxStoreVisits = maxStoreVisits
                    )
                    onSaveProfile(updatedProfile) { saved ->
                        savingShoppingChoices = false
                        if (saved) {
                            shoppingChoiceSaveMessage = "Настройки покупок сохранены"
                            editingShoppingChoices = false
                            saveScope.launch { shoppingScrollState.scrollTo(0) }
                        } else {
                            shoppingChoiceSaveError =
                                "Не удалось сохранить настройки покупок. Повторите попытку."
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("home-save-shopping-choices")
        ) { Text(if (savingShoppingChoices) "Сохраняем настройки…"
            else "Собрать список на неделю") }
        shoppingChoiceSaveError?.let { message -> Text(message,
            modifier = Modifier.testTag("home-shopping-choice-save-error"),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall) }
        if (WeeklyBudget.parse(profile.budgetRub) != null && profileMatches) {
            TextButton(onClick = { editingShoppingChoices = false }) { Text("Отмена") }
        }
        }

        if (!canReadPlan) {
            Text("Выберите бюджет и магазины, затем соберите список продуктов.",
                style = MaterialTheme.typography.bodyMedium)
            return@Column
        }
        when (plan) {
            is PlanningResult.Blocked -> {
                if (planIsLoading) {
                    Text("Подбираем блюда с учётом ваших ограничений…",
                        modifier = Modifier.testTag("home-plan-loading-products"),
                        style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text("Пока невозможно составить безопасное меню:",
                        style = MaterialTheme.typography.titleMedium)
                    plan.reasons.forEach { Text(it) }
                }
            }
            is PlanningResult.Success -> {
                if (shop == "Магнит") {
                    Text(
                        if (autoRunning) "Получаем цены из каталога автоматически"
                        else if (autoFinished) autoStatus
                        else "Цены сети обновляются автоматически при составлении списка",
                        modifier = Modifier.testTag("home-auto-price-status"),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Примерные цены сети. Без адреса и подтверждения наличия.",
                        style = MaterialTheme.typography.bodySmall)
                } else if (shop == "ВкусВилл") {
                    Text("ВкусВилл: цена учитывается только для видимой карточки с " +
                        "однозначным названием и массой упаковки; наличие и цена на кассе " +
                        "не подтверждены.",
                        modifier = Modifier.testTag("home-retailer-price-not-supported"),
                        style = MaterialTheme.typography.bodySmall)
                } else if (shop == "Лента") {
                    Text("Цены берутся из каталога выбранного магазина Ленты. " +
                        "Остаток относится к выбранной точке на момент запроса; " +
                        "checkout-цена не подтверждена.",
                        modifier = Modifier.testTag("home-lenta-price-status"),
                        style = MaterialTheme.typography.bodySmall)
                } else {
                    // Never take another shop's SKU/price just to fill the
                    // basket. Unsupported adapters are an honest UNKNOWN.
                    Text("Автоматическое чтение цен для магазина «$shop» пока " +
                        "не подключено. Список продуктов и рецепты доступны.",
                        modifier = Modifier.testTag("home-retailer-price-not-supported"),
                        style = MaterialTheme.typography.bodySmall)
                }
                // Refresh the freshness cutoff whenever this store's quote data
                // changes. A timestamp captured on first entry can predate a
                // price fetched or saved moments later and incorrectly hide it.
                var pricingNow by remember(profile.city, selectedStores, retailerOffers,
                    manualPrices, manualPricePackGrams, manualPricePackUnits,
                    manualPriceUpdatedAtEpochMs) {
                    mutableLongStateOf(System.currentTimeMillis())
                }
                LaunchedEffect(profile.city, selectedStores, retailerOffers, manualPrices,
                    manualPricePackGrams, manualPricePackUnits,
                    manualPriceUpdatedAtEpochMs) {
                    while (true) {
                        delay(60_000L)
                        pricingNow = System.currentTimeMillis()
                    }
                }
                val scopedPricePrefix = "${profile.city}|$shop|"
                val storedManualPrices = manualPrices.filterKeys {
                    it.startsWith(scopedPricePrefix)
                }.mapKeys { it.key.removePrefix(scopedPricePrefix) }
                val storedManualPackGrams = manualPricePackGrams.filterKeys {
                    it.startsWith(scopedPricePrefix)
                }.mapKeys { it.key.removePrefix(scopedPricePrefix) }
                val storedManualPackUnits = manualPricePackUnits.filterKeys {
                    it.startsWith(scopedPricePrefix)
                }.mapKeys { it.key.removePrefix(scopedPricePrefix) }
                val storedManualUpdatedAt = manualPriceUpdatedAtEpochMs.filterKeys {
                    it.startsWith(scopedPricePrefix)
                }.mapKeys { it.key.removePrefix(scopedPricePrefix) }
                val freshManualIds = storedManualPrices.keys.filter { id ->
                    val savedAt = storedManualUpdatedAt[id]
                    savedAt != null && savedAt <= pricingNow &&
                        pricingNow - savedAt <= MANUAL_PRICE_MAX_AGE_MS &&
                        storedManualPackGrams[id] != null
                }.toSet()
                val usableManualPrices = storedManualPrices.filterKeys { it in freshManualIds }
                val usableManualPackGrams = storedManualPackGrams.filterKeys { it in freshManualIds }
                val freshManualInputs = remember(profile.city, selectedStores, manualPrices,
                    manualPricePackGrams, manualPriceUpdatedAtEpochMs, pricingNow) {
                    freshManualPricesByStore(profile.city, selectedStores,
                        manualPrices, manualPricePackGrams, manualPriceUpdatedAtEpochMs,
                        pricingNow)
                }
                val freshManualApproximateInputs = remember(
                    profile.city, selectedStores, manualPrices, manualPricePackUnits,
                    manualPriceUpdatedAtEpochMs, pricingNow
                ) {
                    freshManualApproximatePricesByStore(
                        profile.city, selectedStores, manualPrices, manualPricePackUnits,
                        manualPriceUpdatedAtEpochMs, pricingNow
                    )
                }
                val multiStoreQuote = remember(plan.shopping, retailerOffers, profile.city,
                    selectedStores, maxStoreVisits, profile.budgetRub, pricingNow,
                    freshManualInputs) {
                    MultiStoreBasketOptimizer.choose(
                        plan.shopping, retailerOffers, profile.city, selectedStores,
                        maxStoreVisits, WeeklyBudget.parse(profile.budgetRub)?.toLong() ?: 0L,
                        pricingNow, freshManualInputs.pricesByStore,
                        freshManualInputs.packGramsByStore
                    )
                }
                val quotes = multiStoreQuote.estimate
                val selectedStoreManualApproximateInputs =
                    freshManualApproximateInputs[shop].orEmpty()
                val manualModeledEstimates = plan.shopping.mapNotNull { need ->
                    val input = selectedStoreManualApproximateInputs[need.ingredient.id]
                        ?: return@mapNotNull null
                    ManualApproximateBasketPrices.estimate(
                        need.ingredient.id, need.grams, input.pack, input.priceKopeks
                    )?.let { need.ingredient.id to it }
                }.toMap()
                val retailerModeledEstimates = autoQuote?.lines.orEmpty().mapNotNull { line ->
                    line.modeledPurchaseConversion?.let { line.ingredientId to it }
                }.toMap()
                val manualEstimatesForWeekRange = manualModeledEstimates.takeIf {
                    shop in multiStoreQuote.storesVisited ||
                        multiStoreQuote.storesVisited.size < maxStoreVisits
                }.orEmpty()
                val modeledWeekRange = ManualApproximateBasketPrices.weeklyRange(
                    needs = plan.shopping,
                    exactLineCostsKopeks = quotes.lines.mapNotNull { line ->
                        line.costKopeks?.let { line.ingredientId to it }
                    }.toMap(),
                    manualEstimatesByIngredient = manualEstimatesForWeekRange,
                    retailerEstimatesByIngredient = retailerModeledEstimates
                )
                val quoteSources = quotes.lines.mapNotNull { it.priceSource }.toSet()
                val quoteBasis = when {
                    BasketPriceSource.USER_ENTERED in quoteSources &&
                        BasketPriceSource.RETAILER_OBSERVATION in quoteSources ->
                        "ценам каталога и вашим оценкам"
                    BasketPriceSource.USER_ENTERED in quoteSources -> "вашим оценкам"
                    BasketPriceSource.RETAILER_OBSERVATION in quoteSources -> "ценам каталога"
                    else -> "известным ценам"
                }
                if (shop == "ВкусВилл" && publicSearchLoading) {
                    Text("Подбираем варианты из каталога ВкусВилла. " +
                        "Цена и наличие пока неизвестны.",
                        style = MaterialTheme.typography.bodySmall)
                } else if (shop == "ВкусВилл" && publicSearchResult?.message != null) {
                    Text(publicSearchResult?.message.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error)
                } else if (shop == "Лента" && selectedLentaStore?.city.equals(profile.city, true) && lentaSearchLoading) {
                    Text("Проверяем цены и остатки в выбранном магазине Ленты…",
                        modifier = Modifier.testTag("home-lenta-search-loading"),
                        style = MaterialTheme.typography.bodySmall)
                } else if (shop == "Лента" && lentaSearchResult?.message != null) {
                    Text(lentaSearchResult.message.orEmpty(),
                        modifier = Modifier.testTag("home-lenta-search-message"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error)
                } else if (shop == "Лента" && selectedLentaStore?.city.equals(profile.city, true) &&
                    lentaSearchResult?.complete == true) {
                    val offerCount = lentaSearchResult.productsByIngredient.values.sumOf { candidates ->
                        candidates.count { it.packageGrams != null && it.priceKopeks != null }
                    }
                    val unitPackCount = lentaSearchResult.productsByIngredient.values.sumOf { candidates ->
                        candidates.count { it.purchasePack != null && it.priceKopeks != null }
                    }
                    Text("В выбранной точке найдены карточки с точной массой и ценой: " +
                        "$offerCount. Наличие проверяется по отдельным строкам каталога.",
                        modifier = Modifier.testTag("home-lenta-search-complete"),
                        style = MaterialTheme.typography.bodySmall)
                    if (unitPackCount > 0) Text(
                        "Отдельно есть цены упаковок и бутылок: $unitPackCount; " +
                            "их количество не пересчитывается в граммы рецептов.",
                        modifier = Modifier.testTag("home-lenta-unit-pack-prices"),
                        style = MaterialTheme.typography.bodySmall)
                    lentaSearchResult.productsByIngredient.entries
                        .asSequence()
                        .flatMap { (ingredientId, products) -> products.asSequence()
                            .filter { it.purchasePack != null && it.priceKopeks != null }
                            .map { ingredientId to it }
                        }
                        .groupBy({ it.first }, { it.second })
                        .toSortedMap()
                        .forEach { (ingredientId, candidates) ->
                            val modeledPackEstimate = plan.shopping
                                .firstOrNull {
                                    it.ingredient.id == ingredientId && it.grams > 0
                                }
                                ?.let { need ->
                                    candidates.mapNotNull { candidate ->
                                        val candidatePack = candidate.purchasePack
                                            ?: return@mapNotNull null
                                        val candidatePrice = candidate.priceKopeks
                                            ?: return@mapNotNull null
                                        ManualApproximateBasketPrices.estimate(
                                            ingredientId, need.grams,
                                            candidatePack, candidatePrice
                                        )?.let { candidate to it }
                                    }.minWithOrNull(
                                        compareBy<Pair<LentaPublicProduct,
                                            ApproximatePurchaseConversion>> {
                                            it.second.maximumCostKopeks ?: Long.MAX_VALUE
                                        }.thenBy {
                                            it.second.minimumCostKopeks ?: Long.MAX_VALUE
                                        }.thenBy { it.first.id }
                                    )
                                }
                            val product = modeledPackEstimate?.first
                                ?: candidates.minWithOrNull(
                                    compareBy<LentaPublicProduct> {
                                        requireNotNull(it.priceKopeks).toDouble() /
                                            requireNotNull(it.purchasePack).quantity
                                    }.thenBy { it.priceKopeks }
                                        .thenBy { it.id }
                                ) ?: return@forEach
                            val pack = requireNotNull(product.purchasePack)
                            val price = requireNotNull(product.priceKopeks)
                            val quantity = when (pack.unit) {
                                PurchaseUnit.PIECE -> "${pack.quantity} шт."
                                PurchaseUnit.MILLILITRE -> "${pack.quantity} мл"
                                PurchaseUnit.GRAM -> "${pack.quantity} г"
                                PurchaseUnit.UNPEELED_GRAM ->
                                    "${pack.quantity} г вместе с кожурой"
                                PurchaseUnit.NET_WITH_LIQUID_GRAM ->
                                    "${pack.quantity} г вместе с жидкостью"
                            }
                            Text(
                                "${ShoppingDisplayNames.forIngredient(ingredientId)}: " +
                                    "$quantity · ${ManualBasketPrices.formatKopeks(price)} ₽ " +
                                    "за упаковку. Цена не включена в подтверждённый " +
                                    "итог недели.",
                                modifier = Modifier.testTag(
                                    "home-lenta-unit-pack-price-$ingredientId"),
                                style = MaterialTheme.typography.bodySmall
                            )
                            modeledPackEstimate?.second?.let { estimate ->
                                val minimumPacks = estimate.minimumWholePackages
                                val maximumPacks = estimate.maximumWholePackages
                                val minimumCost = estimate.minimumCostKopeks
                                val maximumCost = estimate.maximumCostKopeks
                                if (minimumPacks != null && maximumPacks != null &&
                                    minimumCost != null && maximumCost != null) {
                                    val packs = if (minimumPacks == maximumPacks)
                                        "$minimumPacks" else "$minimumPacks–$maximumPacks"
                                    val cost = if (minimumCost == maximumCost)
                                        "${ManualBasketPrices.formatKopeks(minimumCost)} ₽"
                                        else "${ManualBasketPrices.formatKopeks(minimumCost)}–" +
                                            "${ManualBasketPrices.formatKopeks(maximumCost)} ₽"
                                    Text(
                                        "Ориентир по источникам: $packs уп. · $cost " +
                                            "(модель, не подтверждённое количество). " +
                                            estimate.userCaveat,
                                        modifier = Modifier.testTag(
                                            "home-lenta-modeled-unit-estimate-$ingredientId"),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            Text("Каталог: ${product.name}",
                                style = MaterialTheme.typography.bodySmall)
                        }
                }
                Text("Продукты на 7 дней", style = MaterialTheme.typography.titleLarge)
                if (selectedStores.size > 1) {
                    Text("Покупки распределены по ${multiStoreQuote.storesVisited.size} " +
                        "из разрешённых $maxStoreVisits магазинов: " +
                        (multiStoreQuote.storesVisited.takeIf { it.isNotEmpty() }
                            ?.sorted()?.joinToString(", ") ?: "цены пока неизвестны"),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("home-multistore-assignment"))
                }
                TextButton(onClick = onOpenRecipes,
                    modifier = Modifier.testTag("home-open-week-recipes")) {
                    Text("Посмотреть 7 дней и рецепты")
                }
                if (automaticMealChanges > 0) {
                    val priceBasis = when {
                        automaticMealChangesUsedManualPrices && automaticMealChangesUsedRetailerPrices ->
                            "вашим оценкам и ценам каталога"
                        automaticMealChangesUsedManualPrices -> "вашим оценкам"
                        else -> "ценам каталога"
                    }
                    Text("Меню автоматически скорректировано под бюджет: " +
                        "$automaticMealChanges замен блюд по $priceBasis.",
                        modifier = Modifier.testTag("home-budget-auto-refined"),
                        style = MaterialTheme.typography.bodySmall)
                }
                Text("На ${profile.household} чел. · ${plan.shopping.count { it.grams > 0 }} продуктов",
                    style = MaterialTheme.typography.bodyMedium)
                if (quotes.missingLines > 0) {
                    Text("Для ${quotes.missingLines} позиций пока нет примерной цены в каталоге. " +
                        "Стоимость всей корзины неизвестна.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall)
                    if (quotes.coveredLines > 0) {
                        Text("Известная часть корзины по $quoteBasis: " +
                            "~${ManualBasketPrices.formatKopeks(quotes.knownTotalKopeks)} ₽. " +
                            "Это неполная сумма.", style = MaterialTheme.typography.bodySmall)
                    }
                    val unknownNeeds = quotes.lines.filter { it.costKopeks == null }
                        .mapNotNull { line -> plan.shopping.firstOrNull {
                            it.ingredient.id == line.ingredientId
                        }?.ingredient?.id?.let(ShoppingDisplayNames::forIngredient) }
                        .distinct()
                    if (unknownNeeds.isNotEmpty()) {
                        val visibleNeeds = unknownNeeds.take(3).joinToString(", ")
                        val remainingNeeds = unknownNeeds.size - 3
                        Text("Не удалось подтвердить цену или фасовку для: $visibleNeeds" +
                            if (remainingNeeds > 0) " и ещё $remainingNeeds поз." else ".",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("home-unknown-purchase-needs"))
                    }
                    if (quotes.knownSubtotalExceedsBudget)
                        Text("Даже известные цены уже превышают ваш бюджет.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("home-budget-exceeded"))
                } else {
                    Text("Предварительная стоимость по $quoteBasis: " +
                        "${ManualBasketPrices.formatKopeks(quotes.knownTotalKopeks)} ₽",
                        style = MaterialTheme.typography.titleMedium)
                    if (quotes.budgetEstimate == false) Text(
                        "Корзина превышает бюджет. Попробуйте заменить блюда.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("home-budget-exceeded"))
                }
                if (quotes.budgetEstimate == null) {
                    modeledWeekRange?.let { range ->
                        ModeledWeeklyCostSummary(range, "home-modeled-week-price-range")
                    }
                }
                plan.shopping.filter { it.grams > 0 }
                    .sortedWith(compareBy<ShoppingNeed> {
                        quotes.lines.firstOrNull { line ->
                            line.ingredientId == it.ingredient.id
                        }?.storeName ?: "\uFFFF"
                    }.thenBy { ShoppingDisplayNames.forIngredient(it.ingredient.id) })
                    .forEach { need ->
                    key(need.ingredient.id) {
                    HorizontalDivider()
                    val line = quotes.lines.firstOrNull { it.ingredientId == need.ingredient.id }
                    Text(ShoppingDisplayNames.forIngredient(need.ingredient.id),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.testTag(
                            "home-shopping-ingredient-${need.ingredient.id}"))
                    expiredPantryGrams[need.ingredient.id]?.takeIf { it > 0 }?.let {
                        Text("Дома: $it г, срок годности истёк — в запас не засчитано.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag(
                                "home-expired-stock-warning-${need.ingredient.id}"))
                    }
                    line?.storeName?.let { assignedStore ->
                        Text("Магазин: $assignedStore", style = MaterialTheme.typography.bodySmall)
                    }
                    // A public 10-egg carton or 900mL bottle has a price,
                    // but never inherits a fictitious recipe-gram equivalence.
                    val unitQuote = autoQuote?.lines?.firstOrNull {
                        // A physical pack's observed unit price is
                        // independent of how many recipe grams are needed.
                        it.ingredientId == need.ingredient.id
                    }
                    val useMagnitObservation = shop == "Магнит"
                    val physicalPack = unitQuote?.observedPack
                        ?.takeIf { useMagnitObservation }
                    val physicalPackPrice = unitQuote?.observedPackPriceKopeks
                        ?.takeIf { useMagnitObservation }
                    val modeledPurchase = unitQuote?.modeledPurchaseConversion
                        ?.takeIf { useMagnitObservation }
                    val manualModeledPurchase = manualModeledEstimates[need.ingredient.id]
                    val pricedLine = line?.costKopeks
                    val retailerProductName = when {
                        line?.priceSource == BasketPriceSource.RETAILER_OBSERVATION ->
                            line.productName?.takeIf { it.isNotBlank() }
                                ?: unitQuote?.skuName?.takeIf {
                                    line.storeName == "Магнит"
                                }
                        line?.costKopeks == null && physicalPackPrice != null ->
                            unitQuote?.skuName
                        else -> null
                    }
                    retailerProductName?.let { productName ->
                        Text("Товар каталога: $productName",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag(
                                "home-retailer-product-name-${need.ingredient.id}"))
                    }
                    if (line?.priceSource == BasketPriceSource.RETAILER_OBSERVATION &&
                        retailerOffers.firstOrNull { offer ->
                            offer.productUrl == line.productUrl &&
                                offer.storeName == line.storeName
                        }?.availability == ListingAvailability.UNKNOWN) {
                        Text("Цена каталога; наличие в магазине неизвестно.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag(
                                "home-retailer-unknown-stock-${need.ingredient.id}"))
                    }
                    val verifiedPackGrams = line?.chosenPackGrams
                    val verifiedPackCount = line?.packages
                    if (pricedLine != null && verifiedPackGrams != null &&
                        verifiedPackCount != null && verifiedPackCount > 0) {
                        // Shopping-first: real retailer pack count is primary.
                        if (line?.priceSource == BasketPriceSource.USER_ENTERED) {
                            val priceDate = storedManualUpdatedAt[need.ingredient.id]?.let {
                                java.time.Instant.ofEpochMilli(it)
                                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString()
                            }
                            val manualPackageQuantity = manualPackageQuantityText(
                                need.ingredient.id, verifiedPackCount, verifiedPackGrams
                            )
                            Text("Оценка по вашей цене: $manualPackageQuantity · ~" +
                                "${ManualBasketPrices.formatKopeks(pricedLine)} ₽",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.testTag("home-manual-quote-${need.ingredient.id}"))
                            val remainderLabel = if (need.ingredient.id == "chickpeas")
                                "Остаток слитого нута после недели"
                            else "Остаток после недели"
                            Text("Введённые фасовка и цена не подтверждены магазином. " +
                                "Обновлено: ${priceDate ?: "дата неизвестна"}. " +
                                "$remainderLabel: ~${line.remainderGrams ?: 0} г.",
                                style = MaterialTheme.typography.bodySmall)
                        } else {
                            val isMeasuredSaleQuantum = retailerOffers.any { offer ->
                                offer.productUrl == line?.productUrl &&
                                    offer.massEvidence == RetailerOfferMassEvidence.FIRST_PARTY_PRODUCT_DETAILS
                            }
                            val quantityLabel = if (isMeasuredSaleQuantum)
                                "$verifiedPackCount × $verifiedPackGrams г"
                            else "$verifiedPackCount уп. по $verifiedPackGrams г"
                            Text("$quantityLabel · ~${ManualBasketPrices.formatKopeks(pricedLine)} ₽",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.testTag("home-retailer-quantity-${need.ingredient.id}"))
                            line?.remainderGrams?.takeIf { it > 0 }?.let { remainder ->
                                Text("После недели останется примерно $remainder г.",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else if (manualModeledPurchase != null) {
                        val manualPack = requireNotNull(selectedStoreManualApproximateInputs[
                            need.ingredient.id
                        ]).pack
                        val quantity = approximatePurchaseQuantityText(
                            manualModeledPurchase, manualPack)
                        val modeledCost = approximatePurchaseCostText(manualModeledPurchase)
                        Text("$quantity · ориентир по вашей цене" +
                            (modeledCost?.let { " ~${it} ₽" } ?: ""),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.testTag(
                                "home-manual-approx-quote-${need.ingredient.id}"))
                        Text("Расчётное количество приблизительное. Использована " +
                            "ваша цена этой упаковки; сумма не подтверждена магазином " +
                            "и не доказывает соответствие бюджета.",
                            style = MaterialTheme.typography.bodySmall)
                    } else if (modeledPurchase != null && physicalPack != null) {
                        val quantity = approximatePurchaseQuantityText(
                            modeledPurchase, physicalPack)
                        val modeledCost = approximatePurchaseCostText(modeledPurchase)
                        Text(quantity + (modeledCost?.let { " · ориентир ~${it} ₽" } ?: ""),
                            style = MaterialTheme.typography.titleMedium)
                        Text("Ориентировочно; фактическое количество может отличаться. " +
                            modeledPurchase.userCaveat,
                            style = MaterialTheme.typography.bodySmall)
                    } else if (physicalPack != null && physicalPackPrice != null) {
                        val (quantity, type) = when (physicalPack.unit) {
                            PurchaseUnit.PIECE -> "${physicalPack.quantity} шт." to "коробку"
                            PurchaseUnit.MILLILITRE -> "${physicalPack.quantity} мл" to "бутылку"
                            PurchaseUnit.GRAM -> "${physicalPack.quantity} г" to "упаковку"
                            PurchaseUnit.UNPEELED_GRAM ->
                                "${physicalPack.quantity} г с кожурой" to "упаковку"
                            PurchaseUnit.NET_WITH_LIQUID_GRAM ->
                                "${physicalPack.quantity} г с заливкой" to "банку"
                        }
                        Text("$quantity · ~" +
                            "${ManualBasketPrices.formatKopeks(physicalPackPrice)} ₽ " +
                            "за $type", style = MaterialTheme.typography.titleMedium)
                        Text("Количество для рецептов неизвестно без проверки массы.",
                            style = MaterialTheme.typography.bodySmall)
                    } else {
                        // Reference ingredient packGrams is NOT a verified SKU.
                        // Never portray its derived packsToBuy as actual purchases.
                        // Even offline without retailer prices, the weekly
                        // shopping list itself stays actionable. No invented
                        // retailer pack count or 0-ruble product is displayed.
                        Text("Купить ${need.grams} г",
                            style = MaterialTheme.typography.titleMedium)
                        Text("Фасовка уточняется · Цена магазина неизвестна",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag(
                                "home-unknown-quote-${need.ingredient.id}"))
                    }
                    val retailerPricedLine = line?.takeIf {
                        it.priceSource == BasketPriceSource.RETAILER_OBSERVATION
                    }
                    val retailerObservedAt = retailerPricedLine?.observedAtEpochMs
                        ?: if (pricedLine == null && physicalPackPrice != null)
                            unitQuote?.observedAtEpochMs else null
                    if (retailerPricedLine != null ||
                        (manualModeledPurchase == null && pricedLine == null &&
                            physicalPackPrice != null)) {
                        val priceStore = retailerPricedLine?.storeName
                            ?: if (retailerPricedLine != null) shop else "Магнит"
                        Text(retailerPriceObservationLabel(priceStore,
                            retailerObservedAt, pricingNow),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag(
                                "home-retailer-price-freshness-${need.ingredient.id}"))
                    }
                    if (pricedLine != null && verifiedPackGrams != null &&
                        verifiedPackCount != null && verifiedPackCount > 0) {
                        Text("По рецептам: ${need.grams} г",
                            style = MaterialTheme.typography.bodySmall)
                    }
                    val packagePurchaseGrams = if (verifiedPackGrams != null &&
                        verifiedPackCount != null) {
                        (verifiedPackGrams.toLong() * verifiedPackCount)
                            .takeIf { it in 1L..500_000L }?.toString().orEmpty()
                    } else ""
                    TextButton(
                        onClick = {
                            purchaseDialogIngredientId = need.ingredient.id
                            purchaseAmountText = packagePurchaseGrams
                            purchaseConfirmationId = java.util.UUID.randomUUID()
                                .toString().replace("-", "")
                            purchaseError = null
                            purchaseSavedMessage = null
                        },
                        modifier = Modifier.testTag(
                            "home-confirm-purchase-${need.ingredient.id}")
                    ) { Text("Я купил(а) — добавить в запасы") }
                    if (shop == "ВкусВилл") {
                        val references = publicSearchResult?.candidates
                            ?.get(need.ingredient.id).orEmpty()
                        if (references.isNotEmpty()) {
                            Text("Товары из каталога (цена за кг — справочная):",
                                style = MaterialTheme.typography.bodySmall)
                            references.take(2).forEach { reference ->
                                val unitPrice = reference.pricePerKgKopeks?.let {
                                    "${ManualBasketPrices.formatKopeks(it)} ₽/кг"
                                } ?: "цена за кг неизвестна"
                                val packageText = reference.packageGrams?.let { "$it г" }
                                    ?: "фасовка неизвестна"
                                Text("• ${reference.title} · $unitPrice · $packageText",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    val ingredientId = need.ingredient.id
                    val supportedUnitPack =
                        ManualApproximateBasketPrices.supportedPack(ingredientId)
                    if (ingredientId in manualMassUnsupportedIngredients &&
                        supportedUnitPack == null) {
                        Text("Для этого продукта масса рецепта не сопоставляется " +
                            "с упаковкой без отдельного пересчёта штук, объёма, кожуры " +
                            "или жидкости. Надёжный ориентир для этой фасовки " +
                            "пока недоступен.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("home-manual-price-unit-gap-$ingredientId"))
                    } else {
                        val storedPrice = storedManualPrices[ingredientId]
                        val storedPackGrams = storedManualPackGrams[ingredientId]
                        val storedUnitPack = storedManualPackUnits[ingredientId]
                        val storedAt = storedManualUpdatedAt[ingredientId]
                        val hasMatchingStoredPack = if (supportedUnitPack != null) {
                            storedUnitPack == supportedUnitPack
                        } else {
                            storedPackGrams != null
                        }
                        val storedPriceFresh = storedAt != null && storedAt <= pricingNow &&
                            pricingNow - storedAt <= MANUAL_PRICE_MAX_AGE_MS &&
                            hasMatchingStoredPack
                        val editorExpanded = expandedManualPriceIngredientId == ingredientId
                        TextButton(
                            onClick = {
                                expandedManualPriceIngredientId = if (editorExpanded) null
                                    else ingredientId
                            },
                            modifier = Modifier.testTag("home-toggle-manual-price-$ingredientId")
                        ) {
                            Text(if (editorExpanded) "Скрыть ввод цены"
                                else if (storedPriceFresh) "Изменить мою цену"
                                else "Указать цену упаковки")
                        }
                        if (editorExpanded) {
                            var manualPriceText by remember(
                                ingredientId, storedPrice, storedPackGrams, storedUnitPack
                            ) {
                                mutableStateOf(storedPrice?.let(ManualBasketPrices::formatKopeks).orEmpty())
                            }
                            var manualPackText by remember(ingredientId, storedPackGrams) {
                                mutableStateOf(storedPackGrams?.toString().orEmpty())
                            }
                            val manualPriceLabel = when (supportedUnitPack?.unit) {
                                PurchaseUnit.PIECE -> "Цена коробки 10 яиц C1, ₽"
                                PurchaseUnit.MILLILITRE -> "Цена бутылки 900 мл, ₽"
                                PurchaseUnit.UNPEELED_GRAM ->
                                    "Цена за 1 кг бананов с кожурой, ₽"
                                else -> if (ingredientId == "chickpeas")
                                    "Цена банки с нутом, ₽"
                                else "Ваша цена за упаковку, ₽"
                            }
                            OutlinedTextField(
                                value = manualPriceText,
                                onValueChange = { manualPriceText = it },
                                label = { Text(manualPriceLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth()
                                    .testTag("home-manual-price-$ingredientId")
                            )
                            if (supportedUnitPack == null) {
                                OutlinedTextField(
                                    value = manualPackText,
                                    onValueChange = { manualPackText = it.filter(Char::isDigit).take(5) },
                                    label = { Text(if (ingredientId == "chickpeas")
                                        "Слитая масса нута по этикетке, г"
                                    else "Вес упаковки по этикетке, г") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                        .testTag("home-manual-pack-$ingredientId")
                                )
                            } else {
                                Text(if (ingredientId == "chickpeas")
                                    "Введите цену банки и слитую массу нута с этикетки. " +
                                        "Масса банки вместе с жидкостью не подходит; " +
                                        "расчёт остаётся вашей оценкой."
                                else "Введите цену только для этой фасовки. " +
                                    "Количество и итог останутся ориентировочными.",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                            manualPriceError?.let { message ->
                                Text(message, color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.testTag("home-manual-price-error"))
                            }
                            val typedKopeks = ManualBasketPrices.fromRubles(manualPriceText)
                            val typedPackGrams = manualPackText.toIntOrNull()
                                ?.takeIf { it in 1..50_000 }
                            val enteredPackMatches = supportedUnitPack != null ||
                                typedPackGrams != null
                            val packChanged = if (supportedUnitPack != null) {
                                storedUnitPack != supportedUnitPack
                            } else {
                                typedPackGrams != storedPackGrams
                            }
                            if (storedPrice != null && !hasMatchingStoredPack) {
                                Text("Старая цена без подходящей фасовки не участвует в расчёте.",
                                    style = MaterialTheme.typography.bodySmall)
                            } else if (storedPrice != null && !storedPriceFresh) {
                                Text("Цена не имеет свежего подтверждения или фасовка не указана — " +
                                    "обновите её перед расчётом.",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                            Button(
                                enabled = typedKopeks != null && enteredPackMatches &&
                                    manualPriceSavingIngredientId != ingredientId &&
                                    (typedKopeks != storedPrice || packChanged ||
                                        !storedPriceFresh),
                                onClick = {
                                    if (typedKopeks != null && enteredPackMatches) {
                                        manualPriceSavingIngredientId = ingredientId
                                        manualPriceError = null
                                        manualPriceSavedMessage = null
                                        val onSaved: (Boolean) -> Unit = { saved ->
                                            if (manualPriceSavingIngredientId == ingredientId) {
                                                manualPriceSavingIngredientId = null
                                            }
                                            if (saved) {
                                                expandedManualPriceIngredientId = null
                                                manualPriceSavedMessage =
                                                    "Сохранили вашу цену и фасовку для " +
                                                        ShoppingDisplayNames.forIngredient(ingredientId)
                                            } else {
                                                manualPriceError = "Не удалось сохранить цену и " +
                                                    "фасовку. Проверьте данные и повторите."
                                            }
                                        }
                                        if (supportedUnitPack != null) {
                                            onSaveManualApproximatePrice(
                                                profile.city, shop, ingredientId,
                                                typedKopeks, supportedUnitPack, onSaved
                                            )
                                        } else if (typedPackGrams != null) {
                                            onSaveManualPrice(profile.city, shop, ingredientId,
                                                typedKopeks, typedPackGrams, onSaved)
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("home-save-manual-price-$ingredientId")
                            ) { Text(if (manualPriceSavingIngredientId == ingredientId)
                                "Сохраняем…" else "Сохранить мою цену и фасовку") }
                            Text("Оценка учитывается 30 дней после сохранения. " +
                                if (supportedUnitPack != null)
                                    "Сверьте цену и точное количество упаковки."
                                else if (ingredientId == "chickpeas")
                                    "Проверьте слитую массу на упаковке."
                                else "Сверьте цену и вес по этикетке.",
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    }
                }
                if (quotes.budgetEstimate != true) {
                    val fallback = LimitedBudgetFoodPlanner.choose(profile,shop,
                        retailerOffers,usableManualPrices,pricingNow,
                        plan.calorieTargetEstimate, plannedNeeds = plan.shopping,
                        manualPackGramsByIngredient = usableManualPackGrams)
                    if (fallback.status == LimitedFoodStatus.PARTIAL_AFFORDABLE_FOOD) {
                        HorizontalDivider()
                        Text("Что можно купить в пределах бюджета",
                            style = MaterialTheme.typography.titleMedium)
                        fallback.lines.forEach { item ->
                            Text("• ${item.productName}: ${item.packages} уп. · " +
                                "${ManualBasketPrices.formatKopeks(item.totalKopeks)} ₽")
                        }
                        fallback.remainingWeekEnergyGapKcal?.let { gap ->
                            val energyStatus = if (gap > 0) {
                                "По одной только энергии до расчётного ориентира на неделю " +
                                    "не хватает ~${gap.roundToInt()} ккал (оценка по сырьевым данным). " +
                                    "Белки, жиры, витамины и минералы также требуют оценки."
                            } else {
                                "Энергетический ориентир на неделю достигнут только по " +
                                    "сырьевым калориям; белки, жиры, витамины и минералы не подтверждены."
                            }
                            Text(energyStatus,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.testTag("home-limited-budget-energy-gap"))
                        }
                        LimitedFoodCoverageSummary(fallback)
                        Text("Это частичный набор продуктов, не полноценный рацион на 7 дней.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall)
                    } else if (quotes.missingLines > 0) {
                        Text("Пока нет достаточных актуальных цен, чтобы показать " +
                            "достоверную доступную корзину даже на небольшой бюджет.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("Цены каталога ориентировочные, ваши оценки введены вручную; " +
                    "чек и наличие могут отличаться. " +
                    "При пищевых ограничениях проверяйте состав упаковок.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }

    purchaseDialogIngredientId?.let { ingredientId ->
        val grams = purchaseAmountText.toIntOrNull()?.takeIf { it in 1..500_000 }
        AlertDialog(
            onDismissRequest = {
                if (!purchaseSaving) purchaseDialogIngredientId = null
            },
            title = { Text("Добавить купленный продукт в запасы?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ShoppingDisplayNames.forIngredient(ingredientId))
                    OutlinedTextField(
                        value = purchaseAmountText,
                        onValueChange = { input ->
                            if (input.length <= 6 && input.all { it in '0'..'9' })
                                purchaseAmountText = input
                        },
                        label = { Text("Фактически куплено, г") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("home-purchase-grams")
                    )
                    Text("Сверьте массу с упаковкой. Если фасовка неизвестна, введите " +
                        "фактически купленное количество; приложение не угадывает её.",
                        style = MaterialTheme.typography.bodySmall)
                    purchaseError?.let { message ->
                        Text(message, color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("home-purchase-error"))
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = grams != null && !purchaseSaving,
                    modifier = Modifier.testTag("home-purchase-confirm"),
                    onClick = {
                        val quantity = grams ?: return@Button
                        purchaseSaving = true
                        onAddConfirmedPurchaseToPantry(
                            purchaseConfirmationId, ingredientId, quantity
                        ) { saved ->
                            purchaseSaving = false
                            if (saved) {
                                purchaseDialogIngredientId = null
                                purchaseError = null
                                purchaseSavedMessage =
                                    "Добавили ${ShoppingDisplayNames.forIngredient(ingredientId)} " +
                                    "в домашние запасы"
                            } else {
                                purchaseError = "Не удалось сохранить покупку в запасах. " +
                                    "Проверьте количество и повторите."
                            }
                        }
                    }
                ) { Text(if (purchaseSaving) "Сохраняем…" else "Подтвердить покупку") }
            },
            dismissButton = {
                TextButton(
                    enabled = !purchaseSaving,
                    onClick = { purchaseDialogIngredientId = null }
                ) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun HomePantryStockSection(
    pantryItems: List<PantryEntry>,
    onSavePantryLotItem: (String, String?, Int, String?, (Boolean) -> Unit) -> Unit,
    onRemovePantryLotItem: (String, String?, (Boolean) -> Unit) -> Unit
) {
    var showIngredientPicker by remember { mutableStateOf(false) }
    var editingIngredientId by remember { mutableStateOf<String?>(null) }
    var editingLotId by remember { mutableStateOf<String?>(null) }
    var saveError by remember(editingIngredientId, editingLotId) { mutableStateOf<String?>(null) }
    val editingEntry = pantryItems.firstOrNull {
        it.ingredientId == editingIngredientId && it.lotId == editingLotId
    }
    var amountText by remember(editingIngredientId, editingLotId, pantryItems) {
        mutableStateOf(editingEntry?.grams?.toString().orEmpty())
    }
    var bestBeforeText by remember(editingIngredientId, editingLotId, pantryItems) {
        mutableStateOf(editingEntry?.bestBeforeIsoDate.orEmpty())
    }
    val amount = amountText.toIntOrNull()
    val canSaveAmount = amount != null && amount in 0..500_000 &&
        (amount > 0 || editingEntry != null) &&
        (bestBeforeText.isBlank() || PantryInventory.parseDate(bestBeforeText) != null)

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HorizontalDivider()
        Text("Домашние запасы", style = MaterialTheme.typography.titleMedium)
        Text("Укажите остаток и срок годности, если он известен. Просроченное не " +
            "уменьшает покупки; меню само по себе не списывает запас.",
            style = MaterialTheme.typography.bodySmall)
        pantryItems.filter { it.grams > 0 }
            .sortedWith(compareBy<PantryEntry> { it.ingredientId }
                .thenBy { it.bestBeforeIsoDate.orEmpty() }.thenBy { it.lotId.orEmpty() })
            .forEach { entry ->
            val id = entry.ingredientId
            val grams = entry.grams
            val lotCount = pantryItems.count { it.ingredientId == id }
            val lotSuffix = if (lotCount == 1) "" else
                "-lot-${entry.lotId ?: entry.bestBeforeIsoDate ?: grams}"
            val expiryText = entry.bestBeforeIsoDate?.let { date ->
                val expired = PantryInventory.parseDate(date)
                    ?.isBefore(java.time.LocalDate.now()) == true
                if (expired) " · просрочено $date" else " · годен до $date"
            } ?: if (entry.lotId != null) " · срок годности не указан" else ""
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${ShoppingDisplayNames.forIngredient(id)} · ${grams} г$expiryText",
                    modifier = Modifier.weight(1f).testTag("home-pantry-line-$id$lotSuffix"))
                TextButton(onClick = {
                    editingIngredientId = id
                    editingLotId = entry.lotId
                    amountText = grams.toString()
                    bestBeforeText = entry.bestBeforeIsoDate.orEmpty()
                }) { Text("Изменить") }
                TextButton(onClick = {
                    saveError = null
                    onRemovePantryLotItem(id, entry.lotId) { saved ->
                        if (!saved)
                            saveError = "Не удалось сохранить запас. Проверьте данные и повторите."
                    }
                }) {
                    Text("Убрать")
                }
            }
        }
        OutlinedButton(
            onClick = { showIngredientPicker = true },
            modifier = Modifier.fillMaxWidth().testTag("home-pantry-add")
        ) { Text("Добавить продукт") }
        if (editingIngredientId == null) {
            saveError?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("home-pantry-save-error"))
            }
        }
    }

    if (showIngredientPicker) {
        AlertDialog(
            onDismissRequest = { showIngredientPicker = false },
            title = { Text("Какой продукт есть дома?") },
            text = {
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    OfflineRecipes.ingredients.keys.sortedBy {
                        ShoppingDisplayNames.forIngredient(it)
                    }.forEach { id ->
                        TextButton(
                            onClick = {
                                editingIngredientId = id
                                val manualEntry = pantryItems.firstOrNull {
                                    it.ingredientId == id && it.lotId == null
                                }
                                editingLotId = manualEntry?.lotId
                                amountText = manualEntry?.grams?.takeIf { it > 0 }?.toString().orEmpty()
                                bestBeforeText = manualEntry?.bestBeforeIsoDate.orEmpty()
                                showIngredientPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                                .testTag("pantry-choice-$id")
                        ) {
                            Text(ShoppingDisplayNames.forIngredient(id))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showIngredientPicker = false }) { Text("Закрыть") }
            }
        )
    }

    editingIngredientId?.let { id ->
        AlertDialog(
            onDismissRequest = { editingIngredientId = null },
            title = { Text(ShoppingDisplayNames.forIngredient(id)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            if (input.length <= 6 && input.all { it in '0'..'9' })
                                amountText = input
                        },
                        label = { Text("Остаток, г") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("home-pantry-amount")
                    )
                    Text("Введите массу пригодного к использованию продукта. " +
                        "Допустимо от 0 до 500 000 г.",
                        style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = bestBeforeText,
                        onValueChange = { input ->
                            if (input.length <= 10 && input.all { it.isDigit() || it == '-' })
                                bestBeforeText = input
                        },
                        label = { Text("Годен до (ГГГГ-ММ-ДД), если известно") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                        supportingText = {
                            if (bestBeforeText.isNotBlank() &&
                                PantryInventory.parseDate(bestBeforeText) == null)
                                Text("Укажите действительную дату в формате ГГГГ-ММ-ДД")
                        },
                        modifier = Modifier.fillMaxWidth().testTag("home-pantry-expiry")
                    )
                    if (amountText.isNotEmpty() && amount == null)
                        Text("Укажите целое число в граммах.",
                            color = MaterialTheme.colorScheme.error)
                    saveError?.let { message ->
                        Text(message, color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("home-pantry-save-error"))
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = canSaveAmount,
                    onClick = {
                        val grams = amount ?: return@Button
                        saveError = null
                        onSavePantryLotItem(id, editingLotId, grams,
                            bestBeforeText.ifBlank { null }) { saved ->
                            if (saved) editingIngredientId = null
                            else saveError = "Не удалось сохранить запас. Проверьте данные и повторите."
                        }
                    },
                    modifier = Modifier.testTag("home-pantry-save")
                ) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { editingIngredientId = null }) { Text("Отмена") }
            }
        )
    }
}

private fun retailerPriceObservationLabel(
    storeName: String,
    observedAtEpochMs: Long?,
    nowEpochMs: Long
): String {
    val ageMs = observedAtEpochMs?.takeIf { it <= nowEpochMs }?.let { observedAt ->
        runCatching { Math.subtractExact(nowEpochMs, observedAt) }.getOrNull()
    }?.takeIf { it >= 0L }
    val age = ageMs?.let {
        when {
            it < 60_000L -> "менее минуты"
            it < 3_600_000L -> "${(it / 60_000L).coerceAtLeast(1L)} мин."
            it < 86_400_000L -> "${(it / 3_600_000L).coerceAtLeast(1L)} ч"
            else -> "${(it / 86_400_000L).coerceAtLeast(1L)} дн."
        }
    }
    return if (age == null) {
        "Время наблюдения цены в каталоге «$storeName» неизвестно; наличие и цена на кассе не подтверждены."
    } else {
        "Публичная цена в каталоге «$storeName» наблюдалась $age назад; наличие и цена на кассе не подтверждены."
    }
}
