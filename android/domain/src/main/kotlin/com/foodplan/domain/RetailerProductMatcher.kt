package com.foodplan.domain

/** Prevents applying a price of an unrelated SKU to a grocery ingredient. */
object RetailerProductMatcher {
    private fun isFreshBananaListing(productName: String): Boolean {
        val title = productName.trim().lowercase().replace('ё', 'е')
        // Search results can contain banana-flavoured dairy, confectionery,
        // and ice cream. A substring match cannot price or identify raw fruit.
        val isFreshBananaTitle = Regex("""^банан(?:ы|а)?(?:\s|,|$)""")
            .containsMatchIn(title)
        val isProcessedVariant = listOf(
            "конфет", "биолакт", "творож", "морожен", "йогурт",
            "десерт", "пюре", "сушен", "в шоколаде", "глазир",
            "сироп", "напиток", "сок", "чипс"
        ).any { it in title }
        return isFreshBananaTitle && !isProcessedVariant
    }

    private val aliases = mapOf(
        "rice" to listOf("рис"), "buckwheat" to listOf("гречка","гречневая крупа"),
        "pasta" to listOf("макароны","спагетти","паста"),
        "potato" to listOf("картофель","картошка"),
        "oats" to listOf("овсяные хлопья","хлопья овсяные","геркулес"),
        "millet" to listOf("пшено"), "milk" to listOf("молоко"),
        "apple" to listOf("яблоки","яблоко"),"banana" to listOf("банан","бананы"),
        "pear" to listOf("груша","груши"),
        "berries" to listOf("клубника","земляника"),
        "chicken" to listOf("курица","куриное","куриный","куриной",
            "цыпленка","цыпленок","цыпленка-бройлера"),
        "turkey" to listOf("индейка","индейки","индюш"),
        "beef" to listOf("говядина","говяж"),
        "pork" to listOf("свинина","свин"),
        "cod" to listOf("треска","трески"),
        // Retail titles commonly use genitive forms (e.g. "филе лосося").
        // ё is normalized below, so both displayed spellings are covered.
        "salmon" to listOf("лосось", "лосося", "лососю", "лососем", "лососе",
            "семга", "семги", "семгу", "семгой", "семге"),
        "tofu" to listOf("тофу"),"chickpeas" to listOf("нут"),
        "broccoli" to listOf("брокколи"),"carrot" to listOf("морковь","морков"),
        "zucchini" to listOf("кабачок","кабачки"),
        "cabbage" to listOf("капуста","капуст"),
        "tomato" to listOf("помидоры","помидор","томаты","томат"),
        "mushroom" to listOf("шампиньоны","шампиньон","грибы"),
        "oil" to listOf("масло подсолнечное","подсолнечное масло"),
        "egg" to listOf("яйцо","яйца"),
        "cottage_cheese" to listOf("творог"),
        "flour" to listOf("мука пшеничная","пшеничная мука"),
        "onion" to listOf("лук репчатый","репчатый лук"),
        "garlic" to listOf("чеснок"),
        "cucumber" to listOf("огурец","огурцы"),
        "bell_pepper" to listOf("перец сладкий","сладкий перец",
            "перец болгарский","болгарский перец"),
        "lemon" to listOf("лимон","лимоны"),
        "lentils" to listOf("чечевица","чечевицы"),
        "yogurt" to listOf("йогурт"),
        "cheese" to listOf("гауда")
    )

    /**
     * The retailer search frequently returns dishes and prepared products whose
     * title merely mentions a raw ingredient. These exclusions are deliberately
     * fail-closed for package-price matching: a title keyword is not proof that
     * the priced package contains the raw ingredient in the state used by our
     * recipe quantity model.
     */
    private val preparedPriceExclusions = mapOf(
        "carrot" to listOf("по-корейски", "корейски со спаржей"),
        "chicken" to listOf("для кошек", "для собак", "для животных", "inaba",
            "со вкусом", "манго", "чили"),
        "cod" to listOf("печень", "икра", "паштет", "консерв", "салат"),
        "lentils" to listOf("макарон", "спагетти", "закуска", "дал из"),
        "millet" to listOf("дружба", "рис и пшено", "смесь"),
        "mushroom" to listOf("блюдо", "закуска", "жульен", "суп"),
        "pear" to listOf("творож", "десерт", "йогурт", "печень", "морожен", "варенье"),
        "salmon" to listOf("риет", "сухарик", "блинчик", "паштет", "закуска",
            "салат", "котлет", "консерв", "оливк"),
        "tofu" to listOf("паштет", "вялен", "прованск", "маринован", "копчен"),
        "turkey" to listOf("ветчин", "колбас", "сосиск", "котлет", "наггет",
            "маринован", "копчен", "гриль", "запеч"),
        "zucchini" to listOf("аджик", "маринован", "консерв", "икра", "закуска",
            "лечо", "соус", "тушен", "обжар")
    )

