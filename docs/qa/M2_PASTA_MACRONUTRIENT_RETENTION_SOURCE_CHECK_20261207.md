# M2 source check · USDA boiled-pasta nutrient retention factors · 7 December 2026

## Decision

**No kcal/protein/fat/carbohydrate retention factor is adopted for `cur_mushroom_pasta`.** USDA's Release 6 includes a boiled-and-drained pasta row, but its 26 listed nutrient records contain vitamins, minerals, alcohol and choline. It has no macro records for energy, protein, total lipid or carbohydrate by difference. Mineral phosphorus is not protein. The recipe keeps `RAW_EDIBLE_INPUT_ESTIMATE`; its component-only cooked-pasta estimate is not changed by this screen.

## Official source and exact row

The primary source is the USDA Agricultural Research Service Nutrient Data Laboratory, *USDA Table of Nutrient Retention Factors, Release 6 (2007)*. The official [dataset page](https://www.ars.usda.gov/northeast-area/beltsville-md-bhnrc/beltsville-human-nutrition-research-center/methods-and-application-of-food-composition-laboratory/mafcl-site-pages/nutrient-retention-factors) links the [PDF](https://www.ars.usda.gov/ARSUserFiles/80400535/Data/retn/retn06.pdf) and [ASCII data file](https://www.ars.usda.gov/ARSUserFiles/80400535/Data/retn/retn06.txt). Both were retrieved read-only on 2026-12-07 with HTTP 200.

- PDF: 126,629 bytes, SHA-256 `53ea1b82008226d8f4d24998d10a19995268bf64cd63da87543d0b94e6c8af8f`.
- ASCII data: 557,859 bytes, SHA-256 `5b71867f6649e801db3bf88c6cd1887b0673e853d4ba94aa0af2b3c091e983f9`.
- Exact ASCII row: retention code `0381`, food-group code `20`, `PASTA,BOILED,DRAINED`; the normalized row excerpt hash is pinned in the [evidence JSON](evidence/m2-usda-retn06-pasta-20261207.json).
- The USDA document defines true retention as `(cooked nutrient concentration × cooked food mass) / (raw nutrient concentration × raw food mass) × 100`. The boiled-and-drained row is method-compatible with FoodPlan step 1 at a broad food-group level, but does not identify the exact shape, brand or FDC product.

The source row has 26 nutrient records. The required USDA nutrient numbers are absent: `208` energy (kcal), `203` protein, `204` total lipid and `205` carbohydrate by difference. The row does contain nutrient `305`, “Phosphorus, P” at 85%; that is the mineral phosphorus and cannot be interpreted as protein. The complete source row, all 26 nutrient numbers and factors, file hashes, exact record locator, and absent-target check are retained in the evidence JSON.

## FoodPlan applicability and limits

`cur_mushroom_pasta` uses 90 g of dry, unenriched pasta, USDA FDC 168927/NDB 20420, then boils and drains it at step 1. The source row's cooking description broadly matches. The table provides no kcal/protein/fat/carbohydrate retention values, so none can be derived for this ingredient from this source. No macro factor or cooked-recipe K/P/F/C estimate was added.

The paired USDA cooked composition record FDC 168928/NDB 20421 gives per-100-g cooked pasta values, but does not state its cooking method or a matched raw/cooked sample and weight pair. It is therefore not a true retention measurement for the FoodPlan recipe. The separate 2.45 yield analogue remains an approximate pasta-component mass estimate only.

The source screen does not establish whole-dish finished yield, cooked K/P/F/C, nutrient retention, a physical cooking result, retail equivalence, or label/allergen clearance. Full M2 remains **OPEN**.

## Regression boundary

The Kotlin regression now requires the pasta review to keep `RAW_EDIBLE_INPUT_ESTIMATE` and to contain no energy/protein/fat/carbohydrate retention factor. The retained source snapshot records the exact USDA row and verifies the target nutrient numbers are absent. Exact Android CI [#47838707528](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47838707528) passed on `7c39d2fc97e29058a5cb46b380c29aa54b98de52`, including the static/JVM/APK job and emulator UI job. See the [exact Gauntlet](GAUNTLET_20261207_7C39D2F.md). No factor was added; full M2 remains OPEN.
