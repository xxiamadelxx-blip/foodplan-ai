# M2 source check · stewed carrot component mass yield · 6 December 2026

## Published yield table

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002). [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 17 (PDF p. 28), “Weight yield factors by cooking of vegetables based dishes – root, tuber and stem vegetables, without potatoes,” lists **“Carrot, stewed”** as fresh/raw (`FR m.S`), cooking code `c`, edible-part yield **0.96 ± 0.01**, and **n=18**. The legend defines `FR` as fresh/raw, `m.S` as prepared with salt and spice, and `c` as stew, pressure stew, or microwave stew. The distinct adjacent row **“Carrot, stew”** is `FR m.Z`, a common recipe with other ingredients; its `0.92 ± 0.02` is not used as an isolated carrot factor. Bognár defines `±` as a 95% confidence interval (`p=0.05`) and cooked edible weight relative to ready-to-cook raw input.

The retrieved PDF was checked on 2026-12-06; local SHA-256: `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`. This digest identifies captured file bytes, not publisher authenticity or the underlying studies. The frozen row excerpt used by the regression has SHA-256 `19292f96e5449f690f14523e3dedb08e8fc5052899f01b9bfefab8a59f1c78ee`.

## FoodPlan applicability and limit

`cur_turkey_buckwheat` uses 140 g fresh/raw carrot pinned to USDA FDC 170393. Step 3 sautés turkey with onion and carrot in sunflower oil, then stews the mixture with added water until fully cooked. The selected Bognár row names the isolated carrot component and the same broad stewing category, so it supports only a **limited approximate carrot-component analogue**. This is not a direct method match: FoodPlan begins with a sauté in oil, shares the pot with turkey and onion, and does not specify salt/spice; the source row describes carrot prepared with salt and spice and gives no basis for oil uptake.

The nominal factor gives `140 g × 0.96 = 134.4 g` approximate cooked carrot component. Applying the source confidence interval arithmetically gives **133.0–135.8 g**. This is uncertainty around the published category mean, not FoodPlan batch variation or a guaranteed recipe range; the app stores only the nominal factor.

The factor applies only to carrot through recipe step 3. It does not estimate turkey, buckwheat, onion, oil uptake, added water, complete-dish finished mass, cooked K/P/F/C, nutrient retention, or a retail carrot cultivar/SKU. The `m.Z` common-recipe value `0.92` is not transferred. Whole-recipe yield and cooked nutrition remain UNKNOWN.

## Regression and acceptance boundary

`M2CarrotStewedMassYieldSource20261206Test` checks the frozen source excerpt and hash, table locator, factor type/value/step coverage, 134.4 g component arithmetic, documentary queue export, fail-closed recipe audit, and continued absence of a whole-dish yield or cooked-nutrition claim. This published component analogue is not a measured FoodPlan cooking trial, product-label clearance, independent external approval, or completion of M2 overall acceptance.

The test-only commit `9e2b31fdfcc179a6146068899887bf8d6d5c0d67` produced the expected red result in Android CI [#47653274502](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47653274502): the new test found no carrot factor (`NoSuchElementException`). The factor was added in `0bdad51`, and the latest source/test SHA `911aeb46ac9d9b6a6a62f4f1c025cd7fe5e09475` passed Android CI [#47657817298](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298), including the component regression, JVM/domain, debug APK, 81/81 emulator instrumentation and 8/8 M5 restart checks. M4 [#47657817231](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231) and M6 [#47657817195](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817195) passed. The component estimate does not certify the full recipe or close M2; see the [exact-SHA Gauntlet](GAUNTLET_20261206_911AEB4.md).
