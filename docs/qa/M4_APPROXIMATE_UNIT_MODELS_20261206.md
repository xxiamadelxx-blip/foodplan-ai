# M4 · Source-backed purchase estimates for non-gram units · 2026-12-06

## Result

Added clearly labelled **approximate estimates** for banana edible yield, C1 egg count and refined sunflower-oil volume. These models are separate from the exact retailer quote: they leave `packages`, `estimated_cost_kopeks`, the exact priced-ingredient count and the full-week total unchanged. The full M4 price gate remains **PARTIAL / UNKNOWN** because population models do not establish the yield of a specific lot. The salmon sentence in the original checkpoint below describes the earlier failed page read; the later live source observation is recorded at the end of this report.

The production week fixture at source SHA `b48ae613f2f625702a52fa61aecabef58c86a946` needs 142g peeled banana, 717g edible egg and 119g oil. Its previous independently read M4 artifact [#15964136807](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024614/artifacts/15964136807) observed prices of 159.99 ₽ per kilogram of bananas, 99.99 ₽ per 10-egg C1 carton and 99.99 ₽ per 900ml bottle. These were dated public-price observations, not checkout prices.

## Source facts and captured-file hashes

| Model input | Source fact | Source |
| --- | --- | --- |
| Banana yield | USDA SR28 food description 09040 (`Bananas, raw`) lists 36% skin/refuse, leaving a 64% standardized edible fraction. | [USDA SR28 FOOD_DES.txt](https://www.ars.usda.gov/ARSUserFiles/80400525/Data/SR/SR28/asc/FOOD_DES.txt), downloaded 2026-12-06, SHA-256 `bb2047218cdad1d830da69e760386409fde3b7afabceae604c5479f280d4fa2e` |
| C1 egg mass | Russian C1 eggs weigh 55–64.9g with shell under [GOST 31654-2012](https://protect.gost.ru/gost/details/3c98cc15-bf95-4baf-8e88-448176e80e03); the [regional standardization centre's guidance](https://www.yakcsm.ru/info/news/vybiraem-kurinye-yaytsa-k-paskhe/?special_version=Y) states the same range. | Standard register and state standardization centre |
| C1 egg shell share | A Russian university study measured class-average shell shares of 11.5% for 51–55g, 11.4% for 56–60g and 11.5% for 61–65g eggs. Its tested C1-overlapping groups bound the model scenarios, but not every egg in a carton. | [Sthele & Filatov, Izvestiya of Timiryazev Agricultural Academy, issue 6 (2012)](https://elib.timacad.ru/dl/full/17-2012-6.pdf/download/17-2012-6.pdf), downloaded 2026-12-06, SHA-256 `0fa5ef27c1d9e41bfbabd3267913599a94cb1fa79509612c8e7a5199c114d468` |
| Refined sunflower oil | GOAL's refined edible sunflower-oil technical specification gives relative density 0.918–0.923 at 20°C against water at 20°C. NIST's water table gives 0.99820426g/ml for air-saturated water at 20°C. | [GOAL/WFP oil specification](https://www.goalglobal.org/wp-content/uploads/2023/06/SUNFLOWER-OIL.pdf), downloaded 2026-12-06, SHA-256 `b326d33c99777276540b5ffc9ddffc7c8bfff3213fe14f0a8c6df7085225b753`; [NISTIR 7383](https://nvlpubs.nist.gov/nistpubs/ir/2013/NIST.IR.7383e2013.pdf), downloaded 2026-12-06, SHA-256 `df13741f88fb6e744daa8b1d0584b45b0559ff928a1c8b77f4b2a6f98a39afd0` |

## Model arithmetic

- **Banana:** `ceil(142g / 0.64) = 222g` approximate unpeeled weight. At the archived 159.99 ₽/kg observation, proportional cost rounds upward to **35.52 ₽**. The retailer lists this as weight-priced produce, not a fixed one-kilogram bag. The result is a USDA population-average estimate, not a measured fruit yield.
- **Eggs:** model edible content per egg as `55g × (1 − 0.115) = 48.675g` through `64.9g × (1 − 0.114) = 57.5014g`. A 10-egg carton is therefore a **model scenario** of 486.750–575.014g edible contents. For 717g, both ends yield 2 cartons (modelled cost **199.98 ₽**). A 1,000g requirement deliberately yields a 2–3 carton range, so the model does not choose the optimistic count. Shell fractions are class averages, not lot limits.
- **Oil:** `900ml × (0.918–0.923) × 0.99820426g/ml` gives approximately **824.72–829.21g** per bottle. A 119g need is one bottle across this range (modelled cost **99.99 ₽**). The retailer does not identify a single brand on this page, so its actual density remains unmeasured.

With the previous public-price artifact, the exact covered subset was **5,702.97 ₽**. Adding the three model-only lines gave a **modelled partial subtotal of 6,038.46 ₽**, excluding then-unpriced salmon. That historical model subtotal was not a whole-week total and was not used to mark the exact basket complete or within budget.

## Implementation and limits

- `ApproximatePurchaseConversions` in the Kotlin domain layer returns an explicit model record with its model ID, source URLs, caveat and cost/count range. It does not fill the verified `packages` or `estimatedCostKopeks` fields.
- The production shopping list and Magnit price view show a separate “ориентир по модели” and explain that the particular item/lot has not been measured. Exact totals, affordability and quote coverage remain fail-closed.
- `m4_actual_week_coverage.py` adds the same advisory models to the QA artifact as `modeled_conversion`; `modeled_partial_cost_range_kopeks` excludes unpriced items and is explicitly not a full-week amount.
- No conversion is inferred for chickpeas in brine. Drained mass remains unknown.
- At the time of this original probe, neither the official Magnit 400g page nor the separately discovered 700g page exposed a price in the required visible-price block. That earlier run returned `VISIBLE_CURRENT_PRICE_NOT_FOUND`; the later observation below supersedes this salmon-price status.

The local M4 coverage tests for the model implementation were **12/12 PASS** at the time. The later exact-SHA CI result is recorded below. Neither result constitutes full M4 acceptance.

## Later live-source checkpoint · 2026-12-06 · exact SHA `879c4e9`

[M4 run #47603987538](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47603987538) passed its technical public-price gate and archived [artifact #15968074084](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47603987538/artifacts/15968074084), digest `sha256:8f12d6b8be4fc6af5b15f4f6dfc74b9ad3eae6fcd8660b6c00451299c335796f`.

- The live batch read **35/35 public product prices** from 35 product-page requests, plus one robots.txt request. This verifies only public displayed prices, not checkout, inventory or labels.
- The production week contains 31 required ingredients. Exact package and cost coverage is **28/31**, known subtotal **780,296 kopeks (7,802.96 ₽)**; the total remains UNKNOWN because banana, egg and oil purchase-unit conversions remain unresolved.
- The Magnit product page identifies “Филе лосося с кожей 700г”, pack mass **700g**, visible price **209,999 kopeks (2,099.99 ₽)**, checked at `2026-12-06T03:36:24Z`. The product page SHA-256 recorded by the live probe is `89b57e9625286bf8140c72afe39cdc6470090e8bea0d48691c6c60f0430bb019`. The public observation does not establish checkout price, stock or allergen status.
- The approximate banana/egg/oil models stay advisory. They do not fill exact `packages` or `estimated_cost_kopeks`, and do not close the full-week price gate.
