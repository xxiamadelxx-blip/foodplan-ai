#!/usr/bin/env python3
"""Audit a fail-closed M2 screen of the variable-brand Magnit rice article."""
import argparse
import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
DEFAULT_EVIDENCE = ROOT / "docs/qa/evidence/m2-magnit-rice-label-screen-20261207.json"
DEFAULT_RETAIL_CAPTURE = ROOT / (
    "docs/qa/evidence/m4-public-chain-20261207-661cd832/rice.json"
)
EXPECTED_URL = (
    "https://magnit.ru/product/3152910005-ris_dlinnozernyy_2_sort_800g_6"
)
EXPECTED_SOURCE_HASH = (
    "0aa0a4dce0df96af4361802b45ece06ea4ae6a14e2ef84454374e318ba2019ce"
)
EXPECTED_MANUFACTURER_URL = (
    "https://madebytander.com/catalog/krupy-i-sakhar/ris-dlinnozernyy-2-sort/"
)
EXPECTED_EXCLUDED_URL = (
    "https://madebytander.com/catalog/krupy-i-sakhar/"
    "magnit-ris-shlifovannyy-dlinnozernyy-1-sort-800g/"
)


def audit(evidence, retail_capture):
    errors = []
    item = evidence.get("retailer_item", {})
    retail = retail_capture
    labels = evidence.get("label_evidence", {})
    manufacturer = evidence.get("manufacturer_candidate", {})
    excluded = evidence.get("excluded_comparator", {})

    if evidence.get("schema_version") != 1:
        errors.append("SCHEMA_VERSION_MISMATCH")
    if evidence.get("ingredient_id") != "rice" or evidence.get("retailer") != "Magnit":
        errors.append("CANDIDATE_IDENTITY_MISMATCH")
    if (
        item.get("product_url") != EXPECTED_URL
        or item.get("article") != "3152910005"
        or item.get("displayed_title") != "Рис длиннозерный 800г"
        or item.get("pack_grams") != 800
    ):
        errors.append("RETAILER_ITEM_FIELDS_MISMATCH")
    if item.get("brand_scope") != "Различные бренды":
        errors.append("VARIABLE_BRAND_SCOPE_NOT_RECORDED")
    if (
        retail.get("product_url") != EXPECTED_URL
        or retail.get("source") != "MAGNIT_OFFICIAL_PUBLIC_PRODUCT_PAGE"
        or retail.get("pack_grams") != 800
        or retail.get("allergens_verified") is not False
        or item.get("captured_price_evidence_sha256") != EXPECTED_SOURCE_HASH
        or retail.get("source_sha256") != EXPECTED_SOURCE_HASH
    ):
        errors.append("PINNED_RETAIL_PRICE_CAPTURE_MISMATCH")

    if (
        manufacturer.get("product_url") != EXPECTED_MANUFACTURER_URL
        or manufacturer.get("retrieval_outcome") != "HTTP_404"
        or manufacturer.get("decision") != "NOT_CURRENT_PRODUCT_EVIDENCE"
    ):
        errors.append("MANUFACTURER_CANDIDATE_NOT_FAIL_CLOSED")
    if (
        excluded.get("product_url") != EXPECTED_EXCLUDED_URL
        or excluded.get("decision") != "DIFFERENT_GRADE_NOT_SUBSTITUTABLE"
    ):
        errors.append("NONMATCHING_COMPARATOR_NOT_EXCLUDED")

    for key in ("gtin", "package_back_label_image_url", "package_back_label_sha256",
                "composition_text", "possible_trace_text"):
        if labels.get(key) is not None:
            errors.append("UNVERIFIED_LABEL_FIELD_POPULATED:" + key)
    if labels.get("composition_and_traces_inspected") is not False:
        errors.append("PACKAGE_LABEL_INSPECTION_PROMOTED")
    if labels.get("trace_allergen_disclosure_verified") is not False:
        errors.append("TRACE_DISCLOSURE_PROMOTED")
    if labels.get("allergen_clearance") != "UNKNOWN":
        errors.append("ALLERGEN_CLEARANCE_PROMOTED")
    if evidence.get("decision") != "BLOCKED_EXACT_SKU_BACK_LABEL_UNAVAILABLE":
        errors.append("BLOCKED_DECISION_CHANGED_WITHOUT_EVIDENCE")
    scope = evidence.get("scope_limit", "")
    if "price evidence only" not in scope or "do not" not in scope:
        errors.append("SCOPE_LIMIT_MISSING")

    return {
        "status": (
            "BLOCKED_EXACT_SKU_BACK_LABEL_UNAVAILABLE"
            if not errors else "FAIL"
        ),
        "retailer_article": item.get("article"),
        "retailer_pack_grams": item.get("pack_grams"),
        "manufacturer_brand_scope": item.get("brand_scope"),
        "gtin": labels.get("gtin"),
        "package_label_verified": labels.get("composition_and_traces_inspected"),
        "trace_allergen_disclosure_verified": labels.get(
            "trace_allergen_disclosure_verified"
        ),
        "allergen_clearance": labels.get("allergen_clearance"),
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
        raise SystemExit(f"Unable to read rice label-screen evidence: {error}") from error
    result = audit(evidence, retail)
    print(json.dumps(result, indent=2, ensure_ascii=False, sort_keys=True))
    if result["status"] == "FAIL":
        raise SystemExit(1)


if __name__ == "__main__":
    main()
