#!/usr/bin/env python3
"""Validate pinned USDA grilled flank-steak yield evidence and its limits."""
import argparse
import hashlib
import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
DEFAULT_EVIDENCE = ROOT / "docs/qa/evidence/m2-grilled-beef-flank-yield-candidate-20261207.json"
DEFAULT_SOURCE = ROOT / "docs/qa/evidence/m2-grilled-beef-flank-yield-20261207/usda-cooking-yields-release1.pdf"
EXPECTED_SOURCE_SHA256 = "5a13eb6a371970f25e4dda4406442adb4377a16e0e64f034aaa118771b4bfc36"
EXPECTED_FACT = (
    'USDA ARS, USDA Table of Cooking Yields for Meat and Poultry (2012), Beef Selected Cuts table, '
    'food group 13/NDB 23654 (PDF p. 31): “Beef, flank, separable lean only, trimmed to 0" fat, '
    'all grades”; method “Broiled or Grilled”; cooking yield 81%; n=20; SD=4.1 percentage points; '
    'range 74–89%; moisture change −24.1%; fat change 0.01%. The table defines cooking yield as '
    '100 × hot cooked sample weight / raw sample weight. The same report states flank steaks were '
    'broiled on electric Farberware Open-Hearth Broilers (model 350A) to 149°F/65°C and weighed '
    'after a short rest.'
)
EXPECTED_FACT_SHA256 = "22a5864877ae8691800b3d8f9bbf32a266cfb14160c7efee9ead36ed90ccfd06"
EXPECTED_MEASUREMENTS = {
    "food_group_code": 13,
    "ndb_number": 23654,
    "yield_description": 'Beef, flank, separable lean only, trimmed to 0" fat, all grades',
    "preparation_method": "Broiled or Grilled",
    "cooking_yield_percent": 81.0,
    "sample_count": 20,
    "standard_deviation_percentage_points": 4.1,
    "minimum_yield_percent": 74.0,
    "maximum_yield_percent": 89.0,
    "moisture_change_percent": -24.1,
    "fat_change_percent": 0.01,
    "yield_denominator": "raw sample weight before cooking",
    "yield_numerator": "hot cooked sample weight after a short rest",
    "study_method_for_flank": "Electric Farberware Open-Hearth Broiler (model 350A), 149°F/65°C internal temperature",
}
REQUIRED_DIFFERENCES = {
    "The specific USDA study broiled flank steaks on an electric open-hearth broiler; FoodPlan uses an electric grill.",
    "The USDA endpoint was 65°C; FoodPlan specifies a minimum of 63°C plus a 3-minute rest.",
    "The USDA row represents all grades; FoodPlan's FDC 168609 reference is choice.",
    "The table excerpt does not give flank sample thickness or sample weight; FoodPlan's raw portion is 190 g.",
}


