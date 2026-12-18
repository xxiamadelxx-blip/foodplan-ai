package com.foodplan.ai

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.foodplan.domain.CookingEffort
import com.foodplan.domain.FeedbackReason
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.KitchenEquipment
import com.foodplan.domain.PantryInventory
import com.foodplan.domain.PlanningResult
import com.foodplan.domain.RecipeConstructor
import com.foodplan.domain.RecipeFeedbackScoring
import com.foodplan.domain.RecipeBatchPlanner
import com.foodplan.domain.SavedWeekPlanner
import com.foodplan.domain.ShoppingDisplayNames
import com.foodplan.domain.SevenDayPlanner
import com.foodplan.domain.WeeklyBudget
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The full Android UI suite never modifies this fixture: normal runs only
 * verify DataStore availability. Explicit host-side ADB probes create test
 * profiles and week manifests here, then terminate the app from OUTSIDE the
 * instrumentation process and inspect the production UI after cold relaunch.
 */
@RunWith(AndroidJUnit4::class)
class M5ColdRestartSeedTest {
    @Test fun prepareNewUserWithoutWeekForAutomaticSave() = runBlocking {
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ProfileStore(targetContext)
        val args = InstrumentationRegistry.getArguments()
        if (args.getString("foodplan_m5_initial_week_seed") != "1") {
            assertNotNull("DataStore snapshot must be accessible", store.snapshot.first().profile)
            return@runBlocking
        }

        val before = store.snapshot.first()
        assertTrue("The Android emulator package must be freshly cleared",
            !before.previouslySaved)
        val profile = FoodProfile(
            sex = "Мужской", age = "30", heightCm = "175", weightKg = "75",
            goal = "Поддержание", budgetRub = "63 218", city = "Санкт-Петербург",
            stores = setOf("Пятёрочка"), household = "2", mealsPerDay = "3",
            cookingMinutes = "120", cookingEffort = CookingEffort.ALL_OUT,
            appliances = KitchenEquipment.choices.toSet(), allergens = "", disliked = "",
            diet = "Всеядный"
        )
        store.save(profile)
        store.clearWeekSelection()
        val seeded = store.snapshot.first()
        assertEquals("The user profile must be persisted before initial planning",
            profile, seeded.profile)
        assertNull("The cold-restart scenario must start without a saved week",
            seeded.savedWeekSelection)
        assertTrue(seeded.previouslySaved)
        val planning = RecipeConstructor.constructWeek(
            seeded.profile, seeded.tasteVotes, seeded.pantryGrams,
            favoriteRecipeIds = seeded.favoriteRecipeIds,
            feedback = seeded.recipeFeedback
        )
        assertTrue("The unplanned profile must produce a real seven-day plan",
            planning is PlanningResult.Success)
        val week = planning as PlanningResult.Success
        assertEquals(7, week.days.size)
        assertEquals("The initial test profile has three meals per day", 21,
            week.days.sumOf { it.meals.size })

        val mealsManifest = week.days.mapIndexed { dayIndex, day ->
            day.meals.mapIndexed { mealIndex, meal ->
                "$dayIndex\t$mealIndex\t${meal.recipe.name}"
            }
        }.flatten().joinToString("\n", postfix = "\n")
        val shoppingNames = week.shopping.filter { it.grams > 0 }
            .map { ShoppingDisplayNames.forIngredient(it.ingredient.id) }
        assertTrue("The first generated week must create real shopping needs",
            shoppingNames.isNotEmpty())
        val files = mapOf(
            "m5-initial-week-meals.txt" to mealsManifest,
            "m5-initial-week-shopping.txt" to shoppingNames.joinToString("\n", postfix = "\n"),
            "m5-initial-week-shopping-count.txt" to shoppingNames.size.toString()
        )
        files.forEach { (name, contents) ->
            targetContext.openFileOutput(name, android.content.Context.MODE_PRIVATE).use {
                it.write(contents.toByteArray(Charsets.UTF_8))
            }
        }
    }

