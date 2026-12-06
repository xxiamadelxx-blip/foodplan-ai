# M2 source check · stewed broccoli component mass yield · 6 December 2026

## Published yield table

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002). [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 19 (PDF p. 30), “Weight yield factors by cooking of vegetable based dishes – flower and fruit vegetables,” lists **“Broccoli, stew”** as fresh/raw (`FR m.S`), cooking code `c`, with edible-part yield **1.02 ± 0.02** and **n=3**. The row gives no with-waste factor. The table legend defines `FR` as fresh/raw, `c` as stew, pressure stew, or microwave stew, and `m.S` as prepared with salt and spice. The table describes the edible-part factor as cooked edible weight over ready-to-cook raw input; added cooking water is not part of the raw input basis. The printed `±` is a 95% confidence interval (`p=0.05`).

The retrieved PDF was checked 2026-12-06; local SHA-256: `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`. The digest verifies captured file bytes, not publisher authenticity or underlying studies. The frozen source fact used by the regression has SHA-256 `204cf0528da012395619f79bc708eca14a7a0e62153621b2ed9ff1329ddd1677`.

## FoodPlan applicability and limit

`cur_tofu_veg_rice` uses 180 g raw broccoli pinned to USDA FDC 321900. Step 3 heats oil and garlic, adds broccoli and a little water; step 4 waits for it to soften before adding tofu. Its published method source, Home Chef’s [tofu and broccoli stir-fry](https://www.homechef.com/meals/tofu-and-broccoli-stir-fry-standard), describes cooking broccoli with a little water in a covered skillet until tender, warming tofu, and serving over cooked grains. The FoodPlan steps have the same water-softening stage, although they do not explicitly say to cover the skillet. This supports only a **limited approximate component analogue**. The source category uses salt and spice (`m.S`), while the authored recipe specifies garlic and oil but no salt; the small sample (`n=3`) further limits transfer.

For the broccoli-only estimate, the nominal factor gives `180 g × 1.02 = 183.6 g` approximate cooked broccoli component. Applying the source interval arithmetically gives approximately **180.0–187.2 g**. This is the reported confidence interval for the source category, not a FoodPlan batch range; the app stores only the nominal factor.

The factor applies only to broccoli across the softening stage, recipe steps 3–4. It does not estimate tofu, cooked rice, garlic/oil uptake, added water, the complete dish’s finished mass, cooked K/P/F/C, nutrient retention, or a retail broccoli cultivar/SKU. Whole-recipe yield and cooked nutrition remain UNKNOWN.

## Regression and acceptance boundary

`M2BroccoliStewedMassYieldSource20261206Test` checks the frozen numeric source fact and hash, table locator, factor/type/step coverage, 183.6 g component arithmetic, documentary queue export, fail-closed audit, and the continued absence of a whole-dish yield or cooked-nutrition claim. It is source evidence, not a measured FoodPlan cooking trial, product-label clearance, or completion of M2 overall acceptance.

The test-only commit `bf302c589827b403e320f2ed6fa81deebfc6ba2c` was pushed before implementation. Android CI [#47648274914](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47648274914) reached the new test and failed at line 10 with `NoSuchElementException` because the factor was absent; this was the expected red result. The final implementation SHA and green exact-SHA CI evidence will be recorded in the Gauntlet after the code is pushed and verified.
