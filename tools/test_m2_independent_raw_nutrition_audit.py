import csv
import json
import tempfile
import unittest
from pathlib import Path

from m2_independent_raw_nutrition_audit import (
    MACROS,
    audit_queue,
    load_nutrient_sources,
)
from m2_documentary_queue_audit import EXPECTED_COLUMNS


ROOT = Path(__file__).resolve().parents[1]
EVIDENCE = [
    ROOT / "fixtures/m2_fdc_reference_evidence.json",
    ROOT / "fixtures/m2_sr_legacy_evidence.json",
    ROOT / "fixtures/m2_russian_tvorog_candidate.json",
]


class IndependentRawNutritionAuditTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.path = Path(self.tmp.name) / "queue.csv"
        sources = load_nutrient_sources(EVIDENCE)
        rice = sources["rice"]
        self.expected = {
            macro: rice["per_100g"][macro] * 0.8
            for macro, _ in MACROS
        }
        source = rice["source_url"]
        entry = f"rice:80g (Rice; dry input; {source})"
        self.rows = []
        for index in range(150):
            row = dict.fromkeys(EXPECTED_COLUMNS, "")
            row.update(
                recipe_id=f"recipe-{index:03}",
                recipe_title=f"Home meal {index}",
                raw_ingredient_weights_and_source_references=entry,
                raw_ingredient_approximate_kcal_not_finished_lab_measurement=(
                    f"{self.expected['energy_kcal']:.3f}"
                ),
                independent_raw_kcal=str(self.expected["energy_kcal"]),
                independent_raw_protein_g=str(self.expected["protein_g"]),
                independent_raw_fat_g=str(self.expected["fat_g"]),
                independent_raw_carbs_g=str(self.expected["carbs_g"]),
            )
            self.rows.append(row)
        self.write()

    def write(self):
        with self.path.open("w", newline="", encoding="utf-8") as handle:
            writer = csv.DictWriter(handle, fieldnames=EXPECTED_COLUMNS)
            writer.writeheader()
            writer.writerows(self.rows)

    def test_recalculates_all_150_recipes_against_pinned_sources(self):
        report = audit_queue(self.path, EVIDENCE)
        self.assertEqual("PASS_INDEPENDENT_RAW_MACRO_RECALCULATION", report["status"])
        self.assertEqual(150, report["recipes_recalculated"])
        self.assertEqual(37, report["pinned_nutrient_source_count"])
        self.assertEqual(1, report["distinct_recipe_ingredient_count"])

    def test_each_raw_macro_is_checked_independently(self):
        for macro, column in MACROS:
            with self.subTest(macro=macro):
                self.rows[0][column] = str(self.expected[macro] + 0.1)
                self.write()
                report = audit_queue(self.path, EVIDENCE)
                self.assertEqual("FAIL", report["status"])
                self.assertIn(
                    f"RAW_{macro.upper()}_RECALCULATION_MISMATCH",
                    report["records"][0]["issues"],
                )
                self.rows[0][column] = str(self.expected[macro])

    def test_displayed_energy_must_match_recomputed_energy(self):
        self.rows[0]["raw_ingredient_approximate_kcal_not_finished_lab_measurement"] = "999"
        self.write()
        report = audit_queue(self.path, EVIDENCE)
        self.assertIn(
            "DISPLAYED_RAW_KCAL_RECALCULATION_MISMATCH",
            report["records"][0]["issues"],
        )

    def test_source_url_and_ingredient_identity_must_match_pinned_record(self):
        self.rows[0]["raw_ingredient_weights_and_source_references"] = (
            "rice:80g (Rice; dry input; https://fdc.nal.usda.gov/food-details/1/nutrients)"
        )
        self.write()
        report = audit_queue(self.path, EVIDENCE)
        self.assertIn(
            "NUTRIENT_SOURCE_REFERENCE_MISMATCH:rice",
            report["records"][0]["issues"],
        )

    def test_unpinned_release_or_allergen_overclaim_is_rejected(self):
        document = json.loads(EVIDENCE[0].read_text(encoding="utf-8"))
        document["release"] = "Unpinned release"
        bad_release = Path(self.tmp.name) / "untrusted-release.json"
        bad_release.write_text(json.dumps(document), encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "USDA release is not pinned"):
            load_nutrient_sources([bad_release])

        document = json.loads(EVIDENCE[0].read_text(encoding="utf-8"))
        document["foods"][0]["allergen_reviewed"] = True
        bad_allergen = Path(self.tmp.name) / "allergen-overclaim.json"
        bad_allergen.write_text(json.dumps(document), encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "malformed nutrient values or allergen overclaim"):
            load_nutrient_sources([bad_allergen])

    def test_missing_or_malformed_input_is_not_approved(self):
        self.rows[0]["raw_ingredient_weights_and_source_references"] = ""
        self.write()
        report = audit_queue(self.path, EVIDENCE)
        self.assertEqual("FAIL", report["status"])
        self.assertIn("RAW_INGREDIENT_WEIGHTS_MISSING", report["records"][0]["issues"])

        self.rows[0]["raw_ingredient_weights_and_source_references"] = (
            "rice:eighty g (Rice; dry input; https://fdc.nal.usda.gov/food-details/2512381/nutrients)"
        )
        self.write()
        report = audit_queue(self.path, EVIDENCE)
        self.assertIn("RAW_INGREDIENT_WEIGHT_ENTRY_INVALID", report["records"][0]["issues"])

    def test_repeated_ingredient_entries_are_aggregated(self):
        url = load_nutrient_sources(EVIDENCE)["rice"]["source_url"]
        self.rows[0]["raw_ingredient_weights_and_source_references"] = (
            f"rice:40g (Rice; dry; {url}) | rice:40g (Rice; dry; {url})"
        )
        self.write()
        report = audit_queue(self.path, EVIDENCE)
        self.assertEqual("PASS", report["records"][0]["status"])


if __name__ == "__main__":
    unittest.main()
