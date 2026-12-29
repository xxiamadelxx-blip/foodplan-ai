# FoodPlan AI · exact-SHA Gauntlet · 7 December 2026

## Source under test

- Code/test SHA: [32edc7bfe240d1d9b52e4076a5ee27e6309b187a](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/32edc7bfe240d1d9b52e4076a5ee27e6309b187a)
- Branch: `m4/integrated-retail-20261022`
- Draft PR: [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`; not merged.
- Android CI: [run #47833576729](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729)
- M4 offline checks: [run #47833576793](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576793); public price reads were skipped by the PR guard.
- M6 packaging/update checks: [run #47833576824](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576824)
- M2 public workflow: [run #47833576739](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576739) skipped by its PR guard.

## Results

| Area | Exact-SHA result | Boundary |
|---|---|---|
| JVM/domain and debug APK | PASS in Android CI | Local Cloud workspace has no Gradle executable/wrapper; Android build ran in GitHub Actions. |
| Android UI smoke | **87/87 PASS**, 0 skipped, 0 failed | Emulator only. |
| M5 force-stop/cold relaunch | **8/8 PASS**; PID changed 5208 → 5286; weekly state restored. [Artifact #16067531158](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16067531158); [saved evidence JSON](evidence/m5-emulator-force-stop-32edc7b.json). | `physical_android_verified=false`; this does not establish behavior on the user's physical phone. |
| M2 documentary method gate | **150/150**, 0 pending, 0 invalid. [Artifact #16065957192](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16065957192); [saved JSON](evidence/m2-documentary-method-gate-32edc7b.json). | Documentary method coverage is not full-dish nutrition/yield validation. |
| M2 independent raw macros | **150/150**, 0 mismatch/missing; 36 ingredient IDs / 37 pinned nutrient sources. [Artifact #16066141819](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16066141819); [saved JSON](evidence/m2-raw-nutrition-audit-32edc7b.json). | Raw edible-input arithmetic only. |
| M2 cooked-component recalculation | **7/7 PASS**, 0 failed queue/component records. [Artifact #16066258621](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16066258621); [saved JSON](evidence/m2-cooked-component-audit-32edc7b.json). | Component-only arithmetic from pinned source snapshots and yield evidence; it does not establish whole-recipe yield, cooked K/P/F/C, nutrient retention or overall M2 acceptance. |
| M3 production week | **7 days / 21 meals / 31 distinct ingredients**, `PASS_AGGREGATION_ONLY`. [Artifact #16064914825](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16064914825); [saved evidence](evidence/m3-actual-week-audit-32edc7b.json). | Store prices UNKNOWN; raw nutrition only; cooked yield/retention and dietary adequacy are not verified. |
| M4 retail checks | Offline parser, negative and budget checks passed; production week export passed. | Live SKU page reads and independent full-week price acceptance were skipped under the PR guard. No new prices are claimed. |
| M6 update/release | PASS on emulator: main baseline `com.foodplan.ai` versionCode **8 → 9**, in-place update succeeded, synthetic profile restored, same ephemeral signer verified. [Saved update evidence](evidence/m6-32edc7b/installed-update-smoke.json). | Physical Android not tested. Persistent release signer not verified. Unsigned candidate has `installable=false`; public release stays BLOCKED. |
| Local Python and static checks | `python3 -m unittest discover -s tools -p 'test_*.py'`: **186/186 PASS**; `tools/audit_m0.py`: PASS; `tools/audit_no_runtime_ai.py`: PASS (221 Android source/config files). | These local checks do not replace Android UI, JVM or physical-device testing. |

## Component change and source boundary

`cur_mushroom_pasta` now has frozen USDA SR Legacy snapshots for raw FDC 168927/NDB 20420 and cooked FDC 168928/NDB 20421. The source archive SHA is `b80817294b8850530aaedf2e515c02593b1824f763a0ff356e5c2081643e6fd0`; the selected snapshot hashes and limits are listed in [the component source check](M2_PASTA_COOKED_COMPONENT_NUTRITION_SOURCE_CHECK_20261207.md). At 90 g dry input, the existing approximate 2.45 cooked/dry factor gives 220.5 g estimated cooked-pasta component, and the USDA cooked record gives approximately 348.39 kcal / 12.789 g protein / 2.05065 g fat / 68.0463 g carbohydrate for that component.

The factor is from commercial durum spaghetti; the authored FoodPlan ingredient does not specify shape or brand, and the USDA cooked record does not name a preparation method. It is an approximate component analogue. The app continues to report raw edible-input nutrition; no whole-dish cooked yield, cooked nutrition, retention, actual batch result, retail equivalence or label clearance is inferred.

## Intermediate audit failure and correction

The first implementation at `6469fb2` failed the independent cooked-component audit on `cur_mushroom_pasta/pasta`. A diagnostics run at `6a22f3e` preserved the exact issue `COOKED_COMPONENT_FDC_SOURCE_INVALID`: the source-locator parser requires the literal marker `downloaded record snapshot:`, while the Kotlin record then used `snapshot:`. Commit `32edc7b` corrected the locator and added a regression check for that contract. On the exact final source SHA, all 7 component records passed. The earlier failed runs are not counted as passing results.

## Release blockers and next task

- Full M2 acceptance remains **OPEN**: no claim of complete cooked-meal K/P/F/C, finished yield or nutrient retention. Exact cottage-cheese SKU `1000091079` still lacks a current reverse-side ingredient/trace panel and a verified EAN-to-retailer-SKU binding; allergy status remains `MISSING_OR_UNVERIFIED_LABEL`.
- M3 personal dietary adequacy and full-week affordability remain unproven.
- M4 full weekly package/price coverage remains UNKNOWN.
- M5 physical-device testing is not available in this run.
- M6 persistent release signing and final release acceptance remain BLOCKED.

Next M2 task: evaluate one distinct published cooked-yield/retention candidate against the authored ingredient state, method and measurement denominator. Apply no factor if the source does not match; retain UNKNOWN and continue to the next independent open criterion.

## Debug APK

The current exact-SHA debug QA APK is available at [Actions artifact #16065928360](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16065928360) and as a local APK (исторический локальный путь `/workspace/foodplan-ai-debug-32edc7b/app-debug.apk`; не ссылка на действующий APK). It is a debug QA build, not the public release APK. Size: 12,341,631 bytes; SHA-256: `4fd42c079fb6ef4bd5b13717e6db85eb02150bcb7a24567505ef1dcf5c87c13c`.
