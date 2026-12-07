#!/usr/bin/env python3
"""Audit the exact-SKU tofu source screen without promoting unknown label fields."""
import argparse
import hashlib
import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
DEFAULT_EVIDENCE = ROOT / (
    "docs/qa/evidence/m2-magnit-tofu-sku-label-screen-20261207.json"
)
DEFAULT_RETAIL_CAPTURE = ROOT / (
    "docs/qa/evidence/m4-live-86aa8a4/m4-live-chain-price/tofu.json"
)
EXPECTED_URL = (
    "https://magnit.ru/product/1000237883-"
    "syr_tofu_selskiy_dom_klassicheskiy_4_8_250g"
)
EXPECTED_RETAIL_CAPTURE_SHA256 = (
    "94355de7039b82c629a502ef5b6f9ac4812276123f821725d53d85610738865c"
)
EXPECTED_COMPOSITION = (
    "Соевые бобы, вода питьевая, соль, уплотнитель — кальция хлорид, "
    "регулятор кислотности — ГДЛ. В упаковке допускается рассол"
)


def audit(evidence, retail_capture):
    errors = []
    item = evidence.get("retailer_item", {})
    page = evidence.get("page_capture", {})
    composition = evidence.get("published_composition", {})
    nutrition = evidence.get("nutrition_comparison", {})
    retailer_nutrition = nutrition.get("retailer_card_per_100g", {})
    reference_nutrition = nutrition.get("app_reference_per_100g", {})
    text_extract = page.get("extracted_text", "")

    if evidence.get("schema_version") != 1:
        errors.append("SCHEMA_VERSION_MISMATCH")
    if evidence.get("ingredient_id") != "tofu" or evidence.get("retailer") != "Magnit":
        errors.append("CANDIDATE_IDENTITY_MISMATCH")
    if (
        item.get("product_url") != EXPECTED_URL
        or item.get("article") != "1000237883"
        or item.get("displayed_title")
        != "Продукт пищевой соевый Тофу классический Сельский дом 4.8% 250г"
        or item.get("pack_grams") != 250
        or item.get("brand") != "Сельский Дом"
        or item.get("manufacturer") != "Едемский Сад"
    ):
        errors.append("RETAILER_ITEM_FIELDS_MISMATCH")
    if (
        page.get("retrieval_method") != "EXA_RENDERED_PUBLIC_PAGE_TEXT_EXTRACT"
        or page.get("url") != EXPECTED_URL
        or page.get("html_sha256") is not None
        or page.get("extract_sha_scope")
        != "SHA-256 of the retained exact fact excerpt below, not of original response HTML"
        or hashlib.sha256(text_extract.encode("utf-8")).hexdigest()
        != page.get("extract_sha256")
    ):
        errors.append("RENDERED_EXTRACT_DIGEST_OR_SCOPE_MISMATCH")
    for phrase in (
        "Артикул 1000237883",
        "Производитель Едемский Сад",
        "Вес, кг 0.25",
        EXPECTED_COMPOSITION,
    ):
        if phrase not in text_extract:
            errors.append("RETAILER_PAGE_EXTRACT_MISSING:" + phrase[:35])
    if (
        retail_capture.get("product_url") != EXPECTED_URL
        or retail_capture.get("source") != "MAGNIT_OFFICIAL_PUBLIC_PRODUCT_PAGE"
        or retail_capture.get("pack_grams") != 250
        or retail_capture.get("allergens_verified") is not False
        or retail_capture.get("source_sha256") != EXPECTED_RETAIL_CAPTURE_SHA256
        or item.get("captured_price_evidence_sha256")
        != EXPECTED_RETAIL_CAPTURE_SHA256
    ):
        errors.append("PINNED_RETAIL_CAPTURE_MISMATCH")

    if (
        composition.get("exact_retailer_article_fields_present") is not True
        or composition.get("composition_text") != EXPECTED_COMPOSITION
        or composition.get("soy_is_named_as_an_ingredient") is not True
    ):
        errors.append("PUBLISHED_COMPOSITION_NOT_PINNED")
    for key in (
        "precautionary_trace_text",
        "gtin",
        "package_back_label_image_url",
    ):
        if composition.get(key) is not None:
            errors.append("UNVERIFIED_LABEL_FIELD_POPULATED:" + key)
    if composition.get("trace_disclosure_published") is not False:
        errors.append("TRACE_DISCLOSURE_PROMOTED")
    if composition.get("physical_package_label_inspected") is not False:
        errors.append("PHYSICAL_LABEL_INSPECTION_PROMOTED")
    if evidence.get("allergen_clearance") != "UNKNOWN":
        errors.append("ALLERGEN_CLEARANCE_PROMOTED")

    if (
        nutrition.get("app_reference_fdc_id") != 172448
        or retailer_nutrition != {
            "kcal": 121.0,
            "protein_g": 14.0,
            "fat_g": 4.8,
            "carbohydrate_g": 5.3,
        }
        or reference_nutrition != {
            "kcal": 78.0,
            "protein_g": 9.04,
            "fat_g": 4.17,
            "carbohydrate_g": 2.85,
        }
        or nutrition.get("equivalence_status")
        != "NOT_ESTABLISHED_NUTRITION_DIFFERS"
    ):
        errors.append("NUTRIENT_EQUIVALENCE_NOT_FAIL_CLOSED")
    if evidence.get("decision") != (
        "PARTIAL_RETAILER_COMPOSITION_EVIDENCE_TRACES_UNKNOWN"
    ):
        errors.append("PARTIAL_DECISION_CHANGED_WITHOUT_NEW_EVIDENCE")
    if evidence.get("overall_m2_acceptance") != "OPEN_NOT_EVALUATED_BY_THIS_SCREEN":
        errors.append("OVERALL_M2_ACCEPTANCE_PROMOTED")
    scope = evidence.get("scope_limit", "").lower()
    if "not an allergy clearance" not in scope or "not established" not in scope:
        errors.append("SCOPE_LIMIT_MISSING")

    return {
        "status": (
            "PARTIAL_RETAILER_COMPOSITION_EVIDENCE_TRACES_UNKNOWN"
            if not errors else "FAIL"
        ),
        "retailer_article": item.get("article"),
        "manufacturer": item.get("manufacturer"),
        "pack_grams": item.get("pack_grams"),
        "soy_named_in_ingredients": composition.get(
            "soy_is_named_as_an_ingredient"
        ),
        "gtin": composition.get("gtin"),
        "trace_disclosure_published": composition.get(
            "trace_disclosure_published"
        ),
        "allergen_clearance": evidence.get("allergen_clearance"),
        "nutrition_equivalence": nutrition.get("equivalence_status"),
        "failed_checks": errors,
        "overall_m2_acceptance": "OPEN_NOT_EVALUATED_BY_THIS_SCREEN",
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--evidence", type=Path, default=DEFAULT_EVIDENCE)
    parser.add_argument("--retail-capture", type=Path, default=DEFAULT_RETAIL_CAPTURE)
    args = parser.parse_args()
    try:
        evidence = json.loads(args.evidence.read_text(encoding="utf-8"))
        retail = json.loads(args.retail_capture.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        raise SystemExit(f"Unable to read tofu SKU source-screen evidence: {error}") from error
    result = audit(evidence, retail)
    print(json.dumps(result, indent=2, ensure_ascii=False, sort_keys=True))
    if result["status"] == "FAIL":
        raise SystemExit(1)


if __name__ == "__main__":
    main()
