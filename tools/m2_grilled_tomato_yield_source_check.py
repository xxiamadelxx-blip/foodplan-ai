#!/usr/bin/env python3
"""Validate the pinned grilled-tomato yield candidate screen."""
import argparse
import hashlib
import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
DEFAULT_EVIDENCE = ROOT / "docs/qa/evidence/m2-grilled-tomato-yield-candidate-20261207.json"
EXPECTED_SOURCE_FACT_SHA256 = "b10f4bce9f1a8a1665af99d5d459f9fd7fb8430fe6107f3dd9cd64b1d173ec86"
EXPECTED_SOURCE_SHA256 = "c62a7568b91a1b790174e46cbad45f828cc542797a4dc6a33f291b728f7b9438"
EXPECTED_MEASUREMENTS = {
    "sample": "grilled tomato",
    "sample_count": 12,
    "weight_change_denominator": "raw edible weight",
    "weight_change_min_percent": 0.0,
    "weight_change_max_percent": -20.7,
    "mean_weight_change_percent": -11.9,
    "mean_weight_change_standard_error_percentage_points": 1.75,
    "table_remark": "Whole tomatoes with skin on did not lose weight.",
}
REQUIRED_MISMATCHES = {
    "The source does not report grill equipment, cooking time, or cooking temperature; FoodPlan specifies a medium-direct-heat electric grill for about 4-6 total minutes.",
    "The source does not specify the cut for its grilled-tomato mean and separately notes that whole tomatoes with skin on did not lose weight; FoodPlan uses thick slices.",
    "The source says consecutive cookings were not precisely standardized and identifies raw sample thickness and surface area as influences on weight change.",
}


def audit_evidence(evidence):
    errors = []
    source = evidence.get("source", {})
    if source.get("doi") != "10.1079/BJN19540050":
        errors.append("SOURCE_DOI_MISMATCH")
    if source.get("url") != "https://www.cambridge.org/core/services/aop-cambridge-core/content/view/CAAAC41947D69F9C3BB78581CBE3572F/S0007114554000517a.pdf/food-waste-and-loss-of-weight-in-cooking.pdf":
        errors.append("SOURCE_URL_MISMATCH")
    if source.get("captured_source_sha256") != EXPECTED_SOURCE_SHA256:
        errors.append("SOURCE_SNAPSHOT_SHA256_MISMATCH")

    source_fact = evidence.get("source_fact_snapshot")
    if not isinstance(source_fact, str):
        source_fact = ""
    fact_sha256 = hashlib.sha256(source_fact.encode("utf-8")).hexdigest()
    if fact_sha256 != EXPECTED_SOURCE_FACT_SHA256:
        errors.append("SOURCE_FACT_NOT_PINNED")
    if evidence.get("source_fact_snapshot_sha256") != fact_sha256:
        errors.append("SOURCE_FACT_SHA256_MISMATCH")

    if evidence.get("published_measurements") != EXPECTED_MEASUREMENTS:
        errors.append("PUBLISHED_MEASUREMENTS_MISMATCH")

    candidate = evidence.get("foodplan_candidate", {})
    if candidate.get("recipe_id") != "cur_beef_zucchini_rice" or candidate.get("ingredient_id") != "tomato":
        errors.append("FOODPLAN_RECIPE_OR_INGREDIENT_MISMATCH")
    if candidate.get("fooddata_central_id") != 170457 or candidate.get("raw_input_grams") != 140:
        errors.append("FOODPLAN_INGREDIENT_BASIS_MISMATCH")
    if candidate.get("authored_shape") != "thick slices" or candidate.get("target_total_grill_time_minutes") != "4-6":
        errors.append("FOODPLAN_PREPARATION_MISMATCH")

    review = evidence.get("applicability_review", {})
    if review.get("decision") != "REJECTED_FOR_NUMERIC_TRANSFER":
        errors.append("SOURCE_TRANSFER_DECISION_NOT_FAIL_CLOSED")
    if review.get("transferred_factor") is not None:
        errors.append("NONMATCHING_YIELD_FACTOR_TRANSFERRED")
    if review.get("estimated_cooked_component_grams") is not None:
        errors.append("UNSUPPORTED_COOKED_COMPONENT_ESTIMATE_ADDED")
    if review.get("cooked_component_state") != "UNKNOWN":
        errors.append("COOKED_COMPONENT_UNKNOWN_STATE_LOST")
    unmatched = set(review.get("unmatched_features", []))
    if not REQUIRED_MISMATCHES.issubset(unmatched):
        errors.append("APPLICABILITY_MISMATCHES_INCOMPLETE")

    scope = evidence.get("scope_limit", "")
    if "overall M2 remains OPEN" not in scope or "whole-dish yield" not in scope:
        errors.append("OVERALL_M2_OR_WHOLE_DISH_BOUNDARY_MISSING")

    return {
        "status": "PASS_REJECTED_NONMATCHING_GRILLED_TOMATO_SOURCE" if not errors else "FAIL",
        "published_records_checked": 1 if evidence.get("published_measurements") == EXPECTED_MEASUREMENTS else 0,
        "numeric_factor_transferred": review.get("transferred_factor"),
        "cooked_component_state": review.get("cooked_component_state"),
        "failed_checks": errors,
        "overall_m2_acceptance": "OPEN_NOT_EVALUATED_BY_THIS_CHECK",
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--evidence", type=Path, default=DEFAULT_EVIDENCE)
    args = parser.parse_args()
    try:
        evidence = json.loads(args.evidence.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as error:
        raise SystemExit(f"Unable to read source evidence: {error}") from error
    result = audit_evidence(evidence)
    print(json.dumps(result, indent=2, sort_keys=True))
    if result["status"] == "FAIL":
        raise SystemExit(1)


if __name__ == "__main__":
    main()
