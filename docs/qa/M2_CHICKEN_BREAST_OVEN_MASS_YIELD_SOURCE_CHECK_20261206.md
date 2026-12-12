# M2 chicken-breast oven mass-yield source check · 6 December 2026

## Source and scope

Primary study: Adem Savaş, “Effects of Different Cooking Parameters on Various Quality Criteria, Lipid Oxidation, Mineral Composition, and Free Amino Acid Profile of Chicken Breast,” *Processes* 2025, 13(5), 1602, DOI [10.3390/pr13051602](https://doi.org/10.3390/pr13051602). The publisher’s current full text notes a 21 July 2026 correction/republication and says the change did not affect scientific content. The correction is [10.3390/pr14142349](https://doi.org/10.3390/pr14142349).

The primary report uses chilled *pectoralis major* from fresh chicken, approximately 200 g portions, an oven set to 180/200/220 °C, and 16/24/32 minute cooking durations. It says no additives were applied before cooking, portions were turned halfway, and cooking loss was measured by weighing raw and cooked breast after cooling to room temperature. The randomized 3×3 design used three replications.

## Published observation and derived estimate

Table 1 reports a temperature-level marginal mean cooking loss of **34.65 ± 0.84%** at 200 °C. It is pooled across the three tested durations; it is not a single duration-specific measurement. The paper reports separate time means of 33.91 ± 1.31% (16 min), 35.27 ± 1.56% (24 min), and 36.56 ± 1.86% (32 min), and states that cooking temperature and time affect cooking loss.

For a component-only approximation:

- Derived cooled mass fraction = 100% − 34.65% loss = **65.35%**.
- FoodPlan’s 200 g raw chicken input × 0.6535 = **approximately 130.7 g** cooked chicken component at the study’s 200 °C marginal mean.

The 0.84 is the published spread for cooking loss; 130.7 g is arithmetic from a published marginal mean, not a measured FoodPlan result or an exact prediction for an individual portion.

## Applicability to FoodPlan

`cur_oven_chicken_vegetables` uses a 200 g raw chicken input and a 200 °C oven, which makes the paper relevant as a limited breast-component analogue. Important differences remain: the source cooked breast portions alone without additives, turned them halfway, and controlled durations; FoodPlan cooks chicken beside vegetables on a tray with oil coating the vegetables, and does not specify the chicken-only duration. FoodPlan’s total 50-minute recipe estimate is not a chicken bake-time observation.

Therefore this factor supports only an **approximate chicken component mass estimate**. It does not estimate the mass of the mixed dish, the cooked mass of other ingredients, nutrient retention, cooked KБЖУ, or food safety time. No physical trial was conducted.

The authored recipe step now tells users to check the thickest part with a food thermometer and reach at least 74 °C. USDA FSIS lists 165 °F (73.9 °C) for all poultry, including breasts, measured before removing it from heat: [Safe Minimum Internal Temperature Chart](https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart). This is a food-safety endpoint, not a yield source.

## Frozen implementation evidence

- Source fact snapshot: `Savaş 2025 Table 1: chicken breast at 200 °C, cooking loss 34.65 ± 0.84%; derived cooled mass yield 65.35% = 100% - 34.65%. Temperature marginal mean across 16/24/32 min. Methods: raw pectoralis major portions ~200 g, no additives, turned halfway; weighed after cooling; three replications.`
- Snapshot SHA-256: `0615e838b712475477c03d5f62f6b62781aef0405193236c9e204125e9ce8050`.
- Factor representation: `FINISHED_YIELD = 0.6535`, source numeric value `65.35 PERCENT`. Only ingredient `chicken` and recipe step 4 are covered.
- Frozen authored recipe fingerprint after adding the thermometer instruction: `b0b186303a4be59cf54df32f5ecca685cc579ad15343deeb7addd53ec99d587f`.
- Exact source/test code SHA: `0b3495c6602fddfb6ae9adaf9f14f4417e1238e8`. Full M2 remains OPEN; this factor neither clears retail SKU labels nor certifies the complete recipe.