def audit_evidence(evidence, source_path=DEFAULT_SOURCE):
    errors = []
    source = evidence.get("source", {})
    if source.get("url") != "https://www.ars.usda.gov/ARSUserFiles/80400535/Data/retn/USDA_CookingYields_MeatPoultry.pdf":
        errors.append("SOURCE_URL_MISMATCH")
    if source.get("captured_source_bytes") != 162957 or source.get("captured_source_sha256") != EXPECTED_SOURCE_SHA256:
        errors.append("SOURCE_SNAPSHOT_METADATA_MISMATCH")
    try:
        source_bytes = Path(source_path).read_bytes()
    except OSError:
        source_bytes = b""
        errors.append("PINNED_SOURCE_FILE_MISSING")
    if len(source_bytes) != 162957 or hashlib.sha256(source_bytes).hexdigest() != EXPECTED_SOURCE_SHA256:
        errors.append("PINNED_SOURCE_FILE_HASH_MISMATCH")

    fact = evidence.get("source_fact_snapshot")
    fact_digest = hashlib.sha256(fact.encode("utf-8")).hexdigest() if isinstance(fact, str) else ""
    if fact != EXPECTED_FACT or fact_digest != EXPECTED_FACT_SHA256:
        errors.append("SOURCE_FACT_SNAPSHOT_NOT_PINNED")
    if evidence.get("source_fact_snapshot_sha256") != fact_digest:
        errors.append("SOURCE_FACT_SHA256_MISMATCH")
    if evidence.get("published_measurements") != EXPECTED_MEASUREMENTS:
        errors.append("PUBLISHED_MEASUREMENTS_MISMATCH")

    candidate = evidence.get("foodplan_candidate", {})
    if candidate.get("recipe_id") != "cur_beef_zucchini_rice" or candidate.get("ingredient_id") != "beef":
        errors.append("FOODPLAN_RECIPE_OR_INGREDIENT_MISMATCH")
    if candidate.get("fooddata_central_id") != 168609 or candidate.get("raw_input_grams") != 190:
        errors.append("FOODPLAN_RAW_INPUT_BASIS_MISMATCH")
    if candidate.get("covered_recipe_step_numbers") != [3, 4] or "electric grill" not in candidate.get("authored_method", "").lower():
        errors.append("FOODPLAN_METHOD_OR_STEP_COVERAGE_MISMATCH")
    if candidate.get("nutrition_basis") != "RAW_EDIBLE_INPUT_ESTIMATE":
        errors.append("NUTRITION_BASIS_PROMOTED_WITHOUT_RETENTION")

    review = evidence.get("applicability_review", {})
    if review.get("decision") != "ADMITTED_APPROXIMATE_COMPONENT_ONLY":
        errors.append("COMPONENT_ESTIMATE_DECISION_MISMATCH")
    if review.get("transferred_factor") != 0.81 or review.get("transferred_factor_unit") != "ratio":
        errors.append("NORMALIZED_FACTOR_MISMATCH")
    if review.get("source_numeric_value") != 81.0 or review.get("source_numeric_unit") != "percent":
        errors.append("PUBLISHED_FACTOR_UNIT_MISMATCH")
    expected_grams = candidate.get("raw_input_grams", 0) * review.get("transferred_factor", 0)
    if review.get("estimated_cooked_component_grams") != expected_grams or candidate.get("component_yield_estimate_grams") != expected_grams:
        errors.append("COMPONENT_YIELD_ARITHMETIC_MISMATCH")
    if review.get("cooked_component_state") != "APPROXIMATE_COMPONENT_ESTIMATE":
        errors.append("COMPONENT_ESTIMATE_STATE_MISMATCH")
    if review.get("whole_dish_finished_yield_grams") is not None:
        errors.append("WHOLE_DISH_YIELD_INFERRED_FROM_COMPONENT")
    if review.get("cooked_macronutrients") is not None or review.get("nutrient_retention") is not None:
        errors.append("COOKED_NUTRITION_OR_RETENTION_INFERRED")
    if review.get("retail_sku_equivalence") != "UNKNOWN" or review.get("allergen_label_clearance") != "UNKNOWN":
        errors.append("SKU_OR_ALLERGEN_STATE_PROMOTED")
    if review.get("physical_foodplan_trial") is not False:
        errors.append("UNVERIFIED_PHYSICAL_TRIAL_CLAIMED")
    if not REQUIRED_DIFFERENCES.issubset(set(review.get("known_differences", []))):
        errors.append("APPLICABILITY_LIMITS_INCOMPLETE")

    scope = evidence.get("scope_limit", "")
    if "whole-dish finished yield" not in scope or "overall M2 remains OPEN" not in scope:
        errors.append("WHOLE_DISH_OR_M2_SCOPE_LIMIT_MISSING")

    return {
        "status": "PASS_APPROXIMATE_BEEF_COMPONENT_ONLY" if not errors else "FAIL",
        "source_pdf_bytes": len(source_bytes),
        "source_pdf_sha256": hashlib.sha256(source_bytes).hexdigest() if source_bytes else None,
        "published_ndb_row": 23654 if evidence.get("published_measurements") == EXPECTED_MEASUREMENTS else None,
        "component_factor_ratio": review.get("transferred_factor"),
        "estimated_beef_component_grams": review.get("estimated_cooked_component_grams"),
        "whole_dish_yield": review.get("whole_dish_finished_yield_grams"),
        "failed_checks": errors,
        "overall_m2_acceptance": "OPEN_NOT_EVALUATED_BY_THIS_CHECK",
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--evidence", type=Path, default=DEFAULT_EVIDENCE)
    parser.add_argument("--source", type=Path, default=DEFAULT_SOURCE)
    args = parser.parse_args()
    try:
        evidence = json.loads(args.evidence.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        raise SystemExit(f"Unable to read source evidence: {error}") from error
    result = audit_evidence(evidence, args.source)
    print(json.dumps(result, indent=2, sort_keys=True))
    if result["status"] == "FAIL":
        raise SystemExit(1)


if __name__ == "__main__":
    main()
