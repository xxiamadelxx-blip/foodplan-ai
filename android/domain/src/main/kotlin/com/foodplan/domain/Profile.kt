package com.foodplan.domain

enum class CookingSkill(val maxEffortRank: Int) {
    BEGINNER(0), INTERMEDIATE(1), EXPERIENCED(2), UNSPECIFIED(2);

    companion object {
        fun fromStorageId(id: String?): CookingSkill =
            entries.firstOrNull { it.name == id } ?: UNSPECIFIED
    }
}

/** Safety restrictions stay separate from flexible taste and cuisine signals. */
data class StrictFoodRestrictions(
    /** Free-text intolerance terms are normalized and fail closed by the planner. */
    val intoleranceTerms: Set<String> = emptySet(),
    /** Canonical ingredient IDs, unlike free-text dislikes, cannot be ambiguous. */
    val excludedIngredientIds: Set<String> = emptySet()
)

/** User supplied, non-safety preference signals used only after hard filtering. */
data class FoodPreferences(
    val likedIngredientIds: Set<String> = emptySet(),
    /** Soft dislike lowers rank but never makes a dish ineligible by itself. */
    val dislikedIngredientIds: Set<String> = emptySet(),
    val cuisineTags: Set<String> = emptySet(),
    val tasteTags: Set<String> = emptySet(),
    val cookingMethodTags: Set<String> = emptySet(),
    val skillLevel: CookingSkill = CookingSkill.UNSPECIFIED
)

/** Optional personal targets are estimates only; blank targets stay null. */
data class NutritionTargets(
    val caloriesKcal: Int? = null,
    val proteinGrams: Int? = null,
    val fatGrams: Int? = null,
    val carbsGrams: Int? = null
)

/** Meal repetition, weekend routine and batch-cooking choices affect planning. */
enum class MealRepetitionPreference(
    val title: String,
    /** Rank points applied for each previous occurrence; negative favors familiar meals. */
    val repeatPenaltyPoints: Int
) {
    VARIETY_FIRST("Больше разнообразия", 16),
    BALANCED("Баланс разнообразия", 8),
    COMFORT_FOODS("Чаще привычные блюда", -16);

    companion object {
        fun fromStorageId(id: String?): MealRepetitionPreference =
            entries.firstOrNull { it.name == id } ?: BALANCED
    }
}

/** Soft preference for unfamiliar dishes; strict safety gates always run first. */
enum class NoveltyPreference(val title: String) {
    EXPLORE("Чаще пробовать новые блюда"),
    BALANCED("Баланс новых и знакомых"),
    FAMILIAR("Чаще выбирать знакомые блюда");

    /** Confirmed cooking history is the only signal that a dish is familiar. */
    fun score(isFamiliar: Boolean): Int = when (this) {
        EXPLORE -> if (isFamiliar) -12 else 12
        BALANCED -> 0
        FAMILIAR -> if (isFamiliar) 12 else -12
    }

    companion object {
        fun fromStorageId(id: String?): NoveltyPreference =
            entries.firstOrNull { it.name == id } ?: BALANCED
    }
}

data class MealRoutinePreferences(
    /** Weekend override; weekdays continue to use FoodProfile.mealsPerDay. */
    val weekendMealsPerDay: Int? = null,
    val repetitionPreference: MealRepetitionPreference = MealRepetitionPreference.BALANCED,
    /** Default for the replacement dialog; the user can change it per dish. */
    val defaultCookAheadDays: Int = 1,
    /** Familiar means a dish with at least one explicit preparation confirmation. */
    val noveltyPreference: NoveltyPreference = NoveltyPreference.BALANCED
)

data class FoodPortrait(
    val restrictions: StrictFoodRestrictions = StrictFoodRestrictions(),
    val preferences: FoodPreferences = FoodPreferences(),
    val nutritionTargets: NutritionTargets = NutritionTargets(),
    val routine: MealRoutinePreferences = MealRoutinePreferences()
)

