package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class BudgetBasketOptimizerTest {
    private val rice=OfflineRecipes.ingredients.getValue("rice")
    private val chicken=OfflineRecipes.ingredients.getValue("chicken")
    private val groceries=listOf(ShoppingNeed(rice,1000,2),
        ShoppingNeed(chicken,800,1))
    private fun offer(id:String,sku:String,pack:Int,price:Long,stars:Double?,reviews:Int?,
        city:String="Санкт-Петербург",availability:ListingAvailability=ListingAvailability.IN_STOCK)=
        RetailerOffer(id,"Магнит",city,
            if(id=="rice") "Рис $sku ${pack}г" else "Филе куриной грудки $sku ${pack}г",
            "https://magnit.ru/product/$sku",pack,price,100000L,
            true,availability,stars,reviews)

    @Test fun weekly2500ChoosesAffordableWhile25000UsesBetterReviewedVariants() {
        // Fictional fixture. Prices/reviews here are NOT real quotes.
        val data=listOf(
            offer("rice","budget-rice",500,30000,3.7,300),
            offer("rice","premium-rice",1000,135000,4.9,600),
            offer("chicken","budget-chicken",800,150000,4.0,200),
            offer("chicken","premium-chicken",800,500000,4.9,1000)
        )
        val low=BudgetBasketOptimizer.choose(groceries,data,"Санкт-Петербург","Магнит",2500,110000L)
        val high=BudgetBasketOptimizer.choose(groceries,data,"Санкт-Петербург","Магнит",25000,110000L)
        assertEquals(true,low.fitsBudget)
        assertEquals(true,high.fitsBudget)
        assertEquals(0,low.budgetResponsiveUpgrades)
        assertTrue(high.budgetResponsiveUpgrades > low.budgetResponsiveUpgrades)
        assertTrue(high.estimatedTotalKopeks > low.estimatedTotalKopeks)
        assertTrue(high.estimatedTotalKopeks < high.budgetKopeks)
        assertEquals(groceries.size,low.items.size)
        assertEquals(groceries.size,high.items.size)
    }

    @Test fun expensiveBadlyRatedOfferIsNotForcedOnBigBudget() {
        val input=listOf(offer("rice","cheap-good",1000,17000,4.8,300),
            offer("rice","bad-expensive",1000,90000,3.0,400))
        val result=BudgetBasketOptimizer.choose(listOf(groceries.first()),
            input,"Санкт-Петербург","Магнит",25000,110000L)
        assertTrue(result.items.single().productUrl.orEmpty().endsWith("cheap-good"))
        assertEquals(17000L,result.estimatedTotalKopeks)
    }

    @Test fun impossible2500MustReturnOverBudgetAndNotDropIngredient() {
        val costly=listOf(offer("rice","costly-rice",1000,120000,4.9,300),
            offer("chicken","costly-chicken",800,200000,4.9,300))
        val r=BudgetBasketOptimizer.choose(groceries,costly,
            "Санкт-Петербург","Магнит",2500,110000L)
        assertEquals(false,r.fitsBudget)
        assertEquals(2,r.items.size)
        assertEquals(320000L,r.cheapestCompleteBasketKopeks)
    }

    @Test fun remoteCityPriceDoesNotMakeIncompleteFoodBasketComplete() {
        val result=BudgetBasketOptimizer.choose(groceries,
            listOf(offer("rice","r",1000,15000,4.9,200,city="Москва")),
            "Санкт-Петербург","Магнит",25000,110000L)
        assertEquals(listOf("chicken"),result.missingIngredientIds)
        assertNull(result.fitsBudget)
    }

    @Test fun outOfStockMustNotBePickedAndUnknownStockNotConfirmed() {
        val input=listOf(
            offer("rice","sold-out",1000,10000,5.0,200,availability=ListingAvailability.OUT_OF_STOCK),
            offer("rice","uncertain",1000,20000,4.5,250,availability=ListingAvailability.UNKNOWN)
        )
        val r=BudgetBasketOptimizer.choose(listOf(groceries.first()),input,
            "Санкт-Петербург","Магнит",25000,110000L)
        assertEquals("Рис uncertain 1000г",r.items.single().productName)
        assertFalse(r.stockConfirmed)
        assertEquals(true,r.fitsBudget) // indicative price only, not verified store stock
    }

    @Test fun incompleteBasketNeverClaimsAllRequiredProductsInStock() {
        val onePriced = BudgetBasketOptimizer.choose(
            groceries, listOf(offer("rice", "rice", 1000, 17000, 4.8, 200)),
            "Санкт-Петербург", "Магнит", 63218, 110000L
        )
        assertEquals(listOf("chicken"), onePriced.missingIngredientIds)
        assertEquals(1, onePriced.items.size)
        assertFalse(onePriced.stockConfirmed)
        assertNull(onePriced.fitsBudget)
        assertNull(onePriced.cheapestCompleteBasketKopeks)

        val noPrices = BudgetBasketOptimizer.choose(
            groceries, emptyList(), "Санкт-Петербург", "Магнит", 100, 110000L
        )
        assertEquals(2, noPrices.missingIngredientIds.size)
        assertTrue(noPrices.items.isEmpty())
        assertFalse(noPrices.stockConfirmed)
        assertNull(noPrices.fitsBudget)
    }

    @Test fun knownPricedSubsetAboveBudgetProvesIncompleteBasketCannotFit() {
        val onlyRice = offer("rice", "known-rice", 1000, 30_000L, 4.8, 200)
        val result = BudgetBasketOptimizer.choose(
            groceries, listOf(onlyRice), "Санкт-Петербург", "Магнит", 250L, 110_000L
        )

        assertEquals(listOf("chicken"), result.missingIngredientIds)
        assertFalse(result.complete)
        assertEquals(30_000L, result.estimatedTotalKopeks)
        assertNull(result.cheapestCompleteBasketKopeks)
        assertEquals(false, result.fitsBudget)
    }

    @Test fun knownPricedSubsetAtBudgetDoesNotResolveMissingProductCost() {
        val onlyRice = offer("rice", "known-rice", 1000, 25_000L, 4.8, 200)
        val result = BudgetBasketOptimizer.choose(
            groceries, listOf(onlyRice), "Санкт-Петербург", "Магнит", 250L, 110_000L
        )

        assertEquals(listOf("chicken"), result.missingIngredientIds)
        assertEquals(25_000L, result.estimatedTotalKopeks)
        assertNull(result.cheapestCompleteBasketKopeks)
        assertNull(result.fitsBudget)
    }

    @Test fun sameSkuWithTwoPricesCannotSetFalseAffordableWeek() {
        val rice = offer("rice", "one-rice", 1000, 25_000L, 4.7, 300)
        val spoofedDiscount = rice.copy(priceKopeks = 100L)
        val chicken = offer("chicken", "one-chicken", 800, 30_000L, 4.7, 300)
        val ambiguous = BudgetBasketOptimizer.choose(
            groceries, listOf(rice, spoofedDiscount, chicken),
            "Санкт-Петербург", "Магнит", 100, 110_000L
        )
        assertEquals(listOf("rice"), ambiguous.missingIngredientIds)
        assertFalse(ambiguous.stockConfirmed)
        // The known chicken subtotal alone already exceeds 100 ₽, so the
        // incomplete basket cannot fit even though rice stays unpriced.
        assertEquals(false, ambiguous.fitsBudget)
        assertNull(ambiguous.cheapestCompleteBasketKopeks)

        val valid = BudgetBasketOptimizer.choose(
            groceries, listOf(rice, rice.copy(observedAtEpochMs = 100_500L), chicken),
            "Санкт-Петербург", "Магнит", 63218, 110_000L
        )
        assertEquals(2, valid.items.size)
        assertEquals(55_000L, valid.estimatedTotalKopeks)
        assertTrue(valid.complete)
    }

    @Test fun familyBudgetIsForWholeBasketNotEachProduct() {
        val twoItems=listOf(
            offer("rice","rice",1000,170000,4.5,100),
            offer("chicken","chicken",800,170000,4.5,100)
        )
        val r=BudgetBasketOptimizer.choose(groceries,twoItems,
            "Санкт-Петербург","Магнит",2500,110000L)
        assertEquals(false,r.fitsBudget)
        assertEquals(340000L,r.cheapestCompleteBasketKopeks)
    }

    @Test fun userPackageEstimatesCanCoverMissingRetailerOffersWithoutBecomingRetailerEvidence() {
        val result = BudgetBasketOptimizer.choose(
            listOf(groceries.first()), emptyList(), "Санкт-Петербург", "Магнит",
            2500, 110_000L,
            manualPriceKopeksByIngredient = mapOf("rice" to 4_500L),
            manualPackGramsByIngredient = mapOf("rice" to 750)
        )

        assertTrue(result.complete)
        assertEquals(9_000L, result.estimatedTotalKopeks)
        assertEquals(BasketPriceSource.USER_ENTERED, result.items.single().priceSource)
        assertNull(result.items.single().productName)
        assertNull(result.items.single().productUrl)
        assertEquals(ListingAvailability.UNKNOWN, result.items.single().availability)
        assertFalse(result.stockConfirmed)
    }

    @Test fun currentRetailerOfferTakesPriorityOverCheaperUserEstimate() {
        val retailer = offer("rice", "observed", 1000, 17_000L, 4.8, 300)
        val result = BudgetBasketOptimizer.choose(
            listOf(groceries.first()), listOf(retailer), "Санкт-Петербург", "Магнит",
            2500, 110_000L,
            manualPriceKopeksByIngredient = mapOf("rice" to 100L),
            manualPackGramsByIngredient = mapOf("rice" to 1000)
        )

        assertEquals(17_000L, result.estimatedTotalKopeks)
        assertEquals(BasketPriceSource.RETAILER_OBSERVATION, result.items.single().priceSource)
        assertTrue(result.items.single().productUrl.orEmpty().endsWith("observed"))
    }

    @Test fun massBasedUserEstimateCannotPricePieceOrDrainedWeightIngredients() {
        val egg=OfflineRecipes.ingredients.getValue("egg")
        val need=ShoppingNeed(egg,6,1)
        val result=BudgetBasketOptimizer.choose(
            listOf(need),emptyList(),"Санкт-Петербург","Магнит",2500,110_000L,
            manualPriceKopeksByIngredient=mapOf("egg" to 1_000L),
            manualPackGramsByIngredient=mapOf("egg" to 500)
        )

        assertFalse(result.complete)
        assertEquals(listOf("egg"),result.missingIngredientIds)
        assertTrue(result.items.isEmpty())
        assertNull(result.fitsBudget)
    }
}
