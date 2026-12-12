import csv
import copy
import hashlib
import json
import shutil
import tempfile
import unittest
from datetime import datetime
from pathlib import Path
from unittest.mock import patch

from m2_cooked_component_nutrition_audit import (
    PINNED_FDC_SNAPSHOTS,
    PINNED_RAW_FDC_SNAPSHOTS,
    PINNED_YIELD_EVIDENCE,
    REQUIRED_COMPONENTS,
    FOUNDATION_ARCHIVE_SHA256,
    FOUNDATION_CSV_SOURCE_FORMAT,
    SR_LEGACY_ARCHIVE_SHA256,
    SR_LEGACY_CSV_SOURCE_FORMAT,
    audit_cooked_component_queue,
)
from m2_documentary_queue_audit import EXPECTED_COLUMNS


ROOT = Path(__file__).resolve().parents[1]
COMPONENT_FIXTURES = (
    {
        "recipe_id": "cur_pork_buckwheat",
        "ingredient": "buckwheat",
        "cooked_path": "docs/qa/evidence/m2-cooked-buckwheat-fdc-170686-20261207.json",
        "raw_path": "docs/qa/evidence/m2-raw-buckwheat-fdc-170685-20261207.json",
        "raw_fdc_id": 170685,
        "raw_state": "Dry buckwheat groat",
        "grams": 80,
        "yield": 2.65,
        "source_value": 2.65,
        "yield_unit": "RATIO",
        "steps": "1",
        "yield_url": "https://ageconsearch.umn.edu/record/257642/files/18-6-Korzeniowska.pdf",
        "yield_fact": (
            "Table 2: 100 g dry whole roasted buckwheat (KL) cooked in 200 mL water "
            "yielded 264.52 g cooked grain (reported yield 2.65×). Method: add to boiling water, "
            "gently boil 7–10 min, then rest off heat 20 min until absorbed. Mean of three trials; no salt."
        ),
    },
    {
        "recipe_id": "cur_pork_buckwheat",
        "ingredient": "pork",
        "cooked_path": "docs/qa/evidence/m2-cooked-pork-fdc-167819-sr-legacy-201804-20261207.json",
        "raw_path": "docs/qa/evidence/m2-raw-pork-fdc-167818-sr-legacy-201804-20261207.json",
        "raw_fdc_id": 167818,
        "raw_state": "Whole pork loin, separable lean and fat, raw",
        "grams": 180,
        "yield": 0.712,
        "source_value": 71.2,
        "yield_unit": "PERCENT",
        "steps": "4",
        "yield_url": "https://digitalcommons.unl.edu/coopext_swine/192",
        "yield_fact": (
            "Hamouz et al. (1996), Table 1, Nebraska Swine Reports 192: boneless Chef's Prime pork "
            "loin roasts trimmed to 1/8-inch fat; covered oven braise at 325°F (163°C) with 1.5 lb "
            "water per 3 lb roast; cooking yield 71.2% ± 2.42 percentage points, least-squares mean "
            "± standard error; four replications. Yield was calculated from raw and cooked roast weights."
        ),
    },
    {
        "recipe_id": "cur_salmon_tomato_millet_bake",
        "ingredient": "millet",
        "cooked_path": "docs/qa/evidence/m2-cooked-millet-fdc-168871-20261207.json",
        "raw_path": "docs/qa/evidence/m2-raw-millet-fdc-169702-20261207.json",
        "raw_fdc_id": 169702,
        "raw_state": "Dry millet seed",
        "grams": 80,
        "yield": 2.4,
        "source_value": 2.4,
        "yield_unit": "RATIO",
        "steps": "1",
        "yield_url": "https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
        "yield_fact": (
            "Bognár (2002), Table 29, PDF p. 38: “Millet (shacked corn), boiled”; TR m.S, "
            "cooking code a; edible-part yield factor 2.40 ± 0.02, n=3. Legend: TR=dried, raw; "
            "a=boil or pressure boil; m.S=with salt and spice. The report defines ± as a confidence "
            "interval at p=0.05 and says yield inputs are ready-to-cook ingredients without boiling water."
        ),
    },
    {
        "recipe_id": "cur_chicken_rice_soup",
        "ingredient": "chicken",
        "cooked_path": "docs/qa/evidence/m2-cooked-chicken-fdc-171478-20261207.json",
        "raw_path": "docs/qa/evidence/m2-raw-chicken-fdc-2646170-20261207.json",
        "raw_fdc_id": 2646170,
        "raw_state": "Raw boneless, skinless chicken breast",
        "grams": 155,
        "yield": 0.6949,
        "source_value": 69.49,
        "yield_unit": "PERCENT",
        "steps": "2, 3, 4",
        "yield_url": "https://doi.org/10.3390/su12187606",
        "yield_fact": (
            "Głuchowski et al. (2020), Table 1: boiled boneless, skinless chicken breast yield 69.49%; "
            "table SEM for the yield row is 0.71. Yield = cooked/raw weight × 100. Methods: 262 ± 10 g "
            "portions in a covered 14 cm pot with 750 mL hot water, until 70 °C core (20 ± 2.5 min). "
            "Yield-specific ± and sample n are not stated."
        ),
    },
    {
        "recipe_id": "cur_beef_zucchini_rice",
        "ingredient": "rice",
        "cooked_path": "docs/qa/evidence/m2-cooked-rice-fdc-169757-20261207.json",
        "raw_path": "docs/qa/evidence/m2-raw-rice-fdc-2512381-20261207.json",
        "raw_fdc_id": 2512381,
        "raw_state": "White long-grain unenriched raw rice",
        "grams": 85,
        "yield": 3.01,
        "source_value": 3.01,
        "yield_unit": "RATIO",
        "steps": "1",
        "yield_url": "https://doi.org/10.1016/j.afres.2026.102104",
        "yield_fact": (
            "This study developed and validated a standardized domestic cooking procedure for "
            "25 Sri Lankan Indica rice varieties to establish yield factors (YF). Rice samples underwent "
            "standardized cooking using a 1:2.25 rice-to-water ratio with complete water absorption. "
            "The yield factor was 3.01; 100 g raw Indica rice produced 301 ± 17 g cooked rice."
        ),
    },
    {
        "recipe_id": "cur_salmon_tomato_millet_bake",
        "ingredient": "salmon",
        "cooked_path": "docs/qa/evidence/m2-cooked-salmon-fdc-175168-20261207.json",
        "raw_path": "docs/qa/evidence/m2-raw-salmon-fdc-2684441-20261207.json",
        "raw_fdc_id": 2684441,
        "raw_state": "Raw farm-raised Atlantic salmon",
        "grams": 190,
        "yield": 0.884,
        "source_value": 88.4,
        "yield_unit": "PERCENT",
        "steps": "3",
        "yield_url": "https://doi.org/10.3390/molecules25235661",
        "yield_fact": (
            "Głuchowski, Czarniecka-Skubina & Rutkowska (2020), Table 1: Atlantic salmon fillet "
            "roasting at 180°C (R180), 23 min, cooking loss 11.6 ± 1.1% (reported mean ± SE). "
            "Derived cooked-weight yield = 100% - 11.6% loss = 88.4% = 0.884. Methods: farmed Atlantic "
            "salmon, fillet sections 25±2 mm, about 276±21 g, aluminium papillote to 70°C core. The "
            "paper separately says cooking loss was measured in 12 replications, while cooking variants "
            "were three replicates (nine fillets); Table 1 n is ambiguous."
        ),
    },
    {
        "recipe_id": "cur_mushroom_pasta",
        "ingredient": "pasta",
        "cooked_path": "docs/qa/evidence/m2-cooked-pasta-fdc-168928-sr-legacy-201804-20261207.json",
        "raw_path": "docs/qa/evidence/m2-raw-pasta-fdc-168927-sr-legacy-201804-20261207.json",
        "raw_fdc_id": 168927,
        "raw_state": "Dry unenriched pasta",
        "grams": 90,
        "yield": 2.45,
        "source_value": 2.45,
        "yield_unit": "RATIO",
        "steps": "1",
        "yield_url": "https://doi.org/10.3389/frfst.2024.1416654",
        "yield_fact_sha256": "2459133fe91eccfa6745de444c27a10bcca58ccbfa1437d8966be4123399af26",
        "yield_fact": (
            "Carpentieri, Larrea-Wachtendorff & Ferrari (2024), §2.7 defines water absorption as "
            "cooked-vs-dry weight gain (%). Table 6, t=0 min (n=10), reports commercial durum spaghetti "
            "A/B/C means of 141 ± 8, 146 ± 13 and 148 ± 10 g gain/100 g dry pasta. Their mean is "
            "145 g/100 g, so (100 + 145)/100 = 2.45 estimated cooked/dry component ratio. The results "
            "discuss a 2.4–2.6 ratio."
        ),
    },
    {
        "recipe_id": "cur_baked_potato_cottage_cucumber",
        "ingredient": "potato",
        "cooked_path": "docs/qa/evidence/m2-cooked-potato-fdc-170093-sr-legacy-201804-20261207.json",
        "raw_path": "docs/qa/evidence/m2-raw-potato-fdc-170026-sr-legacy-201804-20261207.json",
        "raw_fdc_id": 170026,
        "raw_state": "Raw potato with flesh and skin",
        "grams": 320,
        "yield": 0.81,
        "source_value": 0.81,
        "yield_unit": "RATIO",
        "steps": "1, 2",
        "yield_url": "https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
        "yield_fact": (
            "Bognár (2002), Table 21: “Potato, with peel, baked, barbecue”; raw product FR o.Z; "
            "cooking e/g. Yield factor including waste 0.81 ± 0.03; edible-part yield 0.68 ± 0.03; "
            "n=4. The report defines the yield factor as cooked weight divided by ready-to-cook "
            "ingredient weight, excluding cooking medium. Codes: e = oven hot-air cooking; "
            "g = grill/broil/barbecue."
        ),
    },
    {
        "recipe_id": "cur_broccoli_cheese_pasta_sauce",
        "ingredient": "broccoli",
        "cooked_path": "docs/qa/evidence/m2-cooked-broccoli-fdc-169967-sr-legacy-201804-20261207.json",
        "raw_path": "docs/qa/evidence/m2-raw-broccoli-fdc-321900-foundation-2021-04-20261207.json",
        "raw_fdc_id": 321900,
        "raw_state": "Fresh raw broccoli",
        "grams": 235,
        "yield": 1.11,
        "source_value": 1.11,
        "yield_unit": "RATIO",
        "steps": "2",
        "yield_url": "https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
        "yield_fact": (
            "Bognár (2002), Table 19, PDF p. 30: “Broccoli, boiled”; raw product FR m.S; "
            "cooking code a. Edible-part yield factor 1.11 ± 0.02; n=3. The table legend defines "
            "FR as fresh, raw; a as boiling or pressure-boiling; m.S as with salt and spice. "
            "The report defines edible-part "
            "yield as cooked edible weight divided by ready-to-cook raw input weight."
        ),
    },
)


