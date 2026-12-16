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
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "broccoli", "Пюре овощное ФРУТОНЯНЯ Брокколи, с 4 месяцев, 80г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "broccoli", "Капуста Микс, брокколи и цветная капуста, 500г"))
    }

    @Test fun bellPepperPricesExcludePreparedFoodsContainingPepper() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient(
            "bell_pepper", "Перец сладкий красный 500г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "bell_pepper", "Брускетта БОНДЮЭЛЬ Сладкий перец, 250мл"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "bell_pepper", "Перец сладкий фаршированный, готовое блюдо 400г"))
    }

    @Test fun chickenFilletCanBePricedWithoutPassingTheNutritionIdentityGate() {
        val title = "Филе цыпленка-бройлера 1кг"

        assertFalse(RetailerProductMatcher.matchesIngredient("chicken", title))
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("chicken", title))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "chicken", "Филе бедра цыпленка 700г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "chicken", "Филе цыпленка в маринаде 700г"))
    }

    @Test fun buckwheatGroatsCanBePricedWithoutPassingTheNutritionIdentityGate() {
        val title = "Крупа Мистраль Гречневая ядрица 900г"

        assertFalse(RetailerProductMatcher.matchesIngredient("buckwheat", title))
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("buckwheat", title))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "buckwheat", "Мука гречневая 500г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "buckwheat", "Хлопья гречневые 400г"))
    }

    @Test fun sweetenedCrunchyOatsAreNotQuotedAsPlainOatIngredient() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient(
            "oats", "Хлопья овсяные, 400 г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "oats", "Хлопья овсяные хрустящие с медом, 250 г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "oats", "Геркулес с шоколадом и орехами 300 г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "oats", "Хлопья овсяные БЫСТРОВ Клубника с молоком, 6х40г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "oats", "Геркулес с бананом и молоком, 250 г"))
    }

    @Test fun bananaPricesMustBeFreshBananaSkusNotBananaFlavouredFoods() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("banana", "Бананы, весовые"))
        assertTrue(RetailerProductMatcher.matchesIngredient("banana", "Бананы, весовые"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "banana", "Конфеты ESSEN банан-клубника, весовые"))
        assertFalse(RetailerProductMatcher.matchesIngredient(
            "banana", "Конфеты ESSEN банан-клубника, весовые"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "banana", "Биолакт детский ТЕМА Клубника, банан 3%, без змж, 206г"))
        assertFalse(RetailerProductMatcher.matchesIngredient(
            "banana", "Биолакт детский ТЕМА Клубника, банан 3%, без змж, 206г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "banana", "Творожок САВУШКИН Груша, банан 3,5%, без змж, 120г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "banana", "Мороженое SUNREME Малина-банан 8,5%, без змж, 78г"))
    }
}
