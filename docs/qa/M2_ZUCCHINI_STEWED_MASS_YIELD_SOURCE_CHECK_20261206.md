# M2 source check · stewed zucchini component yield · 6 December 2026

## Published table entry

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002), [full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 19 (PDF p. 30), “Weight yield factors by cooking of vegetable based dishes – flower and fruit vegetables,” lists **“Zucchini, stew”** as fresh/raw (`FR m.Z`), cooking code `c`, with an edible-part yield factor **0.73 ± 0.03** and **n=3**. The source legend defines `FR` as fresh/raw, `m.Z` as prepared with ingredients from a common German recipe, and `c` as stewing, pressure stewing or microwave stewing. The table's `±` is a 95% confidence interval (`p=0.05`). The downloaded PDF SHA-256 is `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`; it identifies the captured bytes, not publisher authenticity or underlying study data.

Frozen source-fact excerpt:

> Bognár (2002), Table 19 PDF p. 30: Zucchini, stew; raw state FR m.Z; cooking code c; edible-part yield 0.73 ± 0.03; n=3. Legend: FR=fresh/raw; m.Z=with ingredients from common German recipe; c=stew, pressure stew, microwave stew.

The excerpt digest covers this stored text, not the PDF or an authenticated publication: `c026a16580fc6f7ee6c3af4ae01842ec42eb353db269577d72ae486b6dee1c25`.

## FoodPlan applicability and limit

`cur_vegetable_chickpea_stew` uses **180 g raw skin-on zucchini**, pinned to USDA FoodData Central **169291**. Its published method review follows a tomato-and-chickpea vegetable stew. FoodPlan first warms onion in oil, adds zucchini and pepper, then tomatoes and drained canned chickpeas, and simmers until the vegetables soften. The Bognár category is a broad method analogue: it covers zucchini stewed with other ingredients, but does not specify FoodPlan's sauce, ingredient ratios, pan, simmer time or the source dish's ingredient identity. The published sample is small (`n=3`).

The nominal component estimate is **180 g × 0.73 = 131.4 g** approximate cooked zucchini. Applying the source interval arithmetically gives **126.0–136.8 g**; that is the source category's interval, not a FoodPlan batch range or guarantee. The app stores only the nominal factor.

The factor applies only to zucchini in the stewing step. It does not estimate pepper, tomato, chickpeas, oil uptake, added liquid, complete stew mass, cooked K/P/F/C, nutrient retention, or retail cultivar/SKU equivalence. A separate broad-group, component-only tomato analogue is documented in [the tomato source check](M2_TOMATO_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md); it still does not close the whole-stew yield or cooked nutrition gate. Whole-recipe finished yield and cooked nutrition remain UNKNOWN. This source inquiry does not require a physical trial or close M2 overall.

## Regression and exact-source status

`M2ZucchiniStewedMassYieldSource20261206Test` pins the source locator and excerpt digest, recipe fingerprint, ingredient/step coverage and component arithmetic. It also asserts that other ingredients, complete-dish yield, cooked nutrition, physical-trial evidence and SKU-label clearance remain unknown. The source-test CI result is recorded after the implementation Gauntlet completes.
