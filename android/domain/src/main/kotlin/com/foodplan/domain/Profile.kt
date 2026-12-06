package com.foodplan.domain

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
    val diet: String = "Всеядный",
    val allergens: String = "",
    val disliked: String = "",
    val household: String = "1",
    val mealsPerDay: String = "3",
    val cookingMinutes: String = "45",
    val cookingEffort: CookingEffort = CookingEffort.FAST,
    val appliances: Set<String> = setOf("Плита", "Сковорода", "Кастрюля")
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
        if (!positiveInt(p.household, 1..20)) add("Количество человек: от 1 до 20.")
        if (!positiveInt(p.mealsPerDay, 1..6)) add("Приёмов пищи: от 1 до 6.")
        if (!positiveInt(p.cookingMinutes, 5..240)) add("Время готовки: от 5 до 240 минут.")
        if (p.age.toIntOrNull()?.let { it < 18 } == true &&
            p.goal in setOf("Суперсушка", "Похудение", "Набор массы"))
            add("Для несовершеннолетних цели изменения веса не рассчитываются без медицинского сопровождения.")
    }
}
