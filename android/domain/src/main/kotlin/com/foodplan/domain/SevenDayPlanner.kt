package com.foodplan.domain

import kotlin.math.abs
import kotlin.math.roundToInt

data class PlannedMeal(
    val recipe: OfflineRecipe,
    val servings: Double,
    val nutrition: Nutrition,
    /** Null = independent preparation; otherwise a batch cooked on that day. */
    val batchStartDay: Int? = null,
    val batchDays: Int = 1,
    /** Explicit user's per-meal choice, independent of the profile default. */
    val selectedEffort: CookingEffort? = null,
    /** A week-scoped user lock; safety and profile validation still take priority. */
    val isPinned: Boolean = false
)
data class PlannedDay(val index: Int, val meals: List<PlannedMeal>) {
    val nutrition: Nutrition get() = meals.fold(Nutrition.ZERO) { n, meal -> n + meal.nutrition }
}
data class ShoppingNeed(
    val ingredient: FoodIngredient, val grams: Int, val packsToBuy: Int,
    val requiredGrams: Int = grams, val pantryUsed: Int = 0
) {
    val purchaseGrams get() = packsToBuy * ingredient.packGrams
}
sealed class PlanningResult {
    data class Success(
        val days: List<PlannedDay>, val shopping: List<ShoppingNeed>,
        val calorieTargetEstimate: Int?, val warnings: List<String>
    ) : PlanningResult()
    data class Blocked(val reasons: List<String>) : PlanningResult()
}

/** Normalize free-text allergens to canonical categories; unrecognized terms BLOCK planning. */
object AllergenTerms {
    private val aliases = mapOf(
        "арахис" to setOf("peanut"), "peanut" to setOf("peanut"),
        "орехи" to setOf("peanut","tree_nuts"), "грецкий орех" to setOf("tree_nuts"),
        "молоко" to setOf("milk"), "молочные продукты" to setOf("milk"),
        "лактоза" to setOf("milk"), "milk" to setOf("milk"),
        "рыба" to setOf("fish"), "fish" to setOf("fish"),
        "креветки" to setOf("shellfish"), "морепродукты" to setOf("fish","shellfish"),
        "соя" to setOf("soy"), "soy" to setOf("soy"), "тофу" to setOf("soy"),
        "глютен" to setOf("wheat"), "пшеница" to setOf("wheat"),
        "овсянка" to setOf("wheat"), "яйцо" to setOf("egg"),
        "яйца" to setOf("egg"), "кунжут" to setOf("sesame"),
        "курица" to setOf("chicken"), "chicken" to setOf("chicken"),
        "говядина" to setOf("beef"), "beef" to setOf("beef"),
        "свинина" to setOf("pork"), "pork" to setOf("pork"),
        "индейка" to setOf("turkey"), "turkey" to setOf("turkey"),
        "гречка" to setOf("buckwheat"), "buckwheat" to setOf("buckwheat"),
        "рис" to setOf("rice"), "rice" to setOf("rice"),
        "помидоры" to setOf("tomato"), "томат" to setOf("tomato"),
        "tomato" to setOf("tomato"), "морковь" to setOf("carrot"),
        "carrot" to setOf("carrot"), "грибы" to setOf("mushroom"),
        "mushroom" to setOf("mushroom")
    )
    data class Resolution(val terms: Set<String>, val unknown: List<String>)
    fun parse(value: String): Resolution {
        val raw = value.split(',', ';', '\n').map { it.trim().lowercase() }.filter { it.isNotBlank() }
        val unknown = raw.filterNot { it in aliases }
        return Resolution(raw.flatMap { aliases[it] ?: emptySet() }.toSet(), unknown)
    }
}

