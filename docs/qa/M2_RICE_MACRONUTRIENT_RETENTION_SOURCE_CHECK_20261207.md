# M2 source check · USDA rice macronutrient retention factors · 7 December 2026

## Decision

**No kcal/protein/fat/carbohydrate retention factor is adopted for `cur_beef_zucchini_rice`.** USDA's Release 6 contains a rice row with cooking water used, but its 26 listed records contain vitamins, minerals, alcohol, and choline. The row has no retention records for energy, protein, total lipid, or carbohydrate by difference. The recipe remains on `RAW_EDIBLE_INPUT_ESTIMATE`; no cooked-rice macro factor was added.

## Official source and exact row

The primary source is the USDA Agricultural Research Service Nutrient Data Laboratory, *USDA Table of Nutrient Retention Factors, Release 6 (2007)*. The official [dataset page](https://www.ars.usda.gov/northeast-area/beltsville-md-bhnrc/beltsville-human-nutrition-research-center/methods-and-application-of-food-composition-laboratory/mafcl-site-pages/nutrient-retention-factors) links the [PDF](https://www.ars.usda.gov/ARSUserFiles/80400535/Data/retn/retn06.pdf) and [ASCII data file](https://www.ars.usda.gov/ARSUserFiles/80400535/Data/retn/retn06.txt). The ASCII file was retrieved read-only on 2026-12-07 with HTTP 200.

- ASCII data: 557,859 bytes, SHA-256 `5b71867f6649e801db3bf88c6cd1887b0673e853d4ba94aa0af2b3c091e983f9`.
- Exact row: retention code `0432`, food-group code `20`, `RICE,WHITE/BROWN,COOKED,WATER USED`.
- The row has 26 nutrient records. The required USDA nutrient numbers are absent: `208` energy (kcal), `203` protein, `204` total lipid, and `205` carbohydrate by difference.
- Mineral phosphorus is nutrient `305`; it is not protein. The complete exact row, all 26 records, source hash, and absent-target check are retained in the [evidence JSON](evidence/m2-usda-retn06-rice-20261207.json).

The `WATER USED` row is the closer broad category for FoodPlan's step 1, which cooks rice covered until soft without discarding the cooking water. It does not identify the long-grain variety, cultivar, water ratio, or a matched FoodPlan sample.

## FoodPlan applicability and limits

`cur_beef_zucchini_rice` uses 85 g of dry white long-grain unenriched rice, USDA FDC 2512381. Its published 3.01 raw-to-cooked mass ratio is an approximate rice-component yield from 25 Sri Lankan Indica varieties; it is not a nutrient-retention factor. See the [rice yield check](M2_RICE_YIELD_SOURCE_CHECK_20261206.md).

The paired cooked USDA FDC 169757 composition record reports cooked-rice K/P/F/C but does not state its cooking method or provide a matched raw/cooked sample and weight pair. It therefore cannot be converted into FoodPlan nutrient-retention factors. The component arithmetic remains an explicitly limited cooked-food composition estimate; it does not alter the recipe's raw-input nutrition basis. See the [cooked rice component check](M2_COOKED_RICE_COMPONENT_NUTRITION_SOURCE_CHECK_20261207.md).

This screen does not establish the whole dish's finished yield, cooked K/P/F/C, nutrient retention, physical cooking results, or retail SKU equivalence. The complete mixed-dish yield and cooked nutrition remain **UNKNOWN**, and full M2 remains **OPEN**.

## Regression boundary

The Kotlin regression keeps the rice review on `RAW_EDIBLE_INPUT_ESTIMATE` and rejects any energy/protein/fat/carbohydrate retention factor. The Python evidence audit reparses the pinned USDA row, checks all 26 nutrient records and their digest, and rejects a forged macronutrient row. These checks preserve the evidence boundary; they do not close M2 overall.
