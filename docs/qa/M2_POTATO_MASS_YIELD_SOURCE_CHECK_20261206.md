# M2 source check · potato component mass yield · 6 December 2026

## Published yield table

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002). [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 21 (PDF p. 32), “Weight yield factors by cooking of vegetable based dishes – potato and potato products,” lists **“Potato, with peel, baked, barbecue”** with raw product `FR o.Z`, cooking codes `e/g`, yield factor **0.81 ± 0.03 including waste**, **0.68 ± 0.03 edible part**, and **n=4**. The report defines a yield factor as cooked weight divided by ready-to-cook ingredient weight; cooking media such as fat are excluded from the input denominator. The table decodes `e` as oven cooking with hot air and `g` as grill, broil or barbecue. These are tabulated summary data based on available literature and the authors' own analytical work, not four measurements made on the FoodPlan recipe.

The retrieved PDF was checked on 2026-12-06; local SHA-256: `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`. This digest identifies the downloaded file bytes; it does not authenticate the publisher or the cited underlying studies.

## FoodPlan applicability and limit

`cur_turkey_potato_cheese_bake` uses 115 g of the catalogue's raw skin-on potato ingredient. It cuts the potato into roughly 2.5 cm pieces, broils it on a tray with mushrooms and measured sunflower oil for about 20–25 minutes, turning periodically; the turkey and cheese are broiled afterward. The table category matches skin-on potato and oven/grill dry heat, but it does not pin cultivar, exact piece geometry, broiler distance, heat intensity, or the mixed tray. Its n=4 factor is therefore an **approximate potato-component analogue**, not a FoodPlan batch measurement or exact-method result.

For a component-only estimate, the candidate factor is the table's **0.81 including-waste** value, rather than its 0.68 edible-part value. FoodPlan's recipe basis is raw skin-on potato and the skin is retained through cooking. The estimate is 115 g × 0.81 = **93.15 g** cooked potato component, with the source's stated ±0.03 interval corresponding to approximately 89.7–96.6 g. The interval is not currently represented by the app's single-factor model.

The factor must not be applied to mushrooms, turkey, cheese, oil uptake or the complete recipe. It does not establish finished bake mass, cooked K/P/F/C, nutrient retention, or retail cultivar/SKU equivalence. Full-dish yield and cooked nutrition remain UNKNOWN.

As context only, Galoburda, Murniece & Karklina (2013), [“The Amount of Fat Absorbed by Non-Stored and Stored Potatoes after Frying and Roasting”](https://doi.org/10.7763/IJBBB.2013.V3.228), reports 20–31% weight loss for freshly harvested peeled potato halves roasted at 210 ± 5 °C for 25 ± 1 minutes and 15–30% after storage. Those ranges reinforce cultivar/storage/method variability; they are not substituted for the Bognár table factor because the product and preparation differ.

## Test-first implementation and exact-source result

The regression `M2PotatoMassYieldSource20261206Test` checks the table locator, captured numeric fact and SHA-256, the `0.81` factor, applicability caveats, potato-only scope, and absence of whole-dish yield or cooked-nutrition claims. The test-first commit intentionally failed because the factor was not yet present; subsequent assertion wording was aligned to the captured source snapshot. The final implementation is at exact source/test SHA `c58510d3c791949301d6a7b2a025823259048726`.

- Android CI [#47638161731](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47638161731): `static-and-unit` and `emulator-smoke` both **PASS**; debug APK assembled, JVM suite passed, and emulator UI smoke passed. M5 evidence is artifact [#15983002811](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47638161731/artifacts/15983002811); device type is emulator, not physical Android.
- M4 [#47638161592](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47638161592) and M6 [#47638161449](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47638161449) passed on the same SHA. M4 remained partial and M6 remained unsigned; neither result closes its milestone.

This source regression permits an **approximate cooked potato-component estimate only**. Full M2 remains open for other applicable evidence, independent review, and actual product label/trace evidence. See the [exact-SHA Gauntlet report](GAUNTLET_20261206_C58510D.md).

A separate later source check added an approximate skin-on boiled/steamed potato-component factor for `cur_salmon_potato_salad`; it is documented in [M2_POTATO_BOILED_MASS_YIELD_SOURCE_CHECK_20261206.md](M2_POTATO_BOILED_MASS_YIELD_SOURCE_CHECK_20261206.md) and included in the exact-SHA report for `951d1f8`.
