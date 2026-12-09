package com.foodplan.domain

import java.util.concurrent.CancellationException
import org.junit.Assert.*
import org.junit.Test

class BudgetWeekRefinerTest {
    private fun profile(budget:String) = FoodProfile(
        age="31",sex="Женский",heightCm="170",weightKg="70",
        budgetRub=budget,city="Санкт-Петербург",stores=setOf("Магнит"),
        cookingEffort=CookingEffort.INVOLVED,cookingMinutes="55",
        appliances=setOf("Плита","Кастрюля","Сковорода","Духовка")
    )
    private fun syntheticCatalog(): List<RetailerOffer> =
        OfflineRecipes.ingredients.values.map { ingredient ->
            // Fixtures are synthetic, NOT current prices.
            val packPrice=when(ingredient.id) {
                "salmon" -> 110000L
                "beef" -> 75000L
                "chicken" -> 30000L
                "turkey" -> 40000L
                "cod" -> 60000L
                "pork" -> 46000L
                "tofu" -> 23000L
                else -> 11000L
            }
            RetailerOffer(ingredient.id,"Магнит","Санкт-Петербург",
                (if (ingredient.id == "chicken") "Филе куриной грудки"
                    else ingredient.name.replace(" сухой","").replace(" сырое",""))+
                    " ${ingredient.packGrams}г",
                "https://magnit.ru/product/fixture-${ingredient.id}",
                ingredient.packGrams,packPrice,100000L,true,
                ListingAvailability.IN_STOCK,4.5,100)
        }
    @Test fun incompletePricingNeverClaimsBudgetIsMet() {
        val p=profile("25000")
        val initial=SevenDayPlanner.plan(p) as PlanningResult.Success
        val result=BudgetWeekRefiner.refine(initial,p,emptyMap(),emptyList(),
            "Магнит",110000L)
        assertEquals(BudgetWeekStatus.MISSING_PRICES,result.status)
        assertNull(result.basket.fitsBudget)
        assertEquals(0,result.numberOfMealChanges)
    }

    @Test fun groupedExactBudgetFlowsThroughThePricedWeekRefiner() {
        val p=profile("63 218")
        val initial=SevenDayPlanner.plan(p) as PlanningResult.Success
        val result=BudgetWeekRefiner.refine(initial,p,emptyMap(),syntheticCatalog(),
            "Магнит",110000L)

        assertTrue(result.basket.complete)
        assertEquals(6_321_800L,result.basket.budgetKopeks)
        assertNotNull(result.basket.fitsBudget)
        assertEquals(result.basket.fitsBudget == true,
            result.status == BudgetWeekStatus.WITHIN_BUDGET)
    }

    @Test fun budgetNeverExceededWhenDeclaredAffordable() {
        val p=profile("25000")
        val initial=SevenDayPlanner.plan(p) as PlanningResult.Success
        val result=BudgetWeekRefiner.refine(initial,p,emptyMap(),syntheticCatalog(),
            "Магнит",110000L)
        if(result.status==BudgetWeekStatus.WITHIN_BUDGET) {
            assertTrue(result.basket.estimatedTotalKopeks <= 2_500_000L)
            assertTrue(result.plan.days.size==7)
        }
        assertTrue(result.basket.items.all { it.packs>0 })
    }

    @Test fun tooSmallBudgetNeverGetsFakePass() {
        val p=profile("100")
        val initial=SevenDayPlanner.plan(p) as PlanningResult.Success
        val result=BudgetWeekRefiner.refine(initial,p,emptyMap(),syntheticCatalog(),
            "Магнит",110000L)
        assertNotEquals(BudgetWeekStatus.WITHIN_BUDGET,result.status)
    }
    @Test fun budget2500CannotPretendToFitOverpricedFullWeek() {
        val p=profile("2500")
        val initial=SevenDayPlanner.plan(p) as PlanningResult.Success
        val checked=BudgetWeekRefiner.refine(initial,p,emptyMap(),syntheticCatalog(),
            "Магнит",110000L)
        if (checked.status==BudgetWeekStatus.WITHIN_BUDGET) {
            assertTrue(checked.basket.estimatedTotalKopeks<=250000L)
        } else {
            assertTrue(checked.status in setOf(
                BudgetWeekStatus.OVER_BUDGET,BudgetWeekStatus.MISSING_PRICES))
        }
    }

