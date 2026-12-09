package com.foodplan.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetailerPriceMatcherTest {
    @Test fun fivePercentCottageCheeseCanBePricedWithoutPassingTheNutritionIdentityGate() {
        val title = "Творог Коровка из Кореновки 5% 180г"

        assertFalse(RetailerProductMatcher.matchesIngredient("cottage_cheese", title))
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("cottage_cheese", title))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "cottage_cheese", "Творог 9% 180г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "cottage_cheese", "Творожный сыр 5% 150г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "cottage_cheese", "Творог зернёный 5% 180г"))
    }

    @Test fun broccoliPackDoesNotAlsoMatchWhiteCabbage() {
        val title = "Капуста брокколи быстрозамороженная 400г"

        assertFalse(RetailerProductMatcher.matchesIngredient("broccoli", title))
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("broccoli", title))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient("cabbage", title))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "broccoli", "Смесь брокколи с цветной капустой 400г"))
    }
}
