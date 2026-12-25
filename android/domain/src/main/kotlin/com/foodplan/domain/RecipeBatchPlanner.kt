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
        RecipeBatchStoragePolicy.rejectionMessage(profile, cookingDays)?.let {
            return PlanningResult.Blocked(listOf(it))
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
        val keepPin = start.isPinned && sameType.id == start.recipe.id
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
                            selectedEffort = effort, isPinned = keepPin)
                    oldBatchTouched -> meal.copy(batchStartDay = null, batchDays = 1)
                    else -> meal
                }
            }
            PlannedDay(day.index, meals)
        }
        // Recheck every retained meal after a profile change. Per-meal effort
        // overrides remain intact; all hard profile gates still apply.
        val incompatibleRemainingMeals = PlannedWeekEligibility.incompatibleRecipeIds(
            profile, updated.flatMap { it.meals }, votes
        )
        if (incompatibleRemainingMeals.isNotEmpty()) return PlanningResult.Blocked(listOf(
            "Изменились ограничения или техника: пересоберите всю неделю, " +
                "прежде чем заменять отдельное блюдо."
        ))
        val shopping = ShoppingAggregation.fromDays(
            updated, profile.household.toInt(), pantryGrams)
        val warnings = SevenDayPlanner.refreshEnergyTargetWarnings(
            current.warnings, updated, current.calorieTargetEstimate)
        return PlanningResult.Success(updated, shopping,
            current.calorieTargetEstimate, warnings)
    }

    /**
     * Rebuild one selected day while keeping the other days' dishes intact.
     * Any multi-day preparation crossing the regenerated day is detached on
     * its other days so the saved plan no longer claims they share a batch.
     */
    fun regenerateDay(
        profile: FoodProfile,
        votes: Map<String, TasteRating>,
        current: PlanningResult.Success,
        dayIndex: Int,
        pantryGrams: Map<String, Int> = emptyMap(),
        favoriteRecipeIds: Set<String> = emptySet(),
        feedback: List<RecipeFeedback> = emptyList()
    ): PlanningResult {
        val errors = ProfileValidator.errors(profile)
        if (errors.isNotEmpty()) return PlanningResult.Blocked(errors)
        if (profile.age.toInt() < 18) return PlanningResult.Blocked(listOf(
            "Индивидуальные планы питания для несовершеннолетних пока недоступны."))
        if (current.days.size != 7 || current.days.map { it.index } != (0..6).toList())
            return PlanningResult.Blocked(listOf(
                "Для изменения дня нужен сохранённый план на семь дней."))
        if (dayIndex !in current.days.indices || current.days[dayIndex].meals.isEmpty())
            return PlanningResult.Blocked(listOf("Выбранный день не найден."))
        if (current.days[dayIndex].meals.all { it.isPinned })
            return PlanningResult.Blocked(listOf(
                "Все блюда этого дня закреплены. Открепите одно блюдо, чтобы подобрать замену."))
        if (pantryGrams.values.any { it < 0 }) return PlanningResult.Blocked(listOf(
            "Количество продуктов дома не может быть отрицательным."))

        // Validate the existing week against the current strict settings first;
        // old saved recipes must never be used to bypass newly edited rules.
        val intoleranceInput = profile.foodPortrait.restrictions.intoleranceTerms
            .joinToString(",")
        val allergies = AllergenTerms.parse(profile.allergens)
        val intolerances = AllergenTerms.parse(intoleranceInput)
        if (allergies.unknown.isNotEmpty() || intolerances.unknown.isNotEmpty())
            return PlanningResult.Blocked(listOf(
                "Не распознаны аллергены или непереносимости. Уточните ограничения перед изменением меню."))
        if (allergies.terms.isNotEmpty() || intolerances.terms.isNotEmpty())
            return PlanningResult.Blocked(listOf(
                "При аллергии или непереносимости состав выбранных товаров пока не подтверждён."))
        val disliked = IngredientRestrictions.parse(profile.disliked)
        if (disliked.unknown.isNotEmpty()) return PlanningResult.Blocked(listOf(
            "Неизвестные исключённые продукты: ${disliked.unknown.joinToString()}."))
        val excluded = disliked.ingredientIds +
            profile.foodPortrait.restrictions.excludedIngredientIds
        if (excluded.any { it !in OfflineRecipes.ingredients })
            return PlanningResult.Blocked(listOf("Не распознаны продукты-исключения."))
        val normalized = profile.copy(disliked = excluded.joinToString(","))
        val currentRecipes = current.days.flatMap { it.meals }.map { it.recipe }
        val currentEligibility = RecipeRanker.rank(normalized,
            currentRecipes.distinctBy { it.id }.map(OfflineRecipes::toCandidate), votes,
            favoriteRecipeIds = favoriteRecipeIds, feedback = feedback)
        val unsafeCurrentIds = currentEligibility.rejected.keys
        if (currentRecipes.any { it.id in unsafeCurrentIds }) return PlanningResult.Blocked(listOf(
            "Изменились ограничения или кухня: в текущем меню есть неподходящие блюда. " +
                "Пересоберите неделю перед изменением отдельного дня."))

        val usedElsewhere = current.days.filterIndexed { index, _ -> index != dayIndex }
            .flatMap { it.meals }.groupingBy { it.recipe.id }.eachCount().toMutableMap()
        val pinnedMeals = current.days[dayIndex].meals.filter { it.isPinned }
        val usedOnRegeneratedDay = pinnedMeals.mapTo(mutableSetOf()) { it.recipe.id }
        val graphInputs = current.shopping.associate { it.ingredient.id to it.requiredGrams }
        val graphBonus = FoodPlanRecipeNetwork.catalog.scoreBonuses(graphInputs)
        val varietyFirst = profile.foodPortrait.routine.repetitionPreference ==
            MealRepetitionPreference.VARIETY_FIRST
        val replacementMeals = mutableListOf<PlannedMeal>()

        current.days[dayIndex].meals.forEach { oldMeal ->
            if (oldMeal.isPinned) {
                replacementMeals += oldMeal
                return@forEach
            }
            val pool = OfflineRecipes.recipes.filter { recipe ->
                recipe.type == oldMeal.recipe.type && recipe.id != oldMeal.recipe.id &&
                    (!varietyFirst || (recipe.id !in usedElsewhere &&
                        recipe.id !in usedOnRegeneratedDay))
            }
            val repeatCounts = usedElsewhere.toMutableMap().apply {
                usedOnRegeneratedDay.forEach { id ->
                    this[id] = (this[id] ?: 0) + 1
                }
            }
            val ranked = RecipeRanker.rank(normalized,
                pool.map(OfflineRecipes::toCandidate), votes,
                repeatCounts = repeatCounts,
                ingredientNetworkBonus = graphBonus,
                favoriteRecipeIds = favoriteRecipeIds,
                feedback = feedback).ranked
            val selected = ranked.firstOrNull()?.recipe?.id?.let { recipeId ->
                OfflineRecipes.recipes.firstOrNull { it.id == recipeId }
            } ?: return PlanningResult.Blocked(listOf(
                "Не нашлось другого совместимого блюда для этого приёма пищи. " +
                    "Сохранённая неделя осталась без изменений."))
            usedOnRegeneratedDay += selected.id
            replacementMeals += PlannedMeal(selected, oldMeal.servings,
                OfflineRecipes.nutrition(selected) * oldMeal.servings)
        }

        val updatedDays = current.days.mapIndexed { index, day ->
            if (index == dayIndex) PlannedDay(index, replacementMeals)
            else PlannedDay(index, day.meals.mapIndexed { slot, meal ->
                val batchStart = meal.batchStartDay
                val intersectsRegeneratedDay = batchStart != null &&
                    dayIndex in batchStart until batchStart + meal.batchDays &&
                    current.days[dayIndex].meals.getOrNull(slot)?.isPinned != true
                if (intersectsRegeneratedDay) meal.copy(batchStartDay = null, batchDays = 1)
                else meal
            })
        }
        val shopping = ShoppingAggregation.fromDays(
            updatedDays, profile.household.toInt(), pantryGrams)
        val warnings = SevenDayPlanner.refreshEnergyTargetWarnings(
            current.warnings, updatedDays, current.calorieTargetEstimate)
        return PlanningResult.Success(updatedDays, shopping,
            current.calorieTargetEstimate, warnings)
    }

    fun alternatives(
        profile: FoodProfile, votes: Map<String, TasteRating>,
        plan: PlanningResult.Success, day: Int, slot: Int,
        effort: CookingEffort
    ): List<OfflineRecipe> = MealReplacement.alternatives(
        profile.copy(cookingEffort = effort), votes, plan, day, slot)
}
