#!/usr/bin/env python3
"""Independently recompute source-backed cooked-component nutrition.

Checks the optional component evidence exported by the Kotlin M2 queue against
the pinned USDA FoodData Central snapshots, including one explicitly normalized
extract from the official SR Legacy CSV archive, and separately published
ingredient-yield factors. This verifies component arithmetic only. It does not
approve a full recipe, infer retention, or evaluate overall M2 acceptance.
"""
import argparse
import hashlib
import json
import math
import re
from datetime import datetime
from pathlib import Path
from urllib.parse import urlparse

from m2_documentary_queue_audit import read_queue, valid_https_url


TOLERANCE = 0.0001
SR_LEGACY_ARCHIVE_URL = (
    "https://fdc.nal.usda.gov/fdc-datasets/"
    "FoodData_Central_sr_legacy_food_csv_2018-04.zip"
)
SR_LEGACY_ARCHIVE_SHA256 = "b80817294b8850530aaedf2e515c02593b1824f763a0ff356e5c2081643e6fd0"
SR_LEGACY_CSV_SOURCE_FORMAT = "FDC_SR_LEGACY_CSV_ARCHIVE_EXTRACT"
FOUNDATION_CSV_SOURCE_FORMAT = "FDC_FOUNDATION_CSV_ARCHIVE_EXTRACT"
FOUNDATION_ARCHIVE_URL = (
    "https://fdc.nal.usda.gov/fdc-datasets/"
    "FoodData_Central_foundation_food_csv_2021-04-28.zip"
)
FOUNDATION_ARCHIVE_SHA256 = "738e3bc3e7de54697a3127417f050614967dcd7e2fcef59f074d241485450bfb"
FOUNDATION_SUPPORTING_ARCHIVE_URL = (
    "https://fdc.nal.usda.gov/fdc-datasets/"
    "FoodData_Central_Supporting_Data_csv_2021-04-28.zip"
)
FOUNDATION_SUPPORTING_ARCHIVE_SHA256 = "d672eb96b719fa3d3d27c0d044e1f1e7c50f144b2de2ac5da5db2275430ad698"
PINNED_FDC_SNAPSHOTS = {
    "docs/qa/evidence/m2-cooked-millet-fdc-168871-20261207.json": {
        "fdc_id": 168871,
        "sha256": "94e3ae74bd5bc8920f442ef6a47c559352d844edf3946ba0d208b24808f26f2b",
        "method_limit": "The record does not specify a cooking method.",
    },
    "docs/qa/evidence/m2-cooked-buckwheat-fdc-170686-20261207.json": {
        "fdc_id": 170686,
        "sha256": "94aae2fc4a935bb91ab25fd3d23268580b698d8b571aa536a96c2383fcafd44b",
        "method_limit": "The record does not specify a cooking method.",
    },
    "docs/qa/evidence/m2-cooked-chicken-fdc-171478-20261207.json": {
        "fdc_id": 171478,
        "sha256": "5f5e6557c13b4147b9eb612eb6b33b7598cd66ccb77ab9551ce35dc5712f029c",
        "method_limit": "The FDC record identifies the item as stewed but does not specify its time, temperature, cooking medium, piece size, or batch conditions.",
    },
    "docs/qa/evidence/m2-cooked-potato-fdc-170093-sr-legacy-201804-20261207.json": {
        "fdc_id": 170093,
        "sha256": "7896429596b7db8325c28709bbd62579951c261128fe656f874bb8b6429e99f4",
        "source_format": SR_LEGACY_CSV_SOURCE_FORMAT,
        "archive_sha256": SR_LEGACY_ARCHIVE_SHA256,
        "method_limit": "The record identifies baked potato with flesh and skin, without salt, but does not state cultivar, cut geometry, oven time, temperature, endpoint, or cooking batch conditions.",
    },
    "docs/qa/evidence/m2-cooked-broccoli-fdc-169967-sr-legacy-201804-20261207.json": {
        "fdc_id": 169967,
        "sha256": "840feb8c157dcf2d381aafd665a9697717b24065bb78eea16ee4433ed54f8458",
        "source_format": SR_LEGACY_CSV_SOURCE_FORMAT,
        "archive_sha256": SR_LEGACY_ARCHIVE_SHA256,
        "method_limit": "The record identifies boiled, drained broccoli without salt but does not specify cultivar, cut size, boiling time, temperature, endpoint, or batch conditions.",
    },
    "docs/qa/evidence/m2-cooked-rice-fdc-169757-20261207.json": {
        "fdc_id": 169757,
        "sha256": "3e27b78ccba425f1c564da65c66111244732d20e8013c251b670035c5e5f6fc6",
        "method_limit": "The record does not specify its cooking method.",
    },
    "docs/qa/evidence/m2-cooked-salmon-fdc-175168-20261207.json": {
        "fdc_id": 175168,
        "sha256": "a3419b59da0b0c110fe6e3f64ea1b4e1aec40ff55d5f04724c4535f96e91d349",
        "method_limit": "The FDC record identifies dry-heat cooking but does not specify the exact technique, time, temperature, endpoint, piece size, or batch conditions.",
    },
    "docs/qa/evidence/m2-cooked-pork-fdc-167819-sr-legacy-201804-20261207.json": {
        "fdc_id": 167819,
        "sha256": "d37541fbbd44d6278f52a38f97060e520b293713198d725e25427a788a0f813b",
        "source_format": SR_LEGACY_CSV_SOURCE_FORMAT,
        "archive_sha256": SR_LEGACY_ARCHIVE_SHA256,
        "method_limit": "The source reports no detailed cooking protocol.",
    },
    "docs/qa/evidence/m2-cooked-pasta-fdc-168928-sr-legacy-201804-20261207.json": {
        "fdc_id": 168928,
        "sha256": "4b26c2f55f85d153eefc8049dbd88e0aa4f3971c3e7179cab29d7fa6afbb3a6b",
        "source_format": SR_LEGACY_CSV_SOURCE_FORMAT,
        "archive_sha256": SR_LEGACY_ARCHIVE_SHA256,
        "method_limit": "The record does not specify its cooking method.",
    },
}
PINNED_RAW_FDC_SNAPSHOTS = {
    "docs/qa/evidence/m2-raw-broccoli-fdc-321900-foundation-2021-04-20261207.json": {
        "fdc_id": 321900,
        "sha256": "ecd8183865bcb2242c2a580b170030ebcf3175ebf257b748cac3af0ef79e67cf",
        "ingredient": "broccoli",
        "identity_mode": "description_category_only",
        "source_format": FOUNDATION_CSV_SOURCE_FORMAT,
        "archive_sha256": FOUNDATION_ARCHIVE_SHA256,
        "supporting_archive_sha256": FOUNDATION_SUPPORTING_ARCHIVE_SHA256,
        "raw_description": "Broccoli, raw",
        "cooked_description": "Broccoli, cooked, boiled, drained, without salt",
        "category": "Vegetables and Vegetable Products",
    },
    "docs/qa/evidence/m2-raw-millet-fdc-169702-20261207.json": {
        "fdc_id": 169702,
        "sha256": "54eb5ecae1a5066c32563cc46cd3e873fd9dfba62f65e3a546d78d716ccdc2dc",
        "ingredient": "millet",
        "species": "Poaceae",
        "category": "millet seed",
    },
    "docs/qa/evidence/m2-raw-buckwheat-fdc-170685-20261207.json": {
        "fdc_id": 170685,
        "sha256": "f830bd3b2ebb5faa3a71a560a9638300fe5094a80a2b3eefa304c8814eeb2a3a",
        "ingredient": "buckwheat",
        "species": "Fagopyrum esculentum",
        "category": "buckwheat groat",
    },
    "docs/qa/evidence/m2-raw-chicken-fdc-2646170-20261207.json": {
        "fdc_id": 2646170,
        "sha256": "fcdc3712c2fa07a2b099e50fcfa1a0beb9c7cf97f97f9d305308e61b76e90e15",
        "ingredient": "chicken",
        "identity_mode": "description_and_category",
        "raw_description": "Chicken, breast, boneless, skinless, raw",
        "category": "Poultry Products",
        "cooked_species": "Gallus gallus",
        "cooked_category": "piece of chicken breast (skinless)",
    },
    "docs/qa/evidence/m2-raw-rice-fdc-2512381-20261207.json": {
        "fdc_id": 2512381,
        "sha256": "03981c9b59688db0935f90fd4901ad6777b501f339a3a49b6a507699d518d4a4",
        "ingredient": "rice",
        "identity_mode": "food_group_and_taxon_pair",
        "raw_description": "Rice, white, long grain, unenriched, raw",
        "cooked_description": "Rice, white, long-grain, regular, unenriched, cooked without salt",
        "food_group": "Cereal Grains and Pasta",
        "taxon": "http://purl.obolibrary.org/obo/NCBITaxon_4530",
        "raw_category": "long-grain white rice (uncooked)",
        "cooked_category": "long-grain white rice (cooked)",
    },
    "docs/qa/evidence/m2-raw-salmon-fdc-2684441-20261207.json": {
        "fdc_id": 2684441,
        "sha256": "f1d89588dba2edc25d7f7a538aace870fc424147dc95dc1a07c2e73e16f28141",
        "ingredient": "salmon",
        "identity_mode": "description_food_group_and_raw_taxon",
        "raw_description": "Fish, salmon, Atlantic, farm raised, raw",
        "cooked_description": "Fish, salmon, Atlantic, farmed, cooked, dry heat",
        "food_group": "Finfish and Shellfish Products",
        "raw_taxon": "http://purl.obolibrary.org/obo/NCBITaxon_8030",
        "raw_category": "atlantic salmon (raw)",
    },
    "docs/qa/evidence/m2-raw-pork-fdc-167818-sr-legacy-201804-20261207.json": {
        "fdc_id": 167818,
        "sha256": "6d6921b3e9f1873f59b51f5983edc960043b5fe67ab5dfb8b66baf6d21a4cb99",
        "ingredient": "pork",
        "identity_mode": "description_category_and_ndb_pair",
        "source_format": SR_LEGACY_CSV_SOURCE_FORMAT,
        "archive_sha256": SR_LEGACY_ARCHIVE_SHA256,
        "raw_description": "Pork, fresh, loin, whole, separable lean and fat, raw",
        "cooked_description": "Pork, fresh, loin, whole, separable lean and fat, cooked, braised",
        "category": "Pork Products",
        "raw_ndb_number": 10020,
        "cooked_ndb_number": 10021,
    },
    "docs/qa/evidence/m2-raw-pasta-fdc-168927-sr-legacy-201804-20261207.json": {
        "fdc_id": 168927,
        "sha256": "7117aca34e4e676c2b1f5393a852838f469cc25f0ffe4bbdc61fce7ed05fd5c7",
        "ingredient": "pasta",
        "identity_mode": "description_category_and_ndb_pair",
        "source_format": SR_LEGACY_CSV_SOURCE_FORMAT,
        "archive_sha256": SR_LEGACY_ARCHIVE_SHA256,
        "raw_description": "Pasta, dry, unenriched",
        "cooked_description": "Pasta, cooked, unenriched, without added salt",
        "category": "Cereal Grains and Pasta",
        "raw_ndb_number": 20420,
        "cooked_ndb_number": 20421,
    },
    "docs/qa/evidence/m2-raw-potato-fdc-170026-sr-legacy-201804-20261207.json": {
        "fdc_id": 170026,
        "sha256": "d045dcb2749c77ce6ca2ccc6cb55bf5397b3c8dfc96386632f46452b0f4f777f",
        "ingredient": "potato",
        "identity_mode": "description_category_and_ndb_pair",
        "source_format": SR_LEGACY_CSV_SOURCE_FORMAT,
        "archive_sha256": SR_LEGACY_ARCHIVE_SHA256,
        "raw_description": "Potatoes, flesh and skin, raw",
        "cooked_description": "Potatoes, baked, flesh and skin, without salt",
        "category": "Vegetables and Vegetable Products",
        "raw_ndb_number": 11352,
        "cooked_ndb_number": 11674,
    },
}
REQUIRED_COMPONENTS = {
    ("cur_pork_buckwheat", "buckwheat"),
    ("cur_salmon_tomato_millet_bake", "millet"),
    ("cur_chicken_rice_soup", "chicken"),
    ("cur_beef_zucchini_rice", "rice"),
    ("cur_salmon_tomato_millet_bake", "salmon"),
    ("cur_pork_buckwheat", "pork"),
    ("cur_mushroom_pasta", "pasta"),
    ("cur_baked_potato_cottage_cucumber", "potato"),
    ("cur_broccoli_cheese_pasta_sauce", "broccoli"),
}
PINNED_YIELD_EVIDENCE = {
    ("cur_mushroom_pasta", "pasta"): {
        "source_url": "https://doi.org/10.3389/frfst.2024.1416654",
        "factor": 2.45,
        "source_value": 2.45,
        "unit": "RATIO",
        "steps": {1},
        "source_fact_sha256": "2459133fe91eccfa6745de444c27a10bcca58ccbfa1437d8966be4123399af26",
    },
    ("cur_pork_buckwheat", "pork"): {
        "source_url": "https://digitalcommons.unl.edu/coopext_swine/192",
        "factor": 0.712,
        "source_value": 71.2,
        "unit": "PERCENT",
        "steps": {4},
        "source_fact_sha256": "4ebd1f6241df70fab0fd439bd8a4e7f405e881c1585b39af7b670c2024764107",
    },
    ("cur_pork_buckwheat", "buckwheat"): {
        "source_url": "https://ageconsearch.umn.edu/record/257642/files/18-6-Korzeniowska.pdf",
        "factor": 2.65,
        "source_value": 2.65,
        "unit": "RATIO",
        "steps": {1},
        "source_fact_sha256": "3f6af529ef555b372016278f2331098c3d9f986485141513e7e700680023ea98",
    },
    ("cur_salmon_tomato_millet_bake", "millet"): {
        "source_url": "https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
        "factor": 2.4,
        "source_value": 2.4,
        "unit": "RATIO",
        "steps": {1},
        "source_fact_sha256": "0855408890d86f7d60f943c3a78f2225a942ba22482a7bb234466d1a7fef14f8",
    },
    ("cur_chicken_rice_soup", "chicken"): {
        "source_url": "https://doi.org/10.3390/su12187606",
        "factor": 0.6949,
        "source_value": 69.49,
        "unit": "PERCENT",
        "steps": {2, 3, 4},
        "source_fact_sha256": "f7285a59a25c2ac46593795f2116ff98864e43507f880734ef799695cbd83830",
    },
    ("cur_beef_zucchini_rice", "rice"): {
        "source_url": "https://doi.org/10.1016/j.afres.2026.102104",
        "factor": 3.01,
        "source_value": 3.01,
        "unit": "RATIO",
        "steps": {1},
        "source_fact_sha256": "48b6b8cdb85778f0c7c58cbf033de4439fb0ea9105b0fc3ffca2c04145fa2e64",
    },
    ("cur_salmon_tomato_millet_bake", "salmon"): {
        "source_url": "https://doi.org/10.3390/molecules25235661",
        "factor": 0.884,
        "source_value": 88.4,
        "unit": "PERCENT",
        "steps": {3},
        "source_fact_sha256": "dd8056f3f3d3b7130276d72c2571901c24d2b37813e5a1cebe922bb4887aa1dc",
    },
    ("cur_baked_potato_cottage_cucumber", "potato"): {
        "source_url": "https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
        "factor": 0.81,
        "source_value": 0.81,
        "unit": "RATIO",
        "steps": {1, 2},
        "source_fact_sha256": "f32fb8362dcaf276098aefd84a5196653c36b377a90f6a38452f200c541fa727",
    },
    ("cur_broccoli_cheese_pasta_sauce", "broccoli"): {
        "source_url": "https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
        "factor": 1.11,
        "source_value": 1.11,
        "unit": "RATIO",
        "steps": {2},
        "source_fact_sha256": "b7af2d420b58ff4fc2bacf7d833771407ad24f0bb84f4fa34fab2aa0ede4746c",
    },
}
FDC_NUTRIENTS = (
    ("kcal", "Energy", "kcal"),
    ("protein", "Protein", "g"),
    ("fat", "Total lipid (fat)", "g"),
    ("carbs", "Carbohydrate, by difference", "g"),
)
FACT_NUTRIENTS = FDC_NUTRIENTS + (("water", "Water", "g"),)
NUMBER = r"(?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?"
COMPONENT_EVIDENCE = re.compile(
    rf"^(?P<ingredient>[a-z0-9_]+):steps=\[(?P<steps>[0-9, ]*)\]:"
    rf"per100g=Nutrition\(kcal=(?P<kcal>[^,]+), protein=(?P<protein>[^,]+), "
    rf"fat=(?P<fat>[^,]+), carbs=(?P<carbs>[^)]+)\); "
    rf"(?P<source>https://[^;\s]+); (?P<locator>.*?); "
    rf"state=(?P<state>.*?); applicability=(?P<applicability>.*?); "
    rf"captured_fact=(?P<captured_fact>.*); "
    rf"fact_sha256=(?P<fact_sha>[0-9a-fA-F]{{64}})$"
)
COMPONENT_ESTIMATE = re.compile(
    rf"^(?P<ingredient>[a-z0-9_]+):estimated_component_g=(?P<grams>{NUMBER}); "
    rf"component_kcal=(?P<kcal>{NUMBER}); "
    rf"component_protein_g=(?P<protein>{NUMBER}); "
    rf"component_fat_g=(?P<fat>{NUMBER}); "
    rf"component_carbs_g=(?P<carbs>{NUMBER})$"
)
YIELD_HEADER = re.compile(
    rf"^(?P<ingredient>[a-z0-9_]+):steps=\[(?P<steps>[0-9, ]*)\]:"
    rf"(?P<factor_type>[A-Z_]+)=(?P<factor>{NUMBER}); "
    rf"source_value=(?P<source_value>{NUMBER}) (?P<unit>RATIO|PERCENT);"
)
YIELD_FACT = re.compile(
    r"; captured_fact=(?P<fact>.*); fact_sha256=(?P<sha>[0-9a-fA-F]{64})$"
)
YIELD_SOURCE = re.compile(r"^\s*(?P<source>https://[^;\s]+);")
RAW_INGREDIENT = re.compile(
    r"(?P<ingredient>[a-z0-9_]+):(?P<grams>[1-9][0-9]*)g "
    r"\([^;]+; [^;]+; (?P<source>https://[^\s)]+)\)"
)
FDC_LOCATOR = re.compile(r"downloaded record snapshot: (?P<path>docs/qa/evidence/[A-Za-z0-9._/-]+\.json)")
FACT_VALUE = re.compile(rf"(?P<value>{NUMBER})")


