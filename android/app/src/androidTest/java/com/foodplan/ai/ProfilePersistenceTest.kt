package com.foodplan.ai

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import android.content.Context
import android.content.ContextWrapper
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.CookingSkill
import com.foodplan.domain.FoodPortrait
import com.foodplan.domain.FoodPreferences
import com.foodplan.domain.StrictFoodRestrictions
import com.foodplan.domain.NutritionTargets
import com.foodplan.domain.MealRoutinePreferences
import com.foodplan.domain.MealRepetitionPreference
import com.foodplan.domain.NoveltyPreference
import com.foodplan.domain.TasteRating
import com.foodplan.domain.FeedbackReason
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.RecipeBatchPlanner
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.SevenDayPlanner
import com.foodplan.domain.ShoppingAggregation
import com.foodplan.domain.PreparedMealAccounting
import com.foodplan.domain.KitchenEquipment
import com.foodplan.domain.PurchasePack
import com.foodplan.domain.PurchaseUnit
import com.foodplan.domain.RetailerOffer
import com.foodplan.domain.ListingAvailability
import com.foodplan.domain.M3ActualWeekExport
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Runs on a real Android runtime, validating DataStore durability across store instances. */
@RunWith(AndroidJUnit4::class)
class ProfilePersistenceTest {
    @Test fun selectedLentaBranchAndItsPriceOffersAreScopedAcrossStoreChanges() = runBlocking {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedFiles = File(target.cacheDir, "lenta-store-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val isolated = object : ContextWrapper(target) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = isolatedFiles
        }
        val firstStore = SelectedLentaStore(704, "0704", "Санкт-Петербург",
            "пр-т Юрия Гагарина 71 лит.А")
        val storage = ProfileStore(isolated)
        storage.saveSelectedLentaStore(firstStore)
        storage.saveRetailerOffer(RetailerOffer(
            ingredientId = "oats", storeName = "Лента", city = "Санкт-Петербург",
            productName = "Хлопья овсяные ЯСНО СОЛНЫШКО, 500г",
            productUrl = "https://lenta.com/product/hlopya-ovsyanye-500g-32248/",
            packGrams = 500, priceKopeks = 4_999, observedAtEpochMs = 1_000,
            addressSelectedByUser = false, availability = ListingAvailability.IN_STOCK,
            storeLocationId = "704"
        ))
        val weighedApple = RetailerOffer(
            ingredientId = "apple", storeName = "Лента", city = "Санкт-Петербург",
            productName = "Яблоки Гала, весовые",
            productUrl = "https://lenta.com/product/yabloki-gala-ves-305270/",
            packGrams = 700, priceKopeks = 8_399, observedAtEpochMs = 1_000,
            addressSelectedByUser = false, availability = ListingAvailability.IN_STOCK,
            storeLocationId = "704",
            massEvidence = com.foodplan.domain.RetailerOfferMassEvidence.FIRST_PARTY_PRODUCT_DETAILS,
            minPurchasablePacks = 1, maxPurchasablePacks = 80
        )
        storage.saveRetailerOffer(weighedApple)
        assertEquals(firstStore, ProfileStore(isolated).snapshot.first().selectedLentaStore)
        val savedOffers = ProfileStore(isolated).snapshot.first().retailerOffers
        assertTrue(savedOffers.any {
            it.storeLocationId == "704"
        })
        assertEquals(weighedApple, savedOffers.single { it.productUrl == weighedApple.productUrl })

        storage.saveSelectedLentaStore(firstStore.copy(aliasId = 705, code = "0705",
            address = "улица Новая 5"))
        val afterChange = ProfileStore(isolated).snapshot.first()
        assertEquals(705L, afterChange.selectedLentaStore?.aliasId)
        assertTrue("Quotes from the previous branch must not leak into the new one",
            afterChange.retailerOffers.none { it.storeName == "Лента" })
    }

