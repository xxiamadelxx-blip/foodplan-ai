# FoodPlan AI · Gauntlet · 7 December 2026

## Exact source/test checkpoint

- Branch: `m4/integrated-retail-20261022`; draft [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`.
- Source/test commit: [`e72cd6ac2e857f920f0c138c6171d05acc6a7f1a`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/e72cd6ac2e857f920f0c138c6171d05acc6a7f1a).
- New source: USDA ARS Release 1, group 13 broad boneless retail cuts, Braised, mean 67%, n=361, SD 7.4 pp, range 56–84%. For 200 g raw beef in `cur_beef_chickpea_braise`, the factor estimates about **134 g of beef component**; scaling the source range gives 112–168 g. It is not a FoodPlan batch measurement or a prediction interval. USDA braised other cuts; applicability remains approximate.
- The old USDA flank broiled/grilled rows remain rejected for the braise. The new factor does not produce whole-dish mass, cooked K/P/F/C, or nutrient retention; nutrition stays `RAW_EDIBLE_INPUT_ESTIMATE`. Exact SKU composition, allergen traces, and a physical FoodPlan trial remain UNKNOWN. [Source report](M2_BEEF_CHICKPEA_BRAISE_YIELD_SOURCE_CHECK_20261207.md), [pinned source facts](evidence/m2-braised-beef-retail-yield-candidate-20261207.json).

## Checks and exact CI

- Local Python suite: **211/211 PASS**; focused source regressions: **7/7 PASS**; USDA source audit: `PASS_APPROXIMATE_BRAISED_BEEF_COMPONENT_ONLY`; `audit_m0.py`, `audit_no_runtime_ai.py`, YAML parse, local report links, and `git diff --check` passed.
- Exact Android CI [#47877400291](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291): both jobs passed. JVM/domain and debug APK passed; Android UI **88/88**, 0 skipped/failed. M5 ADB force-stop/cold relaunch **8/8 on emulator**, [artifact #16085668336](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16085668336), preserved under [m5-emulator-e72cd6a](evidence/m5-emulator-e72cd6a/). `physical_android_verified=false`.
- M2 artifacts on this SHA: [documentary gate #16084789260](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16084789260) **150/150**, 0 pending/invalid; [cooked-component audit #16085988182](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16085988182) **7/7**; [raw K/P/F/C #16086945083](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16086945083) **150/150**, 36 ingredient IDs / 37 pinned sources. The beef mass estimate is not counted as an eighth cooked-nutrition record. Overall M2 remains OPEN.
- M4 PR/offline gate [#47877400764](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400764) passed its offline checks. Direct public-price reading was skipped by the PR guard. The last manual live-price evidence remains the separate 86aa8a4 run documented in [the M4 report](M4_PUBLIC_WEEK_PRICE_CHECK_20261207_86AA8A4.md); do not attribute those page observations to e72cd6a.
- M6 [#47877400685](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400685) passed update-in-place on an emulator using the actual `main` baseline `5358945767d22cfaf56b55772ac0b2c1b8a3d7ed`, versionCode 8→9, and restored a synthetic profile. `com.foodplan.ai` was tested with an ephemeral per-run signer; permanent signing remains unverified and public release remains BLOCKED. [Evidence](evidence/m6-update-e72cd6a/); CI artifact [#16084938457](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400685/artifacts/16084938457) is unsigned/non-installable.
- Official-page workflow [#47877400606](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400606) was skipped by the PR guard.
- Installable **debug QA APK**, not a release APK: [artifact #16086600644](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16086600644); local copy /workspace/foodplan-ai-debug-e72cd6a/app-debug.apk (исторический локальный путь `/workspace/foodplan-ai-debug-e72cd6a/app-debug.apk`; не ссылка на действующий APK), 12,341,631 bytes, SHA-256 `627ffd5a53681093713e008e095f22dac66225f5812d0d67337fc135769c5038`.

## Remaining gates and next task

- M2 full acceptance remains open for whole-dish cooked evidence and exact-package composition/traces; the latest ingredient-source inventory has **0** approved Russian retail labels.
- M3 exports seven days / 21 meals / 31 ingredients as aggregation only. The historical 356 ₽ pilot covered 7 needs and left 24 uncovered; dietary adequacy and complete-week affordability remain unproven.
- M4 full-week exact pack and price coverage is unresolved; 28/31 were exact in the last separate live capture, with banana, egg and oil conversions unknown.
- M5 passed on an emulator only. Physical Android remains untested.
- M6 permanent release signing is not verified. The signed internal smoke used an ephemeral key; no release APK was produced.
- Next M2 task: screen a **different planned packaged ingredient** for an authoritative exact retailer SKU plus readable composition and trace label; do not repeat the `1000091079` search without new source material. Preserve UNKNOWN unless the exact package can be bound to both records.
