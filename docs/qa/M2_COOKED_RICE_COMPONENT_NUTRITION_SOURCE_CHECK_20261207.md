# M2 source check · cooked rice component nutrition · 7 December 2026

## Component and yield basis

`cur_beef_zucchini_rice` contains **85 g** of raw white long-grain unenriched rice, cooked in recipe step 1. The accepted source check [M2_RICE_YIELD_SOURCE_CHECK_20261206.md](M2_RICE_YIELD_SOURCE_CHECK_20261206.md) records a published yield factor **3.01** from a study of 25 Sri Lankan Indica rice varieties. The study reports complete water absorption with a 1:2.25 rice-to-water ratio but does not say whether that ratio is by mass or volume. FoodPlan specifies covered cooking until soft without a water ratio or cultivar.

The result is **85 g × 3.01 = 255.85 g** estimated cooked rice component. It remains a component-only analogue, not a measured FoodPlan batch or an exact factor for a particular rice package.

## USDA source records

- Raw source: USDA FDC **2512381**, “Rice, white, long grain, unenriched, raw” (Foundation). Captured official JSON: [raw snapshot](evidence/m2-raw-rice-fdc-2512381-20261207.json), SHA-256 `03981c9b59688db0935f90fd4901ad6777b501f339a3a49b6a507699d518d4a4`. Its FoodOn category is “long-grain white rice (uncooked)” and NCBI taxon is `4530`.
- Cooked composition source: USDA FDC **169757**, “Rice, white, long-grain, regular, unenriched, cooked without salt” (SR Legacy, last updated 2019-04-01). Captured official JSON: [cooked snapshot](evidence/m2-cooked-rice-fdc-169757-20261207.json), SHA-256 `3e27b78ccba425f1c564da65c66111244732d20e8013c251b670035c5e5f6fc6`. It shares NCBI taxon `4530` and FoodOn category “long-grain white rice (cooked)”. The independent audit pins these source records and checks that the raw/cooked taxonomy and rice state align.

FDC 169757 reports the following per 100 g:

| Nutrient | Published amount | Record support |
|---|---:|---|
| Energy | 130 kcal | Calculated/imputed; 0 data points |
| Protein | 2.69 g | 20 data points |
| Total lipid | 0.28 g | 6 data points |
| Carbohydrate by difference | 28.2 g | Calculated/imputed; 0 data points |
| Water | 68.4 g | 23 data points |

FDC 169757 does not specify its cooking method. The component source summary is frozen in code with SHA-256 `de31cacbcf709c459f4d2a8def94b498fc43cbab17c0015c876ff177471bb04f`; this digest protects the captured summary, not the USDA source bytes or the source measurements.

## Component-only arithmetic

Applying the cooked FDC composition to the **estimated** 255.85 g rice component gives approximately **332.605 kcal, 6.882365 g protein, 0.71638 g fat and 72.1497 g carbohydrate**. This is an explicit estimate using a published cooked-food reference, not a raw-to-cooked nutrient-retention calculation.

It does not estimate beef, zucchini, tomato, oil uptake, plate additions, finished dish mass, whole-recipe cooked K/P/F/C or dietary adequacy. The recipe's raw-input nutrition estimate is unchanged. No physical cooking trial or retail SKU/allergen review was performed.

## Acceptance boundary

The evidence is limited to the rice component at step 1. Its yield factor comes from a different published cultivar group and an unspecified ratio basis; the cooked FDC composition has no method description and calculated/imputed zero-point energy and carbohydrate values. These are stated model limits, not guarantees. The independent queue audit recalculates the rice record and arithmetic; it does not declare the full recipe independently verified and does not close M2 overall.
