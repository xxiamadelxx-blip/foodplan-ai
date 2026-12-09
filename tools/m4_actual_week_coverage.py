#!/usr/bin/env python3
"""Check an ACTUAL FoodPlan 7-day shopping export against publicly observed prices.

Never claim a complete basket when the live source only verifies a subset.
All times, prices and product IDs must be sourced from auditable JSON evidence.
The only user-relevant outcome is an indicative cost, or UNKNOWN if incomplete.
"""
import argparse
from datetime import datetime, timezone
import json
from math import ceil
from pathlib import Path
import re

MAX_AGE_S = 7 * 24 * 60 * 60
CANONICAL_PRODUCT = re.compile(r"^https://magnit\.ru/product/[A-Za-z0-9_-]+/?$")
VALID_INGREDIENT = re.compile(r"^[a-z_]+$")

USDA_SR28_BANANA_SOURCE = (
    "https://www.ars.usda.gov/ARSUserFiles/80400525/Data/SR/SR28/asc/FOOD_DES.txt"
)
RUSSIAN_EGG_C1_SOURCE = (
    "https://protect.gost.ru/gost/details/3c98cc15-bf95-4baf-8e88-448176e80e03"
)
RUSSIAN_EGG_C1_MASS_SOURCE = (
    "https://www.yakcsm.ru/info/news/vybiraem-kurinye-yaytsa-k-paskhe/?special_version=Y"
)
RUSSIAN_EGG_MORPHOMETRY_SOURCE = (
    "https://elib.timacad.ru/dl/full/17-2012-6.pdf/download/17-2012-6.pdf"
)
REFINED_SUNFLOWER_SPEC_SOURCE = (
    "https://www.goalglobal.org/wp-content/uploads/2023/06/SUNFLOWER-OIL.pdf"
)
NIST_WATER_DENSITY_SOURCE = (
    "https://nvlpubs.nist.gov/nistpubs/ir/2013/NIST.IR.7383e2013.pdf"
)


def read_week(data):
    if (not isinstance(data, dict) or data.get("schema_version") != 1 or
        data.get("provenance") != "PRODUCTION_SEVEN_DAY_PLANNER_SHOPPING_AGGREGATION" or
        data.get("days") != 7 or data.get("meals") != 21):
        raise ValueError("NOT_A_REAL_7_DAY_PLANNER_EXPORT")
    rows = data.get("ingredients")
    if (not isinstance(rows, list) or not rows or
        data.get("ingredient_count") != len(rows)):
        raise ValueError("INCORRECT_WEEK_INGREDIENT_COUNT")
    used = set()
    for row in rows:
        if not isinstance(row, dict):
            raise ValueError("CORRUPT_SHOPPING_ROW")
        ingredient = row.get("ingredient_id")
        if (not isinstance(ingredient, str) or not VALID_INGREDIENT.fullmatch(ingredient) or
            ingredient in used or type(row.get("required_grams")) is not int or
            row["required_grams"] <= 0 or
            type(row.get("pantry_used_grams")) is not int or
            row["pantry_used_grams"] < 0):
            raise ValueError("UNSAFE_SHOPPING_ROW")
        used.add(ingredient)
    return rows


