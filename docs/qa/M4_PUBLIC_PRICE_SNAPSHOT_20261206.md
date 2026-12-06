# M4 public retailer snapshot · 6 December 2026

## Evidence collected

The exact PR workflow [#47665914158](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665914158) started automatically because the PR's cumulative changes matched the M4 path filter. It was cancelled during its public-page scan after **12** official product pages had been captured. Its partial evidence artifact is [#15994621960](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665914158/artifacts/15994621960); that workflow did not finish or approve a week price.

To avoid repeating those reads, the remaining **23 distinct product IDs** were read once using `m4_chain_price_batch.collect` with one robots request and a two-second delay between product pages. The follow-up recorded **23/23 verified public prices, 0 unknown**, no checkout verification, and `complete_week_price_approved=false`. The combined evidence has 35 unique official Magnit product records and is preserved in [the snapshot bundle](evidence/m4-public-chain-20261206/collection-summary.json). Each record includes the visible product title, canonical page URL, observed package basis, visible price, timestamp and SHA-256 of the decoded page bytes parsed by the probe. The page response bodies themselves are not archived.

## Actual-week coverage

The week input comes from the production planner export [#15992946353](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47661836230/artifacts/15992946353), which contains 7 days, 21 meals and 31 shopping ingredients. `actual-week-shopping.json` is a normalized projection of the artifact's production CSV `ingredient_id`, `required_grams` and `pantry_used_grams`; its day/meal/ingredient counts were checked against the accompanying independent evidence JSON. This is not presented as the M4 test's direct JSON artifact.

The unchanged production week and the 35 source observations were checked by `tools/m4_actual_week_coverage.py`:

- **28/31** ingredients have observed public prices and a grams-based package count.
- Banana, egg and oil have observed package prices, but the recipe's edible grams do not prove a purchase count for unpeeled fruit, count-based eggs or volume-based oil.
- A separately labeled, source-backed **modeled whole-week cost** is **8,138.45 ₽** for this snapshot: the 7,802.96 ₽ exact-pack subtotal plus published scenario estimates for banana, egg and oil. The single displayed value is still an estimate, not a complete quote.
- The known subtotal is **7,802.96 ₽**, already above the fixture budget of **356 ₽**. The report leaves full-week total and within-budget false/true unknown rather than extrapolating.
- The fixture's exact total and exact budget status remain UNKNOWN even though the indicative model exceeds the fixture budget. No current price is claimed as checkout price, local stock, or allergen-label clearance. The modeled estimate does not close the whole-week gate.

The per-item evidence and reproducible checker inputs/output are in [the snapshot bundle](evidence/m4-public-chain-20261206/). These public observations are time-limited and should not be reused after the checker’s seven-day freshness window without a new permitted read.

## Workflow correction

The M4 workflow keeps parser, robots-policy, negative basket and coverage tests on PRs, while gating product-page reads and live-price acceptance behind explicit `workflow_dispatch`. On exact source/test SHA `b78b2640735144bfc5efcea52161b9421ee5c20f`, PR run [#47671537139](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47671537139) passed these guarded offline checks and production-week generation; its public product-page, live-basket and live-acceptance steps were skipped. Artifact [#15996669994](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47671537139/artifacts/15996669994) records the workflow output. This did not refresh the saved public-price snapshot or change its 28/31 exact package coverage and UNKNOWN total.

On exact source/test SHA `e9702ea0f016aca4159cf543125d0d6fa9ef9599`, M4 run [#47702378147](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47702378147) passed offline checks and generated the production week; PR guards again skipped live page reads, live basket comparison and public acceptance. The saved snapshot was re-evaluated offline to add the 8,138.45 ₽ modeled range; exact coverage remains 28/31 and the exact total remains UNKNOWN.
