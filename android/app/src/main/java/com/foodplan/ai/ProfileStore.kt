package com.foodplan.ai

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.TasteRating
import com.foodplan.domain.TasteSurvey
import com.foodplan.domain.OfflineRecipes
import com.foodplan.domain.RetailerOffer
import com.foodplan.domain.SavedWeekSelection
import com.foodplan.domain.ListingAvailability
import com.foodplan.domain.RetailerProductMatcher
import com.foodplan.domain.RetailerOfferMassEvidence
import com.foodplan.domain.CatalogValueParser
import com.foodplan.domain.FoodPortrait
import com.foodplan.domain.FoodPreferences
import com.foodplan.domain.StrictFoodRestrictions
import com.foodplan.domain.NutritionTargets
import com.foodplan.domain.CookingSkill
import com.foodplan.domain.MealRoutinePreferences
import com.foodplan.domain.MealRepetitionPreference
import com.foodplan.domain.NoveltyPreference
import com.foodplan.domain.PantryEntry
import com.foodplan.domain.PantryInventory
import com.foodplan.domain.PantryConsumptionResult
import com.foodplan.domain.PurchasePack
import com.foodplan.domain.PurchaseUnit
import com.foodplan.domain.ManualApproximateBasketPrices
import com.foodplan.domain.FeedbackReason
import com.foodplan.domain.RecipeFeedback
import org.json.JSONObject
import org.json.JSONArray
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

internal val Context.profileDataStore by preferencesDataStore(name = "foodplan_profile")

data class ProfileSnapshot(
    val profile: FoodProfile,
    val previouslySaved: Boolean,
    val tasteVotes: Map<String, TasteRating>,
    val manualPrices: Map<String, Long>,
    /** Explicit user-confirmed package quantities, keyed city|store|ingredient. */
    val manualPricePackGrams: Map<String, Int> = emptyMap(),
    /** Source-backed physical pack units for approximate user-entered prices. */
    val manualPricePackUnits: Map<String, PurchasePack> = emptyMap(),
    /** Epoch time of the last user confirmation, keyed like manualPrices. */
    val manualPriceUpdatedAtEpochMs: Map<String, Long> = emptyMap(),
    val pantryGrams: Map<String, Int>,
    /** Includes expired entries so users can correct or remove them. */
    val pantryItems: List<PantryEntry> = emptyList(),
    val retailerOffers: List<RetailerOffer>,
    val savedWeekSelection: SavedWeekSelection? = null,
    /** User's explicitly starred recipes, durable across app restarts. */
    val favoriteRecipeIds: Set<String> = emptySet(),
    /** Cooking confirmations are tied to a saved week and prevent duplicate stock deductions. */
    val preparedMealKeys: Set<String> = emptySet(),
    /** Explicit replacement reasons, persisted separately from strict food restrictions. */
    val recipeFeedback: List<RecipeFeedback> = emptyList(),
    /** User-selected public Lenta branch, separate from a home address. */
    val selectedLentaStore: SelectedLentaStore? = null
)

data class MealCookingConfirmation(
    val pantry: PantryConsumptionResult,
    val alreadyConfirmed: Boolean
)

