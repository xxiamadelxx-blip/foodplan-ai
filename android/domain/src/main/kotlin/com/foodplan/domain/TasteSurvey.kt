package com.foodplan.domain

/** The survey is taste research, NOT a recipe catalogue or nutritional information. */
data class TasteDish(val id: String, val title: String, val tags: Set<String>)
enum class TasteRating { LIKE, OK, DISLIKE, NEVER_TRIED }

object TasteSurvey {
    // v2: familiar everyday meals dominate; unchanged dish IDs retain votes.
    // Never reuse an old ID for a different dish.
    const val CATALOG_VERSION = 2
    /** Historical IDs are retained in DataStore solely for fingerprint
     * continuity of a previously saved week. They are never scored in v2. */
    private val legacyV1Ids: Set<String> = setOf(
        "borsch", "buckwheat_chicken", "beef_stew", "salmon_oven",
        "fried_cod", "shrimp_pasta", "tomato_pasta", "lasagna",
        "sushi", "chicken_katsu", "ramen", "tom_yum", "pad_thai",
        "curry", "tacos", "burger", "pizza", "falafel", "hummus",
        "caesar", "greek_salad", "oatmeal", "omelette",
        "cottage_cheese", "mushroom_risotto"
    )

    fun recognizesStoredId(id: String): Boolean =
        id in legacyV1Ids || dishes.any { it.id == id }
    val dishes: List<TasteDish> = listOf(
        TasteDish("oatmeal", "Овсяная каша", setOf("каша", "мягкое", "завтрак")),
        TasteDish("omelette", "Омлет", setOf("яйца", "жареное", "завтрак")),
        TasteDish("cottage_cheese", "Сырники", setOf("творог", "сладкое", "завтрак")),
        TasteDish("cheese_sandwich_v2", "Бутерброд с сыром", setOf("хлеб", "сыр", "быстрое")),
        TasteDish("borsch", "Борщ", setOf("суп", "овощи", "свёкла", "русская")),
        TasteDish("chicken_soup_v2", "Куриный суп", setOf("суп", "курица", "домашняя")),
        TasteDish("cutlets_mash_v2", "Котлеты с пюре", setOf("мясо", "картофель", "домашняя")),
        TasteDish("buckwheat_chicken", "Гречка с курицей", setOf("курица", "гречка", "домашняя")),
        TasteDish("rice_vegetables_v2", "Рис с овощами", setOf("рис", "овощи", "домашняя")),
        TasteDish("tomato_pasta", "Паста с томатным соусом", setOf("паста", "томаты", "итальянская")),
        TasteDish("chicken_pilaf_v2", "Плов с курицей", setOf("рис", "курица", "пряное")),
        TasteDish("beef_stew", "Говяжий гуляш", setOf("говядина", "тушёное", "домашняя")),
        TasteDish("oven_fish_v2", "Рыба, запечённая в духовке", setOf("рыба", "духовка", "запечённое")),
        TasteDish("tomato_cucumber_salad_v2", "Салат из огурцов и помидоров", setOf("салат", "овощи", "свежее")),
        TasteDish("potato_mushrooms_v2", "Картофель с грибами", setOf("картофель", "грибы", "жареное")),
        TasteDish("spicy_chicken_v2", "Острая курица", setOf("курица", "острое")),
        TasteDish("sweet_sour_chicken_v2", "Курица в кисло-сладком соусе", setOf("курица", "сладко-кислое")),
        TasteDish("crispy_chicken_v2", "Курица с хрустящей корочкой", setOf("курица", "хрустящее")),
        TasteDish("creamy_mushrooms_v2", "Грибы в сливочном соусе", setOf("грибы", "кремовая")),
        TasteDish("smoky_potato_v2", "Картофель с копчёной паприкой", setOf("картофель", "копчёное")),
        TasteDish("pizza", "Пицца", setOf("сыр", "томаты", "итальянская", "духовка")),
        TasteDish("burger", "Бургер", setOf("говядина", "сыр", "американская")),
        TasteDish("fish_rolls_v2", "Роллы с рыбой", setOf("рыба", "рис", "японская")),
        TasteDish("chicken_curry_v2", "Курица карри", setOf("курица", "пряное")),
        TasteDish("vegetable_noodles_v2", "Лапша с овощами на сковороде", setOf("лапша", "овощи", "жареное"))
    )
    /** Old ratings for replaced IDs are ignored, never transferred to another dish. */
    fun migrateVotes(saved: Map<String, TasteRating>): Map<String, TasteRating> =
        saved.filterKeys { id -> dishes.any { it.id == id } }

    init {
        require(dishes.size == 25)
        require(dishes.map { it.id }.distinct().size == 25)
    }

    fun tasteWeights(votes: Map<String, TasteRating>): Map<String, Int> {
        val weights = mutableMapOf<String, Int>()
        val validVotes = migrateVotes(votes)
        dishes.forEach { dish ->
            val change = when (validVotes[dish.id]) {
                TasteRating.LIKE -> 3
                TasteRating.OK -> 1
                TasteRating.DISLIKE -> -3
                TasteRating.NEVER_TRIED, null -> 0
            }
            dish.tags.forEach { tag -> weights[tag] = (weights[tag] ?: 0) + change }
        }
        return weights
    }

    /**
     * Separate, soft novelty signal from explicit survey choices. NEVER_TRIED
     * stays neutral for tasteWeights; here its visual example tags identify
     * unfamiliar categories. LIKE/OK identify familiar liked categories.
     * Ambiguous tags present in both groups are ignored.
     */
    fun noveltyPreferenceScore(
        recipeTags: Set<String>,
        votes: Map<String, TasteRating>,
        preference: NoveltyPreference
    ): Int {
        if (preference == NoveltyPreference.BALANCED) return 0
        val validVotes = migrateVotes(votes)
        val untriedTags = dishes.asSequence()
            .filter { validVotes[it.id] == TasteRating.NEVER_TRIED }
            .flatMap { it.tags.asSequence() }
            .map { it.lowercase() }
            .toSet()
        val familiarTags = dishes.asSequence()
            .filter { validVotes[it.id] == TasteRating.LIKE ||
                validVotes[it.id] == TasteRating.OK }
            .flatMap { it.tags.asSequence() }
            .map { it.lowercase() }
            .toSet()
        val normalizedRecipeTags = recipeTags.map { it.lowercase() }.toSet()
        val unfamiliarMatches = normalizedRecipeTags.intersect(untriedTags - familiarTags).size
        val familiarMatches = normalizedRecipeTags.intersect(familiarTags - untriedTags).size
        val rawScore = when (preference) {
            NoveltyPreference.EXPLORE -> unfamiliarMatches * 4 - familiarMatches * 2
            NoveltyPreference.BALANCED -> 0
            NoveltyPreference.FAMILIAR -> familiarMatches * 4 - unfamiliarMatches * 2
        }
        return rawScore.coerceIn(-12, 12)
    }
}
