# M2 source check · stewed white cabbage component mass yield · 6 December 2026

## Published yield table

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002). [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 18 (PDF p. 29), “Weight yield factors by cooking of vegetables based dishes – leafy vegetables,” lists **“White cabbage, stewed”** as fresh/raw (`FR o.Z`), cooking code `c`, with edible-part yield **0.93 ± 0.11** and **n=3**. `o.Z` means without any ingredients. Code `c` covers stew, pressure stew, or microwave stew. The source defines yield as cooked mass over ready-to-cook input, excluding cooking water from the denominator. Its `±` is a 95% confidence interval (`p=0.05`). The neighboring “White cabbage, stew” row is a different preparation (`FR m.Z`, with ingredients from a common German recipe), and is not the selected row.

The retrieved PDF was checked on 2026-12-06; local SHA-256: `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`. This digest identifies captured file bytes, not publisher authenticity or the underlying studies. The frozen source fact used by the regression has SHA-256 `4566830bb5766c7ef0da194e071a2a9558aa0f2bea2b646f3bfba88983f51730`.

## FoodPlan applicability and limit

`cur_pork_cabbage` uses 250 g raw white cabbage pinned to USDA FDC 2346407. Step 3 adds the vegetables and a little water, then simmers them covered until the pork is cooked. The recipe's published method source also sears pork, adds cabbage and liquid, and simmers covered until tender. This supports the broad stewing category for a **limited approximate cabbage-component analogue**. It is not a direct measurement of this mixed dish: the Bognár row describes plain cabbage without added ingredients, while FoodPlan cooks cabbage with pork, carrot, onion, and oil; the cook time is determined by the pork. The small source sample (`n=3`) and broad confidence interval further limit transfer.

For the cabbage-only estimate, the nominal factor gives `250 g × 0.93 = 232.5 g` approximate cooked cabbage. Applying the source confidence interval arithmetically gives **205–260 g**. This interval describes uncertainty around the source category mean, not FoodPlan batch-to-batch variation or a guaranteed recipe range; the app stores only the nominal factor.

The factor applies only to cabbage in step 3. It does not estimate pork, carrot, onion, oil, added water, complete-dish finished mass, cooked K/P/F/C, nutrient retention, or a retail cabbage cultivar/SKU. Whole-recipe yield and cooked nutrition remain UNKNOWN.

## Regression and acceptance boundary

`M2WhiteCabbageStewedMassYieldSource20261206Test` checks the source row and frozen snapshot hash, factor type/value/step coverage, 232.5 g component arithmetic, review-queue export, fail-closed recipe audit, and continued absence of a whole-dish yield or cooked-nutrition claim. This published component analogue is not a measured FoodPlan cooking trial, product-label clearance, external recipe approval, or completion of M2 overall acceptance.

## Exact source/test validation

The latest source/test SHA is `911aeb46ac9d9b6a6a62f4f1c025cd7fe5e09475`. Android CI [#47657817298](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298) passed after a retry, with JVM/domain, debug APK, **81/81** emulator instrumentation, and **8/8** force-stop/cold-relaunch checks. M4 [#47657817231](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231) and M6 [#47657817195](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817195) also passed. The original component implementation's red test and wording correction are in the [40bd exact-SHA report](GAUNTLET_20261206_40BD08D.md); the latest full results and limitations are in [the 911 report](GAUNTLET_20261206_911AEB4.md).
