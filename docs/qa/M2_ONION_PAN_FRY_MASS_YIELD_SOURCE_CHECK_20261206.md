# M2 source check · pan-fried onion component mass yield · 6 December 2026

## Published yield table

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002). [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 17 (PDF p. 28), “Weight yield factors by cooking of vegetables based dishes – root, tuber and stem vegetables, without potatoes,” lists **“Onion, transparent, roasted”** as fresh/raw (`FR m.F`), cooking code `d`, with edible-part yield **0.83 ± 0.02** and **n=3**. The table legend defines `FR` as fresh/raw, `m.F` as a common German recipe with ingredients and fat uptake, and `d` as frying in a pan. Bognár defines edible-part yield relative to ready-to-cook raw ingredient weight; `±` is a 95% confidence interval (`p=0.05`). The distinct “Onion, brown, roasted” row (`0.42 ± 0.03`, `n=3`) is not applicable and is not used.

The retrieved PDF was checked on 2026-12-06; local SHA-256: `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`. This digest identifies the captured file bytes, not publisher authenticity or the underlying studies. The frozen row/legend fact has SHA-256 `ba3cb290384006c5b1bc5fc904f668759533b89311a468bdd88d6eb60458854c`.

## FoodPlan applicability and limit

`cur_beef_cabbage_shchi` uses 65 g raw onion pinned to USDA FDC 170000. Step 3 fries the onion with grated carrot in sunflower oil until soft, then step 4 transfers the cooked vegetables to the soup. This is broadly comparable to the source's pan-fried transparent onion with fat uptake, but not an exact match: FoodPlan's onion is cooked in a shared pan with carrot, the source uses an unspecified common German accompaniment, and “until soft” is less specific than a transparent endpoint. The source sample is small (`n=3`). The row supports only a **limited approximate onion-component analogue**.

The nominal component estimate is `65 g × 0.83 = 53.95 g`. Applying the source interval arithmetically gives **52.65–55.25 g**; this is uncertainty around the published category mean, not a FoodPlan batch range or guarantee. The app stores only the nominal factor.

This factor applies only to onion in step 3. It does not estimate carrot, absorbed oil, added water, beef, cabbage, potato, full soup mass, cooked K/P/F/C, nutrient retention, or a retail onion cultivar/SKU. Whole-recipe yield and cooked nutrition remain UNKNOWN.

## Regression and acceptance boundary

`M2OnionPanFriedMassYieldSource20261206Test` pins the row and source snapshot hash, limits the factor to onion/step 3, checks the 53.95 g component arithmetic and review-queue export, and confirms that whole-soup yield/cooked nutrition remain absent. The source supports only an approximate component calculation; it is not a measured FoodPlan trial, an external recipe approval, product-label clearance, or completion of M2 overall acceptance.

## Test-first implementation record

Test-only commit 9cf45500b272727e825e9aab6644d9d26e57c0ee added the regression before the factor existed. Android CI [#47660795417](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47660795417) produced the expected red result: 389 JVM tests completed and the new onion-factor assertion failed because no factor was present.

Implementation commit 6be6e1aac03610655f8c5b0644046bbe04bbebd9 on the isolated TDD branch passed Android CI [#47661307311](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47661307311), including the domain/JVM suite, debug APK, emulator UI suite, and M5 ADB cold-restart evidence. The same source tree was cherry-picked into PR commit 18c1a894083761d9e8c0cd6d0a628e220f51ba3c. Exact PR Android CI [#47661836230](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47661836230) passed JVM/APK and **81/81** emulator instrumentation tests, 0 failed/0 skipped; the M5 ADB force-stop/cold-relaunch check passed **8/8**. Artifact IDs and remaining gates are recorded in the [exact-SHA Gauntlet](GAUNTLET_20261206_18C1A89.md).

M4 run [#47661836267](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47661836267) is a separate fail-closed external-source result, not a code-test failure: the host's robots check returned ROBOTS_UNAVAILABLE, leaving 0/35 current product prices verified. No repeat request was made. M6 unsigned packaging passed; this does not sign or release the APK.
