# Gauntlet · profile E pantry through Settings · 13 December 2026

## Exact checkout

- Repository: `xxiamadelxx-blip/foodplan-ai`
- Branch: `m4/integrated-retail-20261022`, draft PR #3
- Exact code/test SHA: [2f3a3e7be85cb8f195f15125bccf84cad23013d5](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/2f3a3e7be85cb8f195f15125bccf84cad23013d5)
- Android CI: [#49058564901](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901)

## Production UI flow

`FoodPlanScenarioFlowTest.substantialPantryStockReducesPurchasesWithoutChangingTheSelectedWeek`
starts with an empty production DataStore pantry and an already selected seven-
day week. The test adds three ingredients through the Settings pantry editor,
waits for each saved DataStore snapshot, and checks that each saved amount is
present. It then restores the selected week through the production planner,
verifies recipe IDs are unchanged, verifies the three stocked purchase needs
are zero, and checks that those products disappear from the live Products
screen. The test fixtures seed the profile and chosen week; the three pantry
entries themselves are entered through the real Compose UI.

This proves pantry deductions and menu stability for this emulator scenario.
It does not prove live store inventory, price savings, nutritional adequacy,
or physical-device behavior.

## Test history and verification

- The first UI attempt, Android CI [#49057299104](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49057299104), ran 131 tests and exposed a test-action mistake: `performScrollTo()` was called on the dialog's Save button, which has no scrollable parent. The other 130 UI tests passed; the 16/16 M5 emulator force-stop/cold-relaunch check also passed.
- Test-only fix [2f3a3e7](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/2f3a3e7be85cb8f195f15125bccf84cad23013d5) taps the enabled dialog button directly, matching how the UI presents it.
- Exact Android CI [#49058564901](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901) passed JVM/domain and APK gates, **131/131 Android UI tests**, and **16/16 M5 OS force-stop/cold-relaunch steps on an emulator**.
- M5 evidence [artifact #16653620358](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901/artifacts/16653620358), ZIP SHA-256 `e8f42c1ac0486e33f1f98147c81980480f51cbd9068ea5fe5cabe83e55d7aea5`.
- UI screenshots [artifact #16652809049](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901/artifacts/16652809049), ZIP SHA-256 `3d2041a13cb88e29b27b264df4726ee04fdf74a68bb3fd6702f68aa486ea7479`.
- QA debug APK [artifact #16653220244](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901/artifacts/16653220244); this is not a production-signed release.

## Fresh store-price and update evidence

- Manual M4 public read [#49058724328](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058724328) read **35/35** official Magnit pages. The production week has **28/31** exact gram-package conversions and a known subtotal of **7,847.58 ₽**; banana, egg, oil and the complete total remain UNKNOWN. Its exact source artifact and scope are recorded in [the M4 report](M4_PUBLIC_WEEK_PRICE_CHECK_20261213_2F3A3E7.md).
- M6 installed emulator update [#49058564902](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564902) passed `com.foodplan.ai` versionCode **8 → 9** and restored a synthetic profile. The test used a disposable CI signer. Artifact [#16652654396](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564902/artifacts/16652654396), ZIP SHA-256 `ccc2989f77cffa0bcc4faf22cd233a6f3e33209163bde3a8037d6725be9aa68f`, contains the explicitly unsigned and non-installable release APK. APK SHA-256 `310bea0c4afa76203cc5e4a67865c07e374ec06c9929bb46902d20f4bd91449f`. No production signer or physical device was used.
- Android CI's M2 gates still report documentary methods **150/150**, raw macros **150/150** across 36 ingredient IDs, and **9** cooked-component recalculations. Whole-dish yield/retention, dietary adequacy and current exact-SKU allergen/traces remain open.

## Next concrete task

Add a production UI counterfactual for a user-entered 900 g rice package when
the selected week needs less than 900 g. Verify the app prices one complete
package, explains the expected remainder, pre-fills the whole purchased amount
after confirmation, retains that surplus in pantry, removes the covered rice
need, and keeps the selected menu unchanged. Keep the user price clearly
marked as synthetic input in the test, not a retailer observation.

MVP acceptance remains OPEN: full-week package price, whole-dish nutrition,
physical-device verification and production signing are not established.
