# M4 public week price check · 13 December 2026

## Exact source and checkout

- Repository: `xxiamadelxx-blip/foodplan-ai`
- Branch: `m4/integrated-retail-20261022`, draft PR #3
- Exact planner/test SHA: [2f3a3e7be85cb8f195f15125bccf84cad23013d5](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/2f3a3e7be85cb8f195f15125bccf84cad23013d5)
- Manual public-price workflow: [#49058724328](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058724328)
- Raw evidence: [artifact #16653130837](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058724328/artifacts/16653130837), ZIP SHA-256 `dce87677b04a42df4d405760d29a82fce18c162bcb5c7cd8af5d5d8ae45193ab`

## Observed production week

The production Kotlin planner exported one anonymized adult week: 7 days,
21 meals and 31 ingredient needs. The workflow read 35 of 35 official Magnit
product pages and recorded fresh, source-hashed public listing prices. These
are listing observations, not checkout prices, local stock, or confirmation
that a specific store has the product.

Exact gram-package counts and prices cover 28 of 31 planned ingredients. The
known whole-package subtotal is **784,758 kopeks (7,847.58 ₽)**. Banana, egg
and oil have visible package prices but no verified conversion from the
planner's recipe grams to the retailer's unit (unpeeled grams, 10-piece carton,
900 ml). Their exact package counts and costs remain null, so the complete
week price and budget result remain **UNKNOWN**.

The workflow separately calculates a population-level modeled partial cost of
**819,307 kopeks (8,193.07 ₽)**. This is advisory only: it uses average banana
edible yield, C1 egg class averages, and a sunflower-oil density range. It is
not an exact basket price, a guaranteed purchase quantity, or a claim that the
plan fits a budget.

## Budget-limited public basket

The production M3 partial-basket audit used a 356 ₽ weekly budget and selected
7 products for **34,493 kopeks (344.93 ₽)**. It explicitly leaves **25 of 31**
weekly ingredient needs uncovered. Its status is
`PASS_PARTIAL_PRICE_BUDGET_AUDIT`; `full_week_total_kopeks` is null, and
nutritional adequacy, checkout prices and allergen labels are unverified. This
is evidence that the partial-basket logic stays within the numeric limit; it
does not demonstrate an affordable or complete weekly ration.

## Acceptance boundary

The live workflow completed successfully and independently confirmed its
rice and buckwheat public-price checks. That workflow success does **not** close
the M4 full-week price criterion: 3 unit conversions remain unknown, the
complete total is null, and no live stock or checkout was checked. The
non-gram purchase-unit blocker is preserved rather than filled with an assumed
conversion.
