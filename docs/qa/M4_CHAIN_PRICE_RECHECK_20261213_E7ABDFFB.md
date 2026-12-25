# M4 public chain price recheck · 13 December 2026

## Run and source scope

Manual M4 run [#49147557408](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49147557408) completed successfully against branch `m4/integrated-retail-20261022`, documentation-only SHA `e7abdffb79d6fb4fb9d011f69620b3ef0e096ee2`. The app/planner code was unchanged from `10c90e57596f6806b275ef9220a70a199f1c240f`. The run read **35/35 official Magnit product pages** without a user address. The exact captured JSON and independent audit outputs are in artifact [#16690396607](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49147557408/artifacts/16690396607), ZIP SHA-256 `f14925995593d70969b5595c4124d9ab7fe2e45eeca9ca01117e5d7c69ba0fb6`.

## Production week and purchase-price result

The production Kotlin planner generated **7 days, 21 meals and 31 ingredient needs**. Official page prices were observed for the 31 needs, but exact recipe-mass to purchase-pack conversions exist for **28/31**. Those comparable rows total **7,847.58 ₽**. This known subtotal already exceeds the 356 ₽ test budget.

The remaining three rows have published, source-backed scenario calculations, kept separate from exact basket coverage:

| Product | Weekly recipe need | Observed public offer | Scenario estimate | Limitation |
|---|---:|---|---|---|
| Banana | 142 g edible | 1 kg, 159.99 ₽ | About 222 g unpeeled, approximately 35.52 ₽ at the observed weight price | USDA's 36% refuse share is a population average, not this fruit or lot. |
| C1 eggs | 717 g edible | 10 pieces, 99.99 ₽ | 2 cartons, approximately 199.98 ₽ | GOST mass range and Russian sample shell averages do not measure eggs in this carton. |
| Sunflower oil | 119 g | 900 ml, 109.99 ₽ | 1 bottle, approximately 109.99 ₽ | Published density range is not a measurement of this brand or bottle. |

Adding these scenarios produces a **modeled 8,193.07 ₽ estimate**, not a confirmed package count, checkout total or budget decision. Exact weekly cost and `within_budget` remain `UNKNOWN`. The banana basis cites USDA SR28; the C1 range cites GOST and Russian egg-morphology research; the oil range cites a published refined-oil specification and NIST water density. Per-offer source URLs and content hashes are preserved in the artifact.

The separate 356 ₽ production partial-basket audit selected **7 of 31 needs** for **344.93 ₽** and left **25 needs uncovered**; dietary adequacy is false/unknown. A public price is not checkout price, local stock, package-label safety or proof of a complete diet. Independent price-only checks passed for the observed rice (53.99 ₽) and buckwheat (129.99 ₽) offers.

## Acceptance status

- Public source read and parser audit: **PASS** for this run.
- Production week export and independent arithmetic: **PASS** for this run.
- Exact full-week purchase conversion: **PARTIAL, 28/31**.
- Modeled range: **ADVISORY ONLY**, 8,193.07 ₽.
- Full-week cost and 356 ₽ affordability: **UNKNOWN / NOT MET**.
- Store stock, checkout, physical food labels and allergy clearance: **NOT VERIFIED**.

This evidence does not close M2, M3, M4 or MVP acceptance.