object SevenDayPlanner {
    private const val estimatedWarning = "КБЖУ предварительные: ингредиентная база пока не проверена по российской маркировке."
    private const val priceWarning = "Стоимость не подтверждена: у каталога пока нет актуальных цен выбранных магазинов."
    private const val dailyEnergyWarningPrefix = "День "
    /**
     * Intermediate domain planning, not an individualized treatment or verified dietary plan.
     * Meals/ingredient quantities are selected without external AI.
     */
    fun plan(
        profile: FoodProfile,
        votes: Map<String, TasteRating> = emptyMap(),
        pantryGrams: Map<String, Int> = emptyMap(),
        favoriteRecipeIds: Set<String> = emptySet(),
        feedback: List<RecipeFeedback> = emptyList()
    ): PlanningResult {
        val invalid = ProfileValidator.errors(profile)
        if (invalid.isNotEmpty()) return PlanningResult.Blocked(invalid)
        val intoleranceInput = profile.foodPortrait.restrictions.intoleranceTerms.joinToString(",")
        val allergies = AllergenTerms.parse(profile.allergens)
        val intolerances = AllergenTerms.parse(intoleranceInput)
        val unknownSafetyTerms = (allergies.unknown + intolerances.unknown).distinct()
        if (unknownSafetyTerms.isNotEmpty())
            return PlanningResult.Blocked(listOf(
                "Не распознаны аллергены или непереносимости: ${unknownSafetyTerms.joinToString()}. Уточните наименования, чтобы не получить неподходящий рецепт."
            ))
        // M2 fail-closed: no retailer SKU label evidence is connected to this planner.
        // Explicit exclusions alone cannot rule out cross-contact or changed packaging.
        if (allergies.terms.isNotEmpty() || intolerances.terms.isNotEmpty())
            return PlanningResult.Blocked(listOf(
                "Рацион при пищевой аллергии или непереносимости пока недоступен: состав и возможные следы аллергенов в конкретных товарах российских магазинов не подтверждены."
            ))

        // No automated weight-loss meal planning for minors.
        if (profile.age.toInt() < 18)
            return PlanningResult.Blocked(listOf("Индивидуальные планы питания для несовершеннолетних пока недоступны."))

        val disliked = IngredientRestrictions.parse(profile.disliked)
        if (disliked.unknown.isNotEmpty())
            return PlanningResult.Blocked(listOf(
                "Не удалось распознать нежелательные продукты: ${disliked.unknown.joinToString()}. Уточните названия для надёжного исключения."
            ))
        val invalidExcludedIds = profile.foodPortrait.restrictions.excludedIngredientIds
            .filterNot { it in OfflineRecipes.ingredients }
        if (invalidExcludedIds.isNotEmpty())
            return PlanningResult.Blocked(listOf("Не распознаны продукты-исключения."))
        val sanitized = profile.copy(
            allergens = (allergies.terms + intolerances.terms).joinToString(","),
            disliked = (disliked.ingredientIds +
                profile.foodPortrait.restrictions.excludedIngredientIds).joinToString(",")
        )
        // Pantry products are graph nodes connected to every recipe that uses them.
        // Compute once per weekly plan; safety/diet restrictions still run first.
        val pantryNetworkBonus = FoodPlanRecipeNetwork.catalog.scoreBonuses(pantryGrams)
        val repeats = mutableMapOf<String, Int>()
        val dailyRecipes = mutableListOf<List<OfflineRecipe>>()
        val recipesByKind = OfflineRecipes.recipes.groupBy { it.type }
        val lookup = OfflineRecipes.recipes.associateBy { it.id }
        val rankedByKind = recipesByKind.mapValues { (_, recipes) ->
            recipes.map(OfflineRecipes::toCandidate)
        }
        // Compute the same soft reference once for recipe selection and later
        // bounded portion scaling. Macro ratios alone cannot diagnose calories.
        val kcalTarget = targetCalories(profile)
        val repetitionPenalty = profile.foodPortrait.routine.repetitionPreference
            .repeatPenaltyPoints
        for (day in 0..6) {
            // The HARD eligibility gate still runs before any macro adjustment.
            // Ineligible dishes NEVER reach the soft daily optimizer.
            val mealCount = if (day >= 5)
                profile.foodPortrait.routine.weekendMealsPerDay ?: profile.mealsPerDay.toInt()
            else profile.mealsPerDay.toInt()
            val optionsByMeal = (0 until mealCount).map { slot ->
                val kind = if (slot == 0) MealType.BREAKFAST else MealType.MAIN
                RecipeRanker.rank(
                    sanitized, rankedByKind.getValue(kind), votes, repeats,
                    ingredientNetworkBonus = pantryNetworkBonus,
                    favoriteRecipeIds = favoriteRecipeIds,
                    feedback = feedback
                ).ranked.map { ranked ->
                    val recipe = lookup.getValue(ranked.recipe.id)
                    MacroMealOption(recipe, ranked.score, OfflineRecipes.nutrition(recipe))
                }
            }
            val chosen = MacroBalanceChooser.choose(optionsByMeal, kcalTarget,
                profile.foodPortrait.nutritionTargets, repetitionPenalty)
                ?: return PlanningResult.Blocked(listOf(
                    "Не нашлось совместимых блюд: проверьте выбранную технику, " +
                        "время, диету и ограничения."
                ))
            val recipes = chosen.map { it.recipe }
            dailyRecipes.add(recipes)
            recipes.forEach { recipe ->
                repeats[recipe.id] = (repeats[recipe.id] ?: 0) + 1
            }
        }
        val days = dailyRecipes.mapIndexed { day, recipes ->
            val baseKcal = recipes.sumOf { OfflineRecipes.nutrition(it).kcal }
            val scale = if (kcalTarget != null && baseKcal > 0) (kcalTarget / baseKcal).coerceIn(0.75,2.5) else 1.0
            PlannedDay(day, recipes.map { recipe ->
                PlannedMeal(recipe, scale, OfflineRecipes.nutrition(recipe) * scale)
            })
        }
        val lines = ShoppingAggregation.fromDays(days,profile.household.toInt(),pantryGrams)
        val warnings = refreshEnergyTargetWarnings(listOf(estimatedWarning,priceWarning,
            "Пропорции БЖУ ориентировочные: без измеренного выхода блюд и проверки состава не подтверждают полноценность рациона.",
            "Прототип меню не является медицинским назначением. Для аллергий обязательно проверяйте состав упаковки и следы аллергенов."),
            days, kcalTarget) + nutritionTargetWarnings(days, profile.foodPortrait.nutritionTargets)
        return PlanningResult.Success(days,lines,kcalTarget,warnings)
    }

