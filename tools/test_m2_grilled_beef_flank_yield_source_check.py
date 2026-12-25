import copy
import json
import unittest

from m2_grilled_beef_flank_yield_source_check import DEFAULT_EVIDENCE, DEFAULT_SOURCE, audit_evidence


class GrilledBeefFlankYieldSourceCheckTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.evidence = json.loads(DEFAULT_EVIDENCE.read_text(encoding="utf-8"))

    def test_pinned_usda_row_supports_only_approximate_beef_component(self):
        result = audit_evidence(self.evidence, DEFAULT_SOURCE)
        self.assertEqual("PASS_APPROXIMATE_BEEF_COMPONENT_ONLY", result["status"])
        self.assertEqual(23654, result["published_ndb_row"])
        self.assertEqual(0.81, result["component_factor_ratio"])
        self.assertEqual(153.9, result["estimated_beef_component_grams"])
        self.assertIsNone(result["whole_dish_yield"])
        self.assertEqual([], result["failed_checks"])

    def test_modified_pinned_source_hash_is_rejected(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["source"]["captured_source_sha256"] = "0" * 64
        self.assertIn("SOURCE_SNAPSHOT_METADATA_MISMATCH", audit_evidence(evidence, DEFAULT_SOURCE)["failed_checks"])

    def test_wrong_food_row_is_rejected(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["published_measurements"]["ndb_number"] = 13948
        self.assertIn("PUBLISHED_MEASUREMENTS_MISMATCH", audit_evidence(evidence, DEFAULT_SOURCE)["failed_checks"])

    def test_component_arithmetic_cannot_drift(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["foodplan_candidate"]["component_yield_estimate_grams"] = 190.0
        self.assertIn("COMPONENT_YIELD_ARITHMETIC_MISMATCH", audit_evidence(evidence, DEFAULT_SOURCE)["failed_checks"])

    def test_factor_does_not_promote_whole_dish_yield_or_macros(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["applicability_review"]["whole_dish_finished_yield_grams"] = 500.0
        evidence["applicability_review"]["cooked_macronutrients"] = {"kcal": 737.0}
        result = audit_evidence(evidence, DEFAULT_SOURCE)
        self.assertIn("WHOLE_DISH_YIELD_INFERRED_FROM_COMPONENT", result["failed_checks"])
        self.assertIn("COOKED_NUTRITION_OR_RETENTION_INFERRED", result["failed_checks"])

    def test_applicability_limits_are_mandatory(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["applicability_review"]["known_differences"] = []
        self.assertIn("APPLICABILITY_LIMITS_INCOMPLETE", audit_evidence(evidence, DEFAULT_SOURCE)["failed_checks"])


if __name__ == "__main__":
    unittest.main()
