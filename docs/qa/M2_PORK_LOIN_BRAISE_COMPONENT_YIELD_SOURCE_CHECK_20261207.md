# M2 source check · braised pork-loin component yield · 7 December 2026

## Primary source

Fayrene L. Hamouz, Judith H. Batenhorst, Judy A. Driskell and Roger W. Mandigo, “Impact of Cooking Method on Quality of Boneless Pork Loin Roasts,” *Nebraska Swine Reports* 192 (1996), University of Nebraska–Lincoln. The university repository hosts the [article record](https://digitalcommons.unl.edu/coopext_swine/192) and [full PDF](https://digitalcommons.unl.edu/cgi/viewcontent.cgi?article=1183&context=coopext_swine). The retrieved PDF SHA-256 is `a7b84dbead8f3e903d967ab4190d3cf75786d1fd43f1a7765e9dfb20f54761b7`.

The study describes boneless pork loin roasts trimmed to 1/8 inch fat and cut to the National Pork Producers Council's Chef's Prime specifications. Its braising treatment placed the roast on a rack in a pan with 1.5 lb water and tightly covered it with foil in a 325 °F (163 °C) household oven. Two final internal temperatures were tested, 160 °F and 180 °F. Four replications were completed; raw and cooked weights were recorded to calculate roast yield.

Table 1 (printed p. 35) reports **71.2 ± 2.42%** for braising. The table footnote identifies the values as least-squares means ± standard errors; the table's method mean combines the tested endpoint groups and is not a 71 °C-only observation.

Captured factual source excerpt used by the code:

> Hamouz et al. (1996), Table 1, Nebraska Swine Reports 192: boneless Chef's Prime pork loin roasts trimmed to 1/8-inch fat; covered oven braise at 325°F (163°C) with 1.5 lb water per 3 lb roast; cooking yield 71.2% ± 2.42 percentage points, least-squares mean ± standard error; four replications. Yield was calculated from raw and cooked roast weights.

The captured excerpt is 351 characters; SHA-256 `4ebd1f6241df70fab0fd439bd8a4e7f405e881c1585b39af7b670c2024764107`. The digest checks the locally stored summary, not the publisher, the study's scientific validity, or transferability to FoodPlan.

## FoodPlan mapping and limits

`cur_pork_buckwheat` uses 180 g of raw pork loin, pinned to USDA FoodData Central ID **167818** (“Pork, fresh, loin, whole, separable lean and fat, raw”). FoodPlan cuts the loin into bite-size pieces, sears them, then braises them with mushrooms and vegetables on the stovetop for about 90 minutes and checks the largest piece to 71 °C. The source and FoodPlan therefore share the broad boneless-loin cut and braising method, and their final-temperature levels overlap. The source instead trims to a fixed fat thickness, braises whole roasts in an oven, does not sear, and reports a mean across two endpoint groups. These differences limit the transfer to an **approximate pork-component analogue**, not a FoodPlan batch prediction.

The stored component estimate is `180 g × 0.712 = 128.16 g`. The factor is attached only to pork at FoodPlan step 4. It is not summed with the separate approximate buckwheat component; the whole dish's `estimatedFinishedYieldGrams` remains UNKNOWN. No cooked K/P/F/C, nutrient-retention factor, exact retail SKU equivalence, allergen label clearance, or physical cooking result is inferred. The raw edible-input K/P/F/C calculation remains the only recipe-level nutrition record.

This is a distinct follow-up to the rejected USDA ARS pork-top-loin-chop candidate in [the earlier pork source screen](M2_PORK_YIELD_CANDIDATE_CHECK_20261206.md). That USDA row was not transferred because the FoodPlan source did not identify its cut as top-loin chops; the Nebraska study directly uses boneless loin roasts but remains limited by whole-roast geometry and its oven braising protocol.

## Regression boundary

`M2PorkLoinBraisedMassYieldSource20261207Test` freezes the numeric source fact and hash, confirms the 128.16 g approximate pork component and verifies that full-dish yield, cooked nutrition and SKU-label clearance remain absent. It also rejects a tampered source number. This is documentary evidence for a limited component estimate, not a measured FoodPlan result and not closure of M2.