    @Test fun generousBudgetSearchesBeyondFirstTwelveSimilarRecipeCandidates() {
        val p=profile("25000")
        val breakfast=OfflineRecipes.recipes.first { it.id=="breakfast_oats_apple_water" }
        val chicken=OfflineRecipes.recipes.first { it.id=="main_chicken_rice_broccoli_pan" }
        val days=(0..6).map { day ->
            PlannedDay(day,listOf(
                PlannedMeal(breakfast,1.0,OfflineRecipes.nutrition(breakfast)),
                PlannedMeal(chicken,1.0,OfflineRecipes.nutrition(chicken))
            ))
        }
        val initial=PlanningResult.Success(days,
            ShoppingAggregation.fromDays(days,p.household.toInt()),null,emptyList())
        val initialKinds=initial.days.flatMap { it.meals }
            .flatMap { it.recipe.ingredients }.map { it.id }
            .filter { it in setOf("chicken","turkey","beef","pork","cod","salmon","tofu") }.toSet()
        assertEquals(setOf("chicken"),initialKinds)
        val optimized=BudgetWeekRefiner.refine(initial,p,emptyMap(),syntheticCatalog(),
            "Магнит",110000L)
        assertEquals(BudgetWeekStatus.WITHIN_BUDGET,optimized.status)
        val optimizedKinds=optimized.plan.days.flatMap { it.meals }
            .flatMap { it.recipe.ingredients }.map { it.id }
            .filter { it in setOf("chicken","turkey","beef","pork","cod","salmon","tofu") }.toSet()
        assertTrue("With a generous budget, protein variety should grow",optimizedKinds.size>initialKinds.size)
        assertTrue(optimized.basket.estimatedTotalKopeks<=optimized.basket.budgetKopeks)
    }

    @Test fun identicalEvidenceProducesIdenticalMenusIndependentOfOfferOrdering() {
        val p=profile("25000")
        val initial=SevenDayPlanner.plan(p) as PlanningResult.Success
        val offers=syntheticCatalog()
        val forward=BudgetWeekRefiner.refine(initial,p,emptyMap(),offers,
            "Магнит",110000L)
        val reversed=BudgetWeekRefiner.refine(initial,p,emptyMap(),offers.reversed(),
            "Магнит",110000L)
        assertEquals(forward.status,reversed.status)
        assertEquals(forward.numberOfMealChanges,reversed.numberOfMealChanges)
        assertEquals(forward.plan.days,reversed.plan.days)
        assertEquals(forward.basket.items,reversed.basket.items)
    }

    @Test fun incompleteOverBudgetBasketCanReduceKnownSubtotalWithoutGrowingUnknownNeeds() {
        val p=profile("100")
        val breakfast=OfflineRecipes.recipes.first { it.id=="breakfast_oats_apple_water" }
        val chicken=OfflineRecipes.recipes.first { it.id=="main_chicken_rice_broccoli_pan" }
        val tofu=OfflineRecipes.recipes.first { it.id=="main_tofu_rice_broccoli_pan" }
        val days=(0..6).map { day ->
            val main=if(day==0) tofu else chicken
            PlannedDay(day,listOf(
                PlannedMeal(breakfast,1.0,OfflineRecipes.nutrition(breakfast)),
                PlannedMeal(main,1.0,OfflineRecipes.nutrition(main))
            ))
        }
        val initial=PlanningResult.Success(days,
            ShoppingAggregation.fromDays(days,p.household.toInt()),null,emptyList())
        val offers=syntheticCatalog().filterNot { it.ingredientId=="oil" }.map { offer ->
            offer.copy(priceKopeks=when(offer.ingredientId) {
                "chicken" -> 100_000L
                else -> 1_000L
            })
        }
        val before=BudgetBasketOptimizer.choose(initial.shopping,offers,p.city,"Магнит",
            100L,110000L)
        assertFalse(before.complete)
        assertEquals(false,before.fitsBudget)
        assertTrue(before.estimatedTotalKopeks>before.budgetKopeks)

        val result=BudgetWeekRefiner.refine(initial,p,emptyMap(),offers,"Магнит",110000L)
        assertTrue(result.numberOfMealChanges>0)
        assertTrue(result.basket.estimatedTotalKopeks<before.estimatedTotalKopeks)
        assertTrue(result.status in setOf(
            BudgetWeekStatus.MISSING_PRICES,BudgetWeekStatus.OVER_BUDGET))
        assertNotEquals(BudgetWeekStatus.WITHIN_BUDGET,result.status)

        val oldMissing=before.missingIngredientIds.toSet()
        val newMissing=result.basket.missingIngredientIds.toSet()
        assertTrue("A swap must not introduce an unpriced product",
            oldMissing.containsAll(newMissing))
        val oldUnknownGrams=initial.shopping.associate { it.ingredient.id to it.grams }
        val newUnknownGrams=result.plan.shopping.associate { it.ingredient.id to it.grams }
        newMissing.forEach { id ->
            assertTrue("A swap must not increase an unknown purchase need: $id",
                newUnknownGrams.getValue(id)<=oldUnknownGrams.getValue(id))
        }
    }

