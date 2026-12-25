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
DEFAULT_OFF_CAPTURE = ROOT / (
    "docs/qa/evidence/m2-magnit-tofu-openfoodfacts-api-20261207.json"
)
EXPECTED_URL = (
    "https://magnit.ru/product/1000237883-"
    "syr_tofu_selskiy_dom_klassicheskiy_4_8_250g"
)
EXPECTED_RETAIL_CAPTURE_SHA256 = (
    "94355de7039b82c629a502ef5b6f9ac4812276123f821725d53d85610738865c"
)
EXPECTED_OFF_CAPTURE_SHA256 = (
    "864a56c497ea05025d05e07b18a0d23bc4183fb4d49e8b37e64c54b326ad6347"
)
EXPECTED_GTIN = "4650190240036"
EXPECTED_LABEL_IMAGE_URL = (
    "https://images.openfoodfacts.org/images/products/465/019/024/0036/"
    "ingredients_ru.3.400.jpg"
)
EXPECTED_LABEL_IMAGE_SHA256 = (
    "0071d9395a1a322f724c00f548776ce24b0a0c02448a0cd643160bc0df7879d0"
)
EXPECTED_LABEL_COMPOSITION = (
    "Соевые бобы, вода питьевая, соль, уплотнитель (кальция хлорид), "
    "уплотнитель ГДЛ (ферментированная глюкоза винограда)."
)
EXPECTED_SECOND_RETAILER_EXTRACT = (
    "Тофу Сельский дом классический, 250 г\n"
    "Штрихкод 4650190240036\n"
    "Производитель ООО «Е.С.»"
)
EXPECTED_SECOND_RETAILER_EXTRACT_SHA256 = (
    "6381d439989ac31f64653aeaa5b1a57ae162388c15d1bbbd6c52181e8ec3dcba"
)
EXPECTED_COMPOSITION = (
    "Соевые бобы, вода питьевая, соль, уплотнитель — кальция хлорид, "
    "регулятор кислотности — ГДЛ. В упаковке допускается рассол"
)


def _is_valid_ean13(value):
    if not isinstance(value, str) or len(value) != 13 or not value.isdigit():
        return False
    weighted_sum = sum(
        int(digit) * (1 if index % 2 == 0 else 3)
        for index, digit in enumerate(value[:12])
    )
    return (10 - weighted_sum % 10) % 10 == int(value[-1])