def finite_number(value):
    try:
        parsed = float(value)
    except (TypeError, ValueError):
        return None
    return parsed if math.isfinite(parsed) and parsed >= 0 else None


def integer_or_none(value):
    if value in (None, ""):
        return None
    try:
        return int(value)
    except (TypeError, ValueError):
        return -1


def parse_steps(value):
    if not value.strip():
        return set()
    try:
        steps = [int(part.strip()) for part in value.split(",") if part.strip()]
    except ValueError:
        return set()
    return set(steps) if steps and all(step > 0 for step in steps) and len(set(steps)) == len(steps) else set()


def parse_component_evidence(value):
    if not value.strip():
        return []
    parsed = []
    for entry in value.split(" | "):
        match = COMPONENT_EVIDENCE.fullmatch(entry.strip())
        if not match:
            raise ValueError("COOKED_COMPONENT_EVIDENCE_MALFORMED")
        item = match.groupdict()
        item["steps"] = parse_steps(item["steps"])
        item["nutrition"] = {
            name: finite_number(item[name])
            for name in ("kcal", "protein", "fat", "carbs")
        }
        if not item["steps"] or any(number is None for number in item["nutrition"].values()):
            raise ValueError("COOKED_COMPONENT_EVIDENCE_INVALID_VALUES")
        parsed.append(item)
    return parsed