    @Test fun automaticOptimizerNeverRewritesExplicitMealChoicesEvenIfAboveBudget() {
        val p=profile("100")
        val original=SevenDayPlanner.plan(p) as PlanningResult.Success
        val lockedDays=original.days.map { day ->
            day.copy(meals=day.meals.map { meal ->
                meal.copy(selectedEffort=CookingEffort.INVOLVED)
            })
        }
        val locked=original.copy(days=lockedDays,
            shopping=ShoppingAggregation.fromDays(lockedDays,p.household.toInt()))
        val result=BudgetWeekRefiner.refine(locked,p,emptyMap(),
            syntheticCatalog(),"Магнит",110000L)
        assertEquals(0,result.numberOfMealChanges)
        assertEquals(locked.days,result.plan.days)
        assertNotEquals(BudgetWeekStatus.WITHIN_BUDGET,result.status)
    }

    @Test fun pinnedMealSelectionsAreNotRewrittenByAutomaticBudgetOptimization() {
        val p = profile("100")
        val original = SevenDayPlanner.plan(p) as PlanningResult.Success
        val unpinned = BudgetWeekRefiner.refine(original, p, emptyMap(),
            syntheticCatalog(), "Магнит", 110000L)
        assertTrue("This price profile should demonstrate an available optimizer swap",
            unpinned.numberOfMealChanges > 0)

        val pinnedDays = original.days.map { day ->
            day.copy(meals = day.meals.map { meal -> meal.copy(isPinned = true) })
        }
        val pinned = original.copy(days = pinnedDays,
            shopping = ShoppingAggregation.fromDays(pinnedDays, p.household.toInt()))
        val result = BudgetWeekRefiner.refine(pinned, p, emptyMap(),
            syntheticCatalog(), "Магнит", 110000L)

        assertEquals(0, result.numberOfMealChanges)
        assertEquals(pinned.days, result.plan.days)
        assertNotEquals(BudgetWeekStatus.WITHIN_BUDGET, result.status)
    }

    @Test fun explicitBatchIsNotSilentlyBrokenByGenerousBudgetDiversitySearch() {
        val p=profile("25000")
        val breakfast=OfflineRecipes.recipes.first { it.id=="breakfast_oats_apple_water" }
        val chicken=OfflineRecipes.recipes.first { it.id=="main_chicken_rice_broccoli_pan" }
        val days=(0..6).map { day ->
            PlannedDay(day,listOf(
                PlannedMeal(breakfast,1.0,OfflineRecipes.nutrition(breakfast)),
                PlannedMeal(chicken,1.0,OfflineRecipes.nutrition(chicken))
            ))
        }
        val original=PlanningResult.Success(days,
            ShoppingAggregation.fromDays(days,p.household.toInt()),null,emptyList())
        val batched=RecipeBatchPlanner.apply(p,emptyMap(),original,0,1,
            chicken.id,3,CookingEffort.INVOLVED) as PlanningResult.Success
        val refined=BudgetWeekRefiner.refine(batched,p,emptyMap(),
            syntheticCatalog(),"Магнит",110000L)
        (0..2).forEach { day ->
            assertEquals(chicken.id,refined.plan.days[day].meals[1].recipe.id)
            assertEquals(3,refined.plan.days[day].meals[1].batchDays)
            assertEquals(0,refined.plan.days[day].meals[1].batchStartDay)
            assertEquals(CookingEffort.INVOLVED,
                refined.plan.days[day].meals[1].selectedEffort)
        }
        assertTrue(refined.basket.estimatedTotalKopeks <= refined.basket.budgetKopeks ||
            refined.status != BudgetWeekStatus.WITHIN_BUDGET)
    }

