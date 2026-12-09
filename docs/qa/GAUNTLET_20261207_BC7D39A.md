# FoodPlan AI · exact-SHA Gauntlet · 7 December 2026

## Source checkpoint

- Branch: `m4/integrated-retail-20261022`.
- Draft PR: [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`.
- Exact code/source/test SHA: [`bc7d39a8bc96aa10982a478531a47b721e6a4375`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/bc7d39a8bc96aa10982a478531a47b721e6a4375).
- Documentation/evidence will be committed separately; this report records the source/test SHA exercised by CI.

## Results

| Area | Exact result | Evidence |
|---|---|---|
| Android CI | [#47800958975](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975) succeeded in both jobs. Static checks, JVM/domain suite, and debug APK build passed. Emulator UI: **87/87**, 0 skipped and 0 failed. | [M5 cold-start evidence #16052580910](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16052580910) |
| Local Python | **176/176 PASS**; focused cooked-component audit **14/14 PASS**; `py_compile` and `git diff --check` passed. | Run from the checked-out exact source SHA. |
| M2 documentary methods | **150/150 PASS**, pending/invalid 0. This is documentary technique coverage, not full-dish or recipe acceptance. | [Artifact #16050884514](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16050884514) |
| M2 raw macros | **150/150 PASS**, 36 ingredient IDs / 37 pinned sources. | [Artifact #16051711178](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16051711178) |
| M2 cooked components | **5/5 PASS**, including the new salmon component recalculation. Overall M2 remains `OPEN_NOT_EVALUATED_BY_THIS_CHECK`; component arithmetic is not full-recipe cooked nutrition, yield or retention. | [Artifact #16050919708](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16050919708); [salmon source check](M2_COOKED_SALMON_COMPONENT_NUTRITION_SOURCE_CHECK_20261207.md) |
| M3 production week | **7 days / 21 meals / 31 ingredients**, `PASS_AGGREGATION_ONLY`. Raw-macro screen has no days outside the descriptive adult AMDR ranges, but source status is raw estimates, cooked yield/retention is unverified, and `dietary_adequacy_verified=false`. | [Artifact #16051845791](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16051845791) |
| M4 public prices | [Manual workflow #47801006863](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47801006863) succeeded: **35/35** official price pages. Actual week is **28/31** exact purchase conversions; banana/egg/oil remain unknown. Known subtotal **7,807.96 ₽**; modeled partial sum **8,143.45 ₽**; `full_week_total` and `full_week_within_budget` remain null. The known subtotal exceeds the 356 ₽ fixture. These are public indicative prices, not checkout prices. | [M4 artifact #16051901970](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47801006863/artifacts/16051901970); [unit follow-up](M4_PURCHASE_UNIT_FOLLOWUP_20261207.md) |
| M2 retailer evidence | [Manual workflow #47801006553](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47801006553) failed closed. Offline tests passed; 1/3 rice pages and 2/3 supplier pages were verified, with exact composition/supplier failures recorded. No actual package label or allergy clearance resulted. | [Recheck report](M2_RU_RETAIL_LIVE_RECHECK_20261207.md); retained artifacts under `evidence/m2-live-*-20261207-bc7d39a8/` |
| M5 persistence | Emulator force-stop and fresh-process relaunch: **8/8 PASS**. The weekly plan and linked batches restored in UI. This is emulator evidence only. | [Artifact #16052580910](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16052580910) |
| M6 update | [Workflow #47800958905](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958905) succeeded: `com.foodplan.ai`, main baseline versionCode 8 → candidate 9, same ephemeral signer, update-in-place and synthetic-profile restoration passed on emulator. Physical device and persistent release signer were not verified. | [Artifact #16051246976](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958905/artifacts/16051246976) |

## APK outputs

- Debug QA APK: [artifact #16052400002](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16052400002), local copy `/workspace/foodplan-ai-debug-bc7d39a8/app-debug.apk`, SHA-256 `83ebb5ffb5cfb34f5cc6c286d9cb3744d595dd4207595cc1a50dc531a55d7b7b`. This is an installable debug QA build, not a signed release build.
- M6 unsigned release candidate: [artifact #16051246976](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958905/artifacts/16051246976), SHA-256 `df5792e1a55b7b844cec4748a7360ede9bcefff4dcb4927bd2811738e2cb84b3`; non-debug but unsigned, `installable=false`. Do not distribute it.

## Gates still open

- **M2:** completed-dish yield/nutrition and nutrient retention are not independently established. Exact Magnit cottage-cheese SKU `1000091079` still lacks a verified EAN-to-SKU binding and current reverse-side ingredients/traces label; `UNKNOWN` is not allergy approval. See the [exact-SKU source review](M2_EXACT_SKU_COTTAGE_CHEESE_LABEL_CHECK_20261207.md).
- **M3:** personalized nutritional adequacy and exact whole-week affordability remain unproven. A 7/7 descriptive adult macro-range screen is not dietary clearance.
- **M4:** exact unit conversion for banana, egg and oil is still missing; no complete week total or within-budget result is claimed.
- **M5:** physical Android force-stop/reopen has not been tested.
- **M6:** protected persistent signing was not verified for this candidate, so no signed distributable release APK was produced; CI's temporary signer only proves the emulator update path under that temporary identity.

**Next concrete task:** obtain an authoritative current reverse-side label image or exact-package record directly bound to EAN `4602358004653` and Magnit SKU `1000091079`. Until that exists, keep the allergen state `MISSING_OR_UNVERIFIED_LABEL`; continue with an independent open milestone task if the source is unavailable.
