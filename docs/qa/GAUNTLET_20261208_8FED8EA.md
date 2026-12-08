# Gauntlet · `8fed8ea` · 08.12.2026

## Exact checkout

- Repository: `xxiamadelxx-blip/foodplan-ai`
- Branch: `m4/integrated-retail-20261022`, draft PR #3
- Source/test SHA: `8fed8ea9f8b07be892aa6f8cf21a9a8bb1a97274`
- Scope: functional MVP integration. Recipe catalog intake remains paused.

## Results

- Android CI [#48144250001](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144250001):
  static audit, JVM/domain, debug APK and evidence export **PASS**; Android
  emulator instrumentation **115/116**.
- M5 OS force-stop and cold relaunch: **9/9 PASS on Android Emulator**. This is
  not a physical-phone test.
- Android UI evidence artifact [#16207533890](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144250001/artifacts/16207533890)
  contains the emulator screenshots and failure capture. Debug QA APK artifact
  [#16207187268](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144250001/artifacts/16207187268)
  is not a production-signed release.
- M4 [#48144249930](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144249930):
  production planner export **7 days / 21 meals / 31 shopping ingredients**.
  Artifact [#16206428130](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144249930/artifacts/16206428130).
  Public SKU page reads were skipped by the PR guard; price coverage, full
  package cost and cooked-yield safety remain **UNKNOWN**.
- M6 [#48144249912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144249912):
  installed app update and profile restore **PASS on emulator** with disposable
  CI signing. Production signing remains unavailable.
- Local Python suite: **236/236 PASS** before the subsequent Kotlin save-result
  change; M0 static audit, no-runtime-AI audit and `git diff --check` passed.

## Remaining failure

`editedVeganDietAndStrictExclusionConstrainTheProductionWeek` failed while
switching from two stores to Pyaterochka only. The screen displayed the new
selection and closed the editor, while the test's independent DataStore snapshot
still contained both stores and `maxStoreVisits=2`. This means the UI did not
wait for confirmed persistence before presenting the new state. The failure is
not evidence that the planner violated the diet; the same E2E had already saved
the vegan restriction and strict ingredient exclusion, then checked the
constrained week and shopping needs before the retailer step.

The worktree follow-up changes the shopping-profile callback to report whether
DataStore saved successfully. Success closes the editor; failure keeps it open
and shows an error. A Compose failure-path test and a success assertion in the
production E2E are added. They require a new exact Android CI run before PASS.

## MVP state

The build is a usable Android QA candidate, not a completed or release-signed
MVP. Full selected-store prices, weekly affordability and diet adequacy, exact
SKU allergen-label evidence, cookware capacity/storage/reheat, all profiles
A–E, physical-device testing and a production signing key remain open. Do not
present UNKNOWN prices or partial baskets as verified totals.
