"""M2 evidence checks: independent unit regressions, NO fabricated live site access."""
import copy
import json
import subprocess
import sys
import tempfile
from pathlib import Path
import unittest
from urllib.error import HTTPError

from verify_ru_retail_rice import (check_pages, validate_manifest, verify_public_page,
    visible_text, classify_public_response)

FIXTURE = Path("fixtures/m2_ru_retail_rice_candidates.json")


class RussianRetailEvidenceTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.fixture = json.loads(FIXTURE.read_text(encoding="utf-8"))
        cls.items = validate_manifest(cls.fixture)

    @staticmethod
    def sample_page(item):
        nutrition = item["nutrition_per_100g"]
        contents = ", ".join(item["composition"])
        return (
            "<html><script>Secret offer 0 rubles, allergens free</script>"
            "<h1>" + item["title"] + "</h1>"
            "<h3>Пищевая и энергетическая ценность в 100 г.</h3>"
            "<p>Калорийность " + str(nutrition["kcal"]) + " ккал "
            "Белки " + str(nutrition["protein_g"]) + " г "
            "Жиры " + str(nutrition["fat_g"]) + " г "
            "Углеводы " + str(nutrition["carbs_g"]) + " г</p>"
            "<h4>Вес/объем</h4><div>800 г</div>"
            "<h4>Состав</h4><p>" + contents + "</p>"
            "</html>"
        ).encode("utf-8")

    def test_cannot_promote_public_pages_to_package_or_stock_clearance(self):
        for item in self.items:
            self.assertIsNone(item["gtin"])
            self.assertIsNone(item["package_label_sha256"])
            self.assertIsNone(item["observed_address_price_kopeks"])
            self.assertFalse(item["allergen_traces_verified"])
            self.assertFalse(item["foodplan_reference_exact_match"])
        self.assertEqual(
            "PUBLIC_RETAILER_PRODUCT_CARD_NOT_ACTUAL_PACKAGE_LABEL",
            self.fixture["source_kind"]
        )

    def test_three_different_products_and_oil_containing_pilaf_variant(self):
        self.assertEqual({"54096", "56104", "56070"},
                         {item["retailer_product_id"] for item in self.items})
        oil = next(p for p in self.items if p["retailer_product_id"] == "56070")
        self.assertTrue(oil["compound_product"])
        self.assertEqual(2, len(oil["composition"]))
        self.assertIn("масло подсолнечное", oil["composition"][1])

    def test_fake_metadata_safety_clearance_is_refused(self):
        for key, value in (
            ("allergen_traces_verified", True),
            ("observed_address_price_kopeks", 10000),
            ("foodplan_reference_exact_match", True),
            ("package_label_sha256", "a" * 64),
            ("gtin", "4600000000000")
        ):
            data = copy.deepcopy(self.fixture)
            data["products"][0][key] = value
            with self.subTest(key=key):
                with self.assertRaises(ValueError):
                    validate_manifest(data)

    def test_public_page_fields_match_three_synthetic_html_samples(self):
        for item in self.items:
            with self.subTest(product=item["retailer_product_id"]):
                result = verify_public_page(self.sample_page(item), item)
                self.assertEqual(item["retailer_product_id"], result["retailer_product_id"])
                self.assertFalse(result["allergen_trace_label_verified"])
                self.assertFalse(result["address_price_verified"])
                self.assertFalse(result["exact_usda_ingredient_equivalence"])
                self.assertEqual(64, len(result["source_html_sha256"]))

    def test_repeated_composition_headings_do_not_hide_real_label(self):
        item = next(p for p in self.items if p["retailer_product_id"] == "56104")
        original = self.sample_page(item).decode("utf-8")
        # A sticky navigation "Состав" appears before the real supplier label.
        # The first heading is >1250 characters before the actual ingredient list.
        expanded = original.replace(
            "<h4>Состав</h4>",
            "<h4>Состав</h4><p>" + ("служебная информация " * 75) +
            "</p><h4>Состав</h4>", 1
        ).encode("utf-8")
        verified = verify_public_page(expanded, item)
        self.assertEqual("56104", verified["retailer_product_id"])
        self.assertFalse(verified["physical_package_label_verified"])

    def test_marketing_copy_cannot_substitute_for_composition_panel(self):
        item = next(p for p in self.items if p["retailer_product_id"] == "56104")
        original = self.sample_page(item).decode("utf-8")
        declared = ", ".join(item["composition"])
        wrong = original.replace(
            "<h4>Состав</h4><p>" + declared + "</p>",
            "<p>Описание продукта: " + declared + "</p>" +
            "<h4>Состав</h4><p>совсем другой состав</p>"
        ).encode("utf-8")
        with self.assertRaises(ValueError):
            verify_public_page(wrong, item)

    def test_marketing_sentence_with_composition_word_cannot_substitute_for_heading(self):
        item = next(p for p in self.items if p["retailer_product_id"] == "56104")
        original = self.sample_page(item).decode("utf-8")
        declared = ", ".join(item["composition"])
        wrong = original.replace(
            "<h4>Состав</h4><p>" + declared + "</p>",
            "<p>Описание продукта, состав которого включает: " + declared + "</p>" +
            "<h4>Состав</h4><p>совсем другой состав</p>"
        ).encode("utf-8")
        with self.assertRaises(ValueError):
            verify_public_page(wrong, item)

    def test_plain_text_composition_label_is_not_a_semantic_heading(self):
        item = next(p for p in self.items if p["retailer_product_id"] == "56104")
        original = self.sample_page(item).decode("utf-8")
        declared = ", ".join(item["composition"])
        wrong = original.replace(
            "<h4>Состав</h4><p>" + declared + "</p>",
            "<p>Состав</p><p>" + declared + "</p>"
        ).encode("utf-8")
        with self.assertRaises(ValueError):
            verify_public_page(wrong, item)

    def test_composition_cannot_borrow_declared_text_from_later_review_widget(self):
        item = next(p for p in self.items if p["retailer_product_id"] == "56104")
        original = self.sample_page(item).decode("utf-8")
        declared = ", ".join(item["composition"])
        wrong = original.replace(
            "<h4>Состав</h4><p>" + declared + "</p>",
            "<h4>Состав</h4><p>рис длиннозерный шлифованный</p>" +
            "<h3>Отзывы покупателей</h3><p>Покупателям нравится " + declared + "</p>"
        ).encode("utf-8")
        with self.assertRaises(ValueError):
            verify_public_page(wrong, item)

    def test_wrong_nutrition_or_composition_does_not_pass(self):
        item = self.items[0]
        original = self.sample_page(item)
        for page in (
            original.replace(b"340", b"350"),
            original.replace(b"8 \xd0\xb3", b"4 \xd0\xb3"),
            original.replace("рис круглозерный шлифованный".encode(),
                             "рис длиннозерный пропаренный".encode())
        ):
            with self.assertRaises(ValueError):
                verify_public_page(page, item)

    def test_wrong_product_and_script_injection_not_evidence(self):
        first, second = self.items[0], self.items[1]
        with self.assertRaises(ValueError):
            verify_public_page(self.sample_page(first), second)
        visible = visible_text(self.sample_page(first))
        self.assertNotIn("secret offer", visible)

    def test_partial_page_failures_are_recorded_without_approving_other_products(self):
        def read_page(item):
            if item["retailer_product_id"] == "54096":
                raise OSError("simulated public website interruption")
            if item["retailer_product_id"] == "56104":
                return self.sample_page(item).replace(b"350", b"999")
            return self.sample_page(item)
        checks = check_pages(self.items, read_page)
        self.assertEqual(3, len(checks))
        passed = [p for p in checks if p["status"].startswith("PUBLIC_PRODUCT_PAGE_")]
        blocked = [p for p in checks if p["status"] == "UNVERIFIED_PUBLIC_PAGE"]
        self.assertEqual(1, len(passed))
        self.assertEqual({"54096", "56104"}, {p["retailer_product_id"] for p in blocked})
        for item in blocked:
            self.assertIsNone(item["source_html_sha256"])
            if item["retailer_product_id"] == "54096":
                self.assertIsNone(item["failed_response_sha256"])
                self.assertIsNone(item["failed_response_byte_count"])
            else:
                self.assertEqual(64, len(item["failed_response_sha256"]))
                self.assertGreater(item["failed_response_byte_count"], 20)
            self.assertFalse(item["physical_package_label_verified"])
            self.assertFalse(item["allergen_trace_label_verified"])
            self.assertFalse(item["address_stock_verified"])

    def test_temporary_generic_html_is_retried_once_and_verified_against_real_title(self):
        item = self.items[0]
        calls = []
        def flaky_reader(_):
            calls.append(1)
            return (b"<html><title>Temporary maintenance</title></html>"
                    if len(calls) == 1 else self.sample_page(item))
        results = check_pages([item], flaky_reader)
        self.assertEqual(2, len(calls))
        self.assertEqual("PUBLIC_PRODUCT_PAGE_NUTRIENTS_AND_COMPOSITION_MATCH_ONLY",
                         results[0]["status"])

    def test_changed_product_identity_and_explicit_access_gate_are_not_retried(self):
        item=self.items[0]
        wrong=self.sample_page(item).replace(item["title"].encode("utf-8"),
            "Совершенно другой товар".encode("utf-8"))
        restricted=b"<html><body>Access Denied: CAPTCHA required</body></html>"
        for raw, expected in (
            (wrong, "PRODUCT_PAGE_IDENTITY_MISMATCH"),
            (restricted, "ACCESS_GATE_NOT_PRODUCT_EVIDENCE")
        ):
            with self.subTest(expected=expected):
                attempts=[]
                result=check_pages([item],lambda _: (attempts.append(1) or raw))[0]
                self.assertEqual(1,len(attempts))
                self.assertEqual("UNVERIFIED_PUBLIC_PAGE",result["status"])
                self.assertEqual(expected,result["response_classification"])
                self.assertIsNone(result["source_html_sha256"])
                self.assertFalse(result["allergen_trace_label_verified"])

    def test_access_rejection_http_is_never_retried_or_approved(self):
        item=self.items[0]
        for status in (401,403,429,404):
            with self.subTest(http_status=status):
                calls=[]
                def rejected(_):
                    calls.append(1)
                    raise HTTPError(item["url"],status,"Access refused",{},None)
                result=check_pages([item],rejected)[0]
                self.assertEqual(1,len(calls))
                self.assertEqual("UNVERIFIED_PUBLIC_PAGE",result["status"])
                self.assertEqual("TRANSPORT_OR_REQUEST_ERROR",
                                 result["response_classification"])
                self.assertFalse(result["allergen_trace_label_verified"])
                self.assertIsNone(result["source_html_sha256"])

    def test_transient_upstream_503_retries_at_most_once(self):
        item=self.items[0]
        calls=[]
        def upstream(_):
            calls.append(1)
            if len(calls)==1:
                raise HTTPError(item["url"],503,"Temporarily unavailable",{},None)
            return self.sample_page(item)
        result=check_pages([item],upstream)[0]
        self.assertEqual(2,len(calls))
        self.assertEqual("PUBLIC_PRODUCT_PAGE_NUTRIENTS_AND_COMPOSITION_MATCH_ONLY",
                         result["status"])

    def test_live_style_html_directory_cli_archives_failure_and_exits_nonzero(self):
        with tempfile.TemporaryDirectory() as dirname:
            directory = Path(dirname)
            output = directory / "evidence.json"
            for item in self.items:
                page = self.sample_page(item)
                if item["retailer_product_id"] == "54096":
                    page = b"<html><h1>Unavailable product listing</h1></html>"
                (directory / (item["retailer_product_id"] + ".html")).write_bytes(page)
            command = [
                sys.executable, "tools/verify_ru_retail_rice.py",
                "--html-dir", str(directory), "--output", str(output)
            ]
            result = subprocess.run(command, capture_output=True, text=True)
            self.assertEqual(1, result.returncode, result.stderr)
            report = json.loads(output.read_text(encoding="utf-8"))
            self.assertEqual(3, report["pages_attempted"])
            self.assertEqual(2, report["pages_verified"])
            self.assertEqual(1, report["pages_failed_or_unverified"])
            failed = [x for x in report["items"]
                      if x["status"] == "UNVERIFIED_PUBLIC_PAGE"]
            self.assertEqual(["54096"], [x["retailer_product_id"] for x in failed])
            self.assertEqual(0, report["actual_package_labels_verified"])
            self.assertEqual("FAIL_NOT_ENOUGH_EVIDENCE", report["release_gate"])



if __name__ == "__main__":
    unittest.main()
