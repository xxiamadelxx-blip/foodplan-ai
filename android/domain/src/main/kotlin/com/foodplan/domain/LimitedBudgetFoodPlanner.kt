package com.foodplan.domain

import kotlin.math.max

/** Informational under-budget food availability, NOT a medically adequate meal plan.
 * Never invent prices. Live observations and explicitly typed prices remain distinct.
 */
enum class LimitedFoodStatus {
    PARTIAL_AFFORDABLE_FOOD, NO_RELIABLE_PRICES, NOTHING_AFFORDABLE,
    BLOCKED_SAFETY_RESTRICTIONS
}
enum class LimitedFoodNeedGapReason {
    NO_CURRENT_PRICE_OR_PACKAGE,
    PACKAGE_QUANTITY_UNKNOWN,
    NOT_IN_PARTIAL_BASKET,
    PURCHASE_UNIT_NOT_COMPARABLE
}
enum class LimitedFoodGroup(val displayLabel: String) {
    MEAL_BASE("картофель, крупы, макароны или бобовые"),
    PROTEIN("продукты с белком"),
    VEGETABLES("овощи")
}
enum class LimitedPriceOrigin { OBSERVED_LISTING, MANUALLY_ENTERED }
data class LimitedFoodLine(
    val ingredientId: String,
    val productName: String,
    val packageGrams: Int,
    val packages: Int,
    val totalKopeks: Long,
    val origin: LimitedPriceOrigin,
    val availability: ListingAvailability,
    val nutritionEstimate: Nutrition
)
data class LimitedFoodNeedGap(
    val ingredientId: String,
    val displayName: String,
    val requiredGrams: Int,
    val coveredGrams: Int,
    val uncoveredGrams: Int,
    val reason: LimitedFoodNeedGapReason
)
data class LimitedFoodBasket(
    val status: LimitedFoodStatus,
    val budgetKopeks: Long,
    val spentKopeks: Long,
    val lines: List<LimitedFoodLine>,
    val totalNutritionEstimate: Nutrition,
    /** Energy equivalent only: NOT a number of days a person can safely eat this food. */
    val equivalentDaysByCalories: Double?,
    val remainingWeekEnergyGapKcal: Double?,
    val warnings: List<String>,
    /** Product groups absent from selected, actually priced packages; not an adequacy result. */
    val missingFoodGroups: Set<LimitedFoodGroup> = emptySet(),
    /** Planned weekly needs not covered by this particular partial basket. */
    val uncoveredWeeklyNeeds: List<LimitedFoodNeedGap> = emptyList()
)

object LimitedBudgetFoodPlanner {
    private val staples = setOf("potato","rice","pasta","buckwheat","oats",
        "millet","lentils","chickpeas")
    private val proteins = setOf("chicken","turkey","beef","pork","cod",
        "salmon","tofu","egg","lentils","chickpeas","milk","cottage_cheese")
    private val vegetables = setOf("carrot","cabbage","broccoli","zucchini",
        "tomato","bell_pepper","cucumber","onion")
    private val animalMeat = setOf("chicken","turkey","beef","pork")
    private val fish = setOf("cod","salmon")
    private val dairyOrEgg = setOf("milk","cheese","cottage_cheese","yogurt","egg")
    // Recipe data uses edible/drained grams while retail offers may use a
    // different basis. Keep these foods out of the grams-only basket until a
    // sourced conversion exists; a can's net mass with brine is not drained
    // chickpea mass, just as pieces, millilitres and peel are not recipe grams.
    private val nonComparableRetailUnits = setOf("banana", "egg", "oil", "chickpeas")

    private data class Candidate(
        val id:String, val name:String, val grams:Int, val price:Long,
        val origin:LimitedPriceOrigin, val stock:ListingAvailability
    )

