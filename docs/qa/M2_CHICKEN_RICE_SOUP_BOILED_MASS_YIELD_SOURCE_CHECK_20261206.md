# M2 source check · boiled chicken component in rice soup · 6 December 2026

## Published observation

Głuchowski, Czarniecka-Skubina and Buła, “The Use of the Sous-Vide Method in the Preparation of Poultry at Home and in Catering—Protection of Nutrition Value Whether High Energy Consumption,” *Sustainability* 2020, 12(18), 7606, [DOI 10.3390/su12187606](https://doi.org/10.3390/su12187606), [publisher full text](https://www.mdpi.com/2071-1050/12/18/7606).

The study's material was boneless, skinless chicken breast; serving portions were **262 ± 10 g**. For boiling in a pot, it used a covered 14 cm pot, 750 mL hot water, and cooked until the breast core reached 70 °C (**20 ± 2.5 min**). The paper defines yield as cooked weight divided by raw weight, multiplied by 100.

Table 1 reports a boiling yield of **69.49%**. Its yield row reports SEM **0.71**; the table does not give a yield-specific ± value or sample count. This SEM is not treated as a guaranteed range or an individual-batch prediction.

## Limited component estimate

The normalized factor is `69.49 / 100 = 0.6949`. Applied to the authored `cur_chicken_rice_soup` input of 155 g raw chicken breast, the estimate is:

`155 g × 0.6949 = 107.7095 g` (about **107.71 g cooked chicken component**).

This is an approximate component analogue only. The study boiled intact 262 ± 10 g portions by themselves in water. FoodPlan cuts the breast into smaller pieces, adds them to boiling soup, and continues cooking them with vegetables and rice through steps 2–4. Piece surface area, broth contact, pot load and cooking time differ; the paper does not report a factor for that exact soup method. The study's 70 °C endpoint is not copied as a FoodPlan safety instruction.

The recipe separately tells the user to check the largest piece with a thermometer and reach at least **74 °C**, citing [USDA FSIS poultry temperature guidance](https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart). This safety endpoint is not evidence for yield or recipe timing.

Soup broth mass and nutrient transfer, total finished soup yield, cooked K/P/F/C, nutrient retention, exact batch results, physical cooking and retail SKU equivalence remain **UNKNOWN**. No physical trial was performed. This does not close M2.

## Frozen implementation evidence

- Active authored recipe fingerprint after the 74 °C instruction: `471f583dccaba45440653a9cf626206dc9773b7d7ff0bf0f837cbc29f95a793a`.
- Captured numeric source fact: `Głuchowski et al. (2020), Table 1: boiled boneless, skinless chicken breast yield 69.49%; table SEM for the yield row is 0.71. Yield = cooked/raw weight × 100. Methods: 262 ± 10 g portions in a covered 14 cm pot with 750 mL hot water, until 70 °C core (20 ± 2.5 min). Yield-specific ± and sample n are not stated.`
- Captured-text SHA-256: `f7285a59a25c2ac46593795f2116ff98864e43507f880734ef799695cbd83830`. This digest protects the local excerpt, not the publisher page or scientific applicability.
- The active factor is `FINISHED_YIELD = 0.6949`, source value `69.49 PERCENT`, attached only to chicken during recipe steps 2–4. It does not create a recipe-level yield or cooked-nutrition value.
- `M2ChickenRiceSoupBoiledMassYieldSource20261206Test` pins the source value/hash, recipe fingerprint, factor coverage and component arithmetic; checks the documentary queue and fail-closed audit; and asserts that whole-soup yield/nutrition, a physical trial and SKU-label clearance remain absent.
- A later [cooked-chicken composition source check](M2_CHICKEN_RICE_SOUP_COOKED_COMPONENT_NUTRITION_SOURCE_CHECK_20261207.md) adds a separately sourced, approximate chicken-component K/P/F/C estimate. It does not change the limits above or establish whole-soup nutrition.

The prior recipe/method evidence remains preserved in [the fourth-batch source record](M2_BULK25_FOURTH_20261025_EVIDENCE.json); the active recipe fingerprint changed because the safety instruction was added. The source-method record still documents the published soup technique and does not treat either source as proof that the full FoodPlan soup was cooked or measured.
