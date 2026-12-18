# M2 source check · boiled millet component yield · 7 December 2026

## Published yield table

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition report BFE-R-02-03 (Karlsruhe, 2002). [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 29 (PDF p. 38), “Weight yield factors by cooking of cereal based dishes – grains and flakes,” lists “Millet (shacked corn), boiled” as dried/raw (`TR m.S`), cooking code `a`, with an edible-part yield factor **2.40 ± 0.02** and **n=3**. The legend defines `TR` as dried/raw, `a` as boil or pressure boil, and `m.S` as prepared with salt and spice. The table defines `±` as a confidence interval at `p=0.05`. The methods section says yield factors use ready-to-cook ingredients without the water used for boiling.

The retrieved PDF was checked on 2026-12-07; local SHA-256: `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`. The digest identifies downloaded file bytes; it does not authenticate the publisher or underlying measurements. The captured source fact is frozen in code with SHA-256 `0855408890d86f7d60f943c3a78f2225a942ba22482a7bb234466d1a7fef14f8`.

## FoodPlan applicability and limit

`cur_salmon_tomato_millet_bake` uses 80 g of generic raw dry millet (USDA FDC 169702). Step 1 rinses the grain and boils it separately until tender. The source row matches the raw dry grain and boiling method at a broad category level, but it reports millet with salt and spice while FoodPlan lists no salt or spices. The source does not pin the millet species/cultivar, water ratio, grain preparation details, or draining conditions for this recipe. With only **n=3**, it is an approximate analogue, not a factor measured for this FoodPlan ingredient lot or batch.

Applying the source's nominal edible-part factor to the authored dry input gives `80 g × 2.40 = 192 g` as an approximate **boiled millet component** estimate. The report's confidence interval belongs to its source category and is not a prediction interval for FoodPlan's batch; the app stores only the nominal factor.

The estimate is limited to millet after authored step 1. It does not estimate salmon, tomatoes, oil uptake, mixed-dish assembly, whole-recipe finished yield, cooked K/P/F/C, nutrient retention, or exact retail SKU equivalence. Whole-dish yield and cooked nutrition remain **UNKNOWN**. The raw-input nutrition basis remains unchanged.

## Regression and acceptance boundary

`M2MilletBoiledComponentYieldSource20261207Test` checks the frozen source fact and digest, Table 29 locator, normalized ratio, millet/step mapping, 192 g component calculation, preservation of the separate salmon estimate, review-queue export, source-number and captured-text tamper rejection, and continued UNKNOWN whole-recipe yield and cooked nutrition. This is documentary component evidence, not a measured cooking trial, product-label review, or completion of M2 overall acceptance.
