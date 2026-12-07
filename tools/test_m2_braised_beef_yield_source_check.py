import copy
import json
import unittest

from m2_braised_beef_yield_source_check import DEFAULT_EVIDENCE, DEFAULT_SOURCE, audit_evidence


class BraisedBeefYieldSourceCheckTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.evidence = json.loads(DEFAULT_EVIDENCE.read_text(encoding="utf-8"))

    def test_pinned_usda_row_supports_only_approximate_beef_component(self):
        result = audit_evidence(self.evidence, DEFAULT_SOURCE)
        self.assertEqual("PASS_APPROXIMATE_BRAISED_BEEF_COMPONENT_ONLY", result["status"])
        self.assertEqual("Braised", result["published_method"])
        self.assertEqual(0.67, result["component_factor_ratio"])
        self.assertEqual(134.0, result["estimated_beef_component_grams"])
        self.assertEqual({"minimum": 112.0, "maximum": 168.0}, result["observed_sample_component_range_grams"])
        self.assertIsNone(result["whole_dish_yield"])
        self.assertEqual([], result["failed_checks"])

    def test_modified_pinned_source_hash_is_rejected(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["source"]["captured_source_sha256"] = "0" * 64
        self.assertIn("SOURCE_SNAPSHOT_METADATA_MISMATCH", audit_evidence(evidence, DEFAULT_SOURCE)["failed_checks"])

    def test_wrong_or_direct_heat_source_row_is_rejected(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["published_measurements"]["preparation_method"] = "Broiled or Grilled"
        self.assertIn("PUBLISHED_MEASUREMENTS_MISMATCH", audit_evidence(evidence, DEFAULT_SOURCE)["failed_checks"])

    def test_wrong_foodplan_recipe_or_raw_basis_is_rejected(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["foodplan_candidate"]["fooddata_central_id"] = 13948
        self.assertIn("FOODPLAN_RAW_INPUT_BASIS_MISMATCH", audit_evidence(evidence, DEFAULT_SOURCE)["failed_checks"])

    def test_component_arithmetic_and_observed_range_cannot_drift(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["foodplan_candidate"]["component_yield_estimate_grams"] = 200.0
        evidence["applicability_review"]["observed_sample_component_range_grams"]["maximum"] = 200.0
        result = audit_evidence(evidence, DEFAULT_SOURCE)
        self.assertIn("COMPONENT_YIELD_ARITHMETIC_MISMATCH", result["failed_checks"])
        self.assertIn("OBSERVED_SAMPLE_RANGE_ARITHMETIC_MISMATCH", result["failed_checks"])

    def test_factor_does_not_promote_whole_dish_yield_or_macros(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["applicability_review"]["whole_dish_finished_yield_grams"] = 700.0
        evidence["applicability_review"]["cooked_macronutrients"] = {"kcal": 500.0}
        result = audit_evidence(evidence, DEFAULT_SOURCE)
        self.assertIn("WHOLE_DISH_YIELD_INFERRED_FROM_COMPONENT", result["failed_checks"])
        self.assertIn("COOKED_NUTRITION_OR_RETENTION_INFERRED", result["failed_checks"])

    def test_broad_cut_mismatch_and_allergen_unknown_must_remain_explicit(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["applicability_review"]["known_differences"] = []
        evidence["applicability_review"]["allergen_label_clearance"] = "CLEAR"
        result = audit_evidence(evidence, DEFAULT_SOURCE)
        self.assertIn("APPLICABILITY_LIMITS_INCOMPLETE", result["failed_checks"])
        self.assertIn("SKU_OR_ALLERGEN_STATE_PROMOTED", result["failed_checks"])


if __name__ == "__main__":
    unittest.main()
