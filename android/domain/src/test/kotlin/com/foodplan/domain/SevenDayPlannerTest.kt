package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class SevenDayPlannerTest {
    private fun profile() = FoodProfile(
        sex="Женский", age="30", heightCm="165", weightKg="65", activity="Умеренная",
        goal="Поддержание", budgetRub="5000", city="Санкт-Петербург",
        stores=setOf("Пятёрочка"), diet="Всеядный", mealsPerDay="3", cookingMinutes="55",
        cookingEffort=CookingEffort.INVOLVED,
        appliances=setOf("Плита","Духовка","Сковорода","Кастрюля")
    )
    @Test fun catalogueSeparates200GeneratedPrototypesFrom24AuthoredDrafts() {
        assertEquals(200, OfflineRecipes.generatedPrototypes.size)
        assertEquals(150,OfflineRecipes.curatedDrafts.size)
        assertEquals(350,OfflineRecipes.recipes.size)
        assertEquals(350,OfflineRecipes.recipes.map { it.id }.toSet().size)
        assertTrue(OfflineRecipes.recipes.none { it.nutritionVerified })
        assertTrue(OfflineRecipes.recipes.all { OfflineRecipes.nutrition(it).kcal > 0.0 })
    }
    @Test fun endToEndSevenDaysAndShoppingPacks() {
        val result = SevenDayPlanner.plan(profile(), mapOf("chicken_katsu" to TasteRating.LIKE))
        assertTrue(result is PlanningResult.Success)
        val success = result as PlanningResult.Success
        assertEquals(7, success.days.size)
        assertEquals(21, success.days.sumOf { it.meals.size })
        assertTrue(success.shopping.isNotEmpty())
        assertTrue(success.shopping.all { it.packsToBuy > 0 &&
            it.purchaseGrams >= it.grams })
        assertTrue(success.days.all { it.nutrition.kcal > 0 })
        assertTrue(success.warnings.any { it.contains("Стоимость не подтверждена") })
    }
    @Test fun allergyConstrainedPlannerRefusesToClaimSafetyWithoutSkuLabels() {
        val outcome = SevenDayPlanner.plan(profile().copy(allergens="рыба, соя"))
        assertTrue(outcome is PlanningResult.Blocked)
        val reasons = (outcome as PlanningResult.Blocked).reasons
        assertTrue(reasons.any { it.contains("следы аллергенов") })
    }
    @Test fun unknownAllergenFailsClosed() {
        val result = SevenDayPlanner.plan(profile().copy(allergens="продукт неизвестного состава"))
        assertTrue(result is PlanningResult.Blocked)
    }
    @Test fun unknownIntoleranceFailsClosed() {
        val result = SevenDayPlanner.plan(profile().copy(
            foodPortrait = FoodPortrait(restrictions = StrictFoodRestrictions(
                intoleranceTerms = setOf("непонятный продукт")
            ))
        ))
        assertTrue(result is PlanningResult.Blocked)
    }
    @Test fun noAppliancesOnlyChoosesActualNoCookRecipes() {
        val result = SevenDayPlanner.plan(profile().copy(appliances=emptySet()))
        assertTrue(result is PlanningResult.Success)
        val meals=(result as PlanningResult.Success).days.flatMap { it.meals }
        assertTrue(meals.isNotEmpty())
        assertTrue(meals.all { it.recipe.preparation.requiredEquipment.isEmpty() })
    }
    @Test fun veganWeekNeverContainsAnimalProtein() {
        val result = SevenDayPlanner.plan(profile().copy(diet="Веганский"))
        assertTrue(result is PlanningResult.Success)
        val recipes = (result as PlanningResult.Success).days.flatMap { it.meals }.map { it.recipe }
        assertTrue(recipes.all { "Веганский" in OfflineRecipes.diets(it) })
    }
    @Test fun noAgeBasedDietAdviceForMinors() {
        val result = SevenDayPlanner.plan(profile().copy(age="14"))
        assertTrue(result is PlanningResult.Blocked)
    }
    @Test fun pantryDeductedFromPurchase() {
        val noPantry = SevenDayPlanner.plan(profile()) as PlanningResult.Success
        val withPantry = SevenDayPlanner.plan(profile(), emptyMap(), mapOf("rice" to 5000)) as PlanningResult.Success
        assertTrue(withPantry.shopping.none { it.ingredient.id=="rice" && it.packsToBuy>0 })
        assertTrue(withPantry.shopping.sumOf { it.grams } <= noPantry.shopping.sumOf { it.grams })
    }
    @Test fun noFakeCaloriesIfSexNotSpecified() {
        val result = SevenDayPlanner.plan(profile().copy(sex="Не указывать")) as PlanningResult.Success
        assertNull(result.calorieTargetEstimate)
    }
    @Test fun wholeHouseholdScalesBasketNotPerPersonCalories() {
        val single = SevenDayPlanner.plan(profile()) as PlanningResult.Success
        val household = SevenDayPlanner.plan(profile().copy(household="3")) as PlanningResult.Success
        assertEquals(single.days[0].nutrition.kcal, household.days[0].nutrition.kcal, 0.001)
        assertEquals(single.shopping.map { it.ingredient.id }.toSet(),
            household.shopping.map { it.ingredient.id }.toSet())
        // Individual ingredient amounts are rounded up to whole grams.
        // ceil(3*x) may differ from 3*ceil(x) by up to 2 g per ingredient.
        for (item in single.shopping) {
            val family = household.shopping.first { it.ingredient.id == item.ingredient.id }
            assertTrue(kotlin.math.abs(family.grams - item.grams * 3) <= 2)
        }
    }
    @Test fun realWeekMacroOptimizationPreservesSevenDaysAndCanonicalBasket() {
        // Real catalog and production planner, not hand-picked recipes.
        val p = M3ActualWeekExport.fixtureProfile()
        val planned = SevenDayPlanner.plan(p) as PlanningResult.Success
        assertEquals(7, planned.days.size)
        assertEquals(21, planned.days.sumOf { it.meals.size })
        assertEquals(
            ShoppingAggregation.fromDays(planned.days, p.household.toInt()),
            planned.shopping
        )
        val target = requireNotNull(planned.calorieTargetEstimate)
        for (day in planned.days) {
            val rawKcal = day.meals.sumOf { OfflineRecipes.nutrition(it.recipe).kcal }
            assertTrue(rawKcal > 0.0)
            val intendedScale = target / rawKcal
            val allowedScale = intendedScale.coerceIn(0.75, 2.5)
            assertEquals(rawKcal * allowedScale, day.nutrition.kcal, 0.01)
            // Reference proportions remain a diagnostic, NOT nutrient
            // adequacy or validated restaurant/retailer labels.
            val points = MacroBalanceChooser.outsideReferencePoints(day.nutrition)
            assertNotNull(points)
            assertTrue("Macro reference regression on day ${day.index + 1}: $points",
                points!! < 0.01)
        }
        assertTrue(planned.warnings.any { it.contains("предварительные") })
    }

    @Test fun plannerWarnsWhenBoundedPortionsCannotMeetCalculatedEnergyEstimate() {
        val p = profile().copy(
            age = "30", heightCm = "250", weightKg = "400",
            activity = "Очень высокая", goal = "Набор массы"
        )
        val planned = SevenDayPlanner.plan(p) as PlanningResult.Success
        val target = requireNotNull(planned.calorieTargetEstimate)
        val unreachableDay = planned.days.first {
            kotlin.math.abs(it.nutrition.kcal - target) > 1.0
        }

        assertTrue(planned.warnings.any {
            it.contains("День ${unreachableDay.index + 1}") &&
                it.contains("расчётного ориентира") &&
                it.contains("ккал")
        })
    }

    @Test fun macroOptimizationNeverOverridesVeganDietOrDislikedIngredients() {
        val p = profile().copy(
            diet = "Веганский", disliked = "курица, рис",
            budgetRub = "356"
        )
        val votes = mapOf(
            "buckwheat_chicken" to TasteRating.LIKE,
            "chicken_soup_v2" to TasteRating.LIKE,
            "rice_vegetables_v2" to TasteRating.LIKE
        )
        val result = SevenDayPlanner.plan(p, votes) as PlanningResult.Success
        assertEquals(21, result.days.sumOf { it.meals.size })
        assertTrue(result.days.flatMap { it.meals }.all { meal ->
            "Веганский" in OfflineRecipes.diets(meal.recipe) &&
                meal.recipe.ingredients.none { it.id == "chicken" || it.id == "rice" }
        })
        assertEquals(result.shopping,
            ShoppingAggregation.fromDays(result.days, p.household.toInt()))
    }

    @Test fun catalogueTasteTagsUseSurveyVocabulary() {
        assertTrue(OfflineRecipes.recipes.any { "курица" in it.tags })
        assertTrue(OfflineRecipes.recipes.any { "рис" in it.tags })
        assertTrue(OfflineRecipes.recipes.any { "гречка" in it.tags })
    }

    @Test fun russianDislikedFoodsActuallyExcludeRealIngredients() {
        val outcome = SevenDayPlanner.plan(profile().copy(disliked="курица, рис"))
        assertTrue(outcome is PlanningResult.Success)
        val meals = (outcome as PlanningResult.Success).days.flatMap { it.meals }
        assertTrue(meals.none { meal ->
            meal.recipe.ingredients.any { it.id == "chicken" || it.id == "rice" }
        })
    }
    @Test fun ambiguousDislikeDoesNotGetSilentlyIgnored() {
        assertTrue(SevenDayPlanner.plan(profile().copy(disliked="неизвестный овощ")) is PlanningResult.Blocked)
    }

    @Test fun explicitDailyCalorieTargetOverridesAnthropometricEstimate() {
        val result = SevenDayPlanner.plan(profile().copy(
            foodPortrait = FoodPortrait(
                nutritionTargets = NutritionTargets(caloriesKcal = 1777)
            )
        )) as PlanningResult.Success
        assertEquals(1777, result.calorieTargetEstimate)
        assertTrue(kotlin.math.abs(result.days.first().nutrition.kcal - 1777) < 2)
    }
    @Test fun unmetPersonalMacroTargetIsShownAsAnEstimate() {
        val result = SevenDayPlanner.plan(profile().copy(
            foodPortrait = FoodPortrait(
                nutritionTargets = NutritionTargets(proteinGrams = 400)
            )
        )) as PlanningResult.Success
        assertTrue(result.warnings.any { it.contains("вашей цели 400 г") })
    }

    @Test fun flexiblePortraitPreferencesInfluenceRealSevenDayMenu() {
        val ordinary = SevenDayPlanner.plan(profile()) as PlanningResult.Success
        val preferenceTags = setOf("итальянская", "пряное", "запечённое")
        val profileWithPreferences = profile().copy(foodPortrait = FoodPortrait(
            preferences = FoodPreferences(
                cuisineTags = setOf("итальянская"),
                tasteTags = setOf("пряное"),
                cookingMethodTags = setOf("запечённое")
            )
        ))
        val personalized = SevenDayPlanner.plan(profileWithPreferences) as PlanningResult.Success

        assertEquals(7, personalized.days.size)
        assertEquals(21, personalized.days.sumOf { it.meals.size })
        val ordinaryPreferenceMatches = ordinary.days.flatMap { it.meals }.sumOf { meal ->
            meal.recipe.tags.count { it in preferenceTags }
        }
        val personalizedPreferenceMatches = personalized.days.flatMap { it.meals }.sumOf { meal ->
            meal.recipe.tags.count { it in preferenceTags }
        }
        assertTrue("The seven-day planner must select at least as many recipes matching " +
            "the user's cuisine, taste and cooking method preferences",
            personalizedPreferenceMatches > ordinaryPreferenceMatches)
        assertEquals(ShoppingAggregation.fromDays(
            personalized.days, profileWithPreferences.household.toInt()), personalized.shopping)
    }

    @Test fun personalMacroTargetChangesRecipeSelectionInTheRealWeekPlanner() {
        val ordinary = SevenDayPlanner.plan(profile()) as PlanningResult.Success
        val lowProteinTargetProfile = profile().copy(foodPortrait = FoodPortrait(
            nutritionTargets = NutritionTargets(proteinGrams = 1)
        ))
        val lowerProtein = SevenDayPlanner.plan(lowProteinTargetProfile) as PlanningResult.Success

        assertEquals(7, lowerProtein.days.size)
        assertEquals(21, lowerProtein.days.sumOf { it.meals.size })
        assertNotEquals("A personal macro target must reach production recipe selection",
            ordinary.days.flatMap { it.meals }.map { it.recipe.id },
            lowerProtein.days.flatMap { it.meals }.map { it.recipe.id })
        val ordinaryAverageProtein = ordinary.days.map { it.nutrition.protein }.average()
        val targetAverageProtein = lowerProtein.days.map { it.nutrition.protein }.average()
        assertTrue("The menu should move toward the user's lower-protein target",
            targetAverageProtein < ordinaryAverageProtein)
        assertEquals(ShoppingAggregation.fromDays(
            lowerProtein.days, lowProteinTargetProfile.household.toInt()), lowerProtein.shopping)
        assertTrue(lowerProtein.warnings.any { it.contains("вашей цели 1 г") })
    }

}