    // Retail search can rank pet food highly for a meat/fish word in its title.
    // These are never human grocery price quotes, regardless of ingredient id.
    private val petFoodPriceExclusions = listOf(
        "корм", "для кошек", "для собак", "для животных", "кошек в желе"
    )

    /**
     * Price-only matching may use a same-category retail variant whose exact
     * nutrition identity is not certified. Keep this separate from meal
     * eligibility: it never establishes allergen safety or nutrient equivalence.
     */
    fun matchesPriceIngredient(ingredientId: String, productName: String): Boolean {
        val normalizedTitle = productName.lowercase().replace('ё', 'е')
        if (petFoodPriceExclusions.any { it in normalizedTitle }) return false
        if (ingredientId == "banana") return isFreshBananaListing(productName)
        if (preparedPriceExclusions[ingredientId].orEmpty().any { it in normalizedTitle })
            return false
        if (ingredientId == "oats") {
            val title = normalizedTitle
            val isOats = matchesIngredient(ingredientId, productName)
            val isFlavouredOrPrepared = listOf(
                "с медом", "медовые", "с сахаром", "с шоколадом", "с какао",
                "с орехами", "с изюмом", "с фруктами", "с ягодами", "с яблоком",
                "с молоком", "молок", "клубник", "малин", "черник", "вишн",
                "банан", "ванил", "фрукт", "ягод", "со вкусом", "каша",
                "мюсли", "гранола", "хрустящие"
            ).any { it in title }
            return isOats && !isFlavouredOrPrepared
        }
        if (ingredientId == "broccoli") {
            val title = normalizedTitle
            val isBroccoli = Regex("""(?<![\p{L}])брокколи(?![\p{L}])""")
                .containsMatchIn(title)
            val isMixedProduct = listOf(
                "смесь", "микс", "с овощами", "в соусе", "паниров", "сыром",
                "пюре", "детск", "с 4 месяцев", "с 6 месяцев", "для малышей"
            ).any { it in title }
            return isBroccoli && !isMixedProduct
        }
        if (ingredientId == "bell_pepper") {
            val title = normalizedTitle
            val isPepper = aliases.getValue("bell_pepper").any { term ->
                Regex("(?<![\\p{L}])${Regex.escape(term)}(?![\\p{L}])")
                    .containsMatchIn(title)
            }
            val isPreparedProduct = listOf(
                "брускетт", "закуск", "соус", "паст", "маринад", "маринован",
                "фарширован", "консерв", "лечо", "икра"
            ).any { it in title }
            return isPepper && !isPreparedProduct
        }
        if (ingredientId == "chicken") {
            val title = normalizedTitle
            val hasChickenFillet =
                Regex("""(?<![\p{L}])(?:курин[а-я]*|цыплен[а-я]*)(?![\p{L}])""")
                    .containsMatchIn(title) &&
                Regex("""(?<![\p{L}])филе(?![\p{L}])""").containsMatchIn(title)
            val isPreparedOrDifferentCut = listOf(
                "бедр", "голен", "крыл", "фарш", "набор", "копчен",
                "марин", "готов", "гриль", "запеч", "паниров", "шницель",
                "котлет", "наггет", "соус"
            ).any { it in title }
            return hasChickenFillet && !isPreparedOrDifferentCut
        }
        if (ingredientId == "buckwheat") {
            val title = normalizedTitle
            val isBuckwheat = Regex("""(?<![\p{L}])греч(?:ка|нев[а-я]*)(?![\p{L}])""")
                .containsMatchIn(title)
            val isDifferentProduct = listOf(
                "мука", "хлоп", "макарон", "лапш", "хлеб", "печень",
                "смесь", "каша", "быстрого приготовления", "готов"
            ).any { it in title }
            return isBuckwheat && !isDifferentProduct
        }
        if (ingredientId == "cottage_cheese") {
            val title = normalizedTitle
            val isCottageCheese = Regex("""(?<![\p{L}])творог(?![\p{L}])""")
                .containsMatchIn(title)
            val isFivePercent = Regex("""(?<!\d)5\s*%(?!\d)""")
                .containsMatchIn(title)
            val isDifferentProduct = listOf(
                "зернен", "творожный", "десерт", "глазирован", "с сахаром",
                "ваниль", "фрукт", "ягод"
            ).any { it in title }
            return isCottageCheese && isFivePercent && !isDifferentProduct
        }
        return matchesIngredient(ingredientId, productName)
    }

    /** All catalogue ingredients must have an explicit name policy. */
    fun supportedIngredientIds(): Set<String> = aliases.keys

