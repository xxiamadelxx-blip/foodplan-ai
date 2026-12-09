import json
from pathlib import Path
import tempfile
import unittest

from m3_live_budget_public_price_export import write_live_offers


class M3LiveBudgetPublicPriceExportTests(unittest.TestCase):
    def _price(self, **changes):
        record = {
            "source": "MAGNIT_OFFICIAL_PUBLIC_PRODUCT_PAGE",
            "checked_at_utc": "2026-12-07T10:00:00+00:00",
            "status": "VERIFIED_PUBLIC_CHAIN_PRICE",
            "source_url": "https://magnit.ru/product/1234567890-ris_800g",
            "ingredient_id": "rice",
            "price_kind": "APPROXIMATE_CHAIN_PUBLIC_PRICE",
            "checkout_price_verified": False,
            "address_required": False,
            "product_url": "https://magnit.ru/product/1234567890-ris_800g",
            "product_title": "Рис длиннозерный 800г",
            "pack_grams": 800,
            "visible_price_kopeks": 5499,
            "allergens_verified": False,
            "source_sha256": "a" * 64,
        }
        record.update(changes)
        return record

    def test_only_verified_mass_based_public_packages_enter_offer_file(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            source = root / "source"
            source.mkdir()
            (source / "rice.json").write_text(
                json.dumps(self._price()), encoding="utf-8"
            )
            (source / "egg.json").write_text(json.dumps(self._price(
                ingredient_id="egg", pack_grams=None, pack_unit="piece",
                product_title="Куриное яйцо C1 10шт",
                product_url="https://magnit.ru/product/1234567890-yaytso",
                source_url="https://magnit.ru/product/1234567890-yaytso",
            )), encoding="utf-8")
            (source / "unknown.json").write_text(json.dumps(self._price(
                status="PAGE_NOT_VERIFIED"
            )), encoding="utf-8")

            summary = write_live_offers(source, root / "offers.tsv", root / "summary.json")
            rows = (root / "offers.tsv").read_text(encoding="utf-8").splitlines()

        self.assertEqual(1, summary["captured_offer_count"])
        self.assertEqual({"purchase_unit_not_in_grams": 1,
                          "not_verified_public_price": 1},
                         summary["excluded_snapshot_count_by_reason"])
        self.assertEqual(2, len(rows))
        self.assertIn("rice\tРис длиннозерный 800г\thttps://magnit.ru/product/1234567890-ris_800g\t800\t5499", rows[1])
        self.assertIn("\t" + "a" * 64, rows[1])

    def test_verified_record_with_a_checkout_claim_is_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            source = root / "source"
            source.mkdir()
            (source / "rice.json").write_text(json.dumps(self._price(
                checkout_price_verified=True
            )), encoding="utf-8")

            with self.assertRaisesRegex(ValueError, "checkout"):
                write_live_offers(source, root / "offers.tsv", root / "summary.json")


if __name__ == "__main__":
    unittest.main()
