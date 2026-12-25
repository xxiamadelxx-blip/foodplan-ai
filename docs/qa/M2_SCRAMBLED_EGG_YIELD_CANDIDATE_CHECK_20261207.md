# M2 candidate check · scrambled egg yield factor · 7 December 2026

## Candidate and published source

The candidate was a published yield row for FoodPlan recipe cur_scrambled_mushrooms, which cooks sliced mushrooms in a pan with oil, then adds beaten eggs and stirs over low heat until fully set.

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition, report BFE-R-02-03 (Karlsruhe, 2002), [full report hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf). The downloaded PDF SHA-256 is 0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491.

Table 2, PDF page 14, lists “Scrambled eggs” as fresh/raw (FR), with ingredients (m.Z), pan-fried (d), edible-part yield 0.91 ± 0.04, n=6. The same table lists “Scrambled eggs with ham” separately at 0.90 ± 0.04, n=6. Its legend defines d as frying in a pan with fat and m.Z as with ingredients, common German recipe. This is a recipe yield, not an egg-only yield. Bognár's calculation defines the ready-to-cook denominator U(k) as the total quantity of the dish's ingredients without cooking medium (water or fat). The complete text extracted with pdftotext -layout from PDF page 14 has SHA-256 f9b12743619f192b6e656bdfdb1231e09f402830d2f1c4509bb3ab6c5011d9ea; the complete extracted page 12, which defines the denominator, has SHA-256 44ce8fa317f6d35993725ff6937a0e6a3f79e1a005b2550a54c164555066266e.

## FoodPlan comparison

FoodPlan cur_scrambled_mushrooms uses 120 g raw edible whole egg (FDC 748967), 120 g raw white button mushrooms (FDC 169251), and 6 g sunflower oil. Its method fries the mushrooms in oil first, then scrambles the eggs in the same pan. The published method record for this recipe is separately documented in M2_METHOD_BATCH2_20261024.md; no cooked weight is supplied there.

The Bognár 0.91 factor applies to a composite common German scrambled-egg recipe whose component proportions are not given in the yield table. Because the source does not publish its base ingredient list, the factor cannot be isolated to FoodPlan's egg component or safely applied to the combined egg-and-mushroom recipe. Multiplying the egg weight alone by 0.91, or multiplying egg plus mushrooms by it, would both imply unsupported composition equivalence. The oil is cooking medium and is excluded from the factor denominator; this row also does not quantify FoodPlan's oil uptake.

## Decision

**Rejected as a FoodPlan yield factor; no factor or derived mass was added.** Keep estimatedFinishedYieldGrams unknown for this recipe, preserve its raw edible-input nutrition estimate, and do not derive cooked nutrition from the yield table. The factor's ±0.04 is a confidence interval around the source category mean, not a FoodPlan batch range.

A usable factor would require a published component or recipe yield with enough raw ingredient detail to map the source denominator to FoodPlan's egg-and-mushroom mixture and cooking method. This rejection does not require physical trials and does not change the 150/150 documentary-method result.

## Additional primary-source screen · Chen & Hsu (1981)

Chen and Hsu, “Quality Attributes of Whole Egg and Albumen Mixtures Cooked by Different Methods,” *Journal of Food Science* 46(4), 984–986 (1981), [doi:10.1111/j.1365-2621.1981.tb02972.x](https://doi.org/10.1111/j.1365-2621.1981.tb02972.x), is an independent experimental paper. Its public abstract states that whole-egg/albumen mixtures were cooked by pan-scrambling in a double boiler and a Teflon-coated skillet, among other methods, and that cooking yields were measured. The abstract reports only relative comparisons between methods; it contains no numeric yield, sample composition or numerical table. The linked publisher PDF returned HTTP 403 to the read-only fetch on 2026-12-07, so the absent values and base recipe could not be independently checked from the accessible source.

That source therefore provides a relevant lead, not a usable factor. The public evidence does not establish the paper's raw ingredient denominator or map it to FoodPlan's 120 g egg + 120 g mushroom + 6 g oil, with mushrooms cooked first in the same pan. No numeric factor is inferred from a qualitative abstract or from the previously rejected Bognár composite-recipe average. The decision above remains unchanged: cooked yield and cooked nutrition for `cur_scrambled_mushrooms` are UNKNOWN.
