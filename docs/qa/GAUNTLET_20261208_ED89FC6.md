# Gauntlet · `ed89fc6` · 8 December 2026

## Checkout

- Repository: `xxiamadelxx-blip/foodplan-ai`
- Branch: `m4/integrated-retail-20261022`
- Source/test commit: [`ed89fc67f5ea52c1481edf42d270ecb2963dab4f`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/ed89fc67f5ea52c1481edf42d270ecb2963dab4f)
- Draft PR: [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3)
- Exact Android CI for this source commit: **pending push**.

## Delivered in this package

- Connected saved user price data to the active weekly Products screen and the
  limited-budget fallback.
- Added explicit user-entered package weight and timestamp, kept prices scoped
  by city/store, and limited use to 30 days after confirmation.
- Calculated whole-package count, purchase cost and expected remainder from the
  declared weight. A legacy price without package weight cannot prove cost.
- Kept current eligible retailer observations ahead of user estimates and
  refused mass-based manual conversion for pieces, peel and can contents.
- Fixed the legacy quantity-only pantry update so it does not carry a prior
  expired date. The explicit editor still writes the user-entered date.
- Isolated the full-flow Android test in its own `filesDir` and
  `applicationContext` to avoid touching the installed app's DataStore.
- Added domain, Compose and DataStore regression tests.

## Local verification on `ed89fc6`

| Check | Result |
|---|---:|
| `:domain:test` | **459/459 passed** |
| `python3 -m unittest discover -s tools -p 'test_*.py'` | **226/226 passed** |
| `python3 tools/audit_m0.py` | PASS |
| `python3 tools/audit_no_runtime_ai.py` | PASS |
| `git diff --check` | PASS |
| Android assemble / instrumentation | Pending GitHub Actions; local workspace has no Android SDK |

## Previous exact runtime evidence

The immediate parent code `a9c9d68` was checked by Android run
[#47962105700](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105700):

- Static/JVM/APK job passed.
- Android emulator suite ran **95 tests, 3 failures**. `FoodPlanAppFlowTest`
  failed on null `applicationContext` from instrumentation `Context`; two
  pantry persistence tests failed because `savePantryGrams` retained an old
  expired date. Both root causes are fixed and have regressions in `ed89fc6`.
- Independent M5 force-stop/cold relaunch passed **8/8 on an emulator**. This
  was an emulator result, not a physical phone test.
- Screenshot artifact [#16124337692](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105700/artifacts/16124337692)
  was uploaded.

M6 update/profile restore passed in
[#47962105686](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105686)
using a temporary test signer. M4 offline gates passed in
[#47962105685](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105685);
the PR guard skipped public retailer reads, so that run supplies no current
price evidence.

## Still open

- Exact Android compile, full UI suite, manual-price DataStore test and the
  isolated onboarding → taste survey → plan → replacement → shopping journey
  on `ed89fc6`.
- The automatic weekly menu refiner does not yet accept user-entered prices;
  those prices currently affect displayed basket cost and the partial-budget
  fallback.
- Complete current prices/facings, full-week affordability, nutritional
  adequacy, profiles A–E, physical Android verification and persistent release
  signing remain open.

## Next task

Push `ed89fc6`, inspect exact-SHA Android CI and screenshot artifacts, fix any
new compile/UI/runtime failures, then pass explicit user-price inputs to the
weekly budget refiner without representing them as retailer observations.
