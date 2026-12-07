# M4 public week price check · exact SHA 86aa8a4 · 7 December 2026

## Run and source scope

- Code/test SHA: [`86aa8a46a5921cf874dbe95b0798fb5afe0e4785`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/86aa8a46a5921cf874dbe95b0798fb5afe0e4785).
- Manual live workflow: [#47870038369](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870038369), [artifact #16082686363](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870038369/artifacts/16082686363).
- The source workflow completed with status `COMPLETED_WITH_SOURCE_OBSERVATIONS`: **35 requested product pages, 35 price observations, 0 unknown product pages**, 1 robots request and 35 product-page requests. `no_product_price_fabricated=true`; no store address or checkout was used, so these observations do not establish local inventory or purchase price.
- The package preserves the complete workflow ZIP, 35 page-level JSON captures, production planner export, actual-week coverage report, M3 source summary, and both independently reproduced audit JSON files: [evidence/m4-live-86aa8a4](evidence/m4-live-86aa8a4/).

## Actual production week coverage

The current production planner exported 7 days, 21 meals and 31 ingredient needs. The independent `tools/m4_actual_week_coverage.py` audit reproduced the archived CI result byte-for-byte:

| Measure | Result |
|---|---:|
| Ingredients with exact price and package conversion | 28 / 31 |
| Observed package-price records | 31 |
| Known subtotal | 780,796 kopeks = **7,807.96 ₽** |
| Additional modeled conversions | 3 |
| Sourced-model partial amount | 814,345 kopeks = **8,143.45 ₽** |
| Verified full-week total | **UNKNOWN (`null`)** |
| Verified within-budget status | **UNKNOWN (`null`)** |

Banana, egg and oil do not have a compatible mass conversion in the actual week. The modeled amount adds sourced models to known lines and excludes unpriced needs; it is not a full-week or checkout total. Prices are indicative public listings, not checkout prices, local stock, label evidence or allergen clearance. The M4 status remains `PARTIAL_FULL_WEEK_PRICE_UNKNOWN`.

## M3 budget result from the same capture

At a 356 ₽ limit, the production partial-basket selection chose 7 of 31 needs, cost 34,951 kopeks (**349.51 ₽**) and left 24 needs uncovered. `full_week_total_kopeks=null`, `dietary_adequacy_verified=false`, `prices_are_checkout_verified=false`, and `allergen_labels_verified=false`. The result proves only that the selected partial basket fit the input budget; it does not establish an affordable complete or nutritionally adequate week. The two-item rice/buckwheat page check is also only a limited pilot, not the complete basket.

## Independent verification

- `tools/m4_actual_week_coverage.py` recomputed 28/31 exact units, 7,807.96 ₽ known subtotal and 8,143.45 ₽ modeled partial amount; its JSON exactly matches the CI artifact.
- `tools/m3_live_budget_pilot_audit.py` independently recomputed the 7 selected / 24 uncovered result, 349.51 ₽ spent, and null full-week total; its JSON exactly matches the CI artifact.
- CI's dedicated M4 live public-price gate and offline/negative tests both passed. The aggregate **M4 exact week-price acceptance remains OPEN** because three conversions and the full-week total are unresolved.
