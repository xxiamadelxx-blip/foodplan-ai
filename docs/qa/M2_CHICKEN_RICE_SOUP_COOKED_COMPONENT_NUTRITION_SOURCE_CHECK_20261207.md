# M2 source check · cooked chicken component in rice soup · 7 December 2026

## USDA cooked composition record

The cooked composition reference is USDA FoodData Central [FDC 171478](https://fdc.nal.usda.gov/food-details/171478/nutrients), **“Chicken, broilers or fryers, breast, meat only, cooked, stewed”** (SR Legacy; published 1 April 2019). The archived response is [m2-cooked-chicken-fdc-171478-20261207.json](evidence/m2-cooked-chicken-fdc-171478-20261207.json), SHA-256 `5f5e6557c13b4147b9eb612eb6b33b7598cd66ccb77ab9551ce35dc5712f029c`.

Per 100 g, the record reports **151 kcal** (calculated, zero data points), **28.98 g protein**, **3.03 g fat**, **0 g carbohydrate by difference** (FDC derivation: “Assumed zero”), and **68.27 g water**. Protein, fat and water each have 18 data points. The FDC item identifies *Gallus gallus* and FoodOn category “piece of chicken breast (skinless)”. It describes the chicken as stewed but gives no time, temperature, cooking liquid, piece size or batch conditions.

## Raw ingredient identity and linkage limits

The recipe's 155 g raw skinless chicken breast uses USDA [FDC 2646170](https://fdc.nal.usda.gov/food-details/2646170/nutrients), **“Chicken, breast, boneless, skinless, raw”** (Foundation; published 26 October 2023). Its archived response is [m2-raw-chicken-fdc-2646170-20261207.json](evidence/m2-raw-chicken-fdc-2646170-20261207.json), SHA-256 `fcdc3712c2fa07a2b099e50fcfa1a0beb9c7cf97f97f9d305308e61b76e90e15`.

Both records list the USDA food category “Poultry Products”; the cooked record additionally identifies the species and skinless chicken-breast FoodOn category. The raw snapshot itself does **not** state a scientific species or FoodOn category, so this audit does not claim those fields independently link the two records. Matching is supported by the raw and cooked descriptions, shared USDA food category, and the cooked record's species and FoodOn description. This is a food-category linkage, not proof of the same bird, cut lot, cultivar, or retail SKU.

## Component-only estimate

The separate [boiled-mass source check](M2_CHICKEN_RICE_SOUP_BOILED_MASS_YIELD_SOURCE_CHECK_20261206.md) records a published mean yield of 69.49%, normalized to 0.6949. Applying that approximate factor to the recipe's 155 g raw chicken gives `155 × 0.6949 = 107.7095 g` cooked chicken component. Applying FDC 171478 per-100-g composition to that estimated mass gives:

- 162.641345 kcal
- 31.2142131 g protein
- 3.26359785 g fat
- 0 g carbohydrate by difference (FDC assumes zero)

These are derived component estimates, not direct measurements. The yield source boiled intact 262 ± 10 g breast portions alone in water; FoodPlan dices the breast and simmers it with vegetables and rice through recipe steps 2–4. The FDC “stewed” record does not specify a method that resolves this difference. Combining these separate sources does not establish a matched cooked batch, nutrient retention, broth transfer, or exact component mass.

Finished soup mass and whole-soup cooked K/P/F/C remain **UNKNOWN**. No physical trial was performed, and this evidence does not close M2 or establish retail-SKU equivalence or allergen clearance. The independent cooked-component audit checks the archived FDC snapshot, its nutrients and captured-fact hash, the separate yield evidence and the arithmetic; its overall M2 gate remains open.
