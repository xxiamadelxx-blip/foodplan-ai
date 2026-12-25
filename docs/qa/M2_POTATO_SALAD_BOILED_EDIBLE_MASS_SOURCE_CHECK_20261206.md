# M2 source check: boiled and peeled potato component · 6 December 2026

## Source and captured facts

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (2002), Table 21, PDF p. 32. [Full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf).

For “Potato, with peel, boiled” (cooking code `a`), the table reports a yield factor including waste of **0.98 ± 0.01** and an edible-part factor of **0.80 ± 0.02**, `n=86`. The steamed result is a separate row (`n=50`) and is not pooled or used here. The table defines the input as ready-to-cook weight and excludes cooking media from that denominator. The downloaded source PDF SHA-256 is `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`; the captured table excerpt SHA-256 is `1d2071e2451bc7c0523ff79e25af1013042aba0e7cb0d2ffeb783d3f07309fe0`.

## FoodPlan applicability

`cur_potato_egg_cucumber_salad` starts with **260 g** of the pinned raw skin-on potato (FDC 170026), boils it until soft, cools it and peels it before dicing. The food state and boil-then-peel sequence align with the boiled-with-peel row. Since FoodPlan removes the peel after cooking, the source's **0.80 edible-part factor** is used; the **0.98 gross yield including waste** would retain a mass that the recipe later discards.

The component estimate is **260 g × 0.80 = 208 g** of peeled potato. Applying the source's ±0.02 interval gives approximately **202.8–213.2 g**. The model records the point estimate only. This is a literature-based analogue, not a measured FoodPlan batch.

The factor applies only across the boiling and peeling steps. It does not estimate egg, cucumber, dressing, complete salad mass, cooked K/B/F/C, nutrient retention or exact cultivar/SKU equivalence. Recipe-level cooked yield remains UNKNOWN. The factor is recorded at code/test SHA `d860a47e3c1a991ba9ae557529565b253a75e674` and tested in `M2PotatoSaladBoiledEdibleMassYieldSource20261206Test`.
