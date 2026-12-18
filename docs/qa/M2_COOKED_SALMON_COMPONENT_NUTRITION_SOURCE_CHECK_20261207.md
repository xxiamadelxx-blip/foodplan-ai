# M2 source check · cooked salmon component nutrition · 7 December 2026

## FDC records and identity

- Raw reference: USDA FoodData Central FDC **2684441**, “Fish, salmon, Atlantic, farm raised, raw” (Foundation). The official JSON is retained at [raw snapshot](evidence/m2-raw-salmon-fdc-2684441-20261207.json), SHA-256 `f1d89588dba2edc25d7f7a538aace870fc424147dc95dc1a07c2e73e16f28141`. It identifies NCBI taxon `8030`, FoodOn category “atlantic salmon (raw)”, and the finfish/shellfish food group.
- Cooked composition: USDA FoodData Central FDC **175168**, “Fish, salmon, Atlantic, farmed, cooked, dry heat” (SR Legacy; published 2019-04-01). The official JSON is retained at [cooked snapshot](evidence/m2-cooked-salmon-fdc-175168-20261207.json), SHA-256 `a3419b59da0b0c110fe6e3f64ea1b4e1aec40ff55d5f04724c4535f96e91d349`. It shares the finfish/shellfish food group and its title names farmed Atlantic salmon. This cooked record contains neither an NCBI taxon nor a FoodOn category, so the audit does not claim an exact raw/cooked taxonomy pair.

FDC 175168 reports these values per 100 g:

| Nutrient | Published value | Record support |
|---|---:|---|
| Energy | 206 kcal | Calculated; 0 data points |
| Protein | 22.1 g | 2 data points |
| Total lipid | 12.4 g | 2 data points |
| Carbohydrate by difference | 0 g | Assumed zero; 0 data points |
| Water | 64.8 g | 2 data points |

The FDC entry names a dry-heat state but does not report the exact technique, time, temperature, endpoint, piece size, or batch. The record's energy and carbohydrate values have limited underlying support as stated above.

## FoodPlan component and calculation

`cur_salmon_tomato_millet_bake` uses **190 g** of raw farm-raised Atlantic salmon in recipe step 3. Its separately sourced yield analogue is documented in [the salmon roasting source check](M2_SALMON_ROASTED_COMPONENT_YIELD_SOURCE_CHECK_20261207.md): Głuchowski et al. report mean cooking loss of 11.6% for farmed Atlantic salmon roasted in foil at 180 °C for 23 minutes to a 70 °C core. The derived yield is `1 - 0.116 = 0.884`, giving an estimated salmon component mass of `190 g × 0.884 = 167.96 g`.

Applying the cooked FDC composition to that estimated component mass gives approximately **345.9976 kcal, 37.11916 g protein, 20.82704 g fat, and 0 g carbohydrate for the salmon component only**. These digits preserve the reference arithmetic; they do not imply batch precision or measured FoodPlan nutrition.

The sources are not a matched batch. The published yield study used larger 276 ± 21 g portions at 70 °C; FoodPlan uses 190 g, covers it with tomato and oil in foil, and stops at 63 °C. The source paper also has conflicting replication descriptions. The FDC record identifies dry heat but not the specific cooking conditions. No nutrient-retention factor is calculated.

This estimate does not cover millet, tomato, oil uptake, assembly, plate additions, whole-dish finished mass, or the recipe's cooked K/P/F/C. The raw-input nutrition estimate remains unchanged. No retail SKU/allergen evidence is added, and no physical cooking trial is claimed.

## Independent audit boundary

The cooked-component audit pins both FDC JSON byte hashes, checks the raw salmon taxon and product descriptions/group, checks the existing step-3 yield record, and independently recalculates component mass and K/P/F/C. On exact source/test SHA [`bc7d39a8bc96aa10982a478531a47b721e6a4375`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/bc7d39a8bc96aa10982a478531a47b721e6a4375), Android CI's [independent component artifact #16050919708](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16050919708) reported **5/5 required components PASS**, including salmon with the arithmetic above. The gate states `overall_m2_acceptance=OPEN_NOT_EVALUATED_BY_THIS_CHECK`. This component-only estimate is not nutrient retention or full-recipe evidence.