/** Stable survey options share tags with existing recipe and taste records. */
object FoodPortraitChoices {
    // Only show labels represented by current recipe metadata. Expanding these
    // choices requires reviewed tags in recipes, not a decorative UI option.
    val cuisineTags = listOf("домашняя", "итальянская", "азиатская")
    val tasteTags = listOf("сладкое", "пряное", "хрустящее")
    val cookingMethodTags = listOf("жареное", "запечённое", "тушёное")
    val intoleranceTerms = listOf("лактоза", "глютен", "молоко", "яйца",
        "рыба", "соя", "арахис", "орехи", "морепродукты")
}

data class FoodProfile(
    val sex: String = "Не указывать",
    val age: String = "",
    val heightCm: String = "",
    val weightKg: String = "",
    val activity: String = "Умеренная",
    val goal: String = "Поддержание",
    val city: String = "Санкт-Петербург",
    val budgetRub: String = "",
    val stores: Set<String> = setOf("Пятёрочка"),
    /** Maximum distinct stores allowed in one weekly shopping trip. */
    val maxStoreVisits: Int = 1,
    val diet: String = "Всеядный",
    val allergens: String = "",
    val disliked: String = "",
    val household: String = "1",
    val mealsPerDay: String = "3",
    val cookingMinutes: String = "45",
    val cookingEffort: CookingEffort = CookingEffort.FAST,
    val appliances: Set<String> = setOf("Плита", "Сковорода", "Кастрюля"),
    /** Cold storage is separate from cooking equipment but affects safe batch sizes. */
    val refrigeratorAvailable: Boolean = true,
    val freezerAvailable: Boolean = false,
    val foodPortrait: FoodPortrait = FoodPortrait()
)

/** Integer ruble budget including unusual exact amounts. Slider is continuous,
 * never rounded to hundreds/thousands; typed values use the same bounds.
 */
object WeeklyBudget {
    const val MIN_RUB = 100
    const val MAX_RUB = 100_000
    private val groupingSpaces = setOf(' ', '\u00a0', '\u2009', '\u202f')

    fun parse(text: String): Int? {
        val input = text.trim { it in groupingSpaces }
        if (input.isEmpty()) return null
        val hasGrouping = input.any { it in groupingSpaces }
        val digits = if (hasGrouping) {
            val groups = input.split(' ', '\u00a0', '\u2009', '\u202f')
            if (groups.size < 2 || groups.first().length !in 1..3 ||
                groups.any { group -> group.isEmpty() || group.any { it !in '0'..'9' } } ||
                groups.drop(1).any { it.length != 3 }
            ) return null
            groups.joinToString("")
        } else {
            if (input.any { it !in '0'..'9' }) return null
            input
        }
        return digits.toIntOrNull()?.takeIf { it in MIN_RUB..MAX_RUB }
    }

    /** Keeps intermediate numeric/grouping edits available while typing or pasting. */
    fun acceptsInput(text: String): Boolean =
        text.length <= 11 && text.all { it in '0'..'9' || it in groupingSpaces }
}

/** Strict validation for the onboarding form; NOT nutrition or medical advice. */
object ProfileValidator {
    /** Initial setup collects identity, goals and kitchen only; weekly budget/shop follow in Products. */
    fun onboardingErrors(profile: FoodProfile): List<String> =
        errors(profile).filterNot {
            it.startsWith("Бюджет:") ||
                it.startsWith("Выберите хотя бы один магазин.")
        }

    private fun positiveInt(s: String, range: IntRange): Boolean =
        s.toIntOrNull()?.let { it in range } == true

