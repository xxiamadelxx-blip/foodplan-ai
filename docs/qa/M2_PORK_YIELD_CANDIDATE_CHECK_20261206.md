# M2 cooking-yield candidate check · pork loin braise · 2026-12-06

## Candidate and sources

This bounded source check covers `cur_pork_buckwheat` (“Тушёная свинина с грибами и гречкой”), a distinct recipe from the rejected flank-steak yield candidate. The accepted documentary recipe method uses pork loin and a long simmer/braise; see the method record in `M2PublishedMethodBulkThirteenth20261206.kt` and [YAR-6 batch report](M2_YAR6_BULK20_THIRTEENTH_20261206.md).

FoodPlan's raw ingredient source is USDA FoodData Central ID **167818**, SR Legacy / NDB 10020: `Pork, fresh, loin, whole, separable lean and fat, raw` ([FDC page](https://fdc.nal.usda.gov/food-details/167818/nutrients)). The exact cooked counterpart is ID **167819**, NDB 10021: `Pork, fresh, loin, whole, separable lean and fat, cooked, braised` ([FDC page](https://fdc.nal.usda.gov/food-details/167819/nutrients)). The captured API responses report, per 100g:

| FDC record | Water | Energy | Protein | Fat | Carbohydrate |
|---|---:|---:|---:|---:|---:|
| 167818 raw | 66.92g | 198 kcal | 19.74g | 12.58g | 0g |
| 167819 cooked, braised | 58.27g | 239 kcal | 27.23g | 13.62g | 0g |

Captured response SHA-256: raw `752f34b98ad3ac7f2afda4f34b51a994462108984e9566f392e28fe80f109502`; cooked `ea059926ce19579adfb32b8673161516297215a77fc0a7fc95c8cc3283689115`. These per-100g values describe composition, not the mass yield or total retention from the raw input.

## Cooking-yield table comparison

The official USDA ARS *Table of Cooking Yields for Meat and Poultry, Release 2* workbook was downloaded 2026-12-06 ([XLSX](https://www.ars.usda.gov/ARSUserFiles/80400535/Data/retn/USDA_CookingYields_MeatPoultry02.xlsx), [PDF](https://www.ars.usda.gov/ARSUserFiles/80400535/Data/retn/USDA_CookingYields_MeatPoultry02.pdf)). Downloaded workbook SHA-256: `13bd2cec633841867bf8532ed57114c81f3791b9bcd35a396dec6a1b960773ff`.

The closest method row is NDB 10063, `Pork, fresh, loin, top loin (chops), boneless, separable lean and fat`, method `Braised`, cooking yield **73%**, `n=12`, SD 4.1 percentage points, range 62–84%, moisture change −24.9%, fat change −0.9% (2011). It matches species, lean-and-fat state and broad cooking method, but its study item is **boneless top-loin chops**. FoodPlan's nutrient record is **whole loin**, and the authored method does not identify its cut as top-loin chops. The exact cut/shape applicability needed to transfer 73% is not established by these sources.

## Decision

**No yield or retention factor accepted.** The USDA ARS 73% value is not applied to this recipe. FDC 167819's exact cooked/braised counterpart does not supply the mass balance or total macro-retention factors needed to derive one from per-100g concentration. No cooked weight or finished dish K/P/F/C estimate is added; the field remains UNKNOWN. The source evidence does not verify a retail SKU, label, allergy traces, or the physical recipe result.

This closes one distinct source inquiry with a specific applicability limit. It does not change the 150/150 documentary-method count and does not require physically cooking every recipe. If no exact applicable source is located for the next distinct candidate, move to an independent M3/M4 implementation task rather than reuse this row.
