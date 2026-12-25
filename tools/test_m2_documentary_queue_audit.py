import csv
import hashlib
import tempfile
import unittest
from pathlib import Path

from m2_documentary_queue_audit import EXPECTED_COLUMNS, audit_documentary_queue


class M2DocumentaryQueueAuditTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.path = Path(self.tmp.name) / "documentary-review-queue.csv"
        self.rows = [self.row(i) for i in range(150)]

    def row(self, i):
        excerpt = (
            f"Independent published home-cooking source {i}: prepare vegetables, "
            "cook them until tender, combine with the grain, and serve warm."
        )
        row = dict.fromkeys(EXPECTED_COLUMNS, "")
        row.update(
            recipe_id=f"recipe-{i:03}",
            recipe_fingerprint_sha256=hashlib.sha256(f"recipe-{i}".encode()).hexdigest(),
            recipe_title=f"Домашнее блюдо {i}",
            raw_ingredient_weights_and_source_references="rice:80g (dry; https://fdc.nal.usda.gov/food-details/123)",
            preparation_steps="1. Cook the rice. | 2. Prepare the vegetables.",
            raw_ingredient_approximate_kcal_not_finished_lab_measurement="350.000",
            published_method_source="https://example.org/recipes/rice-and-vegetables",
            method_review_basis="SINGLE_PUBLISHED_METHOD",
            composed_published_step_count="",
            composed_published_step_source_links="",
            method_source_snapshot_sha256=hashlib.sha256(excerpt.encode()).hexdigest(),
            captured_method_excerpt_utf8=excerpt,
            method_applicability_notes="The method matches the ingredients and preparation sequence with a documented home-cooking adaptation.",
            review_record_reference="https://github.com/foodplan-ai/qa/blob/main/recipe-review.md",
            nutrition_basis="RAW_EDIBLE_INPUT_ESTIMATE",
            nutrition_calculation_notes="Independent raw edible input values summed from the cited ingredient references.",
            independent_raw_kcal="350.0",
            independent_raw_protein_g="12.0",
            independent_raw_fat_g="8.0",
            independent_raw_carbs_g="55.0",
            documentary_review_status="DOCUMENTARY_REVIEWED",
        )
        return row

    def write(self, rows=None, fields=EXPECTED_COLUMNS):
        with self.path.open("w", newline="", encoding="utf-8") as handle:
            writer = csv.DictWriter(handle, fieldnames=fields)
            writer.writeheader()
            writer.writerows([{key: row[key] for key in fields} for row in (self.rows if rows is None else rows)])

    def test_150_documentary_methods_pass_without_physical_trials_or_sku_labels(self):
        self.write()
        report = audit_documentary_queue(self.path)
        self.assertEqual(150, report["authored_recipes"])
        self.assertEqual(150, report["documentary_methods_reviewed"])
        self.assertEqual(0, report["documentary_methods_pending"])
        self.assertEqual("PASS", report["documentary_method_gate"])
        self.assertEqual("OPEN_NOT_EVALUATED_BY_THIS_CHECK", report["overall_m2_acceptance"])
        self.assertFalse(report["requirements"]["physical_trial_per_recipe"])
        self.assertFalse(report["requirements"]["sku_label_per_recipe"])
        self.assertNotIn("independently recompute every macro", report["scope_limit"])

    def test_unreviewed_or_stale_rows_keep_documentary_gate_open(self):
        self.rows[1]["documentary_review_status"] = "PENDING_DOCUMENTARY_REVIEW"
        self.rows[2]["documentary_review_status"] = "INVALID_OR_STALE_REVIEW"
        self.write()
        report = audit_documentary_queue(self.path)
        self.assertEqual(1, report["documentary_methods_pending"])
        self.assertEqual(1, report["documentary_methods_invalid"])
        self.assertEqual("OPEN", report["documentary_method_gate"])

    def test_snapshot_digest_and_source_link_are_verified(self):
        self.rows[0]["method_source_snapshot_sha256"] = "0" * 64
        self.rows[1]["published_method_source"] = "http://example.org/recipe"
        self.write()
        report = audit_documentary_queue(self.path)
        self.assertEqual("OPEN", report["documentary_method_gate"])
        self.assertIn("METHOD_SNAPSHOT_SHA256_MISMATCH", report["records"][0]["issues"])
        self.assertIn("PUBLISHED_METHOD_SOURCE_INVALID", report["records"][1]["issues"])

    def test_missing_raw_nutrition_arithmetic_blocks_documentary_gate(self):
        self.rows[0]["independent_raw_protein_g"] = ""
        self.write()
        report = audit_documentary_queue(self.path)
        self.assertEqual("OPEN", report["documentary_method_gate"])
        self.assertIn("RAW_NUTRITION_ARITHMETIC_INCOMPLETE", report["records"][0]["issues"])

    def test_duplicate_ids_or_titles_and_unknown_schema_are_rejected(self):
        self.rows[1]["recipe_id"] = self.rows[0]["recipe_id"]
        self.write()
        with self.assertRaisesRegex(ValueError, "duplicate recipe_id"):
            audit_documentary_queue(self.path)

        self.rows[1]["recipe_id"] = "recipe-001"
        self.rows[1]["recipe_title"] = self.rows[0]["recipe_title"]
        self.write()
        with self.assertRaisesRegex(ValueError, "duplicate recipe_title"):
            audit_documentary_queue(self.path)

        self.write(fields=EXPECTED_COLUMNS[:-1])
        with self.assertRaisesRegex(ValueError, "schema"):
            audit_documentary_queue(self.path)

    def test_malformed_csv_row_width_is_rejected(self):
        self.write()
        with self.path.open("a", encoding="utf-8") as handle:
            handle.write(",unexpected-cell\n")
        with self.assertRaisesRegex(ValueError, "column count"):
            audit_documentary_queue(self.path)

    def test_composed_methods_must_reference_each_reviewed_step(self):
        self.rows[0]["method_review_basis"] = "COMPOSED_PUBLISHED_TECHNIQUES"
        self.rows[0]["composed_published_step_count"] = "2"
        self.rows[0]["composed_published_step_source_links"] = (
            "1:https://example.org/recipes/cook-rice | 2:https://example.org/recipes/cook-vegetables"
        )
        self.write()
        report = audit_documentary_queue(self.path)
        self.assertEqual("PASS", report["documentary_method_gate"])

        self.rows[0]["composed_published_step_source_links"] = "1:https://example.org/recipes/cook-rice"
        self.write()
        report = audit_documentary_queue(self.path)
        self.assertEqual("OPEN", report["documentary_method_gate"])
        self.assertIn("COMPOSED_STEP_SOURCE_COVERAGE_MISMATCH", report["records"][0]["issues"])


if __name__ == "__main__":
    unittest.main()
