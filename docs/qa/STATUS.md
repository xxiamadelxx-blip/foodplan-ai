# FoodPlan AI · Gauntlet CI Evidence · historical archive plus current checkpoint

## Current exact source/test checkpoint · 7 December 2026 · SHA fc8c549

- Branch `m4/integrated-retail-20261022`, draft PR #3. Source/test SHA [fc8c549b672f5eb21c9e033836ca0ceabdfc113f](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/fc8c549b672f5eb21c9e033836ca0ceabdfc113f). Exact report: [GAUNTLET_20261207_FC8C549.md](GAUNTLET_20261207_FC8C549.md).
- Exact Android CI [#47915403447](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403447): JVM/APK/static PASS, Android UI **88/88** with 0 skipped/failed on API 35 emulator, M5 force-stop/cold relaunch **8/8**. M2 documentary methods 150/150, raw K/P/F/C 150/150, cooked components 9 records. M3 production week export 7 days / 21 meals / 31 ingredients, `PASS_AGGREGATION_ONLY`, prices UNKNOWN.
- Local Python suite **226/226**, M0 static audit PASS, no-runtime-AI audit PASS. Gradle is unavailable locally; exact CI built JVM targets and debug APK. Exact-SHA APK artifact [#16100834553](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403447/artifacts/16100834553), debug build only.
- M4 offline gate [#47915403555](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403555): PASS; live reads skipped by PR guard. Fresh manual live run on docs-only HEAD `0a95a85` [#47919253312](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47919253312): 35/35 public price pages, 28/31 exact week units, 7,807.96 ₽ known subtotal, full total UNKNOWN. [Report](M4_PUBLIC_WEEK_PRICE_CHECK_20261207_0A95A85.md).
- M6 [#47915403504](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403504): emulator update from public `main` versionCode 8→9 and synthetic profile restore PASS using ephemeral signer. Artifact [#16103646887](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403504/artifacts/16103646887) is unsigned/non-installable. Permanent signing and public release BLOCKED. The `m6-signed-internal-qa.yml` workflow is on the draft PR branch only, absent from `origin/main`, and guarded for `main`; this session cannot read Actions secret metadata (GitHub API 403), so secret availability is UNKNOWN.
- Full M2, M3 adequacy/affordability, full M4 weekly price, physical Android, and permanent M6 signing remain open. Tofu historical package evidence is in [source screen](M2_MAGNIT_TOFU_SKU_LABEL_SCREEN_20261207.md); current label traces remain UNKNOWN.

## Previous exact-SHA checkpoint · 7 December 2026 · SHA f4a3042


Exact source/test SHA [f4a304261c35894f60978781d9d7f576852dd046](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f4a304261c35894f60978781d9d7f576852dd046), branch `m4/integrated-retail-20261022`, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`. Full exact report: [GAUNTLET_20261207_F4A3042.md](GAUNTLET_20261207_F4A3042.md).

- Android CI [#47893901761](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761) passed static/JVM/APK and emulator jobs: **88/88** Android UI tests, 0 failed/skipped; M5 OS force-stop/cold relaunch **8/8 on emulator** [artifact #16091704818](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16091704818). Physical Android remains unverified.
- M2 documentary methods **150/150** [artifact #16094071591](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16094071591); raw K/P/F/C **150/150** across 36 ingredient IDs / 37 pinned sources [#16093053812](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16093053812); cooked components **8/8** [#16093222103](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16093222103). Overall M2 remains OPEN.
- Added baked-potato cooked-component composition from USDA FDC 170093 and an approximate Bognár baked-with-peel component yield for `cur_baked_potato_cottage_cucumber`: about 259.2 g, 241.056 kcal, P 6.48 g, F 0.33696 g, C 54.8208 g. This is a separate-source estimate, not a matched batch or full-dish result. [Source check](M2_BAKED_POTATO_COOKED_COMPONENT_SOURCE_CHECK_20261207.md).
- M3 export [#16094425746](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16094425746): 7 days / 21 meals / 31 ingredients, `PASS_AGGREGATION_ONLY`. Dietary adequacy and full-week affordability remain unknown.
- M4 [#47893901752](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901752) passed offline PR checks; live reads were skipped by the PR guard. Latest separate live capture remains 86aa8a4: 35/35 pages, 28/31 exact units, 7,807.96 ₽ known subtotal; total UNKNOWN. [Artifact](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901752/artifacts/16091284398).
- M6 [#47893901801](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901801) passed actual-main `com.foodplan.ai` versionCode 8→9 update/profile restore on an emulator. Its per-run signer is ephemeral; [artifact #16094545146](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901801/artifacts/16094545146) is unsigned/non-installable, so persistent signing and public release remain blocked.
- Exact-SHA M2 public-page workflow [#47893902107](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893902107) was skipped by the PR guard; it is not live label evidence. Local Python suite **217/217**, cooked audit tests **19/19**, and `git diff --check` passed.
- Android CI startup logged two transient `adb: device offline` polls during emulator boot; the 88 UI tests and M5 8/8 cold-restart gate later completed successfully. A separate OS-level font-scale probe is not part of this run's completed test result.

## Previous exact source/test checkpoint · 07 December 2026 · source/test SHA e8ee180

Exact source/test SHA [e8ee1804c747797b6af81753577dcdac293a1f9c](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/e8ee1804c747797b6af81753577dcdac293a1f9c), branch `m4/integrated-retail-20261022`, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`. Full exact report: [GAUNTLET_20261207_E8EE180.md](GAUNTLET_20261207_E8EE180.md).

- Android CI [#47885160087](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160087) passed static/JVM/APK and emulator jobs; 88 UI test cases completed, M5 ADB force-stop/cold relaunch passed **8/8 on emulator** [artifact #16091046159](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160087/artifacts/16091046159). Physical Android remains unverified.
- M2 gates: documentary methods **150/150**, raw K/P/F/C **150/150** across 36 ingredient IDs / 37 pinned sources, cooked components **7/7** [method](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160087/artifacts/16089501152), [raw](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160087/artifacts/16090335278), [cooked](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160087/artifacts/16089581140). The Magnit rice label screen remained blocked: no exact manufacturer SKU, GTIN or back-label composition/traces. Full M2 remains OPEN.
- M3 weekly export: 7 days / 21 meals / 31 ingredients, `PASS_AGGREGATION_ONLY` [artifact #16087968892](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160087/artifacts/16087968892). Personalized dietary adequacy and full-week affordability remain unknown.
- M4 offline gate [#47885160092](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160092) passed; public reads were skipped by PR guard. Latest separate live capture remains 86aa8a4: 35/35 pages, 28/31 exact units, 7,807.96 ₽ known subtotal; full-week total UNKNOWN. [Report](M4_PUBLIC_WEEK_PRICE_CHECK_20261207_86AA8A4.md).
- M6 [#47885160233](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160233) passed emulator update/profile restore from actual main versionCode 8→9. Artifact [#16089726578](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160233/artifacts/16089726578) is unsigned/non-installable; persistent signing and public release remain blocked.
- The M2 public-page job [#47885160284](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160284) was skipped by the PR guard. The independent rice source screen and five fail-closed regression tests are in [M2_RICE_800G_MAGNIT_SKU_LABEL_SCREEN_20261207.md](M2_RICE_800G_MAGNIT_SKU_LABEL_SCREEN_20261207.md) and [the exact-SHA report](GAUNTLET_20261207_E8EE180.md).

## Previous exact code/test checkpoint · 07 December 2026 · source/test SHA e72cd6a

Exact source/test SHA [e72cd6ac2e857f920f0c138c6171d05acc6a7f1a](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/e72cd6ac2e857f920f0c138c6171d05acc6a7f1a), branch `m4/integrated-retail-20261022`, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`. Full exact report: [GAUNTLET_20261207_E72CD6A.md](GAUNTLET_20261207_E72CD6A.md).

- Exact Android CI [#47877400291](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291) passed static/JVM/APK and emulator jobs: Android UI **88/88**, 0 skipped/failed; M5 ADB force-stop/cold relaunch **8/8 on emulator** [artifact #16085668336](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16085668336). Physical Android remains unverified. Raw screenshots and JSON are in [evidence/m5-emulator-e72cd6a](evidence/m5-emulator-e72cd6a/).
- M2 documentary methods **150/150**, raw K/P/F/C **150/150** (36 ingredient IDs / 37 pinned sources), existing cooked components **7/7**. Added a broad USDA 0.67 braised beef-component estimate (200 g raw → about 134 g); it does not add an eighth cooked-nutrition record. Full M2 remains OPEN. Method artifact [#16084789260](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16084789260); cooked audit [#16085988182](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16085988182); raw audit [#16086945083](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16086945083). [New source report](M2_BEEF_CHICKPEA_BRAISE_YIELD_SOURCE_CHECK_20261207.md).
- M3 export remains 7 days / 21 meals / 31 ingredients, `PASS_AGGREGATION_ONLY`. The 356 ₽ partial pilot selected 7 needs, spent 349.51 ₽ and left 24 uncovered; dietary adequacy and full-week affordability remain unverified.
- M4 PR gate [#47877400764](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400764) passed offline; direct public reads were skipped by the PR guard. The separate latest live capture is SHA 86aa8a4: 35/35 pages, 28/31 exact units, 7,807.96 ₽ known subtotal. Banana/egg/oil conversions and full-week total remain UNKNOWN. [Report](M4_PUBLIC_WEEK_PRICE_CHECK_20261207_86AA8A4.md).
- M6 [#47877400685](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400685) passed actual-main `com.foodplan.ai` versionCode 8→9 update/profile restore on an emulator. Its per-run signer is ephemeral; persistent signing and public release remain blocked. [Archived JSON](evidence/m6-update-e72cd6a/); CI artifact [#16084938457](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400685/artifacts/16084938457) is unsigned/non-installable.
- Local Python suite **211/211**, focused source regressions **7/7**, USDA source audit, M0, no-runtime-AI, YAML parse, local report-link check and `git diff --check` passed. Debug QA APK artifact [#16086600644](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16086600644), local copy /workspace/foodplan-ai-debug-e72cd6a/app-debug.apk (исторический локальный путь `/workspace/foodplan-ai-debug-e72cd6a/app-debug.apk`; не ссылка на действующий APK), SHA-256 `627ffd5a53681093713e008e095f22dac66225f5812d0d67337fc135769c5038`. QA/debug only; not a release APK.
- Next task: screen a different planned packaged ingredient for a primary exact retailer SKU plus readable composition and trace label. Do not repeat the `1000091079` lookup without new source material; keep missing evidence UNKNOWN.

## Previous PR branch checkpoint · 07 December 2026 · source/test SHA 86aa8a4

Exact source/test SHA [86aa8a46a5921cf874dbe95b0798fb5afe0e4785](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/86aa8a46a5921cf874dbe95b0798fb5afe0e4785), branch `m4/integrated-retail-20261022`, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`. Full exact report: [GAUNTLET_20261207_86AA8A4.md](GAUNTLET_20261207_86AA8A4.md).

- Exact Android CI [#47870216488](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870216488) passed static/JVM/APK and emulator jobs: Android UI 88/88, 0 skipped/failed; M5 ADB force-stop/cold relaunch 8/8 on emulator [artifact #16083217221](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870216488/artifacts/16083217221). Physical Android remains unverified.
- M2 documentary methods 150/150, raw macros 150/150 (36 ingredient IDs / 37 sources), existing cooked components 7/7. The NDB 23654 flank yield is a bounded 0.81 beef-component estimate only. Overall M2 remains OPEN. Exact JSON and the reviewer CSV are in [evidence/m2-86aa8a4](evidence/m2-86aa8a4/).
- M3 production export: 7 days / 21 meals / 31 ingredients, `PASS_AGGREGATION_ONLY`. The 356 ₽ live partial basket selected 7 needs, spent 349.51 ₽ and left 24 uncovered; dietary adequacy and complete-week affordability remain unverified.
- M4 live run [#47870038369](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870038369): 35/35 pages read, 28/31 exact units, 7,807.96 ₽ known subtotal; 8,143.45 ₽ is a modeled partial amount, not a full-week total. Banana/egg/oil and total remain UNKNOWN. [Report and raw evidence](M4_PUBLIC_WEEK_PRICE_CHECK_20261207_86AA8A4.md).
- M6 [#47870035911](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870035911) passed update/profile restore versionCode 8→9 on emulator with an ephemeral signer. Persistent signing and public release remain blocked.
- Local Python suite 204/204 and focused source audit 6/6 passed; M0 and no-runtime-AI audits passed. Debug QA APK artifact [#16082926234](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870216488/artifacts/16082926234), local copy /workspace/foodplan-ai-debug-86aa8a4/app-debug.apk (исторический локальный путь `/workspace/foodplan-ai-debug-86aa8a4/app-debug.apk`; не ссылка на действующий APK), SHA-256 `5d8f9d57b4bebe108b6f3e6f5d455a20efd73f8ab545fc2e87e96b4408dc23b5`. This is not a release APK.
- Next task is M2 exact-SKU label/trace verification for `1000091079` or the next compatible published cooked-component source. Keep unsupported safety/nutrition values UNKNOWN.

## Previous PR branch checkpoint · 07 December 2026 · source/test SHA c193907

Exact source/test SHA [c193907d42b93bf06ea797a8ddb0b6282f64f8b7](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/c193907d42b93bf06ea797a8ddb0b6282f64f8b7), branch m4/integrated-retail-20261022, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base m2/sku-evidence-gap-inventory-20261020. Full exact report: [GAUNTLET_20261207_C193907.md](GAUNTLET_20261207_C193907.md).

- Exact Android CI [#47851878535](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535) passed static/JVM/APK and emulator smoke: UI 88/88, 0 skipped/failed; M5 force-stop/cold relaunch 8/8 on emulator [artifact #16074914277](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535/artifacts/16074914277). Physical Android remains unverified.
- M2 documentary methods 150/150 [#16073722709](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535/artifacts/16073722709); raw macros 150/150 across 36 ingredient IDs / 37 sources [#16074371544](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535/artifacts/16074371544); cooked components 7/7 [#16073208212](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535/artifacts/16073208212). Full M2 remains OPEN for whole-dish applicability/yield/nutrition and exact-SKU composition/traces.
- Rice retention source check: official USDA Release 6 row 0432/group 20 has 26 records and no energy/protein/total-lipid/carbohydrate retention IDs. No factor was added; the recipe remains on RAW_EDIBLE_INPUT_ESTIMATE. [Report](M2_RICE_MACRONUTRIENT_RETENTION_SOURCE_CHECK_20261207.md), [pinned evidence](evidence/m2-usda-retn06-rice-20261207.json).
- M3 export [#16074666891](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535/artifacts/16074666891): 7 days / 21 meals / 31 ingredients, PASS_AGGREGATION_ONLY; it does not establish dietary adequacy or complete-week affordability.
- M4 PR gate [#47851878437](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878437) passed offline and skipped live reads under the PR guard. The latest retained live snapshot is still SHA 7c39d2f: 35/35 public prices, 28/31 exact units, 7,807.96 ₽ known subtotal and 8,143.45 ₽ sourced-model partial; banana/egg/oil conversions and the exact full-week total remain UNKNOWN.
- M6 [#47851878738](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878738) passed on retry: installed update from versionCode 8 to 9 and synthetic-profile restore on emulator using an ephemeral signer. Persistent signing and public release remain blocked.
- Local Python unittest 190/190 PASS; M0 and no-runtime-AI audits PASS. Debug QA APK artifact [#16073118421](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535/artifacts/16073118421), local copy /workspace/foodplan-ai-debug-c193907/app-debug.apk (исторический локальный путь `/workspace/foodplan-ai-debug-c193907/app-debug.apk`; не ссылка на действующий APK), SHA-256 c6916bfb62213fd745e5eed807f5ad8659a96662f6bb9450f66211b40bf504a5. QA build only, not a release.

## Previous PR branch checkpoint · 07 December 2026 · source/test SHA 32edc7b

Exact source/test SHA [32edc7bfe240d1d9b52e4076a5ee27e6309b187a](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/32edc7bfe240d1d9b52e4076a5ee27e6309b187a), branch `m4/integrated-retail-20261022`, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`. Full exact report: [GAUNTLET_20261207_32EDC7B.md](GAUNTLET_20261207_32EDC7B.md).

- Android CI [#47833576729](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729) passed static/JVM/APK and emulator smoke: UI **87/87**, 0 skipped/failed; M5 force-stop/cold relaunch **8/8 on emulator**, [artifact #16067531158](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16067531158). Physical Android is unverified.
- M2 documentary methods **150/150**, raw macros **150/150** (36 ingredient IDs / 37 pinned sources), cooked components **7/7**. Durable outputs: [method gate](evidence/m2-documentary-method-gate-32edc7b.json), [raw audit](evidence/m2-raw-nutrition-audit-32edc7b.json), [cooked audit](evidence/m2-cooked-component-audit-32edc7b.json). Full M2 remains OPEN for full-dish applicability/yield/nutrition/retention and exact-SKU label/traces.
- M3 week: **7 days / 21 meals / 31 ingredients**, `PASS_AGGREGATION_ONLY`, [artifact #16064914825](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16064914825); affordability and dietary adequacy are unproven. M4 [#47833576793](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576793) passed offline checks and skipped live reads under the PR guard.
- M6 [#47833576824](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576824) passed main versionCode 8→9 installed update/profile restore on the emulator with an ephemeral signer. Persistent signing and public release remain blocked; [saved M6 evidence](evidence/m6-32edc7b/installed-update-smoke.json).
- Local Python suite: **186/186 PASS**; `audit_m0.py` and `audit_no_runtime_ai.py` PASS. Gradle/JVM/Android builds ran in Actions.
- Debug QA APK artifact [#16065928360](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16065928360), local copy /workspace/foodplan-ai-debug-32edc7b/app-debug.apk (исторический локальный путь `/workspace/foodplan-ai-debug-32edc7b/app-debug.apk`; не ссылка на действующий APK), SHA-256 `4fd42c079fb6ef4bd5b13717e6db85eb02150bcb7a24567505ef1dcf5c87c13c`. This is a debug QA build, not a release APK.

## Previous PR branch checkpoint · source/test SHA bc7d39a

The prior `bc7d39a` checkpoint remains in [GAUNTLET_20261207_BC7D39A.md](GAUNTLET_20261207_BC7D39A.md); its outcomes apply only to that source SHA.

## Previous PR branch checkpoint · 07 December 2026 · source/test SHA b2c674d

Exact-SHA Android CI [#47758333485](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333485) passed JVM/domain, debug APK and emulator UI smoke; M5 force-stop/cold relaunch passed **8/8 on an emulator**. M2 documentary and raw-macro gates were 150/150; M3 budget lower-bound regressions passed. Full report: [GAUNTLET_20261207_B2C674D.md](GAUNTLET_20261207_B2C674D.md).

## Previous PR branch checkpoint · 07 December 2026 · source/test SHA d32a1a2

Exact branch m4/integrated-retail-20261022, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base m2/sku-evidence-gap-inventory-20261020; tested code SHA d32a1a21ce757e4e4f1157002b182b223c62b64d. PRs #1/#2/#3 remain open and unmerged.

- Android CI [#47744172834](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834) passed static/JVM/APK and emulator smoke: JVM 413 tests, Android UI 87/87 with 0 skipped/failed. M5 ADB force-stop/cold relaunch passed 8/8 on an emulator only. [Evidence #16026579210](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16026579210) records `physical_android_verified=false`; transient emulator startup errors recovered.
- The new Android UI regression verifies that a canned chickpea pack including brine does not satisfy drained-gram needs or inflate partial-basket nutrition. The domain fix is in parent `b59b51e`; fail-first on `146f8ae` had one failing test among 413.
- M2 documentary method gate [#16026384227](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16026384227): 150/150, 0 pending/invalid. Independent raw macro recalculation [#16027401250](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16027401250): 150/150, 0 mismatches, 36 ingredient IDs. Overall M2 remains OPEN: cooked nutrition, whole-dish yield/retention and exact-SKU allergen traces are unproven.
- Bognár's scrambled-egg yield is not transferable due to composite recipe mismatch. Chen & Hsu (1981) has no numeric result or matching ingredient denominator in the accessible abstract; its publisher PDF returned 403. No factor was inferred. [Source screen](M2_SCRAMBLED_EGG_YIELD_CANDIDATE_CHECK_20261207.md).
- M3 export [#16027421233](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16027421233): 7 days / 21 meals / 31 ingredients, PASS_AGGREGATION_ONLY. Personalized adequacy and complete-week affordability remain open.
- M4 exact-SHA offline [#47744172713](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172713) passed; public reads were skipped by the PR guard. Recomputing retained public prices against the current week gives 28/31 exact unit conversions and 7,802.96 ₽ known subtotal; banana/egg/oil conversions and exact total remain UNKNOWN. The older manual-run summary reports 7,807.96 ₽; artifact re-download returned 403, so this 5 ₽ difference remains explicitly unresolved. [Grid](evidence/m4-public-chain-20261206/budget-stress-grid-20261207.json).
- M6 [#47744172657](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172657) passed emulator update/profile restore with ephemeral signer and test-only baseline. Artifact [#16027990048](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172657/artifacts/16027990048) is unsigned/non-installable; persistent signing and public release remain blocked.
- Debug QA APK artifact [#16026578448](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16026578448), SHA-256 `3718f6706c87e296cdb3c5c0afc11e718db6c9bba124354c5a807c82390fc5f4`, local copy /workspace/foodplan-ai-debug-d32a1a2.apk (исторический локальный путь `/workspace/foodplan-ai-debug-d32a1a2.apk`; не ссылка на действующий APK). This is a QA build, not a release.
- Exact report: [GAUNTLET_20261207_D32A1A2.md](GAUNTLET_20261207_D32A1A2.md). M2 remains the first incomplete milestone. Next: screen one distinct numeric cooked-yield/retention source against a matching raw basis and method; preserve UNKNOWN if it does not transfer.

## Previous PR branch checkpoint · 06 December 2026 · source/test SHA 45395de

Exact branch m4/integrated-retail-20261022, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), tested source/test SHA 45395dea61947326b0b466bae8649aa9d425f5d0. See the [exact-SHA Gauntlet](GAUNTLET_20261206_45395DE.md). Draft PRs #1/#2 remain open and no PR is merged.

- Android CI [#47711720341](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47711720341) passed static/unit/APK and emulator smoke: Kotlin/JVM PASS, Android UI **83/83**, Python tools suite **160/160**. M5 force-stop/cold relaunch **8/8**, emulator only.
- M2 method artifact [#16013288223](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47711720341/artifacts/16013288223): 150/150 reviewed, zero pending/invalid. Independent raw macro artifact [#16013378088](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47711720341/artifacts/16013378088): 150/150, zero mismatch/missing, 36 ingredient IDs / 37 pinned source docs. Overall M2 and cooked nutrition remain OPEN.
- M3 artifact [#16013797476](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47711720341/artifacts/16013797476): 7 days / 21 meals / 31 ingredients, PASS_AGGREGATION_ONLY; 7/7 narrow fixture macro screen only, not personalized adequacy or affordability.
- M4 [#47711720328](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47711720328) passed offline tests; live reads were skipped. Saved snapshot remains 35/35 observations, 28/31 exact week packs, known 7,802.96 ₽, modeled 8,138.45 ₽, exact total UNKNOWN.
- M6 [#47711720357](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47711720357) passed emulator update/profile restore using a disposable signer and test-only baseline version override. Physical device and persistent signing remain unverified; public release is BLOCKED.
- Latest manual M2 public page workflow [#47710714264](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47710714264), on parent source 7dc0500, failed closed on two rice pages and one supplier identity page. The exact-SHA public-page job on 45395de was skipped by the PR guard.
- Issues: none open. The separate onion-yield branch contains the same code/test already present in this current branch; no source change is lost.

## Previous PR branch checkpoint · source/test SHA 80bb286

Exact branch `m4/integrated-retail-20261022`, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), code/test SHA `80bb2860c828e43af0c372ad78335f8aac89b5d5`. See the [exact-SHA Gauntlet](GAUNTLET_20261206_80BB286.md).

- Android CI [#47698669337](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669337) passed both jobs: domain/JVM/APK/static gates, **81/81** emulator instrumentation, and M5 ADB force-stop/cold relaunch **8/8**. [M5 evidence #16009130327](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669337/artifacts/16009130327) confirms `device_type=EMULATOR`, `physical_android_verified=false`. On parent `d860a47`, Maven Central returned HTTP 429 on the initial and retry runs; `80bb286` added Google's public mirror and passed exact-SHA CI.
- Local suites: Kotlin/domain **397/397 PASS**, Python unittest **146/146 PASS**. M2 documentary-method gate: **150/150**, 0 pending/invalid; full M2 remains OPEN. Current artifact [#16008168267](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669337/artifacts/16008168267).
- M2 applied component-only evidence: boiled, peeled potato approx. **208 g** from 260 g skin-on input; baked skin-on potato approx. **259.2 g** from 320 g input. A beef braise candidate was rejected and no yield factor applied. Whole-dish yields, cooked nutrition/retention, exact package identity and independent M2 approval remain UNKNOWN. See [potato salad](M2_POTATO_SALAD_BOILED_EDIBLE_MASS_SOURCE_CHECK_20261206.md), [baked potato](M2_JACKET_POTATO_BAKED_MASS_YIELD_SOURCE_CHECK_20261206.md), [beef candidate](M2_BEEF_CHICKPEA_BRAISE_YIELD_CANDIDATE_CHECK_20261206.md).
- M3 production export [#16008198150](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669337/artifacts/16008198150): 7 days / 21 meals / 31 ingredients, `PASS_AGGREGATION_ONLY`; no dietary adequacy or full-week affordability claim.
- M4 [#47698669338](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669338) passed offline checks; PR guards skipped live public-page reads. Saved snapshot: 35/35 observations, 28/31 exact week packs, 7,802.96 ₽ known subtotal; total remains UNKNOWN.
- M6 [#47698669351](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669351) passed unsigned packaging; artifact [#16007694437](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669351/artifacts/16007694437) is non-installable. QA debug APK [#16008845557](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669337/artifacts/16008845557) is a development build only.

Open gates: overall M2 evidence; M3 personalized adequacy and complete week affordability; complete M4 week price; physical-device M5; persistent release signing and installed-version update compatibility.

## Previous PR branch checkpoint · source/test SHA e092d8a

Exact branch `m4/integrated-retail-20261022`, draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), code/test SHA `e092d8a3ef75ba990bf5783a4d29c9de1eb7bca5`. See the [exact-SHA Gauntlet](GAUNTLET_20261206_E092D8A.md).

- Android CI [#47693427217](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217) passed both jobs: domain/JVM/APK/static gates, **81/81** emulator instrumentation, and M5 ADB force-stop/cold relaunch **8/8**. [M5 evidence #16006112909](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006112909) says `device_type=EMULATOR`, `physical_android_verified=false`.
- Local suites: Kotlin/domain **395/395 PASS** and Python unittest **146/146 PASS**. M2 documentary-method gate: **150/150**, 0 pending/invalid; full M2 is still OPEN. Current gate artifact [#16006043002](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006043002).
- M2 chicken-soup component estimate: 155 g raw chicken × 0.6949 ≈ **107.71 g**; complete soup yield, cooked nutrition and retention remain UNKNOWN. The USDA turkey-breast roasting row was rejected for FoodPlan's skinless strips and mixed tray. [Applied source](M2_CHICKEN_RICE_SOUP_BOILED_MASS_YIELD_SOURCE_CHECK_20261206.md); [rejected candidate](M2_TURKEY_BREAST_ROAST_YIELD_CANDIDATE_CHECK_20261206.md).
- M3 production export [#16006222451](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006222451): 7 days / 21 meals / 31 ingredients, `PASS_AGGREGATION_ONLY`; prices UNKNOWN, 0 recipes independently verified in the export, no adequacy or full-week affordability claim. Budget input/stress cases are covered by the passing local and Android suites, without asserting a real affordable basket.
- M4 [#47693427173](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427173) passed offline checks while PR guards skipped live public-page reads. The saved snapshot remains 35/35 observations, 28/31 exact week packs, 7,802.96 ₽ known subtotal; full total UNKNOWN.
- M6 [#47693427240](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427240) passed unsigned packaging; artifact [#16004814957](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427240/artifacts/16004814957) is non-installable. QA debug APK [#16006470704](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006470704) SHA-256 `ad046d3bca86811c67578716bd0d5f02751e517d80bdf5cd924e73302a1cd594`; local copy `/workspace/foodplan-ai-debug-e092d8a.apk`.

Open gates: overall M2 evidence, M3 personalized adequacy and complete week affordability, complete M4 week price, physical-device M5, persistent release signing and installed-version update compatibility.

## Previous PR branch checkpoint · source/test SHA 911aeb4

Current branch `m4/integrated-retail-20261022`, open draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3). Exact source/test SHA `911aeb46ac9d9b6a6a62f4f1c025cd7fe5e09475`. Android CI [#47657817298](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298) passed on rerun after its first attempt failed resolving Maven Central dependencies with HTTP 429; M4 [#47657817231](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231) and M6 [#47657817195](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817195) passed.

- **Android/JVM/APK: PASS.** Domain/JVM tests and debug APK build succeeded. The emulator suite passed **81/81 instrumentation tests**, with 0 skipped/failed.
- **M5 emulator restart: PASS; physical device OPEN.** ADB verified **8/8** force-stop/cold-relaunch steps. [Artifact #15991811347](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298/artifacts/15991811347) records emulator evidence; physical-device verification remains false.
- **M2 documentary method queue: 150/150 source-reviewed.** Limited component-only estimates were added for stewed cabbage (`cur_pork_cabbage`, 250 g raw × 0.93 ≈ 232.5 g) and stewed carrot (`cur_turkey_buckwheat`, 140 g raw × 0.96 ≈ 134.4 g). Neither estimates the full mixed dish. Complete dish yield, cooked nutrition/retention, SKU equivalence and external certification remain UNKNOWN. See [cabbage](M2_CABBAGE_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md), [carrot](M2_CARROT_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md) and [exact report](GAUNTLET_20261206_911AEB4.md). Independent intake reports 150 drafts / 0 certified; queues are not external approvals.
- **M3 export: PASS_AGGREGATION_ONLY.** [Artifact #15990724698](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298/artifacts/15990724698) reports 21 meals / 31 ingredients, price UNKNOWN. This does not prove dietary adequacy or full-week affordability.
- **M4 live prices: PARTIAL.** [Run #47657817231](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231), evidence [#15991685486](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231/artifacts/15991685486): 35/35 public price pages read; exact price/package for 28/31 ingredients; known subtotal **7,802.96 ₽**. Banana, egg and oil unit conversions remain UNKNOWN; full-week total is not reported.
- **M6 packaging: PASS; signed release OPEN.** [Run #47657817195](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817195) produced unsigned, non-installable artifact [#15990454580](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817195/artifacts/15990454580). QA debug APK is [#15991038995](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298/artifacts/15991038995); persistent release signing and installed-version update compatibility remain unverified.

Open gates: full M2 evidence; M3 dietary adequacy and whole-week affordability; M4 complete week price; physical-device M5; persistent signing/update compatibility and final M6 release acceptance. Next task: continue with independent M2 evidence for a separate recipe/component or the next non-blocked user-journey criterion; do not repeat the same live retailer check. See [the exact-SHA QA report](GAUNTLET_20261206_911AEB4.md) for artifacts and limits.
## M2 Gauntlet 21 October 2026: 150 authored drafts, 0 accepted recipes

**Exact tested code SHA: `fbff73f82291c993494c2f3fc1d24d27cace6dae`.**

- **PASS structural catalog expansion:** 50 new individually authored drafts in `CuratedRecipeBatch4` and `CuratedRecipeBatch5`, 15 breakfasts / 35 main dishes. Totals: 150 authored recipes + 200 generated regression templates = 350 records. 150 unique authored IDs **and** titles, 37/37 ingredient reference source links. The user sees only Products, Recipes, Settings.
- **PASS negative safety tests:** each new dish has measured **input** grams, >=4 authored steps, required tools/time, allergy/diet screening; none is flagged `nutritionVerified`, `INDEPENDENTLY_VERIFIED` or given invented cooked yield.
- **PASS reviewer evidence export:** new `M2IndependentRecipeReviewExport` and CI artifact `m2-independent-recipe-review-queue`: **150 fully detailed reviewer rows**, with preparation methods, raw ingredient basis and source URLs, and **blank** fields for external recipe source, measured finished yield, reviewer identities, retention/yield model and package/trace evidence. [CSV artifact #12352045585](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39612296542/artifacts/12352045585). This is the review queue, **not evidence that review already happened**.
- **PASS Android/JVM/APK/emulator:** [GitHub Actions #39612296542](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39612296542) on the exact above SHA, including full Android `connectedDebugAndroidTest` and both M2 review CSV exports.
- **PASS conditional public card verification (limited):** [public-page source run #39612296656, attempt 2](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39612296656) on **the same SHA** independently checked 3/3 rice and 3/3 multi-producer product pages. **Attempt 1 failed due intermittent public-site response; recorded as FAIL not erased.** Even a green run does not establish actual selected retail packs, allergen traces, physical stock, or checkout prices.
- **FAIL M2 release gate: 0/150 independently verified complete recipes.** No independently attested cooking-method sources, **no recorded measured cooked yields**, and no validated label traces for actual purchased SKUs. Ingredient nutrient references do **not** certify a finished dish. No M2 release acceptance or M3/M4 production promotion.

Independent evaluation protocol: [M2_INDEPENDENT_RECIPE_REVIEW_PROTOCOL.md](M2_INDEPENDENT_RECIPE_REVIEW_PROTOCOL.md), based on FAO and USDA cooking-yield / nutrient-retention methodology. Next action is to review those 150 actual recipe records using original sources and cooked-yield evidence, not to generate another set of numerical templates.


## M2 live retailer-page intermittence: fail-closed repair, 21 October 2026

**Code version `5a23954c5dd733458efa9b5ea99f67ff26766afb`; independent [source audit #39607172442](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39607172442): PASS 3/3 rice product cards + 3/3 multi-supplier cards, with 12 + 7 negative/unit tests. This is NOT M2 approval.**

### Reproduced defect and cause boundary

- [Run #39597745940](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39597745940) obtained **6/6** matching public retailer HTML cards at 12:12; [run #39597812366](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39597812366) then received **0/6** matching title pages at 12:13 despite unchanged pinned fixtures. Do **not** claim that six seller products were renamed based only on this failure. A successful HTTP 200 response can be a temporary placeholder, not the product page.
- The official retailer listings are still publicly indexed under those identifiers. Site access varies by request; do not infer continuity of live page access from success on one runner.
- **Before fix:** every page lacking the target title had only a generic wrong-title reason. **After fix:** `classify_public_response` distinguishes `EMPTY_RESPONSE`, `NON_PRODUCT_HTML_OR_PLACEHOLDER`, `ACCESS_GATE_NOT_PRODUCT_EVIDENCE`, and `PRODUCT_PAGE_IDENTITY_MISMATCH`. Negative reports retain failed-response hash/size, not raw HTML, credentials or cookies.
- `read_public_page_guarded` permits at most **one** retry for a neutral transient placeholder / network failure / HTTP 502, 503 or 504. HTTP **401, 403, 404 and 429 are not retried**. Explicit CAPTCHA/access restriction, or a genuine product-detail panel with wrong identity, is not retried. All six distinct URLs still require an independently matching title, nutritional facts and composition/manufacturer details.
- Added regressions: temporary placeholder → retry once and match; different-product page → reject without retry; CAPTCHA/HTTP 403/429 → no retry, no evidence; HTTP 503 → at most one retry. Invalid or unavailable pages remain `UNVERIFIED_*`, not approved.

### Evidence gates

| Gate | Result |
| --- | --- |
| Static manifest identities, 19 negative/unit tests | **PASS**, [run #39607172442](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39607172442) |
| Six publicly accessible HTML product cards in final source run | **PASS 6/6**, same run |
| Actual purchased package manufacturer, GTIN and all allergen traces | **FAIL / UNVERIFIED** |
| Store-address stock, checkout price, net edible amount | **FAIL / UNVERIFIED** |
| Independent 150-recipe M2 nutritional and cooked-yield acceptance | **FAIL, NOT ACCEPTED** |

A green public-page evidence-check workflow is proof of successful **limited product-page reads only**, never a substitute for exact physical package labeling or 150 verified recipes. The prior intermittent failure is retained, not erased or silently waived.


## M2 independent Gauntlet · 21 October 2026 · retailer outage and shopping matcher repair

- **Retailer fetch FAIL (public pages, not source code acceptance):** [Run #39556100133](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39556100133) reported **0/3 rice and 0/3 supplier-variation pages verified** because responses lacked the expected product titles. Six entries were retained as `UNVERIFIED_*`, without accepting stock, physical label, package brand, prices or raw-food equivalence. [Run #39555715962](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39555715962) had passed the same six public-page checks earlier, demonstrating unstable external access. **A successful public page read is not a label verification.**
- **Code:** separately attempt all three rice and three supplier pages even if one fails; emit fail-closed JSON reports, failure reasons, failed-response hashes/sizes without archiving raw HTTP bodies, and nonzero exit code for incomplete independent source checks. Supplier verification runs despite a failed rice step. Synthetic regressions cover failures and archived reports.
- **Matching bug fixed:** product-name matching was missing 11 existing food ingredients (egg, cottage_cheese, flour, onion, garlic, cucumber, bell_pepper, lemon, lentils, yogurt, cheese). Matcher now covers **37/37 IDs** with stricter limits against processed/canned/dried foods and contradictory variants. This only enables *candidate price association*: it does not prove food-composition equivalence, current inventory or allergen safety. A synthetic unit test checks all 37 registry keys.
- **Independent Android CI:** previously completed [#39516515592](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39516515592) PASS on earlier SHA. Latest code SHA needs a new full PASS; do not carry forward Android acceptance.
- **M2 release gate remains FAIL: 0/150 independently certified recipes**. 100 authored drafts + 200 generated templates are not recipe validations; actual readable packaging/trace label, chosen manufacturer and measured cooked yields still required.


## Latest M2 evidence checkpoint (not release acceptance)

- **100 authored drafts + 200 generated technical prototypes = 300 records.** New batch `CuratedRecipeBatch3` contributes 24 distinct recipes with input gram weights, steps, kitchen equipment and time. These remain **CURATED_DRAFT**, without actual measured cooked yields or independent cooking-source approval.
- **Source evidence PASS: 37/37 ingredient reference nutrients** linked to independently checked original USDA archives or a specific Russian manufacturer; no inference that Russian store SKUs match those reference foods.
- **Russian retailer public-page PASS (three known multi-supplier cards):** oatmeal VkusVill #1248 (3 suppliers), eggs #15544 (8 suppliers), buckwheat #17699 (4 suppliers; 335.4 vs 346.5 kcal/100g depending on manufacturer), public-page hash evidence in [official public-page CI #39511335989](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39511335989). In the shopping domain they are blocked from blindly inheriting reference KБЖУ until the physical manufacturer-specific package is confirmed. This is **NOT proof of GTIN, real package/trace-label verification, address-specific price or stock**. The public retailer site is sometimes temporarily inaccessible; incomplete responses must be marked FAIL/UNKNOWN, never approved by default.
- **Gauntlet FAIL→PASS, current executable code:** first [Android CI #39511336024](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39511336024) failed three tests after increasing the catalog to 300 items. Fixed both obsolete CSV count expectations (now 301 lines) and the prematurely truncated protein-diversity candidate search. Independent [GitHub Android CI #39512171706](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39512171706) on commit `2c75cbb5f124c796a8c7b3accb3115441332d5db`: **PASS static/JVM tests, debug APK, per-recipe M2 CSV, and Android emulator UI smoke**. This is a developmental APK build, not a production release. Full original source snapshot at the linked run; no M2 recipe certification inferred.
- **M2 acceptance still FAIL: 0/150 independently verified recipes.** Input measurements are not final dish yield measurements. Exact Russian retail package labels, trace allergens and external recipe technology reviews remain missing. Production APK and M3 milestone promotion prohibited.

## Historical checkpoints (20 October 2026 onward)

# FoodPlan AI · Gauntlet CI Evidence · 20 October 2026

## M2 · текущая проверка сырья и маркировки

- **37/37 ингредиентов каталога имеют закреплённый источник КБЖУ:** 11 USDA Foundation Foods April 2026, 25 USDA SR Legacy April 2018 и один конкретный российский источник РОСМОЛ (творог 5%, 350 г). Это не проверка аллергенов и не разрешение заменять товар любым аналогом.
- **PASS независимая перепроверка архивов USDA**: [Foundation #39474937524](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39474937524) и [SR Legacy #39474937678](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39474937678). Машинная проверка сопоставляет оригинальный CSV с описанием, четырьмя нутриентами и фактическими числами Kotlin; не допускает ссылок вне реестра. Ещё три записи (точно определённые формы нута, тофу и лимона) сверены в [SR Legacy #39478207453](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39478207453).
- **Аллергенная маркировка:** добавлена схема данных по 15 регламентированным категориям ТР ТС 022/2011 и unit-тесты точного SKU, маркировки, возможных следов, устаревания. **Реальные этикетки не получены и никакое блюдо не объявлено безопасным**. См. `docs/qa/M2_ALLERGEN_REVIEW.md`.
- **Кулинарный выход блюда:** регистрируется отдельно от суммарных сырых граммов и должен иметь независимое подтверждение; для 76 черновых рецептов реальные измерения пока отсутствуют.
- **Приёмка M2:** 76 самостоятельных черновых рецептур + 200 комбинаторных прототипов, независимо принятых **0 из 150**. Дальнейшее наращивание числа карточек не заменяет проверку выхода готовых блюд и реальных этикеток.
- **Android: PASS**: [полный прогон #39475245443](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39475245443) завершился успешно, включая эмулятор. Это подтверждение тестов на данном SHA, но не принятие M2.


## M2 · Продолжение проверки SKU и пробелов сырья

- Код проверки этикетки теперь требует **передать ожидаемый SKU** и сверить его с SKU доказательства одновременно с точным URL товара. Отсутствующий или другой артикул не может дать результат без найденных аллергенов.
- Источники нутриентов: **37/37**, неразмеченных источников 0. Автоматический `tools/m2_gap_manifest.py` сопоставляет фактический перечень Kotlin с двумя pinned USDA-реестрами и отдельной фиксацией российского производителя и создаёт `m2-source-gap-report/ingredient-gaps.json`. Проверка реальных чисел остаётся отдельной задачей официальных USDA CI.
- Маркировка, измеренные выходы готовых блюд и независимое подтверждение рецептур отсутствуют. **M2 = FAIL, 0/150**. Отчёт об исходных пробелах не является принятием данных.

### M2 · Привязки к сырью, независимо проверенные во второй итерации

- `chickpeas`: консервированный нут, слитая жидкость; FDC 173800; 139 ккал, Б 7.05, Ж 2.77, У 22.53 на 100 г.
- `tofu`: твёрдый тофу с сульфатом кальция и нигари; FDC 172448; 78 ккал, Б 9.04, Ж 4.17, У 2.85.
- `lemon`: сырой лимон без кожуры; FDC 167746; 29 ккал, Б 1.1, Ж 0.3, У 9.32.

Не является подтверждением для иных видов и составов или конкретных упаковок российских магазинов. **Исторический результат партии: 25/37; на текущей ревизии источники 37/37, рецепты всё ещё 0/150.**

### M2 · Полное покрытие исходной пищевой базы, независимая сверка

- **36/37 USDA:** [SR Legacy CI #39485254105](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39485254105) и [Foundation CI #39485261325](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39485261325), оба PASS; оригинальные ZIP CSV проверяются по FDC ID, точному названию и четырём числам КБЖУ из Kotlin.
- **1/37 российский источник:** РОСМОЛ, *творог 5%, 350 г*, производитель указывает 121 ккал / Б 16 / Ж 5 / У 3 на 100 г. [Отдельный producer CI #39485267982](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39485267982) сверяет оригинальную HTML-страницу, состав и значения в Kotlin, сохраняет SHA-256 исходной страницы. Не подменять американским cottage cheese или чужим SKU.
- **M2 source gate = PASS 37/37. M2 recipe gate = FAIL 0/150.** Пока нет полных проверок реальных упаковок, пищевой термообработки, массы готового блюда и независимого технологического подтверждения 150 рецептов. Импорт источника не должен автоматически проставлять `allergenCompositionReviewed=true`.

## M2 independent audit report · 20 October 2026

- **PASS, domain unit tests and debug APK build**: [GitHub Actions #39468768873](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39468768873).
- **PASS, independently read CI artifact**: [m2-recipe-evidence-review, artifact #12286093607](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39468768873/artifacts/12286093607), CSV file `recipe-review.csv`. Direct independent CSV parsing confirmed 276 data rows, 200 `GENERATED_TEMPLATE`, 76 `CURATED_DRAFT`, and **0** `nutrition_verified=true`.
- **PASS, weight basis**: no `UNKNOWN_BASIS` strings in 276 report rows. A new ingredient-state registry records raw, dry, canned/drained, frozen and packaged weights and labels these on the Android recipe screen.
- **PASS, release fail-closed**: each of 276 rows still shows `ALLERGENS_UNREVIEWED`, `NUTRIENTS_UNSOURCED`, `RECIPE_SOURCE_MISSING`, `UNVERIFIED_COOKED_YIELD` and `UNVERIFIED_RECIPE`. No recipe is independently accepted.
- **PENDING, Android emulator**: the `emulator-smoke` job from Actions #39468768873 had not finished at time of evidence export. Do not report it PASS unless its status is verified.
- **M2 GATE = FAIL**. CSV is an inspectable evidence inventory, not user-ready certified nutrition information. Do not issue final APK.


## Текущая приёмка M2: 76 самостоятельных черновиков

- **Рецепты**: 76 отдельно составленных черновиков + 200 комбинаторных шаблонов = 276 элементов каталога. Шаблоны не считаются выполнением рецептурного M2.
- **Источники**: 11 из 37 ингредиентов содержат точные ссылки на записи USDA Foundation Foods: рис, куриная грудка, цельное яйцо, брокколи, белокочанная капуста, огурец, чеснок, атлантическая треска, выращенный атлантический лосось, груша Анжу и пшеничная необогащённая мука. Это не подтверждение российского SKU или следовых аллергенов.
- **PASS (промежуточный)**: новая партия из 16 рецептов прошла JVM unit-тесты [GitHub Actions #39466828594](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39466828594) до более поздних изменений. Полный PASS самой последней ревизии проверять отдельно.
- **Gauntlet FAIL (выпуск заблокирован)**: 0 из 150 рецептов прошли независимую проверку рецепта, происхождения КБЖУ, режима массы сырья и маркировки аллергенов.
- **USDA candidate research**: [29 групп продуктов](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39467347614) выгружены в отдельный артефакт. Попутно обнаружена и исправлена ошибка формата JSON-манифеста; новый CI должен проверить его чтение.
- **Экономия CI**: добавлено предотвращение параллельных устаревших Android-прогонов. CANCELLED для старой ревизии не равно FAIL исходного кода.
- Этап M3 не принимается раньше M2. Корзина остаётся внутри FoodPlan AI, без оформления магазинного заказа.


## M2 current gate · 76 authored drafts, 20 October 2026

- **IMPLEMENTED**: 76 independently written, source-unverified recipe drafts split across curated recipe batches, plus 200 generated templates. Total 276 records; **independently verified: 0/150**. Prior sections listing 24 recipes are historical.
- **IMPLEMENTED**: independent tests for added 16 recipes, distinct ID, weights, allergen tagging and required kitchen equipment. Added an explicit mass-state registry for all 37 ingredients (raw/dry/drained/frozen/from package) and visible labels in Android recipe view.
- **PENDING QA**: [Android CI #39467869243](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39467869243) for latest mass-state UI test build. No acceptance is inferred until all jobs finish successfully.
- **M2 RELEASE GATE FAIL**: raw/cooked yield and label-level allergen provenance, complete source-checked macros, independent preparation review and 150 real verified recipes remain incomplete. M3–M6 cannot be accepted.


## M2 cookbook milestone · 20 October 2026

- **PASS Kotlin/JVM**: 24 independently authored recipe drafts added with raw ingredient weights, cooking directions, time, effort and kitchen equipment. 200 generated templates remain separate for regression; total in-memory catalogue: 224.
- **PASS Kotlin/JVM**: `CuratedRecipeDraftsTest` checks unique dishes, ingredient IDs and quantities, equipment, diet exclusions and declared allergens. Fixed 3 ambiguous/over-short directions and corrected no-appliance scenario to use cold breakfasts and salads.
- **PASS Kotlin/JVM**: `RecipeEvidenceAuditTest` rejects recipes with unsourced ingredients, unreviewed allergens or absent recipe sources. Independent verified count is **0/150**. All 24 curated drafts are **unverified**, not ready for safety/clinical claims.
- **PASS CI**: [Actions #39456309444](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39456309444) completed static/JVM, debug APK and Android emulator successfully for corrected curated drafts.
- **PASS CI static + JVM + APK**: [Actions #39457005938](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39457005938) includes offline USDA FDC candidate-import tests and quality gate; latest emulator job was still running at report time.
- **PARTIAL USDA SOURCE MATCH**: GitHub Actions #39458032749 downloaded the official April 2026 Foundation Foods CSV and produced 5 candidate lists after fixing false substring matches and incomplete nutrient rows. Two ingredient-level values were matched by exact raw-food description and FDC ID: white long-grain rice #2512381, skinless boneless chicken breast #2646170. Allergen/brand equivalence and entire recipe provenance remain unverified. No complete recipe may count as independently verified.
- **PASS**: [Actions #39458032749](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39458032749) exported real, complete-nutrient USDA candidates; downloadable artifact #12280039876 remains NOT VERIFIED.
- **M2 status**: IN PROGRESS / RELEASE FAIL. M3–M6 must not be accepted until independent content validation is complete.
- Source and acceptance details: `docs/qa/M2_SOURCE_PROVENANCE.md`.


## Budget-based internal shopping · updated 20 October 2026

**Current contract:** FoodPlan keeps grocery list internally. Retailer websites are data sources for product variants, pack sizes, observed prices, star ratings/review counts and availability; no transfers to retailer shopping carts. Obsolete cart-handoff source/tests removed from main.

**Gauntlet evidence:**
- **PASS** [CI #39450399813](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39450399813) after retry: static audit, domain unit tests, debug APK and Android emulator (first attempt failed during Android SDK/ADB startup; rerun finished successfully).
- **PASS** [CI #39451567023](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39451567023) static/unit build on most recent source test changes; emulator job scheduled/running at report time.
- **PASS** budget-fixture comparison 2 500 ₽ vs 25 000 ₽ under the same weekly ingredient requirements: low budget does not pick out-of-budget high-rated luxury SKU; high budget can improve review quality while not forcibly spending the full ceiling.
- **PASS** price integrity: unknown city/store, stale or missing quotes do not establish budget compliance; out-of-stock excluded; no fictitious zero-price products.
- **PASS** budget-week refiner prototype: over-budget plan attempts bounded safe meal substitutions; generous budgets may increase ingredient/protein diversity if rated source products cover a complete basket; otherwise MISSING_PRICES.
- **PASS** removed all five obsolete store-cart-transfer source and test files from GitHub repository.
- **PASS** Magnit catalog DOM extract parses observed rating and review count from HTML structure; ratings missing from actual cards remain missing, not zero.
- **NOT ACCEPTED** live address-scoped store inventory, complete real catalog, textual review analysis, 150 independently verified recipes and clinical allergen safety, global optimal nutrition/price plan, all-Russian-store support, production release.

**No user APK release** until independent evidence-based M2–M6 acceptance.


## АКТУАЛЬНЫЙ статус M3/M4 · 20 октября 2026

**Scope исправлен:** корзина существует только внутри FoodPlan AI. Отменены все планы автоматического наполнения магазинной корзины, интерфейс и код handoff удалены. Старые пункты ниже сохранены как исторические записи и не являются действующими требованиями.

**Реализовано в ветке main:**
- BudgetBasketOptimizer: совокупная стоимость полной недельной корзины по фасовкам, отличие 2 500/25 000 ₽, выбор альтернатив с учётом рейтинга и числа отзывов, неподтверждённое наличие/пропущенные цены.
- BudgetWeekRefiner: ограниченный пересчёт блюд на дорогой неделе и разнообразие белков при большом бюджете; запрещено считать отсутствующие цены нулевыми.
- Магнит WebView: чтение видимых карточек, рейтинга и числа отзывов (при наличии), локальное сохранение; магазинная корзина не меняется.
- UI: самостоятельная продуктовая корзина, цены по городам и магазинам, отзывы и уровень уверенности, кнопка пересчёта меню по бюджету.

**Предельные ограничения:** каталог неполный, наличие конкретной торговой точки пока не подтверждено, рецепты/КБЖУ ещё черновые. M3, M4, M6 остаются IN PROGRESS; релиз закрыт. Независимые тесты см. docs/qa/BUDGET_GAUNTLET.md и [Actions](https://github.com/xxiamadelxx-blip/foodplan-ai/actions).

Исторический журнал разработки:


Source repository: https://github.com/xxiamadelxx-blip/foodplan-ai

## M2 work in progress
- Added domain taste survey (25 dishes), deterministic ranking and candidate rejection reasons. Await CI confirmation.
- M2 remains NOT ACCEPTED: recipe catalogue with nutrition/provenance and actual in-app candidate recommendation not complete.

## M2–M5 implementation checkpoint · 20 October 2026

Code in main now contains the following, under **prototype** status:
- Survey of 25 dishes with persisted votes and deterministic tag scoring.
- 200 **generated recipe combinations**, not 150 independently validated full recipes; estimated nutrient values and recipe steps.
- End-to-end generation of 7 days with meal scaling and diet/ingredient/time/kitchen filters.
- Aggregated groceries with family-size scaling, full-week pantry deduction, provisional package counts.
- Manual pack prices in RUB, independently scoped by city and selected retailer, always unverified as live prices.
- Meal replacement recalculates day macros and full-week shopping; strict allergen/dislike/known ingredient checks.
- Reports and release gate: docs/qa/END_TO_END.md, docs/qa/RELEASE_GATE.md.

**Most recent confirmed CI:** GitHub Actions #39432169349 successfully completed JVM/static + emulator for recipes and instruction scaling. #39431844471 confirmed manual pack-price UX. Newer modifications for Russian dislikes and stronger taste ranking are undergoing further CI, see GitHub Actions #39432856803. Do not mark these new changes Android-pass before result arrives.

**Not accepted:** 150 independently verified recipes, traceable nutritional facts, allergen trace/cross-contamination guarantees, live Russian shop prices, budget-constrained optimization, full independent safety QA, signed user release.

## Experimental retailer catalog capture · 20 October 2026

- **PASS (code/JVM)**: Catalogue price model, current displayed price parser, pack-size extraction, matching of Russian product titles, city/store association, six-hour expiry, product-specific pack arithmetic and budget estimate. [CI #39438089262](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39438089262) has completed static + JVM checks successfully.
- **PASS (earlier Android milestone)**: Android WebView integration compiled; save/read observed offers by SKU, city, shop; shop quotes presented separately from manual prices. [CI #39436881434](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39436881434) passed.
- **PENDING (latest Android)**: Browser DOM WebView instrumentation test + matcher safety change; final emulator result of [#39438089262](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39438089262) is still running at report time.
- **NOT VERIFIED**: Actual direct catalog scraping in user-selected Russian delivery address on physical Android. Browser DOM selectors were inspected on a live Magnit catalog HTML capture, but saved offer from a live Android WebView is not independently demonstrated.
- **NOT IMPLEMENTED**: Product catalogs for other Russian retailers; background unattended full-catalog crawl, price comparison including delivery and loyalty discounts, real final checkout/stock validation.
- **Source behavior**: Perekrestok and 5ka direct technical fetch returned JavaScript challenge pages. Do not bypass provider protections.
- **Release decision**: M4 remains **IN PROGRESS** and M6 remains **NOT ACCEPTED**. No user APK release.

## Cart handoff progress · 20 October 2026

- **PASS (Android emulator simulation)**: [Actions #39445619093](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39445619093) includes a WebView test using a simulated product page with the observed Magnit `v-product-detail-add-to-basket-button`. App JavaScript located the official button and clicked exactly once. This does **not** verify a real seller-side cart.
- **PASS (JVM and APK)**: StoreCartTransfer builds a SKU/quantity queue from weekly shopping, omits stale/unavailable offers, preserves exact URL, handles packing and total. Unit tests and CI for this code passed.
- **IN DEVELOPMENT**: In-app shop handoff opens each selected real SKU in Magnit WebView and can attempt a user-requested official add-button click. User must verify actual shop quantity and confirm each SKU. Confirmed proposal matching from a visible catalogue page is possible in one tap.
- **NOT PROVEN**: no automated check of real logged-in Magnit basket, zero proof of 10-item unattended population, no final retailer-stock/checkout validation, no other-network cart builders. Release gate is NOT met.
- **Most recent code**: bulk confirmation of suggested SKUs from the current visible catalogue, see `445f5a9d2848ea8d73d81348dc7219a4d538db2b`; CI results for this commit require independent recheck.

## M1.1: техника и усилия готовки (20.10.2026)

- **PASS**: 23 кухонных инструмента/прибора доступны в анкете.
- **PASS**: три уровня с полными пользовательскими названиями, отдельными от длительности готовки.
- **PASS**: хранение `cookingEffort` и выбранного оборудования через Android DataStore, round-trip в инструментальном тесте; старые профили без ключа получают FAST.
- **PASS**: фильтр будущих рецептов учитывает требуемое оборудование, сложность (active time, techniques, dishes to wash) и отдельно время.
- **PASS**: JVM-тесты, сборка APK, компиляция Android-тестов, UI-тесты и сохранение анкеты в эмуляторе API 35.
- **PASS**: [GitHub Actions #39425235582](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39425235582), commit `0d07462b6e480bfa375505473d9fe52f7bf1c580`, artifact `foodplan-m1-debug-apk` ID `12265024946`.
- **NOT IMPLEMENTED**: фактический недельный планировщик и готовый каталог рецептов; M2/M3 должны подключить усилия к подбору реальных блюд.
- **NOT VERIFIED**: восстановление после убийства процесса отдельно от перезапуска DataStore; тестовая Debug-APK не является выпуском Play Store.

## Final verification for M0 + M1 initial APK
- **PASS**: Static schema/fixture audit and repository structure.
- **PASS**: Kotlin domain unit tests, including package pricing, pantry subtraction, city mismatch, unconfirmed price and allergen exclusions.
- **PASS**: Android debug APK assembled for API 26+.
- **PASS**: Instrumented Android UI smoke test using cloud emulator API 35.
- **PASS**: DataStore roundtrip for all profile fields in a fresh ProfileStore instance.
- **PASS**: GitHub CI workflow complete success, run [#39423600455](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39423600455), commit `96640f18ca9545914db5be71b9cc9fb2856b2371`.
- **PASS**: `foodplan-m1-debug-apk` artifact ID `12264942871` from same run.
- **NOT VERIFIED**: Separate adb force-stop/process-death restore test. DataStore reopen test is not equivalent to killing app process.
- **NOT IMPLEMENTED**: Real-time Russian retailer price adapters, 25 food-preference cards, 150+ verified recipes, seven-day plan; covered by later milestones.
- **NOT RELEASE**: Debug APK is a milestone test artifact, not signed release.

## Gauntlet corrections and independent checks
1. Initial CI [#39422189757](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39422189757) **FAIL** SDK setup installed removed `tools` package. Removed obsolete Android SDK action, used runner-preinstalled SDK.
2. Run [#39422415729](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39422415729) **FAIL** Compose 2026 BOM required AGP 9.1 / compileSdk 37. Pinned compatible Compose BOM 2025.09.01 with AGP 8.13.
3. Run [#39422818345](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39422818345) **PARTIAL** APK PASS, emulator test compilation FAIL due invalid test import.
4. Run [#39423275736](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39423275736) **PARTIAL** updated persistence test present, emulator still fails old import.
5. Final run [#39423600455](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39423600455) **PASS** static, Kotlin, APK and Android emulator after test-import correction.

**Note:** Actual app currently implements **M1 onboarding only**. M0/M1 milestone PASS does not mean nutritional planning/retail prices are complete.
