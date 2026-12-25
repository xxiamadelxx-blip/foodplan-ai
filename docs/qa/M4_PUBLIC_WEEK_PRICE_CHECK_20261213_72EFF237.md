# M4 public weekly price and pack coverage · 13 December 2026

**Workflow run:** [#49100302403](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49100302403)

**Checked code SHA:** [`72eff237b01f2ad38f51a243f0d3e01c2e12cc9d`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/72eff237b01f2ad38f51a243f0d3e01c2e12cc9d)
**Source artifact:** [#16670507138](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49100302403/artifacts/16670507138), ZIP SHA-256 `149eaa2098bfa27a8679d82744aeea0317ecdbe9aa1d149f362f3c9e93926aa1`.

## Live source read

The manually dispatched, robots-aware workflow read the official Magnit product pages with one visible-price, title and package check per SKU. **35/35** visible product prices were verified; 0 source pages were left without a visible price. This is an anonymous public-page read, not an address-specific offer, local stock, final checkout amount, or allergen label verification.

The independently exported production planner week contains **7 days, 21 meals and 31 ingredient needs**. Exact mass-pack purchase conversions exist for **28/31** needs. Their known public-page subtotal is **7,847.58 ₽**. The full week total remains **UNKNOWN** because banana, egg and oil are not convertible from their listed retail units into recipe grams using the captured evidence:

| Product | Exact observed package | Public package price | Remaining unknown |
|---|---:|---:|---|
| Egg | 10 pieces | 99.99 ₽ | Number of cartons required from recipe grams |
| Sunflower oil | 900 mL | 109.99 ₽ | Grams per mL and number of bottles required |
| Banana | 1 kg unpeeled | Price captured on official page | Edible yield from whole-fruit weight and required number of packs |

The workflow explicitly checks egg count and oil volume without writing either as grams. The modeled week amount of **8,193.07 ₽** is advisory only; it is not the exact total and cannot establish budget fit.

## Low-budget counterfactual

The production budget pilot used the exact public offers and a **356 ₽** weekly cap. It selected 7 product lines, spent **344.93 ₽**, and left **25 of the 31 weekly needs uncovered**. Its machine audit returned `PASS_PARTIAL_PRICE_BUDGET_AUDIT`, with full-week total null, dietary adequacy false, and checkout/allergen verification false. This proves an appropriately labeled partial basket, not a complete or adequate diet.

The same live workflow independently confirmed public visible prices of **53.99 ₽** for its listed rice package and **129.99 ₽** for its listed buckwheat package. These values are not checkout prices.

## Decision

M4's source and partial-budget behavior passed this run. Full selected-store weekly cost and affordability remain **UNKNOWN**. No price, pack mass, density, banana edible yield, or purchase count was inferred for the three incompatible units. Keep the current user-facing cost estimate clearly separated from confirmed mass-pack quotes.

Allergen labels/traces and nutritional adequacy are independent M2/M3 gates; this price run does not verify them. Physical Android testing and production signing are also unaffected.
