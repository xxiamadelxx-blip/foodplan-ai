# M2 source check · boiled/steamed potato component · 6 December 2026

## Published yield table

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002). [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

Table 21 (PDF p. 32) has separate entries for **“Potato, with peel, boiled”** (`FR o.Z/m.S`, cooking code `a`) and **“Potato, with peel, steamed”** (`FR o.Z/m.S`, cooking code `b`). Each reports a yield factor with waste of **0.98 ± 0.01** and an edible-part factor of **0.80 ± 0.02**. The source reports **n=86** for boiling and **n=50** for steaming; these are separate rows and are not pooled. Code `a` means boiling/pressure-boiling and `b` means steaming/pressure-steaming. The report defines yield factor as cooked weight divided by ready-to-cook ingredient weight; cooking media are excluded from the denominator.

The retrieved PDF SHA-256 is `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`, matching the earlier source check. This digest identifies the downloaded bytes; it does not authenticate the publisher or underlying cited studies. Captured table facts are frozen in code and hashed as `1d2071e2451bc7c0523ff79e25af1013042aba0e7cb0d2ffeb783d3f07309fe0`.

## FoodPlan applicability and limit

`cur_salmon_potato_salad` contains 260 g of `potato`, whose pinned reference is explicitly raw potato with skin (USDA FDC 170026). Its first step now says to retain the skin and either boil the chunks or steam them until tender. The Food Network method snapshot for this warm salmon and potato salad steams the potatoes. The Bognár table has matching skin-on rows for both alternatives, with the same reported mean and interval; the values remain separate source rows rather than a pooled estimate.

The component estimate is **260 g × 0.98 = 254.8 g** after boiling or steaming. Using the table's ±0.01 interval gives approximately **252.2–257.4 g**. This is a source-based population analogue, not a weighed FoodPlan batch. The report does not specify cultivar, chunk geometry, pot/steam conditions, or this recipe's portion.

The factor applies to the skin-on potato component in step 1 only. It does not estimate salmon, cucumber, yogurt, oil uptake, dressing mass, full-salad cooked yield, cooked K/P/F/C, nutrient retention, or retail cultivar/SKU equivalence. The app's single-factor model does not retain the source interval. The finished salad yield and cooked nutrition remain UNKNOWN.

## Test and acceptance boundary

The regression checks the frozen source fact and hash, both separate table-row sample counts, the exact recipe fingerprint, the 254.8 g component estimate, and the absence of full-recipe yield/cooked nutrition claims. M2 documentary readiness remains source review; it is not a measured cooking trial or label clearance.

Exact source/test SHA `951d1f826140c6bde52a7b7f45670ca90f5cdd34` passed Android CI [#47641669258](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47641669258), including `static-and-unit` (JVM/domain tests and APK build) and `emulator-smoke`. The queue artifact [#15984566819](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47641669258/artifacts/15984566819) contains the new factor at the matching frozen recipe fingerprint. M4 [#47641669283](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47641669283) and M6 packaging [#47641669219](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47641669219) also passed on this SHA; neither closes its full acceptance gate.
