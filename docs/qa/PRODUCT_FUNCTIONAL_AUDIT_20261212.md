# FoodPlan AI · functional audit · 13 December 2026

## Audited checkout and evidence

This update records exact code/test SHA
[cb0e8333b60fd63463942a28ce143a9220dbf14e](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/cb0e8333b60fd63463942a28ce143a9220dbf14e), branch
m4/integrated-retail-20261022, draft PR #3. Android CI
[#49055146532](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532) passed JVM/domain checks, debug APK
build, **131/131 Android UI tests**, and **16/16 M5 emulator OS force-stop /
cold-relaunch steps**. In the production shopping UI → DataStore →
MultiStoreBasketOptimizer E2E, the user switches from Магнит to unsupported
price chain Лента. The prior Магнит price remains under its original DataStore
key; the Lenta chicken line and complete basket stay UNKNOWN, no Магнит line is
shown, and all pinned meals remain unchanged. The estimate fixture is synthetic,
not observed retailer data. The production Settings → DataStore → planner E2E
also still confirms changed taste/cuisine/method and macro target affect the
visible week while strict salmon exclusion beats a conflicting favorite.
These are emulator results, not physical-device results.

M5 ADB evidence is [artifact #16651457374](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532/artifacts/16651457374),
ZIP SHA-256 `e25511127cb592f06be8fc464aae7e977337d7bbf3f7e91520cf399f11a62c76`;
UI screenshots are [artifact #16651267755](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532/artifacts/16651267755),
ZIP SHA-256 `45bc227d278aceec960003f69e20532b5411140bd8d5e225f2912daa11a45c84`.
M6 [#49055146572](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146572) passed installed emulator update and
profile restore with a disposable CI signer. Artifact
[#16651685692](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146572/artifacts/16651685692) is unsigned and
non-installable, ZIP SHA-256
`4aa86242ec5410755ef76dfaca887966c192627aa69914ad2a3a482c14ab9321`.
Production signature and physical-device update remain unverified.

The Android workflow exported the deterministic planner result: **7 days /
21 meals / 31 ingredient needs**. This verifies generation and aggregation
only, not nutritional adequacy or a complete priced basket. M4 PR gate
[#49055146525](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146525) passed offline checks; public reads and
price comparison were skipped under the PR guard. Latest separate live
evidence remains [#49007254912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49007254912): 35/35 official Magnit
pages; **28/31** current-week needs have exact package conversions; known
subtotal **7,786.98 ₽**; banana, egg, oil and full basket remain UNKNOWN.
This is not a checkout or stock check and does not originate from the current
PR SHA. Domain code did not change; isolated domain suite remains **531/531**
at source/test SHA 8f24150.

## Module status

| Module | Current status | Observed behavior and remaining work |
|---|---|---|
| Food portrait | Integrated, partial | Structured profile separates strict food rules from preferences. Production Settings UI → DataStore → planner E2E confirms edited cuisine/taste/method tags and a personal protein target change the saved and visible seven-day week. Salmon is both liked and strictly excluded; no salmon recipe enters the week. Exact SKU composition and traces remain unknown. |
| Onboarding and initial setup | Integrated; emulator E2E passed | Compose onboarding and the production planner produce a week and shopping list. Exact Android suite passed 131/131. Physical phone setup was not tested. |
| Preferences and strict restrictions | Integrated, partial | Dietary rules, allergies, and explicit exclusions are checked before ranking. User taste/favorite feedback remains a soft ranking input. Exact current-SKU ingredients and traces are not fully verified, so package allergen safety is not certified. |
| Kitchen and tools | Integrated; kitchen-change counterfactual passed | Equipment availability filters recipes. Removing the oven in production UI now drops an incompatible pinned meal, keeps a compatible pin, recalculates shopping and persists the new profile fingerprint. Refrigerator/freezer settings constrain batch planning to 1, 4 or 7 days. Per-recipe freezing compatibility, cookware capacity, storage volume and reheating suitability remain open. |
| Shops and assortment | Integrated, partial | Store/city selection scopes price observations and user inputs. Production UI E2E proves a Magnit-scoped estimate remains in storage but disappears from the quote when the user selects unsupported-price chain Лента; Lenta is visibly marked unavailable. Automatic official-page reading currently covers Magnit. Exact local assortment/stock remains unknown. |
| Product catalog and recipe links | Integrated, partial | Recipes refer to normalized ingredient IDs; the Magnit catalog maps IDs to official product pages and pack observations. Cross-retailer SKU mapping and product availability coverage remain incomplete. |
| Prices and budget | Integrated, partial | Arbitrary weekly RUB budget, package price/size inputs, freshness and basket recalculation are implemented. Production UI counterfactuals verify estimate entry changes unlocked meal selection, and that estimates do not cross store scopes. Test prices are synthetic; latest independent retailer coverage remains 28/31 exact packs and full weekly total UNKNOWN. |
| Home inventory | Integrated; key UI flows covered | Pantry quantities reduce shopping needs, purchases and confirmed cooking update inventory, and plan generation does not automatically deduct stock. Persistence is covered by emulator restart tests; expiration-date coverage is limited. |
| Recipe catalog | Structured, source-reviewed; overall verification partial | The documentary-method gate covers 150/150 authored recipes; raw-input K/P/F/C is recalculated for 150/150; 9 cooked-component calculations were independently checked. Whole-dish yield/retention, full nutrient adequacy and package-label allergen/traces are not established. Recipe expansion remains paused. |
| Personalization engine | Integrated, deterministic, partial | Strict safety/diet/equipment/time gates precede soft ranking. Portions, household size, pantry, budget and feedback influence planning. Macro and preference outputs are not a clinical or nutritionally adequate plan certification. |
| Seven-day menu | Integrated; production UI covered | Production planner exports seven days and 21 meals. UI supports day changes, portions, batch cooking and explanations. The exported recipe values do not prove whole-week dietary adequacy. |
| Shopping list | Integrated, price coverage partial | Aggregates from the approved week and pantry. Retail observations are pack-scoped. 28/31 week needs have exact conversions in the latest live evidence; three remain unknown, so no complete total is shown. |
| Meal replacement and plan edits | Integrated; emulator UI covered | Replacement, day regeneration, portions, pins and budget changes recompute dependent plan/shopping values while retaining compatible saved meals. Price certainty remains constrained by source coverage. |
| Feedback and adaptation | Integrated, partial | Distinct feedback reasons persist and influence later ranking softly; explicit settings and hard safety rules take precedence. Not every adaptation path has a separate exact-SHA UI counterfactual. |
| User data persistence | Integrated; kitchen-edit OS cold relaunch and installed update passed on emulator | DataStore retains profile, week, preferences, feedback and pantry across OS force-stop/cold launch. The exact kitchen-edit path removes an incompatible oven pin, persists the repaired week, then restores only the compatible pin and matching shopping after `MainActivity` relaunch. Profile restore after installed update also passed. No physical-device result is claimed. |
| Backend/API | Absent by design | The planner works locally/offline and has no mandatory remote LLM or paid API. Retailer reads are source-specific and bounded. |
| Signed distribution APK | Not implemented/verified as release | Release package build and ephemeral update smoke pass, but artifact is explicitly unsigned/non-installable. Production signature and user-installable release APK remain open. |

## Data path

`FoodPlanApp` loads the persisted `ProfileSnapshot` through `ProfileStore`/DataStore. `FoodPlanHomeScreen` supplies that profile, ingredient feedback, inventory, store offers and user price inputs to the deterministic domain planner. `RecipeConstructor` and `SevenDayPlanner` apply eligibility and ranking; `BudgetWeekRefiner` consumes only price inputs that pass store/freshness/unit checks. `ShoppingAggregation.fromDays` builds needs from the selected week and subtracts valid pantry amounts. Meal edits use `SavedWeekPlanner`/the recipe batch planner and regenerate the dependent shopping result. After a profile fingerprint changes, `SavedWeekPlanner.restore` filters unsafe saved pins and `SavedWeekPlanner.capture` writes the compatible week with the new fingerprint through the production save callback. The exact M5 host ADB scenario now changes the equipment through production UI, kills the app process, relaunches `MainActivity`, and checks the repaired selection and shopping from DataStore. Purchase and cooking actions update DataStore only after explicit user action.

## End-to-end evidence and release decision

Android UI screenshots for the latest unsupported-store scenario are [artifact #16651267755](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532/artifacts/16651267755); M5 force-stop evidence is [artifact #16651457374](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532/artifacts/16651457374), ZIP SHA-256 `e25511127cb592f06be8fc464aae7e977337d7bbf3f7e91520cf399f11a62c76`. M6 artifact [#16651685692](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146572/artifacts/16651685692), ZIP SHA-256 `4aa86242ec5410755ef76dfaca887966c192627aa69914ad2a3a482c14ab9321`, is unsigned and non-installable.

The current checkout passes the exercised emulator journeys, but the functional MVP and distributable release remain OPEN. Remaining acceptance includes complete source-backed selected-store pack pricing, whole-dish nutrition/yield and adequacy, current SKU allergen/traces, per-recipe storage/capacity limitations, physical-device verification, and production-signed APK delivery.

**Next concrete work:** run the significant-stock profile E entirely through the production Settings UI: add three weekly ingredients to pantry, verify DataStore quantities, confirm the saved menu stays unchanged, and confirm the three fully stocked purchases disappear. Keep mass recipe expansion paused.
The kitchen profile persists refrigerator/freezer availability and the planner caps batch spans at 1, 4 or 7 days accordingly. `RecipeStorageGuidance` accepts a 1–4 day per-recipe refrigerator limit and displays it; all current catalog recipes use the generic four-day value. Per-recipe freezing compatibility, cookware capacity, storage volume and reheating suitability remain open.