def valid_quote(ingredient_id, row, now):
    if not isinstance(row, dict):
        return None
    if (row.get("status") != "VERIFIED_PUBLIC_CHAIN_PRICE" or
        row.get("ingredient_id") != ingredient_id or
        row.get("price_kind") != "APPROXIMATE_CHAIN_PUBLIC_PRICE" or
        row.get("checkout_price_verified") is not False or
        row.get("address_required") is not False or
        not isinstance(row.get("source_sha256"), str) or
        not re.fullmatch("[0-9a-f]{64}", row["source_sha256"]) or
        not isinstance(row.get("product_url"), str) or
        not CANONICAL_PRODUCT.fullmatch(row["product_url"])):
        return None
    grams = row.get("pack_grams")
    price = row.get("visible_price_kopeks")
    if type(price) is not int or not 1 <= price <= 10000000:
        return None
    if grams is not None:
        # Exactly one physical pack basis. Never also assign count/volume.
        if (type(grams) is not int or not 1 <= grams <= 50000 or
            "pack_unit" in row or "pack_quantity" in row):
            return None
        pack = {"grams": grams}
    else:
        unit, quantity = row.get("pack_unit"), row.get("pack_quantity")
        published_pack_bases = {
            ("egg", "piece"): 10,
            ("oil", "ml"): 900,
            ("banana", "unpeeled_g"): 1000,
            ("chickpeas", "net_with_liquid_g"): 400,
        }
        if (published_pack_bases.get((ingredient_id, unit)) != quantity or
            type(quantity) is not int or
            row.get("purchase_count_from_grams_proven") is not False):
            return None
        # This quote confirms the package's price, not the conversion of
        # the production planner's raw edible grams to pieces or millilitres.
        pack = {"unit": unit, "quantity": quantity}
    try:
        checked = datetime.fromisoformat(row["checked_at_utc"])
    except (ValueError, KeyError, TypeError):
        return None
    if checked.tzinfo is None or not 0 <= (now - checked).total_seconds() <= MAX_AGE_S:
        return None
    return dict(pack, kopeks=price,
                url=row["product_url"], observed_at_utc=row["checked_at_utc"])


def modeled_purchase_conversion(ingredient_id, required_grams, pack, price_kopeks):
    """Return explicit population-level estimates, never verified SKU yield."""
    physical_pack = {"unit": pack.get("unit"), "quantity": pack.get("quantity")}
    if (ingredient_id == "banana" and
        physical_pack == {"unit": "unpeeled_g", "quantity": 1000}):
        # SR28 row 09040 records 36% skin/refuse for raw bananas, i.e. a 64%
        # edible fraction. The source is an average, not the measured fruit lot.
        retail_grams = ceil(required_grams / 0.64)
        cost = ceil(price_kopeks * retail_grams / 1000)
        return {
            "model_id": "USDA_SR28_BANANA_36_PERCENT_PEEL",
            "approximate_retail_grams": retail_grams,
            "minimum_packages": None,
            "maximum_packages": None,
            "minimum_cost_kopeks": cost,
            "maximum_cost_kopeks": cost,
            "basis": "Weight-priced produce at the observed price per 1kg; USDA SR28 gives a 36% average skin/refuse share.",
            "limitation": "A standardized population average, not the edible yield of the specific fruit or lot.",
            "source_urls": [USDA_SR28_BANANA_SOURCE],
        }

    if (ingredient_id == "egg" and
        physical_pack == {"unit": "piece", "quantity": 10}):
        # GOST 31654-2012 C1 shell-on mass is 55..64.9g. The Russian study
        # measured mean shell shares 11.4% (56..60g) and 11.5% (61..65g).
        # These are scenario means, not guaranteed per-egg edible weights.
        min_edible_per_egg = 55 * (1 - 0.115)
        max_edible_per_egg = 64.9 * (1 - 0.114)
        minimum_packages = ceil(required_grams / (max_edible_per_egg * 10))
        maximum_packages = ceil(required_grams / (min_edible_per_egg * 10))
        return {
            "model_id": "GOST_C1_AND_RUSSIAN_EGG_MORPHOMETRY_RANGE",
            "approximate_retail_grams": None,
            "minimum_packages": minimum_packages,
            "maximum_packages": maximum_packages,
            "minimum_cost_kopeks": minimum_packages * price_kopeks,
            "maximum_cost_kopeks": maximum_packages * price_kopeks,
            "basis": "C1 gross-mass range plus measured mean shell fractions in Russian egg samples overlapping the C1 size band.",
            "limitation": "The research reports class averages, not the edible yield of this carton or production lot.",
            "source_urls": [RUSSIAN_EGG_C1_MASS_SOURCE, RUSSIAN_EGG_C1_SOURCE,
                            RUSSIAN_EGG_MORPHOMETRY_SOURCE],
        }

    if (ingredient_id == "oil" and
        physical_pack == {"unit": "ml", "quantity": 900}):
        # WFP gives specific gravity at 20C; multiply by the NIST air-saturated
        # water density (0.99820426 g/mL) to get an approximate oil mass.
        # This is still not a measurement of the retailer SKU.
        min_bottle_grams = 900 * 0.918 * 0.99820426
        max_bottle_grams = 900 * 0.923 * 0.99820426
        minimum_packages = ceil(required_grams / max_bottle_grams)
        maximum_packages = ceil(required_grams / min_bottle_grams)
        return {
            "model_id": "WFP_REFINED_SUNFLOWER_DENSITY_RANGE",
            "approximate_retail_grams": None,
            "minimum_packages": minimum_packages,
            "maximum_packages": maximum_packages,
            "minimum_cost_kopeks": minimum_packages * price_kopeks,
            "maximum_cost_kopeks": maximum_packages * price_kopeks,
            "basis": "900ml bottle converted with refined edible sunflower-oil relative density 0.918..0.923 and NIST water density at 20C.",
            "limitation": "The density of the retailer's specific brand/bottle was not measured.",
            "source_urls": [REFINED_SUNFLOWER_SPEC_SOURCE,
                            NIST_WATER_DENSITY_SOURCE],
        }
    return None


