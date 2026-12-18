# M2 source check: beef and chickpea braise yield candidate · 6 December 2026

**Follow-up:** The 7 December screen found a broad USDA braised boneless-retail-cut row. It supports an approximate beef-component estimate only, as documented in [the follow-up source check](M2_BEEF_CHICKPEA_BRAISE_YIELD_SOURCE_CHECK_20261207.md). The NDB 13948/23654 direct-heat rows described below remain rejected for this braise.

**Decision: no yield factor applied.** The USDA flank-steak row does not match both FoodPlan's raw food state and braising method.

## FoodPlan ingredient and method

`cur_beef_chickpea_braise` uses 200 g of raw beef referenced to [USDA FDC 168609](https://fdc.nal.usda.gov/food-details/168609/nutrients). The FDC description is **“Beef, flank, steak, separable lean only, trimmed to 0\" fat, choice, raw.”** The recipe cuts it into small pieces, browns it in oil, and simmers it covered with tomato, onion, carrot and water until tender.

## USDA table candidate

The USDA ARS, *USDA Table of Cooking Yields for Meat and Poultry* (2012), lists NDB 13948 as “Beef, flank, separable lean and fat, trimmed to 0\" fat, all grades,” cooked by **Broiled or Grilled**. The row reports **81%**, `n=20`, SD **4.1**, range **74–89%**. The same table also lists NDB 23654 for separable lean only. Both rows are direct-heat records; neither supports the braising method in this recipe. [Official USDA report](https://www.ars.usda.gov/ARSUserFiles/80400535/Data/retn/USDA_CookingYields_MeatPoultry.pdf), Release 1, “Beef, Selected Cuts” section and yield table. Downloaded PDF SHA-256: `5a13eb6a371970f25e4dda4406442adb4377a16e0e64f034aaa118771b4bfc36`.

USDA's methods say flank steak was broiled, while braising in that study applied to other cuts (arm roast, bottom round steak and brisket). NDB 13948 contains **separable lean and fat**; NDB 23654 has **separable lean only**, matching the broad raw state of FoodPlan's FDC 168609 ingredient. Neither row is a braised-beef yield, so the factor is still rejected for this recipe.

## Applicability decision

The **81% factor is rejected** for `cur_beef_chickpea_braise`: it would transfer a direct-heat result to covered braising. No cooked beef mass is calculated. Cooked beef component mass, whole-stew mass, cooked K/B/F/C and retention remain **UNKNOWN**. The separate lean-only NDB 23654 record is reviewed for the grilled steak bowl in [the 7 December source check](M2_GRILLED_BEEF_FLANK_YIELD_SOURCE_CHECK_20261207.md). No food-safety instruction was changed by this source screen.

This source screen is not independent certification of the recipe or SKU. No code factor was added for this braise; the source records the candidate so it will not be reused as if it matched. The recipe's published method record remains unchanged.
