# Beef chickpea braise: USDA broad braised yield row · 7 December 2026

## Decision

Admit the USDA mean as an **approximate beef-component mass estimate only** for the beef in `cur_beef_chickpea_braise`. Do not treat it as a flank-specific yield, FoodPlan batch measurement, whole-dish yield, cooked nutrition, or nutrient-retention source. The recipe remains on `RAW_EDIBLE_INPUT_ESTIMATE`; exact SKU composition and allergen-label clearance remain UNKNOWN.

## Pinned USDA record

The primary source is USDA ARS, *USDA Table of Cooking Yields for Meat and Poultry*, Release 1 (December 2012), “Beef Selected Cuts,” group 13, PDF p.32 / printed p.30. The row **“Beef, retail cuts, all, boneless” / “Braised”** reports mean yield **67%**, `n=361`, SD **7.4 percentage points**, sample range **56–84%**, study year 2011. The yield is cooked sample weight divided by raw sample weight; the report defines the cooked weight after a short rest. The source PDF is retained at [the previously pinned official USDA file](evidence/m2-grilled-beef-flank-yield-20261207/usda-cooking-yields-release1.pdf), SHA-256 `5a13eb6a371970f25e4dda4406442adb4377a16e0e64f034aaa118771b4bfc36`.

The USDA method section says the braised group consisted of arm roast, bottom round steak and brisket. The cuts were browned for 4–8 minutes, covered with 90–180 mL distilled water, and simmered in a covered pan to 85°C. In the same study, flank steak was broiled; it is not included among the cuts listed as braised. The aggregate row does not identify a single cut, lean-only trim, or grade.

## FoodPlan applicability

FoodPlan uses 200 g raw beef based on FDC 168609: choice flank, separable lean only, trimmed to 0-inch fat. The recipe browns small flank pieces, then braises them covered with tomato, onion, carrot, and water until tender (steps 2–3). It therefore shares boneless retail beef and the browning-plus-covered-liquid technique, but differs in cut, trim/grade reporting, size, liquid, co-cooked ingredients, and endpoint.

Applying the broad mean only as a bounded component estimate gives `200 g × 0.67 = 134 g` cooked beef component. Scaling the USDA sample range gives 112–168 g; this is the source sample's observed range expressed against FoodPlan's raw input, **not** a prediction interval or a measured FoodPlan result. The estimate does not include chickpeas, vegetables, oil, sauce, cooking-liquid transfer, or other recipe mass changes.

The implementation records this factor for steps 2–3 and tests that the component estimate does not create a total dish yield or cooked nutrition. The underlying recipe nutrition basis remains raw edible input. The older [6 December candidate report](M2_BEEF_CHICKPEA_BRAISE_YIELD_CANDIDATE_CHECK_20261206.md) remains correct that the USDA NDB 13948/23654 broiled/grilled flank rows cannot be transferred to this braise.

## Reproducible evidence and limits

- Machine-readable measurements, applicability differences, arithmetic, and source hash: [candidate evidence JSON](evidence/m2-braised-beef-retail-yield-candidate-20261207.json).
- Local validator: `tools/m2_braised_beef_yield_source_check.py`; regression tests: `tools/test_m2_braised_beef_yield_source_check.py`.
- This assessment does not establish a measured FoodPlan yield, whole-dish mass, cooked K/P/F/C, retention, exact Russian retail SKU equivalence, package allergens/traces, or physical cooking. M2 overall remains OPEN.