def week_price_coverage(week_json, observed_json, budget_rub, now=None):
    if type(budget_rub) is not int or not 100 <= budget_rub <= 100000:
        raise ValueError("INVALID_WEEKLY_BUDGET")
    now = now or datetime.now(timezone.utc)
    shopping = read_week(week_json)
    results = []
    for need in shopping:
        key = need["ingredient_id"]
        match = valid_quote(key, observed_json.get(key), now)
        if match is None:
            results.append({
                "ingredient_id": key,
                "required_grams": need["required_grams"],
                "status": "PRICE_UNKNOWN",
                "estimated_cost_kopeks": None,
                "modeled_conversion": None,
            })
            continue
        if "grams" not in match:
            # Confirmed retailer pack, UNKNOWN required number of those packs.
            # Keep the exact fields UNKNOWN; a separate sourced model is only
            # displayed as an advisory estimate and never adds to exact cost.
            modeled = modeled_purchase_conversion(
                key, need["required_grams"], match, match["kopeks"])
            results.append({
                "ingredient_id": key,
                "required_grams": need["required_grams"],
                "status": "PURCHASE_UNIT_CONVERSION_UNKNOWN",
                "retailer_pack_unit": match["unit"],
                "retailer_pack_quantity": match["quantity"],
                "price_per_package_kopeks": match["kopeks"],
                "product_url": match["url"],
                "observed_at_utc": match["observed_at_utc"],
                "packages": None,
                "estimated_cost_kopeks": None,
                "modeled_conversion": modeled,
            })
            continue
        packs = (need["required_grams"] + match["grams"] - 1) // match["grams"]
        results.append({
            "ingredient_id": key, "required_grams": need["required_grams"],
            "status": "PUBLIC_CHAIN_PRICE_OBSERVED",
            "package_grams": match["grams"], "packages": packs,
            "price_per_package_kopeks": match["kopeks"],
            "estimated_cost_kopeks": packs * match["kopeks"],
            "product_url": match["url"],
            "observed_at_utc": match["observed_at_utc"]
        })
    missing = [r["ingredient_id"] for r in results
               if r["status"] != "PUBLIC_CHAIN_PRICE_OBSERVED"]
    unit_unknown = [r["ingredient_id"] for r in results
                    if r["status"] == "PURCHASE_UNIT_CONVERSION_UNKNOWN"]
    known_total = sum(r["estimated_cost_kopeks"] or 0 for r in results)
    modeled_rows = [r["modeled_conversion"] for r in results
                    if r.get("modeled_conversion") is not None]
    modeled_min = known_total + sum(x["minimum_cost_kopeks"] for x in modeled_rows)
    modeled_max = known_total + sum(x["maximum_cost_kopeks"] for x in modeled_rows)
    modeled_week_has_all_costs = all(
        row["estimated_cost_kopeks"] is not None or
        (row.get("modeled_conversion") is not None and
         row["modeled_conversion"].get("minimum_cost_kopeks") is not None and
         row["modeled_conversion"].get("maximum_cost_kopeks") is not None)
        for row in results
    )
    modeled_week_range = (
        {"minimum": modeled_min, "maximum": modeled_max}
        if modeled_rows and modeled_week_has_all_costs else None
    )
    complete = len(missing) == 0
    return {
        "origin": "ACTUAL_7_DAY_PLANNER_WITH_INDEPENDENT_PUBLIC_PRICES",
        "days": 7, "meals": week_json["meals"],
        "needed_ingredient_count": len(results),
        "priced_ingredient_count": len(results) - len(missing),
        "missing_ingredient_ids": missing,
        "unit_conversion_unknown_ids": unit_unknown,
        "observed_pack_price_count": sum(
            r["status"] in {"PUBLIC_CHAIN_PRICE_OBSERVED",
                            "PURCHASE_UNIT_CONVERSION_UNKNOWN"} for r in results),
        "lines": results,
        "known_subtotal_kopeks": known_total,
        "modeled_conversion_count": len(modeled_rows),
        "modeled_partial_cost_range_kopeks": (
            {"minimum": modeled_min, "maximum": modeled_max}
            if modeled_rows else None
        ),
        "modeled_partial_cost_scope": (
            "ADDS_ONLY_SOURCED_MODEL_LINES_TO_EXACT_PRICED_LINES; "
            "EXCLUDES_UNPRICED_ITEMS_AND_IS_NOT_A_WEEK_TOTAL"
        ),
        "modeled_week_cost_range_kopeks": modeled_week_range,
        "modeled_week_cost_scope": (
            "COVERS_EVERY_ITEM_WITH_AN_OBSERVED_PRICE_AND_SOURCED_MODEL; "
            "NOT_CHECKOUT_OR_BUDGET_VERIFIED"
        ),
        "full_week_total_kopeks": known_total if complete else None,
        "full_week_within_budget": known_total <= budget_rub*100 if complete else None,
        "known_subtotal_exceeds_budget": known_total > budget_rub * 100,
        "budget_rub": budget_rub,
        "status": "PASS_FULL_WEEK_PUBLIC_PRICE" if complete else "PARTIAL_FULL_WEEK_PRICE_UNKNOWN",
        "address_required": False,
        "allergy_label_verified": False,
        "price_is_indicative_not_checkout": True
    }


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--shopping", required=True)
    ap.add_argument("--prices-dir", required=True)
    ap.add_argument("--budget-rub", type=int, default=356)
    ap.add_argument("--output", required=True)
    options = ap.parse_args()
    week = json.loads(Path(options.shopping).read_text(encoding="utf-8"))
    prices = {}
    for file in Path(options.prices_dir).glob("*.json"):
        if file.stem not in {
            "rice", "buckwheat", "oats", "millet", "lentils", "flour", "pasta",
            "chicken", "carrot", "cottage_cheese", "cheese", "mushroom",
            "potato", "cucumber", "tomato", "broccoli",
            "cod", "tofu", "yogurt", "salmon", "onion", "garlic", "cabbage",
            "apple", "turkey", "lemon", "pear", "bell_pepper", "zucchini",
            "beef", "milk", "egg", "oil", "banana", "chickpeas"
        }:
            continue
        prices[file.stem] = json.loads(file.read_text(encoding="utf-8"))
    report = week_price_coverage(week, prices, options.budget_rub)
    out = Path(options.output)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n",
                   encoding="utf-8")
    print("Actual FoodPlan week source coverage:",
          f'{report["priced_ingredient_count"]}/{report["needed_ingredient_count"]}',
          "status:", report["status"],
          "known_subtotal_kopeks:", report["known_subtotal_kopeks"],
          "week_total:", report["full_week_total_kopeks"],
          "modeled_week_cost_range_kopeks:",
          report["modeled_week_cost_range_kopeks"],
          "count_or_volume_without_mass_conversion:",
          report["unit_conversion_unknown_ids"])


if __name__ == "__main__":
    main()
