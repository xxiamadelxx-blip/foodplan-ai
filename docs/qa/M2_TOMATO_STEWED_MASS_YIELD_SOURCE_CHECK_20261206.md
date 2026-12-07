# M2 source check · stewed tomato component yield · 6 December 2026

## Published table entry

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002), Table 19, PDF p. 30. [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 19 lists the broad row **`Fruit vegetables, stew`**, raw state `FR m.Z`, cooking code `c`, edible-part yield **0.76 ± 0.09** and **n=3**. It is a category row, **not a tomato-specific measurement**. The legend defines `FR` as fresh/raw, `m.Z` as prepared with ingredients from a common German recipe, and `c` as stewing, pressure stewing or microwave stewing. The table defines `±` as a confidence interval at p=0.05.

The FAO PDF was downloaded and checked on 2026-12-06. Its SHA-256 is `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`, identical to the captured PDF digest in related Bognár component checks. This digest identifies retrieved file bytes; it does not authenticate the publisher or the underlying measurements.

Captured source fact:

> Bognár (2002), Table 19 PDF p. 30: ‘Fruit vegetables, stew’; raw state FR m.Z; cooking code c; edible-part yield 0.76 ± 0.09; n=3. Legend: FR=fresh/raw; m.Z=with ingredients from common German recipe; c=stew, pressure stew, microwave stew.

SHA-256 of this captured text: `a1eb2fb4c21251a9c834f396c45ac024618ea1be063fb355035df5f3177b3839`. This hash protects the stored excerpt only, not the PDF or source authenticity.

## FoodPlan applicability and limit

`cur_vegetable_chickpea_stew` uses **170 g raw ripe red tomato**, pinned to USDA FoodData Central ID **170457**. FoodPlan adds fresh tomato with drained canned chickpeas after warming onion, zucchini and bell pepper, then simmers until the vegetables soften. Bognár's broad fruit-vegetable category is compatible with a limited stew-component estimate, but it does not identify whether tomatoes were among the measured group or specify FoodPlan's recipe ratios, pan or tomato cultivar. This is a **weak, broad category analogue only**; the sample is small (`n=3`).

The nominal tomato-component estimate is **170 g × 0.76 = 129.2 g**. Applying the source interval arithmetically yields **113.9–144.5 g**. That is the category interval applied to this input mass, not a FoodPlan batch prediction or guarantee; the app stores only the nominal factor.

The estimate is attached only to tomato at the final stewing step. It does not estimate zucchini, pepper, chickpeas, onion, oil uptake, complete stew mass, cooked K/P/F/C, nutrient retention, physical cooking results or a retail tomato SKU. Separate component analogues for [zucchini](M2_ZUCCHINI_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md) and [bell pepper](M2_BELL_PEPPER_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md) do not make the whole-recipe yield known. Overall M2 remains OPEN.

## Regression and acceptance boundary

`M2TomatoStewedMassYieldSource20261206Test` pins the category row, excerpt digest, ingredient state and step coverage; checks the 129.2 g tomato calculation and review-queue export; and confirms that other ingredients, whole-recipe yield, cooked nutrition, physical trial and SKU-label clearance remain UNKNOWN/not verified. This is documentary source evidence, not a measured FoodPlan cooking result or completion of M2 overall acceptance.
