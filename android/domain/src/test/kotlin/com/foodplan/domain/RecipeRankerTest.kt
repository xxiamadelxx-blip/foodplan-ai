package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class RecipeRankerTest {
    private val quick = RecipePreparation(setOf("Плита"), 10, 15, 1, 1)
    private fun candidate(
        id: String,
        ingredients: Set<String> = setOf("курица"),
        allergens: Set<String> = emptySet(),
        complete: Boolean = true,
        diets: Set<String> = setOf("Всеядный"),
        prep: RecipePreparation = quick,
        tags: Set<String> = emptySet()
    ) = RecipeCandidate(id, id, RecipeSafety(ingredients, allergens, complete), diets, prep, tags)

    private fun user() = FoodProfile(
        age="28", heightCm="170", weightKg="75", budgetRub="5000",
        appliances=setOf("Плита"), cookingMinutes="35"
    )

    @Test fun surveyHasExactly25UniqueDishes() {
        assertEquals(25, TasteSurvey.dishes.size)
        assertEquals(25, TasteSurvey.dishes.map { it.id }.toSet().size)
    }
    @Test fun mealRoutineHasASeparatePreferenceForTryingNewDishes() {
        assertTrue(
            "Readiness to try new dishes must be an editable structured meal routine preference",
            MealRoutinePreferences::class.java.declaredFields.any {
                it.name == "noveltyPreference"
            }
        )
    }
    @Test fun everyExplicitPreferenceChipMatchesCurrentRecipeMetadata() {
        val recipeTags = OfflineRecipes.recipes.flatMap { it.tags }.toSet()
        assertTrue((FoodPortraitChoices.cuisineTags + FoodPortraitChoices.tasteTags +
            FoodPortraitChoices.cookingMethodTags).all { it in recipeTags })
        assertTrue(FoodPortraitChoices.intoleranceTerms.all { term ->
            AllergenTerms.parse(term).unknown.isEmpty()
        })
    }
    @Test fun likedTagsRankHigher() {
        val r = RecipeRanker.rank(user(), listOf(
            candidate("fish", tags=setOf("рыба")),
            candidate("chicken", tags=setOf("курица"))
        ), mapOf("chicken_katsu" to TasteRating.LIKE, "fried_cod" to TasteRating.DISLIKE))
        assertEquals(listOf("chicken","fish"), r.ranked.map { it.recipe.id })
    }
    @Test fun notTriedDoesNotPenaltyOrReward() {
        val r = RecipeRanker.rank(user(), listOf(
            candidate("a", tags=setOf("рис")), candidate("b", tags=setOf("курица"))
        ), mapOf("sushi" to TasteRating.NEVER_TRIED))
        assertEquals(listOf("a","b"), r.ranked.map { it.recipe.id })
    }
    @Test fun excludeAllergensAndUnknownComposition() {
        val p = user().copy(allergens="АРАХИС")
        val r = RecipeRanker.rank(p, listOf(
            candidate("peanuts", allergens=setOf("арахис")),
            candidate("peanut_ingredient", ingredients=setOf("арахис")),
            candidate("unknown", complete=false),
            candidate("okay")
        ), emptyMap())
        assertEquals(listOf("okay"), r.ranked.map { it.recipe.id })
        assertEquals(CandidateRejection.ALLERGEN, r.rejected["peanuts"])
        assertEquals(CandidateRejection.ALLERGEN, r.rejected["peanut_ingredient"])
        assertEquals(CandidateRejection.UNKNOWN_COMPOSITION, r.rejected["unknown"])
    }
    @Test fun enforceDietAndTimeAndEquipment() {
        val p = user().copy(diet="Веганский")
        val r = RecipeRanker.rank(p, listOf(
            candidate("animal"),
            candidate("vegan", diets=setOf("Веганский")),
            candidate("oven", diets=setOf("Веганский"), prep=quick.copy(requiredEquipment=setOf("Духовка"))),
            candidate("slow", diets=setOf("Веганский"), prep=quick.copy(totalMinutes=60))
        ), emptyMap())
        assertEquals(listOf("vegan"), r.ranked.map { it.recipe.id })
        assertEquals(CandidateRejection.DIET, r.rejected["animal"])
        assertEquals(CandidateRejection.EQUIPMENT_OR_TIME_OR_EFFORT, r.rejected["oven"])
        assertEquals(CandidateRejection.EQUIPMENT_OR_TIME_OR_EFFORT, r.rejected["slow"])
    }
    @Test fun noDuplicateMealBiasAndNoUnsafeOverride() {
        val p = user().copy(allergens="арахис")
        val r = RecipeRanker.rank(p, listOf(
            candidate("fav", tags=setOf("курица")),
            candidate("new", tags=setOf("курица")),
            candidate("unsafe", allergens=setOf("арахис"), tags=setOf("курица"))
        ), mapOf("chicken_katsu" to TasteRating.LIKE), mapOf("fav" to 2))
        assertEquals(listOf("new","fav"), r.ranked.map { it.recipe.id })
        assertEquals(CandidateRejection.ALLERGEN, r.rejected["unsafe"])
    }
    @Test fun distinctAuthoredRecipesAppearAheadOfGenericTemplatesOnTies() {
        val p = FoodProfile(age="30",heightCm="170",weightKg="70",budgetRub="5000",
            cookingMinutes="50",cookingEffort=CookingEffort.INVOLVED,
            appliances=setOf("Плита","Сковорода","Кастрюля"))
        val templates=OfflineRecipes.generatedPrototypes
            .filter { it.type == MealType.BREAKFAST }.take(2)
        val authored=OfflineRecipes.curatedDrafts.first { it.id=="cur_omelette_tomato" }
        val ranked=RecipeRanker.rank(p,
            (templates+authored).map(OfflineRecipes::toCandidate),emptyMap())
        assertEquals("cur_omelette_tomato",ranked.ranked.first().recipe.id)
    }

    @Test fun structuredFlexiblePreferencesChangeRankingAfterHardFilters() {
        val p = user().copy(foodPortrait = FoodPortrait(
            preferences = FoodPreferences(
                likedIngredientIds = setOf("salmon"),
                cuisineTags = setOf("японская"),
                tasteTags = setOf("свежее"),
                cookingMethodTags = setOf("тушёное"),
                skillLevel = CookingSkill.BEGINNER
            )
        ))
        val ranked = RecipeRanker.rank(p, listOf(
            candidate("preferred", ingredients=setOf("salmon"), prep=quick,
                tags=setOf("японская","свежее","тушёное")),
            candidate("ordinary", ingredients=setOf("chicken"), prep=quick,
                tags=setOf("домашняя")),
            candidate("too_hard", ingredients=setOf("salmon"),
                prep=quick.copy(activeMinutes=50, totalMinutes=50, techniques=6),
                tags=setOf("японская","свежее","тушёное"))
        ), emptyMap())

        assertEquals(listOf("preferred", "ordinary"), ranked.ranked.map { it.recipe.id })
        assertEquals(CandidateRejection.EQUIPMENT_OR_TIME_OR_EFFORT,
            ranked.rejected["too_hard"])
    }

    @Test fun dislikedIngredientsLowerPreferenceWithoutBecomingStrictExclusions() {
        val p = user().copy(foodPortrait = FoodPortrait(
            preferences = FoodPreferences(dislikedIngredientIds = setOf("chicken"))
        ))
        val ranked = RecipeRanker.rank(p, listOf(
            candidate("chicken", ingredients=setOf("chicken")),
            candidate("rice", ingredients=setOf("rice"))
        ), emptyMap())

        assertEquals(listOf("rice", "chicken"), ranked.ranked.map { it.recipe.id })
        assertTrue("A flexible dislike must not remove a safe eligible dish",
            ranked.ranked.any { it.recipe.id == "chicken" })
        assertTrue(ranked.rejected.isEmpty())
    }

    @Test fun intolerancesAndStrictIngredientExclusionsCannotBeOverriddenByPreferences() {
        val p = user().copy(foodPortrait = FoodPortrait(
            restrictions = StrictFoodRestrictions(
                intoleranceTerms = setOf("лактоза"),
                excludedIngredientIds = setOf("chicken")
            ),
            preferences = FoodPreferences(
                likedIngredientIds = setOf("milk", "chicken"),
                tasteTags = setOf("домашняя")
            )
        ))
        val ranked = RecipeRanker.rank(p, listOf(
            candidate("milk", ingredients=setOf("milk"), allergens=setOf("milk"),
                tags=setOf("домашняя")),
            candidate("chicken", ingredients=setOf("chicken"), tags=setOf("домашняя")),
            candidate("safe", ingredients=setOf("rice"))
        ), emptyMap())

        assertEquals(listOf("safe"), ranked.ranked.map { it.recipe.id })
        assertEquals(CandidateRejection.ALLERGEN, ranked.rejected["milk"])
        assertEquals(CandidateRejection.EXCLUDED_INGREDIENT, ranked.rejected["chicken"])
    }

    @Test fun favoriteRecipesImproveRankingOnlyAfterStrictEligibility() {
        val ranked = RecipeRanker.rank(user().copy(allergens="арахис"), listOf(
            candidate("ordinary"),
            candidate("favorite"),
            candidate("unsafe-favorite", allergens=setOf("peanut"))
        ), emptyMap(), favoriteRecipeIds=setOf("favorite", "unsafe-favorite"))
        assertEquals(listOf("favorite", "ordinary"), ranked.ranked.map { it.recipe.id })
        assertEquals(CandidateRejection.ALLERGEN, ranked.rejected["unsafe-favorite"])
    }

    @Test fun noveltyPreferenceRanksCookingHistoryAfterStrictEligibility() {
        val recipes = listOf(
            candidate("familiar"),
            candidate("fresh"),
            candidate("unsafe", allergens=setOf("арахис"))
        )
        val feedback = listOf(RecipeFeedback("familiar", FeedbackReason.COOKED, 123L))
        fun withNovelty(preference: NoveltyPreference) = user().copy(
            allergens = "арахис",
            foodPortrait = FoodPortrait(routine = MealRoutinePreferences(
                noveltyPreference = preference
            ))
        )

        val exploratory = RecipeRanker.rank(withNovelty(NoveltyPreference.EXPLORE),
            recipes, emptyMap(), feedback = feedback)
        assertEquals(listOf("fresh", "familiar"),
            exploratory.ranked.map { it.recipe.id })
        assertEquals(12, exploratory.ranked.first().noveltyPreferenceScore)
        assertEquals(-12, exploratory.ranked.last().noveltyPreferenceScore)
        assertEquals(CandidateRejection.ALLERGEN, exploratory.rejected["unsafe"])

        val familiarFirst = RecipeRanker.rank(withNovelty(NoveltyPreference.FAMILIAR),
            recipes, emptyMap(), feedback = feedback)
        assertEquals(listOf("familiar", "fresh"),
            familiarFirst.ranked.map { it.recipe.id })

        val balanced = RecipeRanker.rank(withNovelty(NoveltyPreference.BALANCED),
            recipes, emptyMap(), feedback = feedback)
        assertTrue(balanced.ranked.all { it.noveltyPreferenceScore == 0 })
    }

    @Test fun noveltyPreferenceUsesNeverTriedVisualCardsForAFirstWeek() {
        val profile = user().copy(foodPortrait = FoodPortrait(
            routine = MealRoutinePreferences(noveltyPreference = NoveltyPreference.EXPLORE)
        ))
        val recipes = listOf(
            candidate("a-familiar-category", tags=setOf("завтрак")),
            candidate("z-untried-category", tags=setOf("рыба", "духовка", "запечённое"))
        )
        val votes = mapOf(
            "omelette" to TasteRating.LIKE,
            "oven_fish_v2" to TasteRating.NEVER_TRIED
        )

        val exploratory = RecipeRanker.rank(profile, recipes, votes)

        assertEquals("A first-week choice must use the user's explicit new-dish signal",
            "z-untried-category", exploratory.ranked.first().recipe.id)
        assertTrue(exploratory.ranked.first().noveltyPreferenceScore >
            exploratory.ranked.last().noveltyPreferenceScore)

        val familiarFirst = RecipeRanker.rank(profile.copy(foodPortrait = FoodPortrait(
            routine = MealRoutinePreferences(noveltyPreference = NoveltyPreference.FAMILIAR)
        )), recipes, votes)
        assertEquals("a-familiar-category", familiarFirst.ranked.first().recipe.id)
    }

}