def nutrients_for(record):
    wanted = {
        "Energy": ("kcal", "kcal"),
        "Protein": ("g", "protein"),
        "Total lipid (fat)": ("g", "fat"),
        "Carbohydrate, by difference": ("g", "carbs"),
        "Water": ("g", "water"),
    }
    values = {}
    for item in record["foodNutrients"]:
        nutrient = item["nutrient"]
        spec = wanted.get(nutrient["name"])
        unit = nutrient.get("unitName") or (nutrient.get("nutrientUnit") or {}).get("name")
        if spec and unit == spec[0]:
            values[spec[1]] = item.get("amount", item.get("value"))
    return values


def points_for(record, name, unit):
    nutrient = next(
        item for item in record["foodNutrients"]
        if item["nutrient"]["name"] == name and
        (item["nutrient"].get("unitName") or
         (item["nutrient"].get("nutrientUnit") or {}).get("name")) == unit
    )
    points = nutrient["dataPoints"]
    if record.get("sourceFormat") == SR_LEGACY_CSV_SOURCE_FORMAT:
        source_row = nutrient["sourceRow"]
        derivation_id = source_row.get("derivation_id") or "blank"
        return (
            f"row {source_row['id']}; dp={points}; d={derivation_id}"
        )
    derivation = (nutrient.get("foodNutrientDerivation") or {}).get("description")
    if points == 0 and derivation in {"Calculated", "Imputed"}:
        return "calculated/imputed, 0 data points"
    if points == 0 and isinstance(derivation, str) and derivation.lower().startswith("assumed zero"):
        return "assumed zero, 0 data points"
    return f"{points} {'point' if points == 1 else 'points'}"


