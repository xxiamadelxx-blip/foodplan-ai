package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class LimitedBudgetFoodPlannerTest {
    private fun profile(budget:String="100")=FoodProfile(
        sex="Женский",age="30",heightCm="165",weightKg="65",budgetRub=budget,
        city="Санкт-Петербург",stores=setOf("Магнит")
    )
    private fun offer(id:String,price:Long,grams:Int,name:String,
                      availability:ListingAvailability=ListingAvailability.IN_STOCK,
                      city:String="Санкт-Петербург",
                      timestamp:Long=100_000L): RetailerOffer =
        RetailerOffer(id,"Магнит",city,name,
            "https://magnit.ru/product/synthetic-$id",grams,price,timestamp,true,
            availability,null,null)
    private val potato=offer("potato",10_000L,2000,"Картофель 2 кг")
    private val chicken=offer("chicken",11_000L,800,"Филе куриной грудки 800 г")

    private fun need(id: String, grams: Int) = ShoppingNeed(
        OfflineRecipes.ingredients.getValue(id), grams, 1
    )
    @Test fun oneHundredRublesCanBuyOnlyAnActuallyPricedPackWithoutPretendingToFeedThreeDays() {
        val r=LimitedBudgetFoodPlanner.choose(profile(),"Магнит",
            listOf(potato,chicken),emptyMap(),110_000L,2000)
        assertEquals(LimitedFoodStatus.PARTIAL_AFFORDABLE_FOOD,r.status)
        assertEquals(10_000L,r.spentKopeks)
        assertTrue(r.spentKopeks<=r.budgetKopeks)
        assertEquals(listOf("potato"),r.lines.map { it.ingredientId })
        assertEquals(1540.0,r.totalNutritionEstimate.kcal,0.001)
        assertEquals(41.0,r.totalNutritionEstimate.protein,0.001)
        assertEquals(1.8,r.totalNutritionEstimate.fat,0.001)
        assertEquals(349.8,r.totalNutritionEstimate.carbs,0.001)
        assertEquals(0.77,r.equivalentDaysByCalories!!,0.0001)
        assertEquals(12_460.0,r.remainingWeekEnergyGapKcal!!,0.0001)
        assertEquals(setOf(LimitedFoodGroup.PROTEIN,LimitedFoodGroup.VEGETABLES),
            r.missingFoodGroups)
        assertTrue(r.warnings.any { it.contains("не полноценный рацион") })
    }
    @Test fun unknownAndStalePricesNeverProduceInvented100RublePotatoes() {
        val missing=LimitedBudgetFoodPlanner.choose(profile(),"Магнит",
            emptyList(),emptyMap(),110_000L,2000)
        assertEquals(LimitedFoodStatus.NO_RELIABLE_PRICES,missing.status)
        assertTrue(missing.lines.isEmpty())
        assertNull(missing.equivalentDaysByCalories)
        val stale=LimitedBudgetFoodPlanner.choose(profile(),"Магнит",
            listOf(potato.copy(observedAtEpochMs=1L)),emptyMap(),
            RetailerBasketPricing.MAX_OFFER_AGE_MS+200_000L,2000)
        assertEquals(LimitedFoodStatus.NO_RELIABLE_PRICES,stale.status)
    }
    @Test fun expensiveFullPackCannotBeSilentlySplitIntoFractions() {
        val r=LimitedBudgetFoodPlanner.choose(profile(),"Магнит",
            listOf(potato.copy(priceKopeks=10_001L)),emptyMap(),110_000L,2000)
        assertEquals(LimitedFoodStatus.NOTHING_AFFORDABLE,r.status)
        assertEquals(0L,r.spentKopeks)
    }
    @Test fun exactBudgetLike356And63218IsPreserved() {
        for(amount in listOf(100,356,63_218,100_000)){
            assertEquals(amount,WeeklyBudget.parse("$amount"))
        }
        assertNull(WeeklyBudget.parse("99"))
        assertNull(WeeklyBudget.parse("100001"))
        assertNull(WeeklyBudget.parse("356.2"))
        val r=LimitedBudgetFoodPlanner.choose(profile("356"),"Магнит",
            listOf(potato,chicken),emptyMap(),110_000L,2000)
        assertEquals(35_600L,r.budgetKopeks)
        assertTrue(r.spentKopeks<=35_600L)
    }

    @Test fun partialBasketUsesRemainingBudgetForTheBestRawEnergyValue() {
        val rice = offer("rice", 5_000L, 900, "Рис длиннозёрный 900 г")
        val pasta = offer("pasta", 4_000L, 450, "Макароны 450 г")

        val result = LimitedBudgetFoodPlanner.choose(
            profile("100"), "Магнит", listOf(rice, pasta), emptyMap(),
            110_000L, 2_000
        )

        assertEquals(LimitedFoodStatus.PARTIAL_AFFORDABLE_FOOD, result.status)
        assertEquals(10_000L, result.spentKopeks)
        assertEquals(listOf("rice"), result.lines.map { it.ingredientId })
        assertEquals(2, result.lines.single().packages)
        assertEquals(6_456.69, result.totalNutritionEstimate.kcal, 0.001)
        assertTrue(result.warnings.any { it.contains("не полноценный рацион") })
    }

    @Test fun hundredRublesMustNotBuyConflictingSameSkuPrice() {
        val suspicious = potato.copy(priceKopeks = 100L, observedAtEpochMs = 105_000L)
        val result = LimitedBudgetFoodPlanner.choose(
            profile(), "Магнит", listOf(potato, suspicious),
            emptyMap(), 110_000L, 2_000
        )
        assertEquals(LimitedFoodStatus.NO_RELIABLE_PRICES, result.status)
        assertEquals(0L, result.spentKopeks)
        assertTrue(result.lines.isEmpty())
        val manuallyTyped = LimitedBudgetFoodPlanner.choose(
            profile(), "Магнит", listOf(potato, suspicious),
            mapOf("potato" to 10_000L), 110_000L, 2_000
        )
        assertEquals(LimitedFoodStatus.PARTIAL_AFFORDABLE_FOOD, manuallyTyped.status)
        assertEquals(LimitedPriceOrigin.MANUALLY_ENTERED,
            manuallyTyped.lines.single().origin)
        assertEquals(ListingAvailability.UNKNOWN, manuallyTyped.lines.single().availability)
    }

    @Test fun typedPriceIsNeverMisrepresentedAsObservedShopPrice() {
        val r=LimitedBudgetFoodPlanner.choose(profile(),"Магнит",emptyList(),
            mapOf("potato" to 10_000L),110_000L,2000)
        assertEquals(LimitedFoodStatus.PARTIAL_AFFORDABLE_FOOD,r.status)
        assertEquals(LimitedPriceOrigin.MANUALLY_ENTERED,r.lines.single().origin)
        assertEquals(ListingAvailability.UNKNOWN,r.lines.single().availability)
    }
    @Test fun allergiesAndDislikedFoodsStayFailClosedEvenUnderExtremeBudget() {
        val allergy=LimitedBudgetFoodPlanner.choose(profile().copy(allergens="молоко"),
            "Магнит",listOf(potato),emptyMap(),110_000L,2000)
        assertEquals(LimitedFoodStatus.BLOCKED_SAFETY_RESTRICTIONS,allergy.status)
        assertTrue(allergy.lines.isEmpty())
        val dislikes=LimitedBudgetFoodPlanner.choose(profile().copy(disliked="картофель"),
            "Магнит",listOf(potato),emptyMap(),110_000L,2000)
        assertEquals(LimitedFoodStatus.NO_RELIABLE_PRICES,dislikes.status)
    }
    @Test fun religiousFoodRulesNeverBypassVerificationWith100RublesOrLargeBudget() {
        for (diet in listOf("Халяль", "Кошерное", "Постное", "НЕИЗВЕСТНЫЙ_ТИП")) {
            for (amount in listOf("100", "63218")) {
                val result = LimitedBudgetFoodPlanner.choose(
                    profile(amount).copy(diet = diet), "Магнит",
                    listOf(potato, chicken), mapOf("potato" to 1000L),
                    110_000L, 2000
                )
                assertEquals("$diet / $amount",
                    LimitedFoodStatus.BLOCKED_SAFETY_RESTRICTIONS, result.status)
                assertEquals(0L, result.spentKopeks)
                assertTrue(result.lines.isEmpty())
                assertTrue(result.warnings.any { it.contains("подтверждение состава") })
            }
        }
    }

    @Test fun veganChoiceExcludesMeatAndOutOfStockItemsNeverPurchased() {
        val r=LimitedBudgetFoodPlanner.choose(profile("356").copy(diet="Веганский"),
            "Магнит",listOf(chicken,potato.copy(
                availability=ListingAvailability.OUT_OF_STOCK)),emptyMap(),110_000L,2000)
        assertEquals(LimitedFoodStatus.NO_RELIABLE_PRICES,r.status)
        assertTrue(r.lines.isEmpty())
    }

    @Test fun coverageNamesOnlyGroupsAbsentFromActuallySelectedPricedPackages() {
        val result=LimitedBudgetFoodPlanner.choose(profile("356"),"Магнит",
            listOf(potato,chicken),emptyMap(),110_000L,2000)

        assertEquals(LimitedFoodStatus.PARTIAL_AFFORDABLE_FOOD,result.status)
        assertTrue(result.lines.any { it.ingredientId == "potato" })
        assertTrue(result.lines.any { it.ingredientId == "chicken" })
        assertEquals(setOf(LimitedFoodGroup.VEGETABLES),result.missingFoodGroups)
        assertTrue(result.warnings.any { it.contains("не полноценный рацион") })
    }

    @Test fun noCoverageGroupIsReportedWhenEveryListedGroupHasAnActuallyPricedPack() {
        val carrot=offer("carrot",8_000L,500,"Морковь 500 г")
        val result=LimitedBudgetFoodPlanner.choose(profile("356"),"Магнит",
            listOf(potato,chicken,carrot),emptyMap(),110_000L,2000)

        assertEquals(LimitedFoodStatus.PARTIAL_AFFORDABLE_FOOD,result.status)
        assertTrue(result.lines.any { it.ingredientId == "potato" })
        assertTrue(result.lines.any { it.ingredientId == "chicken" })
        assertTrue(result.lines.any { it.ingredientId == "carrot" })
        assertTrue(result.missingFoodGroups.isEmpty())
    }

    @Test fun partialBasketReportsSpecificWeeklyNeedGapsWithoutOverclaimingAffordability() {
        val result = LimitedBudgetFoodPlanner.choose(
            profile(), "Магнит", listOf(
                potato.copy(packGrams = 1000, productName = "Картофель 1 кг"),
                chicken
            ), emptyMap(), 110_000L, 2_000,
            plannedNeeds = listOf(
                need("potato", 1_400),
                need("chicken", 350),
                need("rice", 600),
                need("egg", 120)
            )
        )

        val gaps = result.uncoveredWeeklyNeeds.associateBy { it.ingredientId }
        assertEquals(setOf("potato", "chicken", "rice", "egg"), gaps.keys)
        assertEquals(400, gaps.getValue("potato").uncoveredGrams)
        assertEquals(LimitedFoodNeedGapReason.NOT_IN_PARTIAL_BASKET,
            gaps.getValue("potato").reason)
        assertEquals(LimitedFoodNeedGapReason.NOT_IN_PARTIAL_BASKET,
            gaps.getValue("chicken").reason)
        assertEquals(LimitedFoodNeedGapReason.NO_CURRENT_PRICE_OR_PACKAGE,
            gaps.getValue("rice").reason)
        assertEquals(LimitedFoodNeedGapReason.PURCHASE_UNIT_NOT_COMPARABLE,
            gaps.getValue("egg").reason)
        assertEquals("Яйца", gaps.getValue("egg").displayName)
        assertTrue(result.warnings.any { it.contains("не полноценный рацион") })
    }

    @Test fun manualPriceAloneDoesNotProveHowManyWeeklyGramsThePackCovers() {
        val result = LimitedBudgetFoodPlanner.choose(
            profile(), "Магнит", emptyList(), mapOf("potato" to 10_000L),
            110_000L, 2_000, plannedNeeds = listOf(need("potato", 800))
        )

        val gap = result.uncoveredWeeklyNeeds.single()
        assertEquals(LimitedFoodNeedGapReason.PACKAGE_QUANTITY_UNKNOWN, gap.reason)
        assertEquals(0, gap.coveredGrams)
        assertEquals(800, gap.uncoveredGrams)
    }

    @Test fun cannedChickpeasWithBrineDoNotCountAsDrainedGramsOrNutrition() {
        val result = LimitedBudgetFoodPlanner.choose(
            profile("200"), "Магнит", listOf(
                potato,
                offer("chickpeas", 5_000L, 400, "Нут Green Ribbon 400г")
            ), emptyMap(), 110_000L, 2_000,
            plannedNeeds = listOf(need("chickpeas", 240))
        )

        assertFalse(result.lines.any { it.ingredientId == "chickpeas" })
        assertEquals(LimitedFoodNeedGapReason.PURCHASE_UNIT_NOT_COMPARABLE,
            result.uncoveredWeeklyNeeds.single().reason)
        val safeKcal = result.lines.filter { it.ingredientId != "chickpeas" }.sumOf { line ->
            OfflineRecipes.ingredients.getValue(line.ingredientId).kcal100 *
                line.packageGrams * line.packages / 100.0
        }
        assertEquals(safeKcal, result.totalNutritionEstimate.kcal, 0.001)
    }
}
