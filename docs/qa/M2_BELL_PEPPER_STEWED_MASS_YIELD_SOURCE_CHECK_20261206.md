# M2 source check · stewed sweet-pepper component yield · 6 December 2026

## Published table entry

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002), Table 19, PDF p. 30. [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

The `Paprika, stew` row is fresh/raw (`FR m.Z`), cooking code `c`, with an edible-part yield of **0.74 ± 0.03** and **n=3**. The legend defines `FR` as fresh/raw, `m.Z` as prepared with ingredients from a common German recipe, and `c` as stewing, pressure stewing or microwave stewing. The table defines `±` as a confidence interval at p=0.05. The source's edible-part yield is cooked edible ingredient mass divided by ready-to-cook raw mass.

The FAO PDF was downloaded and checked on 2026-12-06. Its SHA-256 is `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`, identical to the captured PDF digest in the related Bognár component checks. This digest identifies retrieved file bytes; it does not authenticate the publisher or underlying studies. The exact row and legend were read from the PDF text at Table 19; an indexed excerpt of the same row was also found in a second public copy of the report.

Captured source fact:

> Bognár (2002), Table 19 PDF p. 30: “Paprika, stew”; raw state FR m.Z; cooking code c; edible-part yield 0.74 ± 0.03; n=3. Legend: FR=fresh/raw; m.Z=with ingredients from common German recipe; c=stew, pressure stew, microwave stew.

SHA-256 of this captured text: `9d012b5621772e5270856d2e71418fc778a46952eb3beb7ec9ecbdd74809557a`. The hash protects this stored excerpt only, not the PDF or source authenticity.

## FoodPlan applicability and limit

`cur_vegetable_chickpea_stew` uses **110 g raw red sweet bell pepper** (USDA FoodData Central ID 170108). The recipe warms onion in measured oil, adds zucchini and pepper, adds tomato and drained canned chickpeas, then stews the vegetables until soft. The Bognár row broadly matches fresh pepper cooked in a stew with other ingredients. It does not identify pepper color/cultivar, recipe ratios, pan geometry or the FoodPlan sequence, so the match is an **approximate component analogue** only; the source sample is small (`n=3`).

The nominal pepper-component estimate is **110 g × 0.74 = 81.4 g**. Applying the source's published interval arithmetically yields **78.1–84.7 g**. That is the source category's interval applied to this input mass, not a FoodPlan batch prediction or guarantee; the app stores only the nominal factor.

The estimate is attached only to the pepper component through the final stewing step. It does not estimate zucchini, tomatoes, chickpeas, onion, oil uptake, whole-ragout finished mass, cooked K/P/F/C, nutrient retention, physical cooking results or a retail pepper SKU. A separate broad-group, component-only tomato analogue is documented in [the tomato source check](M2_TOMATO_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md); whole-ragout yield and cooked nutrition remain UNKNOWN. Overall M2 remains OPEN.

## Regression and acceptance boundary

`M2BellPepperStewedMassYieldSource20261206Test` pins the table value, unit, source row, excerpt digest, food state and step coverage; checks the 81.4 g component calculation and review-queue export; and confirms the rest of the dish, full-recipe yield, cooked nutrition, physical trial and SKU-label clearance remain UNKNOWN/not verified. This is documentary source evidence, not a measured FoodPlan cooking result or completion of M2 overall acceptance.