    fun matchesIngredient(ingredientId: String, productName: String): Boolean {
        if (ingredientId == "banana") return isFreshBananaListing(productName)
        val fragments=aliases[ingredientId] ?: return false
        val title=productName.lowercase().replace('ё','е')
        // The food-composition record is for a specific physical state, not for
        // a prepared meal or similarly named sauce. Ambiguous SKUs fail closed.
        val processed = Regex(
            """(?<![\p{L}])(?:отварн[а-я]*|варен[а-я]*|жарен[а-я]*|запечен[а-я]*|готов[а-я]*|копчен[а-я]*|маринован[а-я]*|гриль|шницель|котлет[а-я]*|панировк[а-я]*|пюре|чипсы|фри|в соусе|в сиропе|с овощами|с мясом|с курицей)(?![\p{L}])"""
        )
        // Real VkusVill public search includes cooked chicken meals, thighs,
        // marinated breasts and raw breast under the same search query.
        // Our source nutrition anchor is *raw chicken breast fillet*, not any
        // chicken meat. Search relevance alone never proves SKU equivalence.
        if (ingredientId == "chicken") {
            val unprocessedBreast =
                Regex("""(?<![\p{L}])филе(?![\p{L}])""").containsMatchIn(title) &&
                "грудк" in title &&
                (title.contains("курин") || title.contains("цыпленк"))
            if (!unprocessedBreast) return false
            if (listOf(
                    "запеч", "гриль", "паниров", "маринад", "соус",
                    "корочк", "пряност", "травами", "приправ", "лимонный перец",
                    "с перцем", "в специях", "в масле", "с овощами", "классическ",
                    "с цукини", "с моцарелл", "шницель", "вялен"
                ).any { it in title }) return false
        }
        // Broccoli is sold under the broader word "капуста"; do not
        // let one package price satisfy both the broccoli and white-cabbage needs.
        if (ingredientId == "cabbage" && "брокколи" in title) return false
        val basis=IngredientWeightBasisRegistry.basisFor(ingredientId)
        // SKU display titles cannot establish manufacturer/allergen equivalence.
        // Extra checks only prevent *known* substitutions for differently sourced foods.
        if (ingredientId == "cottage_cheese" &&
            (!title.contains("росмол") || !title.contains("5%") ||
                !Regex("""(?<!\d)350\s*г(?![\p{L}])""").containsMatchIn(title))) return false
        if (ingredientId == "cheese" &&
            listOf("плавлен", "творожн", "сырн").any { it in title }) return false
        if (ingredientId == "yogurt" &&
            (!title.contains("натуральн") ||
                listOf("с сахаром", "сладк", "фрукт", "ягод", "обезжир").any { it in title })) return false
        if (ingredientId == "egg" && "перепел" in title) return false
        if (ingredientId == "chickpeas" &&
            (!title.contains("консерв") || "сух" in title)) return false
        if (basis == IngredientWeightBasis.RAW_EDIBLE &&
            listOf("сушен", "сушён", "солен", "солён", "консерв",
                "порош", "гранул", "приправа", "вялен", "вялен",
                "заморож").any { it in title }) return false
        if (basis == IngredientWeightBasis.DRY_UNCOOKED &&
            listOf("консерв", "готовое блюдо", "быстрого приготовления",
                "в соусе").any { it in title }) return false
        if (basis in setOf(IngredientWeightBasis.RAW_EDIBLE,
                IngredientWeightBasis.DRY_UNCOOKED,
                IngredientWeightBasis.FROZEN_UNCOOKED) &&
            processed.containsMatchIn(title)) return false
        // Nutritional evidence for 'berries' is specifically frozen, unsweetened
        // strawberries. Not fresh raspberries, mixed berries or sweetened packs.
        if (ingredientId=="berries" &&
            (!title.contains("заморож") || title.contains("с сахаром") ||
                title.contains("сироп") || title.contains("смесь"))) return false
        if (ingredientId=="pasta" &&
            (title.contains("паста томат") || title.contains("паста орех") ||
                title.contains("паста шоколад"))) return false
        // USDA FDC 2512381 is dry raw WHITE LONG-GRAIN rice. These explicitly
        // different varieties/preparations have different published macros.
        // A retail product needs its own source record before being considered
        // nutritionally equivalent to that generic ingredient.
        if (ingredientId=="rice" &&
            listOf("круглозер", "пропарен", "бурый", "нешлифован",
                "дикий", "смесь", "для плова").any { it in title }) return false
        return fragments.any { term ->
            val escaped=Regex.escape(term.lowercase().replace('ё','е'))
            Regex("(?<![\\p{L}])$escaped(?![\\p{L}])").containsMatchIn(title)
        }
    }
}
