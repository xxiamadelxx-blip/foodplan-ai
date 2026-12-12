package com.foodplan.domain

import kotlin.math.abs

/** Re-scales one meal, or its complete multi-day batch, without rebuilding the week. */
object MealPortionPlanner {
    private const val MIN_SERVINGS = 0.75
    private const val MAX_SERVINGS = 2.5

    fun changeServings(
        profile: FoodProfile,
        current: PlanningResult.Success,
        dayIndex: Int,
        mealIndex: Int,
        servings: Double,
        pantryGrams: Map<String, Int> = emptyMap()
    ): PlanningResult {
        val errors = ProfileValidator.errors(profile)
        if (errors.isNotEmpty()) return PlanningResult.Blocked(errors)
        if (profile.age.toInt() < 18) return PlanningResult.Blocked(listOf(
            "Индивидуальные планы питания для несовершеннолетних пока недоступны."))
        if (current.days.size != 7 || current.days.map { it.index } != (0..6).toList())
            return PlanningResult.Blocked(listOf(
                "Для изменения порции нужен сохранённый план на семь дней."))
        if (dayIndex !in current.days.indices ||
            current.days[dayIndex].meals.getOrNull(mealIndex) == null)
            return PlanningResult.Blocked(listOf("Выбранное блюдо не найдено."))
        if (!servings.isFinite() || servings !in MIN_SERVINGS..MAX_SERVINGS)
            return PlanningResult.Blocked(listOf(
                "Порция должна быть от 0,75 до 2,5 стандартной порции."))
        if (pantryGrams.values.any { it < 0 }) return PlanningResult.Blocked(listOf(
            "Количество продуктов дома не может быть отрицательным."))

        val allergyInput = profile.allergens
        val intoleranceInput = profile.foodPortrait.restrictions.intoleranceTerms
            .joinToString(",")
        val allergies = AllergenTerms.parse(allergyInput)
        val intolerances = AllergenTerms.parse(intoleranceInput)
        if (allergies.unknown.isNotEmpty() || intolerances.unknown.isNotEmpty())
            return PlanningResult.Blocked(listOf(
                "Не распознаны аллергены или непереносимости. Уточните ограничения перед изменением меню."))
        if (allergies.terms.isNotEmpty() || intolerances.terms.isNotEmpty())
            return PlanningResult.Blocked(listOf(
                "При аллергии или непереносимости состав выбранных товаров пока не подтверждён."))

        val parsedDislikes = IngredientRestrictions.parse(profile.disliked)
        if (parsedDislikes.unknown.isNotEmpty()) return PlanningResult.Blocked(listOf(
            "Неизвестные исключённые продукты: ${parsedDislikes.unknown.joinToString()}."))
        val excluded = parsedDislikes.ingredientIds +
            profile.foodPortrait.restrictions.excludedIngredientIds
        if (excluded.any { it !in OfflineRecipes.ingredients })
            return PlanningResult.Blocked(listOf("Не распознаны продукты-исключения."))
        val normalized = profile.copy(disliked = excluded.joinToString(","))
        val currentMeals = current.days.flatMap { it.meals }
        val eligible = RecipeRanker.rank(normalized,
            currentMeals.map { OfflineRecipes.toCandidate(it.recipe) }.distinctBy { it.id },
            emptyMap())
        if (currentMeals.any { it.recipe.id in eligible.rejected })
            return PlanningResult.Blocked(listOf(
                "Изменились ограничения или кухня: в текущем меню есть неподходящие блюда. " +
                    "Пересоберите неделю перед изменением порции."))

        val selected = current.days[dayIndex].meals[mealIndex]
        val startDay = selected.batchStartDay ?: dayIndex
        val endDay = startDay + selected.batchDays
        if (selected.batchDays !in 1..7 || startDay !in 0..dayIndex ||
            endDay > current.days.size || dayIndex !in startDay until endDay ||
            selected.batchStartDay == null && selected.batchDays != 1)
            return PlanningResult.Blocked(listOf(
                "Сведения о приготовлении этого блюда сохранены неполно. Сначала обновите неделю."))
        RecipeBatchStoragePolicy.rejectionMessage(profile, selected.batchDays)?.let {
            return PlanningResult.Blocked(listOf(it))
        }

        for (batchDay in startDay until endDay) {
            val counterpart = current.days[batchDay].meals.getOrNull(mealIndex)
                ?: return PlanningResult.Blocked(listOf(
                    "Не удалось проверить все порции блюда, приготовленного заранее."))
            if (counterpart.recipe.id != selected.recipe.id ||
                counterpart.batchStartDay != selected.batchStartDay ||
                counterpart.batchDays != selected.batchDays ||
                abs(counterpart.servings - selected.servings) > 1e-9 ||
                counterpart.isPinned != selected.isPinned)
                return PlanningResult.Blocked(listOf(
                    "План приготовления на несколько дней неполон. Сначала обновите неделю."))
        }

        val updatedDays = current.days.mapIndexed { index, day ->
            if (index !in startDay until endDay) day else day.copy(
                meals = day.meals.mapIndexed { slot, meal ->
                    if (slot != mealIndex) meal else meal.copy(
                        servings = servings,
                        nutrition = OfflineRecipes.nutrition(meal.recipe) * servings
                    )
                }
            )
        }
        val shopping = ShoppingAggregation.fromDays(
            updatedDays, profile.household.toInt(), pantryGrams)
        val warnings = SevenDayPlanner.refreshEnergyTargetWarnings(
            current.warnings, updatedDays, current.calorieTargetEstimate)
        return PlanningResult.Success(updatedDays, shopping,
            current.calorieTargetEstimate, warnings)
    }
}
