package com.foodplan.domain

/**
 * One offline entry point for the two normal user actions: assembling the
 * weekly menu, and previewing ingredient-first replacement recipes.
 *
 * This does not invent new culinary methods, prices or allergen evidence.
 * It reuses the same recipe eligibility, batching and shopping rules as
 * the existing production UI.
 */
data class RecipeReplacementPreview(
    val recipe: OfflineRecipe,
    /** Already represented by a positive weekly ingredient demand. */
    val reusedIngredientIds: Set<String>,
    /** Completely new types of goods added to this week's shopping. */
    val newIngredientIds: Set<String>,
    /** Existing shopping types whose quantities rise after the substitution. */
    val increasedPurchaseGrams: Map<String, Int>,
    val removedIngredientIds: Set<String>,
    /** Exact recalculation of all seven days, not a standalone recipe estimate. */
    val previewShopping: List<ShoppingNeed>,
    /** Unknown without complete source-matched offers for every purchased line. */
    val fitsBudget: Boolean?,
    val tasteScore: Int,
    /** Sources used for the priced portion of the exact whole-week preview. */
    val budgetPriceSources: Set<BasketPriceSource> = emptySet()
)

object RecipeConstructor {
    fun constructWeek(
        profile: FoodProfile,
        votes: Map<String, TasteRating> = emptyMap(),
        pantryGrams: Map<String, Int> = emptyMap(),
        offers: List<RetailerOffer> = emptyList(),
        nowEpochMs: Long = 0L,
        favoriteRecipeIds: Set<String> = emptySet(),
        feedback: List<RecipeFeedback> = emptyList()
    ): PlanningResult {
        val built = SevenDayPlanner.plan(profile, votes, pantryGrams, favoriteRecipeIds, feedback)
        if (built !is PlanningResult.Success || offers.isEmpty()) return built
        val store = profile.stores.sorted().firstOrNull() ?: return built
        return BudgetWeekRefiner.refine(
            built, profile, votes, offers, store, nowEpochMs, pantryGrams,
            favoriteRecipeIds = favoriteRecipeIds,
            feedback = feedback,
            selectedStores = profile.stores,
            maxStoreVisits = profile.maxStoreVisits.coerceIn(1, profile.stores.size)
        ).plan
    }

    /** Regenerate only one selected day, preserving the rest of the week. */
    fun regenerateDay(
        profile: FoodProfile,
        votes: Map<String, TasteRating>,
        current: PlanningResult.Success,
        dayIndex: Int,
        pantryGrams: Map<String, Int> = emptyMap(),
        offers: List<RetailerOffer> = emptyList(),
        nowEpochMs: Long = 0L,
        favoriteRecipeIds: Set<String> = emptySet(),
        manualPriceKopeksByIngredient: Map<String, Long> = emptyMap(),
        manualPackGramsByIngredient: Map<String, Int> = emptyMap(),
        feedback: List<RecipeFeedback> = emptyList()
    ): PlanningResult {
        val result = RecipeBatchPlanner.regenerateDay(
            profile, votes, current, dayIndex, pantryGrams, favoriteRecipeIds, feedback
        )
        val regenerated = result as? PlanningResult.Success ?: return result
        val store = profile.stores.sorted().firstOrNull() ?: return regenerated
        val budget = WeeklyBudget.parse(profile.budgetRub) ?: return regenerated
        // Price optimization may swap only meals in the requested day. Other
        // selections are explicit user decisions and remain fixed.
        val lockedMeals = regenerated.days.flatMapIndexed { day, plannedDay ->
            if (day == dayIndex) emptyList()
            else plannedDay.meals.indices.map { day to it }
        }.toSet()
        return BudgetWeekRefiner.refine(
            regenerated, profile, votes, offers, store, budget.toLong(), pantryGrams,
            lockedMeals = lockedMeals,
            favoriteRecipeIds = favoriteRecipeIds,
            manualPriceKopeksByIngredient = manualPriceKopeksByIngredient,
            manualPackGramsByIngredient = manualPackGramsByIngredient,
            feedback = feedback,
            selectedStores = profile.stores,
            maxStoreVisits = profile.maxStoreVisits.coerceIn(1, profile.stores.size),
            manualPricesByStore = mapOf(store to manualPriceKopeksByIngredient),
            manualPackGramsByStore = mapOf(store to manualPackGramsByIngredient)
        ).plan
    }

