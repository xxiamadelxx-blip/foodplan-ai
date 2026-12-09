import copy
import json
import unittest

from m2_grilled_zucchini_yield_source_check import DEFAULT_EVIDENCE, audit_evidence


class GrilledZucchiniYieldSourceCheckTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.evidence = json.loads(DEFAULT_EVIDENCE.read_text(encoding="utf-8"))

    def test_candidate_source_is_retained_but_numeric_transfer_is_rejected(self):
        result = audit_evidence(self.evidence)
        self.assertEqual("PASS_REJECTED_NONMATCHING_GRILLED_ZUCCHINI_SOURCE", result["status"])
        self.assertEqual(2, result["published_records_checked"])
        self.assertIsNone(result["numeric_factor_transferred"])
        self.assertEqual("UNKNOWN", result["cooked_component_state"])
        self.assertEqual("OPEN_NOT_EVALUATED_BY_THIS_CHECK", result["overall_m2_acceptance"])

    def test_rejects_changing_either_variety_measurement(self):
        altered = copy.deepcopy(self.evidence)
        altered["published_measurements"][1]["mean_weight_after_over_before_ratio"] = 0.4
        result = audit_evidence(altered)
        self.assertEqual("FAIL", result["status"])
        self.assertIn("PUBLISHED_MEASUREMENTS_MISMATCH", result["failed_checks"])

    def test_rejects_transferring_a_source_factor_to_the_recipe(self):
        altered = copy.deepcopy(self.evidence)
        altered["applicability_review"]["transferred_factor"] = 0.4
        altered["applicability_review"]["estimated_cooked_component_grams"] = 84.0
        result = audit_evidence(altered)
        self.assertEqual("FAIL", result["status"])
        self.assertIn("NONMATCHING_YIELD_FACTOR_TRANSFERRED", result["failed_checks"])
        self.assertIn("UNSUPPORTED_COOKED_COMPONENT_ESTIMATE_ADDED", result["failed_checks"])

    def test_rejects_erasing_method_or_cultivar_mismatch(self):
        altered = copy.deepcopy(self.evidence)
        altered["applicability_review"]["unmatched_features"].pop()
        result = audit_evidence(altered)
        self.assertEqual("FAIL", result["status"])
        self.assertIn("APPLICABILITY_MISMATCHES_INCOMPLETE", result["failed_checks"])


if __name__ == "__main__":
    unittest.main()