/** Small on-device profile is stored transactionally. Recipe/price history will use Room. */
class ProfileStore(
    context: Context,
    private val dataStore: DataStore<Preferences> = context.profileDataStore
) {
    private object Key {
        val saved = booleanPreferencesKey("saved")
        val tasteVotes = stringSetPreferencesKey("taste_votes")
        val manualPrices = stringSetPreferencesKey("manual_prices")
        val manualPricePackGrams = stringSetPreferencesKey("manual_price_pack_grams_v1")
        val manualPricePackUnits = stringSetPreferencesKey("manual_price_pack_units_v1")
        val manualPriceUpdatedAt = stringSetPreferencesKey("manual_price_updated_at_v1")
        val pantryInventory = stringSetPreferencesKey("pantry_inventory_v1")
        val confirmedPantryPurchases = stringSetPreferencesKey("confirmed_pantry_purchases_v1")
        /** Read-only migration source for the former ingredient|grams format. */
        val pantryGrams = stringSetPreferencesKey("pantry_grams")
        val retailerOffers = stringSetPreferencesKey("retailer_offers")
        val selectedLentaStore = stringPreferencesKey("selected_lenta_store_v1")
        val savedWeekSelection = stringPreferencesKey("saved_week_selection_v1")
        val favoriteRecipeIds = stringSetPreferencesKey("favorite_recipe_ids_v1")
        val preparedMealKeys = stringSetPreferencesKey("prepared_meal_keys_v1")
        val recipeFeedback = stringSetPreferencesKey("recipe_feedback_v1")
        val foodPortrait = stringPreferencesKey("food_portrait_v1")
        val sex = stringPreferencesKey("sex")
        val age = stringPreferencesKey("age")
        val height = stringPreferencesKey("height")
        val weight = stringPreferencesKey("weight")
        val activity = stringPreferencesKey("activity")
        val goal = stringPreferencesKey("goal")
        val city = stringPreferencesKey("city")
        val budget = stringPreferencesKey("budget")
        val stores = stringSetPreferencesKey("stores")
        val maxStoreVisits = intPreferencesKey("max_store_visits_v1")
        val diet = stringPreferencesKey("diet")
        val allergens = stringPreferencesKey("allergens")
        val disliked = stringPreferencesKey("disliked")
        val household = stringPreferencesKey("household")
        val meals = stringPreferencesKey("meals")
        val cooking = stringPreferencesKey("cooking")
        val cookingEffort = stringPreferencesKey("cookingEffort")
        val appliances = stringSetPreferencesKey("appliances")
        val refrigeratorAvailable = booleanPreferencesKey("refrigerator_available_v1")
        val freezerAvailable = booleanPreferencesKey("freezer_available_v1")
    }
    val snapshot: Flow<ProfileSnapshot> = dataStore.data.map { pref ->
        val fallback = FoodProfile()
        val decodedPortrait = FoodPortraitCodec.decode(pref[Key.foodPortrait])
        val pantryItems = decodePantryEntries(
            pref[Key.pantryInventory], pref[Key.pantryGrams]
        )
        val usablePantry = PantryInventory.usableGrams(pantryItems, LocalDate.now())
        val favoriteIds = (pref[Key.favoriteRecipeIds] ?: emptySet())
            .filter { id -> OfflineRecipes.recipes.any { it.id == id } }.toSet()
        ProfileSnapshot(
            profile = FoodProfile(
                sex = pref[Key.sex] ?: fallback.sex,
                age = pref[Key.age] ?: fallback.age,
                heightCm = pref[Key.height] ?: fallback.heightCm,
                weightKg = pref[Key.weight] ?: fallback.weightKg,
                activity = pref[Key.activity] ?: fallback.activity,
                goal = pref[Key.goal] ?: fallback.goal,
                city = pref[Key.city] ?: fallback.city,
                budgetRub = pref[Key.budget] ?: fallback.budgetRub,
                stores = pref[Key.stores] ?: fallback.stores,
                maxStoreVisits = (pref[Key.maxStoreVisits] ?: fallback.maxStoreVisits)
                    .coerceIn(1, 12),
                diet = pref[Key.diet] ?: fallback.diet,
                allergens = pref[Key.allergens] ?: fallback.allergens,
                disliked = pref[Key.disliked] ?: fallback.disliked,
                household = pref[Key.household] ?: fallback.household,
                mealsPerDay = pref[Key.meals] ?: fallback.mealsPerDay,
                cookingMinutes = pref[Key.cooking] ?: fallback.cookingMinutes,
                cookingEffort = CookingEffort.fromStorageId(pref[Key.cookingEffort]),
                appliances = pref[Key.appliances] ?: fallback.appliances,
                refrigeratorAvailable = pref[Key.refrigeratorAvailable]
                    ?: fallback.refrigeratorAvailable,
                freezerAvailable = pref[Key.freezerAvailable] ?: fallback.freezerAvailable,
                foodPortrait = decodedPortrait
            ),
            previouslySaved = pref[Key.saved] ?: false,
            tasteVotes = (pref[Key.tasteVotes] ?: emptySet()).mapNotNull { item ->
                val id = item.substringBefore(':')
                val rating = TasteRating.entries.firstOrNull { it.name == item.substringAfter(':', "") }
                // Preserve known v1 votes in storage and snapshots so a previously
                // saved week's fingerprint survives the catalog upgrade.
                // TasteSurvey.tasteWeights filters them out of current ranking.
                if (TasteSurvey.recognizesStoredId(id) && rating != null) id to rating else null
            }.toMap(),
            manualPrices = (pref[Key.manualPrices] ?: emptySet()).mapNotNull { item ->
                val pieces = item.split('|')
                if (pieces.size != 4) null else {
                    val cents = pieces[3].toLongOrNull()
                    if (cents == null || cents < 0) null else
                        (pieces[0] + "|" + pieces[1] + "|" + pieces[2]) to cents
                }
            }.toMap(),
            manualPricePackGrams = (pref[Key.manualPricePackGrams] ?: emptySet())
                .mapNotNull { item ->
                    val pieces = item.split('|')
                    val grams = pieces.getOrNull(3)?.toIntOrNull()
                    if (pieces.size != 4 || grams == null || grams !in 1..50_000) null else
                        (pieces.take(3).joinToString("|")) to grams
                }.toMap(),
            manualPricePackUnits = (pref[Key.manualPricePackUnits] ?: emptySet())
                .mapNotNull { item ->
                    val pieces = item.split('|')
                    val ingredientId = pieces.getOrNull(2)
                    val unit = pieces.getOrNull(3)?.let { storedUnit ->
                        PurchaseUnit.entries.firstOrNull { it.name == storedUnit }
                    }
                    val quantity = pieces.getOrNull(4)?.toIntOrNull()
                    if (pieces.size != 5 || ingredientId == null || unit == null ||
                        quantity == null || quantity !in 1..50_000) {
                        null
                    } else {
                        val pack = PurchasePack(unit, quantity)
                        pack.takeIf {
                            ManualApproximateBasketPrices.supportedPack(ingredientId) == it
                        }?.let { pieces.take(3).joinToString("|") to it }
                    }
                }.toMap(),
            manualPriceUpdatedAtEpochMs = (pref[Key.manualPriceUpdatedAt] ?: emptySet())
                .mapNotNull { item ->
                    val pieces = item.split('|')
                    val at = pieces.getOrNull(3)?.toLongOrNull()
                    if (pieces.size != 4 || at == null || at <= 0) null else
                        pieces.take(3).joinToString("|") to at
                }.toMap(),
            pantryGrams = usablePantry,
            pantryItems = pantryItems,
            savedWeekSelection = SavedWeekSelectionCodec.decode(pref[Key.savedWeekSelection]),
            favoriteRecipeIds = favoriteIds,
            preparedMealKeys = pref[Key.preparedMealKeys] ?: emptySet(),
            recipeFeedback = decodeRecipeFeedback(pref[Key.recipeFeedback]),
            selectedLentaStore = decodeSelectedLentaStore(pref[Key.selectedLentaStore]),
            retailerOffers = (pref[Key.retailerOffers] ?: emptySet()).mapNotNull { raw ->
                try {
                    val item=JSONObject(raw)
                    val offer=RetailerOffer(
                        item.getString("ingredient"),item.getString("store"),
                        item.getString("city"),item.getString("name"),
                        item.getString("url"),item.getInt("grams"),
                        item.getLong("price"),item.getLong("at"),
                        item.optBoolean("addressConfirmed",false),
                        ListingAvailability.entries.firstOrNull {
                            it.name == item.optString("availability") } ?: ListingAvailability.UNKNOWN,
                        item.optDouble("stars",Double.NaN).takeIf { it.isFinite() && it in 0.0..5.0 },
                        item.optInt("reviewCount",-1).takeIf { it >= 0 },
                        // JSONObject.NULL stringifies to the literal "null".
                        // Preserve a genuinely absent branch ID as Kotlin null.
                        item.opt("locationId")?.takeUnless { it == JSONObject.NULL }
                            ?.toString()?.takeIf { it.isNotBlank() },
                        RetailerOfferMassEvidence.entries.firstOrNull {
                            it.name == item.optString("massEvidence")
                        } ?: RetailerOfferMassEvidence.TITLE_AND_CATALOG_PACKAGE,
                        item.optLong("minPacks", -1L).takeIf { it >= 0L },
                        item.optLong("maxPacks", -1L).takeIf { it >= 0L },
                        item.opt("manufacturer")?.takeUnless { it == JSONObject.NULL }
                            ?.toString()?.takeIf { it.isNotBlank() },
                        item.opt("ingredientsText")?.takeUnless { it == JSONObject.NULL }
                            ?.toString()?.takeIf { it.isNotBlank() },
                        item.opt("labelSourceUrl")?.takeUnless { it == JSONObject.NULL }
                            ?.toString()?.takeIf { it.isNotBlank() },
                        item.optBoolean("labelDisclosureComplete", false),
                        item.optBoolean("explicitAllergenReview", false),
                        item.optBoolean("supplierAmbiguous", false)
                    )
                    val allowedProductUrl = when (offer.storeName) {
                        "Магнит" -> Regex(
                            """^https://magnit\.ru/product/[A-Za-z0-9_-]+/?$"""
                        ).matches(offer.productUrl)
                        "ВкусВилл" -> Regex(
                            """^https://vkusvill\.ru/goods/[a-z0-9-]+-[0-9]+/?$"""
                        ).matches(offer.productUrl)
                        "Лента" -> Regex(
                            """^https://lenta\.com/product/[a-z0-9-]+-[0-9]+/?$"""
                        ).matches(offer.productUrl)
                        else -> false
                    }
                    val ingredientMatches = if (offer.storeName == "Лента")
                        RetailerProductMatcher.matchesPriceIngredient(offer.ingredientId, offer.productName)
                    else RetailerProductMatcher.matchesIngredient(offer.ingredientId, offer.productName)
                    val massMatches = when (offer.massEvidence) {
                        RetailerOfferMassEvidence.TITLE_AND_CATALOG_PACKAGE ->
                            CatalogValueParser.packageGrams(offer.productName) == offer.packGrams
                        RetailerOfferMassEvidence.FIRST_PARTY_PRODUCT_DETAILS ->
                            offer.storeName == "Лента" &&
                                CatalogValueParser.packageGrams(offer.productName) == null &&
                                offer.minPurchasablePacks != null &&
                                offer.maxPurchasablePacks != null
                    }
                    val minimumPacks = offer.minPurchasablePacks
                    val maximumPacks = offer.maxPurchasablePacks
                    if (offer.ingredientId in OfflineRecipes.ingredients &&
                        allowedProductUrl &&
                        offer.packGrams in 1..50000 &&
                        offer.priceKopeks>0 &&
                        massMatches && offer.minPurchasablePacks?.let { it > 0L } != false &&
                        offer.maxPurchasablePacks?.let { it > 0L } != false &&
                        (minimumPacks == null || maximumPacks == null ||
                            minimumPacks <= maximumPacks) &&
                        offer.manufacturer?.length?.let { it <= 180 } != false &&
                        offer.ingredientsText?.length?.let { it <= 900 } != false &&
                        (offer.labelSourceUrl == null ||
                            (offer.storeName == "Магнит" &&
                                offer.labelSourceUrl == offer.productUrl)) &&
                        (!offer.labelDisclosureComplete ||
                            (offer.manufacturer != null && offer.ingredientsText != null &&
                                offer.labelSourceUrl == offer.productUrl)) &&
                        !offer.explicitAllergenReview &&
                        ingredientMatches && (offer.storeName != "Лента" ||
                            offer.storeLocationId?.toLongOrNull() ==
                                decodeSelectedLentaStore(pref[Key.selectedLentaStore])?.aliasId)) offer else null
                } catch (_: Exception) { null }
            }
        )
    }
    /** Preferences are optional soft ranking signals, never allergen clearance. */
    suspend fun setRecipeFavorite(recipeId: String, favorite: Boolean) {
        require(OfflineRecipes.recipes.any { it.id == recipeId }) {
            "Unknown recipe cannot be added to favorites"
        }
        dataStore.edit { prefs ->
            val existing = prefs[Key.favoriteRecipeIds] ?: emptySet()
            val updated = if (favorite) existing + recipeId else existing - recipeId
            prefs[Key.favoriteRecipeIds] = updated
        }
    }

    /** Atomic on-device persistence of recipe picks, never live retailer prices. */
    suspend fun saveWeekSelection(selection: SavedWeekSelection) {
        val serialized = SavedWeekSelectionCodec.encode(selection)
        dataStore.edit { preferences ->
            preferences[Key.savedWeekSelection] = serialized
        }
    }

    suspend fun clearWeekSelection() {
        dataStore.edit { preferences ->
            preferences.remove(Key.savedWeekSelection)
            preferences.remove(Key.preparedMealKeys)
        }
    }

    /**
     * Atomically deduct known, unexpired pantry stock and persist the current
     * selected week plus an idempotency key. Plan generation alone never calls
     * this method, and retries cannot subtract the same confirmed meal twice.
     */
    suspend fun confirmMealCooked(
        confirmationKey: String,
        ingredientUsageGrams: Map<String, Int>,
        selection: SavedWeekSelection,
        today: LocalDate = LocalDate.now()
    ): MealCookingConfirmation {
        require(confirmationKey.length in 1..256) { "Invalid cooking confirmation key" }
        val cookedRecipeId = confirmationKey.substringAfterLast('|')
        require(OfflineRecipes.recipes.any { it.id == cookedRecipeId }) {
            "Cooking confirmation must reference a known recipe"
        }
        val serializedSelection = SavedWeekSelectionCodec.encode(selection)
        val now = System.currentTimeMillis()
        var outcome: MealCookingConfirmation? = null
        dataStore.edit { preferences ->
            val confirmed = preferences[Key.preparedMealKeys] ?: emptySet()
            val existing = decodePantryEntries(
                preferences[Key.pantryInventory], preferences[Key.pantryGrams]
            )
            if (confirmationKey in confirmed) {
                outcome = MealCookingConfirmation(
                    PantryConsumptionResult(existing, emptyMap(), emptyMap()),
                    alreadyConfirmed = true
                )
            } else {
                val consumption = PantryInventory.consume(existing, ingredientUsageGrams, today)
                preferences[Key.pantryInventory] = consumption.updatedEntries
                    .map(::encodePantryEntry).toSet()
                preferences.remove(Key.pantryGrams)
                preferences[Key.savedWeekSelection] = serializedSelection
                preferences[Key.preparedMealKeys] = confirmed + confirmationKey
                appendRecipeFeedback(preferences,
                    RecipeFeedback(cookedRecipeId, FeedbackReason.COOKED, now), now)
                outcome = MealCookingConfirmation(consumption, alreadyConfirmed = false)
            }
        }
        return checkNotNull(outcome) { "Cooking transaction returned no outcome" }
    }

    suspend fun saveRetailerOffer(offer: RetailerOffer) {
        require(offer.ingredientId in OfflineRecipes.ingredients)
        require(offer.storeName in setOf("Магнит", "ВкусВилл", "Лента"))
        require(offer.city.isNotBlank())
        val allowedProductUrl = when (offer.storeName) {
            "Магнит" -> Regex("""^https://magnit\.ru/product/[A-Za-z0-9_-]+/?$""")
            "ВкусВилл" -> Regex("""^https://vkusvill\.ru/goods/[a-z0-9-]+-[0-9]+/?$""")
            "Лента" -> Regex("""^https://lenta\.com/product/[a-z0-9-]+-[0-9]+/?$""")
            else -> error("Unsupported retailer")
        }
        require(allowedProductUrl.matches(offer.productUrl))
        require(if (offer.storeName == "Лента")
            RetailerProductMatcher.matchesPriceIngredient(offer.ingredientId, offer.productName)
        else RetailerProductMatcher.matchesIngredient(offer.ingredientId,offer.productName))
        if (offer.storeName == "Лента") require(offer.storeLocationId?.toLongOrNull() != null)
        require(offer.packGrams in 1..50000 && offer.priceKopeks > 0)
        val manufacturer = offer.manufacturer
        val ingredientsText = offer.ingredientsText
        val labelSourceUrl = offer.labelSourceUrl
        require(manufacturer == null || manufacturer.length <= 180)
        require(ingredientsText == null || ingredientsText.length <= 900)
        require(labelSourceUrl == null ||
            (offer.storeName == "Магнит" && labelSourceUrl == offer.productUrl))
        require(!offer.labelDisclosureComplete ||
            (manufacturer != null && ingredientsText != null &&
                labelSourceUrl == offer.productUrl))
        require(!offer.explicitAllergenReview) {
            "Public retailer card text cannot approve physical package allergens"
        }
        require(offer.maxPurchasablePacks?.let { it > 0L } != false)
        require(offer.minPurchasablePacks?.let { it > 0L } != false)
        val minimumPacks = offer.minPurchasablePacks
        val maximumPacks = offer.maxPurchasablePacks
        require(minimumPacks == null || maximumPacks == null || minimumPacks <= maximumPacks)
        require(when (offer.massEvidence) {
            RetailerOfferMassEvidence.TITLE_AND_CATALOG_PACKAGE ->
                CatalogValueParser.packageGrams(offer.productName) == offer.packGrams
            RetailerOfferMassEvidence.FIRST_PARTY_PRODUCT_DETAILS ->
                offer.storeName == "Лента" &&
                    CatalogValueParser.packageGrams(offer.productName) == null &&
                    offer.minPurchasablePacks != null && offer.maxPurchasablePacks != null
        })
        val entry = JSONObject()
            .put("ingredient",offer.ingredientId).put("store",offer.storeName)
            .put("city",offer.city).put("name",offer.productName)
            .put("url",offer.productUrl).put("grams",offer.packGrams)
            .put("price",offer.priceKopeks).put("at",offer.observedAtEpochMs)
            .put("addressConfirmed",offer.addressSelectedByUser)
            .put("availability",offer.availability.name)
            .put("locationId", offer.storeLocationId ?: JSONObject.NULL)
            .put("massEvidence", offer.massEvidence.name)
            .put("minPacks", offer.minPurchasablePacks ?: JSONObject.NULL)
            .put("maxPacks", offer.maxPurchasablePacks ?: JSONObject.NULL)
            .put("manufacturer", offer.manufacturer ?: JSONObject.NULL)
            .put("ingredientsText", offer.ingredientsText ?: JSONObject.NULL)
            .put("labelSourceUrl", offer.labelSourceUrl ?: JSONObject.NULL)
            .put("labelDisclosureComplete", offer.labelDisclosureComplete)
            .put("explicitAllergenReview", offer.explicitAllergenReview)
            .put("supplierAmbiguous", offer.publicCardSupplierAmbiguity)
            .put("stars",offer.ratingStars ?: JSONObject.NULL)
            .put("reviewCount",offer.reviewCount ?: JSONObject.NULL).toString()
        dataStore.edit { prefs ->
            if (offer.storeName == "Лента") {
                require(decodeSelectedLentaStore(prefs[Key.selectedLentaStore])?.aliasId?.toString() ==
                    offer.storeLocationId) { "Lenta quote must match the user's selected store" }
            }
            val kept=(prefs[Key.retailerOffers] ?: emptySet()).filterNot { old ->
                try {
                    val j=JSONObject(old)
                    j.optString("ingredient")==offer.ingredientId &&
                        j.optString("store")==offer.storeName &&
                        j.optString("city")==offer.city &&
                        j.optString("url")==offer.productUrl
                } catch (_: Exception) { false }
            }.toSet()
            prefs[Key.retailerOffers] = kept + entry
        }
    }

    suspend fun saveSelectedLentaStore(selection: SelectedLentaStore?) {
        require(selection == null || (selection.aliasId > 0L && selection.code.length in 1..16 &&
            selection.city.length in 2..100 && selection.address.length in 3..200))
        dataStore.edit { prefs ->
            val previous = decodeSelectedLentaStore(prefs[Key.selectedLentaStore])
            if (previous?.aliasId != selection?.aliasId || previous?.city != selection?.city) {
                prefs[Key.retailerOffers] = (prefs[Key.retailerOffers] ?: emptySet())
                    .filterNot { runCatching { JSONObject(it).optString("store") == "Лента" }.getOrDefault(false) }
                    .toSet()
            }
            if (selection == null) {
                prefs.remove(Key.selectedLentaStore)
            } else {
                prefs[Key.selectedLentaStore] = JSONObject()
                    .put("aliasId", selection.aliasId)
                    .put("code", selection.code)
                    .put("city", selection.city)
                    .put("address", selection.address)
                    .toString()
            }
        }
    }
    suspend fun savePantryGrams(id: String, grams: Int) {
        // This legacy quantity-only API has no expiry input. Keeping a prior
        // expired date here would make a newly edited quantity disappear from
        // usable stock, so only the explicit savePantryItem API preserves dates.
        savePantryItem(id, grams, null)
    }

    /** Save user-declared stock; expiry stays explicit and never inferred. */
    suspend fun savePantryItem(id: String, grams: Int, bestBeforeIsoDate: String?) {
        val entry = PantryEntry(id, grams, bestBeforeIsoDate?.takeIf { it.isNotBlank() })
        require(PantryInventory.isValid(entry))
        dataStore.edit { prefs ->
            val remaining = decodePantryEntries(
                prefs[Key.pantryInventory], prefs[Key.pantryGrams]
            ).filterNot { it.ingredientId == id }
            val updated = if (grams == 0) remaining else remaining + entry
            prefs[Key.pantryInventory] = updated.map(::encodePantryEntry).toSet()
            prefs.remove(Key.pantryGrams)
        }
    }
    /** Edit one identified stock lot without rewriting its sibling lots. */
    suspend fun savePantryLotItem(
        id: String, lotId: String?, grams: Int, bestBeforeIsoDate: String?
    ) {
        val entry = PantryEntry(id, grams, bestBeforeIsoDate?.takeIf { it.isNotBlank() }, lotId)
        require(PantryInventory.isValid(entry))
        dataStore.edit { prefs ->
            val existing = decodePantryEntries(
                prefs[Key.pantryInventory], prefs[Key.pantryGrams]
            )
            require(grams == 0 || existing.any {
                it.ingredientId == id && it.lotId == lotId
            } || lotId == null)
            val remaining = existing.filterNot { it.ingredientId == id && it.lotId == lotId }
            val updated = if (grams == 0) remaining else remaining + entry
            prefs[Key.pantryInventory] = updated.map(::encodePantryEntry).toSet()
            prefs.remove(Key.pantryGrams)
        }
    }

    suspend fun removePantryLotItem(id: String, lotId: String?) {
        require(id in OfflineRecipes.ingredients)
        dataStore.edit { prefs ->
            val remaining = decodePantryEntries(
                prefs[Key.pantryInventory], prefs[Key.pantryGrams]
            ).filterNot { it.ingredientId == id && it.lotId == lotId }
            prefs[Key.pantryInventory] = remaining.map(::encodePantryEntry).toSet()
            prefs.remove(Key.pantryGrams)
        }
    }

    /** Add a package quantity only after explicit user confirmation. */
    suspend fun addConfirmedPurchaseToPantry(
        purchaseId: String,
        ingredientId: String,
        grams: Int
    ): Boolean {
        require(purchaseId.matches(Regex("[A-Za-z0-9_-]{1,128}"))) {
            "Invalid purchase confirmation id"
        }
        require(ingredientId in OfflineRecipes.ingredients && grams in 1..500_000) {
            "Invalid purchased pantry quantity"
        }
        val now = System.currentTimeMillis()
        var added = false
        dataStore.edit { prefs ->
            val confirmedEvents = prefs[Key.confirmedPantryPurchases].orEmpty()
            val previousIds = confirmedEvents.mapNotNull { raw ->
                val parts = raw.split('|')
                if (parts.size == 2 && parts[1].toLongOrNull() != null &&
                    parts[0].matches(Regex("[A-Za-z0-9_-]{1,128}"))) parts[0] else null
            }.toSet()
            if (purchaseId !in previousIds) {
                val entries = decodePantryEntries(
                    prefs[Key.pantryInventory], prefs[Key.pantryGrams]
                )
                val currentUsable = PantryInventory.usableGrams(entries)[ingredientId] ?: 0
                Math.addExact(currentUsable, grams)
                val purchaseLot = PantryEntry(ingredientId, grams, null, purchaseId)
                require(PantryInventory.isValid(purchaseLot))
                prefs[Key.pantryInventory] = (entries + purchaseLot)
                    .map(::encodePantryEntry).toSet()
                prefs.remove(Key.pantryGrams)
                prefs[Key.confirmedPantryPurchases] = (confirmedEvents +
                    "$purchaseId|$now").mapNotNull { raw ->
                    val parts = raw.split('|')
                    val timestamp = parts.getOrNull(1)?.toLongOrNull()
                    if (parts.size == 2 && timestamp != null) timestamp to raw else null
                }.sortedBy { it.first }.takeLast(MAX_CONFIRMED_PANTRY_PURCHASES)
                    .map { it.second }.toSet()
                added = true
            }
        }
        return added
    }

    suspend fun saveManualPrice(city: String, store: String, id: String, kopeks: Long) {
        require(kopeks >= 0)
        require(!city.contains('|') && !store.contains('|') && !id.contains('|'))
        val key = "$city|$store|$id"
        dataStore.edit { prefs ->
            prefs[Key.manualPrices] =
                (prefs[Key.manualPrices] ?: emptySet()).filterNot { it.startsWith("$key|") }
                    .toSet() + "$key|$kopeks"
            // A changed price must not inherit an old user's package-size entry.
            prefs[Key.manualPricePackGrams] =
                (prefs[Key.manualPricePackGrams] ?: emptySet())
                    .filterNot { it.startsWith("$key|") }.toSet()
            prefs[Key.manualPricePackUnits] =
                (prefs[Key.manualPricePackUnits] ?: emptySet())
                    .filterNot { it.startsWith("$key|") }.toSet()
            prefs[Key.manualPriceUpdatedAt] =
                (prefs[Key.manualPriceUpdatedAt] ?: emptySet())
                    .filterNot { it.startsWith("$key|") }.toSet()
        }
    }
    suspend fun saveManualPrice(
        city: String, store: String, id: String, kopeks: Long, packGrams: Int
    ) {
        require(kopeks in 1L..10_000_000L)
        require(packGrams in 1..50_000)
        require(!city.contains('|') && !store.contains('|') && !id.contains('|'))
        val key = "$city|$store|$id"
        val now = System.currentTimeMillis()
        dataStore.edit { prefs ->
            prefs[Key.manualPrices] =
                (prefs[Key.manualPrices] ?: emptySet()).filterNot { it.startsWith("$key|") }
                    .toSet() + "$key|$kopeks"
            prefs[Key.manualPricePackGrams] =
                (prefs[Key.manualPricePackGrams] ?: emptySet())
                    .filterNot { it.startsWith("$key|") }.toSet() + "$key|$packGrams"
            prefs[Key.manualPricePackUnits] =
                (prefs[Key.manualPricePackUnits] ?: emptySet())
                    .filterNot { it.startsWith("$key|") }.toSet()
            prefs[Key.manualPriceUpdatedAt] =
                (prefs[Key.manualPriceUpdatedAt] ?: emptySet())
                    .filterNot { it.startsWith("$key|") }.toSet() + "$key|$now"
        }
    }

    suspend fun saveManualPrice(
        city: String, store: String, id: String, kopeks: Long, pack: PurchasePack
    ) {
        require(kopeks in 1L..10_000_000L)
        require(ManualApproximateBasketPrices.supportedPack(id) == pack) {
            "Unsupported physical pack for an approximate ingredient price"
        }
        require(!city.contains('|') && !store.contains('|') && !id.contains('|'))
        val key = "$city|$store|$id"
        val now = System.currentTimeMillis()
        dataStore.edit { prefs ->
            prefs[Key.manualPrices] =
                (prefs[Key.manualPrices] ?: emptySet()).filterNot { it.startsWith("$key|") }
                    .toSet() + "$key|$kopeks"
            prefs[Key.manualPricePackGrams] =
                (prefs[Key.manualPricePackGrams] ?: emptySet())
                    .filterNot { it.startsWith("$key|") }.toSet()
            prefs[Key.manualPricePackUnits] =
                (prefs[Key.manualPricePackUnits] ?: emptySet())
                    .filterNot { it.startsWith("$key|") }.toSet() +
                    "$key|${pack.unit.name}|${pack.quantity}"
            prefs[Key.manualPriceUpdatedAt] =
                (prefs[Key.manualPriceUpdatedAt] ?: emptySet())
                    .filterNot { it.startsWith("$key|") }.toSet() + "$key|$now"
        }
    }
    suspend fun saveTasteVote(dishId: String, rating: TasteRating) {
        require(TasteSurvey.dishes.any { it.id == dishId }) { "Unknown dish id" }
        dataStore.edit { prefs ->
            val old = prefs[Key.tasteVotes] ?: emptySet()
            prefs[Key.tasteVotes] = old.filterNot { it.startsWith("$dishId:") }.toSet() +
                "$dishId:${rating.name}"
        }
    }

    /** Stores an explicit reason for replacing one recipe. Skipping a meal alone records nothing. */
    suspend fun recordRecipeFeedback(recipeId: String, reason: FeedbackReason) {
        require(OfflineRecipes.recipes.any { it.id == recipeId }) { "Unknown recipe id" }
        val now = System.currentTimeMillis()
        dataStore.edit { prefs ->
            appendRecipeFeedback(prefs, RecipeFeedback(recipeId, reason, now), now)
        }
    }

    private fun appendRecipeFeedback(
        preferences: androidx.datastore.preferences.core.MutablePreferences,
        feedback: RecipeFeedback,
        nowEpochMs: Long
    ) {
        val retained = (preferences[Key.recipeFeedback] ?: emptySet())
            .mapNotNull(::decodeRecipeFeedbackEntry)
            .filter { nowEpochMs - it.createdAtEpochMs <= FEEDBACK_RETENTION_MS }
        val nextTimestamp = retained.asSequence()
            .filter { it.recipeId == feedback.recipeId && it.reason == feedback.reason }
            .maxOfOrNull { it.createdAtEpochMs }
            ?.plus(1L) ?: feedback.createdAtEpochMs
        val uniqueEvent = feedback.copy(
            createdAtEpochMs = maxOf(feedback.createdAtEpochMs, nextTimestamp))
        preferences[Key.recipeFeedback] = (retained + uniqueEvent)
            .sortedBy { it.createdAtEpochMs }
            .takeLast(MAX_RECIPE_FEEDBACK_EVENTS)
            .map(::encodeRecipeFeedbackEntry).toSet()
    }

    private fun decodeRecipeFeedback(rawEntries: Set<String>?): List<RecipeFeedback> =
        rawEntries.orEmpty().mapNotNull(::decodeRecipeFeedbackEntry)
            .filter { System.currentTimeMillis() - it.createdAtEpochMs <= FEEDBACK_RETENTION_MS }
            .sortedByDescending { it.createdAtEpochMs }
            .take(MAX_RECIPE_FEEDBACK_EVENTS)

    private fun decodeRecipeFeedbackEntry(raw: String): RecipeFeedback? {
        val fields = raw.split('|')
        if (fields.size != 3 || OfflineRecipes.recipes.none { it.id == fields[0] }) return null
        val reason = FeedbackReason.entries.firstOrNull { it.name == fields[1] } ?: return null
        val createdAt = fields[2].toLongOrNull()?.takeIf { it > 0 } ?: return null
        return RecipeFeedback(fields[0], reason, createdAt)
    }

    private fun encodeRecipeFeedbackEntry(feedback: RecipeFeedback): String =
        "${feedback.recipeId}|${feedback.reason.name}|${feedback.createdAtEpochMs}"

    private companion object {
        const val MAX_RECIPE_FEEDBACK_EVENTS = 120
        const val MAX_CONFIRMED_PANTRY_PURCHASES = 500
        const val FEEDBACK_RETENTION_MS = 180L * 24 * 60 * 60 * 1000
    }

    suspend fun save(p: FoodProfile) {
        dataStore.edit { prefs ->
            val priorCity = prefs[Key.city]
            val nextCity = p.city.trim()
            if (priorCity != null && priorCity != nextCity) {
                prefs.remove(Key.selectedLentaStore)
                prefs[Key.retailerOffers] = (prefs[Key.retailerOffers] ?: emptySet())
                    .filterNot { runCatching { JSONObject(it).optString("store") == "Лента" }.getOrDefault(false) }
                    .toSet()
            }
            prefs[Key.sex] = p.sex
            prefs[Key.age] = p.age
            prefs[Key.height] = p.heightCm
            prefs[Key.weight] = p.weightKg
            prefs[Key.activity] = p.activity
            prefs[Key.goal] = p.goal
            prefs[Key.city] = nextCity
            prefs[Key.budget] = p.budgetRub
            prefs[Key.stores] = p.stores
            prefs[Key.maxStoreVisits] = p.maxStoreVisits.coerceIn(1, 12)
            prefs[Key.diet] = p.diet
            prefs[Key.allergens] = p.allergens.trim()
            prefs[Key.disliked] = p.disliked.trim()
            prefs[Key.household] = p.household
            prefs[Key.meals] = p.mealsPerDay
            prefs[Key.cooking] = p.cookingMinutes
            prefs[Key.cookingEffort] = p.cookingEffort.storageId
            prefs[Key.appliances] = p.appliances
            prefs[Key.refrigeratorAvailable] = p.refrigeratorAvailable
            prefs[Key.freezerAvailable] = p.freezerAvailable
            prefs[Key.foodPortrait] = FoodPortraitCodec.encode(p.foodPortrait)
            prefs[Key.saved] = true
        }
    }
}

