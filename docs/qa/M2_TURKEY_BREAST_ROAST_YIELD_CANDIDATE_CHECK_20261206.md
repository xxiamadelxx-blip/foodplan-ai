# M2 source check: turkey breast roasting yield candidate

**Status: rejected for applying a yield factor.** This review checks whether the USDA turkey roasting result can estimate the turkey component in `cur_turkey_potato_roast`; no recipe data or runtime behavior was changed.

## FoodPlan ingredient and method

The authored recipe uses 200 g raw, skinless turkey breast. It cuts the breast into thin strips and roasts it over onion and bell pepper in an oiled dish at 200 °C. After 20 minutes, separately parboiled potato slices are layered over the turkey; the dish finishes until the potato is soft and the largest turkey piece reaches at least 74 °C. The source-supported method record is in `M2PublishedMethodBulkNinth20261205.kt`.

## Primary source checked

USDA Agricultural Research Service, Nutrient Data Laboratory, *USDA Table of Cooking Yields for Meat and Poultry, Release 2* (2014), “Turkey Retail Parts Study,” report p. 26, and its downloadable table:

- [Official USDA ARS cooking-yields page](https://www.ars.usda.gov/northeast-area/beltsville-md-bhnrc/beltsville-human-nutrition-research-center/methods-and-application-of-food-composition-laboratory/mafcl-site-pages/cooking-yields/)
- [USDA report PDF](https://www.ars.usda.gov/ARSUserFiles/80400525/Data/retn/USDA_CookingYields_MeatPoultry02.pdf)
- [USDA Ag Data Commons dataset](https://agdatacommons.nal.usda.gov/articles/dataset/USDA_Table_of_Cooking_Yields_for_Meat_and_Poultry/24660864), CSV resource `USDA_CookingYields_MeatPoultry02_0.csv` ([download](https://ndownloader.figshare.com/files/43365402))

The matching-looking table row is `Turkey, retail parts, non-enhanced, breast, meat and skin` / `Roasted`: yield **72%**, `n=1`, SD and minimum/maximum not available. The study protocol placed turkey parts on a wire rack in a shallow roasting pan without added water, roasted them uncovered at 176 °C to 74 °C internal, rested them for 30 minutes, and then weighed them. The report says breast samples included both enhanced and non-enhanced samples; the row above is the non-enhanced result.

Captured source-file SHA-256 values: CSV `e6144d36488781c3eab2428bd4fd576d85092a93fc709aa05868d20fe6ba1f4f`; PDF `69492fdf8334e8fbcf4a9204e70d685cbca5cf32f6e99a6648976db833e53765`.

## Applicability decision

The 72% result includes skin, while FoodPlan's turkey input is skinless. The study roasted whole retail breast parts on a rack; FoodPlan roasts thin strips with onion, pepper, and oil at a higher temperature, with a later potato layer. The table provides only one observation and no variability range. It does not support converting FoodPlan's 200 g skinless input into a defensible cooked component mass.

Therefore **no factor is applied**. Cooked turkey mass, whole-dish cooked mass, cooked K/B/F/C, nutrient retention, physical batch equivalence, and SKU equivalence stay **UNKNOWN**. The recipe's 74 °C safety instruction is unchanged. The source's result must not be described as a FoodPlan measurement.

## Next M2 action

Continue the existing M2 source review with a distinct ingredient/method pair. Admit a component estimate only if the source food state and cooking method support it; retain UNKNOWN when they do not. Full M2 remains open for applicable cooked-output/nutrition and real SKU label/trace evidence.
