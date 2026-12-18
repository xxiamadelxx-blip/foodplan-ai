#!/usr/bin/env python3
"""Validate the pinned USDA Release 6 rice retention-row evidence."""
import argparse
import hashlib
import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
DEFAULT_EVIDENCE = ROOT / "docs/qa/evidence/m2-usda-retn06-rice-20261207.json"
SOURCE_BYTES = 557_859
SOURCE_SHA256 = "5b71867f6649e801db3bf88c6cd1887b0673e853d4ba94aa0af2b3c091e983f9"
EXPECTED_EXCERPT_SHA256 = "8e26234892a4a8fb0d236192ac5b61cfcaa95f34721342e59add35a459330d72"
ROW_CODE = "0432"
FOOD_GROUP = 20
ROW_DESCRIPTION = "RICE,WHITE/BROWN,COOKED,WATER USED"
EXPECTED_RECORD_COUNT = 26
MACRONUTRIENTS = {"208", "203", "204", "205"}
EXPECTED_TARGETS = {
    "208": "energy kcal",
    "203": "protein",
    "204": "total lipid",
    "205": "carbohydrate by difference",
}
EXPECTED_DECISION = "NO_USDA_RELEASE_6_RICE_MACRONUTRIENT_RETENTION_FACTORS"


def _parse_row(line):
    fields = [part.strip("~") for part in line.split("~^~")]
    if len(fields) != 7:
        return None
    code, group, description, number, name, percent, date = fields
    try:
        group_number = int(group)
        factor_percent = int(percent)
    except ValueError:
        return None
    return {
        "retention_code": code,
        "food_group_code": group_number,
        "description": description,
        "nutrient_number": number,
        "nutrient_name": name,
        "retention_percent": factor_percent,
        "date": date,
    }


def audit_evidence(evidence):
    errors = []
    lines = evidence.get("source_row_lines")
    if not isinstance(lines, list) or not lines or not all(
        isinstance(line, str) for line in lines
    ):
        lines = []
        errors.append("SOURCE_ROW_LINES_MISSING")

    excerpt = "\n".join(lines).encode("ascii", errors="replace")
    excerpt_sha256 = hashlib.sha256(excerpt).hexdigest()
    if evidence.get("exact_row_excerpt_sha256_normalized_lines") != excerpt_sha256:
        errors.append("SOURCE_ROW_EXCERPT_SHA256_MISMATCH")
    if excerpt_sha256 != EXPECTED_EXCERPT_SHA256:
        errors.append("SOURCE_ROW_EXCERPT_NOT_PINNED")

    parsed = [_parse_row(line) for line in lines]
    if any(row is None for row in parsed):
        errors.append("SOURCE_ROW_FORMAT_INVALID")
    parsed = [row for row in parsed if row is not None]
    if parsed != evidence.get("nutrient_records"):
        errors.append("PARSED_NUTRIENT_RECORDS_MISMATCH")
    if len(lines) != EXPECTED_RECORD_COUNT or evidence.get("row_record_count") != EXPECTED_RECORD_COUNT:
        errors.append("SOURCE_ROW_RECORD_COUNT_MISMATCH")
    if any(
        row["retention_code"] != ROW_CODE
        or row["food_group_code"] != FOOD_GROUP
        or row["description"] != ROW_DESCRIPTION
        for row in parsed
    ):
        errors.append("SOURCE_ROW_LOCATOR_MISMATCH")

    actual_macro_numbers = sorted(
        {row["nutrient_number"] for row in parsed if row["nutrient_number"] in MACRONUTRIENTS}
    )
    if actual_macro_numbers:
        errors.append("MACRONUTRIENT_RETENTION_PRESENT")
    if evidence.get("macronutrient_retention_numbers_present") != actual_macro_numbers:
        errors.append("MACRONUTRIENT_PRESENCE_SUMMARY_MISMATCH")
    if evidence.get("macronutrient_retention_candidate_numbers") != EXPECTED_TARGETS:
        errors.append("MACRONUTRIENT_TARGET_MAP_MISMATCH")
    if evidence.get("official_ascii_data_bytes") != SOURCE_BYTES:
        errors.append("OFFICIAL_SOURCE_BYTE_COUNT_MISMATCH")
    if evidence.get("official_ascii_data_sha256") != SOURCE_SHA256:
        errors.append("OFFICIAL_SOURCE_SHA256_MISMATCH")
    if evidence.get("decision") != EXPECTED_DECISION:
        errors.append("DECISION_MISMATCH")
    if not any(
        row["nutrient_number"] == "305" and row["nutrient_name"] == "Phosphorus, P"
        for row in parsed
    ):
        errors.append("MINERAL_PHOSPHORUS_ROW_MISSING")
    if "RAW_EDIBLE_INPUT_ESTIMATE" not in evidence.get("scope_limit", ""):
        errors.append("RAW_INPUT_NUTRITION_BOUNDARY_MISSING")

    return {
        "status": "PASS_RICE_MACRONUTRIENT_RETENTION_ABSENCE_SCREEN" if not errors else "FAIL",
        "row_record_count": len(parsed),
        "macronutrient_retention_numbers_present": actual_macro_numbers,
        "normalized_excerpt_sha256": excerpt_sha256,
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
        result = {"status": "FAIL", "failed_checks": [f"EVIDENCE_READ_ERROR:{error}"]}
    else:
        result = audit_evidence(evidence)
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return 0 if result["status"] != "FAIL" else 1


if __name__ == "__main__":
    raise SystemExit(main())
