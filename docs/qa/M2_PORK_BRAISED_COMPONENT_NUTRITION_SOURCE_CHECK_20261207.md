# M2 source check · USDA braised pork component nutrition · 7 December 2026

## Official USDA archive and paired food records

The source is USDA FoodData Central's [SR Legacy dataset download page](https://fdc.nal.usda.gov/download-datasets/) and the official [SR Legacy CSV archive](https://fdc.nal.usda.gov/fdc-datasets/FoodData_Central_sr_legacy_food_csv_2018-04.zip). The downloaded archive SHA-256 is `b80817294b8850530aaedf2e515c02593b1824f763a0ff356e5c2081643e6fd0`. The committed JSON files are explicitly labelled normalized extracts and retain the selected original `food.csv`, `sr_legacy_food.csv`, `food_category.csv`, `nutrient.csv`, `food_nutrient.csv`, and derivation rows.

| FDC | Food description | NDB | Category |
|---:|---|---:|---|
| 167818 | Pork, fresh, loin, whole, separable lean and fat, raw | 10020 | Pork Products |
| 167819 | Pork, fresh, loin, whole, separable lean and fat, cooked, braised | 10021 | Pork Products |

The item descriptions, category, and NDB identifiers establish a paired whole-loin raw/cooked-braised food record. This is composition evidence for the named USDA foods; it does not show that a FoodPlan batch was cooked or weighed.

## Cooked record values

The official `food_nutrient.csv` rows for FDC 167819 report these per-100 g values:

| Nutrient | Amount | Source row | `data_points` | `derivation_id` |
|---|---:|---:|---:|---:|
| Energy | 239 kcal | 1307142 | 0 | 49 (Calculated) |
| Protein | 27.23 g | 1307112 | 0 | blank |
| Total lipid (fat) | 13.62 g | 1307140 | 0 | blank |
| Carbohydrate, by difference | 0 g | 1307141 | 0 | 68 (Assumed zero) |
| Water | 58.27 g | 1307143 | 0 | blank |

The reported `data_points` column is preserved exactly as `0`; it is not represented here as a count of analytic observations. FoodPlan's normal UI nutrient value remains the raw-input estimate. This source only supports an explicitly approximate cooked-pork component.

Committed source extracts:

- Raw FDC 167818: [`m2-raw-pork-fdc-167818-sr-legacy-201804-20261207.json`](evidence/m2-raw-pork-fdc-167818-sr-legacy-201804-20261207.json), SHA-256 `6d6921b3e9f1873f59b51f5983edc960043b5fe67ab5dfb8b66baf6d21a4cb99`.
- Cooked FDC 167819: [`m2-cooked-pork-fdc-167819-sr-legacy-201804-20261207.json`](evidence/m2-cooked-pork-fdc-167819-sr-legacy-201804-20261207.json), SHA-256 `d37541fbbd44d6278f52a38f97060e520b293713198d725e25427a788a0f813b`.

## Limited component calculation

The separate [Nebraska Swine Reports source check](M2_PORK_LOIN_BRAISE_COMPONENT_YIELD_SOURCE_CHECK_20261207.md) documents a 71.2% mean yield for covered oven-braised boneless loin roasts. FoodPlan's recipe uses 180 g raw whole loin, sears bite-size pieces, and stovetop-braises them with vegetables for about 90 minutes to a 71 °C endpoint. The study's full-roast oven geometry differs, so its factor is an approximate component analogue only.

Applying that factor solely to the pork component gives:

- `180 g × 0.712 = 128.16 g` approximate cooked component mass;
- `239 kcal × 1.2816 = 306.3024 kcal`;
- protein `34.897968 g`, fat `17.455392 g`, carbohydrate `0 g` from the USDA cooked/braised per-100 g record.

The composition record and yield study are not a matched cooking experiment. These figures do not estimate nutrient retention, searing loss, vegetable or liquid mass, the full dish's cooked K/P/F/C, serving weight, or SKU equivalence. The complete mixed-dish yield and cooked nutrition remain UNKNOWN; exact supplier label and allergen traces remain unverified.

## Independent audit

The cooked-component audit pins both normalized snapshot hashes and the upstream archive digest. It checks the archive provenance metadata, original selected CSV rows against the normalized values, the FDC/NDB raw-to-cooked pair, source-fact qualifiers, yield source and step alignment, and component-only recalculation.

On exact source/test SHA [`de35bd1c248b6a26c7b375a883947b010a1941b1`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/de35bd1c248b6a26c7b375a883947b010a1941b1), Android CI [#47823917844](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844) independently recalculated **6/6 required component records**, with zero failures. The cooked-component artifact is [#16062795022](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844/artifacts/16062795022); the retained exact JSON is [m2-cooked-component-audit-de35bd1.json](evidence/m2-cooked-component-audit-de35bd1.json), SHA-256 `eb7803b0c58f12046a20a61e7dd57c77bcb57aed9dec91c811048c2d5d98fae5`. The queue hash is `9968bfafc02240ef2522cc0da905018ca24602045ada1624043a7b30a9c0996a`.

This passing bounded check does not close full M2 or establish the study factor's applicability to the FoodPlan method, finished-dish yield, cooked whole-dish nutrition, nutrient retention, or SKU equivalence.
