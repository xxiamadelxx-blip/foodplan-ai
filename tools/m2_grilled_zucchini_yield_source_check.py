#!/usr/bin/env python3
"""Validate the pinned grilled-zucchini yield candidate screen."""
import argparse
import hashlib
import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
DEFAULT_EVIDENCE = ROOT / "docs/qa/evidence/m2-grilled-zucchini-yield-candidate-20261207.json"
EXPECTED_SOURCE_FACT_SHA256 = "76dec80d19999f2ee0f75ce9fd0dc5dd35a5c0e394ac127c3d2c1d67daf3188a"
EXPECTED_SOURCE_SHA256 = "2e9ca2eb2678a6b6f2c03802b827036b433a731713504bc086cb916f30b1fdc4"
EXPECTED_MEASUREMENTS = [
    {
        "sample": "Romanesche zucchini",
        "preparation": "unpeeled longitudinal slices",
        "cooking_method": "grilling on a non-stick pan with a stone base",
        "mean_cooking_time_minutes": 16.0,
        "cooking_time_standard_deviation_minutes": 5.7,
        "mean_weight_after_over_before_ratio": 0.4,
        "ratio_standard_deviation": 0.05,
    },
    {
        "sample": "dark green zucchini",
        "preparation": "longitudinal slices; the methods section states that zucchini was not peeled",
        "cooking_method": "grilling on a non-stick pan with a stone base",
        "mean_cooking_time_minutes": 20.0,
        "cooking_time_standard_deviation_minutes": 0.7,
        "mean_weight_after_over_before_ratio": 0.5,
        "ratio_standard_deviation": 0.09,
    },
]
REQUIRED_MISMATCHES = {
    "The source mean cooking times are 16 and 20 minutes; FoodPlan specifies about 4–6 total minutes.",
    "FoodPlan FDC 169291 does not identify a zucchini cultivar, while the source reports materially different ratios for two varieties.",
}


def audit_evidence(evidence):
    errors = []
    source = evidence.get("source", {})
    if source.get("doi") != "10.3390/nu17030423":
        errors.append("SOURCE_DOI_MISMATCH")
    if source.get("url") != "https://pmc.ncbi.nlm.nih.gov/articles/PMC11820475/?report=xml":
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

    measurements = evidence.get("published_measurements")
    if measurements != EXPECTED_MEASUREMENTS:
        errors.append("PUBLISHED_MEASUREMENTS_MISMATCH")

    candidate = evidence.get("foodplan_candidate", {})
    if candidate.get("recipe_id") != "cur_beef_zucchini_rice" or candidate.get("ingredient_id") != "zucchini":
        errors.append("FOODPLAN_RECIPE_OR_INGREDIENT_MISMATCH")
    if candidate.get("fooddata_central_id") != 169291 or candidate.get("raw_input_grams") != 210:
        errors.append("FOODPLAN_INGREDIENT_BASIS_MISMATCH")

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
        "status": "PASS_REJECTED_NONMATCHING_GRILLED_ZUCCHINI_SOURCE" if not errors else "FAIL",
        "published_records_checked": len(measurements) if isinstance(measurements, list) else 0,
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
