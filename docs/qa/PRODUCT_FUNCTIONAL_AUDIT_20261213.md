# FoodPlan AI · functional audit · 13 December 2026

## Audited checkout and evidence

This update records exact code/test SHA
[2f3a3e7be85cb8f195f15125bccf84cad23013d5](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/2f3a3e7be85cb8f195f15125bccf84cad23013d5), branch
m4/integrated-retail-20261022, draft PR #3. Android CI
[#49058564901](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901) passed JVM/domain checks, debug APK
build, **131/131 Android UI tests**, and **16/16 M5 emulator OS force-stop /
cold-relaunch steps**. Profile E now enters three substantial pantry amounts
through production Settings → DataStore UI, keeps the selected week unchanged,
and confirms the covered ingredients leave shopping. The app also has
production UI counterfactuals for a store-scoped estimate, selecting a second
store, and switching to unsupported-price Лента; the estimate remains stored
only under its original shop and unsupported prices stay UNKNOWN. Synthetic
user-price fixtures are not retailer observations. Food portrait tests confirm
that taste/cuisine/method and a personal protein target affect the visible week,
while strict salmon exclusion beats a conflicting favorite. These are emulator
results, not physical-device results.

M5 evidence [artifact #16653620358](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901/artifacts/16653620358),
ZIP SHA-256 `e8f42c1ac0486e33f1f98147c81980480f51cbd9068ea5fe5cabe83e55d7aea5`;
UI screenshots [artifact #16652809049](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901/artifacts/16652809049),
ZIP SHA-256 `3d2041a13cb88e29b27b264df4726ee04fdf74a68bb3fd6702f68aa486ea7479`.
M6 [#49058564902](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564902) passed installed emulator update
from `main` versionCode 8 to 9 and restored a synthetic profile using a
disposable CI signer. The explicit unsigned/non-installable artifact is
[#16652654396](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564902/artifacts/16652654396),
ZIP SHA-256 `ccc2989f77cffa0bcc4faf22cd233a6f3e33209163bde3a8037d6725be9aa68f`;
APK SHA-256 `310bea0c4afa76203cc5e4a67865c07e374ec06c9929bb46902d20f4bd91449f`.
It is not installable. Production signing and physical-device update remain
unverified.

The production planner exported **7 days / 21 meals / 31 ingredient needs**;
this verifies generation and aggregation only. Manual M4 workflow
[#49058724328](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058724328)
read **35/35** official Magnit pages. Current-week exact package coverage is
**28/31**, known subtotal **7,847.58 ₽**; banana, egg, oil and the full total
remain UNKNOWN. M3's observed-price partial basket spends **344.93 ₽ of 356 ₽**
on 7 products and leaves 25 needs uncovered. Neither run proves checkout cost,
complete-week affordability, store stock or dietary adequacy. Full details:
[M4 price report](M4_PUBLIC_WEEK_PRICE_CHECK_20261213_2F3A3E7.md).
M2 remains OPEN: documentary methods and raw macros are 150/150, 9 cooked
components were recalculated, but whole-dish yield/retention, adequacy and
current exact-SKU allergen labels/traces are unverified.

## Module status

| Module | Current status | Observed behavior and remaining work |
|---|---|---|
| Food portrait | Integrated, partial | Structured profile separates strict food rules from preferences. Production Settings UI → DataStore → planner E2E confirms edited cuisine/taste/method tags and a personal protein target change the saved and visible seven-day week. Salmon is both liked and strictly excluded; no salmon recipe enters the week. Exact SKU composition and traces remain unknown. |
| Onboarding and initial setup | Integrated; emulator E2E passed | Compose onboarding and the production planner produce a week and shopping list. Exact Android suite passed 131/131. Physical phone setup was not tested. |
| Preferences and strict restrictions | Integrated, partial | Dietary rules, allergies, and explicit exclusions are checked before ranking. User taste/favorite feedback remains a soft ranking input. Exact current-SKU ingredients and traces are not fully verified, so package allergen safety is not certified. |
| Kitchen and tools | Integrated; kitchen-change counterfactual passed | Equipment availability filters recipes. Removing the oven in production UI now drops an incompatible pinned meal, keeps a compatible pin, recalculates shopping and persists the new profile fingerprint. Refrigerator/freezer settings constrain batch planning to 1, 4 or 7 days. Per-recipe freezing compatibility, cookware capacity, storage volume and reheating suitability remain open. |
| Shops and assortment | Integrated, partial | Store/city selection scopes price observations and user inputs. Production UI E2E proves a Magnit-scoped estimate remains in storage but disappears from the quote when the user selects unsupported-price chain Лента; Lenta is visibly marked unavailable. Automatic official-page reading currently covers Magnit. Exact local assortment/stock remains unknown. |
| Product catalog and recipe links | Integrated, partial | Recipes refer to normalized ingredient IDs; the Magnit catalog maps IDs to official product pages and pack observations. Cross-retailer SKU mapping and product availability coverage remain incomplete. |
| Prices and budget | Integrated, partial | Arbitrary weekly RUB budget, package price/size inputs, freshness and basket recalculation are implemented. Production UI counterfactuals cover price entry, store switching and unknown-price isolation. Manual live read #49058724328 observed 35/35 official Magnit pages; current week is 28/31 exact packages and the complete total remains UNKNOWN. A 356 ₽ partial basket covers 7 products for 344.93 ₽ and leaves 25 needs uncovered. Test prices are synthetic; public prices are not checkout values. |
| Home inventory | Integrated; key UI flows covered | Profile E now enters three actual planner ingredients through Settings UI; DataStore quantities are checked, the selected menu remains unchanged, and the three fully stocked purchases disappear. Confirmed purchase and cooking also update stock only after user confirmation. Persistence is covered by emulator restart and update tests; package-surplus purchase remains the next integration check, and expiration-date coverage is limited. |
| Recipe catalog | Structured, source-reviewed; overall verification partial | The documentary-method gate covers 150/150 authored recipes; raw-input K/P/F/C is recalculated for 150/150; 9 cooked-component calculations were independently checked. Whole-dish yield/retention, full nutrient adequacy and package-label allergen/traces are not established. Recipe expansion remains paused. |
| Personalization engine | Integrated, deterministic, partial | Strict safety/diet/equipment/time gates precede soft ranking. Portions, household size, pantry, budget and feedback influence planning. Macro and preference outputs are not a clinical or nutritionally adequate plan certification. |
| Seven-day menu | Integrated; production UI covered | Production planner exports seven days and 21 meals. UI supports day changes, portions, batch cooking and explanations. The exported recipe values do not prove whole-week dietary adequacy. |
| Shopping list | Integrated, price coverage partial | Aggregates from the approved week and pantry. Retail observations are pack-scoped. 28/31 week needs have exact conversions in current live evidence; three remain unknown, so no complete total is shown. Package surplus after a user-confirmed purchase is not yet covered by an exact UI counterfactual. |
| Meal replacement and plan edits | Integrated; emulator UI covered | Replacement, day regeneration, portions, pins and budget changes recompute dependent plan/shopping values while retaining compatible saved meals. Price certainty remains constrained by source coverage. |
| Feedback and adaptation | Integrated, partial | Distinct feedback reasons persist and influence later ranking softly; explicit settings and hard safety rules take precedence. Not every adaptation path has a separate exact-SHA UI counterfactual. |
| User data persistence | Integrated; kitchen-edit OS cold relaunch and installed update passed on emulator | DataStore retains profile, week, preferences, feedback and pantry across OS force-stop/cold launch. The exact kitchen-edit path removes an incompatible oven pin, persists the repaired week, then restores only the compatible pin and matching shopping after `MainActivity` relaunch. Profile restore after installed update also passed. No physical-device result is claimed. |
| Backend/API | Absent by design | The planner works locally/offline and has no mandatory remote LLM or paid API. Retailer reads are source-specific and bounded. |
| Signed distribution APK | Not implemented/verified as release | Release package build and ephemeral update smoke pass, but artifact is explicitly unsigned/non-installable. Production signature and user-installable release APK remain open. |

## Data path

`FoodPlanApp` loads the persisted `ProfileSnapshot` through `ProfileStore`/DataStore. `FoodPlanHomeScreen` supplies that profile, ingredient feedback, inventory, store offers and user price inputs to the deterministic domain planner. `RecipeConstructor` and `SevenDayPlanner` apply eligibility and ranking; `BudgetWeekRefiner` consumes only price inputs that pass store/freshness/unit checks. `ShoppingAggregation.fromDays` builds needs from the selected week and subtracts valid pantry amounts. Meal edits use `SavedWeekPlanner`/the recipe batch planner and regenerate the dependent shopping result. After a profile fingerprint changes, `SavedWeekPlanner.restore` filters unsafe saved pins and `SavedWeekPlanner.capture` writes the compatible week with the new fingerprint through the production save callback. The exact M5 host ADB scenario now changes the equipment through production UI, kills the app process, relaunches `MainActivity`, and checks the repaired selection and shopping from DataStore. Purchase and cooking actions update DataStore only after explicit user action.

## End-to-end evidence and release decision

Android UI screenshots [artifact #16652809049](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901/artifacts/16652809049); M5 force-stop evidence [artifact #16653620358](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901/artifacts/16653620358), ZIP SHA-256 `e8f42c1ac0486e33f1f98147c81980480f51cbd9068ea5fe5cabe83e55d7aea5`. M6 artifact [#16652654396](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564902/artifacts/16652654396), ZIP SHA-256 `ccc2989f77cffa0bcc4faf22cd233a6f3e33209163bde3a8037d6725be9aa68f`, is unsigned and non-installable.

The current checkout passes the exercised emulator journeys, but the functional MVP and distributable release remain OPEN. Remaining acceptance includes complete source-backed selected-store pack pricing, whole-dish nutrition/yield and adequacy, current SKU allergen/traces, per-recipe storage/capacity limitations, physical-device verification, and production-signed APK delivery.

**Next concrete work:** test a user-entered 900 g rice package through the production shopping UI, verify whole-package price and remainder display, confirm the purchased package amount enters pantry, ensure the covered rice need disappears, and prove the selected week stays unchanged. Keep mass recipe expansion paused.
The kitchen profile persists refrigerator/freezer availability and the planner caps batch spans at 1, 4 or 7 days accordingly. `RecipeStorageGuidance` accepts a 1–4 day per-recipe refrigerator limit and displays it; all current catalog recipes use the generic four-day value. Per-recipe freezing compatibility, cookware capacity, storage volume and reheating suitability remain open.
