#!/usr/bin/env python3
"""Export only pinned, observed Magnit package prices for the M3 live pilot."""

from __future__ import annotations

import argparse
import csv
from datetime import datetime
import json
from pathlib import Path
import re
from urllib.parse import urlparse


SHA256_RE = re.compile(r"^[a-f0-9]{64}$")
PRODUCT_PATH_RE = re.compile(r"^/product/[A-Za-z0-9_-]+/?$")
HEADER = (
    "ingredient_id",
    "product_title",
    "product_url",
    "pack_grams",
    "price_kopeks",
    "observed_at_epoch_ms",
    "source_sha256",
)


def epoch_millis(raw: str) -> int:
    value = datetime.fromisoformat(raw.replace("Z", "+00:00"))
    if value.tzinfo is None:
        raise ValueError("observation timestamp must include a timezone")
    return round(value.timestamp() * 1000)


def extract_verified_offers(source_dir: Path) -> tuple[list[dict], dict[str, int]]:
    offers: list[dict] = []
    excluded: dict[str, int] = {}

    def skip(reason: str) -> None:
        excluded[reason] = excluded.get(reason, 0) + 1

    for path in sorted(source_dir.glob("*.json")):
        record = json.loads(path.read_text(encoding="utf-8"))
        if record.get("status") != "VERIFIED_PUBLIC_CHAIN_PRICE":
            skip("not_verified_public_price")
            continue
        if record.get("source") != "MAGNIT_OFFICIAL_PUBLIC_PRODUCT_PAGE":
            raise ValueError(f"{path.name}: verified price has an unexpected source")
        if record.get("checkout_price_verified") is not False:
            raise ValueError(f"{path.name}: public page must not be represented as checkout")
        if record.get("address_required") is not False:
            raise ValueError(f"{path.name}: expected a chain-wide price without an address")
        if record.get("price_kind") != "APPROXIMATE_CHAIN_PUBLIC_PRICE":
            raise ValueError(f"{path.name}: unexpected public price type")

        ingredient = record.get("ingredient_id")
        title = record.get("product_title")
        product_url = record.get("product_url")
        source_url = record.get("source_url")
        if not all(isinstance(value, str) and value.strip()
                   for value in (ingredient, title, product_url, source_url)):
            raise ValueError(f"{path.name}: missing ingredient or exact product identity")
        parsed = urlparse(product_url)
        if parsed.scheme != "https" or parsed.netloc != "magnit.ru" or not PRODUCT_PATH_RE.fullmatch(parsed.path):
            raise ValueError(f"{path.name}: non-canonical Magnit product URL")
        if source_url != product_url:
            raise ValueError(f"{path.name}: source URL differs from the product URL")
        if any(any(ord(char) < 32 or ord(char) == 127 for char in value)
               for value in (ingredient, title, product_url)):
            raise ValueError(f"{path.name}: tab/newline control character in TSV fields")

        pack_grams = record.get("pack_grams")
        if pack_grams is None:
            skip("purchase_unit_not_in_grams")
            continue
        if not isinstance(pack_grams, int) or not 1 <= pack_grams <= 50_000:
            raise ValueError(f"{path.name}: invalid package mass")
        price = record.get("visible_price_kopeks")
        if not isinstance(price, int) or not 1 <= price <= 10_000_000:
            raise ValueError(f"{path.name}: invalid package price")
        digest = record.get("source_sha256")
        if not isinstance(digest, str) or not SHA256_RE.fullmatch(digest):
            raise ValueError(f"{path.name}: missing pinned source response digest")
        observed_at = record.get("checked_at_utc")
        if not isinstance(observed_at, str):
            raise ValueError(f"{path.name}: missing observation timestamp")

        offers.append({
            "ingredient_id": ingredient,
            "product_title": title,
            "product_url": product_url,
            "pack_grams": pack_grams,
            "price_kopeks": price,
            "observed_at_epoch_ms": epoch_millis(observed_at),
            "checked_at_utc": observed_at,
            "source_sha256": digest,
        })
    return offers, excluded


def write_live_offers(source_dir: Path, offers_path: Path, summary_path: Path) -> dict:
    offers, excluded = extract_verified_offers(source_dir)
    offers_path.parent.mkdir(parents=True, exist_ok=True)
    with offers_path.open("w", encoding="utf-8", newline="") as stream:
        writer = csv.writer(stream, delimiter="\t", lineterminator="\n")
        writer.writerow(HEADER)
        for offer in offers:
            writer.writerow([offer[field] for field in HEADER])

    summary = {
        "schema_version": 1,
        "origin": "MAGNIT_OFFICIAL_PUBLIC_PRODUCT_PAGE",
        "captured_offer_count": len(offers),
        "excluded_snapshot_count_by_reason": excluded,
        "checkout_prices_verified": False,
        "allergen_labels_verified": False,
        "offers": offers,
    }
    summary_path.parent.mkdir(parents=True, exist_ok=True)
    summary_path.write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n",
                            encoding="utf-8")
    return summary


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--source-dir", type=Path, required=True)
    parser.add_argument("--offers-tsv", type=Path, required=True)
    parser.add_argument("--summary-json", type=Path, required=True)
    args = parser.parse_args()
    summary = write_live_offers(args.source_dir, args.offers_tsv, args.summary_json)
    print(json.dumps({
        "captured_offer_count": summary["captured_offer_count"],
        "excluded_snapshot_count_by_reason": summary["excluded_snapshot_count_by_reason"],
        "checkout_prices_verified": False,
        "allergen_labels_verified": False,
    }, ensure_ascii=False))


if __name__ == "__main__":
    main()
