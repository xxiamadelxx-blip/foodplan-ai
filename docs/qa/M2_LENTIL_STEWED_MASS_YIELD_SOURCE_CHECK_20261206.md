# M2 source check · stewed lentil component yield · 6 December 2026

## Published table entry

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002), Table 20, PDF p. 31. [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

The `Lentils, boiled / stewed` row identifies a dried product (`TP m.S`), cooking codes `a/c`, edible-part yield **2.73 ± 0.06** and **n=6**. The legend defines `TP` as dried product, `m.S` as prepared with salt and spice, `a` as boiling/pressure boiling and `c` as stewing/pressure or microwave stewing. The table defines `±` as a confidence interval at p=0.05. Its edible-part yield is the cooked edible ingredient mass relative to ready-to-cook raw mass.

The FAO PDF was downloaded and checked on 2026-12-06. Its SHA-256 is `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`, identical to captured bytes in related Bognár component checks. This digest identifies the retrieved file; it does not authenticate the publisher or the underlying measurements.

Captured source fact:

> Bognár (2002), Table 20 PDF p. 31: ‘Lentils, boiled / stewed’; raw state TP m.S; cooking codes a/c; edible-part yield 2.73 ± 0.06; n=6. Legend: TP=dried product; m.S=with salt and spice; a=boil, pressure boil; c=stew, pressure stew, microwave stew.

SHA-256 of this captured text: `2eb748dccf2babc2f9b81d6f2bb500b3f81a5f9584e6f61bfc247b36f42a71ff`. This hash protects the stored excerpt only, not the PDF or source authenticity.

## FoodPlan applicability and limit

`cur_lentil_vegetable_curry` uses **100 g dried lentils**, pinned to USDA FoodData Central ID **172420**. FoodPlan boils the dry lentils nearly tender, combines them with sautéed onion and bell pepper plus tomato, garlic and a little water, then simmers until the lentils soften and the mixture thickens. The source row broadly covers dried lentils boiled or stewed, but it includes salt and spice and does not specify lentil variety, water ratio, draining or FoodPlan's ingredient mix. This is therefore a **limited approximate lentil-component analogue**, not an exact recipe match. The source sample is `n=6`.

The nominal cooked-lentil component estimate is **100 g × 2.73 = 273 g**. Applying the source interval arithmetically yields **267–279 g**. That is the source category's interval applied to this input mass, not a FoodPlan batch prediction or guarantee; the app stores only the nominal factor.

The estimate is attached only to lentils at the final stewing step. It does not estimate vegetables, oil uptake, sauce water, whole-curry finished mass, cooked K/P/F/C, nutrient retention, physical cooking results or a retail lentil SKU. Overall M2 remains OPEN.

## Regression and acceptance boundary

`M2LentilStewedMassYieldSource20261206Test` pins the factor, source row, excerpt digest, food state and step coverage; checks the 273 g component arithmetic and review-queue export; and confirms that other ingredients, whole-recipe yield, cooked nutrition, physical trial and SKU-label clearance remain UNKNOWN/not verified. This is documentary source evidence, not a measured FoodPlan cooking result or completion of M2 overall acceptance.
