# FoodPlan AI · Exact-SHA Gauntlet · 7 December 2026

## Checkout and repository state

- Repository: `xxiamadelxx-blip/foodplan-ai`; branch `m4/integrated-retail-20261022`; exact tested code SHA [`de35bd1c248b6a26c7b375a883947b010a1941b1`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/de35bd1c248b6a26c7b375a883947b010a1941b1).
- Draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3) is OPEN against `m2/sku-evidence-gap-inventory-20261020`. PR #1 and #2 are also open draft PRs; the repository has no open issues. `origin/main` is `5358945767d22cfaf56b55772ac0b2c1b8a3d7ed`; this work is on the existing PR branch.
- The checkout has no Gradle wrapper and the cloud workspace has no local `gradle` executable. Python checks and audits were run in the workspace; Android/JVM build and device checks ran in GitHub Actions on the exact SHA.

## Exact-SHA CI

- Android CI [run #47823917844](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844): both `static-and-unit` and `emulator-smoke` completed **successfully**. The domain/JVM test task and debug APK / Android test APK assemblies succeeded. Android UI smoke passed **87/87**, with 0 skipped and 0 failed.
- M5 ADB evidence [artifact #16061233929](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844/artifacts/16061233929) confirms eight force-stop/cold-relaunch checks: ADB verified the process was gone, a new PID opened the saved week, and both day selections and the weekly list returned. The evidence states `device_type=EMULATOR` and `physical_android_verified=false`. Screenshots and the exact evidence JSON are retained in [m5-emulator-de35bd1](evidence/m5-emulator-de35bd1/).
- UI CI logs show an initial offline emulator startup that recovered; the final run succeeded. A separate OS font-scale instrumentation probe is explicitly blocked because Gradle removes the Android test runner after the suite. The UI suite itself includes a compact 320×550 dp, 180%-font Compose test. No physical-device result is claimed.
- Local Python unittest discovery passed **185/185** before push. `tools/audit_m0.py` and `tools/audit_no_runtime_ai.py` passed; `git diff --check` passed before the source commit.

## M2 evidence on this SHA

- Documentary method audit [artifact #16062795019](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844/artifacts/16062795019): **150/150 reviewed; 0 pending; 0 invalid**. Exact JSON: [m2-documentary-audit-de35bd1.json](evidence/m2-documentary-audit-de35bd1.json).
- Independent raw K/P/F/C recalculation [artifact #16062735357](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844/artifacts/16062735357): **150/150**, 0 missing or mismatched recipes; 36 ingredient IDs and 37 pinned nutrient sources. Exact JSON: [m2-raw-nutrition-audit-de35bd1.json](evidence/m2-raw-nutrition-audit-de35bd1.json).
- Independent cooked-component audit [artifact #16062795022](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844/artifacts/16062795022): **6/6 PASS**, zero failed records. It verifies pinned source facts, raw/cooked pair provenance where applicable, yield references and component-only arithmetic. The new pork record estimates 128.16 g component mass and 306.3024 kcal / 34.897968 g protein / 17.455392 g fat / 0 g carbohydrate. Exact JSON: [m2-cooked-component-audit-de35bd1.json](evidence/m2-cooked-component-audit-de35bd1.json), SHA-256 `eb7803b0c58f12046a20a61e7dd57c77bcb57aed9dec91c811048c2d5d98fae5`.
- All three M2 exports share queue SHA-256 `9968bfafc02240ef2522cc0da905018ca24602045ada1624043a7b30a9c0996a`. These checks do not validate all 150 finished dishes. Full M2 remains **OPEN**: whole-dish yield/nutrition and nutrient retention are unproven, and exact-SKU ingredient/trace labels remain unresolved. The component factor is explicitly an approximate analogue, not a matched FoodPlan cooking experiment.

## M3 and M4

- Production planner artifact [#16061407596](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844) exported and independently audited the real seven-day plan: 7 days / 21 meals / 31 ingredients, `PASS_AGGREGATION_ONLY`. Its exact meals, shopping CSV and audit are retained in [m3-production-week-de35bd1](evidence/m3-production-week-de35bd1/). Prices are `UNKNOWN`; this artifact reports 0 recipes meeting its complete independent-acceptance field and does not verify cooked retention or dietary adequacy.
- M4 workflow [#47823917951](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917951) passed its parser, negative, budget and production-week checks. The PR guard **skipped** all live public-page reads and price comparisons; this run supplies no new live-price evidence. The latest retained manual capture remains the separate `3f8b7e0` run: 35/35 public pages read, 28/31 exact purchase conversions, known subtotal 7,807.96 ₽ and sourced-model partial amount 8,143.45 ₽. Full-week total, banana/egg/oil conversions and affordability remain unknown.
- Existing limited-budget results remain partial: the captured offers left 28/24/13/6 needs uncovered for budgets 100/356/2,500/25,000 ₽. A pass on these partial baskets is not dietary adequacy or proof of a complete affordable week.

## M6, APK and release status

- M6 [run #47823917821](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917821) passed unsigned packaging and emulator installed-update/profile restoration. It updated the actual main baseline `com.foodplan.ai` versionCode **8 → 9**, verified the same ephemeral CI signer, and restored a synthetic profile. Exact evidence is retained in [m6-update-de35bd1](evidence/m6-update-de35bd1/).
- The public release remains **BLOCKED**: the release artifact is unsigned/non-installable; no persistent release keystore is verified. This successful emulator update is not physical-device or user-profile acceptance.
- Debug QA APK from Android artifact [#16062795051](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844/artifacts/16062795051) is available at `app-debug.apk` (исторический локальный путь `/workspace/foodplan-ai-debug-de35bd1/app-debug.apk`; не ссылка на действующий APK), 12,341,631 bytes, SHA-256 `bebad1bd976db2962051eef5b2b7c9fdca941b5955f3563f083bf98795154bf3`. It is a debug QA build, not a release APK.

## Next task

M2 remains the first incomplete milestone. Continue the existing scoped source review with one distinct published cooked-yield or retention candidate whose food state, cooking method and measurement denominator match an authored component. Reject mismatched sources and keep the corresponding value `UNKNOWN`; do not expand the acceptance criteria. Keep the exact-SKU `1000091079` label status unresolved until an authoritative, SKU-linked reverse-side label and trace statement are available.
