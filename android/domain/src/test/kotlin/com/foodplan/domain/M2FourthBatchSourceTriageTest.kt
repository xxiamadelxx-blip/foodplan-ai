package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

/** Gate: research leads do not equal independently documented published methods. */
class M2FourthBatchSourceTriageTest {
    @Test fun acceptedMethodsClearTheFourthBatchResearchQueue() {
        val rows = M2FourthBatchSourceTriage.remainingAgainst()
        assertTrue(M2PublishedMethodReviews.reviews.containsKey("b4_lentil_pepper_millet_stuff"))
        assertEquals(0, rows.size)
        assertEquals(rows.map { it.priority }.sorted(), rows.map { it.priority })
        assertTrue(rows.all { it.recipeId !in M2PublishedMethodReviews.reviews })
        assertTrue(rows.all { it.blocker.isNotBlank() })
        assertEquals(0, rows.count { it.disposition ==
            M2FourthBatchSourceTriage.Disposition.METHOD_CANDIDATE })
        assertEquals(0, rows.count { it.disposition ==
            M2FourthBatchSourceTriage.Disposition.PARTIAL_METHOD_ONLY })
        assertEquals(0, rows.count { it.disposition ==
            M2FourthBatchSourceTriage.Disposition.SOURCE_NOT_APPLICABLE })
        assertEquals(0, rows.count { it.disposition ==
            M2FourthBatchSourceTriage.Disposition.UNSEARCHED })
    }

    @Test fun searchLeadsDoNotSilentlyPromoteM2AcceptedCount() {
        assertEquals(150, M2PublishedMethodReviews.reviews.size)
        assertEquals(150, RecipeEvidenceAudit.report().documentedReviewed)
        for (candidate in M2FourthBatchSourceTriage.candidates) {
            val recipe = OfflineRecipes.curatedDrafts.single { it.id == candidate.recipeId }
            assertEquals(
                candidate.recipeId in M2PublishedMethodReviews.reviews,
                RecipeEvidenceAudit.inspect(
                    recipe, M2PublishedMethodReviews.reviews[candidate.recipeId]
                ).documentedReady
            )
            assertFalse(RecipeEvidenceAudit.inspect(recipe).skuLabelCleared)
            if (candidate.publicationUrl != null) {
                assertTrue(candidate.publicationUrl.startsWith("https://"))
            }
        }
    }

    @Test fun acceptedCandidateDropsFromResearchQueueWithoutChangingHistory() {
        val baseline = M2FourthBatchSourceTriage.remainingAgainst(accepted = emptyMap())
        val first = baseline.first().recipeId
        val fake = M2PublishedMethodReviews.reviews.values.first().copy(recipeId = first)
        val result = M2FourthBatchSourceTriage.remainingAgainst(
            accepted = mapOf(first to fake))
        assertEquals(24, result.size)
        assertFalse(result.any { it.recipeId == first })
        assertEquals(25, M2FourthBatchSourceTriage.candidates.size)
    }
}
