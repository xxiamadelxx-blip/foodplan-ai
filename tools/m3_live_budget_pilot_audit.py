#!/usr/bin/env python3
"""Independently validate the Kotlin M3 limited-budget live-price output."""

from __future__ import annotations

import argparse
import csv
import json
from pathlib import Path


class AuditError(ValueError):
    pass


def _integer(value: object, label: str, minimum: int = 0) -> int:
    if isinstance(value, bool) or not isinstance(value, int) or value < minimum:
        raise AuditError(f"{label} must be an integer >= {minimum}")
    return value


def _read_week(path: Path) -> dict[str, int]:
    with path.open(encoding="utf-8", newline="") as stream:
        rows = list(csv.DictReader(stream))
    needs: dict[str, int] = {}
    for row in rows:
        ingredient = row.get("ingredient_id", "")
        if not ingredient or ingredient in needs:
            raise AuditError("week shopping CSV has missing or duplicate ingredient IDs")
        try:
            amount = int(row["to_buy_grams"])
        except (KeyError, TypeError, ValueError) as exc:
            raise AuditError(f"invalid week quantity for {ingredient}") from exc
        if amount < 0:
            raise AuditError(f"negative week quantity for {ingredient}")
        if amount > 0:
            needs[ingredient] = amount
    return needs


