#!/usr/bin/env python3
"""Independently audit the current M2 documentary method queue.

This verifies documentary recipe/method records and exported raw-input
calculation fields. It does not certify M2 overall, cooked nutrition without
applicable factors, a physical batch, or the allergen traces of any retail SKU.
"""
import argparse
import csv
import hashlib
import json
import math
import re
from pathlib import Path
from urllib.parse import urlparse


EXPECTED_COLUMNS = (
    "recipe_id", "recipe_fingerprint_sha256", "recipe_title",
    "raw_ingredient_weights_and_source_references", "preparation_steps",
    "raw_ingredient_approximate_kcal_not_finished_lab_measurement",
    "published_method_source", "method_review_basis",
    "composed_published_step_count", "composed_published_step_source_links",
    "method_source_snapshot_sha256", "captured_method_excerpt_utf8",
    "method_applicability_notes", "review_record_reference", "nutrition_basis",
    "nutrition_calculation_notes", "independent_raw_kcal",
    "independent_raw_protein_g", "independent_raw_fat_g",
    "independent_raw_carbs_g", "published_ingredient_factor_sources_legacy_url_only",
    "published_ingredient_cooking_factor_evidence_optional",
    "published_cooked_component_nutrition_evidence_optional",
    "estimated_cooked_component_nutrition_optional",
    "independent_cooked_kcal_optional", "independent_cooked_protein_g_optional",
    "independent_cooked_fat_g_optional", "independent_cooked_carbs_g_optional",
    "estimated_finished_yield_grams_optional", "estimated_yield_source_legacy_optional",
    "estimated_yield_included_ingredient_ids_optional",
    "estimated_yield_untracked_mass_inputs_optional",
    "estimated_yield_calculation_notes_optional", "physical_cooking_trial_reference_optional",
    "documentary_review_status",
)
EXPECTED_RECIPE_COUNT = 150
SHA256 = re.compile(r"^[0-9a-fA-F]{64}$")
NUMERIC_RAW_COLUMNS = (
    "independent_raw_kcal", "independent_raw_protein_g",
    "independent_raw_fat_g", "independent_raw_carbs_g",
)
COOKED_COLUMNS = (
    "independent_cooked_kcal_optional", "independent_cooked_protein_g_optional",
    "independent_cooked_fat_g_optional", "independent_cooked_carbs_g_optional",
)
ALLOWED_METHOD_BASES = {"SINGLE_PUBLISHED_METHOD", "COMPOSED_PUBLISHED_TECHNIQUES"}
ALLOWED_NUTRITION_BASES = {
    "RAW_EDIBLE_INPUT_ESTIMATE", "INGREDIENT_SPECIFIC_PUBLISHED_FACTORS"
}


def valid_https_url(value):
    if not value or value != value.strip():
        return False
    try:
        parsed = urlparse(value)
        return (
            parsed.scheme == "https" and bool(parsed.hostname) and
            "." in parsed.hostname and parsed.username is None and
            parsed.password is None
        )
    except ValueError:
        return False


def number(value):
    try:
        parsed = float(value)
        return parsed if math.isfinite(parsed) and parsed >= 0 else None
    except (TypeError, ValueError):
        return None


def read_queue(path):
    with Path(path).open(encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle, strict=True)
        if tuple(reader.fieldnames or ()) != EXPECTED_COLUMNS:
            raise ValueError("M2 documentary queue schema mismatch")
        rows = list(reader)
    if any(None in row or any(value is None for value in row.values()) for row in rows):
        raise ValueError("M2 documentary queue contains a row with the wrong column count")
    if len(rows) != EXPECTED_RECIPE_COUNT:
        raise ValueError(
            f"Expected {EXPECTED_RECIPE_COUNT} authored recipes, got {len(rows)}"
        )
    ids = [row["recipe_id"].strip() for row in rows]
    if not all(ids) or len(set(ids)) != len(ids):
        raise ValueError("Missing or duplicate recipe_id")
    titles = [row["recipe_title"].strip() for row in rows]
    if not all(titles) or len(set(titles)) != len(titles):
        raise ValueError("Missing or duplicate recipe_title")
    return rows


