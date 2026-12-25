#!/usr/bin/env python3
"""Independently recompute raw recipe macros from pinned ingredient sources.

This audit recalculates each authored recipe's raw edible-input kcal/protein/
fat/carbohydrate totals from the queue's ingredient IDs and gram weights plus
the pinned USDA/manufacturer nutrient references. It does not validate recipe
quality, cooked nutrition/yield, retail SKU labels/traces, or M2 overall.
"""
import argparse
import hashlib
import json
import math
import re
from pathlib import Path

from m2_documentary_queue_audit import read_queue


MACROS = (
    ("energy_kcal", "independent_raw_kcal"),
    ("protein_g", "independent_raw_protein_g"),
    ("fat_g", "independent_raw_fat_g"),
    ("carbs_g", "independent_raw_carbs_g"),
)
INGREDIENT_ENTRY = re.compile(
    r"(?P<id>[a-z0-9_]+):(?P<grams>[1-9][0-9]*)g "
    r"\((?P<name>[^;]+); (?P<basis>[^;]+); "
    r"(?P<source>https://[^\s)]+)\)"
)
USDA_PREFIX = "https://fdc.nal.usda.gov/food-details/"
USDA_SOURCE_STATUS = "SOURCE_VALUES_VERIFIED_NOT_RUSSIAN_SKU_OR_ALLERGEN_CLEARANCE"
USDA_RELEASE_ARCHIVES = {
    "Foundation Foods April 2026": (
        "https://fdc.nal.usda.gov/fdc-datasets/"
        "FoodData_Central_foundation_food_csv_2026-04-30.zip"
    ),
    "SR Legacy April 2018": (
        "https://fdc.nal.usda.gov/fdc-datasets/"
        "FoodData_Central_sr_legacy_food_csv_2018-04.zip"
    ),
}
PRODUCER_SOURCE_STATUS = (
    "PRODUCER_NUTRIENT_FACTS_VERIFIED_NOT_RETAIL_SKU_OR_ALLERGEN_CLEARANCE"
)


def _finite_nonnegative(value, description):
    try:
        parsed = float(value)
    except (TypeError, ValueError):
        raise ValueError(f"{description}: NOT_NUMERIC") from None
    if not math.isfinite(parsed) or parsed < 0:
        raise ValueError(f"{description}: NOT_FINITE_NONNEGATIVE")
    return parsed


def load_nutrient_sources(evidence_paths):
    sources = {}
    for path in map(Path, evidence_paths):
        document = json.loads(path.read_text(encoding="utf-8"))
        status = document.get("status")
        if status == USDA_SOURCE_STATUS:
            release = document.get("release")
            if release not in USDA_RELEASE_ARCHIVES:
                raise ValueError(f"{path}: USDA release is not pinned")
            if document.get("archive_url") != USDA_RELEASE_ARCHIVES[release]:
                raise ValueError(f"{path}: USDA source archive URL mismatch")
            if document.get("dataset") != "USDA FoodData Central":
                raise ValueError(f"{path}: unexpected USDA dataset")
            foods = document.get("foods")
            if not isinstance(foods, list) or not foods:
                raise ValueError(f"{path}: USDA evidence has no food records")
            for food in foods:
                ingredient_id = food.get("ingredient_id")
                fdc_id = food.get("fdc_id")
                if not ingredient_id or not isinstance(fdc_id, int):
                    raise ValueError(f"{path}: invalid USDA ingredient identity")
                ingredient_id = food["ingredient_id"]
                fdc_id = food["fdc_id"]
                nutrients = food.get("per_100g", {})
                source_url = f"{USDA_PREFIX}{fdc_id}/nutrients"
                reviewed = food.get("allergen_reviewed")
                _add_source(sources, ingredient_id, nutrients, source_url,
                            reviewed, path)
        elif status == PRODUCER_SOURCE_STATUS:
            ingredient_id = document.get("ingredient_id")
            if not ingredient_id:
                raise ValueError(f"{path}: manufacturer ingredient identity missing")
            _add_source(
                sources, ingredient_id, document.get("nutrition_per_100g", {}),
                document.get("source_url"), document.get("allergen_reviewed"), path
            )
        else:
            raise ValueError(f"{path}: unsupported nutrient evidence status")
    return sources


def _add_source(sources, ingredient_id, nutrients, source_url, allergen_reviewed, path):
    if ingredient_id in sources:
        raise ValueError(f"Duplicate nutrient source for ingredient: {ingredient_id}")
    if not isinstance(nutrients, dict) or allergen_reviewed is not False:
        raise ValueError(f"{path}: malformed nutrient values or allergen overclaim")
    values = {
        macro: _finite_nonnegative(nutrients.get(macro), f"{ingredient_id}.{macro}")
        for macro, _ in MACROS
    }
    if not isinstance(source_url, str) or not source_url.startswith("https://"):
        raise ValueError(f"{ingredient_id}: source URL missing")
    sources[ingredient_id] = {"source_url": source_url, "per_100g": values}


