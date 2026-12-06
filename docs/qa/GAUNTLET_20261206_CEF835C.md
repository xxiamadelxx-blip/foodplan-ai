# Exact-SHA Gauntlet · `cef835c5a71d9b07b848d5379cd0b8be28d22ad1` · 6 December 2026

## Scope and result

This report records the current exact-source checkpoint on branch `m4/integrated-retail-20261022`, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), based on `m2/sku-evidence-gap-inventory-20261020`. The source/test SHA is **`cef835c5a71d9b07b848d5379cd0b8be28d22ad1`**.

The three source-pinned workflow runs passed: [Android CI #47634374357](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374357), [M4 #47634374457](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374457), and [M6 #47634374344](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374344). All four PR checks (`static-and-unit`, `emulator-smoke`, `live-public-price`, `packaging-only`) were green. This is a green engineering checkpoint; milestone and distribution gates below remain open where evidence is incomplete.

## Implementation in this checkpoint

Added a source-backed **approximate mass yield for the buckwheat component only** in `cur_pork_buckwheat`. The cited 2016 study reports 264.52 g cooked groats from 100 g dry loose whole roasted buckwheat (rounded factor 2.65×). FoodPlan's documented method and the study's water ratio, simmer time, and rest time differ, so the factor is explicitly approximate. It estimates 212.0 g from this recipe's 80 g dry groats. It does not estimate pork, mushrooms, complete-dish yield, cooked macros, nutrient retention, or a retailer SKU. Those values remain UNKNOWN. Full citation, captured fact, applicability limits, and PDF digest are in [the source check](M2_BUCKWHEAT_MASS_YIELD_SOURCE_CHECK_20261206.md).

Test-first history is retained: test-only commit `9371e08` failed on the two expected missing-factor assertions; implementation commit `2b22f50` exposed one case-sensitive wording assertion; `cef835c` corrected that assertion and passed the exact-SHA Gauntlet. No failed attempt was discarded from this history.

## Exact-SHA verification

- **JVM and debug APK:** Android CI `static-and-unit` succeeded; Gradle reported `BUILD SUCCESSFUL in 3m 3s` for the JVM test and debug APK task. The M2 source regression checks the captured fact, table locator, method mismatch, numeric factor, and component-only scope. The final test suite passed.
- **Android instrumentation:** **81/81 passed**, 0 failed or skipped in the emulator run. The workflow log records `Starting 81 tests` and `Finished 81 tests`.
- **M5 persistence smoke:** **8/8** ADB force-stop → cold-relaunch steps passed on an emulator. [Artifact #15981805400](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374357/artifacts/15981805400) records `device_type=EMULATOR` and `physical_android_verified=false`; no physical handset was tested.
- **M2 source review output:** [Queue artifact #15980679930](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374357/artifacts/15980679930) contains 150 documentary-reviewed rows. `cur_pork_buckwheat` carries the 2.65× component estimate and its captured source evidence. This does not close full M2.
- **M3 production-week export:** [Artifact #15981785143](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374357/artifacts/15981785143) records 7 days, 21 meals, 31 required ingredients and `PASS_AGGREGATION_ONLY`. Nutritional adequacy and whole-week affordability are not established.
- **M4 public price and pack evidence:** [Run #47634374457](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374457), [artifact #15980658567](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374457/artifacts/15980658567): 35/35 public product pages were observed; exact price and pack counts cover 28/31 week ingredients. The known subtotal is **780,296 kopeks = 7,802.96 ₽**. Banana, egg, and oil purchase counts are UNKNOWN, so the complete week total and budget fit remain UNKNOWN.
- **M6 packaging:** [Run #47634374344](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374344), [artifact #15980813674](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374344/artifacts/15980813674): `com.foodplan.ai`, versionCode 8, release package 9,070,739 bytes, unsigned and `installable=false`. Disposable per-run signer smoke passed but does not verify a persistent release signer. Update compatibility and a distributable signed APK remain unverified.
- **QA debug APK:** [Artifact #15981058736](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374357/artifacts/15981058736) is a valid debug APK for QA, package `com.foodplan.ai`, versionCode 8, SHA-256 `be7ba73fd80dd703990a768133c1f56f704baa8fd0aefd4d4136ba905a44b76a`. It is not a release-signed distribution APK.

## Acceptance state and next task

- **M2:** 150/150 documentary method rows are reviewed. Full M2 remains OPEN for broader applicable cooked-yield and nutrient-retention evidence, independent review of applicability/calculations, and SKU/trace-label evidence. A component estimate is not whole-recipe validation.
- **M3:** weekly aggregation passes; nutrition adequacy and affordable completeness remain OPEN.
- **M4:** live page observation passes; complete week pricing and package conversion remain OPEN for 3/31 products.
- **M5:** emulator relaunch coverage passes; physical-device QA remains OPEN.
- **M6:** debug build and packaging checks pass; persistent signing, update compatibility, and an installable distribution APK remain OPEN.

**Next concrete task:** test-first source check for a cooked potato-component mass yield in `cur_turkey_potato_cheese_bake`. Accept a factor only if a published source reports a numeric paired input/output mass and its product and method applicability can be stated; otherwise record the blocker and leave the component and full-dish yield UNKNOWN. Do not apply a component factor to the complete bake.
