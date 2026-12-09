# M2 source check: baked potato cooked component · 7 December 2026

## Independent source records

The raw input for `cur_baked_potato_cottage_cucumber` is 320 g of skin-on potato, USDA FoodData Central (FDC) 170026 / NDB 11352, “Potatoes, flesh and skin, raw.” FoodPlan bakes the whole pierced tubers until soft and serves the skin.

Bognár's 2002 report, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Table 21, PDF p. 32, has a “Potato, with peel, baked, barbecue” category. It reports yield including waste **0.81 ± 0.03**, edible-part yield **0.68 ± 0.03**, and `n=4`. The selected gross yield factor estimates a skin-on potato component; it does not estimate filling, side ingredients or the complete dish. [Earlier method and applicability review](M2_JACKET_POTATO_BAKED_MASS_YIELD_SOURCE_CHECK_20261206.md).

The cooked composition record is USDA FDC 170093 / NDB 11674, “Potatoes, baked, flesh and skin, without salt,” from the official USDA SR Legacy CSV archive release 2018-04. Archive SHA-256: `b80817294b8850530aaedf2e515c02593b1824f763a0ff356e5c2081643e6fd0`. The extracted raw and cooked records are pinned in [FDC 170026](evidence/m2-raw-potato-fdc-170026-sr-legacy-201804-20261207.json) (SHA-256 `d045dcb2749c77ce6ca2ccc6cb55bf5397b3c8dfc96386632f46452b0f4f777f`) and [FDC 170093](evidence/m2-cooked-potato-fdc-170093-sr-legacy-201804-20261207.json) (SHA-256 `7896429596b7db8325c28709bbd62579951c261128fe656f874bb8b6429e99f4`).

FDC 170093 per 100 g reports 93 kcal, 2.5 g protein, 0.13 g total lipid, 21.15 g carbohydrate by difference, and 74.89 g water. The source record does not identify a matched FoodPlan potato lot or document its cultivar, tuber size, oven conditions or endpoint. Bognár's yield and USDA's composition are separate records, not measurements from one batch.

## Bounded calculation

- Estimated cooked potato-component mass: `320 g × 0.81 = 259.2 g`; applying the source's ±0.03 gives an indicative range of 249.6–268.8 g.
- Component composition at the point estimate: **241.056 kcal**, **6.48 g protein**, **0.33696 g fat**, **54.8208 g carbohydrate**.
- The estimate is independent component arithmetic from a published yield category and a USDA cooked-food composition record. It is not a measured FoodPlan result and does not replace the recipe's raw-input nutrition basis.

No cooked nutrient-retention factor, whole-dish yield, whole-dish cooked K/P/F/C, filling or side-dish calculation, or retail cultivar/SKU/allergen claim is made. Full M2 remains open for whole-dish evidence and exact-SKU composition/traces.

## Exact source/test checkpoint

Source/test SHA [`f4a304261c35894f60978781d9d7f576852dd046`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f4a304261c35894f60978781d9d7f576852dd046) adds this eighth separately recalculated cooked component. Exact Android CI [#47893901761](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761) passed the independent cooked-component audit **8/8** [artifact #16093222103](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16093222103); the exact-SHA test correction history and remaining acceptance gaps are in [the Gauntlet](GAUNTLET_20261207_F4A3042.md).
