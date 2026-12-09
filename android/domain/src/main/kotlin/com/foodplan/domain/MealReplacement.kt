package com.foodplan.domain

import kotlin.math.ceil

/**
 * A replacement must pass exactly the same domain filters as initial meal selection.
 * Then all seven-day totals and shopping lines are recomputed from the changed week.
 */
object MealReplacement {
    fun alternatives(
        profile: FoodProfile, votes: Map<String, TasteRating>,
        plan: PlanningResult.Success, day: Int, meal: Int,
        maxResults: Int = 12,
        favoriteRecipeIds: Set<String> = emptySet(),
        feedback: List<RecipeFeedback> = emptyList()
    ): List<OfflineRecipe> {
        require(maxResults in 1..OfflineRecipes.recipes.size)
        val original = plan.days.getOrNull(day)?.meals?.getOrNull(meal)?.recipe ?: return emptyList()
        val parsed = AllergenTerms.parse(profile.allergens)
        if (parsed.unknown.isNotEmpty() || parsed.terms.isNotEmpty()) return emptyList()
        // Unknown package-level cross-contact disallows replacements under food allergies.
        val disliked = IngredientRestrictions.parse(profile.disliked)
        if (disliked.unknown.isNotEmpty()) return emptyList()
        val normalized = profile.copy(
            allergens=parsed.terms.joinToString(","),
            disliked=disliked.ingredientIds.joinToString(",")
        )
        val untouchedMeals = plan.days.flatMapIndexed { dayIndex, plannedDay ->
            plannedDay.meals.filterIndexed { mealIndex, _ ->
                dayIndex != day || mealIndex != meal
            }
        }
        if (PlannedWeekEligibility.incompatibleRecipeIds(
                normalized, untouchedMeals, votes
            ).isNotEmpty()
        ) return emptyList()
        val candidates = OfflineRecipes.recipes.filter { it.type == original.type && it.id != original.id }
        // Reuse groceries already present in the week's own planned shopping list.
        // This only boosts recommendations; it never proves that a replacement
        // costs less. Basket and packs are recalculated after an actual swap.
        val plannedProducts = plan.shopping.associate { need ->
            need.ingredient.id to need.requiredGrams
        }
        val graphBonus = FoodPlanRecipeNetwork.catalog.scoreBonuses(plannedProducts)
        val ranked = RecipeRanker.rank(
            normalized, candidates.map(OfflineRecipes::toCandidate), votes,
            ingredientNetworkBonus = graphBonus,
            favoriteRecipeIds = favoriteRecipeIds,
            feedback = feedback
        )
        return ranked.ranked.take(maxResults).map { scored ->
            candidates.first { it.id == scored.recipe.id }
        }
    }

    fun replace(
        profile: FoodProfile, votes: Map<String, TasteRating>,
        plan: PlanningResult.Success, day: Int, meal: Int,
        newRecipeId: String, pantryGrams: Map<String, Int> = emptyMap(),
        favoriteRecipeIds: Set<String> = emptySet(),
        feedback: List<RecipeFeedback> = emptyList()
    ): PlanningResult {
        val old = plan.days.getOrNull(day)?.meals?.getOrNull(meal)
            ?: return PlanningResult.Blocked(listOf("Такого приёма пищи нет."))
        val untouchedMeals = plan.days.flatMapIndexed { dayIndex, plannedDay ->
            plannedDay.meals.filterIndexed { mealIndex, _ ->
                dayIndex != day || mealIndex != meal
            }
        }
        if (PlannedWeekEligibility.incompatibleRecipeIds(
                profile, untouchedMeals, votes
            ).isNotEmpty()
        ) return PlanningResult.Blocked(listOf(
            "Изменились ограничения или техника: пересоберите неделю, " +
                "прежде чем заменять отдельное блюдо."
        ))
        val replacement = alternatives(profile, votes, plan, day, meal,
            maxResults = OfflineRecipes.recipes.size,
            favoriteRecipeIds = favoriteRecipeIds, feedback = feedback)
            .firstOrNull { it.id == newRecipeId }
            ?: return PlanningResult.Blocked(listOf(
                "Рецепт нельзя использовать с текущими ограничениями."
            ))
        return replaceRankedAlternative(
            profile, votes, plan, day, meal, replacement, pantryGrams
        )
    }

    /**
     * Apply a candidate previously returned by alternatives for these exact inputs.
     * BudgetWeekRefiner evaluates many candidates; repeating the full catalog
     * ranking for each candidate can occupy every DefaultDispatcher worker.
     */
    internal fun replaceRankedAlternative(
        profile: FoodProfile,
        votes: Map<String, TasteRating>,
        plan: PlanningResult.Success,
        day: Int,
        meal: Int,
        replacement: OfflineRecipe,
        pantryGrams: Map<String, Int> = emptyMap()
    ): PlanningResult {
        val old = plan.days.getOrNull(day)?.meals?.getOrNull(meal)
            ?: return PlanningResult.Blocked(listOf("Такого приёма пищи нет."))
        val canonicalReplacement = OfflineRecipes.recipes.firstOrNull {
            it.id == replacement.id
        }
        if (canonicalReplacement != replacement || replacement.id == old.recipe.id ||
            replacement.type != old.recipe.type
        ) return PlanningResult.Blocked(listOf(
            "Рецепт нельзя использовать с текущими ограничениями."
        ))
        val untouchedMeals = plan.days.flatMapIndexed { dayIndex, plannedDay ->
            plannedDay.meals.filterIndexed { mealIndex, _ ->
                dayIndex != day || mealIndex != meal
            }
        }
        if (PlannedWeekEligibility.incompatibleRecipeIds(
                profile, untouchedMeals, votes
            ).isNotEmpty()
        ) return PlanningResult.Blocked(listOf(
            "Изменились ограничения или техника: пересоберите неделю, " +
                "прежде чем заменять отдельное блюдо."
        ))
        val days = plan.days.mapIndexed { index, item ->
            if (index != day) item else {
                val updated = item.meals.toMutableList()
                updated[meal] = PlannedMeal(replacement, old.servings,
                    OfflineRecipes.nutrition(replacement) * old.servings)
                PlannedDay(index, updated)
            }
        }
        val remainingConflicts = PlannedWeekEligibility.incompatibleRecipeIds(
            profile, days.flatMap { it.meals }, votes
        )
        if (remainingConflicts.isNotEmpty()) return PlanningResult.Blocked(listOf(
            "После замены в меню остаются блюда, несовместимые с текущими ограничениями. " +
                "пересоберите неделю."
        ))
        val shopping = ShoppingAggregation.fromDays(days, profile.household.toInt(), pantryGrams)
        val warnings = SevenDayPlanner.refreshEnergyTargetWarnings(
            plan.warnings, days, plan.calorieTargetEstimate)
        return PlanningResult.Success(days, shopping,
            plan.calorieTargetEstimate, warnings)
    }
}