    @Test fun prepareSavedWeekForExternalProcessRestart() = runBlocking {
        val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
        val store = ProfileStore(targetContext)
        val args = InstrumentationRegistry.getArguments()
        if (args.getString("foodplan_m5_seed") != "1") {
            assertNotNull("DataStore snapshot must be accessible", store.snapshot.first().profile)
            return@runBlocking
        }

        // Synthetic test-only profile, never a user's personal data.
        val fixture = FoodProfile(
            sex = "Мужской", age = "30", heightCm = "175", weightKg = "75",
            goal = "Поддержание", budgetRub = "63 218", city = "Санкт-Петербург",
            stores = setOf("Пятёрочка"), household = "2", mealsPerDay = "3",
            cookingMinutes = "120", cookingEffort = CookingEffort.ALL_OUT,
            appliances = KitchenEquipment.choices.toSet(),
            allergens = "", disliked = "", diet = "Всеядный"
        )
        store.save(fixture)
        store.clearWeekSelection()

        // Use precisely the same persisted vote/pantry keys as MainActivity.
        // Earlier tests may have written fixtures to these maps.
        val first = store.snapshot.first()
        val emptyPantryBaseline = SevenDayPlanner.plan(first.profile, first.tasteVotes,
            first.pantryGrams) as PlanningResult.Success
        // Stock enough of the first actual shopping need to cover the saved
        // plan. The cold-relaunch probe later verifies that the real Products
        // UI no longer asks to buy this ingredient after process death.
        val firstBreakfastIngredients = emptyPantryBaseline.days.first().meals.first()
            .recipe.ingredients.map { it.id }.toSet()
        val coveredNeed = emptyPantryBaseline.shopping
            .filter { it.grams > 0 }
            // The next step batches this breakfast for three days. Cover a
            // different ingredient so the synthetic batch cannot create new
            // demand for the stock row the UI probe is checking.
            .filterNot { it.ingredient.id in firstBreakfastIngredients }
            .minBy { ShoppingDisplayNames.forIngredient(it.ingredient.id) }
        val expiredNeed = emptyPantryBaseline.shopping.firstOrNull { need ->
            need.grams > 0 && need.ingredient.id != coveredNeed.ingredient.id &&
                need.ingredient.id !in firstBreakfastIngredients
        }
        assertNotNull("The weekly plan must provide a second non-breakfast pantry need",
            expiredNeed)
        store.savePantryItem(coveredNeed.ingredient.id, coveredNeed.grams, null)
        val expiredNeedValue = requireNotNull(expiredNeed)
        val expiredDate = java.time.LocalDate.now().minusDays(1).toString()
        store.savePantryItem(
            expiredNeedValue.ingredient.id, expiredNeedValue.grams, expiredDate
        )
        val stocked = ProfileStore(targetContext).snapshot.first()
        assertEquals(coveredNeed.grams, stocked.pantryGrams[coveredNeed.ingredient.id])
        assertTrue("The cold-relaunch fixture must contain expired pantry stock",
            stocked.pantryItems.any { entry ->
                entry.ingredientId == expiredNeedValue.ingredient.id &&
                    entry.grams == expiredNeedValue.grams &&
                    entry.bestBeforeIsoDate == expiredDate
            })
        assertTrue("Expired stock must remain excluded from usable pantry totals",
            expiredNeedValue.ingredient.id !in stocked.pantryGrams)
        val currentBaseline = SevenDayPlanner.plan(stocked.profile, stocked.tasteVotes,
            stocked.pantryGrams) as PlanningResult.Success
        val restoredBaseline = SavedWeekPlanner.restore(
            stocked.profile, stocked.tasteVotes, stocked.pantryGrams,
            currentBaseline,
            SavedWeekPlanner.capture(emptyPantryBaseline, stocked.profile,
                stocked.tasteVotes, stocked.pantryGrams)
        ) as PlanningResult.Success
        assertTrue("Persisted pantry stock must remove its covered purchase need",
            restoredBaseline.shopping.none {
                it.ingredient.id == coveredNeed.ingredient.id && it.grams > 0
            })
        val chosenRecipeId = restoredBaseline.days[0].meals[0].recipe.id
        val batched = RecipeBatchPlanner.apply(first.profile, first.tasteVotes,
            restoredBaseline, 0, 0, chosenRecipeId, 3, CookingEffort.ALL_OUT,
            stocked.pantryGrams) as PlanningResult.Success
        assertTrue("The batched saved week must remain covered by the persisted stock",
            batched.shopping.none {
                it.ingredient.id == coveredNeed.ingredient.id && it.grams > 0
            })
        val selection = SavedWeekPlanner.capture(batched, stocked.profile,
            stocked.tasteVotes, stocked.pantryGrams)
        store.saveWeekSelection(selection)

        // Synthetic, explicit reports exercise real DataStore persistence. The
        // host runner kills this process and checks the explanation in the UI
        // after a cold relaunch.
        val reportedRecipeIds = batched.days.asSequence()
            .flatMap { day -> day.meals.asSequence().map { it.recipe.id } }
            .distinct()
            .take(2)
            .toSet()
        assertEquals("The seeded plan must provide two distinct feedback targets",
            2, reportedRecipeIds.size)
        reportedRecipeIds.forEach { recipeId ->
            store.recordRecipeFeedback(recipeId, FeedbackReason.TIME)
        }
        val feedbackSnapshot = ProfileStore(targetContext).snapshot.first()
        assertEquals("Distinct reports must be persisted in DataStore",
            reportedRecipeIds,
            feedbackSnapshot.recipeFeedback
                .filter { it.reason == FeedbackReason.TIME }
                .map { it.recipeId }
                .toSet())
        val mealWithAdaptationExplanation = batched.days.withIndex()
            .asSequence()
            .flatMap { (dayIndex, day) ->
                day.meals.asSequence().map { dayIndex to it }
            }
            .firstOrNull { (_, meal) ->
                RecipeFeedbackScoring.explain(
                    feedbackSnapshot.profile,
                    meal.recipe,
                    feedbackSnapshot.tasteVotes,
                    pantryIngredientIds = feedbackSnapshot.pantryGrams.keys,
                    feedback = feedbackSnapshot.recipeFeedback
                ).startsWith("После повторных отметок «долго готовить»")
            }
        assertNotNull(
            "At least one saved meal must visibly explain the repeated TIME feedback",
            mealWithAdaptationExplanation
        )
        val explanationTarget = requireNotNull(mealWithAdaptationExplanation)
        val feedbackExplanation = RecipeFeedbackScoring.explain(
            feedbackSnapshot.profile,
            explanationTarget.second.recipe,
            feedbackSnapshot.tasteVotes,
            pantryIngredientIds = feedbackSnapshot.pantryGrams.keys,
            feedback = feedbackSnapshot.recipeFeedback
        )

        targetContext.openFileOutput("m5-feedback-explanation.txt",
            android.content.Context.MODE_PRIVATE).use { output ->
            output.write(feedbackExplanation.toByteArray(Charsets.UTF_8))
        }
        targetContext.openFileOutput("m5-feedback-explanation-day.txt",
            android.content.Context.MODE_PRIVATE).use { output ->
            output.write(explanationTarget.first.toString().toByteArray(Charsets.UTF_8))
        }

        // The test host reads this synthetic product name, never a user's profile.
        targetContext.openFileOutput("m5-pantry-covered-label.txt",
            android.content.Context.MODE_PRIVATE).use { output ->
            output.write(ShoppingDisplayNames.forIngredient(coveredNeed.ingredient.id)
                .toByteArray(Charsets.UTF_8))
        }
        targetContext.openFileOutput("m5-expired-pantry-label.txt",
            android.content.Context.MODE_PRIVATE).use { output ->
            output.write(ShoppingDisplayNames.forIngredient(expiredNeedValue.ingredient.id)
                .toByteArray(Charsets.UTF_8))
        }
        targetContext.openFileOutput("m5-expired-pantry-warning.txt",
            android.content.Context.MODE_PRIVATE).use { output ->
            output.write("Дома: ${expiredNeedValue.grams} г, срок годности истёк — в запас не засчитано."
                .toByteArray(Charsets.UTF_8))
        }

        val second = ProfileStore(targetContext).snapshot.first()
        assertEquals("63 218", second.profile.budgetRub)
        assertEquals(63_218, WeeklyBudget.parse(second.profile.budgetRub))
        assertTrue(second.previouslySaved)
        assertEquals(selection, second.savedWeekSelection)
        assertEquals(coveredNeed.grams, second.pantryGrams[coveredNeed.ingredient.id])
        assertEquals(expiredNeedValue.grams,
            PantryInventory.expiredGrams(second.pantryItems)[expiredNeedValue.ingredient.id])
        val restored = SavedWeekPlanner.restore(second.profile, second.tasteVotes,
            second.pantryGrams,
            SevenDayPlanner.plan(second.profile, second.tasteVotes, second.pantryGrams),
            second.savedWeekSelection) as PlanningResult.Success
        assertEquals(3, restored.days[0].meals[0].batchDays)
        assertEquals(0, restored.days[0].meals[0].batchStartDay)
        assertEquals(3, restored.days[1].meals[0].batchDays)
    }
}
