# FoodPlan AI · exact-SHA Gauntlet · 6 December 2026

**Verified source/test SHA:** `4cda7d5a28e7a258714c05ce881e3ece59446c7c`  
**Working branch:** `m4/integrated-retail-20261022` · draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`.

## Changes in this code package

- Replaced nutrient-database ingredient names in the weekly plan, shopping views, recipe suggestions and retailer-catalog suggestions with shopper-facing product names from `ShoppingDisplayNames`.
- Replaced internal cooking-effort enum identifiers with the localized labels «Минимум усилий», «Обычная готовка» and «Сложная готовка».
- Updated Android UI assertions to require the shopper names and reject the internal labels.

## Exact-SHA verification

| Check | Result |
|---|---|
| Android CI [#47616761735](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47616761735) | **PASS**: static audit, Kotlin/JVM tests, debug APK, evidence exports and Android emulator smoke. All **81/81** instrumentation tests passed; no skips or failures. |
| M5 cold restart | **PASS on emulator**: 8 force-stop → cold-relaunch steps. Evidence artifact [#15973604847](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47616761735/artifacts/15973604847) identifies emulator coverage; a physical Android device remains untested. |
| Actual planner export | **PASS_AGGREGATION_ONLY**: 7 days, 21 meals, 31 shopping ingredients; dietary adequacy and cooked-yield safety remain unverified. Evidence [#15974136217](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47616761735/artifacts/15974136217). |
| M2 documentary review export | **150/150 source-reviewed**, 0 optional physical trials. The separate independent-review queue still has 150 missing cooked-yield records, 150 missing external method reviews and 150 missing SKU-specific allergen proofs. Queue [#15973678587](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47616761735/artifacts/15973678587); independent queue [#15973394412](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47616761735/artifacts/15973394412). This is not full M2 acceptance. |
| M4 public prices [#47616761763](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47616761763) | **PASS for source reads; weekly coverage PARTIAL**: exact price/package coverage for 28/31 ingredients; known subtotal **780,296 kopeks (7,802.96 ₽)**. Whole-week total remains UNKNOWN because banana, egg and oil counts cannot be converted from mass without evidence. Evidence [#15973447806](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47616761763/artifacts/15973447806). |
| M6 packaging [#47616761702, attempt 2](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47616761702) | **PASS packaging-only**. Artifact [#15974191297](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47616761702/artifacts/15974191297) is unsigned and marked non-installable; persistent release signing and a distributable release APK are not verified. |
| Debug APK | Built by Android CI; development artifact [#15974116380](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47616761735/artifacts/15974116380). |
| PR checks | All four required checks pass on this source/test SHA. |
| Working tree | `git diff --check` passed before this documentation update. |

## Failure and retry record

- At `803aeb0`, Android CI first hit Maven Central HTTP 429; its retry then exposed an invalid explicit assertion import. The import was removed and the new code continued to an exact-SHA run.
- At `aa7225e`, Android smoke found two stale UI expectations for the former nutrient labels. The UI was displaying the new shopper names; the assertions were updated to those labels and now reject the old text.
- M6 attempt 1 at `4cda7d5` stopped on Maven Central HTTP 429 before packaging. Attempt 2 passed on the same SHA. M4 and Android CI passed on their initial `4cda7d5` attempts.

## Open acceptance gates

- **M2 overall:** cooked yield/retention, independent method review and exact package/allergen evidence remain incomplete. Keep unsupported values UNKNOWN; physical cooking of all 150 recipes is not required.
- **M3:** the weekly plan and grocery aggregation work, but dietary adequacy and full-week affordability have not been independently proven.
- **M4:** public chain price evidence is partial; no full-week total is asserted.
- **M5:** emulator force-stop persistence passed; physical-device behavior is unverified.
- **M6:** debug APK is available for QA; signed, update-compatible distribution has not been verified.

**Next task:** continue the existing M3 user-path and basket criteria while preserving the M2/M4 unknowns above. No new milestone is introduced.
