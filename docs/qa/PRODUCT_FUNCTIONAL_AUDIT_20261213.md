# FoodPlan AI · functional audit · 13 December 2026

## Parser update · 15 Dec 2026 · verified code/test SHA 58f100a9

VkusVill public search robots evaluation now checks the specific encoded query URL, applies wildcard and longest-rule precedence (Allow wins equal specificity), and enforces a minimum two-second delay. Android CI [#49643057630](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057630) passed **138/138 instrumentation tests** and **31/31 emulator force-stop/cold-relaunch steps**. M4 PR gate [#49643057261](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057261) passed the offline parser/planner checks; live reads are skipped on PR. Latest direct source observation: VkusVill `robots.txt` allows `/search/?q=*`, while `/goods/` with hyphenated product slugs is disallowed and the exact product page returned HTTP 401. Thus VkusVill remains name-only candidate discovery and supplies no confirmed basket price or package size. The Magnit on-device parser and its latest separate observed price coverage remain as documented below. See [M4 VkusVill robots gate](M4_VKUSVILL_ROBOTS_GATE_20261215.md).

## Previous exact-snapshot supplement · 15 Dec 2026 · SHA 4f281285

Latest code/test SHA [`4f2812852b79fbb21d703bcafb5dd90d5312619f`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/4f2812852b79fbb21d703bcafb5dd90d5312619f). Android CI [#49511493700](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493700) passed static/JVM, debug APK, **136/136 Android UI tests**, and **31/31 M5 emulator OS force-stop/cold-relaunch steps**. Screenshot artifact [#16866927308](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493700/artifacts/16866927308), ZIP SHA-256 `7c199a38248eb9bf2ede9a1f35db22dba576b1f66163fa5e1e28618d1550d886`; M5 evidence [#16866622670](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493700/artifacts/16866622670), ZIP SHA-256 `3df95b7a15ee18ad62f61f3e6df58347cecc7bd59bc9db136feb9fb92b97d725`. Emulator only.

M2 documentary method gate is **150/150 PASS**, raw K/P/F/C is **150/150 PASS**, and the cooked-component audit recalculated **9 records**. M2 remains OPEN for whole-dish yield/cooked nutrition, exact current package allergens/traces and nutritional adequacy. The yield-factor metric 0/150 means complete whole-dish yield coverage, not documentary recipe-review progress and not a requirement to physically cook all 150.

The planner audit exports 7 days / 21 meals / 31 ingredient needs, aggregation only; price status is UNKNOWN. M3 audit fields now explicitly state `NOT_EVALUATED_BY_THIS_AUDIT` for M2 documentary/raw-macro gates and separately expose whole-dish yield coverage. M4 PR gate [#49511493664](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493664) passed the schema regression and offline price/budget tests; public reads were skipped by PR guard. Latest separate live observation [#49147557408](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49147557408): 35/35 official Magnit pages, 28/31 exact mass-pack coverage, ₽7,847.58 known subtotal; full week total UNKNOWN.

M6 [#49511493811](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493811) passed unsigned release packaging and emulator installed-update/profile restore. APK SHA-256 `f9b7b706c48c40ae0bd4c1cf3243c75e145a663abce08ca83cf163e753589d53`, `com.foodplan.ai`, versionCode 9. Artifact [#16864748940](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493811/artifacts/16864748940), ZIP SHA-256 `cb2f5dafac944bb0b54d0aa577c8c62c83e3b43978abba1e8ceee5f8d2619c34`, is explicitly unsigned/non-installable. Physical device and production signing remain unverified.

## Previous exact-snapshot supplement · 13 Dec 2026 · SHA 9c1904ee

Latest code/test SHA [`9c1904eea8a2d46a9eb2fc527105aa531e0b84ff`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/9c1904eea8a2d46a9eb2fc527105aa531e0b84ff). Android CI [#49152078967](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078967) passed static/JVM, debug APK, **136/136 Android UI tests**, and **31/31 M5 emulator OS force-stop/cold-relaunch steps**. The production-screen nutrition label is visible on the compact emulator and the breakfast card remains available. Screenshots [#16693017907](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078967/artifacts/16693017907), ZIP SHA-256 `b2bf86349a8324bfec125612eba16183b1fef4eec6d877ceb34c641372084c6d`; M5 evidence [#16693475420](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078967/artifacts/16693475420), ZIP SHA-256 `305ed81f2ab8ab7e7366e660ea3d9cdd126f21e32a097d4137a27ec62ec77124`. Emulator only.

M2 documentary method gate is **150/150 PASS**, raw K/P/F/C is **150/150 PASS**, and the cooked-component audit checked 9 records. M2 remains OPEN for whole-dish yield/cooked nutrition, exact current package allergens/traces and nutritional adequacy. The yield-factor metric 0/150 means complete whole-dish yield coverage; it is not documentary recipe-review progress and does not require physically cooking all 150.

The planner audit exports 7 days / 21 meals / 31 ingredient needs, aggregation only. M4 PR gate [#49152078956](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078956) passed offline checks; public reads skipped by PR guard. Separate live observation [#49147557408](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49147557408): 35/35 official Magnit pages, 28/31 exact mass-pack coverage, 7,847.58 ₽ known subtotal; full week total UNKNOWN. M6 [#49152078985](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078985) passed emulator update 8→9/profile restore with ephemeral signer; artifact [#16692681444](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078985/artifacts/16692681444) is unsigned and non-installable. Physical device and production signing remain unverified.

## Previous exact-snapshot supplement · 13 Dec 2026 · SHA 10c90e57

Latest verified code/test SHA [10c90e57596f6806b275ef9220a70a199f1c240f](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/10c90e57596f6806b275ef9220a70a199f1c240f). Exact Android CI [#49143951736](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736) passed static/JVM and debug APK, **136/136 Android UI tests**, and **31/31 M5 emulator force-stop/cold-relaunch steps**. M5 evidence [#16690121282](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736/artifacts/16690121282), ZIP SHA-256 `f380e032b8dc8b9a5891ac4bdfe16238c32b0ee2ba5f269531190efa74c4d918`; app UI screenshots [#16689623551](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736/artifacts/16689623551), ZIP SHA-256 `3683a6476e31df04a0e529ddf0e459c9d84b22f9ff8ad9155d7034c0867737a8`; debug APK [#16688658269](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736/artifacts/16688658269). These are emulator results, not physical-device evidence.

Exact current source/card evidence and its limits are in [M2 current retailer-card recheck](M2_CURRENT_RETAIL_CARD_RECHECK_20261213_A08ADB99.md). Current public pages list multiple suppliers and do not identify the supplier physically selected; exact package labels/traces remain unknown. Direct page reads returned HTTPError from the Cloud and GitHub Actions environments, so transformed Exa text is retained as page evidence, not as package-photo evidence.

The current Magnit card check [M2_MAGNIT_CARD_LABEL_RECHECK_20261213_CA0D09B1.md](M2_MAGNIT_CARD_LABEL_RECHECK_20261213_CA0D09B1.md) found an explicitly multi-manufacturer rice card, incomplete oats card data, and a Mistral buckwheat composition line without trace disclosures. These official page facts still do not identify the physical package label or lot, so the exact-package gate remains UNKNOWN.

The Mistral brand page and trade-catalog pack record expose a 900 g barcode, but the Magnit card omits EAN and shows different energy (351 vs 335 kcal/100 g). Do not merge the records or update recipe nutrition until package identity and labeling are matched.

M4 PR gate [#49143951651](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951651) passed offline validation; public reads were skipped by the PR guard. The latest full manual M4 observation remains run #49100302403 on preceding code SHA `72eff237`: 35/35 visible Magnit prices, 28/31 exact mass-pack conversions, 7,847.58 ₽ known subtotal, and UNKNOWN full weekly total. The 8,193.07 ₽ modeled estimate remains advisory. At 356 ₽, 7 product lines use 344.93 ₽ and leave 25 needs uncovered.

M2 documentary method and raw-input K/P/F/C gates both cover 150/150 authored recipes; 9 cooked-component calculations were independently checked. Separately, the yield-factor audit has 28 component factors across 21/150 recipes and 0/150 complete whole-dish yield sets. That is a quantitative yield-coverage measure, not a count of documentary recipe reviews or a requirement to physically cook 150 recipes. Whole-dish yield/cooked nutrition, nutritional adequacy, and exact-SKU allergen labels/traces remain OPEN. M6 [#49143951637](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951637) passed emulator update/profile restore; artifact [#16689003251](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951637/artifacts/16689003251) is explicitly unsigned/non-installable, ZIP SHA-256 `6dc4ffe0c48f98824ad014ac3c63a519c36010dea61e5467e9280711ae17bd14`. Production signing and physical-device update remain unverified.

Local checks on the previous fully verified `a08adb99`: Python 250/250, M0 audit, no-runtime-AI audit, supplier-snapshot hash/claim verifier and `git diff --check` all PASS. TDD RED on test-only commit `ca0d09b1` found exactly one UI failure: the manual chickpea quote showed `3 уп. по 240 г` without identifying cans and drained mass; 134/135 UI tests and 31/31 M5 cold-relaunch steps passed. The fix on `10c90e57596f6806b275ef9220a70a199f1c240f` now shows the count of cans, drained grams, price and drained-chickpea remainder; the supported count forms have unit tests. Exact-SHA CI [#49143951736](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736) passed **136/136 UI tests** and **31/31 M5**. The production scenario confirms the saved user quote and visible purchase text; it does not convert other product units or establish retail label safety.

## Previous audited snapshot · 2f3a3e7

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
| Home inventory | Integrated; key UI flows covered | Profile E enters three actual planner ingredients through Settings UI; DataStore quantities are checked, the selected menu remains unchanged, and covered purchases disappear. Confirmed purchase and cooking update stock only after user confirmation. Exact current-snapshot expiry E2E proves expired lots stay visible but unusable, and correcting the date changes shopping without replacing the week. Whole-package rice purchase/surplus is also covered. Physical-device pantry persistence remains unverified. |
| Recipe catalog | Structured, source-reviewed; overall verification partial | The documentary-method gate covers 150/150 authored recipes; raw-input K/P/F/C is recalculated for 150/150; 9 cooked-component calculations were independently checked. Whole-dish yield/retention, full nutrient adequacy and package-label allergen/traces are not established. Recipe expansion remains paused. |
| Personalization engine | Integrated, deterministic, partial | Strict safety/diet/equipment/time gates precede soft ranking. Portions, household size, pantry, budget and feedback influence planning. Macro and preference outputs are not a clinical or nutritionally adequate plan certification. |
| Seven-day menu | Integrated; production UI covered | Production planner exports seven days and 21 meals. UI supports day changes, portions, batch cooking and explanations. The exported recipe values do not prove whole-week dietary adequacy. |
| Shopping list | Integrated, price coverage partial | Aggregates from the approved week and usable pantry. Expired lots do not reduce needs; production UI shows the expired amount beside a required purchase, and the M5 force-stop/new-process E2E confirms the warning and purchase survive while the saved week remains pinned. A separate whole-package UI flow covers 900 g quote, expected remainder, confirmed purchase and pantry transfer. Retail observations are pack-scoped; 28/31 week needs have exact conversions, so no complete total is shown. |
| Meal replacement and plan edits | Integrated; emulator UI covered | Replacement, day regeneration, portions, pins and budget changes recompute dependent plan/shopping values while retaining compatible saved meals. Price certainty remains constrained by source coverage. |
| Feedback and adaptation | Integrated, partial | Distinct feedback reasons persist and influence later ranking softly; explicit settings and hard safety rules take precedence. Not every adaptation path has a separate exact-SHA UI counterfactual. |
| User data persistence | Integrated; kitchen-edit OS cold relaunch and installed update passed on emulator | DataStore retains profile, week, preferences, feedback and pantry across OS force-stop/cold launch. The exact kitchen-edit path removes an incompatible oven pin, persists the repaired week, then restores only the compatible pin and matching shopping after `MainActivity` relaunch. Profile restore after installed update also passed. No physical-device result is claimed. |
| Backend/API | Absent by design | The planner works locally/offline and has no mandatory remote LLM or paid API. Retailer reads are source-specific and bounded. |
| Signed distribution APK | Not implemented/verified as release | Release package build and ephemeral update smoke pass, but artifact is explicitly unsigned/non-installable. Production signature and user-installable release APK remain open. |

## Data path

`FoodPlanApp` loads the persisted `ProfileSnapshot` through `ProfileStore`/DataStore. `FoodPlanHomeScreen` supplies that profile, ingredient feedback, inventory, store offers and user price inputs to the deterministic domain planner. `RecipeConstructor` and `SevenDayPlanner` apply eligibility and ranking; `BudgetWeekRefiner` consumes only price inputs that pass store/freshness/unit checks. `ShoppingAggregation.fromDays` builds needs from the selected week and subtracts valid pantry amounts. Meal edits use `SavedWeekPlanner`/the recipe batch planner and regenerate the dependent shopping result. After a profile fingerprint changes, `SavedWeekPlanner.restore` filters unsafe saved pins and `SavedWeekPlanner.capture` writes the compatible week with the new fingerprint through the production save callback. The exact M5 host ADB scenario now changes the equipment through production UI, kills the app process, relaunches `MainActivity`, and checks the repaired selection and shopping from DataStore. Purchase and cooking actions update DataStore only after explicit user action.

## End-to-end evidence and release decision

Android UI screenshots [artifact #16652809049](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901/artifacts/16652809049); M5 force-stop evidence [artifact #16653620358](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901/artifacts/16653620358), ZIP SHA-256 `e8f42c1ac0486e33f1f98147c81980480f51cbd9068ea5fe5cabe83e55d7aea5`. M6 artifact [#16652654396](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564902/artifacts/16652654396), ZIP SHA-256 `ccc2989f77cffa0bcc4faf22cd233a6f3e33209163bde3a8037d6725be9aa68f`, is unsigned and non-installable.

The previous snapshot passed the exercised emulator journeys, but the functional MVP and distributable release remain OPEN. Remaining acceptance includes complete source-backed selected-store pack pricing, whole-dish nutrition/yield and adequacy, current SKU allergen/traces, per-recipe storage/capacity limitations, physical-device verification, and production-signed APK delivery.

**Next concrete work:** extend M5 so the host ADB harness triggers OS force-stop after a new user's first week has been generated and auto-saved, then verifies the same seven-day plan and shopping result after cold relaunch. Keep recipe expansion paused.
The kitchen profile persists refrigerator/freezer availability and the planner caps batch spans at 1, 4 or 7 days accordingly. `RecipeStorageGuidance` accepts a 1–4 day per-recipe refrigerator limit and displays it; all current catalog recipes use the generic four-day value. Per-recipe freezing compatibility, cookware capacity, storage volume and reheating suitability remain open.
