# M2 source check · cooked buckwheat component nutrition · 7 December 2026

## USDA FoodData Central record

USDA FoodData Central record [FDC 170686](https://fdc.nal.usda.gov/food-details/170686/nutrients), “Buckwheat groats, roasted, cooked”, is an SR Legacy entry published 2019-04-01. The record identifies *Fagopyrum esculentum* and buckwheat groat. The downloaded API response is retained at [`evidence/m2-cooked-buckwheat-fdc-170686-20261207.json`](evidence/m2-cooked-buckwheat-fdc-170686-20261207.json); its SHA-256 is `94aae2fc4a935bb91ab25fd3d23268580b698d8b571aa536a96c2383fcafd44b`.

Per 100 g, the record reports 92 kcal, protein 3.38 g, total lipid 0.62 g, carbohydrate by difference 19.94 g, and water 75.63 g. USDA marks energy and carbohydrate as calculated or imputed with zero data points; protein has five data points, fat eight, and water five. The record has no food components or input-food entries and does not specify the cooking method, water ratio, heating/rest, salt, or endpoint.

## FoodPlan component applicability

`cur_pork_buckwheat` uses 80 g of dry roasted buckwheat (FDC 170685); step 1 prepares the groats separately as kasha. The dry FDC response is preserved at [`evidence/m2-raw-buckwheat-fdc-170685-20261207.json`](evidence/m2-raw-buckwheat-fdc-170685-20261207.json), SHA-256 `f830bd3b2ebb5faa3a71a560a9638300fe5094a80a2b3eefa304c8814eeb2a3a`. The dry and cooked records identify *Fagopyrum esculentum* and buckwheat groat. The cooked record's cooking conditions remain unspecified.

The separate yield analogue in [`M2_BUCKWHEAT_MASS_YIELD_SOURCE_CHECK_20261206.md`](M2_BUCKWHEAT_MASS_YIELD_SOURCE_CHECK_20261206.md) reports a factor of 2.65 from three trials. It uses 100 g groats with 200 mL water, a 7–10 minute gentle boil, and 20 minutes resting. FoodPlan’s published home method uses a 1½:1 water-to-groat volume ratio, covered simmer for 13–15 minutes, and a 10-minute rest. These methods are not equivalent and no conversion between the study’s mass and FoodPlan’s volume ratio is assumed.

Applying the separate factor to the authored dry input gives about 212 g of cooked buckwheat component. Applying the FDC composition to that estimated mass yields approximately **195.04 kcal, 7.1656 g protein, 1.3144 g fat, and 42.2728 g carbohydrate for the buckwheat component only**. These digits preserve the calculation; they are not measured batch precision. This is not a retention calculation.

The estimate excludes pork, vegetables, oil uptake, braising liquid, and assembly. Whole-recipe cooked K/P/F/C and finished yield remain **UNKNOWN**; raw-input recipe nutrition remains unchanged. No SKU or allergen label is cleared.

## Audit implementation

`PublishedCookedComponentNutritionEvidence` binds the USDA values to buckwheat and step 1. The component calculator requires the separate published yield evidence and matching step coverage. The review queue exports the source record and estimated component arithmetic. The independent Python component audit pins both raw and cooked FDC JSON snapshots, checks species/category identity, and independently recalculates component mass and macros. The whole-recipe cooked-nutrition calculator remains unknown without sourced retention factors for every ingredient. Regression coverage is in `M2BuckwheatMassYieldSource20261206Test` and `tools/test_m2_cooked_component_nutrition_audit.py`.

The captured source-fact snapshot has SHA-256 `e80e86645d46edf22642405477f017b1be805cf97ae7d55872718201e453d894`. Full M2 acceptance remains open.
