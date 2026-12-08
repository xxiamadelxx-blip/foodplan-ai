package com.foodplan.domain

import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * A household item is a user's declared stock, not a store offer. Amounts stay
 * in grams because recipe quantities are normalized to edible grams. Expiry
 * is optional: unknown dates must not be invented.
 */
data class PantryEntry(
    val ingredientId: String,
    val grams: Int,
    /** ISO-8601 calendar date (yyyy-MM-dd), inclusive through that day. */
    val bestBeforeIsoDate: String? = null
)

object PantryInventory {
    fun isValid(entry: PantryEntry): Boolean =
        entry.ingredientId in OfflineRecipes.ingredients &&
            entry.grams in 0..500_000 &&
            (entry.bestBeforeIsoDate == null || parseDate(entry.bestBeforeIsoDate) != null)

    /** Only unexpired declared quantities reduce shopping; expired stock stays visible to edit. */
    fun usableGrams(
        entries: List<PantryEntry>,
        today: LocalDate = LocalDate.now()
    ): Map<String, Int> {
        require(entries.all(::isValid)) { "Invalid pantry entry" }
        val result = linkedMapOf<String, Int>()
        entries.asSequence()
            .filter { it.grams > 0 }
            .filter { entry ->
                entry.bestBeforeIsoDate?.let(::parseDate)?.let { !it.isBefore(today) } ?: true
            }
            .forEach { entry ->
                result[entry.ingredientId] = Math.addExact(
                    result[entry.ingredientId] ?: 0, entry.grams
                )
            }
        return result
    }

    fun parseDate(value: String): LocalDate? = try {
        LocalDate.parse(value).takeIf { it.toString() == value }
    } catch (_: DateTimeParseException) {
        null
    }
}
