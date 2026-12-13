# Gauntlet · first generated week cold restart · 4b921f4a

## Scope

Verify the new-user production flow after its first generated week has been automatically saved: Android OS force-stop, a new app process, and restoration of the complete week and shopping list in the real UI. Keep the scanner test bounded to visible list rows and fail with missing labels.

## TDD and failure history

The initial test on 840fc0c9 proved the first saved week survived process death, but the shopping scanner used a fast full-screen fling and observed only 25 of 32 expected labels. The test reported 7 missing product names even though all seven days and 21 meals were restored. This was a harness visibility defect, not DataStore loss.

On 4b921f4a, the scanner uses the same short, slow, viewport-bounded gesture as the menu scanner, accumulates actual visible product labels, stops when all expected labels have appeared, and reports the remaining labels when it reaches its swipe limit. Two regression tests first failed before the helper existed, then passed for slow row scanning and fail-closed missing-row behavior.

## Local verification

- Focused host suite: 21/21 PASS.
- Full Python suite: 247/247 PASS.
- python3 tools/audit_m0.py: PASS.
- git diff --check: PASS.

## Exact-SHA Android evidence

Android CI [#49086645854](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49086645854) on code/test SHA [4b921f4aafe96123da4bfdd41c5f94e343e093f8](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/4b921f4aafe96123da4bfdd41c5f94e343e093f8) passed static/JVM checks, debug APK build, **134/134 Android UI tests**, and **31/31 M5 emulator force-stop/cold-relaunch steps**.

The new-user profile began without a saved week. The production UI generated the week, the test confirmed its DataStore save, called adb force-stop, and relaunched a different process: PID 5557 → 5676. The restored production UI showed all 7 days, all 21 meals, and every expected one of the 32 shopping labels. Existing batch-cooking, feedback, pantry, expiry, and kitchen-edit cold-restart checks also passed.

M5 artifact [#16665291903](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49086645854/artifacts/16665291903), ZIP SHA-256 c6c8acc1f49169db5572b6831f43a9ba4e1cefae394cadf47111cf2e2781d005. Android screenshot artifact [#16664604386](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49086645854/artifacts/16664604386), ZIP SHA-256 35002bb6e555393b439fd89de75623ea8cb7c17491d687e1c99e3d51e0c5fcf0. Both are GitHub Actions artifacts. This is emulator evidence; no physical Android device was tested.

## Related gates at the same checkpoint

- M2 documentary method review: 150/150 PASS.
- M2 raw K/P/F/C independent recalculation: 150/150 PASS across 36 ingredient IDs.
- M2 cooked-component recalculation: 9 records PASS.
- Overall M2 remains OPEN: whole-dish yield/retention, nutritional adequacy, and exact-SKU allergen labels/traces are not established.
- M4 manual live read [#49087347264](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49087347264) read 35/35 official Magnit product pages. Current week exact pack coverage is 28/31; known subtotal 7,847.58 ₽; banana, egg, oil and complete total UNKNOWN. At 356 ₽, 7 products cost 344.93 ₽ and 25 weekly needs remain uncovered. The full week is not shown as affordable.
- M6 update smoke [#49086645860](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49086645860) passed versionCode 8→9 with a disposable signer; its artifact is unsigned and non-installable. Production signing and physical update remain unverified.
- The MVP and release remain OPEN.

## Next action

Inspect the existing M2 evidence for a complete set of applicable numeric factors for estimated finished yield of an already-authored recipe. Add a factor only when ingredient state, cooking method, source locator and arithmetic all match the evidence contract. Keep the value UNKNOWN where they do not match. Recipe expansion is paused.
