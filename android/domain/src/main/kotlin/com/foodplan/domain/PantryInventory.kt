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
    val bestBeforeIsoDate: String? = null,
    /** Stable ID for a separately confirmed package purchase; null for user-entered stock. */
    val lotId: String? = null
)

data class PantryConsumptionResult(
    val updatedEntries: List<PantryEntry>,
    /** Actual, known stock deducted after explicit confirmation. */
    val consumedGrams: Map<String, Int>,
    /** Requested recipe quantities that were not present in recorded usable stock. */
    val untrackedGrams: Map<String, Int>
)

object PantryInventory {
    fun isValid(entry: PantryEntry): Boolean =
        entry.ingredientId in OfflineRecipes.ingredients &&
            entry.grams in 0..500_000 &&
            (entry.lotId == null || entry.lotId.matches(Regex("[A-Za-z0-9_-]{1,128}"))) &&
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

    /** Quantities the user has declared but that are past their known date. */
    fun expiredGrams(
        entries: List<PantryEntry>,
        today: LocalDate = LocalDate.now()
    ): Map<String, Int> {
        require(entries.all(::isValid)) { "Invalid pantry entry" }
        val result = linkedMapOf<String, Int>()
        entries.asSequence()
            .filter { it.grams > 0 }
            .filter { entry ->
                entry.bestBeforeIsoDate?.let(::parseDate)?.isBefore(today) == true
            }
            .forEach { entry ->
                result[entry.ingredientId] = Math.addExact(
                    result[entry.ingredientId] ?: 0, entry.grams
                )
            }
        return result
    }

    /**
     * Deduct only user-recorded, unexpired stock. Expiring lots are used first;
     * expired and unavailable quantities are reported as untracked, never made
     * negative. This function is called only after the user confirms cooking.
     */
    fun consume(
        entries: List<PantryEntry>,
        requestedGramsByIngredient: Map<String, Int>,
        today: LocalDate = LocalDate.now()
    ): PantryConsumptionResult {
        require(entries.all(::isValid)) { "Invalid pantry entry" }
        require(requestedGramsByIngredient.keys.all { it in OfflineRecipes.ingredients }) {
            "Unknown pantry consumption ingredient"
        }
        require(requestedGramsByIngredient.values.all { it in 0..500_000 }) {
            "Invalid pantry consumption quantity"
        }

        val updated = entries.toMutableList()
        val consumed = linkedMapOf<String, Int>()
        val untracked = linkedMapOf<String, Int>()
        requestedGramsByIngredient.toSortedMap().forEach { (ingredientId, requested) ->
            if (requested == 0) return@forEach
            val usableLotIndices = entries.indices.filter { index ->
                val entry = updated[index]
                entry.ingredientId == ingredientId && entry.grams > 0 &&
                    (entry.bestBeforeIsoDate?.let(::parseDate)?.let { !it.isBefore(today) } ?: true)
            }.sortedWith(compareBy<Int> { updated[it].bestBeforeIsoDate == null }
                .thenBy { updated[it].bestBeforeIsoDate.orEmpty() })

            var remaining = requested
            usableLotIndices.forEach { index ->
                if (remaining > 0) {
                    val entry = updated[index]
                    val used = minOf(entry.grams, remaining)
                    updated[index] = entry.copy(grams = entry.grams - used)
                    remaining -= used
                }
            }
            val actuallyConsumed = requested - remaining
            if (actuallyConsumed > 0) consumed[ingredientId] = actuallyConsumed
            if (remaining > 0) untracked[ingredientId] = remaining
        }
        return PantryConsumptionResult(updated.filter { it.grams > 0 }, consumed, untracked)
    }

    fun parseDate(value: String): LocalDate? = try {
        LocalDate.parse(value).takeIf { it.toString() == value }
    } catch (_: DateTimeParseException) {
        null
    }
}
