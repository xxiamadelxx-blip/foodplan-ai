package com.foodplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeFeedbackTest {
    private val quick = RecipePreparation(setOf("Плита"), 10, 15, 1, 1)
    private fun candidate(id: String, ingredient: String = "rice", allergen: String? = null) =
        RecipeCandidate(id, id,
            RecipeSafety(setOf(ingredient), setOfNotNull(allergen), true),
            setOf("Всеядный"), quick, emptySet())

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
        val feedback = listOf(RecipeFeedback("liked", FeedbackReason.TASTE, 1))
        val ranked = RecipeRanker.rank(p.copy(allergens = "арахис"), listOf(
            candidate("liked", "chicken"),
            candidate("ordinary", "rice"),
            candidate("unsafe", "peanut", "peanut")
        ), emptyMap(), feedback = feedback)

        assertEquals("liked", ranked.ranked.first().recipe.id)
        assertFalse(ranked.ranked.any { it.recipe.id == "unsafe" })
        assertEquals(CandidateRejection.ALLERGEN, ranked.rejected["unsafe"])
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
}