def audit_row(row):
    issues = []
    if not SHA256.fullmatch(row["recipe_fingerprint_sha256"]):
        issues.append("RECIPE_FINGERPRINT_MISSING")
    if not row["raw_ingredient_weights_and_source_references"].strip():
        issues.append("RAW_INGREDIENT_SOURCES_MISSING")
    elif "NO_REFERENCE" in row["raw_ingredient_weights_and_source_references"] or \
            "UNKNOWN_EDIBLE_BASIS" in row["raw_ingredient_weights_and_source_references"]:
        issues.append("RAW_INGREDIENT_SOURCES_INCOMPLETE")
    if not row["preparation_steps"].strip():
        issues.append("PREPARATION_STEPS_MISSING")
    if number(row["raw_ingredient_approximate_kcal_not_finished_lab_measurement"]) is None:
        issues.append("RAW_ENERGY_ESTIMATE_INVALID")
    if not valid_https_url(row["published_method_source"]):
        issues.append("PUBLISHED_METHOD_SOURCE_INVALID")
    if row["method_review_basis"] not in ALLOWED_METHOD_BASES:
        issues.append("METHOD_REVIEW_BASIS_INVALID")
    if not valid_https_url(row["review_record_reference"]):
        issues.append("REVIEW_RECORD_REFERENCE_INVALID")

    excerpt = row["captured_method_excerpt_utf8"]
    digest = row["method_source_snapshot_sha256"]
    if len(excerpt.strip()) < 80 or not SHA256.fullmatch(digest):
        issues.append("METHOD_SNAPSHOT_MISSING")
    elif hashlib.sha256(excerpt.encode("utf-8")).hexdigest().lower() != digest.lower():
        issues.append("METHOD_SNAPSHOT_SHA256_MISMATCH")
    if len(row["method_applicability_notes"].strip()) < 20:
        issues.append("METHOD_APPLICABILITY_MISSING")

    if not row["nutrition_calculation_notes"].strip():
        issues.append("NUTRITION_CALCULATION_NOTES_MISSING")
    if row["nutrition_basis"] not in ALLOWED_NUTRITION_BASES:
        issues.append("NUTRITION_BASIS_INVALID")
    if any(number(row[column]) is None for column in NUMERIC_RAW_COLUMNS):
        issues.append("RAW_NUTRITION_ARITHMETIC_INCOMPLETE")
    if number(row["raw_ingredient_approximate_kcal_not_finished_lab_measurement"]) is not None and \
            number(row["independent_raw_kcal"]) is not None and \
            abs(number(row["raw_ingredient_approximate_kcal_not_finished_lab_measurement"]) -
                number(row["independent_raw_kcal"])) > 0.001:
        issues.append("RAW_ENERGY_RECALCULATION_MISMATCH")

    if row["nutrition_basis"] == "INGREDIENT_SPECIFIC_PUBLISHED_FACTORS":
        if not row["published_ingredient_cooking_factor_evidence_optional"].strip():
            issues.append("COOKED_NUTRITION_FACTOR_EVIDENCE_MISSING")
        if any(number(row[column]) is None for column in COOKED_COLUMNS):
            issues.append("COOKED_NUTRITION_ARITHMETIC_INCOMPLETE")

    if row["method_review_basis"] == "COMPOSED_PUBLISHED_TECHNIQUES":
        try:
            expected_steps = int(row["composed_published_step_count"])
        except ValueError:
            expected_steps = 0
        entries = [part.strip() for part in
                   row["composed_published_step_source_links"].split("|") if part.strip()]
        parsed_steps = []
        for entry in entries:
            step, separator, source = entry.partition(":")
            try:
                step_number = int(step)
            except ValueError:
                step_number = 0
            if not separator or not valid_https_url(source):
                parsed_steps.append(0)
            else:
                parsed_steps.append(step_number)
        if expected_steps < 1 or parsed_steps != list(range(1, expected_steps + 1)):
            issues.append("COMPOSED_STEP_SOURCE_COVERAGE_MISMATCH")

    return issues


def audit_documentary_queue(path):
    rows = read_queue(path)
    records = []
    reviewed = pending = invalid = 0
    physical_trial_records = 0
    for row in rows:
        status = row["documentary_review_status"].strip()
        issues = audit_row(row)
        if status == "PENDING_DOCUMENTARY_REVIEW":
            pending += 1
            issues.append("DOCUMENTARY_REVIEW_PENDING")
        elif status == "INVALID_OR_STALE_REVIEW":
            invalid += 1
            issues.append("DOCUMENTARY_REVIEW_INVALID_OR_STALE")
        elif status == "DOCUMENTARY_REVIEWED":
            if issues:
                invalid += 1
            else:
                reviewed += 1
        else:
            invalid += 1
            issues.append("DOCUMENTARY_REVIEW_STATUS_UNKNOWN")
        if row["physical_cooking_trial_reference_optional"].strip():
            physical_trial_records += 1
        records.append({"recipe_id": row["recipe_id"], "status": status, "issues": issues})

    gate = "PASS" if reviewed == EXPECTED_RECIPE_COUNT and pending == 0 and invalid == 0 else "OPEN"
    return {
        "source_sha256": hashlib.sha256(Path(path).read_bytes()).hexdigest(),
        "authored_recipes": len(rows),
        "documentary_methods_reviewed": reviewed,
        "documentary_methods_pending": pending,
        "documentary_methods_invalid": invalid,
        "documentary_method_gate": gate,
        "overall_m2_acceptance": "OPEN_NOT_EVALUATED_BY_THIS_CHECK",
        "physical_trial_records_observed": physical_trial_records,
        "requirements": {
            "physical_trial_per_recipe": False,
            "sku_label_per_recipe": False,
            "second_external_reviewer_per_recipe": False,
        },
        "scope_limit": (
            "This audit checks documentary method records and consistency of exported "
            "raw-input calculation fields; optional component-only cooked estimates are retained "
            "but not validated here. It does not establish full cooked-dish yield/nutrition, "
            "retail SKU allergen traces, M3 adequacy or affordability, or full M2 acceptance."
        ),
        "records": records,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("documentary_queue", type=Path)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    report = audit_documentary_queue(args.documentary_queue)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n",
                           encoding="utf-8")
    print(
        f"M2 documentary method gate: {report['documentary_methods_reviewed']}/"
        f"{report['authored_recipes']} PASS; overall M2 remains OPEN "
        "and is not evaluated by this check."
    )


if __name__ == "__main__":
    main()