    fun errors(p: FoodProfile): List<String> = buildList {
        if (!positiveInt(p.age, 1..120)) add("Возраст: введите число от 1 до 120.")
        if (!positiveInt(p.heightCm, 80..250)) add("Рост: введите 80–250 см.")
        val weight = p.weightKg.replace(',', '.').toDoubleOrNull()
        if (weight == null || !weight.isFinite() || weight !in 15.0..400.0)
            add("Вес: введите число от 15 до 400 кг.")
        if (WeeklyBudget.parse(p.budgetRub) == null)
            add("Бюджет: введите целую сумму от 100 до 100 000 ₽.")
        if (p.city.trim().length < 2 || p.city.length > 120) add("Укажите город России.")
        if (p.stores.isEmpty()) add("Выберите хотя бы один магазин.")
        if (p.stores.isNotEmpty() && p.maxStoreVisits !in 1..p.stores.size)
            add("Число магазинов для одной закупки должно быть от 1 до выбранного количества.")
        if (!positiveInt(p.household, 1..20)) add("Количество человек: от 1 до 20.")
        if (!positiveInt(p.mealsPerDay, 1..6)) add("Приёмов пищи: от 1 до 6.")
        if (!positiveInt(p.cookingMinutes, 5..240)) add("Время готовки: от 5 до 240 минут.")
        if (p.age.toIntOrNull()?.let { it < 18 } == true &&
            p.goal in setOf("Суперсушка", "Похудение", "Набор массы"))
            add("Для несовершеннолетних цели изменения веса не рассчитываются без медицинского сопровождения.")

        val portrait = p.foodPortrait
        val knownIngredientIds = OfflineRecipes.ingredients.keys
        if (portrait.preferences.likedIngredientIds.any { it !in knownIngredientIds } ||
            portrait.preferences.dislikedIngredientIds.any { it !in knownIngredientIds } ||
            portrait.restrictions.excludedIngredientIds.any { it !in knownIngredientIds })
            add("Пищевой портрет содержит неизвестный продукт. Выберите продукт из списка.")
        val contradictoryIngredients = portrait.preferences.likedIngredientIds intersect
            portrait.preferences.dislikedIngredientIds
        if (contradictoryIngredients.isNotEmpty())
            add("Один продукт нельзя одновременно отметить как любимый и нелюбимый.")
        if (portrait.preferences.cuisineTags.any { it !in FoodPortraitChoices.cuisineTags } ||
            portrait.preferences.tasteTags.any { it !in FoodPortraitChoices.tasteTags } ||
            portrait.preferences.cookingMethodTags.any { it !in FoodPortraitChoices.cookingMethodTags })
            add("Пищевой портрет содержит неподдерживаемое предпочтение.")
        val unknownIntolerances = portrait.restrictions.intoleranceTerms
            .flatMap { AllergenTerms.parse(it).unknown }.distinct()
        if (unknownIntolerances.isNotEmpty())
            add("Не удалось распознать непереносимость: ${unknownIntolerances.joinToString()}.")
        portrait.nutritionTargets.caloriesKcal?.let {
            if (it !in 800..8000) add("Личная цель калорий: укажите 800–8000 ккал или оставьте пустой.")
        }
        listOf(
            "Белок" to portrait.nutritionTargets.proteinGrams,
            "Жиры" to portrait.nutritionTargets.fatGrams,
            "Углеводы" to portrait.nutritionTargets.carbsGrams
        ).forEach { (name, grams) ->
            if (grams != null && grams !in 1..1000)
                add("Личная цель: $name должна быть от 1 до 1000 г или оставлена пустой.")
        }
        portrait.routine.weekendMealsPerDay?.let {
            if (it !in 1..6) add("Приёмов пищи в выходные: укажите число от 1 до 6.")
        }
        val cookAheadDays = portrait.routine.defaultCookAheadDays
        if (cookAheadDays !in 1..7) {
            add("Для готовки на несколько дней выберите от 1 до 7 дней.")
        } else {
            RecipeBatchStoragePolicy.rejectionMessage(p, cookAheadDays)?.let(::add)
        }
    }
}
