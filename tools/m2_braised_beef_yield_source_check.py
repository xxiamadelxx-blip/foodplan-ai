#!/usr/bin/env python3
"""Audit the pinned USDA broad braised-beef row and its bounded use."""
import argparse
import hashlib
import json
import math
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
DEFAULT_EVIDENCE = ROOT / "docs/qa/evidence/m2-braised-beef-retail-yield-candidate-20261207.json"
DEFAULT_SOURCE = ROOT / "docs/qa/evidence/m2-grilled-beef-flank-yield-20261207/usda-cooking-yields-release1.pdf"
EXPECTED_SOURCE_SHA256 = "5a13eb6a371970f25e4dda4406442adb4377a16e0e64f034aaa118771b4bfc36"
EXPECTED_FACT = (
    "USDA ARS (2012), Beef Selected Cuts, group 13, PDF p.32/printed p.30: “Beef, retail cuts, all, "
    "boneless”; method “Braised”; yield 67%; n=361; SD 7.4 pp; range 56–84%; year 2011. Yield = hot "
    "cooked sample weight/raw sample weight after a short rest. Braising method: browned cuts, covered "
    "in water, simmered to 85°C."
)
EXPECTED_FACT_SHA256 = "fe797f820d44d842b45447ae099c214a96e02a3d8e10fa720c78810dc83c9e01"
EXPECTED_MEASUREMENTS = {
    "food_group_code": 13,
    "ndb_number": None,
    "yield_description": "Beef, retail cuts, all, boneless",
    "preparation_method": "Braised",
    "cooking_yield_percent": 67.0,
    "sample_count": 361,
    "standard_deviation_percentage_points": 7.4,
    "minimum_yield_percent": 56.0,
    "maximum_yield_percent": 84.0,
    "study_year": 2011,
    "yield_denominator": "raw sample weight before cooking",
    "yield_numerator": "hot cooked sample weight after a short rest",
    "braising_protocol": (
        "Beef Selected Cuts study braised arm roast, bottom round steak and brisket; browned 4-8 minutes, "
        "covered with 90-180 mL distilled water and simmered to 185°F/85°C."
    ),
}
REQUIRED_DIFFERENCES = {
    "The aggregate row is not flank-specific: the USDA study braised arm roast, bottom round steak and brisket, while flank steak was broiled in that study.",
    "The aggregate row does not identify lean-only trim or grade; FoodPlan FDC 168609 is choice flank, separable lean only, trimmed to 0-inch fat.",
    "USDA cooked whole cuts in distilled water to 85°C; FoodPlan braises small pieces in a mixed tomato, onion and carrot dish until tender.",
    "FoodPlan's recipe does not record a measured cooked-beef component or a final dish weight.",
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
    if candidate.get("recipe_id") != "cur_beef_chickpea_braise" or candidate.get("ingredient_id") != "beef":
        errors.append("FOODPLAN_RECIPE_OR_INGREDIENT_MISMATCH")
    if candidate.get("fooddata_central_id") != 168609 or candidate.get("raw_input_grams") != 200:
        errors.append("FOODPLAN_RAW_INPUT_BASIS_MISMATCH")
    if candidate.get("covered_recipe_step_numbers") != [2, 3] or "braise" not in candidate.get("authored_method", "").lower():
        errors.append("FOODPLAN_METHOD_OR_STEP_COVERAGE_MISMATCH")
    if candidate.get("nutrition_basis") != "RAW_EDIBLE_INPUT_ESTIMATE":
        errors.append("NUTRITION_BASIS_PROMOTED_WITHOUT_RETENTION")

    review = evidence.get("applicability_review", {})
    if review.get("decision") != "ADMITTED_APPROXIMATE_COMPONENT_ONLY":
        errors.append("COMPONENT_ESTIMATE_DECISION_MISMATCH")
    if review.get("transferred_factor") != 0.67 or review.get("transferred_factor_unit") != "ratio":
        errors.append("NORMALIZED_FACTOR_MISMATCH")
    if review.get("source_numeric_value") != 67.0 or review.get("source_numeric_unit") != "percent":
        errors.append("PUBLISHED_FACTOR_UNIT_MISMATCH")
    expected_grams = candidate.get("raw_input_grams", 0) * review.get("transferred_factor", 0)
    if review.get("estimated_cooked_component_grams") != expected_grams or candidate.get("component_yield_estimate_grams") != expected_grams:
        errors.append("COMPONENT_YIELD_ARITHMETIC_MISMATCH")
    expected_range = {
        "minimum": candidate.get("raw_input_grams", 0) * 0.56,
        "maximum": candidate.get("raw_input_grams", 0) * 0.84,
    }
    actual_range = review.get("observed_sample_component_range_grams")
    if (
        not isinstance(actual_range, dict)
        or set(actual_range) != set(expected_range)
        or any(
            not isinstance(actual_range[key], (int, float))
            or isinstance(actual_range[key], bool)
            or not math.isclose(
                actual_range[key], expected_range[key], rel_tol=0.0, abs_tol=1e-9
            )
            for key in expected_range
        )
    ):
        errors.append("OBSERVED_SAMPLE_RANGE_ARITHMETIC_MISMATCH")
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
    if "not a flank-specific factor" not in scope or "overall M2 remains OPEN" not in scope:
        errors.append("WHOLE_DISH_OR_M2_SCOPE_LIMIT_MISSING")

    return {
        "status": "PASS_APPROXIMATE_BRAISED_BEEF_COMPONENT_ONLY" if not errors else "FAIL",
        "source_pdf_bytes": len(source_bytes),
        "source_pdf_sha256": hashlib.sha256(source_bytes).hexdigest() if source_bytes else None,
        "published_method": "Braised" if evidence.get("published_measurements") == EXPECTED_MEASUREMENTS else None,
        "component_factor_ratio": review.get("transferred_factor"),
        "estimated_beef_component_grams": review.get("estimated_cooked_component_grams"),
        "observed_sample_component_range_grams": review.get("observed_sample_component_range_grams"),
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
