package com.foodplan.domain

/**
 * A retailer-price-aware iteration over an already safety-filtered 7-day plan.
 * It never assumes unpriced goods cost zero and NEVER guarantees nutritional adequacy.
 * All variants are obtained through the same restrictions as the standard meal replacement.
 */
data class BudgetWeekResult(
    val plan: PlanningResult.Success,
    val basket: BudgetBasket,
    val numberOfMealChanges: Int,
    val status: BudgetWeekStatus
)
enum class BudgetWeekStatus { MISSING_PRICES, WITHIN_BUDGET, OVER_BUDGET }

object BudgetWeekRefiner {
    private val proteins = setOf("chicken","turkey","beef","pork","cod","salmon","tofu")
    // Limit full-week re-quotes while preserving the top-ranked eligible pool.
    // A broad catalog otherwise multiplies every week slot by every recipe and
    // can keep the UI waiting for minutes when current prices exceed budget.
    private const val MAX_BUDGET_CANDIDATES_PER_SLOT = 48

    fun refine(
        plan: PlanningResult.Success,
        profile: FoodProfile,
        votes: Map<String, TasteRating>,
        offers: List<RetailerOffer>,
        store: String,
        nowEpochMs: Long,
        pantryGrams: Map<String, Int> = emptyMap(),
        /** Explicit meal choices and multi-day batches are immutable user decisions. */
        lockedMeals: Set<Pair<Int, Int>> = emptySet(),
        favoriteRecipeIds: Set<String> = emptySet(),
        /** Fresh, city/store-scoped estimates supplied by the UI. Never retailer observations. */
        manualPriceKopeksByIngredient: Map<String, Long> = emptyMap(),
        manualPackGramsByIngredient: Map<String, Int> = emptyMap(),
        feedback: List<RecipeFeedback> = emptyList(),
        selectedStores: Set<String> = setOf(store),
        maxStoreVisits: Int = 1,
        manualPricesByStore: Map<String, Map<String, Long>> = emptyMap(),
        manualPackGramsByStore: Map<String, Map<String, Int>> = emptyMap(),
        checkCancellation: () -> Unit = {}
    ): BudgetWeekResult {
        checkCancellation()
        val budget=WeeklyBudget.parse(profile.budgetRub)?.toLong()
            ?: return BudgetWeekResult(plan,unpriced(plan,profile),0,BudgetWeekStatus.MISSING_PRICES)
        fun shopping(days:List<PlannedDay>) =
            ShoppingAggregation.fromDays(days,profile.household.toInt(),pantryGrams)
        fun quote(needs:List<ShoppingNeed>): BudgetBasket =
            if (selectedStores.size <= 1) {
                BudgetBasketOptimizer.choose(
                    needs, offers, profile.city,
                    selectedStores.singleOrNull() ?: store, budget, nowEpochMs,
                    manualPriceKopeksByIngredient, manualPackGramsByIngredient
                )
            } else {
                MultiStoreBasketOptimizer.choose(
                    needs, offers, profile.city, selectedStores,
                    maxStoreVisits.coerceIn(1, selectedStores.size), budget, nowEpochMs,
                    manualPricesByStore, manualPackGramsByStore
                ).basket
            }
        var working=plan
        var workingNeeds=shopping(working.days)
        var quoted=quote(workingNeeds)
        checkCancellation()
        var changes=0
        // Partial prices can still prove that the known subtotal exceeds the
        // budget. Only accept swaps that lower priced cost without increasing
        // unknown purchase needs; an incomplete week remains UNKNOWN.
        while (quoted.fitsBudget==false && changes<5) {
            checkCancellation()
            var best: PlanningResult.Success?=null
            var bestNeeds: List<ShoppingNeed>?=null
            var bestQuote: BudgetBasket?=null
            var savings=0L
            for (day in working.days.indices) {
                checkCancellation()
                for (slot in working.days[day].meals.indices) {
                    checkCancellation()
                    val meal=working.days[day].meals[slot]
                    if (isUserLocked(day,slot,meal,lockedMeals)) continue
                    checkCancellation()
                    val choices=MealReplacement.alternatives(
                        profile,votes,working,day,slot,
                        maxResults=OfflineRecipes.recipes.size,
                        favoriteRecipeIds=favoriteRecipeIds,
                        feedback=feedback)
                        .asSequence()
                        .filter { calorieComparable(meal.recipe,it) }
                        .take(MAX_BUDGET_CANDIDATES_PER_SLOT)
                        .toList()
                    checkCancellation()
                    for (candidate in choices) {
                        checkCancellation()
                        val alternative = MealReplacement.replaceRankedAlternative(
                            profile, votes, working, day, slot, candidate, pantryGrams
                        ) as? PlanningResult.Success ?: continue
                        val alternativeNeeds=shopping(alternative.days)
                        val price=quote(alternativeNeeds)
                        val reduction=provenKnownSubtotalReduction(
                            quoted,workingNeeds,price,alternativeNeeds
                        ) ?: continue
                        if (reduction>savings) {
                            savings=reduction
                            best=alternative
                            bestNeeds=alternativeNeeds
                            bestQuote=price
                        }
                    }
                }
            }
            if (best==null || bestNeeds==null || bestQuote==null) break
            working=best
            workingNeeds=bestNeeds
            quoted=bestQuote
            changes++
        }
        // Extra budget makes room for more food diversity, not unnecessary
        // spending on identical ingredients. All candidates must still fit.
        val minPrice=quoted.cheapestCompleteBasketKopeks ?: 0L
        checkCancellation()
        if (quoted.fitsBudget==true && minPrice>0L &&
            quoted.budgetKopeks>=minPrice*2L) {
            repeat(3) {
                checkCancellation()
                val seen=proteinTypes(working)
                var upgrade: PlanningResult.Success?=null
                var upgradeNeeds: List<ShoppingNeed>?=null
                var upgradeBasket: BudgetBasket?=null
                var newDiversity=seen.size
                for (day in working.days.indices) {
                    checkCancellation()
                    for (slot in working.days[day].meals.indices) {
                        checkCancellation()
                        val meal=working.days[day].meals[slot]
                        if (meal.recipe.type!=MealType.MAIN ||
                            isUserLocked(day,slot,meal,lockedMeals)) continue
                        // Ranking bonuses can push otherwise viable alternatives
                        // below the old 200-recipe cutoff as the catalogue grows.
                        // Search the full eligible pool, then limit only candidates
                        // that meet BOTH protein diversity and energy constraints.
                        checkCancellation()
                        val choices=MealReplacement.alternatives(
                            profile,votes,working,day,slot,
                            maxResults=OfflineRecipes.recipes.size,
                            favoriteRecipeIds=favoriteRecipeIds,
                            feedback=feedback)
                            .asSequence()
                            .filter { candidate ->
                                calorieComparable(meal.recipe,candidate) &&
                                candidate.ingredients.any { it.id in proteins && it.id !in seen }
                            }
                            .take(32).toList()
                        checkCancellation()
                        for (candidate in choices) {
                            checkCancellation()
                            if (!calorieComparable(meal.recipe,candidate)) continue
                            val option=MealReplacement.replaceRankedAlternative(
                                profile, votes, working, day, slot, candidate, pantryGrams
                            ) as? PlanningResult.Success ?: continue
                            val variety=proteinTypes(option).size
                            if (variety<=newDiversity) continue
                            val optionNeeds=shopping(option.days)
                            val next=quote(optionNeeds)
                            if (next.fitsBudget != true) continue
                            newDiversity=variety
                            upgrade=option
                            upgradeNeeds=optionNeeds
                            upgradeBasket=next
                        }
                    }
                }
                if (upgrade!=null && upgradeNeeds!=null && upgradeBasket!=null) {
                    working=upgrade
                    workingNeeds=upgradeNeeds
                    quoted=upgradeBasket
                    changes++
                }
            }
        }
        checkCancellation()
        return BudgetWeekResult(working,quoted,changes,
            if(!quoted.complete) BudgetWeekStatus.MISSING_PRICES
            else if(quoted.fitsBudget==true) BudgetWeekStatus.WITHIN_BUDGET
            else BudgetWeekStatus.OVER_BUDGET)
    }