    /** Remove derived daily calorie messages and rebuild them from the current week. */
    fun refreshEnergyTargetWarnings(
        existingWarnings: List<String>, days: List<PlannedDay>, targetKcal: Int?
    ): List<String> = existingWarnings
        .filterNot { it.startsWith(dailyEnergyWarningPrefix) } +
        energyTargetWarnings(days, targetKcal)

    private fun energyTargetWarnings(days: List<PlannedDay>, targetKcal: Int?): List<String> {
        if (targetKcal == null || targetKcal <= 0) return emptyList()
        return days.mapNotNull { day ->
            val dailyEstimate = day.nutrition.kcal.roundToInt()
            val difference = dailyEstimate - targetKcal
            if (abs(difference) <= 1) return@mapNotNull null
            val direction = if (difference < 0) "ниже" else "выше"
            "День ${day.index + 1}: меню даёт около $dailyEstimate ккал — на " +
                "${abs(difference)} ккал $direction расчётного ориентира около " +
                "$targetKcal ккал. Это предварительная оценка по сырьевым данным."
        }
    }

    private fun nutritionTargetWarnings(
        days: List<PlannedDay>, targets: NutritionTargets
    ): List<String> {
        val macroTargets = listOf(
            "белок" to targets.proteinGrams,
            "жиры" to targets.fatGrams,
            "углеводы" to targets.carbsGrams
        ).filter { it.second != null }
        if (macroTargets.isEmpty()) return emptyList()
        return days.mapNotNull { day ->
            val actual = mapOf(
                "белок" to day.nutrition.protein,
                "жиры" to day.nutrition.fat,
                "углеводы" to day.nutrition.carbs
            )
            val differences = macroTargets.mapNotNull inner@{ (label, targetValue) ->
                val target = targetValue ?: return@inner null
                val amount = actual.getValue(label).roundToInt()
                if (kotlin.math.abs(amount - target) > target * 0.15)
                    "$label около $amount г при вашей цели $target г"
                else null
            }
            if (differences.isEmpty()) null else
                "День ${day.index + 1}: ${differences.joinToString(", ")} (оценка по сырому составу)."
        }
    }

    fun targetCalories(profile: FoodProfile): Int? {
        profile.foodPortrait.nutritionTargets.caloriesKcal?.let { return it }
        val age = profile.age.toIntOrNull() ?: return null
        val height = profile.heightCm.toIntOrNull() ?: return null
        val weight = profile.weightKg.replace(',','.').toDoubleOrNull() ?: return null
        val sexDelta = when (profile.sex) {
            "Мужской" -> 5.0
            "Женский" -> -161.0
            else -> return null
        }
        val activity = when (profile.activity) {
            "Низкая" -> 1.2
            "Умеренная" -> 1.45
            "Высокая" -> 1.7
            "Очень высокая" -> 1.9
            else -> return null
        }
        val goalFactor = when (profile.goal) {
            "Похудение" -> 0.9
            "Суперсушка" -> 0.85
            "Набор массы" -> 1.1
            else -> 1.0
        }
        // Lower bounds are guardrails only, NOT claims of safety or sufficiency.
        return (((10*weight + 6.25*height - 5*age + sexDelta) * activity * goalFactor)
            .coerceAtLeast(if (profile.sex=="Мужской") 1500.0 else 1200.0)).roundToInt()
    }
}
