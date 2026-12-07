package com.foodplan.domain

/**
 * One meal preparation reused on consecutive days at the same meal slot.
 * Each day still records one serving per person: weekly shopping aggregation
 * counts the total ONCE per consumed serving, not once for each day cooked.
 */
object RecipeBatchPlanner {
    data class Preparation(
        val days: Int,
        val firstDay: Int,
        val effort: CookingEffort
    )

    fun apply(
        profile: FoodProfile,
        votes: Map<String, TasteRating>,
        current: PlanningResult.Success,
        startDay: Int,
        mealIndex: Int,
        recipeId: String,
        cookingDays: Int,
        effort: CookingEffort,
        pantryGrams: Map<String, Int> = emptyMap()
    ): PlanningResult {
        // Never trust a previously saved week against an edited profile.
        // Invalid settings or negative pantry quantities must block rather
        // than reach toInt()/shopping aggregation and crash.
        val errors = ProfileValidator.errors(profile)
        if (errors.isNotEmpty()) return PlanningResult.Blocked(errors)
        if (profile.age.toInt() < 18)
            return PlanningResult.Blocked(listOf("Индивидуальные планы питания для несовершеннолетних пока недоступны."))
        if (pantryGrams.values.any { it < 0 })
            return PlanningResult.Blocked(listOf("Количество продуктов дома не может быть отрицательным."))
        if (startDay !in current.days.indices || cookingDays !in 1..7 ||
            startDay + cookingDays > current.days.size ||
            current.days[startDay].meals.getOrNull(mealIndex) == null) {
            return PlanningResult.Blocked(listOf("Выбранное число дней не помещается в неделю."))
        }
        val allergy = AllergenTerms.parse(profile.allergens)
        if (allergy.unknown.isNotEmpty() || allergy.terms.isNotEmpty()) {
            return PlanningResult.Blocked(listOf(
                "Для пищевой аллергии нужен подтверждённый состав упаковок."))
        }
        val disliked = IngredientRestrictions.parse(profile.disliked)
        if (disliked.unknown.isNotEmpty()) {
            return PlanningResult.Blocked(listOf("Неизвестные исключённые продукты."))
        }
        val start = current.days[startDay].meals[mealIndex]
        val sameType = OfflineRecipes.recipes.firstOrNull {
            it.id == recipeId && it.type == start.recipe.type
        } ?: return PlanningResult.Blocked(listOf("Блюдо не найдено для выбранного приёма пищи."))
        val adjusted = profile.copy(cookingEffort = effort,
            allergens = "", disliked = disliked.ingredientIds.joinToString(","))
        val allowed = RecipeRanker.rank(adjusted,
            listOf(OfflineRecipes.toCandidate(sameType)), votes)
        if (allowed.ranked.isEmpty()) {
            return PlanningResult.Blocked(listOf(
                "Блюдо не подходит по ограничениям, кухонной технике, времени или усилиям."))
        }
        val baseServings = start.servings
        val updated = current.days.mapIndexed { dayIndex, day ->
            val meals = day.meals.mapIndexed { slotIndex, meal ->
                // A pre-existing batch is separated when any part is re-planned.
                val oldBatchTouched = meal.batchStartDay?.let { batchStart ->
                    // Detaching one day from a batch must clear the obsolete
                    // 'cooked for N days' label from ALL overlapping batch days.
                    batchStart < startDay + cookingDays &&
                        batchStart + meal.batchDays > startDay
                } ?: false
                when {
                    slotIndex != mealIndex -> meal
                    dayIndex in startDay until startDay + cookingDays ->
                        PlannedMeal(sameType, baseServings,
                            OfflineRecipes.nutrition(sameType) * baseServings,
                            batchStartDay = startDay, batchDays = cookingDays,
                            selectedEffort = effort)
                    oldBatchTouched -> meal.copy(batchStartDay = null, batchDays = 1)
                    else -> meal
                }
            }
            PlannedDay(day.index, meals)
        }
        // A replacement must not carry forward incompatible meals after the
        // user changes diet or dislikes. All 7 days, not just the new dish,
        // must still satisfy these hard ingredient/diet restrictions.
        val incompatibleRemainingMeals = updated.any { day -> day.meals.any { planned ->
            profile.diet !in OfflineRecipes.diets(planned.recipe) ||
                planned.recipe.ingredients.any { it.id in disliked.ingredientIds }
        } }
        if (incompatibleRemainingMeals) return PlanningResult.Blocked(listOf(
            "Изменились ограничения питания: пересоберите всю неделю, прежде чем заменять отдельное блюдо."
        ))
        val shopping = ShoppingAggregation.fromDays(
            updated, profile.household.toInt(), pantryGrams)
        val warnings = SevenDayPlanner.refreshEnergyTargetWarnings(
            current.warnings, updated, current.calorieTargetEstimate)
        return PlanningResult.Success(updated, shopping,
            current.calorieTargetEstimate, warnings)
    }

    fun alternatives(
        profile: FoodProfile, votes: Map<String, TasteRating>,
        plan: PlanningResult.Success, day: Int, slot: Int,
        effort: CookingEffort
    ): List<OfflineRecipe> = MealReplacement.alternatives(
        profile.copy(cookingEffort = effort), votes, plan, day, slot)
}