private fun decodeSelectedLentaStore(raw: String?): SelectedLentaStore? {
    val value = raw ?: return null
    return try {
        val json = JSONObject(value)
        val aliasId = json.optLong("aliasId", -1L)
        val code = json.optString("code")
        val city = json.optString("city")
        val address = json.optString("address")
        if (aliasId <= 0L || code.isBlank() || city.length !in 2..100 || address.length !in 3..200)
            null
        else SelectedLentaStore(aliasId, code.take(16), city, address)
    } catch (_: Exception) {
        null
    }
}

private fun encodePantryEntry(entry: PantryEntry): String = JSONObject()
    .put("ingredientId", entry.ingredientId)
    .put("grams", entry.grams)
    .put("bestBefore", entry.bestBeforeIsoDate ?: JSONObject.NULL)
    .put("lotId", entry.lotId ?: JSONObject.NULL)
    .toString()

private fun decodePantryEntries(
    inventoryRecords: Set<String>?,
    legacyRecords: Set<String>?
): List<PantryEntry> {
    val decoded = if (inventoryRecords != null) {
        inventoryRecords.mapNotNull { raw ->
            try {
                val json = JSONObject(raw)
                PantryEntry(
                    ingredientId = json.getString("ingredientId"),
                    grams = json.getInt("grams"),
                    bestBeforeIsoDate = if (json.isNull("bestBefore")) null
                    else json.optString("bestBefore").takeIf { it.isNotBlank() },
                    lotId = json.optString("lotId").takeIf {
                        it.isNotBlank() && it != JSONObject.NULL.toString()
                    }
                ).takeIf(PantryInventory::isValid)
            } catch (_: Exception) {
                null
            }
        }
    } else {
        (legacyRecords ?: emptySet()).mapNotNull { raw ->
            val id = raw.substringBefore('|')
            val grams = raw.substringAfter('|', "").toIntOrNull()
            if (grams == null) null else PantryEntry(id, grams).takeIf(PantryInventory::isValid)
        }
    }
    return decoded.distinctBy {
        it.lotId ?: "${it.ingredientId}|${it.grams}|${it.bestBeforeIsoDate.orEmpty()}"
    }.sortedWith(compareBy<PantryEntry> { it.ingredientId }
        .thenBy { it.bestBeforeIsoDate.orEmpty() }.thenBy { it.lotId.orEmpty() })
}

