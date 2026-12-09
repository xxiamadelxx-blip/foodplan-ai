# M2 source check · cooked pasta component composition · 2026-12-07

## Candidate and source identity

The candidate is `cur_mushroom_pasta` («Паста с шампиньонами и томатами»), whose first step boils 90 g of dry pasta. FoodPlan's dry ingredient source is USDA FoodData Central (FDC) 168927, “Pasta, dry, unenriched.” The matching SR Legacy item is FDC 168928, “Pasta, cooked, unenriched, without added salt.” The two entries share food category 20 (“Cereal Grains and Pasta”) and are paired in the source archive by NDB numbers 20420 and 20421.

The records were normalized from USDA's official [SR Legacy CSV release](https://fdc.nal.usda.gov/download-datasets/). The downloaded [archive](https://fdc.nal.usda.gov/fdc-datasets/FoodData_Central_sr_legacy_food_csv_2018-04.zip) has SHA-256 `b80817294b8850530aaedf2e515c02593b1824f763a0ff356e5c2081643e6fd0`, matching the archive pinned for the existing pork component. The food rows list publication date 2019-04-01. Exact selected source rows, lookups and archive provenance are preserved in the [dry snapshot](evidence/m2-raw-pasta-fdc-168927-sr-legacy-201804-20261207.json) and [cooked snapshot](evidence/m2-cooked-pasta-fdc-168928-sr-legacy-201804-20261207.json); their SHA-256 values are respectively `7117aca34e4e676c2b1f5393a852838f469cc25f0ffe4bbdc61fce7ed05fd5c7` and `4b26c2f55f85d153eefc8049dbd88e0aa4f3971c3e7179cab29d7fa6afbb3a6b`.

## Published composition

All values below are per 100 g from the five matching nutrient records in the official `food_nutrient.csv` member. Nutrient derivation codes are from the archive's `food_nutrient_derivation.csv` lookup: `1` = Analytical and `49` = Calculated.

| FDC item | Energy | Protein | Total fat | Carbohydrate by difference | Water |
|---|---:|---:|---:|---:|---:|
| Dry 168927, NDB 20420 | 371 kcal (row 1399677; calculated) | 13.04 g (1399608; analytical, 6 points) | 1.51 g (1399625; analytical, 8 points) | 74.67 g (1399676; calculated) | 9.9 g (1399633; analytical, 9 points) |
| Cooked 168928, NDB 20421 | 158 kcal (row 1399757; calculated) | 5.8 g (1399739; analytical, 19 points) | 0.93 g (1399729; analytical, 19 points) | 30.86 g (1399756; calculated) | 62.13 g (1399728; analytical, 26 points) |

The cooked FDC record does not state its cooking protocol. Its energy and carbohydrate rows are calculated (`d=49`, zero data points); protein, fat and water rows are analytical (`d=1`, with the point counts above). This distinction is retained in the source capture and exact archive-row snapshots.

## Component calculation and limits

The already documented yield factor is 2.45 for recipe step 1: 90 g dry pasta × 2.45 = **220.5 g estimated cooked pasta component**. It comes from three commercial durum-wheat spaghetti samples in Carpentieri, Larrea-Wachtendorff and Ferrari (2024), [Table 6 and §2.7](https://doi.org/10.3389/frfst.2024.1416654): cooked-vs-dry weight gains at `t = 0` are 141, 146 and 148 g per 100 g dry pasta, whose arithmetic mean implies a 2.45 cooked/dry ratio. The study is an approximate analogue: FoodPlan's generic FDC dry pasta does not specify shape, brand or durum formulation.

Applying the cooked FDC composition to that estimated component mass gives **348.39 kcal, 12.789 g protein, 2.05065 g fat and 68.0463 g carbohydrate**. This combines a published yield analogue with an independent per-100 g USDA cooked-food record; it is not a matched cooking batch or nutrient-retention measurement. The cooked record also does not specify the method used to prepare its pasta.

This is **pasta component evidence only**. It does not estimate mushrooms, tomatoes, garlic, oil, sauce or whole-dish cooked mass and K/P/F/C. The recipe's raw-input nutrition remains unchanged; full cooked nutrition, nutrient retention, measured yield and physical cooking-trial evidence remain **UNKNOWN**. No store product or allergen label is cleared by this source check.

A separate USDA retention-table screen found no energy, protein, fat or carbohydrate factors for boiled-and-drained pasta; see the [macronutrient-retention source check](M2_PASTA_MACRONUTRIENT_RETENTION_SOURCE_CHECK_20261207.md). No nutrient-retention factor is inferred from the cooked FoodData Central record.

## Implementation verification

The component record is attached to the existing reviewed method in `M2PublishedMethodReviewBatch3_20261024.kt`. The independent audit pins both SR Legacy records, archive provenance, raw/cooked NDB pair and source-row nutrient values. Regression coverage requires the audit to recalculate this component and to reject a cooked NDB mismatch even if the local snapshot hash is updated.

The Kotlin regression also checks component-only arithmetic and keeps whole-dish cooked nutrition and finished yield unknown. Exact-SHA Android CI [#47833576729](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729) passed on source/test SHA [32edc7bfe240d1d9b52e4076a5ee27e6309b187a](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/32edc7bfe240d1d9b52e4076a5ee27e6309b187a). The independent cooked-component audit passed **7/7** with zero failed queue/component records; its pinned result is [saved JSON](evidence/m2-cooked-component-audit-32edc7b.json) and [workflow artifact #16066258621](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16066258621). JVM tests/debug APK and emulator smoke also passed. This does not close overall M2.