def audit(
    result: dict,
    week_needs: dict[str, int],
    source_summary: dict,
) -> dict:
    if result.get("schema_version") != 1:
        raise AuditError("unsupported Kotlin result schema")
    if result.get("origin") != "PRODUCTION_M3_WEEK_AND_MAGNIT_PUBLIC_PAGES":
        raise AuditError("result does not use the production M3 week and Magnit pages")
    if result.get("days") != 7 or result.get("meals") != 21:
        raise AuditError("production plan must contain seven days and twenty-one meals")
    if result.get("planned_ingredient_count") != len(week_needs):
        raise AuditError("planned ingredient count differs from the exported production week")
    if result.get("prices_are_checkout_verified") is not False:
        raise AuditError("public page prices must remain distinct from checkout prices")
    if result.get("allergen_labels_verified") is not False:
        raise AuditError("price observations cannot clear product labels")
    if result.get("dietary_adequacy_verified") is not False:
        raise AuditError("partial basket must not claim dietary adequacy")
    if result.get("full_week_total_kopeks") is not None or \
            result.get("full_week_within_budget") is not None:
        raise AuditError("partial basket cannot be represented as a full-week quote")

    budget = _integer(result.get("budget_kopeks"), "budget_kopeks", 1)
    spent = _integer(result.get("spent_kopeks"), "spent_kopeks")
    if spent > budget:
        raise AuditError("selected package spend exceeds the budget")

    exported_needs = result.get("planned_needs")
    if not isinstance(exported_needs, list):
        raise AuditError("planned_needs must be a list")
    result_needs: dict[str, int] = {}
    for item in exported_needs:
        if not isinstance(item, dict):
            raise AuditError("invalid planned need row")
        ingredient = item.get("ingredient_id")
        grams = _integer(item.get("grams"), f"planned grams for {ingredient}", 1)
        if not isinstance(ingredient, str) or not ingredient or ingredient in result_needs:
            raise AuditError("planned needs contain a missing or duplicate ingredient ID")
        result_needs[ingredient] = grams
    if result_needs != week_needs:
        raise AuditError("Kotlin planned needs differ from the production week CSV")

    source_offers = source_summary.get("offers")
    if not isinstance(source_offers, list):
        raise AuditError("source summary has no verified offer list")
    if source_summary.get("origin") != "MAGNIT_OFFICIAL_PUBLIC_PRODUCT_PAGE":
        raise AuditError("source summary is not from official public Magnit pages")
    if source_summary.get("captured_offer_count") != len(source_offers) or \
            result.get("captured_public_offer_count") != len(source_offers):
        raise AuditError("captured offer counts differ between source and Kotlin output")
    if source_summary.get("checkout_prices_verified") is not False or \
            source_summary.get("allergen_labels_verified") is not False:
        raise AuditError("source summary overstates public price evidence")
    source_index = {}
    for offer in source_offers:
        if not isinstance(offer, dict):
            raise AuditError("invalid source observation row")
        key = (
            offer.get("ingredient_id"), offer.get("product_title"),
            offer.get("product_url"), offer.get("pack_grams"),
            offer.get("price_kopeks"), offer.get("source_sha256"),
        )
        if key in source_index:
            raise AuditError("duplicate exact public source observation")
        source_index[key] = offer

    selected = result.get("selected_products")
    if not isinstance(selected, list):
        raise AuditError("selected_products must be a list")
    selected_grams: dict[str, int] = {}
    line_cost = 0
    evaluated_at = _integer(result.get("evaluated_at_epoch_ms"),
                            "evaluated_at_epoch_ms", 1)
    for item in selected:
        if not isinstance(item, dict):
            raise AuditError("invalid selected product row")
        ingredient = item.get("ingredient_id")
        title = item.get("product_title")
        url = item.get("product_url")
        digest = item.get("source_sha256")
        grams = _integer(item.get("package_grams"), "selected package mass", 1)
        packages = _integer(item.get("packages"), "selected package count", 1)
        price = _integer(item.get("unit_price_kopeks"), "selected unit price", 1)
        cost = _integer(item.get("line_cost_kopeks"), "selected line cost", 1)
        if not all(isinstance(value, str) and value for value in (ingredient, title, url, digest)):
            raise AuditError("selected product is missing its exact page identity or digest")
        if packages * price != cost:
            raise AuditError(f"line total does not match whole packages for {ingredient}")
        key = (ingredient, title, url, grams, price, digest)
        source = source_index.get(key)
        if source is None:
            raise AuditError(f"selected offer has no exact captured page evidence: {ingredient}")
        try:
            observed_at = int(source["observed_at_epoch_ms"])
        except (KeyError, TypeError, ValueError) as exc:
            raise AuditError(f"invalid source time for {ingredient}") from exc
        if observed_at > evaluated_at or evaluated_at - observed_at > 6 * 60 * 60 * 1000:
            raise AuditError(f"selected price is outside the six-hour freshness window: {ingredient}")
        line_cost += cost
        selected_grams[ingredient] = selected_grams.get(ingredient, 0) + grams * packages
    if line_cost != spent:
        raise AuditError("sum of selected package lines differs from spent_kopeks")

    noncomparable_units = {"banana", "egg", "oil", "chickpeas"}
    expected_gaps = {}
    for ingredient, required in week_needs.items():
        covered = 0 if ingredient in noncomparable_units else min(
            required, selected_grams.get(ingredient, 0)
        )
        if covered < required:
            expected_gaps[ingredient] = (required, covered, required - covered)

    gaps = result.get("uncovered_weekly_needs")
    if not isinstance(gaps, list):
        raise AuditError("uncovered_weekly_needs must be a list")
    actual_gaps = {}
    for gap in gaps:
        if not isinstance(gap, dict):
            raise AuditError("invalid uncovered need row")
        ingredient = gap.get("ingredient_id")
        if not isinstance(ingredient, str) or ingredient in actual_gaps:
            raise AuditError("uncovered needs contain a missing or duplicate ingredient ID")
        actual_gaps[ingredient] = (
            _integer(gap.get("required_grams"), f"required grams for {ingredient}", 1),
            _integer(gap.get("covered_grams"), f"covered grams for {ingredient}"),
            _integer(gap.get("uncovered_grams"), f"uncovered grams for {ingredient}"),
        )
    if actual_gaps != expected_gaps:
        raise AuditError("reported uncovered grams differ from selected package evidence")

    status = result.get("limited_basket_status")
    if selected and status != "PARTIAL_AFFORDABLE_FOOD":
        raise AuditError("selected public packages must be labelled as a partial food basket")
    if not selected and status not in {"NO_RELIABLE_PRICES", "NOTHING_AFFORDABLE"}:
        raise AuditError("empty package selection has an inconsistent status")
    warnings = result.get("warnings")
    if not isinstance(warnings, list) or not any(
        isinstance(value, str) and "не полноценный рацион" in value.lower()
        for value in warnings
    ):
        raise AuditError("partial basket warning about incomplete nutrition is missing")

    return {
        "schema_version": 1,
        "status": "PASS_PARTIAL_PRICE_BUDGET_AUDIT",
        "days": result["days"],
        "meals": result["meals"],
        "planned_ingredient_count": len(week_needs),
        "captured_public_offer_count": len(source_offers),
        "selected_product_count": len(selected),
        "uncovered_need_count": len(gaps),
        "budget_kopeks": budget,
        "spent_kopeks": spent,
        "full_week_total_kopeks": None,
        "dietary_adequacy_verified": False,
        "prices_are_checkout_verified": False,
        "allergen_labels_verified": False,
        "limitations": [
            "Public chain page prices are not checkout prices or local stock.",
            "The output is a partial basket, not a nutritionally complete week.",
            "Unknown and non-comparable purchase units remain uncovered.",
        ],
    }


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--result-json", type=Path, required=True)
    parser.add_argument("--week-shopping-csv", type=Path, required=True)
    parser.add_argument("--source-summary-json", type=Path, required=True)
    parser.add_argument("--output-json", type=Path, required=True)
    args = parser.parse_args()
    result = json.loads(args.result_json.read_text(encoding="utf-8"))
    source_summary = json.loads(args.source_summary_json.read_text(encoding="utf-8"))
    report = audit(result, _read_week(args.week_shopping_csv), source_summary)
    args.output_json.parent.mkdir(parents=True, exist_ok=True)
    args.output_json.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n",
                                encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False))


if __name__ == "__main__":
    main()
