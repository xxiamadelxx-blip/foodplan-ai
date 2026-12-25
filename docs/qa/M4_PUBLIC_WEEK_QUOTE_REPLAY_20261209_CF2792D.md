# M4 · fresh public SKU evidence and conversion boundaries

Date: 9 December 2026  
Exact app/test SHA: [cf2792ddc67702dc4126740405e2f3fb9afc0ee9](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/cf2792ddc67702dc4126740405e2f3fb9afc0ee9)  
Branch: m4/integrated-retail-20261022, draft PR #3.

## Fresh public source run

Manual workflow [#48261934587](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48261934587) completed successfully. It checked robots once and read 35 official Magnit product pages; 35/35 produced a verified public listed price. The probe summary says no product price was fabricated, the source was not blocked, and checkout price was not verified. Timestamp window: 2026-12-09 08:33–08:35 UTC.

Raw public evidence and production exports: [artifact #16263980562](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48261934587/artifacts/16263980562). This artifact contains product-page JSON with observation timestamps and source hashes, the 7-day Kotlin planner week, whole-week coverage, and the limited-budget audit.

## Production week and exact price coverage

Production planner output: 7 days, 21 meals, 31 distinct needs. Fresh public pages supplied 31 observed package prices, but only 28 needs have exact comparable pack quantities. Known whole-pack subtotal: 774,556 kopeks (7,745.56 ₽). The complete weekly cost remains null; budget fit remains UNKNOWN.

Missing purchase-unit conversions:

- Banana: public listing is weight-priced in unpeeled grams at 159.99 ₽/kg; recipe demand is edible grams. USDA SR28's 36% average peel/refuse model estimates 222g retail weight for 142g edible need and 35.52 ₽, but it is a population average, not a lot-specific yield.
- Egg: public listing is 10 C1 eggs at 99.99 ₽. The C1 model returns an advisory 2–2 packages for 717g recipe demand. GOST gives a shell-on C1 interval of 55–64.9g; a Timiryazev study reports sample mean shell shares of 11.4–11.5% in 56–65g groups. These are not measured yields for this carton; exact quote remains UNKNOWN.
- Oil: public listing is 900ml at 99.19 ₽. WFP refined sunflower oil specification (relative density 0.918–0.923 at 20°C) plus NIST water density models 1–1 bottle for 119g recipe demand. This does not measure this brand/SKU; exact quote remains UNKNOWN.

At the current implementation the conversion models are deliberately separate from verified packages and cost. They do not change exact quote completeness or budget result. The modeled 8,080.25 ₽ weekly value is advisory only.

## Budget counterexample

The 356 ₽ M3 partial basket audit selected 7 products at 33,751 kopeks and left 25 of 31 needs uncovered. `full_week_total_kopeks` is null; dietary adequacy, exact allergen labels, local stock and checkout prices are unverified. This is a partial basket, not a nutritionally complete or affordable seven-day plan.

A separate two-item rice/buckwheat pilot cost 23,997 kopeks (239.97 ₽) for 900g rice + 850g buckwheat demand; it is explicitly not a full-week basket.

## Source-scoped model and regression verification

Code commit [376c1adb](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/376c1adb064d33966dc538f27f54c130f05a2fe8) records these public references:

- USDA FoodData Central/SR28 and its FICRCD methodology guide for average banana peel/refuse share: https://www.ars.usda.gov/ARSUserFiles/80400530/pdf/ficrcd/FICRCD%20Methodology%20and%20User%20Guide.pdf and https://www.ars.usda.gov/ARSUserFiles/80400525/Data/SR/SR28/asc/FOOD_DES.txt
- Official Rosstandart registry and GOST 31654-2012 C1 gross-mass table: https://protect.gost.ru/gost/details/3c98cc15-bf95-4baf-8e88-448176e80e03 and https://base.garant.ru/70650974/
- Timiryazev study of egg morphometry: https://elib.timacad.ru/dl/full/17-2012-6.pdf/download/17-2012-6.pdf
- WFP refined fortified sunflower oil specification and NIST water-density reference: https://www.goalglobal.org/wp-content/uploads/2023/06/SUNFLOWER-OIL.pdf and https://nvlpubs.nist.gov/nistpubs/ir/2013/NIST.IR.7383e2013.pdf

Retail egg matching requires the exact C1 category and a ten-piece pack. C2 and uncategorized titles cannot reuse the C1 yield model. The focused regressions first failed on the red test commit, then passed after this check. Android CI [#48259217615](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48259217615) passed 513/513 JVM and 121/121 production UI tests.

## Whole-app verification and limits

- Android UI screenshot artifact: [#16262978773](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48259217615/artifacts/16262978773).
- M5 emulator OS force-stop/cold relaunch: 10/10 steps, evidence [#16263465817](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48259217615/artifacts/16263465817). No physical device was used.
- M6 [#48259217756](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48259217756) passed emulator installed update and profile restore. Unsigned, non-installable artifact [#16261653916](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48259217756/artifacts/16261653916) is QA evidence only; persistent production signing and distribution remain blocked.
- M2 remains OPEN for whole-dish yield/retention/adequacy and exact SKU allergen/traces.
- This workflow proves public listing observations only. It does not prove address-specific inventory, checkout totals, nutritional adequacy or purchase.

## Next concrete task

Continue M2/M4 only with evidence that applies to the product SKU and recipe unit. Keep banana/egg/oil purchase counts and complete weekly price UNKNOWN until that evidence exists; continue independent whole-dish nutrition/adequacy review.
