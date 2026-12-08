package com.foodplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeFeedbackTest {
    private val quick = RecipePreparation(setOf("Плита"), 10, 15, 1, 1)
    private fun candidate(
        id: String,
        ingredient: String = "rice",
        allergen: String? = null,
        preparation: RecipePreparation = quick
    ) =
        RecipeCandidate(id, id,
            RecipeSafety(setOf(ingredient), setOfNotNull(allergen), true),
            setOf("Всеядный"), preparation, emptySet())

    private fun profile() = FoodProfile(age = "30", heightCm = "170", weightKg = "70",
        budgetRub = "5000", cookingMinutes = "35", appliances = setOf("Плита"))

    @Test fun reasonedFeedbackRanksDownOnlyTheRecipeNamedByTheUser() {
        val recipes = listOf(candidate("a-preferred"), candidate("b-declined"), candidate("c-other"))
        val feedback = listOf(
            RecipeFeedback("b-declined", FeedbackReason.TASTE, 1),
            RecipeFeedback("b-declined", FeedbackReason.TASTE, 2)
        )

        val ranked = RecipeRanker.rank(profile(), recipes, emptyMap(),
            ingredientNetworkBonus = mapOf("b-declined" to 30), feedback = feedback)

        assertEquals("a-preferred", ranked.ranked.first().recipe.id)
        assertTrue(ranked.ranked.indexOfFirst { it.recipe.id == "b-declined" } >
            ranked.ranked.indexOfFirst { it.recipe.id == "c-other" })
        assertTrue("Repeated recipe feedback must not infer an ingredient exclusion",
            ranked.ranked.any { it.recipe.id == "b-declined" })
    }

    @Test fun explicitPreferenceAndSafetyStillOutrankLearnedFeedback() {
        val p = profile().copy(foodPortrait = FoodPortrait(preferences =
            FoodPreferences(likedIngredientIds = setOf("chicken"))))
        val feedback = listOf(
            RecipeFeedback("liked", FeedbackReason.TASTE, 1),
            RecipeFeedback("unsafe", FeedbackReason.COOKED, 2),
            RecipeFeedback("unsafe", FeedbackReason.COOKED, 3)
        )
        val ranked = RecipeRanker.rank(p.copy(allergens = "арахис"), listOf(
            candidate("liked", "chicken"),
            candidate("ordinary", "rice"),
            candidate("unsafe", "peanut", "peanut")
        ), emptyMap(), feedback = feedback)

        assertEquals("liked", ranked.ranked.first().recipe.id)
        assertFalse(ranked.ranked.any { it.recipe.id == "unsafe" })
        assertEquals(CandidateRejection.ALLERGEN, ranked.rejected["unsafe"])
    }

    @Test fun repeatedTasteFeedbackAcrossDifferentRecipesSoftlyDeprioritizesSharedIngredients() {
        val recipes = listOf(
            candidate("declined-rice-one", "rice"),
            candidate("declined-rice-two", "rice"),
            candidate("c-new-rice-dish", "rice"),
            candidate("d-new-potato-dish", "potato")
        )
        val feedback = listOf(
            RecipeFeedback("declined-rice-one", FeedbackReason.TASTE, 1),
            RecipeFeedback("declined-rice-two", FeedbackReason.TASTE, 2)
        )

        val ranked = RecipeRanker.rank(profile(), recipes, emptyMap(), feedback = feedback)

        assertTrue("A different dish with a shared ingredient should rank lower after repeated taste feedback",
            ranked.ranked.indexOfFirst { it.recipe.id == "d-new-potato-dish" } <
                ranked.ranked.indexOfFirst { it.recipe.id == "c-new-rice-dish" })
        assertTrue("Learned taste feedback stays soft; it must not remove a recipe",
            ranked.ranked.any { it.recipe.id == "c-new-rice-dish" })
    }

    @Test fun oneOrRepeatedFeedbackOnOneRecipeDoesNotInferAnIngredientPreference() {
        val recipes = listOf(
            candidate("declined-rice", "rice"),
            candidate("b-new-rice-dish", "rice"),
            candidate("c-new-potato-dish", "potato")
        )
        val feedback = listOf(
            RecipeFeedback("declined-rice", FeedbackReason.TASTE, 1),
            RecipeFeedback("declined-rice", FeedbackReason.TASTE, 2),
            RecipeFeedback("declined-rice", FeedbackReason.TASTE, 3)
        )

        val ranked = RecipeRanker.rank(profile(), recipes, emptyMap(), feedback = feedback)

        assertTrue("Repeating feedback about one recipe must not generalize to its ingredients",
            ranked.ranked.indexOfFirst { it.recipe.id == "b-new-rice-dish" } <
                ranked.ranked.indexOfFirst { it.recipe.id == "c-new-potato-dish" })
    }

    @Test fun explicitLikedIngredientOutranksAnInferredTasteSignal() {
        val p = profile().copy(foodPortrait = FoodPortrait(preferences =
            FoodPreferences(likedIngredientIds = setOf("rice"))))
        val recipes = listOf(
            candidate("declined-rice-one", "rice"),
            candidate("declined-rice-two", "rice"),
            candidate("c-new-rice-dish", "rice"),
            candidate("d-new-potato-dish", "potato")
        )
        val feedback = listOf(
            RecipeFeedback("declined-rice-one", FeedbackReason.TASTE, 1),
            RecipeFeedback("declined-rice-two", FeedbackReason.TASTE, 2),
            RecipeFeedback("d-new-potato-dish", FeedbackReason.COOKED, 3),
            RecipeFeedback("d-new-potato-dish", FeedbackReason.COOKED, 4)
        )

        val ranked = RecipeRanker.rank(p, recipes, emptyMap(), feedback = feedback)

        assertEquals("c-new-rice-dish", ranked.ranked.first().recipe.id)
    }

    @Test fun repeatedTimeFeedbackAcrossDifferentRecipesGentlyPrefersFasterMeals() {
        val long = RecipePreparation(setOf("Плита"), 25, 30, 3, 3)
        val recipes = listOf(
            candidate("declined-long-one", "rice", preparation = long),
            candidate("declined-long-two", "potato", preparation = long),
            candidate("c-new-long-dish", "beans", preparation = long),
            candidate("d-new-quick-dish", "lentils", preparation = quick)
        )
        val feedback = listOf(
            RecipeFeedback("declined-long-one", FeedbackReason.TIME, 1),
            RecipeFeedback("declined-long-two", FeedbackReason.TIME, 2)
        )

        val ranked = RecipeRanker.rank(profile().copy(cookingEffort = CookingEffort.ALL_OUT),
            recipes, emptyMap(), feedback = feedback)

        assertTrue("Two distinct 'too long' reports should prefer a quicker feasible recipe",
            ranked.ranked.indexOfFirst { it.recipe.id == "d-new-quick-dish" } <
                ranked.ranked.indexOfFirst { it.recipe.id == "c-new-long-dish" })
    }

    @Test fun oneConfirmedCookingDoesNotMakeARecipeFamiliar() {
        val recipes = listOf(candidate("a-other-dish"), candidate("b-cooked-once"))
        val feedback = listOf(RecipeFeedback("b-cooked-once", FeedbackReason.COOKED, 1))

        val ranked = RecipeRanker.rank(profile().copy(cookingEffort = CookingEffort.INVOLVED),
            recipes, emptyMap(), feedback = feedback)

        assertEquals("a-other-dish", ranked.ranked.first().recipe.id)
    }

    @Test fun twoConfirmedCooksSoftlyPromoteAFamiliarRecipe() {
        val recipes = listOf(candidate("a-other-dish"), candidate("b-familiar-dish"))
        val feedback = listOf(
            RecipeFeedback("b-familiar-dish", FeedbackReason.COOKED, 1),
            RecipeFeedback("b-familiar-dish", FeedbackReason.COOKED, 2)
        )

        val ranked = RecipeRanker.rank(profile().copy(cookingEffort = CookingEffort.INVOLVED),
            recipes, emptyMap(), feedback = feedback)

        assertEquals("b-familiar-dish", ranked.ranked.first().recipe.id)
    }

    @Test fun confirmedCookingDoesNotEraseAnExplicitReplacementReason() {
        val feedback = listOf(
            RecipeFeedback("same-dish", FeedbackReason.COST, 1),
            RecipeFeedback("same-dish", FeedbackReason.COOKED, 2),
            RecipeFeedback("same-dish", FeedbackReason.COOKED, 3)
        )

        assertEquals(FeedbackReason.COST.rankPenalty,
            RecipeFeedbackScoring.penalty("same-dish", feedback))
    }

    @Test fun explanationUsesUserSignalsAndHasAnHonestFallback() {
        val rice = OfflineRecipes.recipes.first { recipe ->
            recipe.ingredients.any { it.id == "rice" }
        }
        val likesRice = profile().copy(foodPortrait = FoodPortrait(preferences =
            FoodPreferences(likedIngredientIds = setOf("rice"))))

        assertTrue(RecipeFeedbackScoring.explain(likesRice, rice, emptyMap())
            .contains("любим"))
        assertTrue(RecipeFeedbackScoring.explain(profile(), rice, emptyMap(),
            pantryIngredientIds = setOf("rice")).contains("дома"))
        assertFalse(RecipeFeedbackScoring.explain(profile(), rice, emptyMap()).isBlank())
    }

    @Test fun explanationNamesRepeatedFeedbackWhenItAffectedRecipeRanking() {
        val declined = OfflineRecipes.recipes.filter { recipe ->
            recipe.ingredients.any { it.id == "rice" }
        }.take(2)
        val candidate = OfflineRecipes.recipes.first { recipe ->
            recipe.id !in declined.map { it.id } && recipe.ingredients.any { it.id == "rice" }
        }
        val feedback = declined.mapIndexed { index, recipe ->
            RecipeFeedback(recipe.id, FeedbackReason.TASTE, index.toLong() + 1)
        }

        val reason = RecipeFeedbackScoring.explain(profile(), candidate, emptyMap(),
            feedback = feedback)

        assertTrue(reason, reason.contains("несколько раз"))
    }

    @Test fun explanationNamesRepeatedConfirmedCooking() {
        val recipe = OfflineRecipes.recipes.first()
        val feedback = listOf(
            RecipeFeedback(recipe.id, FeedbackReason.COOKED, 1),
            RecipeFeedback(recipe.id, FeedbackReason.COOKED, 2)
        )

        val reason = RecipeFeedbackScoring.explain(profile(), recipe, emptyMap(),
            feedback = feedback)

        assertTrue(reason, reason.contains("подтверждали приготовление"))
    }

    @Test fun explanationNamesNewAndPreviouslyCookedDishesWhenNoveltyChoiceAffectedRanking() {
        val recipe = OfflineRecipes.recipes.first()
        val explorationProfile = profile().copy(foodPortrait = FoodPortrait(
            routine = MealRoutinePreferences(noveltyPreference = NoveltyPreference.EXPLORE)
        ))
        val explorationReason = RecipeFeedbackScoring.explain(
            explorationProfile, recipe, emptyMap())
        assertTrue(explorationReason, explorationReason.contains("чаще пробовать новое"))

        val familiarProfile = profile().copy(foodPortrait = FoodPortrait(
            routine = MealRoutinePreferences(noveltyPreference = NoveltyPreference.FAMILIAR)
        ))
        val cookedReason = RecipeFeedbackScoring.explain(familiarProfile, recipe, emptyMap(),
            feedback = listOf(RecipeFeedback(recipe.id, FeedbackReason.COOKED, 1L)))
        assertTrue(cookedReason, cookedReason.contains("знакомые блюда"))
    }
}
