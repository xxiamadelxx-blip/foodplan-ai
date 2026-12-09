# M2 source check · boiled broccoli component mass yield · 6 December 2026

## Published yield table

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002). [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 19 (PDF p. 30), “Weight yield factors by cooking of vegetable based dishes – flower and fruit vegetables,” lists **“Broccoli, boiled”** as fresh/raw (`FR m.S`), cooking code `a`, with an edible-part yield factor **1.11 ± 0.02** and **n=3**. The table gives no with-waste factor for this row. Its legend defines `FR` as fresh/raw, `a` as boiling or pressure-boiling, and `m.S` as prepared with salt and spice. The source defines the edible-part yield as cooked edible weight divided by ready-to-cook raw ingredient weight; water used for boiling is excluded from the input basis. The table legend states that `±` is a 95% confidence interval (`p=0.05`).

The retrieved PDF was checked on 2026-12-06; local SHA-256: `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`. The digest identifies the downloaded file bytes; it does not authenticate the publisher or the underlying studies. The captured table facts are frozen in code with SHA-256 `b7af2d420b58ff4fc2bacf7d833771407ad24f0bb84f4fa34fab2aa0ede4746c`.

## FoodPlan applicability and limit

`cur_broccoli_cheese_pasta_sauce` uses 235 g of raw broccoli pinned to USDA FDC 321900. Step 2 divides it into florets and boils them until fully soft; step 3 purees them with milk and garlic. The source category directly matches fresh/raw broccoli and boiling, but its `m.S` preparation uses salt and spice while the FoodPlan step uses plain water. The small source sample (`n=3`) and the method difference support only a **limited approximate component analogue**, not an exact yield for this ingredient lot or FoodPlan batch.

For the component estimate, the source's edible-part factor is used: `235 g × 1.11 = 260.85 g` approximate cooked broccoli component. Applying the source interval arithmetically gives approximately **256.15–265.55 g**. This is the reported confidence interval for the source category, not a FoodPlan batch range; the app stores only the nominal factor.

The factor applies to broccoli at step 2 only. It does not estimate later puree/sauce mass, milk/garlic changes, pasta, full-recipe finished yield, cooked K/P/F/C, nutrient retention, or retail broccoli cultivar/SKU equivalence. Full-dish yield and cooked nutrition remain UNKNOWN.

## Regression and acceptance boundary

`M2BroccoliBoiledMassYieldSource20261206Test` checks the frozen source fact and hash, the Table 19 locator, the factor, the separate step coverage, the 260.85 g component calculation, review-queue export, and the continued absence of full-recipe yield/cooked-nutrition claims. This remains documentary source evidence; it is not a measured cooking trial, package-label clearance, or completion of M2 overall acceptance.

The regression was first pushed test-only at `dc9415874aff4b18d5a94967305f1ca8a9bc6d06`; Android CI [#47644367743](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47644367743) failed at the new assertion while the factor was absent, as expected. Two intermediate full runs exposed wording/case mismatches in the test assertions; those assertions were corrected before the final exact-source run. SHA `f2ab7e732d0a482be6fe6b7fbe5513bd4e61b27f` passed Android CI [#47645722636](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47645722636), including the broccoli source regression, the **81/81** Android instrumentation suite and the **8/8** emulator force-stop/cold-relaunch check. M4 [#47645722702](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47645722702) and M6 [#47645722668](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47645722668) also passed their scoped checks. The documentary queue artifact [#15985769226](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47645722636/artifacts/15985769226) contains the factor on the exact recipe fingerprint. See the [exact-SHA Gauntlet](GAUNTLET_20261206_F2AB7E7.md). This remains limited component evidence, not full M2 acceptance.
