package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class SavedWeekPlannerTest {
    private fun profile() = FoodProfile(
        sex="Мужской",age="30",heightCm="175",weightKg="75",
        goal="Поддержание",budgetRub="5000",city="Санкт-Петербург",
        stores=setOf("Магнит"),household="2",mealsPerDay="3",
        cookingMinutes="120",cookingEffort=CookingEffort.ALL_OUT,
        appliances=KitchenEquipment.choices.toSet()
    )
    private fun base(p: FoodProfile) =
        SevenDayPlanner.plan(p) as PlanningResult.Success

    @Test fun threeDayRecipeAndFullShoppingRestoreAfterNewPlannerInstance() {
        val p=profile()
        val first=base(p)
        val savedRecipe=first.days[0].meals[0].recipe.id
        val revised=RecipeBatchPlanner.apply(p,emptyMap(),first,0,0,
            savedRecipe,3,CookingEffort.ALL_OUT) as PlanningResult.Success
        val saved=SavedWeekPlanner.capture(revised,p,emptyMap(),emptyMap())
        val freshBaseline=base(p)
        val restored=SavedWeekPlanner.restore(p,emptyMap(),emptyMap(),
            freshBaseline,saved) as PlanningResult.Success

        assertEquals(revised.days,restored.days)
        assertEquals(revised.shopping,restored.shopping)
        assertEquals(ShoppingAggregation.fromDays(restored.days,2),restored.shopping)
        assertEquals(3,restored.days[0].meals[0].batchDays)
        assertEquals(0,restored.days[2].meals[0].batchStartDay)
    }

    @Test fun storedFiveDayBatchIsRejectedWhenOnlyRefrigeratorIsAvailable() {
        val p = profile().copy(refrigeratorAvailable = true, freezerAvailable = false)
        val baseline = base(p)
        val original = SavedWeekPlanner.capture(baseline, p, emptyMap(), emptyMap())
        val recipeId = baseline.days[0].meals[1].recipe.id
        val servings = baseline.days[0].meals[1].servings
        val invalidBatch = original.copy(mealsByDay = original.mealsByDay.mapIndexed { day, meals ->
            meals.mapIndexed { slot, saved ->
                if (slot != 1 || day !in 0..4) saved else saved.copy(
                    recipeId = recipeId,
                    servings = servings,
                    batchStartDay = 0,
                    batchDays = 5
                )
            }
        })

        val restored = SavedWeekPlanner.restore(
            p, emptyMap(), emptyMap(), baseline, invalidBatch
        ) as PlanningResult.Success

        assertEquals(baseline.days, restored.days)
        assertTrue(restored.days.none { day -> day.meals.any { it.batchDays > 4 } })
    }

    @Test fun replacementRecipeStaysAfterRestore() {
        val p=profile()
        val original=base(p)
        val alt=MealReplacement.alternatives(p,emptyMap(),original,1,1).first {
            it.id != original.days[1].meals[1].recipe.id
        }
        val changed=RecipeBatchPlanner.apply(p,emptyMap(),original,1,1,
            alt.id,1,CookingEffort.ALL_OUT) as PlanningResult.Success
        val saved=SavedWeekPlanner.capture(changed,p,emptyMap(),emptyMap())
        val restored=SavedWeekPlanner.restore(p,emptyMap(),emptyMap(),base(p),saved)
            as PlanningResult.Success
        assertEquals(alt.id,restored.days[1].meals[1].recipe.id)
        assertEquals(changed.shopping,restored.shopping)
    }

    @Test fun pinnedMealSurvivesRestoreAndIsPreservedWhenItsDayIsRegenerated() {
        val p = profile()
        val baseline = base(p)
        val targetDay = 2
        val pinnedRecipe = baseline.days[targetDay].meals[0].recipe.id
        val pinnedDays = baseline.days.mapIndexed { day, plannedDay ->
            if (day != targetDay) plannedDay else plannedDay.copy(
                meals = plannedDay.meals.mapIndexed { slot, meal ->
                    if (slot == 0) meal.copy(isPinned = true) else meal
                })
        }
        val pinnedPlan = baseline.copy(days = pinnedDays)
        val saved = SavedWeekPlanner.capture(pinnedPlan, p, emptyMap(), emptyMap())
        val reopened = SavedWeekPlanner.restore(p, emptyMap(), emptyMap(), base(p), saved)
            as PlanningResult.Success

        assertEquals(pinnedPlan.days, reopened.days)
        assertTrue(reopened.days[targetDay].meals[0].isPinned)
        val refreshed = RecipeBatchPlanner.regenerateDay(p, emptyMap(), reopened, targetDay)
            as PlanningResult.Success

        assertEquals(pinnedRecipe, refreshed.days[targetDay].meals[0].recipe.id)
        assertTrue(refreshed.days[targetDay].meals[0].isPinned)
        assertTrue(refreshed.days[targetDay].meals.drop(1).zip(
            reopened.days[targetDay].meals.drop(1)).all { (next, old) ->
                next.recipe.id != old.recipe.id
            })
    }

    @Test fun regenerationExplainsWhenEveryMealOnTheDayIsPinned() {
        val p = profile()
        val base = base(p)
        val targetDay = 1
        val lockedDays = base.days.mapIndexed { day, plannedDay ->
            if (day != targetDay) plannedDay else plannedDay.copy(
                meals = plannedDay.meals.map { it.copy(isPinned = true) })
        }
        val lockedWeek = base.copy(days = lockedDays)

        val result = RecipeBatchPlanner.regenerateDay(p, emptyMap(), lockedWeek, targetDay)

        assertTrue(result is PlanningResult.Blocked)
        assertTrue((result as PlanningResult.Blocked).reasons.single().contains("закреплены"))
    }

    @Test fun pinsSurviveFlexibleEditsAndReportWhenANewDietMakesThemIneligible() {
        val p = profile()
        val original = base(p)
        val chicken = OfflineRecipes.recipes.first {
            it.id == "main_chicken_rice_broccoli_pan"
        }
        val pinnedDays = original.days.mapIndexed { day, plannedDay ->
            if (day != 2) plannedDay else plannedDay.copy(
                meals = plannedDay.meals.mapIndexed { slot, meal ->
                    if (slot == 1) meal.copy(recipe = chicken,
                        nutrition = OfflineRecipes.nutrition(chicken) * meal.servings,
                        isPinned = true) else meal
                })
        }
        val saved = SavedWeekPlanner.capture(
            original.copy(days = pinnedDays), p, emptyMap(), emptyMap())
        val newTasteProfile = p.copy(foodPortrait = p.foodPortrait.copy(
            preferences = p.foodPortrait.preferences.copy(cuisineTags = setOf("домашняя"))))
        val flexibleBase = base(newTasteProfile)
        val flexible = SavedWeekPlanner.restore(newTasteProfile, emptyMap(), emptyMap(),
            flexibleBase, saved) as PlanningResult.Success
        assertEquals(chicken.id, flexible.days[2].meals[1].recipe.id)
        assertTrue(flexible.days[2].meals[1].isPinned)

        val vegan = p.copy(diet = "Веганский")
        val veganBase = base(vegan)
        val filtered = SavedWeekPlanner.restore(vegan, emptyMap(), emptyMap(),
            veganBase, saved) as PlanningResult.Success
        assertTrue(filtered.days.flatMap { it.meals }.all {
            "Веганский" in OfflineRecipes.diets(it.recipe)
        })
        assertFalse(filtered.days[2].meals[1].isPinned)
        assertTrue(filtered.warnings.any { it.contains("Закреплённое блюдо снято") })
    }

    @Test fun storeCityOrExactBudgetChangesDoNotDestroyChosenMenu() {
        val p=profile()
        val initial=base(p)
        val changed=RecipeBatchPlanner.apply(p,emptyMap(),initial,0,0,
            initial.days[0].meals[0].recipe.id,3,CookingEffort.ALL_OUT)
                as PlanningResult.Success
        val saved=SavedWeekPlanner.capture(changed,p,emptyMap(),emptyMap())
        val shifted=p.copy(city="Москва",stores=setOf("Пятёрочка"),budgetRub="356")
        assertEquals(
            SavedWeekPlanner.profileFingerprint(p,emptyMap(),emptyMap()),
            SavedWeekPlanner.profileFingerprint(shifted,emptyMap(),emptyMap()))
        val result=SavedWeekPlanner.restore(shifted,emptyMap(),emptyMap(),
            base(shifted),saved) as PlanningResult.Success
        assertEquals(3,result.days[0].meals[0].batchDays)
        assertEquals(changed.shopping,result.shopping)
    }

    @Test fun structuredPortraitSetOrderDoesNotInvalidateWeekOnDataStoreReopen() {
        val original = profile().copy(foodPortrait = FoodPortrait(
            restrictions = StrictFoodRestrictions(
                intoleranceTerms = linkedSetOf("лактоза", "глютен"),
                excludedIngredientIds = linkedSetOf("mushroom", "chicken")
            ),
            preferences = FoodPreferences(
                likedIngredientIds = linkedSetOf("chicken", "buckwheat"),
                cuisineTags = linkedSetOf("азиатская", "домашняя"),
                tasteTags = linkedSetOf("пряное", "сладкое"),
                cookingMethodTags = linkedSetOf("тушёное", "жареное")
            )
        ))
        val reopened = original.copy(foodPortrait = FoodPortrait(
            restrictions = StrictFoodRestrictions(
                intoleranceTerms = linkedSetOf("глютен", "лактоза"),
                excludedIngredientIds = linkedSetOf("chicken", "mushroom")
            ),
            preferences = FoodPreferences(
                likedIngredientIds = linkedSetOf("buckwheat", "chicken"),
                cuisineTags = linkedSetOf("домашняя", "азиатская"),
                tasteTags = linkedSetOf("сладкое", "пряное"),
                cookingMethodTags = linkedSetOf("жареное", "тушёное")
            )
        ))
        assertEquals(
            SavedWeekPlanner.profileFingerprint(original, emptyMap(), emptyMap()),
            SavedWeekPlanner.profileFingerprint(reopened, emptyMap(), emptyMap())
        )
    }

    @Test fun householdOrDietChangesInvalidateSelectionsAndRecalculate() {
        val p=profile()
        val baseline=base(p)
        val changed=RecipeBatchPlanner.apply(p,emptyMap(),baseline,0,0,
            baseline.days[0].meals[0].recipe.id,2,CookingEffort.ALL_OUT)
                as PlanningResult.Success
        val saved=SavedWeekPlanner.capture(changed,p,emptyMap(),emptyMap())
        val newProfile=p.copy(household="4")
        val newBase=base(newProfile)
        assertEquals(newBase,SavedWeekPlanner.restore(
            newProfile,emptyMap(),emptyMap(),newBase,saved))
        assertNotEquals(newBase.shopping,changed.shopping)
    }

    @Test fun pantryChangesRecalculateShoppingWithoutReplacingTheSelectedWeek() {
        val p=profile()
        val original=base(p)
        val selected = MealReplacement.alternatives(p,emptyMap(),original,0,1)
            .first { it.id != original.days[0].meals[1].recipe.id }
        val edited = RecipeBatchPlanner.apply(p,emptyMap(),original,0,1,
            selected.id,1,CookingEffort.ALL_OUT) as PlanningResult.Success
        val saved=SavedWeekPlanner.capture(edited,p,emptyMap(),emptyMap())
        val stockedIngredient=edited.shopping.first { it.grams > 0 }.ingredient.id
        val pantry=mapOf(stockedIngredient to 500_000)
        val freshBaseline=SevenDayPlanner.plan(p,emptyMap(),pantry)
            as PlanningResult.Success
        val restored=SavedWeekPlanner.restore(
            p,emptyMap(),pantry,freshBaseline,saved) as PlanningResult.Success

        assertEquals("Changing stock must preserve the user's selected meals",
            edited.days,restored.days)
        assertEquals("Purchases must be recalculated from the new stock",
            ShoppingAggregation.fromDays(edited.days,2,pantry),restored.shopping)
        assertNotEquals(edited.shopping,restored.shopping)
        assertEquals(0,restored.shopping.first { it.ingredient.id==stockedIngredient }.grams)
    }

    @Test fun tasteVoteChangesStillInvalidateSelections() {
        val p=profile()
        val saved=SavedWeekPlanner.capture(base(p),p,emptyMap(),emptyMap())
        val votes=mapOf("ramen" to TasteRating.DISLIKE)
        val voteBase=SevenDayPlanner.plan(p,votes)
        assertEquals(voteBase,SavedWeekPlanner.restore(
            p,votes,emptyMap(),voteBase,saved))
    }

    @Test fun invalidRecipeIdCannotSneakIntoAnExistingWeek() {
        val p=profile()
        val initial=base(p)
        val saved=SavedWeekPlanner.capture(initial,p,emptyMap(),emptyMap())
        val poisonedDay=saved.mealsByDay[0].toMutableList()
        poisonedDay[1]=poisonedDay[1].copy(recipeId="not_in_recipe_catalog")
        val rows=saved.mealsByDay.toMutableList()
        rows[0]=poisonedDay
        assertEquals(initial,SavedWeekPlanner.restore(p,emptyMap(),emptyMap(),
            initial,saved.copy(mealsByDay=rows)))
    }

    @Test fun corruptedBatchSpanAndScalingFailClosed() {
        val p=profile()
        val initial=base(p)
        val updated=RecipeBatchPlanner.apply(p,emptyMap(),initial,0,0,
            initial.days[0].meals[0].recipe.id,3,CookingEffort.ALL_OUT)
                as PlanningResult.Success
        val saved=SavedWeekPlanner.capture(updated,p,emptyMap(),emptyMap())
        val rows=saved.mealsByDay.toMutableList()
        rows[2]=rows[2].toMutableList().also {
            it[0]=it[0].copy(recipeId="fake",servings=200.0)
        }
        assertEquals(initial,SavedWeekPlanner.restore(p,emptyMap(),emptyMap(),
            initial,saved.copy(mealsByDay=rows)))
        val orphan=saved.mealsByDay.toMutableList()
        orphan[1]=orphan[1].toMutableList().also {
            it[0]=it[0].copy(batchStartDay=null)
        }
        assertEquals(initial,SavedWeekPlanner.restore(p,emptyMap(),emptyMap(),
            initial,saved.copy(mealsByDay=orphan)))
        val splitPin=saved.mealsByDay.toMutableList()
        splitPin[1]=splitPin[1].toMutableList().also {
            it[0]=it[0].copy(isPinned=true)
        }
        val splitPinResult=SavedWeekPlanner.restore(p,emptyMap(),emptyMap(),
            initial,saved.copy(mealsByDay=splitPin)) as PlanningResult.Success
        assertTrue(splitPinResult.warnings.any { it.contains("Закреплённое блюдо снято") })
    }

    @Test fun blockedMedicalRestrictionsCannotBeBypassedWithOldSavedPlan() {
        val p=profile()
        val initial = base(p)
        val saved=SavedWeekPlanner.capture(initial,p,emptyMap(),emptyMap())
        val allergic=p.copy(allergens="арахис")
        val blocked=SevenDayPlanner.plan(allergic)
        assertTrue(blocked is PlanningResult.Blocked)
        assertEquals(blocked,SavedWeekPlanner.restore(allergic,emptyMap(),
            emptyMap(),blocked,saved))
        val pinnedMeals = saved.mealsByDay.mapIndexed { day, meals ->
            if (day != 0) meals else meals.mapIndexed { slot, meal ->
                if (slot == 0) meal.copy(isPinned = true) else meal
            }
        }
        val pinnedResult = SavedWeekPlanner.restore(allergic, emptyMap(), emptyMap(),
            blocked, saved.copy(mealsByDay = pinnedMeals)) as PlanningResult.Blocked
        assertTrue(pinnedResult.reasons.any { it.contains("Закреплённое блюдо") })
    }

    @Test fun applianceSetOrderAcrossRestartsHasSameFingerprint() {
        val p=profile()
        val toolList=p.appliances.toList()
        val same=p.copy(appliances=toolList.reversed().toCollection(linkedSetOf()))
        assertEquals(SavedWeekPlanner.profileFingerprint(p,emptyMap(),emptyMap()),
            SavedWeekPlanner.profileFingerprint(same,emptyMap(),emptyMap()))
    }

    @Test fun changingOrderOfMapsDoesNotChangeProfileFingerprint() {
        val p=profile()
        val a=SavedWeekPlanner.profileFingerprint(p,
            linkedMapOf("ramen" to TasteRating.LIKE,"borsch" to TasteRating.OK),
            linkedMapOf("rice" to 500,"chicken" to 300))
        val b=SavedWeekPlanner.profileFingerprint(p,
            linkedMapOf("borsch" to TasteRating.OK,"ramen" to TasteRating.LIKE),
            linkedMapOf("chicken" to 300,"rice" to 500))
        assertEquals(a,b)
        assertEquals(64,a.length)
    }
}
