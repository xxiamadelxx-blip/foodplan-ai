package com.foodplan.ai

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.foodplan.domain.CookingSkill
import com.foodplan.domain.FoodProfile
import com.foodplan.domain.MealRepetitionPreference
import com.foodplan.domain.NoveltyPreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FoodPortraitFormTest {
    @get:Rule val rule = createComposeRule()

    @Test fun settingsFormEditsStrictAndFlexiblePortraitFields() {
        val initial = FoodProfile(age="30", heightCm="170", weightKg="70", budgetRub="6000")
        val draft = mutableStateOf(initial)
        rule.setContent {
            MaterialTheme {
                ProfileFormStep(3, draft.value) { draft.value = it }
            }
        }

        rule.onNodeWithText("лактоза").performScrollTo().performClick()
        rule.onNodeWithTag("portrait-excluded-mushroom").performScrollTo().performClick()
        rule.onNodeWithTag("portrait-liked-chicken").performScrollTo().performClick()
        rule.onNodeWithTag("portrait-disliked-salmon").performScrollTo().performClick()
        rule.onNodeWithText("итальянская").performScrollTo().performClick()
        rule.onNodeWithText("пряное").performScrollTo().performClick()
        rule.onNodeWithText("тушёное").performScrollTo().performClick()
        rule.onNodeWithTag("portrait-skill-BEGINNER").performScrollTo().performClick()
        rule.onNodeWithTag("portrait-target-calories").performScrollTo()
            .performTextInput("1850")
        rule.onNodeWithTag("portrait-target-protein").performScrollTo()
            .performTextInput("110")

        rule.runOnIdle {
            val portrait = draft.value.foodPortrait
            assertTrue("Intolerance must be represented as a strict filter",
                "лактоза" in portrait.restrictions.intoleranceTerms)
            assertTrue("Explicit exclusions must be stored by ingredient ID",
                "mushroom" in portrait.restrictions.excludedIngredientIds)
            assertTrue("Liked ingredients must affect ranking",
                "chicken" in portrait.preferences.likedIngredientIds)
            assertTrue("Soft dislikes must be stored separately from strict exclusions",
                "salmon" in portrait.preferences.dislikedIngredientIds)
            assertEquals(setOf("итальянская"), portrait.preferences.cuisineTags)
            assertEquals(setOf("пряное"), portrait.preferences.tasteTags)
            assertEquals(setOf("тушёное"), portrait.preferences.cookingMethodTags)
            assertEquals(CookingSkill.BEGINNER, portrait.preferences.skillLevel)
            assertEquals(1850, portrait.nutritionTargets.caloriesKcal)
            assertEquals(110, portrait.nutritionTargets.proteinGrams)
        }

        rule.onNodeWithText("Аллергены являются строгим запретом.", substring = true)
            .assertExists()
    }

    @Test fun settingsFormConnectsWeekendRoutineVarietyAndBatchCookingDefaults() {
        val draft = mutableStateOf(FoodProfile(age="30", heightCm="170", weightKg="70"))
        rule.setContent {
            MaterialTheme { ProfileFormStep(4, draft.value) { draft.value = it } }
        }

        rule.onNodeWithTag("routine-weekends").performScrollTo()
            .performTextReplacement("2")
        rule.onNodeWithText(MealRepetitionPreference.COMFORT_FOODS.title)
            .performScrollTo().performClick()
        rule.onNodeWithText("3 дня").performScrollTo().performClick()

        rule.runOnIdle {
            assertEquals(2, draft.value.foodPortrait.routine.weekendMealsPerDay)
            assertEquals(MealRepetitionPreference.COMFORT_FOODS,
                draft.value.foodPortrait.routine.repetitionPreference)
            assertEquals(3, draft.value.foodPortrait.routine.defaultCookAheadDays)
        }
    }

    @Test fun settingsFormOffersReadinessToTryNewDishes() {
        val draft = mutableStateOf(FoodProfile(age="30", heightCm="170", weightKg="70"))
        rule.setContent {
            MaterialTheme { ProfileFormStep(4, draft.value) { draft.value = it } }
        }

        rule.onNodeWithText("Как вы относитесь к новым блюдам?")
            .performScrollTo().assertExists()
        rule.onNodeWithText("Чаще пробовать новые блюда")
            .performScrollTo().performClick()
        rule.runOnIdle {
            assertEquals(NoveltyPreference.EXPLORE,
                draft.value.foodPortrait.routine.noveltyPreference)
        }
    }

    @Test fun settingsFormUsesColdStorageForSafeCookAheadLengths() {
        val draft = mutableStateOf(FoodProfile(
            age="30", heightCm="170", weightKg="70",
            refrigeratorAvailable = true,
            freezerAvailable = true,
            foodPortrait = com.foodplan.domain.FoodPortrait(routine =
                com.foodplan.domain.MealRoutinePreferences(defaultCookAheadDays = 7))
        ))
        rule.setContent {
            MaterialTheme { ProfileFormStep(4, draft.value) { draft.value = it } }
        }

        rule.onNodeWithTag("profile-storage-freezer")
            .performScrollTo().performClick()
        rule.runOnIdle {
            assertTrue(draft.value.refrigeratorAvailable)
            assertTrue(!draft.value.freezerAvailable)
            assertEquals(4, draft.value.foodPortrait.routine.defaultCookAheadDays)
        }

        rule.onNodeWithTag("profile-storage-refrigerator")
            .performScrollTo().performClick()
        rule.runOnIdle {
            assertTrue(!draft.value.refrigeratorAvailable)
            assertEquals(1, draft.value.foodPortrait.routine.defaultCookAheadDays)
        }
        rule.onNodeWithTag("profile-storage-refrigerator")
            .performScrollTo().performClick()
        rule.onNodeWithTag("profile-storage-freezer")
            .performScrollTo().performClick()
        rule.onNodeWithText("7 дня").performScrollTo().performClick()
        rule.runOnIdle {
            assertTrue(draft.value.refrigeratorAvailable)
            assertTrue(draft.value.freezerAvailable)
            assertEquals(7, draft.value.foodPortrait.routine.defaultCookAheadDays)
        }
    }
}