def parse_component_estimates(value):
    if not value.strip():
        return {}
    estimates = {}
    for entry in value.split(" | "):
        match = COMPONENT_ESTIMATE.fullmatch(entry.strip())
        if not match:
            raise ValueError("COOKED_COMPONENT_ESTIMATE_MALFORMED")
        item = match.groupdict()
        if item["ingredient"] in estimates:
            raise ValueError("COOKED_COMPONENT_ESTIMATE_DUPLICATE")
        item["values"] = {key: finite_number(item[key]) for key in ("grams", "kcal", "protein", "fat", "carbs")}
        if any(number is None for number in item["values"].values()):
            raise ValueError("COOKED_COMPONENT_ESTIMATE_INVALID_VALUES")
        estimates[item["ingredient"]] = item["values"]
    return estimates


def parse_yield_evidence(value, ingredient):
    matches = []
    if not value.strip():
        return None
    for entry in value.split(" | "):
        header = YIELD_HEADER.match(entry.strip())
        if not header:
            continue
        item = header.groupdict()
        if item["ingredient"] != ingredient:
            continue
        item["steps"] = parse_steps(item["steps"])
        item["factor"] = finite_number(item["factor"])
        item["source_value"] = finite_number(item["source_value"])
        item["tail"] = entry.strip()[header.end():]
        matches.append(item)
    if len(matches) != 1:
        return None
    factor = matches[0]
    fact = YIELD_FACT.search(factor["tail"])
    if fact is None:
        return None
    factor["source_fact"] = fact.group("fact")
    factor["source_fact_sha256"] = fact.group("sha").lower()
    source = YIELD_SOURCE.match(factor["tail"])
    factor["source_url"] = source.group("source") if source else None
    return factor