def component_row_data(spec):
    cooked = json.loads((ROOT / spec["cooked_path"]).read_text(encoding="utf-8"))
    macros = nutrients_for(cooked)
    published = datetime.strptime(
        cooked.get("publicationDate") or cooked["lastUpdated"], "%m/%d/%Y"
    ).strftime("%Y-%m-%d")
    method_limit = PINNED_FDC_SNAPSHOTS[spec["cooked_path"]]["method_limit"]
    if cooked.get("sourceFormat") == SR_LEGACY_CSV_SOURCE_FORMAT:
        source_prefix = (
            f"USDA FoodData Central SR Legacy CSV archive release 2018-04, "
            f"FDC {cooked['fdcId']} (NDB {cooked['ndbNumber']}), "
        )
    else:
        source_prefix = f"USDA FoodData Central FDC {cooked['fdcId']}, "
    captured_fact = (
        f"{source_prefix}“{cooked['description']}” (SR Legacy; published {published}), per 100 g: "
        f"energy {macros['kcal']} kcal ({points_for(cooked, 'Energy', 'kcal')}); "
        f"protein {macros['protein']} g ({points_for(cooked, 'Protein', 'g')}); "
        f"total lipid {macros['fat']} g ({points_for(cooked, 'Total lipid (fat)', 'g')}); "
        f"carbohydrate by difference {macros['carbs']} g "
        f"({points_for(cooked, 'Carbohydrate, by difference', 'g')}); "
        f"water {macros['water']} g ({points_for(cooked, 'Water', 'g')}). {method_limit}"
    )
    fact_sha = hashlib.sha256(captured_fact.encode("utf-8")).hexdigest()
    locator = (
        f"USDA FDC {cooked['fdcId']}, SR Legacy, per 100 g; "
        f"downloaded record snapshot: {spec['cooked_path']}"
    )
    state = (
        f"USDA cooked/braised pork loin FDC {cooked['fdcId']}; "
        "FoodPlan raw pork loin FDC 167818, step 4"
        if spec["ingredient"] == "pork" else
        f"USDA cooked {spec['ingredient']} FDC {cooked['fdcId']}"
    )
    applicability = (
        "Approximate pork component only. USDA cooked/braised pork composition is paired by NDB "
        "item with the raw whole-loin record; the separate 71.2% oven-roast yield study does not "
        "match FoodPlan's seared, bite-size stovetop braise. No matched batch or nutrient retention; "
        "do not infer the full dish."
        if spec["ingredient"] == "pork" else
        "Approximate component only; no matched batch or retention"
    )
    component = (
        f"{spec['ingredient']}:steps=[{spec['steps']}]:per100g=Nutrition(kcal={macros['kcal']}, "
        f"protein={macros['protein']}, fat={macros['fat']}, carbs={macros['carbs']}); "
        f"https://fdc.nal.usda.gov/food-details/{cooked['fdcId']}/nutrients; {locator}; "
        f"state={state}; applicability={applicability}; "
        f"captured_fact={captured_fact}; fact_sha256={fact_sha}"
    )
    yield_fact = spec["yield_fact"]
    yield_sha = hashlib.sha256(yield_fact.encode("utf-8")).hexdigest()
    yield_pin = PINNED_YIELD_EVIDENCE.get((spec["recipe_id"], spec["ingredient"]))
    expected_yield_sha = (yield_pin["source_fact_sha256"] if yield_pin else
                          spec.get("yield_fact_sha256"))
    if yield_sha != expected_yield_sha:
        raise AssertionError(f"yield fixture does not match pinned captured fact for {spec['ingredient']}")
    factor = (
        f"{spec['ingredient']}:steps=[{spec['steps']}]:FINISHED_YIELD={spec['yield']}; "
        f"source_value={spec['source_value']} {spec['yield_unit']}; {spec['yield_url']}; "
        f"Table 1; state=raw {spec['ingredient']}; method=Published method; "
        f"applicability=Approximate component factor; captured_fact={yield_fact}; "
        f"fact_sha256={yield_sha}"
    )
    estimated_grams = spec["grams"] * spec["yield"]
    estimate = (
        f"{spec['ingredient']}:estimated_component_g={estimated_grams}; "
        f"component_kcal={macros['kcal'] * estimated_grams / 100}; "
        f"component_protein_g={macros['protein'] * estimated_grams / 100}; "
        f"component_fat_g={macros['fat'] * estimated_grams / 100}; "
        f"component_carbs_g={macros['carbs'] * estimated_grams / 100}"
    )
    raw_source = f"https://fdc.nal.usda.gov/food-details/{spec['raw_fdc_id']}/nutrients"
    raw_ingredient = (
        f"{spec['ingredient']}:{spec['grams']}g ({spec['raw_state']}; raw input; {raw_source})"
    )
    return {
        "raw": raw_ingredient,
        "yield": factor,
        "component": component,
        "estimate": estimate,
    }


