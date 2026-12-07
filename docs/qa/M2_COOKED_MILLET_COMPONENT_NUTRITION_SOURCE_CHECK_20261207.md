# M2 source check · cooked millet component nutrition · 7 December 2026

## USDA FoodData Central record

USDA FoodData Central record [FDC 168871](https://fdc.nal.usda.gov/food-details/168871/nutrients), “Millet, cooked”, is an SR Legacy entry published 2019-04-01. The downloaded API response is retained at [`evidence/m2-cooked-millet-fdc-168871-20261207.json`](evidence/m2-cooked-millet-fdc-168871-20261207.json); its SHA-256 is `94e3ae74bd5bc8920f442ef6a47c559352d844edf3946ba0d208b24808f26f2b`.

Per 100 g, the record reports 119 kcal, protein 3.51 g, total lipid 1.00 g, carbohydrate by difference 23.67 g, and water 71.41 g. The API marks energy and carbohydrate as calculated or imputed with zero data points; protein, fat and water each have one data point. The record’s food components and input-food lists are empty. It classifies the food generically as millet seed in Poaceae and gives no species, cultivar, cooking method, water ratio, salt/spice, endpoint, or draining details.

## FoodPlan component applicability

`cur_salmon_tomato_millet_bake` uses 80 g of generic raw dry millet (FDC 169702); step 1 rinses it and boils it separately until tender. The original FDC record is preserved at [`evidence/m2-raw-millet-fdc-169702-20261207.json`](evidence/m2-raw-millet-fdc-169702-20261207.json), SHA-256 `54eb5ecae1a5066c32563cc46cd3e873fd9dfba62f65e3a546d78d716ccdc2dc`. The cooked and raw entries both identify Poaceae and the millet-seed food category. The cooked-millet record's preparation method remains unspecified, so its composition is an approximate cooked-component reference, not a matched cooking trial or nutrient-retention factor.

The separate Bognár (2002) Table 29 yield analogue is `2.40` for boiled dried/raw millet, n=3, with the limitations recorded in [`M2_MILLET_BOILED_COMPONENT_YIELD_SOURCE_CHECK_20261207.md`](M2_MILLET_BOILED_COMPONENT_YIELD_SOURCE_CHECK_20261207.md). Applying that estimate gives about 192 g of boiled millet component. Applying the USDA cooked-food values to that estimated component mass yields approximately **228.48 kcal, 6.7392 g protein, 1.92 g fat, and 45.4464 g carbohydrate for the millet component only**. Because both the yield and cooked-food preparation are approximate, these digits document arithmetic and source inputs; they are not batch precision or a measured result.

This estimate does not calculate retention from the raw FDC record, and it does not include salmon, tomato, oil uptake, assembly, or the whole recipe. Whole-recipe cooked K/P/F/C and finished yield remain **UNKNOWN**; the independent raw-input recipe estimate remains unchanged. This source record does not clear any retail label or allergen question.

## Audit implementation

`PublishedCookedComponentNutritionEvidence` binds the FDC values to millet and step 1. The component calculator requires the matching separately published millet-yield evidence and exact step coverage; the review queue exports the source details and component-only arithmetic. The independent Python component audit pins both FDC snapshots and recalculates this row from raw input weight, yield and cooked-food composition. The existing whole-recipe cooked-nutrition calculator still returns unknown without per-ingredient retention coverage. Regression coverage is in `M2MilletBoiledComponentYieldSource20261207Test` and `tools/test_m2_cooked_component_nutrition_audit.py`.

The captured source-fact snapshot is SHA-256 `9b0084dcac53f817467d7e12d06fcf7c88d4c7533bc4d4ece584c50ef4796f50`. Full M2 acceptance remains open.
