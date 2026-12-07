import copy
import json
import unittest

from m2_magnit_tofu_sku_label_screen import (
    DEFAULT_EVIDENCE,
    DEFAULT_RETAIL_CAPTURE,
    audit,
)


class MagnitTofuSkuLabelScreenTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.evidence = json.loads(DEFAULT_EVIDENCE.read_text(encoding="utf-8"))
        cls.retail = json.loads(DEFAULT_RETAIL_CAPTURE.read_text(encoding="utf-8"))

    def test_exact_retailer_composition_is_partial_and_traces_remain_unknown(self):
        result = audit(self.evidence, self.retail)
        self.assertEqual(
            "PARTIAL_RETAILER_COMPOSITION_EVIDENCE_TRACES_UNKNOWN",
            result["status"],
        )
        self.assertEqual("1000237883", result["retailer_article"])
        self.assertEqual("Едемский Сад", result["manufacturer"])
        self.assertEqual(250, result["pack_grams"])
        self.assertTrue(result["soy_named_in_ingredients"])
        self.assertFalse(result["trace_disclosure_published"])
        self.assertIsNone(result["gtin"])
        self.assertEqual("UNKNOWN", result["allergen_clearance"])
        self.assertEqual("NOT_ESTABLISHED_NUTRITION_DIFFERS",
                         result["nutrition_equivalence"])
        self.assertEqual([], result["failed_checks"])

    def test_trace_or_package_identity_cannot_be_fabricated_in_this_screen(self):
        for field, value in (
            ("precautionary_trace_text", "следы орехов отсутствуют"),
            ("gtin", "4650190240036"),
            ("package_back_label_image_url", "https://example.org/back.jpg"),
        ):
            with self.subTest(field=field):
                evidence = copy.deepcopy(self.evidence)
                evidence["published_composition"][field] = value
                result = audit(evidence, self.retail)
                self.assertTrue(any(
                    error.startswith("UNVERIFIED_LABEL_FIELD_POPULATED:")
                    for error in result["failed_checks"]
                ))
                self.assertEqual("UNKNOWN", result["allergen_clearance"])

    def test_digest_covers_extracted_excerpt_not_raw_page_or_arbitrary_text(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["page_capture"]["extracted_text"] += " altered"
        result = audit(evidence, self.retail)
        self.assertIn("RENDERED_EXTRACT_DIGEST_OR_SCOPE_MISMATCH",
                      result["failed_checks"])
        evidence = copy.deepcopy(self.evidence)
        evidence["page_capture"]["html_sha256"] = "0" * 64
        self.assertIn("RENDERED_EXTRACT_DIGEST_OR_SCOPE_MISMATCH",
                      audit(evidence, self.retail)["failed_checks"])

    def test_nutrition_mismatch_cannot_be_promoted_to_fdc_equivalence(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["nutrition_comparison"]["equivalence_status"] = "EQUIVALENT"
        result = audit(evidence, self.retail)
        self.assertIn("NUTRIENT_EQUIVALENCE_NOT_FAIL_CLOSED",
                      result["failed_checks"])

    def test_overall_recipe_and_allergen_acceptance_stay_open(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["overall_m2_acceptance"] = "PASS"
        result = audit(evidence, self.retail)
        self.assertIn("OVERALL_M2_ACCEPTANCE_PROMOTED", result["failed_checks"])
        evidence = copy.deepcopy(self.evidence)
        evidence["allergen_clearance"] = "CLEAR"
        self.assertIn("ALLERGEN_CLEARANCE_PROMOTED",
                      audit(evidence, self.retail)["failed_checks"])


if __name__ == "__main__":
    unittest.main()