def replace_joined_entry(value, ingredient, replacement):
    entries = value.split(" | ")
    for index, entry in enumerate(entries):
        if entry.startswith(f"{ingredient}:"):
            entries[index] = replacement
            return " | ".join(entries)
    raise AssertionError(f"{ingredient} entry missing")


class M2CookedComponentNutritionAuditTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.queue = Path(self.tmp.name) / "queue.csv"
        self.rows = []
        for index in range(150):
            row = dict.fromkeys(EXPECTED_COLUMNS, "")
            row.update(recipe_id=f"fixture-{index:03}", recipe_title=f"Home meal {index}")
            self.rows.append(row)
        self.fixture_data = [component_row_data(item) for item in COMPONENT_FIXTURES]
        rows_by_recipe = {}
        next_row = 0
        for item, data in zip(COMPONENT_FIXTURES, self.fixture_data):
            row = rows_by_recipe.get(item["recipe_id"])
            if row is None:
                row = self.rows[next_row]
                next_row += 1
                rows_by_recipe[item["recipe_id"]] = row
                row["recipe_id"] = item["recipe_id"]
                row["recipe_title"] = f"Fixture {item['recipe_id']} meal"
            for column, value in (
                ("raw_ingredient_weights_and_source_references", data["raw"]),
                ("published_ingredient_cooking_factor_evidence_optional", data["yield"]),
                ("published_cooked_component_nutrition_evidence_optional", data["component"]),
                ("estimated_cooked_component_nutrition_optional", data["estimate"]),
            ):
                row[column] = f"{row[column]} | {value}" if row[column] else value
        self.write()

    def write(self):
        with self.queue.open("w", newline="", encoding="utf-8") as handle:
            writer = csv.DictWriter(handle, fieldnames=EXPECTED_COLUMNS)
            writer.writeheader()
            writer.writerows(self.rows)

    def test_pork_pasta_and_potato_components_are_required_by_independent_audit(self):
        self.assertIn(("cur_pork_buckwheat", "pork"), REQUIRED_COMPONENTS)
        self.assertIn(("cur_mushroom_pasta", "pasta"), REQUIRED_COMPONENTS)
        self.assertIn(("cur_baked_potato_cottage_cucumber", "potato"), REQUIRED_COMPONENTS)
        self.assertIn(("cur_broccoli_cheese_pasta_sauce", "broccoli"), REQUIRED_COMPONENTS)

    def test_recalculates_all_required_components_from_pinned_fdc_evidence(self):
        report = audit_cooked_component_queue(self.queue, ROOT)
        self.assertEqual("PASS_INDEPENDENT_COOKED_COMPONENT_RECALCULATION", report["status"])
        self.assertEqual(150, report["authored_recipe_count"])
        self.assertEqual(9, report["cooked_component_records_checked"])
        self.assertEqual(0, report["failed_component_or_queue_records"])
        self.assertEqual("OPEN_NOT_EVALUATED_BY_THIS_CHECK", report["overall_m2_acceptance"])
        self.assertEqual(9, report["required_component_record_count"])
        potato = next(
            r for r in report["records"]
            if r.get("recipe_id") == "cur_baked_potato_cottage_cucumber"
        )
        self.assertEqual(170026, potato["raw_fdc_id"])
        self.assertEqual(170093, potato["fdc_id"])
        self.assertEqual(11352, potato["raw_fdc_ndb_number"])
        self.assertEqual(11674, potato["cooked_fdc_ndb_number"])
        self.assertEqual(SR_LEGACY_CSV_SOURCE_FORMAT, potato["fdc_source_format"])
        self.assertEqual(SR_LEGACY_ARCHIVE_SHA256, potato["fdc_archive_sha256"])
        self.assertEqual("Vegetables and Vegetable Products", potato["raw_fdc_food_category"])
        self.assertEqual("Vegetables and Vegetable Products", potato["cooked_fdc_food_group"])
        self.assertAlmostEqual(259.2, potato["independent_component_calculation"]["grams"])
        self.assertAlmostEqual(241.056, potato["independent_component_calculation"]["kcal"])
        self.assertAlmostEqual(6.48, potato["independent_component_calculation"]["protein"])
        self.assertAlmostEqual(0.33696, potato["independent_component_calculation"]["fat"])
        self.assertAlmostEqual(54.8208, potato["independent_component_calculation"]["carbs"])
        broccoli = next(
            r for r in report["records"]
            if r.get("recipe_id") == "cur_broccoli_cheese_pasta_sauce"
        )
        self.assertEqual(321900, broccoli["raw_fdc_id"])
        self.assertEqual(169967, broccoli["fdc_id"])
        self.assertEqual(FOUNDATION_CSV_SOURCE_FORMAT, broccoli["raw_fdc_source_format"])
        self.assertEqual(FOUNDATION_ARCHIVE_SHA256, broccoli["raw_fdc_archive_sha256"])
        self.assertEqual("Broccoli, raw", broccoli["raw_fdc_description"])
        self.assertEqual("Vegetables and Vegetable Products", broccoli["raw_fdc_food_category"])
        self.assertEqual("Broccoli, cooked, boiled, drained, without salt", broccoli["cooked_fdc_description"])
        self.assertEqual("Vegetables and Vegetable Products", broccoli["cooked_fdc_food_group"])
        self.assertEqual(235, broccoli["raw_component_input_grams"])
        self.assertAlmostEqual(260.85, broccoli["independent_component_calculation"]["grams"])
        self.assertAlmostEqual(91.2975, broccoli["independent_component_calculation"]["kcal"])
        self.assertAlmostEqual(6.20823, broccoli["independent_component_calculation"]["protein"])
        self.assertAlmostEqual(1.069485, broccoli["independent_component_calculation"]["fat"])
        self.assertAlmostEqual(18.72903, broccoli["independent_component_calculation"]["carbs"])
        buckwheat = next(r for r in report["records"] if r.get("ingredient_id") == "buckwheat")
        self.assertEqual(170685, buckwheat["raw_fdc_id"])
        self.assertEqual(170686, buckwheat["fdc_id"])
        self.assertEqual("Fagopyrum esculentum", buckwheat["raw_fdc_species"])
        self.assertAlmostEqual(212.0, buckwheat["independent_component_calculation"]["grams"])
        chicken = next(r for r in report["records"] if r.get("ingredient_id") == "chicken")
        self.assertEqual(2646170, chicken["raw_fdc_id"])
        self.assertEqual(171478, chicken["fdc_id"])
        self.assertEqual("Chicken, breast, boneless, skinless, raw", chicken["raw_fdc_description"])
        self.assertEqual("Poultry Products", chicken["raw_fdc_food_category"])
        self.assertEqual("Gallus gallus", chicken["cooked_fdc_species"])
        self.assertEqual("piece of chicken breast (skinless)", chicken["cooked_fdc_food_category"])
        self.assertAlmostEqual(107.7095, chicken["independent_component_calculation"]["grams"])
        self.assertAlmostEqual(162.641345, chicken["independent_component_calculation"]["kcal"])
        self.assertAlmostEqual(31.2142131, chicken["independent_component_calculation"]["protein"])
        self.assertAlmostEqual(3.26359785, chicken["independent_component_calculation"]["fat"])
        self.assertAlmostEqual(0.0, chicken["independent_component_calculation"]["carbs"])
        rice = next(r for r in report["records"] if r.get("ingredient_id") == "rice")
        self.assertEqual(2512381, rice["raw_fdc_id"])
        self.assertEqual(169757, rice["fdc_id"])
        self.assertEqual(
            "http://purl.obolibrary.org/obo/NCBITaxon_4530", rice["raw_fdc_taxon"]
        )
        self.assertEqual(rice["raw_fdc_taxon"], rice["cooked_fdc_taxon"])
        self.assertEqual("long-grain white rice (uncooked)", rice["raw_fdc_food_category"])
        self.assertEqual("Cereal Grains and Pasta", rice["raw_fdc_food_group"])
        self.assertEqual("long-grain white rice (cooked)", rice["cooked_fdc_food_category"])
        self.assertEqual("Cereal Grains and Pasta", rice["cooked_fdc_food_group"])
        self.assertAlmostEqual(255.85, rice["independent_component_calculation"]["grams"])
        self.assertAlmostEqual(332.605, rice["independent_component_calculation"]["kcal"])
        self.assertAlmostEqual(6.882365, rice["independent_component_calculation"]["protein"])
        self.assertAlmostEqual(0.71638, rice["independent_component_calculation"]["fat"])
        self.assertAlmostEqual(72.1497, rice["independent_component_calculation"]["carbs"])
        pasta = next(r for r in report["records"] if r.get("ingredient_id") == "pasta")
        self.assertEqual("cur_mushroom_pasta", pasta["recipe_id"])
        self.assertEqual(168927, pasta["raw_fdc_id"])
        self.assertEqual(168928, pasta["fdc_id"])
        self.assertEqual(20420, pasta["raw_fdc_ndb_number"])
        self.assertEqual(20421, pasta["cooked_fdc_ndb_number"])
        self.assertEqual("Cereal Grains and Pasta", pasta["raw_fdc_food_group"])
        self.assertAlmostEqual(220.5, pasta["independent_component_calculation"]["grams"])
        self.assertAlmostEqual(348.39, pasta["independent_component_calculation"]["kcal"])
        self.assertAlmostEqual(12.789, pasta["independent_component_calculation"]["protein"])
        self.assertAlmostEqual(2.05065, pasta["independent_component_calculation"]["fat"])
        self.assertAlmostEqual(68.0463, pasta["independent_component_calculation"]["carbs"])
        salmon = next(r for r in report["records"] if r.get("ingredient_id") == "salmon")
        self.assertEqual(2684441, salmon["raw_fdc_id"])
        self.assertEqual(175168, salmon["fdc_id"])
        self.assertEqual(
            "http://purl.obolibrary.org/obo/NCBITaxon_8030", salmon["raw_fdc_taxon"]
        )
        self.assertIsNone(salmon["cooked_fdc_taxon"])
        self.assertEqual("atlantic salmon (raw)", salmon["raw_fdc_food_category"])
        self.assertEqual("Finfish and Shellfish Products", salmon["raw_fdc_food_group"])
        self.assertIsNone(salmon["cooked_fdc_food_category"])
        self.assertEqual("Finfish and Shellfish Products", salmon["cooked_fdc_food_group"])
        self.assertAlmostEqual(167.96, salmon["independent_component_calculation"]["grams"])
        self.assertAlmostEqual(345.9976, salmon["independent_component_calculation"]["kcal"])
        self.assertAlmostEqual(37.11916, salmon["independent_component_calculation"]["protein"])
        self.assertAlmostEqual(20.82704, salmon["independent_component_calculation"]["fat"])
        self.assertAlmostEqual(0.0, salmon["independent_component_calculation"]["carbs"])
        pork = next(r for r in report["records"] if r.get("ingredient_id") == "pork")
        self.assertEqual(167818, pork["raw_fdc_id"])
        self.assertEqual(167819, pork["fdc_id"])
        self.assertEqual(SR_LEGACY_CSV_SOURCE_FORMAT, pork["fdc_source_format"])
        self.assertEqual(SR_LEGACY_ARCHIVE_SHA256, pork["fdc_archive_sha256"])
        self.assertEqual(10020, pork["raw_fdc_ndb_number"])
        self.assertEqual(10021, pork["cooked_fdc_ndb_number"])
        self.assertEqual("Pork Products", pork["raw_fdc_food_category"])
        self.assertEqual("Pork Products", pork["cooked_fdc_food_group"])
        self.assertAlmostEqual(128.16, pork["independent_component_calculation"]["grams"])
        self.assertAlmostEqual(306.3024, pork["independent_component_calculation"]["kcal"])
        self.assertAlmostEqual(34.897968, pork["independent_component_calculation"]["protein"])
        self.assertAlmostEqual(17.455392, pork["independent_component_calculation"]["fat"])
        self.assertAlmostEqual(0.0, pork["independent_component_calculation"]["carbs"])

    def test_pork_snapshot_preserves_archive_lineage_and_row_qualifiers(self):
        data = next(item for item in self.fixture_data if item["component"].startswith("pork:"))
        captured_fact = data["component"].rsplit("captured_fact=", 1)[1].rsplit("; fact_sha256=", 1)[0]
        self.assertIn("SR Legacy CSV archive release 2018-04", captured_fact)
        self.assertIn("FDC 167819 (NDB 10021)", captured_fact)
        self.assertIn("dp=0; d=49", captured_fact)
        self.assertIn("reports no detailed cooking protocol", captured_fact)

    def test_salmon_cooked_method_and_assumed_zero_are_explicit(self):
        data = next(item for item in self.fixture_data if item["component"].startswith("salmon:"))
        evidence = data["component"]
        self.assertIn("carbohydrate by difference 0.0 g (assumed zero, 0 data points)", evidence)
        self.assertIn("identifies dry-heat cooking", evidence)
        self.assertIn("does not specify the exact technique", evidence)

    def test_assumed_zero_carb_qualifier_and_stewed_method_limit_are_pinned(self):
        data = next(item for item in self.fixture_data if item["component"].startswith("chicken:"))
        evidence = data["component"]
        self.assertIn("carbohydrate by difference 0.0 g (assumed zero, 0 data points)", evidence)
        self.assertIn("The FDC record identifies the item as stewed", evidence)
        self.assertNotIn("does not specify a cooking method", evidence)

    def test_component_macro_mismatch_fails_closed(self):
        current = self.rows[0]["estimated_cooked_component_nutrition_optional"]
        self.rows[0]["estimated_cooked_component_nutrition_optional"] = replace_joined_entry(
            current, "buckwheat", self.fixture_data[0]["estimate"].replace(
                "component_kcal=195.04", "component_kcal=190.0"
            )
        )
        self.write()
        report = audit_cooked_component_queue(self.queue, ROOT)
        self.assertEqual("FAIL", report["status"])
        self.assertIn("COOKED_COMPONENT_KCAL_RECALCULATION_MISMATCH", report["records"][0]["issues"])

    def test_per_100g_values_are_compared_to_pinned_fdc_record(self):
        current = self.rows[0]["published_cooked_component_nutrition_evidence_optional"]
        self.rows[0]["published_cooked_component_nutrition_evidence_optional"] = replace_joined_entry(
            current, "buckwheat", self.fixture_data[0]["component"].replace(
                "kcal=92.0", "kcal=93.0"
            )
        )
        self.write()
        report = audit_cooked_component_queue(self.queue, ROOT)
        self.assertIn("COOKED_COMPONENT_PER100G_KCAL_MISMATCH", report["records"][0]["issues"])

    def test_factor_step_must_match_component_step(self):
        current = self.rows[0]["published_cooked_component_nutrition_evidence_optional"]
        self.rows[0]["published_cooked_component_nutrition_evidence_optional"] = replace_joined_entry(
            current, "buckwheat", self.fixture_data[0]["component"].replace(
                "steps=[1]", "steps=[2]"
            )
        )
        self.write()
        report = audit_cooked_component_queue(self.queue, ROOT)
        self.assertIn("COOKED_COMPONENT_YIELD_STEP_MISMATCH", report["records"][0]["issues"])

    def test_rehashed_yield_fact_still_must_match_pinned_source_fact(self):
        evidence = self.fixture_data[0]["yield"]
        old_fact = "Mean of three trials; no salt."
        changed_fact = "Mean of four trials; no salt."
        changed_evidence = evidence.replace(old_fact, changed_fact)
        changed_digest = hashlib.sha256(changed_evidence.rsplit("captured_fact=", 1)[1].split(
            "; fact_sha256=", 1
        )[0].encode("utf-8")).hexdigest()
        changed_evidence = changed_evidence.rsplit("fact_sha256=", 1)[0] + f"fact_sha256={changed_digest}"
        current = self.rows[0]["published_ingredient_cooking_factor_evidence_optional"]
        self.rows[0]["published_ingredient_cooking_factor_evidence_optional"] = replace_joined_entry(
            current, "buckwheat", changed_evidence
        )
        self.write()
        report = audit_cooked_component_queue(self.queue, ROOT)
        self.assertIn("COOKED_COMPONENT_YIELD_FACT_PIN_MISMATCH", report["records"][0]["issues"])

    def test_yield_source_url_must_match_pinned_evidence(self):
        current = self.rows[0]["published_ingredient_cooking_factor_evidence_optional"]
        self.rows[0]["published_ingredient_cooking_factor_evidence_optional"] = replace_joined_entry(
            current, "buckwheat", self.fixture_data[0]["yield"].replace(
                "ageconsearch.umn.edu/record/257642/files/18-6-Korzeniowska.pdf",
                "example.org/other.pdf",
            )
        )
        self.write()
        report = audit_cooked_component_queue(self.queue, ROOT)
        self.assertIn("COOKED_COMPONENT_YIELD_SOURCE_URL_MISMATCH", report["records"][0]["issues"])

    def test_fact_snapshot_digest_must_match(self):
        evidence = self.fixture_data[0]["component"]
        old_digest = evidence.rsplit("fact_sha256=", 1)[1]
        changed = evidence
        self.rows[0]["published_cooked_component_nutrition_evidence_optional"] = (
            replace_joined_entry(
                self.rows[0]["published_cooked_component_nutrition_evidence_optional"],
                "buckwheat", changed.replace(old_digest, "0" * 64)
            )
        )
        self.write()
        report = audit_cooked_component_queue(self.queue, ROOT)
        self.assertEqual("FAIL", report["status"])
        self.assertIn("COOKED_COMPONENT_FACT_SHA256_MISMATCH", report["records"][0]["issues"])

    def test_raw_fdc_reference_must_match_the_pinned_ingredient_record(self):
        self.rows[0]["raw_ingredient_weights_and_source_references"] = (
            self.fixture_data[0]["raw"].replace("170685", "170686")
        )
        self.write()
        report = audit_cooked_component_queue(self.queue, ROOT)
        self.assertIn("RAW_INGREDIENT_FDC_ID_MISMATCH", report["records"][0]["issues"])

    def test_missing_required_component_keeps_gate_open(self):
        self.rows[0]["published_cooked_component_nutrition_evidence_optional"] = ""
        self.rows[0]["estimated_cooked_component_nutrition_optional"] = ""
        self.write()
        report = audit_cooked_component_queue(self.queue, ROOT)
        self.assertEqual("FAIL", report["status"])
        self.assertTrue(any(
            "REQUIRED_COOKED_COMPONENT_EVIDENCE_MISSING" in item["issues"]
            for item in report["records"]
        ))

    def test_cited_snapshot_byte_change_is_rejected(self):
        root = Path(self.tmp.name) / "repo"
        for path in (*PINNED_FDC_SNAPSHOTS, *PINNED_RAW_FDC_SNAPSHOTS):
            target = root / path
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT / path, target)
        cooked = root / COMPONENT_FIXTURES[0]["cooked_path"]
        cooked.write_bytes(cooked.read_bytes() + b" ")
        report = audit_cooked_component_queue(self.queue, root)
        self.assertIn("FDC_SNAPSHOT_SHA256_MISMATCH", report["records"][0]["issues"])

    def test_foundation_raw_snapshot_archive_provenance_is_checked_after_repinning(self):
        root = Path(self.tmp.name) / "foundation-archive-repo"
        for relative in (*PINNED_FDC_SNAPSHOTS, *PINNED_RAW_FDC_SNAPSHOTS):
            target = root / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT / relative, target)

        relative = "docs/qa/evidence/m2-raw-broccoli-fdc-321900-foundation-2021-04-20261207.json"
        target = root / relative
        record = json.loads(target.read_text(encoding="utf-8"))
        record["sourceArchive"]["supportingArchiveSha256"] = "0" * 64
        payload = json.dumps(record, ensure_ascii=False, indent=2).encode("utf-8") + b"\n"
        target.write_bytes(payload)

        repinned = copy.deepcopy(PINNED_RAW_FDC_SNAPSHOTS[relative])
        repinned["sha256"] = hashlib.sha256(payload).hexdigest()
        with patch.dict(PINNED_RAW_FDC_SNAPSHOTS, {relative: repinned}):
            report = audit_cooked_component_queue(self.queue, root)

        broccoli = next(row for row in report["records"] if row.get("ingredient_id") == "broccoli")
        self.assertEqual("FAIL", broccoli["status"])
        self.assertIn("FDC_FOUNDATION_ARCHIVE_PROVENANCE_MISMATCH", broccoli["issues"])

    def test_pork_archive_normalization_mismatch_fails_even_when_snapshot_is_repinned(self):
        root = Path(self.tmp.name) / "pork-archive-repo"
        for relative in (*PINNED_FDC_SNAPSHOTS, *PINNED_RAW_FDC_SNAPSHOTS):
            target = root / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT / relative, target)

        relative = "docs/qa/evidence/m2-raw-pork-fdc-167818-sr-legacy-201804-20261207.json"
        target = root / relative
        record = json.loads(target.read_text(encoding="utf-8"))
        energy = next(item for item in record["foodNutrients"] if item["nutrient"]["name"] == "Energy")
        energy["amount"] += 1
        payload = json.dumps(record, ensure_ascii=False, indent=2).encode("utf-8") + b"\n"
        target.write_bytes(payload)

        repinned = copy.deepcopy(PINNED_RAW_FDC_SNAPSHOTS[relative])
        repinned["sha256"] = hashlib.sha256(payload).hexdigest()
        with patch.dict(PINNED_RAW_FDC_SNAPSHOTS, {relative: repinned}):
            report = audit_cooked_component_queue(self.queue, root)

        pork = next(row for row in report["records"] if row.get("ingredient_id") == "pork")
        self.assertEqual("FAIL", pork["status"])
        self.assertIn("FDC_SR_LEGACY_NUTRIENT_ROW_MISMATCH", pork["issues"])

    def test_pasta_ndb_pair_mismatch_fails_even_when_snapshot_is_repinned(self):
        root = Path(self.tmp.name) / "pasta-ndb-repo"
        for relative in (*PINNED_FDC_SNAPSHOTS, *PINNED_RAW_FDC_SNAPSHOTS):
            target = root / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT / relative, target)

        relative = "docs/qa/evidence/m2-cooked-pasta-fdc-168928-sr-legacy-201804-20261207.json"
        target = root / relative
        record = json.loads(target.read_text(encoding="utf-8"))
        record["ndbNumber"] = 20422
        record["srLegacyFoodRow"]["NDB_number"] = "20422"
        payload = json.dumps(record, ensure_ascii=False, indent=2).encode("utf-8") + b"\n"
        target.write_bytes(payload)

        repinned = copy.deepcopy(PINNED_FDC_SNAPSHOTS[relative])
        repinned["sha256"] = hashlib.sha256(payload).hexdigest()
        with patch.dict(PINNED_FDC_SNAPSHOTS, {relative: repinned}):
            report = audit_cooked_component_queue(self.queue, root)

        pasta = next(row for row in report["records"] if row.get("ingredient_id") == "pasta")
        self.assertEqual("FAIL", pasta["status"])
        self.assertIn("COOKED_AND_RAW_FDC_NDB_NUMBER_MISMATCH", pasta["issues"])

    def test_potato_ndb_pair_mismatch_fails_even_when_snapshot_is_repinned(self):
        root = Path(self.tmp.name) / "potato-ndb-repo"
        for relative in (*PINNED_FDC_SNAPSHOTS, *PINNED_RAW_FDC_SNAPSHOTS):
            target = root / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT / relative, target)

        relative = "docs/qa/evidence/m2-cooked-potato-fdc-170093-sr-legacy-201804-20261207.json"
        target = root / relative
        record = json.loads(target.read_text(encoding="utf-8"))
        record["ndbNumber"] = 11675
        record["srLegacyFoodRow"]["NDB_number"] = "11675"
        payload = json.dumps(record, ensure_ascii=False, indent=2).encode("utf-8") + b"\n"
        target.write_bytes(payload)

        repinned = copy.deepcopy(PINNED_FDC_SNAPSHOTS[relative])
        repinned["sha256"] = hashlib.sha256(payload).hexdigest()
        with patch.dict(PINNED_FDC_SNAPSHOTS, {relative: repinned}):
            report = audit_cooked_component_queue(self.queue, root)

        potato = next(row for row in report["records"] if row.get("ingredient_id") == "potato")
        self.assertEqual("FAIL", potato["status"])
        self.assertIn("COOKED_AND_RAW_FDC_NDB_NUMBER_MISMATCH", potato["issues"])

    def test_rice_taxonomy_mismatch_fails_even_when_tampered_source_is_repinned(self):
        root = Path(self.tmp.name) / "rice-taxonomy-repo"
        for relative in (*PINNED_FDC_SNAPSHOTS, *PINNED_RAW_FDC_SNAPSHOTS):
            target = root / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT / relative, target)

        relative = "docs/qa/evidence/m2-raw-rice-fdc-2512381-20261207.json"
        target = root / relative
        record = json.loads(target.read_text(encoding="utf-8"))
        for attribute in record.get("foodAttributes", []):
            if attribute.get("name") == "NCBI Taxon":
                attribute["value"] = "http://purl.obolibrary.org/obo/NCBITaxon_999999"
        for attribute_type in record.get("foodAttributeTypes", []):
            for attribute in attribute_type.get("foodAttributes", []):
                if attribute.get("name") == "NCBI Taxon":
                    attribute["value"] = "http://purl.obolibrary.org/obo/NCBITaxon_999999"
        payload = json.dumps(record, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
        target.write_bytes(payload)

        repinned = copy.deepcopy(PINNED_RAW_FDC_SNAPSHOTS[relative])
        repinned["sha256"] = hashlib.sha256(payload).hexdigest()
        with patch.dict(PINNED_RAW_FDC_SNAPSHOTS, {relative: repinned}):
            report = audit_cooked_component_queue(self.queue, root)

        rice = next(row for row in report["records"] if row.get("ingredient_id") == "rice")
        self.assertEqual("FAIL", rice["status"])
        self.assertIn("COOKED_AND_RAW_FDC_TAXON_MISMATCH", rice["issues"])

    def test_salmon_taxon_mismatch_fails_even_when_tampered_source_is_repinned(self):
        root = Path(self.tmp.name) / "salmon-taxonomy-repo"
        for relative in (*PINNED_FDC_SNAPSHOTS, *PINNED_RAW_FDC_SNAPSHOTS):
            target = root / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(ROOT / relative, target)

        relative = "docs/qa/evidence/m2-raw-salmon-fdc-2684441-20261207.json"
        target = root / relative
        record = json.loads(target.read_text(encoding="utf-8"))
        for attribute in record.get("foodAttributes", []):
            if attribute.get("name") == "NCBI Taxon":
                attribute["value"] = "http://purl.obolibrary.org/obo/NCBITaxon_999999"
        for attribute_type in record.get("foodAttributeTypes", []):
            for attribute in attribute_type.get("foodAttributes", []):
                if attribute.get("name") == "NCBI Taxon":
                    attribute["value"] = "http://purl.obolibrary.org/obo/NCBITaxon_999999"
        payload = json.dumps(record, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
        target.write_bytes(payload)

        repinned = copy.deepcopy(PINNED_RAW_FDC_SNAPSHOTS[relative])
        repinned["sha256"] = hashlib.sha256(payload).hexdigest()
        with patch.dict(PINNED_RAW_FDC_SNAPSHOTS, {relative: repinned}):
            report = audit_cooked_component_queue(self.queue, root)

        salmon = next(row for row in report["records"] if row.get("ingredient_id") == "salmon")
        self.assertEqual("FAIL", salmon["status"])
        self.assertIn("RAW_FDC_NCBI_TAXON_MISMATCH", salmon["issues"])


if __name__ == "__main__":
    unittest.main()
