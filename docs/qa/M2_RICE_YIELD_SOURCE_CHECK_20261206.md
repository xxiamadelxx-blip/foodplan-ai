# M2 · rice-component yield source check · 6 December 2026

## Source and captured fact

This report records the original yield-only review. The later cooked-rice component evidence is documented in [M2_COOKED_RICE_COMPONENT_NUTRITION_SOURCE_CHECK_20261207.md](M2_COOKED_RICE_COMPONENT_NUTRITION_SOURCE_CHECK_20261207.md); it adds only cooked-component composition and does not change the full-dish UNKNOWN status below.

The candidate source is Gunawardana et al., “Standardized yield factors and grain hydration in Sri Lankan Indica rice varieties: applications in nutritional assessment and contaminant exposure,” *Applied Food Research*, article 102104 (2026), [DOI 10.1016/j.afres.2026.102104](https://doi.org/10.1016/j.afres.2026.102104). Its abstract reports a standardized domestic method for 25 Sri Lankan Indica varieties, a 1:2.25 rice-to-water ratio with complete water absorption, and a yield factor of 3.01; 100 g raw Indica rice produced 301 ± 17 g cooked rice.

The source fact snapshot saved in the Kotlin evidence record is:

> This study developed and validated a standardized domestic cooking procedure for 25 Sri Lankan Indica rice varieties to establish yield factors (YF). Rice samples underwent standardized cooking using a 1:2.25 rice-to-water ratio with complete water absorption. The yield factor was 3.01; 100 g raw Indica rice produced 301 ± 17 g cooked rice.

Snapshot SHA-256: `48b6b8cdb85778f0c7c58cbf033de4439fb0ea9105b0fc3ffca2c04145fa2e64`. The digest protects the stored excerpt bytes; it does not authenticate the DOI page or the article's measurements.

FoodPlan's rice nutrition source is [USDA FoodData Central 2512381](https://fdc.nal.usda.gov/food-details/2512381/nutrients), “Rice, white, long grain, unenriched, raw.” The reviewed recipe is `cur_beef_zucchini_rice`, with 85 g dry rice in step 1.

## Applicability decision

Store the article's central value as an **approximate component-yield estimate for the rice step only**. At 85 g, `85 × 3.01 = 255.85 g` estimated cooked rice. The source reports `±0.17`; its abstract does not specify whether this is a standard deviation, confidence interval, or another summary, so FoodPlan does not present it as a guaranteed range.

This is not an exact factor for a known retail rice lot. The study concerns 25 Sri Lankan Indica varieties, while the FDC record identifies white long-grain unenriched rice without a cultivar. The abstract does not state whether its 1:2.25 ratio is measured by mass or volume. FoodPlan's step says to cook the dry rice covered until soft, but specifies no ratio. These differences are recorded in `applicabilityNotes`; the value must remain visibly limited to an analogue estimate and is not transferred to beef, zucchini, tomato or oil.

The estimate does **not** set `cookedYieldGrams`, does not populate full-recipe `estimatedFinishedYieldGrams`, does not produce cooked K/P/F/C or nutrient-retention factors, and does not verify an actual SKU. The whole dish's cooked mass remains **UNKNOWN**. The rejected 81% USDA flank value remains rejected for the separately documented lean-only beef mismatch in [the flank check](M2_COOKING_YIELD_SOURCE_CHECK_20261206.md).

## Regression coverage and status

The exact-SHA JVM regression asserts the source link, captured-fact digest, 3.01 component calculation, step coverage and continuing UNKNOWN values for beef and the full dish. The documentary count remains unchanged; this source inquiry does not certify the entire M2 review queue or close the overall M2 gate. No physical cooking test was performed.
