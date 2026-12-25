# M2 source check · boiled broccoli component nutrition · 7 December 2026

## USDA FoodData Central records

The raw FoodPlan ingredient is USDA FoodData Central **FDC 321900**, “Broccoli, raw,” classified in “Vegetables and Vegetable Products.” Its captured record is normalized from the official [Foundation Foods CSV archive released 28 April 2021](https://fdc.nal.usda.gov/fdc-datasets/FoodData_Central_foundation_food_csv_2021-04-28.zip) (archive SHA-256 `738e3bc3e7de54697a3127417f050614967dcd7e2fcef59f074d241485450bfb`) and its official supporting-data archive (SHA-256 `d672eb96b719fa3d3d27c0d044e1f1e7c50f144b2de2ac5da5db2275430ad698`). The selected source rows and category lookup are retained in [`m2-raw-broccoli-fdc-321900-foundation-2021-04-20261207.json`](evidence/m2-raw-broccoli-fdc-321900-foundation-2021-04-20261207.json); snapshot SHA-256 `ecd8183865bcb2242c2a580b170030ebcf3175ebf257b748cac3af0ef79e67cf`.

The cooked composition record is USDA FDC **169967 / NDB 11091**, “Broccoli, cooked, boiled, drained, without salt,” from the official [SR Legacy CSV archive released April 2018](https://fdc.nal.usda.gov/fdc-datasets/FoodData_Central_sr_legacy_food_csv_2018-04.zip). Archive SHA-256: `b80817294b8850530aaedf2e515c02593b1824f763a0ff356e5c2081643e6fd0`. The selected food, nutrient, derivation and category rows are retained in [`m2-cooked-broccoli-fdc-169967-sr-legacy-201804-20261207.json`](evidence/m2-cooked-broccoli-fdc-169967-sr-legacy-201804-20261207.json); snapshot SHA-256 `840feb8c157dcf2d381aafd665a9697717b24065bb78eea16ee4433ed54f8458`.

Per 100 g, FDC 169967 reports 35 kcal, protein 2.38 g, total lipid 0.41 g, carbohydrate by difference 7.18 g and water 89.25 g. Its captured fact keeps the original row IDs, data-point counts and derivation IDs; energy and carbohydrate are calculated (zero data points), while protein and fat have four data points and water has seven.

The identity link between FDC 321900 and FDC 169967 is limited to their USDA descriptions (“Broccoli, raw” and boiled broccoli) and shared food category. The selected Foundation archive contains no species/taxon attribute row for FDC 321900, and the SR Legacy CSV record does not identify cultivar or species. This evidence therefore does not establish cultivar equivalence or a specific botanical taxon.

## FoodPlan component estimate and limits

`cur_broccoli_cheese_pasta_sauce` uses 235 g raw broccoli at step 2, where florets are boiled until soft before blending. The separate Bognár (2002) Table 19 source check records a 1.11 edible-part yield factor (±0.02, n=3) for fresh/raw broccoli boiled with salt and spice. The factor supplies an approximate component mass of `235 g × 1.11 = 260.85 g`. It is not a measured FoodPlan batch result.

Applying the FDC 169967 per-100-g composition to that estimated component mass gives approximately **91.2975 kcal, 6.20823 g protein, 1.069485 g fat and 18.72903 g carbohydrate for the broccoli component only**. These digits document the inputs and arithmetic, not batch precision.

The FDC composition describes drained, unsalted broccoli. FoodPlan does not specify draining before the florets are blended; any retained boiling water is excluded from this component estimate. Bognár’s separate yield analogue includes salt and spice, has only three samples and does not provide a FoodPlan-specific factor. The two records are independent references, not a matched cooking trial. No raw-to-cooked retention is inferred.

This component estimate does not include milk, garlic, cheese or pasta; it does not estimate sauce mass, full-recipe finished yield, whole-dish cooked K/P/F/C, nutrient retention, cultivar equivalence, SKU identity or allergens. The recipe’s raw-input nutrition remains unchanged, and whole-recipe cooked nutrition and yield remain **UNKNOWN**.

## Audit coverage

The independent Python audit pins both normalized source snapshots and the upstream archive digests, checks the raw/cooked descriptions and shared category, verifies cooked nutrient rows and qualifiers, matches the broccoli yield factor to step 2, and recalculates the component-only result. Regression coverage is in `M2BroccoliBoiledComponentNutritionSource20261207Test` and `tools/test_m2_cooked_component_nutrition_audit.py`. These checks establish documentary arithmetic only; they do not complete M2 acceptance.