def audit(evidence, retail_capture, off_capture=None, off_capture_raw=None):
    errors = []
    item = evidence.get("retailer_item", {})
    page = evidence.get("page_capture", {})
    composition = evidence.get("published_composition", {})
    nutrition = evidence.get("nutrition_comparison", {})
    retailer_nutrition = nutrition.get("retailer_card_per_100g", {})
    reference_nutrition = nutrition.get("app_reference_per_100g", {})
    text_extract = page.get("extracted_text", "")
    label = evidence.get("historical_label", {})
    second_retailer = label.get("second_retailer", {})
    if off_capture is None:
        off_capture_raw = DEFAULT_OFF_CAPTURE.read_bytes()
        off_capture = json.loads(off_capture_raw.decode("utf-8"))
    off_product = off_capture.get("product", {})
    if off_capture_raw is None:
        off_capture_raw = json.dumps(
            off_capture, ensure_ascii=False, separators=(",", ":")
        ).encode("utf-8")
    off_capture_sha256 = hashlib.sha256(off_capture_raw).hexdigest()

    if evidence.get("schema_version") != 2:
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
        label.get("source") != "OPEN_FOOD_FACTS_COMMUNITY_PACKAGE_IMAGE"
        or label.get("api_url")
        != "https://world.openfoodfacts.org/api/v2/product/4650190240036.json"
        or label.get("api_capture_file")
        != "docs/qa/evidence/m2-magnit-tofu-openfoodfacts-api-20261207.json"
        or label.get("api_capture_sha256") != EXPECTED_OFF_CAPTURE_SHA256
        or off_capture_sha256 != EXPECTED_OFF_CAPTURE_SHA256
    ):
        errors.append("OPENFOODFACTS_SOURCE_CAPTURE_HASH_MISMATCH")
    if (
        off_capture.get("status") != 1
        or off_capture.get("code") != EXPECTED_GTIN
        or off_product.get("code") != EXPECTED_GTIN
        or off_product.get("product_name_ru") != "Тофу классический"
        or off_product.get("brands") != "Сельский дом"
        or off_product.get("ingredients_text_ru")
        != "Соевые бобы, вода питьевая, соль, уплотнитель (кальция хлорид), "
           "уплотнитель ГДЛ (ферментированная глюкоза винограда)."
        or off_product.get("allergens_tags") != ["en:soybeans"]
        or off_product.get("images", {}).get("ingredients_ru", {}).get("rev")
        != "3"
        or off_product.get("images", {}).get("ingredients_ru", {}).get("imgid")
        != "1"
        or off_product.get("images", {}).get("1", {}).get("uploaded_t")
           != 1622320984
        or off_product.get("last_modified_t") != 1791308228
        or off_product.get("selected_images", {}).get("ingredients", {})
           .get("display", {}).get("ru") != EXPECTED_LABEL_IMAGE_URL
    ):
        errors.append("OPENFOODFACTS_PRODUCT_OR_IMAGE_FIELDS_MISMATCH")
    if (
        label.get("gtin") != EXPECTED_GTIN
        or not _is_valid_ean13(label.get("gtin"))
        or label.get("gtin_match_basis")
        != "HISTORICAL_PHOTOGRAPHED_LABEL_AND_SECOND_RETAILER_LISTING"
        or label.get("label_image_url") != EXPECTED_LABEL_IMAGE_URL
        or label.get("label_image_sha256") != EXPECTED_LABEL_IMAGE_SHA256
        or label.get("visible_label_date") != "2021-05-03"
        or label.get("visible_product_name")
        != "Пищевой соевый продукт «Тофу классический» Сельский Дом"
        or label.get("visible_manufacturer") != "ООО «Едемский сад»"
        or label.get("visible_pack_grams") != 250
        or label.get("visible_composition") != EXPECTED_LABEL_COMPOSITION
        or label.get("label_image_reviewed_by_agent") is not True
        or label.get("visible_nutrition_per_100g") != {
            "kcal": 121.0,
            "protein_g": 14.0,
            "fat_g": 4.8,
            "carbohydrate_g": 5.3,
        }
        or label.get("current_label_validity_established") is not False
    ):
        errors.append("HISTORICAL_LABEL_IDENTITY_OR_SCOPE_MISMATCH")
    second_extract = second_retailer.get("retained_extract", "")
    if (
        second_retailer.get("url")
        != "https://vodovoz.ru/catalog/myagkiy/94933/"
        or second_retailer.get("listed_barcode") != EXPECTED_GTIN
        or second_retailer.get("pack_grams") != 250
        or second_retailer.get("seller_page_says_packaging_may_change") is not True
        or second_extract != EXPECTED_SECOND_RETAILER_EXTRACT
        or hashlib.sha256(second_extract.encode("utf-8")).hexdigest()
        != EXPECTED_SECOND_RETAILER_EXTRACT_SHA256
        or second_retailer.get("extract_sha_scope")
        != "SHA-256 of the retained seller-page text excerpt, not source HTML"
    ):
        errors.append("SECOND_RETAILER_GTIN_MISMATCH")
    if (
        label.get("precautionary_trace_statement_visible") is not False
        or label.get("trace_status") != "UNKNOWN"
        or label.get("physical_package_inspected") is not False
        or label.get("current_label_validity_established") is not False
    ):
        errors.append("CURRENT_LABEL_VALIDITY_PROMOTED")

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
        "HISTORICAL_PACKAGE_LABEL_MATCH_CORROBORATED_CURRENT_TRACES_UNKNOWN"
    ):
        errors.append("LABEL_EVIDENCE_DECISION_CHANGED_WITHOUT_NEW_EVIDENCE")
    if evidence.get("overall_m2_acceptance") != "OPEN_NOT_EVALUATED_BY_THIS_SCREEN":
        errors.append("OVERALL_M2_ACCEPTANCE_PROMOTED")
    scope = evidence.get("scope_limit", "").lower()
    if (
        "not an allergy clearance" not in scope
        or "not established" not in scope
        or "historical" not in scope
        or "current package" not in scope
    ):
        errors.append("SCOPE_LIMIT_MISSING")

    return {
        "status": (
            "HISTORICAL_PACKAGE_LABEL_MATCH_CORROBORATED_CURRENT_TRACES_UNKNOWN"
            if not errors else "FAIL"
        ),
        "retailer_article": item.get("article"),
        "manufacturer": item.get("manufacturer"),
        "pack_grams": item.get("pack_grams"),
        "soy_named_in_ingredients": composition.get(
            "soy_is_named_as_an_ingredient"
        ),
        "gtin": label.get("gtin"),
        "gtin_status": label.get("gtin_match_basis"),
        "label_date": label.get("visible_label_date"),
        "historical_package_image_reviewed": label.get(
            "label_image_reviewed_by_agent"
        ),
        "precautionary_trace_statement_visible_on_historical_label": label.get(
            "precautionary_trace_statement_visible"
        ),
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
    parser.add_argument("--openfoodfacts-capture", type=Path, default=DEFAULT_OFF_CAPTURE)
    args = parser.parse_args()
    try:
        evidence = json.loads(args.evidence.read_text(encoding="utf-8"))
        retail = json.loads(args.retail_capture.read_text(encoding="utf-8"))
        off_capture_raw = args.openfoodfacts_capture.read_bytes()
        off_capture = json.loads(off_capture_raw.decode("utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        raise SystemExit(f"Unable to read tofu SKU source-screen evidence: {error}") from error
    result = audit(evidence, retail, off_capture, off_capture_raw)
    print(json.dumps(result, indent=2, ensure_ascii=False, sort_keys=True))
    if result["status"] == "FAIL":
        raise SystemExit(1)


if __name__ == "__main__":
    main()