def parse_raw_ingredient_weights(value):
    weights = {}
    for match in RAW_INGREDIENT.finditer(value):
        ingredient = match.group("ingredient")
        if ingredient in weights:
            raise ValueError("RAW_INGREDIENT_DUPLICATE")
        weights[ingredient] = {
            "grams": int(match.group("grams")),
            "source": match.group("source"),
        }
    return weights


def _fdc_id_from_url(value):
    parsed = urlparse(value)
    if parsed.scheme != "https" or parsed.hostname != "fdc.nal.usda.gov":
        return None
    match = re.fullmatch(r"/food-details/(\d+)/nutrients", parsed.path)
    return int(match.group(1)) if match else None


def _snapshot_from_locator(locator, repo_root):
    match = FDC_LOCATOR.search(locator)
    if match is None:
        raise ValueError("FDC_SNAPSHOT_LOCATOR_MISSING")
    relative = match.group("path")
    pin = PINNED_FDC_SNAPSHOTS.get(relative)
    if pin is None:
        raise ValueError("FDC_SNAPSHOT_NOT_PINNED")
    root = Path(repo_root).resolve()
    path = (root / relative).resolve()
    if root not in path.parents:
        raise ValueError("FDC_SNAPSHOT_PATH_OUTSIDE_REPOSITORY")
    if not path.is_file():
        raise ValueError("FDC_SNAPSHOT_FILE_MISSING")
    raw_bytes = path.read_bytes()
    actual_sha = hashlib.sha256(raw_bytes).hexdigest()
    if actual_sha != pin["sha256"]:
        raise ValueError("FDC_SNAPSHOT_SHA256_MISMATCH")
    record = json.loads(raw_bytes)
    if record.get("fdcId") != pin["fdc_id"]:
        raise ValueError("FDC_SNAPSHOT_ID_MISMATCH")
    _validate_fdc_archive_snapshot(record, pin)
    return record, relative, actual_sha


def _snapshot_by_pin(relative, repo_root, pins):
    pin = pins.get(relative)
    if pin is None:
        raise ValueError("FDC_SNAPSHOT_NOT_PINNED")
    root = Path(repo_root).resolve()
    path = (root / relative).resolve()
    if root not in path.parents:
        raise ValueError("FDC_SNAPSHOT_PATH_OUTSIDE_REPOSITORY")
    if not path.is_file():
        raise ValueError("FDC_SNAPSHOT_FILE_MISSING")
    raw_bytes = path.read_bytes()
    actual_sha = hashlib.sha256(raw_bytes).hexdigest()
    if actual_sha != pin["sha256"]:
        raise ValueError("FDC_SNAPSHOT_SHA256_MISMATCH")
    record = json.loads(raw_bytes)
    if record.get("fdcId") != pin["fdc_id"]:
        raise ValueError("FDC_SNAPSHOT_ID_MISMATCH")
    _validate_fdc_archive_snapshot(record, pin)
    return record, actual_sha


def _food_attribute(record, name):
    attributes = list(record.get("foodAttributes") or [])
    for attribute_type in record.get("foodAttributeTypes") or []:
        attributes.extend(attribute_type.get("foodAttributes") or [])
    values = {attribute.get("value") for attribute in attributes
              if attribute.get("name") == name and isinstance(attribute.get("value"), str)}
    return next(iter(values)) if len(values) == 1 else None


def _foodon_name(record):
    return (_food_attribute(record, "FoodOn Ontology Name #1 For FDC Item") or
            _food_attribute(record, "FoodOn Ontology Name For FDC Item"))


def _nutrient_unit(item):
    nutrient = item.get("nutrient") or {}
    return nutrient.get("unitName") or (nutrient.get("nutrientUnit") or {}).get("name")


def _nutrient_amount(item):
    if "amount" in item:
        return finite_number(item.get("amount"))
    return finite_number(item.get("value"))


def _food_group(record):
    return (record.get("foodCategory") or record.get("foodGroup") or {}).get("description")


def _validate_fdc_archive_snapshot(record, pin):
    source_format = record.get("sourceFormat")
    expected_format = pin.get("source_format")
    if expected_format is None:
        if source_format is not None:
            raise ValueError("FDC_ARCHIVE_SOURCE_FORMAT_MISMATCH")
        return
    if source_format != expected_format:
        raise ValueError("FDC_ARCHIVE_SOURCE_FORMAT_MISMATCH")
    if source_format == SR_LEGACY_CSV_SOURCE_FORMAT:
        _validate_sr_legacy_archive_snapshot(record, pin)
    elif source_format == FOUNDATION_CSV_SOURCE_FORMAT:
        _validate_foundation_archive_snapshot(record, pin)
    else:
        raise ValueError("FDC_ARCHIVE_SOURCE_FORMAT_UNSUPPORTED")


def _validate_sr_legacy_archive_snapshot(record, pin):
    source_format = record.get("sourceFormat")
    expected_format = pin.get("source_format")
    if expected_format is None:
        if source_format is not None:
            raise ValueError("FDC_SR_LEGACY_SOURCE_FORMAT_MISMATCH")
        return
    if source_format != expected_format:
        raise ValueError("FDC_SR_LEGACY_SOURCE_FORMAT_MISMATCH")

    archive = record.get("sourceArchive") or {}
    if (archive.get("publisher") != "USDA FoodData Central" or
            archive.get("release") != "SR Legacy CSV 2018-04" or
            archive.get("archiveUrl") != SR_LEGACY_ARCHIVE_URL or
            archive.get("archiveSha256") != SR_LEGACY_ARCHIVE_SHA256 or
            archive.get("archiveSha256") != pin.get("archive_sha256") or
            archive.get("archiveMemberPrefix") != "FoodData_Central_sr_legacy_food_csv_2018-04/" or
            archive.get("downloadPage") != "https://fdc.nal.usda.gov/download-datasets/"):
        raise ValueError("FDC_SR_LEGACY_ARCHIVE_PROVENANCE_MISMATCH")

    food_row = record.get("foodRow") or {}
    legacy_row = record.get("srLegacyFoodRow") or {}
    category_row = record.get("foodCategoryRow") or {}
    category = record.get("foodCategory") or {}
    fdc_id_text = str(record.get("fdcId"))
    if (str(food_row.get("fdc_id")) != fdc_id_text or
            food_row.get("data_type") != "sr_legacy_food" or
            record.get("dataType") != "SR Legacy" or
            record.get("description") != food_row.get("description") or
            record.get("publicationDate") != "4/1/2019" or
            food_row.get("publication_date") != "2019-04-01" or
            str(legacy_row.get("fdc_id")) != fdc_id_text or
            int(record.get("ndbNumber", -1)) != int(legacy_row.get("NDB_number", -2)) or
            str(category_row.get("id")) != str(food_row.get("food_category_id")) or
            str(category.get("id")) != str(category_row.get("id")) or
            category.get("description") != category_row.get("description")):
        raise ValueError("FDC_SR_LEGACY_FOOD_ROW_MISMATCH")

    expected_nutrients = {name: unit for _, name, unit in FACT_NUTRIENTS}
    nutrient_rows = record.get("foodNutrients")
    if not isinstance(nutrient_rows, list):
        raise ValueError("FDC_SR_LEGACY_NUTRIENTS_MISSING")
    seen = set()
    for item in nutrient_rows:
        source_row = item.get("sourceRow") or {}
        nutrient_row = item.get("nutrientLookupRow") or {}
        derivation_row = item.get("derivationLookupRow")
        nutrient = item.get("nutrient") or {}
        nutrient_id = str(source_row.get("nutrient_id"))
        if (str(source_row.get("fdc_id")) != fdc_id_text or
                str(nutrient_row.get("id")) != nutrient_id or
                str(item.get("foodNutrientId")) != str(source_row.get("id")) or
                nutrient.get("id") != int(nutrient_id) or
                nutrient.get("name") != nutrient_row.get("name") or
                nutrient.get("unitName") != ("kcal" if nutrient_row.get("unit_name") == "KCAL" else "g") or
                finite_number(item.get("amount")) != finite_number(source_row.get("amount")) or
                item.get("dataPoints") != int(source_row.get("data_points", -1)) or
                item.get("derivationId") != (int(source_row["derivation_id"]) if source_row.get("derivation_id") else None) or
                (derivation_row or {}).get("id") != (source_row.get("derivation_id") or None)):
            raise ValueError("FDC_SR_LEGACY_NUTRIENT_ROW_MISMATCH")
        if nutrient_id in seen:
            raise ValueError("FDC_SR_LEGACY_NUTRIENT_DUPLICATE")
        seen.add(nutrient_id)
    for name, _ in expected_nutrients.items():
        matches = [item for item in nutrient_rows
                   if (item.get("nutrient") or {}).get("name") == name]
        if len(matches) != 1:
            raise ValueError("FDC_SR_LEGACY_NUTRIENT_MISSING_OR_DUPLICATE")