/** Versioned, additive JSON storage keeps all new portrait fields in one key. */
private object FoodPortraitCodec {
    private fun array(values: Set<String>) = JSONArray().also { result ->
        values.sorted().forEach { value -> result.put(value) }
    }

    private fun readSet(parent: JSONObject, key: String): Set<String> {
        val source = parent.optJSONArray(key) ?: return emptySet()
        return buildSet {
            for (index in 0 until source.length()) {
                source.optString(index).takeIf { it.isNotBlank() }?.let(::add)
            }
        }
    }

    private fun intOrNull(parent: JSONObject, key: String): Int? =
        if (parent.isNull(key)) null else parent.optInt(key)

    fun encode(portrait: FoodPortrait): String = JSONObject()
        .put("version", 3)
        .put("intolerances", array(portrait.restrictions.intoleranceTerms))
        .put("excludedIngredients", array(portrait.restrictions.excludedIngredientIds))
        .put("likedIngredients", array(portrait.preferences.likedIngredientIds))
        .put("dislikedIngredients", array(portrait.preferences.dislikedIngredientIds))
        .put("cuisineTags", array(portrait.preferences.cuisineTags))
        .put("tasteTags", array(portrait.preferences.tasteTags))
        .put("cookingMethodTags", array(portrait.preferences.cookingMethodTags))
        .put("skillLevel", portrait.preferences.skillLevel.name)
        .put("caloriesKcal", portrait.nutritionTargets.caloriesKcal ?: JSONObject.NULL)
        .put("proteinGrams", portrait.nutritionTargets.proteinGrams ?: JSONObject.NULL)
        .put("fatGrams", portrait.nutritionTargets.fatGrams ?: JSONObject.NULL)
        .put("carbsGrams", portrait.nutritionTargets.carbsGrams ?: JSONObject.NULL)
        .put("routine", JSONObject()
            .put("weekendMealsPerDay", portrait.routine.weekendMealsPerDay ?: JSONObject.NULL)
            .put("repetitionPreference", portrait.routine.repetitionPreference.name)
            .put("defaultCookAheadDays", portrait.routine.defaultCookAheadDays)
            .put("noveltyPreference", portrait.routine.noveltyPreference.name))
        .toString()

