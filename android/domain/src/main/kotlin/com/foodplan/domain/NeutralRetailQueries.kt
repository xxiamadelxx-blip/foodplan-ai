package com.foodplan.domain

/** Generic food search: no brand, seller SKU or user-private data. */
object NeutralRetailQueries {
    private val definitions: Map<String, Pair<String, List<String>>> = mapOf(
        "rice" to ("крупы" to listOf("рис")),
        "buckwheat" to ("крупы" to listOf("гречка")),
        "pasta" to ("макароны" to listOf("макароны")),
        "potato" to ("овощи" to listOf("картофель")),
        "oats" to ("крупы" to listOf("овсяные хлопья")),
        "millet" to ("крупы" to listOf("пшено")),
        "milk" to ("молочные продукты" to listOf("молоко")),
        "apple" to ("фрукты" to listOf("яблоки")),
        "banana" to ("фрукты" to listOf("бананы")),
        "pear" to ("фрукты" to listOf("груши")),
        "berries" to ("ягоды" to listOf("клубника замороженная")),
        "chicken" to ("мясо и птица" to listOf("куриное филе")),
        "turkey" to ("мясо и птица" to listOf("филе индейки")),
        "beef" to ("мясо" to listOf("говядина")),
        "pork" to ("мясо" to listOf("свинина")),
        // Search-engine wording variants can reveal a raw product that the
        // retailer ranks below broader matches. The product matcher remains
        // the authority; broad discovery terms do not make a SKU acceptable.
        "cod" to ("рыба" to listOf("треска", "филе трески", "треска филе", "рыба треска")),
        "salmon" to ("рыба" to listOf(
            "лосось", "филе лосося", "семга", "семга филе", "лосось филе")),
        "tofu" to ("растительные белки" to listOf("тофу")),
        "chickpeas" to ("консервы" to listOf("нут консервированный")),
        "broccoli" to ("овощи" to listOf("брокколи")),
        "carrot" to ("овощи" to listOf("морковь")),
        "zucchini" to ("овощи" to listOf("кабачок", "кабачки", "цуккини")),
        "cabbage" to ("овощи" to listOf("капуста белокочанная")),
        "tomato" to ("овощи" to listOf("помидоры")),
        "mushroom" to ("грибы" to listOf("шампиньоны")),
        "oil" to ("масла" to listOf("масло подсолнечное")),
        "egg" to ("яйца" to listOf("яйца куриные")),
        "cottage_cheese" to ("молочные продукты" to listOf("творог 5%")),
        "flour" to ("мука" to listOf("мука пшеничная")),
        "onion" to ("овощи" to listOf("лук репчатый")),
        "garlic" to ("овощи" to listOf("чеснок")),
        "cucumber" to ("овощи" to listOf("огурцы")),
        "bell_pepper" to ("овощи" to listOf(
            "перец сладкий", "перец болгарский", "болгарский перец", "перец")),
        "lemon" to ("фрукты" to listOf("лимон")),
        "lentils" to ("крупы и бобовые" to listOf("чечевица")),
        "yogurt" to ("молочные продукты" to listOf("йогурт натуральный")),
        "cheese" to ("сыр" to listOf("сыр гауда"))
    )

    fun supportedIngredientIds(): Set<String> = definitions.keys

    fun fromShopping(needs: List<ShoppingNeed>): List<NeutralGroceryNeed> = needs
        .filter { it.grams > 0 }
        .map { need ->
                val (category, terms) = definitions[need.ingredient.id]
                ?: throw IllegalArgumentException("No anonymous retail search policy for ${need.ingredient.id}")
            NeutralGroceryNeed(need.ingredient.id, category, terms, need.grams)
        }

    fun scanPlan(needs: List<ShoppingNeed>): List<RetailScanStep> =
        RetailScanPlanner.plan(fromShopping(needs))
}