def _validate_foundation_archive_snapshot(record, pin):
    archive = record.get("sourceArchive") or {}
    if (archive.get("publisher") != "USDA FoodData Central" or
            archive.get("release") != "Foundation Foods CSV 2021-04-28" or
            archive.get("archiveUrl") != FOUNDATION_ARCHIVE_URL or
            archive.get("archiveSha256") != FOUNDATION_ARCHIVE_SHA256 or
            archive.get("archiveSha256") != pin.get("archive_sha256") or
            archive.get("archiveMember") != "food.csv; food_nutrient.csv" or
            archive.get("supportingArchiveUrl") != FOUNDATION_SUPPORTING_ARCHIVE_URL or
            archive.get("supportingArchiveSha256") != FOUNDATION_SUPPORTING_ARCHIVE_SHA256 or
            archive.get("supportingArchiveSha256") != pin.get("supporting_archive_sha256") or
            archive.get("supportingArchiveMembers") != "food_category.csv; nutrient.csv; food_nutrient_derivation.csv" or
            archive.get("downloadPage") != "https://fdc.nal.usda.gov/download-datasets/"):
        raise ValueError("FDC_FOUNDATION_ARCHIVE_PROVENANCE_MISMATCH")

    food_row = record.get("foodRow") or {}
    category_row = record.get("foodCategoryRow") or {}
    category = record.get("foodCategory") or {}
    fdc_id_text = str(record.get("fdcId"))
    if (str(food_row.get("fdc_id")) != fdc_id_text or
            food_row.get("data_type") != "foundation_food" or
            record.get("dataType") != "Foundation" or
            record.get("description") != food_row.get("description") or
            record.get("publicationDate") != "4/1/2019" or
            food_row.get("publication_date") != "2019-04-01" or
            str(category_row.get("id")) != str(food_row.get("food_category_id")) or
            str(category.get("id")) != str(category_row.get("id")) or
            category.get("code") != category_row.get("code") or
            category.get("description") != category_row.get("description")):
        raise ValueError("FDC_FOUNDATION_FOOD_ROW_MISMATCH")

    expected_nutrients = {name: unit for _, name, unit in FACT_NUTRIENTS}
    nutrient_rows = record.get("foodNutrients")
    if not isinstance(nutrient_rows, list):
        raise ValueError("FDC_FOUNDATION_NUTRIENTS_MISSING")
    seen = set()
    for item in nutrient_rows:
        source_row = item.get("sourceRow") or {}
        nutrient_row = item.get("nutrientLookupRow") or {}
        derivation_row = item.get("derivationLookupRow")
        nutrient = item.get("nutrient") or {}
        nutrient_id = str(source_row.get("nutrient_id"))
        source_points = integer_or_none(source_row.get("data_points"))
        derivation_id = integer_or_none(source_row.get("derivation_id"))
        expected_unit = "kcal" if nutrient_row.get("unit_name") == "KCAL" else "g"
        if (str(source_row.get("fdc_id")) != fdc_id_text or
                str(nutrient_row.get("id")) != nutrient_id or
                str(item.get("foodNutrientId")) != str(source_row.get("id")) or
                nutrient.get("id") != int(nutrient_id) or
                nutrient.get("name") != nutrient_row.get("name") or
                nutrient.get("unitName") != expected_unit or
                finite_number(item.get("amount")) != finite_number(source_row.get("amount")) or
                item.get("dataPoints") != source_points or
                item.get("derivationId") != derivation_id or
                (derivation_row or {}).get("id") != (str(derivation_id) if derivation_id is not None else None)):
            raise ValueError("FDC_FOUNDATION_NUTRIENT_ROW_MISMATCH")
        if nutrient_id in seen:
            raise ValueError("FDC_FOUNDATION_NUTRIENT_DUPLICATE")
        seen.add(nutrient_id)
    for name, _ in expected_nutrients.items():
        matches = [item for item in nutrient_rows
                   if (item.get("nutrient") or {}).get("name") == name]
        if len(matches) != 1:
            raise ValueError("FDC_FOUNDATION_NUTRIENT_MISSING_OR_DUPLICATE")


def _fdc_record_type(record):
    return record.get("dataType") or record.get("foodType")


def _fdc_per_100g(record):
    values = {}
    nutrients = record.get("foodNutrients")
    if not isinstance(nutrients, list):
        raise ValueError("FDC_NUTRIENTS_MISSING")
    for target, nutrient_name, expected_unit in FDC_NUTRIENTS:
        matches = []
        for item in nutrients:
            nutrient = item.get("nutrient") or {}
            if nutrient.get("name") == nutrient_name and _nutrient_unit(item) == expected_unit:
                amount = _nutrient_amount(item)
                if amount is not None:
                    matches.append(amount)
        if len(matches) != 1:
            raise ValueError(f"FDC_NUTRIENT_MISSING_OR_DUPLICATE:{target}")
        values[target] = matches[0]
    return values


