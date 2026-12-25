# FoodPlan AI · Exact-SHA Gauntlet · 2026-12-06

**Branch:** `m4/integrated-retail-20261022` · draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), based on `m2/sku-evidence-gap-inventory-20261020`.

**Verified source/test SHA:** `eea97ea5b278f1796294879329d34b0371244ee5`. The Android CI, live public price workflow, and M6 packaging workflow all passed on this exact code SHA: [Android CI #47623841783](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841783), [M4 #47623841683](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841683), and [M6 #47623841704](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841704).

## Exact-run results

- **JVM and debug APK: PASS.** Android CI built the debug APK and ran the JVM suite successfully. The source-only M2 evidence export and actual seven-day plan exports also succeeded.
- **Android emulator: PASS.** Instrumented UI suite: **81/81** with zero failures or skips. ADB force-stop followed by cold relaunch: **8/8**. Evidence [artifact #15976858482](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841783/artifacts/15976858482) is explicitly emulator evidence; a physical phone was not tested.
- **M2 documentary methods: PASS, 150/150.** Current queue [artifact #15976054526](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841783/artifacts/15976054526); per-recipe evidence [artifact #15976862611](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841783/artifacts/15976862611). No physical preparation of all recipes is required.
- **M3 week aggregation: PASS_AGGREGATION_ONLY.** Actual production export [artifact #15976344498](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841783/artifacts/15976344498): **7 days, 21 meals, 31 shopping ingredients**. This does not prove nutritional adequacy or complete-week affordability.
- **M4 live public prices: PASS for observed pages; full week remains unknown.** [Run #47623841683](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841683) read **35/35** public pages. The independent week audit found exact package and price coverage for **28/31** required ingredients and a known subtotal of **780,296 kopecks (7,802.96 ₽)**. Banana, egg and oil purchase counts remain unknown. Evidence [artifact #15976717910](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841683/artifacts/15976717910).
- **M6 packaging: PASS; distributable release remains blocked.** [Artifact #15976772718](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841704/artifacts/15976772718) is an unsigned, non-installable release build. The debug APK for development QA is [artifact #15976248719](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841783/artifacts/15976248719). Neither artifact is a public release APK.

## M2 component-yield update

For `cur_beef_zucchini_rice`, FoodPlan has an approximate yield factor of **3.01** for the 85 g dry-rice component, giving **255.85 g estimated cooked rice**. It comes from a published study of 25 Sri Lankan Indica varieties using complete water absorption. The source does not establish the cultivar of FoodPlan's USDA FDC rice, the basis of its water ratio, or the result for this recipe's actual batch. See [M2 rice source check](M2_RICE_YIELD_SOURCE_CHECK_20261206.md).

The estimate is limited to rice. It does not set measured `cookedYieldGrams`, whole-dish `estimatedFinishedYieldGrams`, cooked K/P/F/C, nutrient retention, beef yield, or retail-SKU equivalence. The full dish's finished mass remains **UNKNOWN**; the flank candidate remains rejected for a product-state mismatch. The existing deeper intake artifact [#15976668447](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47623841783/artifacts/15976668447) is not an acceptance count for the documentary-method gate.

## Still open and next action

- Full M2 requires source-appropriate yield and nutrient-retention evidence where available, external checking of applicable methods, and separate SKU-label/trace evidence for allergy use. UNKNOWN values remain unknown. Do not turn ingredient factors into a full-recipe yield without coverage for every mass change.
- M3 nutritional adequacy and complete-week budget acceptance remain open.
- M4 total weekly price remains unknown for three unit conversions.
- M5 physical-device QA remains open.
- M6 persistent release signing and install/update acceptance remain open.

**Next task:** investigate a source-backed cooked-weight estimate for a distinct dry-pasta ingredient, with applicability limited to the documented pasta type and method. Do not reuse the rejected flank or pork factors.
