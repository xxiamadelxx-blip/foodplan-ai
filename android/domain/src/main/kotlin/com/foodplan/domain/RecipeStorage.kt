package com.foodplan.domain

/** Public food-safety guidance used for prepared leftovers in every recipe. */
data class RecipeStorageGuidance(
    val refrigerateWithinHours: Int = 2,
    val refrigeratorMaxTemperatureC: Int = 4,
    val refrigeratorDays: Int = 4,
    val reheatingTargetC: Int = 74,
    val sourceReference: String =
        "https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/leftovers-and-food-safety"
) {
    init {
        require(refrigerateWithinHours in 1..4)
        require(refrigeratorMaxTemperatureC in 0..8)
        require(refrigeratorDays in 1..4)
        require(reheatingTargetC in 60..100)
        require(sourceReference.startsWith("https://"))
    }
}

/** One policy shared by batch planning, saved-week restoration and the UI. */
object RecipeBatchStoragePolicy {
    fun maxSafeBatchDays(profile: FoodProfile, remainingWeekDays: Int = 7): Int {
        require(remainingWeekDays in 1..7)
        val safeDays = when {
            !profile.refrigeratorAvailable -> 1
            profile.freezerAvailable -> 7
            else -> 4
        }
        return minOf(safeDays, remainingWeekDays)
    }

    fun rejectionMessage(profile: FoodProfile, days: Int): String? {
        if (days <= 1) return null
        if (!profile.refrigeratorAvailable) {
            return "Для приготовления блюда более чем на один день нужен холодильник. " +
                "Укажите его в настройках кухни или готовьте порцию на день."
        }
        if (days > 4 && !profile.freezerAvailable) {
            return "В холодильнике остатки хранят до 3–4 дней. Для готовки на $days дней " +
                "нужен морозильник: порции на 5–7 день следует заморозить."
        }
        return null
    }

    fun leftoverInstructions(guidance: RecipeStorageGuidance): String {
        val days = guidance.refrigeratorDays
        val dayWord = when (days) {
            1 -> "день"
            2, 3, 4 -> "дня"
            else -> error("Validated refrigerator storage days are 1..4")
        }
        return "Уберите остатки в холодильник при температуре не выше ${guidance.refrigeratorMaxTemperatureC} °C " +
            "в течение ${guidance.refrigerateWithinHours} часов. " +
            "Используйте не позднее чем через $days $dayWord. " +
            "Если блюдо подают горячим, разогрейте его до ${guidance.reheatingTargetC} °C. " +
            "Источник: USDA FSIS."
    }

    fun batchInstructions(days: Int): String? = when {
        days <= 1 -> null
        days <= 4 -> "Храните порции в холодильнике при температуре не выше 4 °C."
        else -> "Порции на 5–7 день заморозьте после охлаждения; размораживайте в холодильнике."
    }
}
