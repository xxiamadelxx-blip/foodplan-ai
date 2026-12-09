import unittest

from m3_live_budget_pilot_audit import AuditError, audit


class M3LiveBudgetPilotAuditTests(unittest.TestCase):
    def setUp(self):
        self.source = {
            "schema_version": 1,
            "origin": "MAGNIT_OFFICIAL_PUBLIC_PRODUCT_PAGE",
            "captured_offer_count": 1,
            "offers": [{
                "ingredient_id": "rice",
                "product_title": "Рис длиннозерный 800г",
                "product_url": "https://magnit.ru/product/1234567890-ris_800g",
                "pack_grams": 800,
                "price_kopeks": 5499,
                "observed_at_epoch_ms": 1000,
                "source_sha256": "a" * 64,
            }],
            "checkout_prices_verified": False,
            "allergen_labels_verified": False,
        }
        self.result = {
            "schema_version": 1,
            "origin": "PRODUCTION_M3_WEEK_AND_MAGNIT_PUBLIC_PAGES",
            "evaluated_at_epoch_ms": 5000,
            "days": 7,
            "meals": 21,
            "planned_ingredient_count": 1,
            "captured_public_offer_count": 1,
            "budget_kopeks": 35600,
            "spent_kopeks": 5499,
            "limited_basket_status": "PARTIAL_AFFORDABLE_FOOD",
            "prices_are_checkout_verified": False,
            "allergen_labels_verified": False,
            "dietary_adequacy_verified": False,
            "full_week_total_kopeks": None,
            "full_week_within_budget": None,
            "planned_needs": [{"ingredient_id": "rice", "grams": 1200}],
            "selected_products": [{
                "ingredient_id": "rice",
                "product_title": "Рис длиннозерный 800г",
                "product_url": "https://magnit.ru/product/1234567890-ris_800g",
                "source_sha256": "a" * 64,
                "package_grams": 800,
                "packages": 1,
                "unit_price_kopeks": 5499,
                "line_cost_kopeks": 5499,
                "price_origin": "OBSERVED_LISTING",
            }],
            "uncovered_weekly_needs": [{
                "ingredient_id": "rice",
                "required_grams": 1200,
                "covered_grams": 800,
                "uncovered_grams": 400,
                "reason": "NOT_IN_PARTIAL_BASKET",
            }],
            "warnings": ["Это доступные продукты, а не полноценный рацион."],
        }

    def test_checks_real_source_link_budget_and_weekly_need_arithmetic(self):
        report = audit(self.result, {"rice": 1200}, self.source)

        self.assertEqual("PASS_PARTIAL_PRICE_BUDGET_AUDIT", report["status"])
        self.assertEqual(800, self.result["selected_products"][0]["package_grams"])
        self.assertEqual(400, self.result["uncovered_weekly_needs"][0]["uncovered_grams"])
        self.assertIsNone(report["full_week_total_kopeks"])
        self.assertFalse(report["dietary_adequacy_verified"])

    def test_rejects_budget_overrun(self):
        self.result["spent_kopeks"] = 35601

        with self.assertRaisesRegex(AuditError, "exceeds the budget"):
            audit(self.result, {"rice": 1200}, self.source)

    def test_rejects_selected_sku_without_exact_page_digest(self):
        self.result["selected_products"][0]["source_sha256"] = "b" * 64

        with self.assertRaisesRegex(AuditError, "no exact captured page evidence"):
            audit(self.result, {"rice": 1200}, self.source)

    def test_rejects_complete_week_claim_from_a_partial_basket(self):
        self.result["full_week_within_budget"] = True

        with self.assertRaisesRegex(AuditError, "full-week quote"):
            audit(self.result, {"rice": 1200}, self.source)


if __name__ == "__main__":
    unittest.main()