    private fun isUserLocked(day: Int, slot: Int, meal: PlannedMeal,
                             explicit: Set<Pair<Int,Int>>) =
        (day to slot) in explicit || meal.batchStartDay != null ||
            meal.selectedEffort != null || meal.isPinned

    private fun proteinTypes(plan: PlanningResult.Success): Set<String> =
        plan.days.flatMap { it.meals }.flatMap { it.recipe.ingredients }
            .map { it.id }.filter { it in proteins }.toSet()

    private fun calorieComparable(old: OfflineRecipe,next: OfflineRecipe): Boolean {
        val a=OfflineRecipes.nutrition(old).kcal
        val b=OfflineRecipes.nutrition(next).kcal
        return a>0 && b/a in 0.8..1.25
    }

    /**
     * Compare known package subtotals only when the candidate does not make
     * unpriced purchase needs harder to satisfy. A complete candidate is a
     * proven improvement only when its full price is below the old lower bound.
     */
    private fun provenKnownSubtotalReduction(
        current: BudgetBasket,
        currentNeeds: List<ShoppingNeed>,
        candidate: BudgetBasket,
        candidateNeeds: List<ShoppingNeed>
    ): Long? {
        if (candidate.estimatedTotalKopeks >= current.estimatedTotalKopeks) return null
        if (current.complete && !candidate.complete) return null
        if (!current.complete && !candidate.complete) {
            val currentMissing = current.missingIngredientIds.toSet()
            val candidateMissing = candidate.missingIngredientIds.toSet()
            if (!currentMissing.containsAll(candidateMissing)) return null
            val currentGrams = currentNeeds.associate { it.ingredient.id to it.grams }
            val candidateGrams = candidateNeeds.associate { it.ingredient.id to it.grams }
            if (candidateMissing.any { id ->
                    val oldGrams = currentGrams[id] ?: return@any true
                    val newGrams = candidateGrams[id] ?: return@any true
                    newGrams > oldGrams
                }) return null
        }
        return current.estimatedTotalKopeks - candidate.estimatedTotalKopeks
    }

    private fun unpriced(plan: PlanningResult.Success,profile: FoodProfile): BudgetBasket =
        BudgetBasket(
            emptyList(),plan.shopping.filter { it.grams>0 }.map { it.ingredient.id },
            (WeeklyBudget.parse(profile.budgetRub)?.toLong() ?: 0L).coerceAtLeast(0L)*100L,
            0L,null,null,false,0,0
        )
}
