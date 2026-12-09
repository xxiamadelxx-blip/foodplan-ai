# M2 source screen · grilled tomato component yield · 7 December 2026

## Candidate source

Chappell, G. M. “Food Waste and Loss of Weight in Cooking.” *British Journal of Nutrition* 8(4), 325–340 (1954), [doi:10.1079/BJN19540050](https://doi.org/10.1079/BJN19540050), [publisher PDF](https://www.cambridge.org/core/services/aop-cambridge-core/content/view/CAAAC41947D69F9C3BB78581CBE3572F/S0007114554000517a.pdf/food-waste-and-loss-of-weight-in-cooking.pdf). Table I, continuation on p. 330, reports grilled tomatoes from 12 samples: cooked weight change from 0% to −20.7% of raw edible weight, mean −11.9% with standard error 1.75 percentage points. The table notes that whole tomatoes with skin on did not lose weight.

The source says it describes normal domestic cooking, with no precise standardization of consecutive cookings. It specifically warns that cooking time and temperature, and raw sample thickness and surface area, influence weight change. The source records no grill type or tomato grilling time/temperature. The pinned PDF is 946,253 bytes, SHA-256 `c62a7568b91a1b790174e46cbad45f828cc542797a4dc6a33f291b728f7b9438`; the normalized table/method fact SHA-256 is `b10f4bce9f1a8a1665af99d5d459f9fd7fb8430fe6107f3dd9cd64b1d173ec86`.

## Applicability decision

`cur_beef_zucchini_rice` contains 140 g of raw ripe red tomato, FoodData Central 170457. Its authored method cuts tomato into thick slices and grills them on a medium-direct-heat electric grill for about 2–3 minutes per side.

The paper is a relevant candidate because it reports measured mass changes for grilled tomato. It does not justify transferring its mean or range to FoodPlan's batch:

- The domestic study does not identify grill equipment, cooking time or temperature, so its process cannot be matched to FoodPlan's electric grill and short timing.
- It does not specify the tomato cut for the reported grilled mean. Its table separately reports that whole tomatoes with skin on did not lose weight, demonstrating that the sample form matters; FoodPlan uses thick slices.
- The study explicitly states that its cookings were not precisely standardized and identifies thickness and surface area as factors in weight change.

**Decision: no numeric yield factor applied.** The cooked tomato-component mass remains **UNKNOWN**. The recipe retains its raw-input K/P/F/C basis. Whole-dish finished yield, cooked K/P/F/C and nutrient retention remain UNKNOWN; overall M2 remains OPEN. No FoodPlan physical trial is claimed.

## Regression

`m2_grilled_tomato_yield_source_check.py` pins the publisher PDF digest, source observations, FoodPlan recipe input and applicability gaps. It fails if a numeric source factor or cooked component estimate is transferred. The Kotlin regression also keeps tomato cooked mass and full-dish yield UNKNOWN.