def _fact_snapshot_matches(text, fdc_id, record, method_limit):
    if (_fdc_record_type(record) != "SR Legacy" or f"FDC {fdc_id}" not in text or
            record.get("description", "") not in text or
            "SR Legacy" not in text or method_limit.lower() not in text.lower()):
        return False
    try:
        published = datetime.strptime(
            record.get("publicationDate") or record["lastUpdated"], "%m/%d/%Y"
        ).strftime("%Y-%m-%d")
    except (KeyError, TypeError, ValueError):
        return False
    if f"published {published}" not in text:
        return False
    csv_archive = record.get("sourceFormat") == SR_LEGACY_CSV_SOURCE_FORMAT
    if csv_archive and (
            "USDA FoodData Central SR Legacy CSV archive release 2018-04" not in text or
            f"NDB {record.get('ndbNumber')}" not in text):
        return False
    labels = {
        "kcal": r"energy",
        "protein": r"protein",
        "fat": r"total lipid",
        "carbs": r"carbohydrate by difference",
        "water": r"water",
    }
    specs = {target: (name, unit) for target, name, unit in FACT_NUTRIENTS}
    nutrient_entries = record.get("foodNutrients") or []
    for key, label in labels.items():
        nutrient_name, unit = specs[key]
        matches = [item for item in nutrient_entries
                   if (item.get("nutrient") or {}).get("name") == nutrient_name and
                   _nutrient_unit(item) == unit]
        if len(matches) != 1:
            return False
        item = matches[0]
        value = _nutrient_amount(item)
        points = item.get("dataPoints")
        if value is None or not isinstance(points, int):
            return False
        match = re.search(
            label + r"\s+" + FACT_VALUE.pattern + r"\s+" + re.escape(unit) + r"\s*\(([^)]*)\)",
            text, flags=re.IGNORECASE
        )
        if match is None or abs(float(match.group("value")) - value) > TOLERANCE:
            return False
        qualifier = match.group(2).strip().lower()
        if csv_archive:
            source_row = item.get("sourceRow") or {}
            derivation_id = source_row.get("derivation_id") or "blank"
            expected_qualifier = (
                f"row {source_row.get('id')}; "
                f"dp={source_row.get('data_points')}; d={derivation_id}"
            ).lower()
            if qualifier != expected_qualifier:
                return False
            continue
        derivation = (item.get("foodNutrientDerivation") or {}).get("description")
        if points == 0:
            if derivation in {"Calculated", "Imputed"}:
                expected_qualifier = "calculated/imputed, 0 data points"
            elif isinstance(derivation, str) and derivation.lower().startswith("assumed zero"):
                expected_qualifier = "assumed zero, 0 data points"
            else:
                return False
            if qualifier != expected_qualifier:
                return False
        else:
            noun = "point" if points == 1 else "points"
            if qualifier != f"{points} {noun}":
                return False
    return True


