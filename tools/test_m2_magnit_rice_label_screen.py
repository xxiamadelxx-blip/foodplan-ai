import copy
import json
import unittest

from m2_magnit_rice_label_screen import (
    DEFAULT_EVIDENCE,
    DEFAULT_RETAIL_CAPTURE,
    audit,
)


class MagnitRiceSkuLabelScreenTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.evidence = json.loads(DEFAULT_EVIDENCE.read_text(encoding="utf-8"))
        cls.retail = json.loads(DEFAULT_RETAIL_CAPTURE.read_text(encoding="utf-8"))

    def test_exact_retail_article_remains_price_only_without_a_package_label(self):
        result = audit(self.evidence, self.retail)
        self.assertEqual(
            "BLOCKED_EXACT_SKU_BACK_LABEL_UNAVAILABLE", result["status"]
        )
        self.assertEqual("3152910005", result["retailer_article"])
        self.assertEqual(800, result["retailer_pack_grams"])
        self.assertIsNone(result["gtin"])
        self.assertEqual("UNKNOWN", result["allergen_clearance"])
        self.assertEqual([], result["failed_checks"])

    def test_variable_brand_must_not_be_represented_as_a_manufacturer_sku(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["retailer_item"]["brand_scope"] = "МАГНИТ"
        self.assertIn(
            "VARIABLE_BRAND_SCOPE_NOT_RECORDED",
            audit(evidence, self.retail)["failed_checks"],
        )

    def test_fake_gtin_or_back_label_cannot_clear_the_blocker(self):
        for key, value in (
            ("gtin", "4600000000000"),
            ("package_back_label_image_url", "https://example.org/label.jpg"),
            ("composition_text", "рис"),
            ("possible_trace_text", "следы не указаны"),
        ):
            with self.subTest(field=key):
                evidence = copy.deepcopy(self.evidence)
                evidence["label_evidence"][key] = value
                result = audit(evidence, self.retail)
                self.assertIn(
                    "UNVERIFIED_LABEL_FIELD_POPULATED:" + key,
                    result["failed_checks"],
                )
                self.assertEqual("UNKNOWN", result["allergen_clearance"])

    def test_marketing_copy_and_a_different_grade_are_not_label_evidence(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["excluded_comparator"]["decision"] = "MATCHED"
        self.assertIn(
            "NONMATCHING_COMPARATOR_NOT_EXCLUDED",
            audit(evidence, self.retail)["failed_checks"],
        )
        evidence = copy.deepcopy(self.evidence)
        evidence["manufacturer_candidate"]["retrieval_outcome"] = "HTTP_200"
        self.assertIn(
            "MANUFACTURER_CANDIDATE_NOT_FAIL_CLOSED",
            audit(evidence, self.retail)["failed_checks"],
        )

    def test_label_clearance_requires_explicit_reviewed_traces(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["label_evidence"]["trace_allergen_disclosure_verified"] = True
        evidence["label_evidence"]["allergen_clearance"] = "CLEAR"
        result = audit(evidence, self.retail)
        self.assertIn("TRACE_DISCLOSURE_PROMOTED", result["failed_checks"])
        self.assertIn("ALLERGEN_CLEARANCE_PROMOTED", result["failed_checks"])


if __name__ == "__main__":
    unittest.main()