    @Test fun freshUserPackagePricesCanChangeMenuAndRemainClearlyUserEstimates() {
        val p=profile("2500")
        val breakfast=OfflineRecipes.recipes.first { it.id=="breakfast_oats_apple_water" }
        val chicken=OfflineRecipes.recipes.first { it.id=="main_chicken_rice_broccoli_pan" }
        val days=(0..6).map { day ->
            PlannedDay(day,listOf(
                PlannedMeal(breakfast,1.0,OfflineRecipes.nutrition(breakfast)),
                PlannedMeal(chicken,1.0,OfflineRecipes.nutrition(chicken))
            ))
        }
        val initial=PlanningResult.Success(days,
            ShoppingAggregation.fromDays(days,p.household.toInt()),null,emptyList())
        val packGrams=OfflineRecipes.ingredients.values
            .filterNot { it.id in setOf("banana","egg","oil","chickpeas") }
            .associate { it.id to it.packGrams }
        val manualPrices=packGrams.keys.associateWith { id ->
            if (id=="chicken") 150_000L else 100L
        }
        val nonComparableOffers=syntheticCatalog().filter {
            it.ingredientId in setOf("banana","egg","oil","chickpeas")
        }

        val result=BudgetWeekRefiner.refine(
            initial,p,emptyMap(),nonComparableOffers,"Магнит",110_000L,
            manualPriceKopeksByIngredient=manualPrices,
            manualPackGramsByIngredient=packGrams
        )

        assertTrue("Fresh user costs above budget should cause safe meal alternatives; " +
            "changes=${result.numberOfMealChanges}, status=${result.status}, " +
            "knownTotal=${result.basket.estimatedTotalKopeks}, " +
            "missing=${result.basket.missingIngredientIds}",
            result.numberOfMealChanges>0)
        assertTrue(result.basket.items.any { it.priceSource==BasketPriceSource.USER_ENTERED })
        assertFalse("A basket containing user estimates cannot confirm stock",
            result.basket.stockConfirmed)
        assertNotEquals(BudgetWeekStatus.MISSING_PRICES,result.status)
        assertNotEquals("A user estimate must not be presented as retailer evidence",
            "https://magnit.ru/product/fixture-chicken",
            result.basket.items.firstOrNull { it.ingredientId=="chicken" }?.productUrl)
    }

    @Test fun cancellationDuringBudgetCandidateSearchIsPropagated() {
        val p = profile("100")
        val initial = SevenDayPlanner.plan(p) as PlanningResult.Success
        val cancellation = CancellationException("stop budget search")
        var checks = 0

        var observed: CancellationException? = null
        try {
            BudgetWeekRefiner.refine(
                initial, p, emptyMap(), syntheticCatalog(), "Магнит", 110000L,
                checkCancellation = {
                    checks++
                    if (checks == 12) throw cancellation
                }
            )
        } catch (failure: CancellationException) {
            observed = failure
        }

        assertSame(cancellation, observed)
        assertEquals(12, checks)
    }

    @Test fun applyingAnAlreadyRankedAlternativePreservesReplacementResults() {
        val p = profile("25000")
        val initial = SevenDayPlanner.plan(p) as PlanningResult.Success
        val candidate = MealReplacement.alternatives(
            p, emptyMap(), initial, 0, 0, maxResults = OfflineRecipes.recipes.size
        ).first()

        val ordinary = MealReplacement.replace(
            p, emptyMap(), initial, 0, 0, candidate.id
        )
        val reused = MealReplacement.replaceRankedAlternative(
            p, emptyMap(), initial, 0, 0, candidate
        )

        assertEquals(ordinary, reused)
    }
}