    fun choose(
        profile: FoodProfile,
        store: String,
        offers: List<RetailerOffer>,
        manualPricesKopeks: Map<String, Long>,
        nowEpochMs: Long,
        calorieTargetPerPerson: Int? = null,
        plannedNeeds: List<ShoppingNeed> = emptyList(),
        /** Manual pack size must be supplied by the user; ingredient defaults are not SKUs. */
        manualPackGramsByIngredient: Map<String, Int> = emptyMap()
    ): LimitedFoodBasket {
        val budgetRub = WeeklyBudget.parse(profile.budgetRub)
            ?: return blocked(0L,LimitedFoodStatus.BLOCKED_SAFETY_RESTRICTIONS,
                "Укажите целый бюджет от 100 до 100 000 ₽.")
        val budget=budgetRub*100L
        val allergies=AllergenTerms.parse(profile.allergens)
        if (allergies.unknown.isNotEmpty() || allergies.terms.isNotEmpty())
            return blocked(budget,LimitedFoodStatus.BLOCKED_SAFETY_RESTRICTIONS,
                "Без подтверждённых этикеток конкретных товаров нельзя подбирать продукты при пищевой аллергии.")
        // Religious food requirements cannot be validated from raw-food names,
        // nominal ingredient groups or public shop search snippets. A cheap
        // fallback must not bypass the same safety gate as the weekly planner.
        if (profile.diet !in setOf(
                "Всеядный", "Веганский", "Вегетарианский", "Пескетарианский"
            ))
            return blocked(budget, LimitedFoodStatus.BLOCKED_SAFETY_RESTRICTIONS,
                "Для выбранных правил питания необходимо подтверждение состава и происхождения конкретных товаров. Без этих данных автоматический подбор недоступен.")
        val disliked=IngredientRestrictions.parse(profile.disliked)
        if (disliked.unknown.isNotEmpty())
            return blocked(budget,LimitedFoodStatus.BLOCKED_SAFETY_RESTRICTIONS,
                "Неизвестные исключённые продукты нужно уточнить перед подбором.")
        val allowed: (String)->Boolean = { id ->
            id !in disliked.ingredientIds &&
                when(profile.diet) {
                    "Веганский" -> id !in animalMeat && id !in fish && id !in dairyOrEgg
                    "Вегетарианский" -> id !in animalMeat && id !in fish
                    "Пескетарианский" -> id !in animalMeat
                    else -> true
                }
        }
        val observations = RetailerOfferChecks.unambiguousOffers(
            offers, profile.city, store, nowEpochMs
        ).filter { o ->
            o.ingredientId in OfflineRecipes.ingredients && allowed(o.ingredientId)
        }.map { Candidate(it.ingredientId,it.productName,it.packGrams,
            it.priceKopeks,LimitedPriceOrigin.OBSERVED_LISTING,it.availability) }
        val manual = manualPricesKopeks.mapNotNull { (id,price) ->
            val food=OfflineRecipes.ingredients[id] ?: return@mapNotNull null
            val packGrams = manualPackGramsByIngredient[id]
                ?.takeIf { it in 1..50_000 } ?: return@mapNotNull null
            if (!allowed(id) || price !in 1L..10_000_000L) return@mapNotNull null
            Candidate(id,food.name,packGrams,price,
                LimitedPriceOrigin.MANUALLY_ENTERED,ListingAvailability.UNKNOWN)
        }
        val candidates=(observations+manual).filter { it.id !in nonComparableRetailUnits }
            .distinctBy { Triple(it.id,it.grams,it.origin) to it.price }
        if (candidates.isEmpty())
            return blocked(budget,LimitedFoodStatus.NO_RELIABLE_PRICES,
                "Нет актуальных наблюдаемых цен или введённых вручную цен для допустимых продуктов. Цены не придумываются.")
        val selected=mutableListOf<Candidate>()
        var spent=0L
        val plannedGramsByIngredient = plannedNeeds.groupBy { it.ingredient.id }
            .mapValues { (_, needs) ->
                needs.sumOf { it.grams.coerceAtLeast(0).toLong() }
                    .coerceAtMost(Int.MAX_VALUE.toLong())
            }
        val selectedGramsByIngredient = mutableMapOf<String, Long>()
        val hasComparablePlannedOffer = plannedGramsByIngredient.any { (id, required) ->
            required > 0L && id !in nonComparableRetailUnits && candidates.any { it.id == id }
        }
        // Bound planned-need purchases by the worst case of buying the smallest
        // offered package for every comparable need. The old fixed 30-pack cap
        // could strand an otherwise affordable week even with a large budget.
        // Three extra packages cover the one-time staple/protein/vegetable
        // group preference when those products are not in the planned list.
        val selectionLimit = if (!hasComparablePlannedOffer) {
            30
        } else {
            val neededPackageLimit = plannedGramsByIngredient.entries.sumOf { (id, required) ->
                if (id in nonComparableRetailUnits || required <= 0L) return@sumOf 0L
                val smallestPack = candidates.asSequence()
                    .filter { it.id == id }
                    .minOfOrNull { it.grams }
                    ?: return@sumOf 0L
                (required + smallestPack - 1L) / smallestPack
            }
            (neededPackageLimit + 3L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        }
        // Only priced full packages are purchased. No fractional package or free food.
        // When a real weekly list is available, prioritize its still-uncovered
        // comparable needs by incremental share covered per kopek. This avoids
        // spending a partial budget on repeat packs of one cheap food while
        // leaving other planned purchases untouched. If no comparable planned
        // offer exists at all, keep the energy-value fallback after the same
        // staple/protein/vegetable coverage order.
        while (selected.size < selectionLimit) {
            val affordable=candidates.filter { it.price<=budget-spent }
            if (affordable.isEmpty()) break
            val purchasedIds=selected.map { it.id }.toSet()
            val unmetNeedOptions = affordable.filter { candidate ->
                val required = plannedGramsByIngredient[candidate.id]
                    ?: return@filter false
                val selectedGrams = selectedGramsByIngredient[candidate.id] ?: 0L
                candidate.id !in nonComparableRetailUnits && selectedGrams < required
            }
            val groupPriorityOptions = when {
                selected.isEmpty() && affordable.any { it.id in staples } ->
                    affordable.filter { it.id in staples }
                selected.isNotEmpty() && purchasedIds.none { it in proteins } &&
                    affordable.any { it.id in proteins } ->
                    affordable.filter { it.id in proteins }
                selected.isNotEmpty() && purchasedIds.none { it in vegetables } &&
                    affordable.any { it.id in vegetables } ->
                    affordable.filter { it.id in vegetables }
                else -> emptyList()
            }
            val neededGroupOptions = groupPriorityOptions.filter { it in unmetNeedOptions }
            val options = when {
                neededGroupOptions.isNotEmpty() -> neededGroupOptions
                groupPriorityOptions.isNotEmpty() -> groupPriorityOptions
                unmetNeedOptions.isNotEmpty() -> unmetNeedOptions
                hasComparablePlannedOffer -> emptyList()
                else -> affordable
            }
            if (options.isEmpty()) break
            val best = if (options.any { it in unmetNeedOptions }) {
                options.minWithOrNull(
                    compareByDescending<Candidate> { candidate ->
                        val required = plannedGramsByIngredient.getValue(candidate.id)
                        val acquired = selectedGramsByIngredient[candidate.id] ?: 0L
                        val incrementalGrams = minOf(
                            candidate.grams.toLong(), required - acquired
                        )
                        incrementalGrams.toDouble() / required.toDouble() /
                            candidate.price.toDouble()
                    }.thenBy { it.price }.thenBy { it.id }
                )
            } else {
                options.minWithOrNull(
                    compareByDescending<Candidate> {
                        OfflineRecipes.ingredients.getValue(it.id).kcal100 *
                            it.grams / 100.0 / it.price
                    }
                        .thenBy { it.id in purchasedIds }
                        .thenBy { it.id }
                )
            } ?: break
            selected+=best
            spent+=best.price
            selectedGramsByIngredient[best.id] =
                (selectedGramsByIngredient[best.id] ?: 0L) + best.grams
        }
        if (selected.isEmpty())
            return blocked(budget,LimitedFoodStatus.NOTHING_AFFORDABLE,
                "По известным ценам нет ни одной доступной полной упаковки за этот бюджет.")
        // Keep pack size and unit price in the grouping key: similarly named SKUs
        // with different weights are never collapsed into an incorrect quantity.
        val lines=selected.groupBy { it }.map { (offer,items) ->
            val count=items.size
            val ingredient=OfflineRecipes.ingredients.getValue(offer.id)
            val ratio=offer.grams.toDouble()*count/100.0
            LimitedFoodLine(offer.id,offer.name,offer.grams,count,
                items.sumOf { it.price },offer.origin,offer.stock,
                Nutrition(ingredient.kcal100*ratio,ingredient.protein100*ratio,
                    ingredient.fat100*ratio,ingredient.carbs100*ratio))
        }
        val total=lines.fold(Nutrition.ZERO) { acc,line -> acc+line.nutritionEstimate }
        val persons=profile.household.toIntOrNull()?.coerceIn(1,20) ?: 1
        val reference=calorieTargetPerPerson?.takeIf { it>0 }
        val days=reference?.let { total.kcal/it/persons }
        val gap=reference?.let { max(0.0,it.toDouble()*persons*7-total.kcal) }
        val selectedIds = selected.map { it.id }.toSet()
        val missingGroups = buildSet {
            if (selectedIds.none { it in staples }) add(LimitedFoodGroup.MEAL_BASE)
            if (selectedIds.none { it in proteins }) add(LimitedFoodGroup.PROTEIN)
            if (selectedIds.none { it in vegetables }) add(LimitedFoodGroup.VEGETABLES)
        }
        val packageGramsByIngredient = selected
            .groupBy { it.id }.mapValues { (_, packs) ->
            packs.sumOf { it.grams.toLong() }.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        }
        val candidateIngredientIds = candidates.map { it.id }.toSet()
        val quantifiedManualIds = manual.map { it.id }.toSet()
        val uncoveredNeeds = plannedNeeds.groupBy { it.ingredient.id }
            .mapNotNull { (id, needs) ->
                val required = needs.sumOf { it.grams.coerceAtLeast(0).toLong() }
                    .coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                if (required == 0) return@mapNotNull null
                val comparable = id !in nonComparableRetailUnits
                val covered = if (comparable)
                    minOf(required, packageGramsByIngredient[id] ?: 0)
                else 0
                val uncovered = required - covered
                if (uncovered == 0) return@mapNotNull null
                val reason = when {
                    !comparable -> LimitedFoodNeedGapReason.PURCHASE_UNIT_NOT_COMPARABLE
                    id in manualPricesKopeks && id !in quantifiedManualIds &&
                        id !in candidateIngredientIds ->
                        LimitedFoodNeedGapReason.PACKAGE_QUANTITY_UNKNOWN
                    id !in candidateIngredientIds ->
                        LimitedFoodNeedGapReason.NO_CURRENT_PRICE_OR_PACKAGE
                    else -> LimitedFoodNeedGapReason.NOT_IN_PARTIAL_BASKET
                }
                LimitedFoodNeedGap(
                    ingredientId = id,
                    displayName = ShoppingDisplayNames.forIngredient(id),
                    requiredGrams = required,
                    coveredGrams = covered,
                    uncoveredGrams = uncovered,
                    reason = reason
                )
            }.sortedBy { it.displayName.lowercase() }
        return LimitedFoodBasket(LimitedFoodStatus.PARTIAL_AFFORDABLE_FOOD,budget,spent,lines,total,
            days,gap,listOf(
                "Это доступные по указанным ценам продукты, а не полноценный рацион. Нельзя считать дефицит КБЖУ безопасным.",
                "Число дней отражает только условный эквивалент калорий: не срок безопасного питания.",
                "БЖУ рассчитаны для указанного сырья до возможных пищевых отходов и потерь при готовке.",
                "Ручные цены, наличие, масса нетто и этикетки товаров требуют проверки перед покупкой."
            ), missingGroups, uncoveredNeeds)
    }
    private fun blocked(budget:Long,status:LimitedFoodStatus,reason:String) =
        LimitedFoodBasket(status,budget,0,emptyList(),Nutrition.ZERO,null,null,listOf(reason))
}
