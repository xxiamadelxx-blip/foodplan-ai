# M4 public weekly price check · 7 December 2026 · 7c39d2f

## Result

The manual public-price workflow [#47839366453](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47839366453) completed successfully on source/test SHA 7c39d2fc97e29058a5cb46b380c29aa54b98de52. Its retained evidence is [artifact #16067513666](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47839366453/artifacts/16067513666), copied to [evidence/m4-live-7c39d2f](evidence/m4-live-7c39d2f/).

The batch reader requested 35 official Magnit public product pages. All 35 returned independently verified public price observations; there were zero unknown product prices and no blocked source. Access control made one robots.txt request and then 35 product requests. No delivery address or checkout was used, and local stock was not verified.

## Actual seven-day basket

The independent coverage audit ran against the production Kotlin planner's actual week: 7 days, 21 meals, and 31 ingredient needs. It found:

- 31 of 31 public pack prices observed.
- Exact package unit and quantity available for 28 of 31 ingredients.
- Banana, egg, and oil remain in purchase-unit conversion UNKNOWN because the public package basis does not establish the exact edible grams for the required recipe mass.
- Exact priced lines total 7,807.96 RUB. This is a known subtotal only, not the full weekly amount.
- Published-source models for banana, egg, and oil produce a modeled cost of 8,143.45 RUB across observed prices. The model is not a verified purchase count, checkout amount, or full-week total.
- The known subtotal already exceeds the workflow's 356 RUB scenario. The full-week total and full-week-within-budget fields remain null; coverage status is PARTIAL_FULL_WEEK_PRICE_UNKNOWN.

The exact public pages show eggs at 99.99 RUB per 10 pieces, sunflower oil at 99.99 RUB per 900 ml, and bananas at 159.99 RUB per 1 kg unpeeled. These observations establish listed pack prices and units, not egg edible mass, oil-brand density, banana lot yield, or exact pack counts for recipe grams.

## Scoped budget pilots

The independently priced rice-and-buckwheat cross-check passed for those two ingredients only: rice required 900 g, purchased as two 800 g packs at 54.99 RUB each; buckwheat required 850 g, purchased as one 900 g pack at 129.99 RUB. The two-item total is 239.97 RUB. It does not represent the full week.

The production planner's 356 RUB partial-basket pilot selected 7 products for 349.51 RUB and left 24 of the 31 ingredient needs uncovered. The audit status is PASS_PARTIAL_PRICE_BUDGET_AUDIT. It explicitly records that the basket is not nutritionally complete, not checkout-verified, and not allergen-label-verified. This limited result documents the budget shortfall; it does not claim that 356 RUB can cover a complete week.

## Reproducible evidence

The retained artifact folder contains each public product observation, the 35-page probe summary, actual-week coverage JSON, production M3 offers and audit, and the two-item pilot result. In particular, probe-summary.json records 35 verified prices, zero unknown prices, one robots request, 36 total GETs, no blocked reason, no checkout verification, and complete_week_price_approved=false.