def _audit_one_component(row, component, estimate, repo_root):
    issues = []
    ingredient = component["ingredient"]
    fdc_id = _fdc_id_from_url(component["source"])
    locator_match = FDC_LOCATOR.search(component["locator"])
    if fdc_id is None or locator_match is None:
        return {"recipe_id": row["recipe_id"], "ingredient_id": ingredient, "status": "FAIL",
                "issues": ["COOKED_COMPONENT_FDC_SOURCE_INVALID"]}

    try:
        record, snapshot_path, snapshot_sha = _snapshot_from_locator(component["locator"], repo_root)
        raw_fdc_id = record["fdcId"]
        raw_id_expected = PINNED_FDC_SNAPSHOTS[snapshot_path]["fdc_id"]
        if fdc_id != raw_fdc_id or fdc_id != raw_id_expected:
            issues.append("COOKED_COMPONENT_FDC_ID_MISMATCH")
        source_nutrients = _fdc_per_100g(record)
    except (OSError, ValueError, KeyError, json.JSONDecodeError) as error:
        return {"recipe_id": row["recipe_id"], "ingredient_id": ingredient, "status": "FAIL",
                "issues": [str(error)]}

    if hashlib.sha256(component["captured_fact"].encode("utf-8")).hexdigest() != component["fact_sha"].lower():
        issues.append("COOKED_COMPONENT_FACT_SHA256_MISMATCH")
    if not _fact_snapshot_matches(
        component["captured_fact"], fdc_id, record,
        PINNED_FDC_SNAPSHOTS[snapshot_path]["method_limit"]
    ):
        issues.append("COOKED_COMPONENT_CAPTURED_FACT_MISMATCH")
    for key, source_value in source_nutrients.items():
        if abs(component["nutrition"][key] - source_value) > TOLERANCE:
            issues.append(f"COOKED_COMPONENT_PER100G_{key.upper()}_MISMATCH")

    try:
        raw_weights = parse_raw_ingredient_weights(row["raw_ingredient_weights_and_source_references"])
    except ValueError as error:
        raw_weights = {}
        issues.append(str(error))
    raw_entry = raw_weights.get(ingredient)
    raw_grams = raw_entry["grams"] if raw_entry else None
    raw_fdc_id = _fdc_id_from_url(raw_entry["source"]) if raw_entry else None
    raw_pin_items = [(path, pin) for path, pin in PINNED_RAW_FDC_SNAPSHOTS.items()
                     if pin["ingredient"] == ingredient]
    raw_snapshot_path = None
    raw_snapshot_sha = None
    raw_record = {}
    raw_species = None
    raw_category = None
    cooked_species = None
    cooked_foodon_category = None
    raw_taxon = None
    cooked_taxon = None
    if len(raw_pin_items) != 1:
        issues.append("RAW_INGREDIENT_FDC_PIN_MISSING_OR_DUPLICATE")
    else:
        raw_snapshot_path, raw_pin = raw_pin_items[0]
        if raw_fdc_id != raw_pin["fdc_id"]:
            issues.append("RAW_INGREDIENT_FDC_ID_MISMATCH")
        try:
            raw_record, raw_snapshot_sha = _snapshot_by_pin(
                raw_snapshot_path, repo_root, PINNED_RAW_FDC_SNAPSHOTS
            )
            raw_species = _food_attribute(raw_record, "Scientific Name")
            raw_foodon_category = _foodon_name(raw_record)
            cooked_species = _food_attribute(record, "Scientific Name")
            cooked_foodon_category = _foodon_name(record)
            identity_mode = raw_pin.get("identity_mode")
            if identity_mode == "description_and_category":
                raw_food_category = _food_group(raw_record)
                cooked_food_category = _food_group(record)
                if raw_record.get("description") != raw_pin["raw_description"]:
                    issues.append("RAW_FDC_DESCRIPTION_MISMATCH")
                if (raw_food_category != raw_pin["category"] or
                        cooked_food_category != raw_pin["category"]):
                    issues.append("COOKED_AND_RAW_FDC_FOOD_CATEGORY_MISMATCH")
                if cooked_species != raw_pin["cooked_species"]:
                    issues.append("COOKED_FDC_SPECIES_MISMATCH")
                if cooked_foodon_category != raw_pin["cooked_category"]:
                    issues.append("COOKED_FDC_FOODON_CATEGORY_MISMATCH")
                raw_category = raw_food_category
            elif identity_mode == "food_group_and_taxon_pair":
                raw_taxon = _food_attribute(raw_record, "NCBI Taxon")
                cooked_taxon = _food_attribute(record, "NCBI Taxon")
                raw_category = raw_foodon_category
                if raw_record.get("description") != raw_pin["raw_description"]:
                    issues.append("RAW_FDC_DESCRIPTION_MISMATCH")
                if record.get("description") != raw_pin["cooked_description"]:
                    issues.append("COOKED_FDC_DESCRIPTION_MISMATCH")
                if (_food_group(raw_record) != raw_pin["food_group"] or
                        _food_group(record) != raw_pin["food_group"]):
                    issues.append("COOKED_AND_RAW_FDC_FOOD_GROUP_MISMATCH")
                if raw_taxon != raw_pin["taxon"] or cooked_taxon != raw_pin["taxon"]:
                    issues.append("COOKED_AND_RAW_FDC_TAXON_MISMATCH")
                if raw_foodon_category != raw_pin["raw_category"]:
                    issues.append("RAW_FDC_FOODON_CATEGORY_MISMATCH")
                if cooked_foodon_category != raw_pin["cooked_category"]:
                    issues.append("COOKED_FDC_FOODON_CATEGORY_MISMATCH")
            elif identity_mode == "description_food_group_and_raw_taxon":
                raw_taxon = _food_attribute(raw_record, "NCBI Taxon")
                cooked_taxon = _food_attribute(record, "NCBI Taxon")
                raw_category = raw_foodon_category
                if raw_record.get("description") != raw_pin["raw_description"]:
                    issues.append("RAW_FDC_DESCRIPTION_MISMATCH")
                if record.get("description") != raw_pin["cooked_description"]:
                    issues.append("COOKED_FDC_DESCRIPTION_MISMATCH")
                if (_food_group(raw_record) != raw_pin["food_group"] or
                        _food_group(record) != raw_pin["food_group"]):
                    issues.append("COOKED_AND_RAW_FDC_FOOD_GROUP_MISMATCH")
                if raw_taxon != raw_pin["raw_taxon"]:
                    issues.append("RAW_FDC_NCBI_TAXON_MISMATCH")
                if raw_foodon_category != raw_pin["raw_category"]:
                    issues.append("RAW_FDC_FOODON_CATEGORY_MISMATCH")
            elif identity_mode == "description_category_and_ndb_pair":
                raw_category = _food_group(raw_record)
                if (raw_record.get("description") != raw_pin["raw_description"] or
                        record.get("description") != raw_pin["cooked_description"]):
                    issues.append("COOKED_AND_RAW_FDC_DESCRIPTION_MISMATCH")
                if (raw_category != raw_pin["category"] or
                        _food_group(record) != raw_pin["category"]):
                    issues.append("COOKED_AND_RAW_FDC_FOOD_CATEGORY_MISMATCH")
                if (raw_record.get("ndbNumber") != raw_pin["raw_ndb_number"] or
                        record.get("ndbNumber") != raw_pin["cooked_ndb_number"]):
                    issues.append("COOKED_AND_RAW_FDC_NDB_NUMBER_MISMATCH")
            elif identity_mode == "description_category_only":
                raw_category = _food_group(raw_record)
                if raw_record.get("description") != raw_pin["raw_description"]:
                    issues.append("RAW_FDC_DESCRIPTION_MISMATCH")
                if record.get("description") != raw_pin["cooked_description"]:
                    issues.append("COOKED_FDC_DESCRIPTION_MISMATCH")
                if (raw_category != raw_pin["category"] or
                        _food_group(record) != raw_pin["category"]):
                    issues.append("COOKED_AND_RAW_FDC_FOOD_CATEGORY_MISMATCH")
            else:
                raw_category = raw_foodon_category
                if (not raw_species or raw_species != cooked_species or
                        raw_species != raw_pin["species"]):
                    issues.append("COOKED_AND_RAW_FDC_SPECIES_MISMATCH")
                expected_category = raw_pin["category"].lower()
                if (not raw_category or not cooked_foodon_category or
                        not raw_category.lower().startswith(expected_category) or
                        not cooked_foodon_category.lower().startswith(expected_category)):
                    issues.append("COOKED_AND_RAW_FDC_FOOD_CATEGORY_MISMATCH")
        except (OSError, ValueError, KeyError, json.JSONDecodeError) as error:
            raw_snapshot_sha = None
            issues.append(str(error))
    if raw_grams is None:
        issues.append("COOKED_COMPONENT_RAW_INGREDIENT_MISSING")

    yield_evidence = parse_yield_evidence(
        row["published_ingredient_cooking_factor_evidence_optional"], ingredient
    )
    if yield_evidence is None:
        issues.append("COOKED_COMPONENT_YIELD_EVIDENCE_MISSING_OR_DUPLICATE")
    else:
        yield_pin = PINNED_YIELD_EVIDENCE.get((row["recipe_id"], ingredient))
        if yield_pin is None:
            issues.append("COOKED_COMPONENT_YIELD_EVIDENCE_NOT_PINNED")
        else:
            if yield_evidence["source_url"] != yield_pin["source_url"]:
                issues.append("COOKED_COMPONENT_YIELD_SOURCE_URL_MISMATCH")
            if (yield_evidence["factor"] is None or
                    abs(yield_evidence["factor"] - yield_pin["factor"]) > TOLERANCE):
                issues.append("COOKED_COMPONENT_YIELD_FACTOR_PIN_MISMATCH")
            if (yield_evidence["source_value"] is None or
                    abs(yield_evidence["source_value"] - yield_pin["source_value"]) > TOLERANCE or
                    yield_evidence["unit"] != yield_pin["unit"]):
                issues.append("COOKED_COMPONENT_YIELD_SOURCE_VALUE_PIN_MISMATCH")
            if yield_evidence["steps"] != yield_pin["steps"]:
                issues.append("COOKED_COMPONENT_YIELD_PIN_STEP_MISMATCH")
            if yield_evidence["source_fact_sha256"] != yield_pin["source_fact_sha256"]:
                issues.append("COOKED_COMPONENT_YIELD_FACT_PIN_MISMATCH")
        if yield_evidence["factor_type"] != "FINISHED_YIELD":
            issues.append("COOKED_COMPONENT_FACTOR_TYPE_INVALID")
        expected_factor = None
        if yield_evidence["source_value"] is not None:
            if yield_evidence["unit"] == "RATIO":
                expected_factor = yield_evidence["source_value"]
            else:
                expected_factor = yield_evidence["source_value"] / 100.0
        if (yield_evidence["factor"] is None or yield_evidence["source_value"] is None or
                expected_factor is None or
                yield_evidence["factor"] <= 0 or yield_evidence["factor"] > 10 or
                abs(yield_evidence["factor"] - expected_factor) > TOLERANCE):
            issues.append("COOKED_COMPONENT_YIELD_VALUE_INVALID")
        if not valid_https_url(yield_evidence["source_url"]):
            issues.append("COOKED_COMPONENT_YIELD_SOURCE_URL_MISSING")
        if yield_evidence["source_value"] is not None:
            fact_numbers = [float(match.group(0)) for match in re.finditer(NUMBER, yield_evidence["source_fact"])]
            if not any(abs(value - yield_evidence["source_value"]) <= TOLERANCE for value in fact_numbers):
                issues.append("COOKED_COMPONENT_YIELD_VALUE_NOT_IN_CAPTURED_FACT")
        if yield_evidence["steps"] != component["steps"]:
            issues.append("COOKED_COMPONENT_YIELD_STEP_MISMATCH")
        if hashlib.sha256(yield_evidence["source_fact"].encode("utf-8")).hexdigest() != yield_evidence["source_fact_sha256"]:
            issues.append("COOKED_COMPONENT_YIELD_FACT_SHA256_MISMATCH")

    calculated = None
    if raw_grams is not None and yield_evidence is not None and yield_evidence["factor"] is not None:
        component_grams = raw_grams * yield_evidence["factor"]
        calculated = {
            "grams": component_grams,
            "kcal": source_nutrients["kcal"] * component_grams / 100.0,
            "protein": source_nutrients["protein"] * component_grams / 100.0,
            "fat": source_nutrients["fat"] * component_grams / 100.0,
            "carbs": source_nutrients["carbs"] * component_grams / 100.0,
        }
        if estimate is None:
            issues.append("COOKED_COMPONENT_ESTIMATE_MISSING")
        else:
            for key, expected_value in calculated.items():
                if abs(estimate[key] - expected_value) > TOLERANCE:
                    issues.append(f"COOKED_COMPONENT_{key.upper()}_RECALCULATION_MISMATCH")

    return {
        "recipe_id": row["recipe_id"],
        "ingredient_id": ingredient,
        "status": "PASS" if not issues else "FAIL",
        "issues": issues,
        "fdc_id": fdc_id,
        "fdc_snapshot_path": snapshot_path,
        "fdc_snapshot_sha256": snapshot_sha,
        "fdc_source_format": record.get("sourceFormat") or "FDC_JSON_SNAPSHOT",
        "fdc_archive_sha256": (record.get("sourceArchive") or {}).get("archiveSha256"),
        "raw_fdc_id": raw_fdc_id,
        "raw_fdc_snapshot_path": raw_snapshot_path,
        "raw_fdc_snapshot_sha256": raw_snapshot_sha if raw_pin_items else None,
        "raw_fdc_source_format": raw_record.get("sourceFormat") if raw_pin_items else None,
        "raw_fdc_archive_sha256": (raw_record.get("sourceArchive") or {}).get("archiveSha256") if raw_pin_items else None,
        "raw_fdc_species": raw_species,
        "raw_fdc_taxon": raw_taxon,
        "raw_fdc_food_category": raw_category,
        "raw_fdc_food_group": _food_group(raw_record) if raw_pin_items else None,
        "raw_fdc_description": raw_record.get("description") if raw_pin_items and raw_species is None else None,
        "cooked_fdc_description": record.get("description"),
        "cooked_fdc_species": cooked_species if raw_pin_items else _food_attribute(record, "Scientific Name"),
        "cooked_fdc_taxon": cooked_taxon,
        "raw_fdc_ndb_number": raw_record.get("ndbNumber") if raw_pin_items else None,
        "cooked_fdc_ndb_number": record.get("ndbNumber"),
        "cooked_fdc_food_category": cooked_foodon_category if raw_pin_items else _foodon_name(record),
        "cooked_fdc_food_group": _food_group(record) if raw_pin_items else None,
        "raw_component_input_grams": raw_grams,
        "yield_factor": yield_evidence["factor"] if yield_evidence else None,
        "yield_factor_steps": sorted(yield_evidence["steps"]) if yield_evidence else [],
        "source_per100g": source_nutrients,
        "independent_component_calculation": calculated,
        "exported_component_estimate": estimate,
    }


