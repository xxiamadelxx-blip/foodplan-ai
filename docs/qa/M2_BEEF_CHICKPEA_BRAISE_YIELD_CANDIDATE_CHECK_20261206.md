# M2 source check: beef and chickpea braise yield candidate · 6 December 2026

**Decision: no yield factor applied.** The USDA flank-steak row does not match both FoodPlan's raw food state and braising method.

## FoodPlan ingredient and method

`cur_beef_chickpea_braise` uses 200 g of raw beef referenced to [USDA FDC 168609](https://fdc.nal.usda.gov/food-details/168609/nutrients). The FDC description is **“Beef, flank, steak, separable lean only, trimmed to 0\" fat, choice, raw.”** The recipe cuts it into small pieces, browns it in oil, and simmers it covered with tomato, onion, carrot and water until tender.

## USDA table candidate

The USDA ARS, *USDA Table of Cooking Yields for Meat and Poultry* (2012), lists NDB 13948 as “Beef, flank, separable lean and fat, trimmed to 0\" fat, all grades,” cooked by **Broiled or Grilled**. The row reports **81%**, `n=20`, SD **4.128**, range **74–89%**. [Official USDA report](https://www.ars.usda.gov/ARSUserFiles/80400535/Data/retn/USDA_CookingYields_MeatPoultry.pdf), Release 1, “Beef, Selected Cuts” section and yield table. Downloaded PDF SHA-256: `5a13eb6a371970f25e4dda4406442adb4377a16e0e64f034aaa118771b4bfc36`.

USDA's methods say flank steak was broiled, while braising in that study applied to other cuts (arm roast, bottom round steak and brisket). The flank row contains **separable lean and fat**; FoodPlan's FDC ingredient contains **separable lean only**. Both cut state and cooking method differ from FoodPlan's lean-only beef braise.

## Applicability decision

The **81% factor is rejected** for `cur_beef_chickpea_braise`. It would combine a broiling result with braising and transfer a lean-plus-fat yield to a lean-only input. No cooked beef mass is calculated. Cooked beef component mass, whole-stew mass, cooked K/B/F/C and retention remain **UNKNOWN**. No food-safety instruction was changed by this source screen.

This source screen is not independent certification of the recipe or SKU. No code factor was added; the source records the candidate so it will not be reused as if it matched. The recipe's published method record remains unchanged.