def parse_raw_inputs(value, sources):
    if not value or not value.strip():
        raise ValueError("RAW_INGREDIENT_WEIGHTS_MISSING")
    grams_by_ingredient = {}
    for entry in value.split(" | "):
        match = INGREDIENT_ENTRY.fullmatch(entry.strip())
        if match is None:
            raise ValueError("RAW_INGREDIENT_WEIGHT_ENTRY_INVALID")
        ingredient_id = match.group("id")
        grams = int(match.group("grams"))
        source = sources.get(ingredient_id)
        if source is None:
            raise ValueError(f"NUTRIENT_SOURCE_MISSING:{ingredient_id}")
        if match.group("source") != source["source_url"]:
            raise ValueError(f"NUTRIENT_SOURCE_REFERENCE_MISMATCH:{ingredient_id}")
        grams_by_ingredient[ingredient_id] = (
            grams_by_ingredient.get(ingredient_id, 0) + grams
        )
    if not grams_by_ingredient:
        raise ValueError("RAW_INGREDIENT_WEIGHTS_MISSING")
    return grams_by_ingredient


def independently_recalculate(row, sources):
    grams_by_ingredient = parse_raw_inputs(
        row["raw_ingredient_weights_and_source_references"], sources
    )
    totals = {
        macro: math.fsum(
            grams / 100.0 * sources[ingredient_id]["per_100g"][macro]
            for ingredient_id, grams in grams_by_ingredient.items()
        )
        for macro, _ in MACROS
    }
    issues = []
    comparisons = {}
    for macro, exported_column in MACROS:
        exported = _finite_nonnegative(row.get(exported_column), exported_column)
        expected = totals[macro]
        tolerance = 0.00051 if macro == "energy_kcal" else 0.000001
        delta = exported - expected
        comparisons[macro] = {
            "recalculated": expected,
            "exported": exported,
            "delta": delta,
            "tolerance": tolerance,
        }
        if abs(delta) > tolerance:
            issues.append(f"RAW_{macro.upper()}_RECALCULATION_MISMATCH")

    displayed_kcal = _finite_nonnegative(
        row.get("raw_ingredient_approximate_kcal_not_finished_lab_measurement"),
        "raw_ingredient_approximate_kcal_not_finished_lab_measurement",
    )
    if abs(displayed_kcal - totals["energy_kcal"]) > 0.00051:
        issues.append("DISPLAYED_RAW_KCAL_RECALCULATION_MISMATCH")
    return grams_by_ingredient, comparisons, issues


def audit_queue(queue_path, evidence_paths):
    sources = load_nutrient_sources(evidence_paths)
    rows = read_queue(queue_path)
    records = []
    referenced_ingredients = set()
    for row in rows:
        try:
            ingredients, comparisons, issues = independently_recalculate(row, sources)
            referenced_ingredients.update(ingredients)
        except ValueError as exc:
            ingredients, comparisons = {}, {}
            issues = [str(exc)]
        records.append({
            "recipe_id": row["recipe_id"],
            "status": "PASS" if not issues else "FAIL",
            "ingredient_count": len(ingredients),
            "raw_macro_comparisons": comparisons,
            "issues": issues,
        })
    missing_references = sorted(referenced_ingredients - sources.keys())
    verified = sum(record["status"] == "PASS" for record in records)
    return {
        "status": (
            "PASS_INDEPENDENT_RAW_MACRO_RECALCULATION"
            if verified == len(rows) and not missing_references else "FAIL"
        ),
        "source_sha256": hashlib.sha256(Path(queue_path).read_bytes()).hexdigest(),
        "nutrient_evidence_sha256": {
            Path(path).name: hashlib.sha256(Path(path).read_bytes()).hexdigest()
            for path in evidence_paths
        },
        "authored_recipe_count": len(rows),
        "recipes_recalculated": verified,
        "recipes_with_mismatches_or_missing_values": len(rows) - verified,
        "distinct_recipe_ingredient_count": len(referenced_ingredients),
        "pinned_nutrient_source_count": len(sources),
        "missing_referenced_sources": missing_references,
        "scope_limit": (
            "Recomputes raw edible-input K/P/F/C from pinned per-100g evidence and "
            "exported ingredient weights. It does not certify recipe quality, "
            "cooked nutrition/yield/retention, retail SKU allergens/traces, dietary "
            "adequacy, affordability, or overall M2 acceptance."
        ),
        "records": records,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("documentary_queue", type=Path)
    parser.add_argument("--evidence", type=Path, nargs="+", default=[
        Path("fixtures/m2_fdc_reference_evidence.json"),
        Path("fixtures/m2_sr_legacy_evidence.json"),
        Path("fixtures/m2_russian_tvorog_candidate.json"),
    ])
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    report = audit_queue(args.documentary_queue, args.evidence)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n",
                           encoding="utf-8")
    print(
        "M2 raw macro recalculation:",
        f"{report['recipes_recalculated']}/{report['authored_recipe_count']} PASS;",
        f"{report['distinct_recipe_ingredient_count']} ingredient IDs covered;",
        "cooked nutrition and overall M2 remain OPEN.",
    )
    if report["status"] != "PASS_INDEPENDENT_RAW_MACRO_RECALCULATION":
        raise SystemExit(1)


if __name__ == "__main__":
    main()
