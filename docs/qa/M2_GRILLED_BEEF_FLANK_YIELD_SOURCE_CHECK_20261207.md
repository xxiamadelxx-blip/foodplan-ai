# M2 source check · grilled flank steak component yield · 7 December 2026

## Primary source and exact row

The USDA ARS *USDA Table of Cooking Yields for Meat and Poultry* (Release 1, 2012) contains a separate lean-only flank-steak record. In the Beef Selected Cuts table, food group 13 / NDB 23654, the row reads **“Beef, flank, separable lean only, trimmed to 0\" fat, all grades”** with preparation **“Broiled or Grilled”** and cooking yield **81%**. It reports `n=20`, SD 4.1 percentage points, range 74–89%, moisture change −24.1%, and fat change 0.01%. The table defines yield as hot cooked sample weight divided by raw sample weight. The official PDF is pinned at [evidence](evidence/m2-grilled-beef-flank-yield-20261207/usda-cooking-yields-release1.pdf), SHA-256 `5a13eb6a371970f25e4dda4406442adb4377a16e0e64f034aaa118771b4bfc36` (162,957 bytes). Table locator: PDF p. 31.

The study protocol says flank steaks were broiled on electric Farberware Open-Hearth Broilers (model 350A) to 149°F/65°C, then weighed after a short rest (printed pp. 5–6; PDF pp. 7–8). The table groups the direct-heat preparation as “Broiled or Grilled.” It does not state flank steak sample thickness or sample weights in this table.

## Applicability and estimate

FoodPlan recipe `cur_beef_zucchini_rice` uses 190 g raw beef from USDA FDC 168609: **“Beef, flank, steak, separable lean only, trimmed to 0\" fat, choice, raw.”** Step 3 cooks the whole steak on a medium-direct-heat electric grill for about four minutes per side to at least 63°C; step 4 rests it for at least three minutes. The source and FoodPlan share the flank cut, lean-only raw basis, zero-inch trim, a direct-heat method category, and a raw-to-hot-cooked weight denominator.

**Decision: admit an approximate component-only factor of 0.81.** Independent arithmetic is `190 g × 0.81 = 153.9 g` estimated cooked beef component. This is a USDA population mean from 20 samples, not a FoodPlan measurement. The source's specific study broiled on a different electric appliance to 65°C; FoodPlan uses a grill and a 63°C minimum with a three-minute rest. The source row covers all grades while FDC 168609 is choice. These differences limit precision and remain attached to the estimate. The exact row and applicability fields are preserved in [machine-readable evidence](evidence/m2-grilled-beef-flank-yield-candidate-20261207.json); `tools/m2_grilled_beef_flank_yield_source_check.py` checks the PDF digest, row values, arithmetic, and uncertainty boundaries.

This estimate applies only to the beef component. Whole-dish finished mass, cooked K/P/F/C, nutrient retention, Russian retail SKU equivalence, package allergens/traces, and FoodPlan physical cooking results remain **UNKNOWN**. Nutrition stays on `RAW_EDIBLE_INPUT_ESTIMATE`; overall M2 remains OPEN. No physical device was used or claimed.