    fun decode(raw: String?): FoodPortrait {
        if (raw.isNullOrBlank()) return FoodPortrait()
        return try {
            val root = JSONObject(raw)
            val version = root.optInt("version", 1)
            if (version !in 1..3) return FoodPortrait()
            val routineJson = root.optJSONObject("routine")
            val weekendMeals = routineJson?.let { intOrNull(it, "weekendMealsPerDay") }
                ?.takeIf { it in 1..6 }
            val defaultCookAheadDays = routineJson?.optInt("defaultCookAheadDays", 1)
                ?.takeIf { it in 1..4 } ?: 1
            FoodPortrait(
                restrictions = StrictFoodRestrictions(
                    intoleranceTerms = readSet(root, "intolerances"),
                    excludedIngredientIds = readSet(root, "excludedIngredients")
                ),
                preferences = FoodPreferences(
                    likedIngredientIds = readSet(root, "likedIngredients"),
                    dislikedIngredientIds = readSet(root, "dislikedIngredients"),
                    cuisineTags = readSet(root, "cuisineTags"),
                    tasteTags = readSet(root, "tasteTags"),
                    cookingMethodTags = readSet(root, "cookingMethodTags"),
                    skillLevel = CookingSkill.fromStorageId(root.optString("skillLevel"))
                ),
                nutritionTargets = NutritionTargets(
                    caloriesKcal = intOrNull(root, "caloriesKcal"),
                    proteinGrams = intOrNull(root, "proteinGrams"),
                    fatGrams = intOrNull(root, "fatGrams"),
                    carbsGrams = intOrNull(root, "carbsGrams")
                ),
                routine = MealRoutinePreferences(
                    weekendMealsPerDay = weekendMeals,
                    repetitionPreference = MealRepetitionPreference.fromStorageId(
                        routineJson?.optString("repetitionPreference")),
                    defaultCookAheadDays = defaultCookAheadDays,
                    noveltyPreference = NoveltyPreference.fromStorageId(
                        routineJson?.optString("noveltyPreference"))
                )
            )
        } catch (_: Exception) {
            FoodPortrait()
        }
    }
}