def audit_cooked_component_queue(queue_path, repo_root):
    rows = read_queue(queue_path)
    records = []
    observed_required = set()
    components_checked = 0
    for row in rows:
        try:
            components = parse_component_evidence(
                row["published_cooked_component_nutrition_evidence_optional"]
            )
            estimates = parse_component_estimates(row["estimated_cooked_component_nutrition_optional"])
        except ValueError as error:
            records.append({"recipe_id": row["recipe_id"], "status": "FAIL", "issues": [str(error)]})
            continue
        component_ids = [item["ingredient"] for item in components]
        if len(component_ids) != len(set(component_ids)):
            records.append({"recipe_id": row["recipe_id"], "status": "FAIL",
                            "issues": ["COOKED_COMPONENT_EVIDENCE_DUPLICATE"]})
            continue
        estimates_by_id = estimates
        for ingredient, estimate in estimates_by_id.items():
            if ingredient not in component_ids:
                records.append({"recipe_id": row["recipe_id"], "ingredient_id": ingredient,
                                "status": "FAIL", "issues": ["COOKED_COMPONENT_ESTIMATE_WITHOUT_EVIDENCE"]})
        for component in components:
            ingredient = component["ingredient"]
            estimate = estimates_by_id.get(ingredient)
            record = _audit_one_component(row, component, estimate, repo_root)
            records.append(record)
            components_checked += 1
            observed_required.add((row["recipe_id"], ingredient))

    missing_required = sorted(REQUIRED_COMPONENTS - observed_required)
    for recipe_id, ingredient in missing_required:
        records.append({"recipe_id": recipe_id, "ingredient_id": ingredient,
                        "status": "FAIL", "issues": ["REQUIRED_COOKED_COMPONENT_EVIDENCE_MISSING"]})
    failed = sum(record["status"] != "PASS" for record in records)
    return {
        "status": "PASS_INDEPENDENT_COOKED_COMPONENT_RECALCULATION" if failed == 0 else "FAIL",
        "queue_sha256": hashlib.sha256(Path(queue_path).read_bytes()).hexdigest(),
        "authored_recipe_count": len(rows),
        "cooked_component_records_checked": components_checked,
        "failed_component_or_queue_records": failed,
        "required_component_records_present": len(REQUIRED_COMPONENTS & observed_required),
        "required_component_record_count": len(REQUIRED_COMPONENTS),
        "overall_m2_acceptance": "OPEN_NOT_EVALUATED_BY_THIS_CHECK",
        "scope_limit": (
            "Independently verifies pinned cooked FDC snapshot identity/hash/nutrients, official SR Legacy "
            "CSV archive provenance, Foundation CSV archive provenance when applicable, captured fact hash, "
            "matching ingredient/step yield evidence, and component-only mass/K/P/F/C arithmetic. "
            "It does not certify source-method applicability, full-recipe yield or nutrition, nutrient "
            "retention, retail SKU allergen traces, M3 adequacy/affordability, or overall M2 acceptance."
        ),
        "records": records,
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("documentary_queue", type=Path)
    parser.add_argument("--repo-root", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    report = audit_cooked_component_queue(args.documentary_queue, args.repo_root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(
        f"M2 cooked component audit: {report['cooked_component_records_checked']} records; "
        f"{report['status']}; overall M2 remains OPEN."
    )
    if report["status"] != "PASS_INDEPENDENT_COOKED_COMPONENT_RECALCULATION":
        failed_records = [
            {
                "recipe_id": record.get("recipe_id"),
                "ingredient_id": record.get("ingredient_id"),
                "issues": record.get("issues", []),
            }
            for record in report["records"]
            if record.get("status") != "PASS"
        ]
        print(
            "M2 cooked component audit failures: " +
            json.dumps(failed_records, ensure_ascii=False, sort_keys=True)
        )
        raise SystemExit(1)


if __name__ == "__main__":
    main()
