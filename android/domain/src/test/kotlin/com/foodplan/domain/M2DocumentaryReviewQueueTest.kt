package com.foodplan.domain

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import org.junit.Assert.*
import org.junit.Test

class M2DocumentaryReviewQueueTest {
    @Test fun all150AuthoredDishesHaveImmutableFingerprintButNoFakeExternalProof() {
        val lines = M2DocumentaryReviewQueue.generateCsv().trimEnd().lines()
        assertEquals(151, lines.size)
        assertTrue(lines.first().contains("recipe_fingerprint_sha256"))
        assertTrue(lines.first().contains("captured_method_excerpt_utf8"))
        assertTrue(lines.first().contains("method_review_basis"))
        assertTrue(lines.first().contains("composed_published_step_count"))
        assertTrue(lines.first().contains("composed_published_step_source_links"))
        assertTrue(lines.first().contains("published_ingredient_factor_sources_legacy_url_only"))
        assertTrue(lines.first().contains("published_ingredient_cooking_factor_evidence_optional"))
        assertTrue(lines.first().contains("independent_cooked_kcal_optional"))
        assertTrue(lines.first().contains("estimated_finished_yield_grams_optional"))
        assertTrue(lines.first().contains("estimated_yield_included_ingredient_ids_optional"))
        assertTrue(lines.first().contains("estimated_yield_untracked_mass_inputs_optional"))
        assertTrue(lines.first().contains("estimated_yield_calculation_notes_optional"))
        assertTrue(lines.first().contains("physical_cooking_trial_reference_optional"))
        assertFalse(lines.first().contains("required_measured_cooked_yield"))
        val content = lines.drop(1).joinToString("\n")
        assertFalse(content.contains("PENDING_DOCUMENTARY_REVIEW"))
        assertTrue(content.contains("DOCUMENTARY_REVIEWED"))
        assertTrue(content.contains("https://1000.menu/cooking/50028-omlet-s-pomidorami-na-skovorode"))
        assertEquals(0,lines.drop(1).count { it.endsWith("\"PENDING_DOCUMENTARY_REVIEW\"") })
        assertEquals(150,lines.drop(1).count { it.endsWith("\"DOCUMENTARY_REVIEWED\"") })
        assertTrue(content.contains("RAW_EDIBLE_INPUT_ESTIMATE"))
        assertTrue(content.contains("COMPOSED_PUBLISHED_TECHNIQUES"))
        assertTrue(content.contains("https://www.quakeroats.com/cooking-and-recipes/carrot-cake-baked-oats"))
        assertTrue(content.contains("https://fdc.nal.usda.gov/food-details/"))
        assertTrue(content.contains("сырой") || content.contains("сухой"))
        // The complete registry passes only because each authored dish has its own review.
        assertEquals(150,RecipeEvidenceAudit.report().documentedReviewed)
        assertTrue(RecipeEvidenceAudit.report().meetsM2Gate)
    }

    @Test fun originalRecipeEditsChangeTheExternalReviewFingerprint() {
        val recipe = OfflineRecipes.curatedDrafts.first()
        val changed = recipe.copy(
            ingredients = recipe.ingredients.mapIndexed { i, v ->
                if (i == 0) v.copy(grams = v.grams + 2) else v
            }
        )
        assertNotEquals(RecipeEvidenceAudit.fingerprint(recipe),
            RecipeEvidenceAudit.fingerprint(changed))
        assertEquals(64, RecipeEvidenceAudit.fingerprint(recipe).length)
        assertEquals(RecipeEvidenceAudit.fingerprint(recipe),
            RecipeEvidenceAudit.fingerprint(recipe))
    }

    @Test fun generatedCombinatorialTemplatesCannotBeSubmittedAs150AuthoredDishes() {
        try {
            M2DocumentaryReviewQueue.generateCsv(
                OfflineRecipes.curatedDrafts.take(149) +
                    OfflineRecipes.generatedPrototypes.first())
            fail("Synthetic template must not masquerade as independently authored recipe")
        } catch (_: IllegalArgumentException) {
            // Expected hard rejection.
        }
    }

    @Test fun exportIncludesNumericFactorSourceFactAndNormalization() {
        val recipe = OfflineRecipes.curatedDrafts.first()
        val ingredient = recipe.ingredients.first()
        val snapshot = "Fixture row ${ingredient.id}: finished yield 1.0 ratio."
        val factor = PublishedCookingFactorEvidence(
            ingredientId = ingredient.id,
            coveredRecipeStepNumbers = setOf(1),
            factorType = PublishedCookingFactorType.FINISHED_YIELD,
            factorValue = 1.0,
            sourceReference = "https://example.org/yield/table",
            sourceRecordLocator = "Fixture yield table row 1",
            ingredientState = "Fixture raw edible ${ingredient.id}",
            cookingMethod = "Fixture boiled method",
            applicabilityNotes = "Synthetic fixture, not a reviewed real source.",
            sourceFactSnapshot = snapshot,
            sourceFactSha256 = RecipeEvidenceAudit.sha256Utf8(snapshot)
        )
        val reviews = M2PublishedMethodReviews.reviews.toMutableMap().apply {
            this[recipe.id] = getValue(recipe.id).copy(publishedCookingFactors = listOf(factor))
        }

        val csv = M2DocumentaryReviewQueue.generateCsv(documentaryReviews = reviews)
        assertTrue(csv.contains("source_value=1.0 RATIO"))
        assertTrue(csv.contains("captured_fact=$snapshot"))
    }

    @Test fun reportsNameTheDocumentarySubgateAndDoNotClaimOverallM2Pass() {
        val queuePath = Files.createTempFile("foodplan-m2-documentary-", ".csv")
        val auditPath = Files.createTempFile("foodplan-m2-audit-", ".csv")
        try {
            val queueOutput = captureStdout {
                M2DocumentaryReviewQueue.main(arrayOf(queuePath.toString()))
            }
            val auditOutput = captureStdout {
                M2RecipeAuditExport.main(arrayOf(auditPath.toString()))
            }

            assertTrue(queueOutput.contains("M2 documentary method subgate: PASS"))
            assertTrue(auditOutput.contains("M2 DOCUMENTARY METHOD SUBGATE: PASS"))
            assertTrue(queueOutput.contains("Overall M2 acceptance: OPEN"))
            assertTrue(auditOutput.contains("Overall M2 acceptance: OPEN"))
            assertFalse(queueOutput.contains("M2 RELEASE GATE: PASS"))
            assertFalse(auditOutput.contains("M2 RELEASE GATE: PASS"))
        } finally {
            Files.deleteIfExists(queuePath)
            Files.deleteIfExists(auditPath)
        }
    }

    private fun captureStdout(block: () -> Unit): String {
        val previous = System.out
        val bytes = ByteArrayOutputStream()
        return try {
            System.setOut(PrintStream(bytes, true, StandardCharsets.UTF_8))
            block()
            bytes.toString(StandardCharsets.UTF_8)
        } finally {
            System.setOut(previous)
        }
    }
}
