import copy
import json
import unittest

from m2_magnit_tofu_sku_label_screen import (
    DEFAULT_OFF_CAPTURE,
    DEFAULT_EVIDENCE,
    DEFAULT_RETAIL_CAPTURE,
    audit,
)


class MagnitTofuSkuLabelScreenTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.evidence = json.loads(DEFAULT_EVIDENCE.read_text(encoding="utf-8"))
        cls.retail = json.loads(DEFAULT_RETAIL_CAPTURE.read_text(encoding="utf-8"))
        cls.openfoodfacts = json.loads(
            DEFAULT_OFF_CAPTURE.read_text(encoding="utf-8")
        )

    def test_historical_package_label_is_correlated_but_current_traces_stay_unknown(self):
        result = audit(self.evidence, self.retail)
        self.assertEqual(
            "HISTORICAL_PACKAGE_LABEL_MATCH_CORROBORATED_CURRENT_TRACES_UNKNOWN",
            result["status"],
        )
        self.assertEqual("1000237883", result["retailer_article"])
        self.assertEqual("Едемский Сад", result["manufacturer"])
        self.assertEqual(250, result["pack_grams"])
        self.assertTrue(result["soy_named_in_ingredients"])
        self.assertFalse(result["trace_disclosure_published"])
        self.assertFalse(result["precautionary_trace_statement_visible_on_historical_label"])
        self.assertEqual("4650190240036", result["gtin"])
        self.assertEqual(
            "HISTORICAL_PHOTOGRAPHED_LABEL_AND_SECOND_RETAILER_LISTING",
            result["gtin_status"],
        )
        self.assertEqual("2021-05-03", result["label_date"])
        self.assertTrue(result["historical_package_image_reviewed"])
        self.assertEqual("UNKNOWN", result["allergen_clearance"])
        self.assertEqual("NOT_ESTABLISHED_NUTRITION_DIFFERS",
                         result["nutrition_equivalence"])
        self.assertEqual([], result["failed_checks"])

    def test_historical_label_and_independent_retailer_are_pinned(self):
        evidence = self.evidence["historical_label"]
        self.assertEqual("4650190240036", evidence["gtin"])
        self.assertEqual("2021-05-03", evidence["visible_label_date"])
        self.assertIn("ingredients_ru.3.400.jpg", evidence["label_image_url"])
        self.assertEqual(
            "0071d9395a1a322f724c00f548776ce24b0a0c02448a0cd643160bc0df7879d0",
            evidence["label_image_sha256"],
        )
        self.assertEqual(
            "https://vodovoz.ru/catalog/myagkiy/94933/",
            evidence["second_retailer"]["url"],
        )
        self.assertEqual(
            "4650190240036",
            evidence["second_retailer"]["listed_barcode"],
        )
        self.assertFalse(evidence["current_label_validity_established"])

    def test_unpinned_openfoodfacts_snapshot_is_rejected(self):
        capture = copy.deepcopy(self.openfoodfacts)
        capture["product"]["code"] = "4650190240037"
        result = audit(self.evidence, self.retail, capture)
        self.assertIn("OPENFOODFACTS_SOURCE_CAPTURE_HASH_MISMATCH",
                      result["failed_checks"])

    def test_second_retailer_barcode_is_required_for_the_cross_match(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["historical_label"]["second_retailer"]["listed_barcode"] = (
            "4650190240037"
        )
        self.assertIn("SECOND_RETAILER_GTIN_MISMATCH",
                      audit(evidence, self.retail)["failed_checks"])

    def test_historical_label_cannot_be_promoted_to_current_allergen_clearance(self):
        evidence = copy.deepcopy(self.evidence)
        evidence["historical_label"]["current_label_validity_established"] = True
        result = audit(evidence, self.retail)
        self.assertIn("CURRENT_LABEL_VALIDITY_PROMOTED", result["failed_checks"])
        self.assertEqual("UNKNOWN", result["allergen_clearance"])
        evidence = copy.deepcopy(self.evidence)
        evidence["historical_label"]["gtin"] = "4650190240037"
        self.assertIn("HISTORICAL_LABEL_IDENTITY_OR_SCOPE_MISMATCH",
                      audit(evidence, self.retail)["failed_checks"])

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