    /**
     * Hard compatibility first; calculate a new whole-week shopping list for
     * every permitted candidate; prefer reusing existing goods without
     * assuming that already-listed grams are free or unlimited.
     */
    fun suggestReplacements(
        profile: FoodProfile,
        votes: Map<String, TasteRating>,
        current: PlanningResult.Success,
        day: Int,
        meal: Int,
        effort: CookingEffort,
        cookingDays: Int = 1,
        pantryGrams: Map<String, Int> = emptyMap(),
        offers: List<RetailerOffer> = emptyList(),
        nowEpochMs: Long = 0L,
        maxResults: Int = 12,
        /** User-selected known ingredient IDs (including pantry-only items); empty means the weekly basket. */
        selectedIngredientIds: Set<String> = emptySet(),
        /** Exact IDs of liked dishes, never a bypass for safety filters. */
        favoriteRecipeIds: Set<String> = emptySet(),
        /** Fresh user estimates; never represented as retailer observations. */
        manualPriceKopeksByIngredient: Map<String, Long> = emptyMap(),
        manualPackGramsByIngredient: Map<String, Int> = emptyMap(),
        feedback: List<RecipeFeedback> = emptyList()
    ): List<RecipeReplacementPreview> {
        require(maxResults > 0)
        if (day !in current.days.indices ||
            current.days[day].meals.getOrNull(meal) == null ||
            cookingDays !in 1..(current.days.size - day) ||
            pantryGrams.values.any { it < 0 } ||
            selectedIngredientIds.any { it !in OfflineRecipes.ingredients }) return emptyList()

        val allergies = AllergenTerms.parse(profile.allergens)
        if (allergies.unknown.isNotEmpty() || allergies.terms.isNotEmpty())
            return emptyList()
        val dislikes = IngredientRestrictions.parse(profile.disliked)
        if (dislikes.unknown.isNotEmpty()) return emptyList()
        val normalized = profile.copy(
            allergens = "",
            disliked = dislikes.ingredientIds.joinToString(","),
            cookingEffort = effort
        )
        val original = current.days[day].meals[meal].recipe
        val candidatePool = OfflineRecipes.recipes.filter { recipe ->
            recipe.type == original.type && recipe.id != original.id
        }
        val weighted = RecipeRanker.rank(
            normalized, candidatePool.map(OfflineRecipes::toCandidate), votes,
            feedback = feedback
        ).ranked.associate { it.recipe.id to it.score }
        val before = current.shopping.filter { it.requiredGrams > 0 }
            .associateBy { it.ingredient.id }
        val oldTypes = before.keys
        // Explicitly chosen ingredients may already be at home and therefore
        // absent from the BUY list. Restricting them to oldTypes caused valid
        // ingredient-first searches to return no recipes at all.
        val selectedProducts = if (selectedIngredientIds.isEmpty()) oldTypes
            else selectedIngredientIds
        if (selectedProducts.isEmpty()) return emptyList()
        val store = profile.stores.singleOrNull()
        val budget = WeeklyBudget.parse(profile.budgetRub)
        val options = ArrayList<RecipeReplacementPreview>()

        for (recipe in candidatePool) {
            val taste = weighted[recipe.id] ?: continue
            // The second module is product-first: require at least one link
            // to the explicitly selected weekly goods, not arbitrary dishes.
            if (recipe.ingredients.none { it.id in selectedProducts }) continue
            // Use the exact public replacement procedure, including potential
            // batch overlaps and the one-time weekly pantry deduction.
            val updated = RecipeBatchPlanner.apply(
                profile, votes, current, day, meal, recipe.id,
                cookingDays, effort, pantryGrams
            ) as? PlanningResult.Success ?: continue
            val shopping = updated.shopping
            val after = shopping.filter { it.requiredGrams > 0 }
                .associateBy { it.ingredient.id }
            val newGoods = after.keys - oldTypes
            val reusedGoods = recipe.ingredients.map { it.id }.toSet().intersect(oldTypes)
            val increased = after.mapNotNull { (id, need) ->
                val baseline = before[id]?.grams ?: return@mapNotNull null
                val delta = need.grams - baseline
                if (delta > 0) id to delta else null
            }.toMap()
            val removed = oldTypes - after.keys
            val basket = if ((offers.isNotEmpty() || manualPriceKopeksByIngredient.isNotEmpty()) &&
                store != null && budget != null) {
                BudgetBasketOptimizer.choose(
                    shopping, offers, profile.city, store, budget.toLong(), nowEpochMs,
                    manualPriceKopeksByIngredient = manualPriceKopeksByIngredient,
                    manualPackGramsByIngredient = manualPackGramsByIngredient
                )
            } else null
            options.add(RecipeReplacementPreview(
                recipe, reusedGoods, newGoods, increased, removed, shopping,
                basket?.fitsBudget, taste,
                basket?.items?.map { it.priceSource }?.toSet().orEmpty()
            ))
        }
        return options.sortedWith(
            compareBy<RecipeReplacementPreview> {
                when (it.fitsBudget) {
                    true -> 0
                    null -> 1
                    false -> 2
                }
            }.thenByDescending { preview ->
                // Explicitly selected products are the primary graph signal:
                // two matching links outrank one, after the budget gate.
                // With no selection preserve the basket-minimizing default.
                if (selectedIngredientIds.isEmpty()) 0
                else preview.recipe.ingredients.map { it.id }.toSet()
                    .intersect(selectedProducts).size
            }.thenBy { it.newIngredientIds.size }
                .thenBy { it.increasedPurchaseGrams.size }
                .thenByDescending { if (it.recipe.id in favoriteRecipeIds) 1 else 0 }
                .thenByDescending { it.reusedIngredientIds.size }
                .thenByDescending { it.tasteScore }
                .thenBy { it.recipe.id }
        ).take(maxResults)
    }
}
