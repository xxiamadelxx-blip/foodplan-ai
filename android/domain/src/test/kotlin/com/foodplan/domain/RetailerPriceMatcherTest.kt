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

    @Test fun liveSearchPreparedCarrotIsNotQuotedAsRawCarrot() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("carrot", "Морковь мытая, 600г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "carrot", "Морковь ЛЕНТА По-корейски, 300г"))
    }

    @Test fun liveSearchChickenFlavouredCatFoodIsNotQuotedAsRawChicken() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient(
            "chicken", "Филе грудки куриное ЛЕНТА FRESH, весовое"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "chicken", "Дополнительный рацион для кошек INABA Чао Тунец магуро и куриное филе со вкусом кацуобуси, 40г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "chicken", "Сухиничи МИРАТОРГ из куриного филе манго-чили, 40г"))
    }

    @Test fun petFoodNeverMatchesHumanPriceEvenForBananaSpecialCase() {
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "banana", "Бананы с рыбой, корм для кошек, 75г"))
    }

    @Test fun codLiverAndRoeAreNotQuotedAsRawCod() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("cod", "Филе трески охлажденное, 500г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "cod", "Печень трески Атлантической ЛЕНТА натуральная, куски, 185г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "cod", "Икра Тихоокеанской трески ALAND пробойная стерилизованная, 120г"))
    }

    @Test fun lentilPastaAndPreparedDalAreNotQuotedAsDryLentils() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("lentils", "Чечевица красная ЛЕНТА, 450г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "lentils", "Макароны безглютеновые FEDERICI Спагетти из красной чечевицы, 250г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "lentils", "Закуска АМФУД Дал из чечевицы, 200г"))
    }

    @Test fun mixedMilletAndPreparedMushroomDishAreNotQuotedAsSingleRawIngredients() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("millet", "Пшено ЛЕНТА, 1кг"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "millet", "Крупа УВЕЛКА Дружба рис и пшено в пакетиках, 5х80г"))
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("mushroom", "Шампиньоны, весовые"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "mushroom", "Французское блюдо 4 СЕЗОНА Шампиньоны де Пари, 600г"))
    }

    @Test fun pearDessertsDoNotSatisfyRawPearPriceSearch() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("pear", "Груши Конференц, весовые"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "pear", "Десерт творожный ЧУДО Творожок взбитый двухслойный Персик-груша 4,2%, 100г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "pear", "Йогурт для детей РАСТИШКА Яблоко, груша с печеньем 3%, 118г"))
    }

    @Test fun salmonReadyMealsAreNotQuotedAsRawSalmon() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("salmon", "Филе лосося охлажденное, 500г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "salmon", "Риет МЕРИДИАН из лосося с каперсами и укропом ЭКО, 100г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "salmon", "Сухарики ржаные ТРИ КОРОЧКИ Сыр и семга, 100г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "salmon", "Блинчик с сыром и лососем ЛЕНТА FRESH, весовой"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "salmon", "Оливки с лососем ITLV зеленые, 300г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "salmon", "Корм влажный для взрослых кошек FELIX Аппетитные кусочки Лосось в желе, 75г"))
    }

    @Test fun flavoredTofuPasteIsNotQuotedAsPlainTofu() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("tofu", "Продукт белковый РОССОЯ Тофу натуральный, 120г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "tofu", "Тофу-паштет АМФУД с вялеными помидорами и прованскими травами, 200г"))
    }

    @Test fun turkeyHamAndZucchiniAdjikaAreNotQuotedAsRawIngredients() {
        assertTrue(RetailerProductMatcher.matchesPriceIngredient(
            "turkey", "Филе грудки индейки ИНДИЛАЙТ, 500г"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "turkey", "Ветчина ИНДИЛАЙТ Филе грудки индейки, нарезка, 120г"))
        assertTrue(RetailerProductMatcher.matchesPriceIngredient("zucchini", "Кабачки, весовые"))
        assertFalse(RetailerProductMatcher.matchesPriceIngredient(
            "zucchini", "Кабачки в аджике ДЯДЯ ВАНЯ По-тбилисски, 460г"))
    }
}
