# M4 current public week price check · 7 December 2026

## Exact run and source scope

- Repository: `xxiamadelxx-blip/foodplan-ai`.
- Workflow head SHA: [`0a95a859a609d92ec6f91e94e36f6372e909f0d9`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/0a95a859a609d92ec6f91e94e36f6372e909f0d9), a documentation-only commit after tested code SHA `fc8c549b672f5eb21c9e033836ca0ceabdfc113f`.
- Manually dispatched public read-only workflow: [#47919253312](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47919253312), completed successfully. All source/parser, access-safety, export, M3 audit and acceptance steps succeeded.
- Public-page and M3 evidence artifact: [#16104537227](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47919253312/artifacts/16104537227). The runner reports 45 files and GitHub's uploaded ZIP SHA-256 `f04fa738c187eaf12512bf02bfe37d6275faa912cad86a101939a28a6ffc8e6c`. Artifact retrieval from this Cloud workspace returned HTTP 403, so no local copy or independent ZIP digest comparison is claimed; the workflow logs and GitHub-hosted artifact remain available.
- The guarded batch read returned `COMPLETED_WITH_SOURCE_OBSERVATIONS`: **35/35 requested official Magnit product pages produced verified public prices**, from 36 calls including one robots request. No price was fabricated. These are public listing prices; there was no address, checkout, stock confirmation or package-label clearance.

## Production week price coverage

The workflow regenerated the actual 7-day production planner week and ran the independent coverage audit against the fresh captured pages:

| Measure | Result |
|---|---:|
| Planned week | 7 days / 21 meals / 31 ingredient needs |
| Exact price and purchase-unit conversion | **28 / 31** |
| Known priced subtotal | **780,796 kopeks = 7,807.96 ₽** |
| Sourced-model partial amount | **814,345 kopeks = 8,143.45 ₽** |
| Verified full-week total | **UNKNOWN (`null`)** |
| Verified full-week budget fit | **UNKNOWN (`null`)** |
| Coverage status | `PARTIAL_FULL_WEEK_PRICE_UNKNOWN` |

Banana, egg and oil still lack an exact conversion from the recipe's required quantity to the current offer's purchase units. The sourced-model amount is a partial estimate, not a full-week total. The known subtotal alone exceeds the 356 ₽ scenario budget; a full priced week therefore cannot fit that limit on the captured prices. Do not infer a full-week total by treating missing items as free.

The workflow separately verified the current public unit quotes for 10 eggs at 9,999 kopeks and 900 ml oil at 9,999 kopeks. It correctly left the required weekly package counts UNKNOWN because edible egg grams and oil millilitres cannot be derived from those pages. The price-only rice/buckwheat mini-basket passed at **23,997 kopeks (239.97 ₽)**; it is a two-product pilot, not a full basket.

## M3 partial basket against these prices

The production limited-budget planner and independent Python audit used the same fresh source snapshot and the same 31 actual weekly needs at a **356 ₽** cap:

- Selected **7** products for **34,951 kopeks (349.51 ₽)**.
- Left **24** weekly needs uncovered.
- Independent status: `PASS_PARTIAL_PRICE_BUDGET_AUDIT`.
- `full_week_total_kopeks=null`; dietary adequacy, checkout prices and allergen labels are not verified.

This result demonstrates only a priced partial basket within the entered cap. It does not claim a complete or nutritionally adequate week. The older four-budget stress grid remains documented in [M3 limited-budget pilot](M3_LIMITED_BUDGET_LIVE_PILOT_20261207.md); it used its own earlier, explicitly dated snapshot.

## Status and next action

- **M4 remains OPEN:** 35/35 current public prices were observed, while exact week package conversions remain 28/31 and the full total remains UNKNOWN.
- **M3 remains OPEN:** the partial basket is explicit; affordable complete-week coverage and dietary adequacy remain unproven.
- The remaining unit questions are source-limited. Do not convert banana by assuming a fixed edible fraction for the specific fruit, egg cartons by assuming a fixed edible egg mass, or oil volume into grams without evidence applicable to the exact product.
- Continue another M0–M6 task only where it can add applicable evidence or improve a verified user flow. Keep unknown units and totals visible.
