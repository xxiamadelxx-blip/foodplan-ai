# M2 salmon roasting component yield · source check · 7 December 2026

## Decision

**Apply a limited approximate factor only to the salmon component** in `cur_salmon_tomato_millet_bake`. The peer-reviewed study reports an 11.6% mean cooking loss for its foil-papillote roasting condition; the corresponding cooked-weight yield is `100% - 11.6% = 88.4%`, or `0.884`. Applied to FoodPlan's 190 g raw salmon input, this estimates **167.96 g cooked salmon**. This is a published-method analogue, not a measurement of the FoodPlan portion.

The recipe's whole-dish finished yield, cooked K/P/F/C, nutrient retention, tomato and millet yield, oil uptake, exact salmon cut/thickness, and retail SKU equivalence remain **UNKNOWN**. The recipe continues to use `RAW_EDIBLE_INPUT_ESTIMATE`; this factor does not produce cooked nutrition.

## Source and exact locator

Głuchowski A, Czarniecka-Skubina E, Rutkowska J. “Salmon (*Salmo salar*) Cooking: Achieving Optimal Quality on Select Nutritional and Microbiological Safety Characteristics for Ready-to-Eat and Stored Products.” *Molecules*. 2020;25(23):5661. https://doi.org/10.3390/molecules25235661. Full text: [PubMed Central PMC7729892](https://pmc.ncbi.nlm.nih.gov/articles/PMC7729892/); machine-readable full text: [NCBI BioC JSON](https://www.ncbi.nlm.nih.gov/research/bionlp/RESTful/pmcoa.cgi/BioC_json/PMC7729892/unicode). The article is distributed under CC BY 4.0.

- **Table 1, R180, 23 min:** roasting reports cooking loss **11.6 ± 1.1%**, with the table identifying the summary as mean ± standard error. The value encoded as a finished yield is the derived complement **88.4%**, not the cooking-loss value.
- **Methods, salmon preparation and roasting:** farmed Atlantic salmon fillet sections were trimmed and portioned to 25 ± 2 mm thickness, with a reported serving portion of 276 ± 21 g. Roasting used an aluminium papillote in a convection-steam oven at 180°C until a 70°C core, taking about 23 minutes.
- **Replication ambiguity:** the methods say each cooking variant used three replicates, a total of nine fillets, and separately state cooking loss was measured in 12 replications. Table 1 does not state its row-specific sample count. This report preserves that ambiguity and does not infer a sample size.

## Applicability to FoodPlan

The pinned food reference identifies salmon as raw farm-raised Atlantic salmon (USDA FDC 2684441), matching the study's species, farming status, and raw input state. The curated recipe puts a 190 g piece on foil, covers it with tomato, adds measured sunflower oil, closes the foil, and roasts to a 63°C core. The published cooking-loss condition is therefore relevant as a limited analogue, but not a direct match:

- FoodPlan's 190 g portion is below the study's 276 ± 21 g reference portion.
- FoodPlan reaches 63°C; the study's R180 group reached 70°C.
- FoodPlan includes tomato and sunflower oil in the papillote; the study's salmon-yield observation does not measure those additions or their effects.
- FoodPlan does not specify the salmon section thickness or skin state.
- The study's reported replication counts conflict.

These differences make the factor approximate. It must not be reused for other fish recipes or interpreted as the measured mass of the FoodPlan serving. Its evidence record covers only authored recipe step 3, which seals and roasts the salmon.

## Implementation and fail-closed checks

`M2PublishedMethodBulkNinth20261205` records `sourceNumericValue=88.4`, unit `PERCENT`, and normalized factor `0.884`. The captured source fact states both the reported 11.6% cooking loss and the complement calculation; its SHA-256 is `dd8056f3f3d3b7130276d72c2571901c24d2b37813e5a1cebe922bb4887aa1dc`. A regression checks the DOI, table/method locator, source digest, step coverage, arithmetic (`190 × 0.884 = 167.96 g`), and continued unknown whole-recipe yield/cooked nutrition. Tampering with the source percentage must invalidate the evidence.

The study supports one documented component estimate only. It does not close full M2 acceptance, certify actual product labels or allergens, validate the full meal's cooked mass or nutrition, or establish dietary adequacy or budget fit.

The separate approximate composition source for the cooked salmon component is documented in [M2_COOKED_SALMON_COMPONENT_NUTRITION_SOURCE_CHECK_20261207.md](M2_COOKED_SALMON_COMPONENT_NUTRITION_SOURCE_CHECK_20261207.md). Combining these independent references still does not produce a matched FoodPlan batch, nutrient-retention calculation, or whole-recipe cooked K/P/F/C.
