# M2 source check · onion after pan-frying in lentil curry · 7 December 2026

## Published yield row

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002). [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 17 (PDF p. 28), “Weight yield factors by cooking of vegetables based dishes – root, tuber and stem vegetables, without potatoes,” lists **“Onion, transparent, roasted”** as fresh/raw (`FR m.F`), cooking code `d`, with edible-part yield **0.83 ± 0.02** and **n=3**. The legend defines `FR` as fresh/raw, `m.F` as a common German recipe with ingredients and fat uptake, and `d` as frying in a pan. The frozen row-and-legend text has SHA-256 `ba3cb290384006c5b1bc5fc904f668759533b89311a468bdd88d6eb60458854c`. The captured PDF SHA-256 is `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`.

## FoodPlan applicability and calculation

`cur_lentil_vegetable_curry` has **75 g raw onion**. Step 2 pan-fries it with chopped bell pepper in 10 g sunflower oil. Later steps add garlic, tomato, lentils and water, then simmer the combined dish. The source row is broadly comparable to the step-2 pan-frying operation and includes fat uptake, but it does not exactly match FoodPlan's shared onion-and-pepper pan, does not specify FoodPlan's oil quantity, and uses a translucent endpoint. The sample is small (`n=3`). This is a limited approximate analogy.

The nominal **intermediate component estimate** after step 2 is `75 g × 0.83 = 62.25 g`; applying the source interval arithmetically gives **60.75–63.75 g**. This interval is uncertainty around the source category mean, not a FoodPlan batch range. The factor is attached only to onion in step 2. The onion is simmered later, so this estimate is not final served onion mass. It does not estimate absorbed oil, bell-pepper mass, the complete curry yield, cooked K/P/F/C, nutrient retention or a retail SKU.

## Regression and acceptance boundary

`M2OnionLentilCurryPanFriedMassYieldSource20261207Test` pins the row, source snapshot and step mapping; checks the `62.25 g` arithmetic; verifies that the factor does not populate a whole-recipe yield or cooked nutrition; and confirms that no physical-trial or SKU-label clearance is inferred.

Fail-first evidence: test-only commit [`a72bf0355a4d8ad741b158f221ea45c5015d4ce7`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a72bf0355a4d8ad741b158f221ea45c5015d4ce7) ran Android CI [#47723365409](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47723365409). The build reached JVM tests and reported 406 tests with only this new test failing because the onion factor was absent. This is the intentional red step of the source-audit TDD sequence; it is not passing validation evidence.

The first implementation commit [`f914151c780f3295f2904d4546c3a198f8b1d61c`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f914151c780f3295f2904d4546c3a198f8b1d61c) reached the new regression assertion but failed because its description separated the exact phrase `approximate component-only` with the word “intermediate.” The arithmetic and source row were unchanged; the textual contract was corrected in [`b7062493b6a86ef9b5709aa981897e90a127b6e0`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/b7062493b6a86ef9b5709aa981897e90a127b6e0). Exact Android CI [#47724202656](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47724202656) passed static/JVM/APK and emulator jobs on that corrected source; the new onion regression therefore passed in the complete JVM suite. This records the assertion mismatch rather than treating the first implementation run as green.

This source extension adds one bounded component estimate. It does not change the recipe method fingerprint or close M2 overall acceptance.
