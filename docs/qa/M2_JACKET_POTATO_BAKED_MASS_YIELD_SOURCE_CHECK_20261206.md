# M2 source check: whole baked jacket potato component · 6 December 2026

## Source and captured facts

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (2002), Table 21, PDF p. 32. [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

The table's “Potato, with peel, baked, barbecue” row gives an oven/grill-broil category (`e/g`), a yield factor including waste of **0.81 ± 0.03**, an edible-part yield of **0.68 ± 0.03**, and `n=4`. The estimate below uses the factor including waste because FoodPlan serves the cooked potato with its skin. The table's broad method does not pin cultivar, tuber size or exact oven endpoint. Captured source fact SHA-256: `f32fb8362dcaf276098aefd84a5196653c36b377a90f6a38452f200c541fa727`; the downloaded PDF digest is documented in [the earlier potato source check](M2_POTATO_MASS_YIELD_SOURCE_CHECK_20261206.md).

## FoodPlan applicability

`cur_baked_potato_cottage_cucumber` uses **320 g** raw skin-on potato (FDC 170026). It washes and pierces whole tubers, bakes until soft, then opens the skin and adds a cottage-cheese filling. The ingredient state and whole-tuber oven method closely match Bognár's baked-with-peel category.

The point estimate is **320 g × 0.81 = 259.2 g** cooked potato component. The source's ±0.03 gives approximately **249.6–268.8 g**; FoodPlan's single-factor model stores only the point estimate. This is an approximate source-based component mass, not a FoodPlan measurement.

The factor applies to potato through baking only. It does not estimate filling or side ingredients, full-dish cooked mass, cooked K/B/F/C, nutrient retention or retail cultivar/SKU equivalence. Recipe-level cooked yield remains UNKNOWN. The factor is recorded at code/test SHA `d860a47e3c1a991ba9ae557529565b253a75e674` and tested in `M2JacketPotatoBakedMassYieldSource20261206Test`.
