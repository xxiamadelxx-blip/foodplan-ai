import copy
import hashlib
import json
import unittest

from m2_usda_retn_rice_audit import DEFAULT_EVIDENCE, audit_evidence


class UsdaRiceRetentionEvidenceAuditTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.evidence = json.loads(DEFAULT_EVIDENCE.read_text(encoding="utf-8"))

    def test_official_rice_water_used_row_has_no_macro_retention_factors(self):
        result = audit_evidence(self.evidence)
        self.assertEqual("PASS_RICE_MACRONUTRIENT_RETENTION_ABSENCE_SCREEN", result["status"])
        self.assertEqual(26, result["row_record_count"])
        self.assertEqual([], result["macronutrient_retention_numbers_present"])
        self.assertEqual("OPEN_NOT_EVALUATED_BY_THIS_CHECK", result["overall_m2_acceptance"])

    def test_phosphorus_record_is_retained_without_treating_it_as_protein(self):
        rows = self.evidence["nutrient_records"]
        phosphorus = [row for row in rows if row["nutrient_number"] == "305"]
        self.assertEqual(1, len(phosphorus))
        self.assertEqual("Phosphorus, P", phosphorus[0]["nutrient_name"])
        self.assertNotIn("203", {row["nutrient_number"] for row in rows})

    def test_rejects_a_forged_macro_factor_even_when_summary_and_excerpt_are_rehashed(self):
        altered = copy.deepcopy(self.evidence)
        final = altered["source_row_lines"][-1]
        altered["source_row_lines"][-1] = final.replace("~338~^~Lutein + zeaxanthin~", "~203~^~Protein~")
        altered["exact_row_excerpt_sha256_normalized_lines"] = hashlib.sha256(
            "\n".join(altered["source_row_lines"]).encode("ascii")
        ).hexdigest()
        altered["nutrient_records"][-1]["nutrient_number"] = "203"
        altered["nutrient_records"][-1]["nutrient_name"] = "Protein"
        altered["macronutrient_retention_numbers_present"] = ["203"]

        result = audit_evidence(altered)
        self.assertEqual("FAIL", result["status"])
        self.assertIn("MACRONUTRIENT_RETENTION_PRESENT", result["failed_checks"])
        self.assertIn("SOURCE_ROW_EXCERPT_NOT_PINNED", result["failed_checks"])

    def test_rejects_truncated_or_rewritten_source_rows(self):
        altered = copy.deepcopy(self.evidence)
        altered["source_row_lines"].pop()
        result = audit_evidence(altered)
        self.assertEqual("FAIL", result["status"])
        self.assertIn("SOURCE_ROW_EXCERPT_SHA256_MISMATCH", result["failed_checks"])
        self.assertIn("SOURCE_ROW_RECORD_COUNT_MISMATCH", result["failed_checks"])


if __name__ == "__main__":
    unittest.main()
