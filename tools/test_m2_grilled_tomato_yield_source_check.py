import copy
import json
import unittest

from m2_grilled_tomato_yield_source_check import DEFAULT_EVIDENCE, audit_evidence


class GrilledTomatoYieldSourceCheckTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.evidence = json.loads(DEFAULT_EVIDENCE.read_text(encoding="utf-8"))

    def test_candidate_source_is_retained_but_numeric_transfer_is_rejected(self):
        result = audit_evidence(self.evidence)
        self.assertEqual("PASS_REJECTED_NONMATCHING_GRILLED_TOMATO_SOURCE", result["status"])
        self.assertEqual(1, result["published_records_checked"])
        self.assertIsNone(result["numeric_factor_transferred"])
        self.assertEqual("UNKNOWN", result["cooked_component_state"])
        self.assertEqual("OPEN_NOT_EVALUATED_BY_THIS_CHECK", result["overall_m2_acceptance"])

    def test_rejects_changed_weight_change_observation(self):
        altered = copy.deepcopy(self.evidence)
        altered["published_measurements"]["mean_weight_change_percent"] = -8.1
        result = audit_evidence(altered)
        self.assertEqual("FAIL", result["status"])
        self.assertIn("PUBLISHED_MEASUREMENTS_MISMATCH", result["failed_checks"])

    def test_rejects_transferring_a_source_factor_to_the_recipe(self):
        altered = copy.deepcopy(self.evidence)
        altered["applicability_review"]["transferred_factor"] = 0.881
        altered["applicability_review"]["estimated_cooked_component_grams"] = 123.34
        result = audit_evidence(altered)
        self.assertEqual("FAIL", result["status"])
        self.assertIn("NONMATCHING_YIELD_FACTOR_TRANSFERRED", result["failed_checks"])
        self.assertIn("UNSUPPORTED_COOKED_COMPONENT_ESTIMATE_ADDED", result["failed_checks"])

    def test_rejects_erasing_shape_or_method_mismatch(self):
        altered = copy.deepcopy(self.evidence)
        altered["applicability_review"]["unmatched_features"].pop()
        result = audit_evidence(altered)
        self.assertEqual("FAIL", result["status"])
        self.assertIn("APPLICABILITY_MISMATCHES_INCOMPLETE", result["failed_checks"])


if __name__ == "__main__":
    unittest.main()