    @Test
    fun dataStoreRoundTripWithNewRepositoryInstance() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val expected = FoodProfile(
            sex = "Женский", age = "29", heightCm = "165", weightKg = "72,5",
            activity = "Высокая", goal = "Поддержание",
            city = "Санкт-Петербург", budgetRub = "4500",
            stores = setOf("Пятёрочка", "Лента"), maxStoreVisits = 2,
            diet = "Пескетарианский",
            allergens = "арахис, молоко", disliked = "сельдерей",
            household = "2", mealsPerDay = "4", cookingMinutes = "30",
            cookingEffort = CookingEffort.ALL_OUT,
            appliances = setOf("Плита", "Мультиварка", "Аэрогриль", "Сковорода"),
            refrigeratorAvailable = false,
            freezerAvailable = true
        )
        ProfileStore(context).save(expected)
        val loaded = ProfileStore(context).snapshot.first()
        assertTrue(loaded.previouslySaved)
        assertEquals(expected, loaded.profile)
    }
    @Test fun structuredFoodPortraitSurvivesDataStoreReopening() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val expected = FoodProfile(
            age="31", heightCm="168", weightKg="70", budgetRub="6500",
            foodPortrait = FoodPortrait(
                restrictions = StrictFoodRestrictions(
                    intoleranceTerms = setOf("лактоза"),
                    excludedIngredientIds = setOf("mushroom")
                ),
                preferences = FoodPreferences(
                    likedIngredientIds = setOf("chicken", "buckwheat"),
                    dislikedIngredientIds = setOf("salmon"),
                    cuisineTags = setOf("домашняя", "русская"),
                    tasteTags = setOf("пряное"),
                    cookingMethodTags = setOf("тушёное"),
                    skillLevel = CookingSkill.BEGINNER
                ),
                nutritionTargets = NutritionTargets(
                    caloriesKcal = 1850, proteinGrams = 110,
                    fatGrams = 65, carbsGrams = 210
                ),
                routine = MealRoutinePreferences(
                    weekendMealsPerDay = 2,
                    repetitionPreference = MealRepetitionPreference.COMFORT_FOODS,
                    defaultCookAheadDays = 3,
                    noveltyPreference = NoveltyPreference.FAMILIAR
                )
            )
        )
        ProfileStore(context).save(expected)
        val reloaded = ProfileStore(context).snapshot.first().profile
        assertEquals(expected, reloaded)
    }

    @Test fun oldPortraitVersionDefaultsNoveltyToBalanced() = runBlocking {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedFiles = File(target.cacheDir, "legacy-portrait-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val isolated = object : ContextWrapper(target) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = isolatedFiles
        }
        val key = stringPreferencesKey("food_portrait_v1")
        isolated.profileDataStore.edit { preferences ->
            preferences[key] = """{
                "version":2,
                "routine":{"repetitionPreference":"VARIETY_FIRST","defaultCookAheadDays":2}
            }"""
        }

        val loaded = ProfileStore(isolated).snapshot.first().profile.foodPortrait.routine

        assertEquals(MealRepetitionPreference.VARIETY_FIRST, loaded.repetitionPreference)
        assertEquals(2, loaded.defaultCookAheadDays)
        assertEquals(NoveltyPreference.BALANCED, loaded.noveltyPreference)
    }
    @Test fun favoriteRecipesSurviveNewStoreAndWeekReset() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val recipeId = "cur_oat_waffles_pear"
        val store = ProfileStore(context)
        store.setRecipeFavorite(recipeId, false)
        try {
            store.setRecipeFavorite(recipeId, true)
            assertTrue(recipeId in ProfileStore(context).snapshot.first().favoriteRecipeIds)
            store.clearWeekSelection()
            assertTrue(recipeId in ProfileStore(context).snapshot.first().favoriteRecipeIds)
            store.setRecipeFavorite(recipeId, false)
            assertTrue(recipeId !in ProfileStore(context).snapshot.first().favoriteRecipeIds)
            try {
                store.setRecipeFavorite("fake_untracked_recipe_id", true)
                throw AssertionError("Unknown recipes must be rejected")
            } catch (_: IllegalArgumentException) {
                // Expected.
            }
        } finally {
            store.setRecipeFavorite(recipeId, false)
        }
    }

    @Test fun pinnedMealSelectionSurvivesDataStoreReopening() = runBlocking {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedFiles = File(target.cacheDir, "pinned-week-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val isolated = object : ContextWrapper(target) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = isolatedFiles
        }
        val profile = M3ActualWeekExport.fixtureProfile()
        val generated = SevenDayPlanner.plan(profile) as PlanningResult.Success
        val pinnedDays = generated.days.mapIndexed { day, plannedDay ->
            if (day != 2) plannedDay else plannedDay.copy(
                meals = plannedDay.meals.mapIndexed { slot, meal ->
                    if (slot == 0) meal.copy(isPinned = true) else meal
                })
        }
        val selection = SavedWeekPlanner.capture(
            generated.copy(days = pinnedDays), profile, emptyMap(), emptyMap())
        ProfileStore(isolated).saveWeekSelection(selection)

        val reopened = ProfileStore(isolated).snapshot.first()
        assertEquals(selection, reopened.savedWeekSelection)
        val restored = SavedWeekPlanner.restore(profile, emptyMap(), emptyMap(),
            SevenDayPlanner.plan(profile), reopened.savedWeekSelection) as PlanningResult.Success
        assertTrue(restored.days[2].meals[0].isPinned)
    }

    @Test
    fun tasteVoteCanBeReplacedAndPersisted() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        ProfileStore(context).saveTasteVote("chicken_soup_v2", TasteRating.DISLIKE)
        ProfileStore(context).saveTasteVote("chicken_soup_v2", TasteRating.LIKE)
        val fromNewStore = ProfileStore(context).snapshot.first()
        assertEquals(TasteRating.LIKE, fromNewStore.tasteVotes["chicken_soup_v2"])
    }

    @Test fun explicitRecipeFeedbackPersistsWithoutBecomingAnIngredientRestriction() = runBlocking {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedFiles = File(target.cacheDir, "feedback-store-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val isolated = object : ContextWrapper(target) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = isolatedFiles
        }
        val store = ProfileStore(isolated)
        val strictRestrictionsBefore = store.snapshot.first().profile.foodPortrait.restrictions
        store.recordRecipeFeedback("cur_omelette_tomato", FeedbackReason.TIME)

        val reopened = ProfileStore(isolated).snapshot.first()
        assertEquals(1, reopened.recipeFeedback.size)
        assertEquals("cur_omelette_tomato", reopened.recipeFeedback.single().recipeId)
        assertEquals(FeedbackReason.TIME, reopened.recipeFeedback.single().reason)
        assertEquals("Feedback must not alter strict food restrictions",
            strictRestrictionsBefore, reopened.profile.foodPortrait.restrictions)
    }

    @Test fun manualPriceStaysScopedToCityAndStore() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val storage = ProfileStore(context)
        storage.saveManualPrice("Санкт-Петербург", "Лента", "rice", 12999L, 900)
        val snapshot = ProfileStore(context).snapshot.first()
        assertEquals(12999L, snapshot.manualPrices["Санкт-Петербург|Лента|rice"])
        assertEquals(900, snapshot.manualPricePackGrams["Санкт-Петербург|Лента|rice"])
        assertTrue((snapshot.manualPriceUpdatedAtEpochMs["Санкт-Петербург|Лента|rice"] ?: 0) > 0)
        assertEquals(null, snapshot.manualPrices["Москва|Лента|rice"])

        // A legacy price-only update must not silently inherit the previous pack size.
        storage.saveManualPrice("Санкт-Петербург", "Лента", "rice", 13999L)
        val legacyUpdate = ProfileStore(context).snapshot.first()
        assertEquals(13999L, legacyUpdate.manualPrices["Санкт-Петербург|Лента|rice"])
        assertEquals(null, legacyUpdate.manualPricePackGrams["Санкт-Петербург|Лента|rice"])
        assertEquals(null, legacyUpdate.manualPriceUpdatedAtEpochMs["Санкт-Петербург|Лента|rice"])
    }

    @Test fun sourceBackedManualUnitPricePersistsWithoutBecomingRecipeGrams() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ProfileStore(context)
        val city = "FoodPlan-test-${System.currentTimeMillis()}"
        val key = "$city|Магнит|egg"
        val pack = PurchasePack(PurchaseUnit.PIECE, 10)

        store.saveManualPrice(city, "Магнит", "egg", 8_539L, pack)
        val reopened = ProfileStore(context).snapshot.first()

        assertEquals(8_539L, reopened.manualPrices[key])
        assertEquals(pack, reopened.manualPricePackUnits[key])
        assertEquals(null, reopened.manualPricePackGrams[key])
        assertTrue((reopened.manualPriceUpdatedAtEpochMs[key] ?: 0L) > 0L)
        try {
            store.saveManualPrice(city, "Магнит", "chickpeas", 8_539L,
                PurchasePack(PurchaseUnit.NET_WITH_LIQUID_GRAM, 400))
            throw AssertionError("A drained-gram conversion must not be inferred for chickpeas")
        } catch (_: IllegalArgumentException) {
            // Unsupported physical units remain blocked from approximate pricing.
        }
    }

    @Test fun pantryGramsSurviveDataStoreReopening() = runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val store = ProfileStore(context)
        store.savePantryGrams("rice",750)
        assertEquals(750,ProfileStore(context).snapshot.first().pantryGrams["rice"])
        store.savePantryGrams("rice",0)
        assertTrue("Saving zero must remove the stale pantry item",
            "rice" !in ProfileStore(context).snapshot.first().pantryGrams)
    }

    @Test fun pantryExpirySurvivesReopeningAndExpiredStockIsNotCountedForShopping() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val today = java.time.LocalDate.now()
        val store = ProfileStore(context)
        store.savePantryItem("rice", 900, today.minusDays(1).toString())
        store.savePantryItem("chicken", 650, today.plusDays(5).toString())

        val reopened = ProfileStore(context).snapshot.first()
        assertEquals(650, reopened.pantryGrams["chicken"])
        assertTrue("Expired stock must not reduce recipe purchases",
            "rice" !in reopened.pantryGrams)
        assertEquals(today.minusDays(1).toString(), reopened.pantryItems
            .first { it.ingredientId == "rice" }.bestBeforeIsoDate)
        assertEquals(today.plusDays(5).toString(), reopened.pantryItems
            .first { it.ingredientId == "chicken" }.bestBeforeIsoDate)
    }

    @Test fun cookingConfirmationConsumesPantryOnceAndSurvivesStoreReopening() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ProfileStore(context)
        store.clearWeekSelection()
        val profile = FoodProfile(
            sex = "Женский", age = "30", heightCm = "165", weightKg = "65",
            budgetRub = "5000", household = "2", mealsPerDay = "3",
            cookingMinutes = "60", appliances = setOf("Плита", "Кастрюля", "Сковорода")
        )
        val week = SevenDayPlanner.plan(profile) as PlanningResult.Success
        val meal = week.days[0].meals[0]
        val selection = SavedWeekPlanner.capture(week, profile, emptyMap(), emptyMap())
        val usage = PreparedMealAccounting.ingredientUsage(meal, householdCount = 2)
        val ingredientId = usage.entries.first { it.value in 1..499_000 }.key
        val required = usage.getValue(ingredientId)
        val stockBefore = required + 125
        val key = PreparedMealAccounting.confirmationKey(0, 0, meal, selection)
        val cookedEventsBefore = store.snapshot.first().recipeFeedback.count {
            it.reason == com.foodplan.domain.FeedbackReason.COOKED
        }

        try {
            store.savePantryItem(ingredientId, stockBefore, java.time.LocalDate.now()
                .plusDays(5).toString())
            val first = store.confirmMealCooked(key, usage, selection)
            assertTrue(!first.alreadyConfirmed)
            assertEquals(required, first.pantry.consumedGrams[ingredientId])
            assertEquals(125, ProfileStore(context).snapshot.first()
                .pantryGrams[ingredientId])
            assertEquals(selection, ProfileStore(context).snapshot.first().savedWeekSelection)
            assertTrue(key in ProfileStore(context).snapshot.first().preparedMealKeys)
            assertEquals(cookedEventsBefore + 1,
                ProfileStore(context).snapshot.first().recipeFeedback.count {
                    it.recipeId == meal.recipe.id &&
                        it.reason == com.foodplan.domain.FeedbackReason.COOKED
                })

            val retry = ProfileStore(context).confirmMealCooked(key, usage, selection)
            assertTrue(retry.alreadyConfirmed)
            assertTrue(retry.pantry.consumedGrams.isEmpty())
            assertEquals(125, ProfileStore(context).snapshot.first()
                .pantryGrams[ingredientId])
            assertEquals(cookedEventsBefore + 1,
                ProfileStore(context).snapshot.first().recipeFeedback.count {
                    it.recipeId == meal.recipe.id &&
                        it.reason == com.foodplan.domain.FeedbackReason.COOKED
                })

            store.clearWeekSelection()
            val reset = ProfileStore(context).snapshot.first()
            assertTrue(reset.preparedMealKeys.isEmpty())
            assertEquals(125, reset.pantryGrams[ingredientId])
            assertEquals(cookedEventsBefore + 1,
                reset.recipeFeedback.count {
                    it.recipeId == meal.recipe.id &&
                        it.reason == com.foodplan.domain.FeedbackReason.COOKED
                })
        } finally {
            store.clearWeekSelection()
            store.savePantryItem(ingredientId, 0, null)
        }
    }

    @Test fun quantityOnlyPantryUpdateDoesNotKeepAnExpiredDate() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ProfileStore(context)
        val yesterday = java.time.LocalDate.now().minusDays(1).toString()
        store.savePantryItem("rice", 900, yesterday)
        store.savePantryGrams("rice", 750)

        val reopened = ProfileStore(context).snapshot.first()
        assertEquals(750, reopened.pantryGrams["rice"])
        assertEquals(null, reopened.pantryItems.first { it.ingredientId == "rice" }.bestBeforeIsoDate)
    }

    @Test fun explicitlyConfirmedPurchaseAddsAPersistentLotWithoutReplacingHomeStock() = runBlocking {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedFiles = File(target.cacheDir, "pantry-purchase-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val isolated = object : ContextWrapper(target) {
            override fun getApplicationContext(): android.content.Context = this
            override fun getFilesDir(): File = isolatedFiles
        }
        val store = ProfileStore(isolated)
        val expiry = java.time.LocalDate.now().plusDays(4).toString()
        val purchaseId = "receipt-${System.nanoTime()}"
        store.savePantryItem("rice", 300, expiry)

        assertTrue(store.addConfirmedPurchaseToPantry(purchaseId, "rice", 900))
        assertFalse("A retried DataStore transaction must not duplicate the lot",
            store.addConfirmedPurchaseToPantry(purchaseId, "rice", 900))

        val reopened = ProfileStore(isolated).snapshot.first()
        assertEquals(1_200, reopened.pantryGrams["rice"])
        assertEquals(2, reopened.pantryItems.count { it.ingredientId == "rice" })
        assertEquals(expiry, reopened.pantryItems.single {
            it.ingredientId == "rice" && it.lotId == null
        }.bestBeforeIsoDate)
        assertEquals(900, reopened.pantryItems.single {
            it.ingredientId == "rice" && it.lotId == purchaseId
        }.grams)
        assertEquals(null, reopened.pantryItems.single {
            it.ingredientId == "rice" && it.lotId == purchaseId
        }.bestBeforeIsoDate)
    }

    @Test fun savedWebSitePriceRemainsAnnotatedWithSkuAndRegion() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val scanned = com.foodplan.domain.RetailerOffer(
            "rice","Магнит","Санкт-Петербург","Рис 800г",
            "https://magnit.ru/product/100-rice",800,16999L,
            System.currentTimeMillis(),true
        )
        ProfileStore(context).saveRetailerOffer(scanned)
        val read = ProfileStore(context).snapshot.first()
        assertTrue(read.retailerOffers.any { it == scanned })
        assertTrue(read.retailerOffers.none {
            it.ingredientId=="rice" && it.storeName=="Магнит" && it.city=="Москва"
        })
    }

    @Test fun observedReviewEvidenceAndUncertainStockAreStoredWithoutFakingAvailability() =
        runBlocking {
            val context=InstrumentationRegistry.getInstrumentation().targetContext
            val offer=com.foodplan.domain.RetailerOffer(
                "rice","Магнит","Санкт-Петербург","Рис 800г",
                "https://magnit.ru/product/price-rating-test-rice",
                800,14999L,System.currentTimeMillis(),true,
                com.foodplan.domain.ListingAvailability.UNKNOWN,4.8,200
            )
            ProfileStore(context).saveRetailerOffer(offer)
            val stored=ProfileStore(context).snapshot.first()
                .retailerOffers.first { it.productUrl==offer.productUrl }
            assertEquals(offer,stored)
            assertEquals(com.foodplan.domain.ListingAvailability.UNKNOWN,stored.availability)
        }

    @Test fun exactMagnitCardDisclosurePersistsWithoutAllergenApproval() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val url = "https://magnit.ru/product/persistence-label-rice"
        val offer = com.foodplan.domain.RetailerOffer(
            "rice", "Магнит", "Санкт-Петербург", "Рис длиннозерный 800г",
            url, 800, 4_999L, System.currentTimeMillis(), false,
            manufacturer = "ООО Рисовая фабрика",
            ingredientsText = "Рис длиннозерный",
            labelSourceUrl = url,
            labelDisclosureComplete = true,
            publicCardSupplierAmbiguity = false
        )
        ProfileStore(context).saveRetailerOffer(offer)
        val restored = ProfileStore(context).snapshot.first().retailerOffers
            .single { it.productUrl == url }
        assertEquals(offer, restored)
        assertFalse(restored.explicitAllergenReview)
    }

    @Test fun publicCardCannotBePersistedAsPhysicalAllergenApproval() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val url = "https://magnit.ru/product/physical-allergen-guard-rice"
        val unsafeClaim = com.foodplan.domain.RetailerOffer(
            "rice", "Магнит", "Санкт-Петербург", "Рис длиннозерный 800г",
            url, 800, 4_999L, System.currentTimeMillis(), false,
            manufacturer = "ООО Рисовая фабрика",
            ingredientsText = "Рис длиннозерный",
            labelSourceUrl = url,
            labelDisclosureComplete = true,
            explicitAllergenReview = true
        )
        var rejected = false
        try {
            ProfileStore(context).saveRetailerOffer(unsafeClaim)
        } catch (_: IllegalArgumentException) {
            // fail-closed persistence assertion
            rejected = true
        }
        assertTrue("Public card must not establish physical package allergen review", rejected)
    }

    @Test fun vkusvillVisiblePackagePricePersistsWithUnknownAvailability() = runBlocking {
        val target = InstrumentationRegistry.getInstrumentation().targetContext
        val isolatedFiles = File(target.cacheDir, "vkusvill-offer-${System.nanoTime()}")
            .apply { check(mkdirs() || isDirectory) }
        val context = object : ContextWrapper(target) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = isolatedFiles
        }
        val offer = com.foodplan.domain.RetailerOffer(
            "oats", "ВкусВилл", "Санкт-Петербург", "Хлопья овсяные 400 г",
            "https://vkusvill.ru/goods/khlopya-ovsyanye-64315/",
            400, 6_500L, System.currentTimeMillis(), false,
            com.foodplan.domain.ListingAvailability.UNKNOWN
        )

        ProfileStore(context).saveRetailerOffer(offer)

        val restored = ProfileStore(context).snapshot.first().retailerOffers
            .single { it.productUrl == offer.productUrl }
        assertEquals(offer, restored)
        assertEquals(com.foodplan.domain.ListingAvailability.UNKNOWN, restored.availability)
    }

    @Test fun clearingNewWeekDeletesNoPersonalDataOrStoreEvidence() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ProfileStore(context)
        val p = FoodProfile(
            sex="Мужской",age="30",heightCm="175",weightKg="75",
            city="Санкт-Петербург",budgetRub="63218",
            stores=setOf("Магнит"),household="2",mealsPerDay="3",
            cookingMinutes="90",cookingEffort=CookingEffort.ALL_OUT,
            appliances=KitchenEquipment.choices.toSet()
        )
        store.save(p)
        store.saveTasteVote("borsch",TasteRating.LIKE)
        store.savePantryGrams("rice",250)
        store.saveManualPrice("Санкт-Петербург","Магнит","rice",14900L,900)
        val original = ProfileStore(context).snapshot.first()
        val plan = SevenDayPlanner.plan(
            original.profile,original.tasteVotes,original.pantryGrams
        ) as PlanningResult.Success
        val selected = SavedWeekPlanner.capture(
            plan,original.profile,original.tasteVotes,original.pantryGrams)
        store.saveWeekSelection(selected)
        assertEquals(selected,ProfileStore(context).snapshot.first().savedWeekSelection)

        ProfileStore(context).clearWeekSelection()
        val after = ProfileStore(context).snapshot.first()
        assertEquals(null,after.savedWeekSelection)
        // Other instrumented tests may have left a previous selection; only
        // the week field is allowed to change during this operation.
        assertEquals(original.copy(savedWeekSelection = null),after)
        assertTrue(after.previouslySaved)
        assertEquals("63218",after.profile.budgetRub)
        assertEquals(TasteRating.LIKE,after.tasteVotes["borsch"])
        assertEquals(250,after.pantryGrams["rice"])
        assertEquals(14900L,after.manualPrices["Санкт-Петербург|Магнит|rice"])
        assertEquals(900,after.manualPricePackGrams["Санкт-Петербург|Магнит|rice"])
    }

    @Test fun replacementFromProductsPersistsWholeWeekInRealAndroidDataStore() =
        runBlocking {
            // Unlike a Compose-only recreation this opens a fresh repository
            // instance and decodes the real DataStore JSON snapshot.
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val p = FoodProfile(
                sex = "Мужской", age = "30", heightCm = "175", weightKg = "75",
                budgetRub = "356", city = "Санкт-Петербург",
                stores = setOf("Пятёрочка"), household = "2", mealsPerDay = "3",
                cookingMinutes = "90", cookingEffort = CookingEffort.ALL_OUT,
                appliances = setOf("Плита", "Кастрюля", "Сковорода", "Духовка")
            )
            val baseline = com.foodplan.domain.RecipeConstructor.constructWeek(p)
                as PlanningResult.Success
            val proposed = com.foodplan.domain.RecipeConstructor.suggestReplacements(
                p, emptyMap(), baseline, 0, 1, CookingEffort.ALL_OUT,
                cookingDays = 3).first { it.previewShopping != baseline.shopping }
            val updated = RecipeBatchPlanner.apply(p, emptyMap(), baseline,
                0, 1, proposed.recipe.id, 3, CookingEffort.ALL_OUT)
                as PlanningResult.Success
            assertEquals(proposed.previewShopping, updated.shopping)
            val storage = ProfileStore(context)
            try {
                storage.saveWeekSelection(
                    SavedWeekPlanner.capture(updated, p, emptyMap(), emptyMap()))
                val fresh = ProfileStore(context).snapshot.first().savedWeekSelection
                val restored = SavedWeekPlanner.restore(
                    p, emptyMap(), emptyMap(),
                    com.foodplan.domain.RecipeConstructor.constructWeek(p), fresh
                ) as PlanningResult.Success
                assertEquals(21, restored.days.sumOf { it.meals.size })
                assertEquals(proposed.recipe.id, restored.days[2].meals[1].recipe.id)
                assertEquals(3, restored.days[2].meals[1].batchDays)
                assertEquals(updated.shopping, restored.shopping)
                assertEquals(ShoppingAggregation.fromDays(restored.days, 2), restored.shopping)
                assertTrue("Replacing a dish must change this fixture's groceries",
                    baseline.shopping != restored.shopping)
                // Persisting a week cannot invent proof of affordability:
                // no actual retailer offer was supplied.
                assertEquals(null, proposed.fitsBudget)
            } finally {
                storage.clearWeekSelection()
            }
        }

    @Test fun editedWeekSurvivesFreshDataStoreInstanceAndRebuildsShopping() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val p = FoodProfile(
            sex="Мужской", age="30", heightCm="175", weightKg="75",
            goal="Поддержание", budgetRub="5000", city="Санкт-Петербург",
            household="2", mealsPerDay="3", cookingMinutes="120",
            cookingEffort=CookingEffort.ALL_OUT, appliances=KitchenEquipment.choices.toSet()
        )
        val initial = SevenDayPlanner.plan(p) as PlanningResult.Success
        val recipeId = initial.days[0].meals[0].recipe.id
        val edited = RecipeBatchPlanner.apply(p, emptyMap(), initial,
            0, 0, recipeId, 3, CookingEffort.ALL_OUT) as PlanningResult.Success
        val storedSelection = SavedWeekPlanner.capture(edited, p, emptyMap(), emptyMap())

        ProfileStore(context).saveWeekSelection(storedSelection)
        val reloadedSelection = ProfileStore(context).snapshot.first().savedWeekSelection
        assertEquals(storedSelection,reloadedSelection)
        val restored = SavedWeekPlanner.restore(p,emptyMap(),emptyMap(),
            SevenDayPlanner.plan(p),reloadedSelection) as PlanningResult.Success
        assertEquals(edited.days,restored.days)
        assertEquals(ShoppingAggregation.fromDays(restored.days,2),restored.shopping)
        assertEquals(CookingEffort.ALL_OUT,restored.days[0].meals[0].selectedEffort)

        // A new session explicitly starts afresh rather than retaining stale meals.
        ProfileStore(context).clearWeekSelection()
        assertEquals(null,ProfileStore(context).snapshot.first().savedWeekSelection)
    }

}
