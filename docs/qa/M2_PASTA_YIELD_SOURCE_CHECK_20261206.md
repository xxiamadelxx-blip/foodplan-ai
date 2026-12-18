# M2 source check · dry pasta component yield · 2026-12-06

## Candidate and result

The candidate is `cur_mushroom_pasta` («Паста с шампиньонами и томатами»). Its authored first step boils the pasta; the recipe uses 90 g of `pasta`, whose FoodPlan reference is USDA FoodData Central FDC 168927, “Pasta, dry, unenriched.” The ingredient record and recipe do not specify a shape, brand or durum-versus-common-wheat formulation.

Carpentieri, Larrea-Wachtendorff and Ferrari studied three commercial durum-wheat spaghetti products. Their peer-reviewed 2024 article, [“Influence of semolina characteristics and pasta-making process on the physicochemical, structural, and sensorial properties of commercial durum wheat spaghetti”](https://doi.org/10.3389/frfst.2024.1416654), measures water absorption as pasta weight increase before versus after cooking, expressed relative to the uncooked pasta. Section 2.7 describes the cooking-quality method; Table 6 reports results at the end of cooking (`t = 0 min`) and after storage.

| Commercial sample | Water absorption at `t = 0` (g weight gain / 100 g dry pasta) |
|---|---:|
| A | 141 ± 8 |
| B | 146 ± 13 |
| C | 148 ± 10 |

The table labels means as `n = 10 ± standard deviation`. The article's results discussion reports a cooked-to-dry weight ratio of 2.4–2.6 for its samples. As a transparent center estimate, this review averages the three printed `t = 0` sample means: `(141 + 146 + 148) / 3 = 145 g weight gain per 100 g dry pasta`. Because the article defines that value as weight gain relative to the dry input, the component ratio is `(100 + 145) / 100 = 2.45`. FoodPlan records **2.45 as an approximate component factor**, not as a measured FoodPlan batch or exact USDA-food match. At 90 g dry input, this estimates **220.5 g cooked pasta**.

## Applicability and limits

The study's products are commercial durum-wheat spaghetti, with producer identities and detailed production parameters withheld. FoodPlan's FDC ingredient is generic dry unenriched wheat pasta and does not name spaghetti or a producer; FoodPlan's recipe step only says to boil the pasta until done. The article's 2.45 center is therefore a limited analogue estimate. It does not establish the exact yield of the generic ingredient, any exact store package, or a specific cooking batch. The article reports sample variability (`±` standard deviations); the model stores one nominal estimate because its factor interface accepts one ratio, and this report retains the observed spread.

The factor is attached only to the `pasta` ingredient at recipe step 1. It does **not** set measured `cookedYieldGrams`, does not create a complete `estimatedFinishedYieldGrams`, does not estimate the mushroom/tomato/sauce yield or full dish weight, and does not establish cooked K/P/F/C or nutrient retention. No physical cooking trial or SKU/allergen label review is claimed. The full recipe's finished mass remains **UNKNOWN**.

The exact captured fact used by the audit is 372 characters and has SHA-256 `2459133fe91eccfa6745de444c27a10bcca58ccbfa1437d8966be4123399af26`:

> Carpentieri, Larrea-Wachtendorff & Ferrari (2024), §2.7 defines water absorption as cooked-vs-dry weight gain (%). Table 6, t=0 min (n=10), reports commercial durum spaghetti A/B/C means of 141 ± 8, 146 ± 13 and 148 ± 10 g gain/100 g dry pasta. Their mean is 145 g/100 g, so (100 + 145)/100 = 2.45 estimated cooked/dry component ratio. The results discuss a 2.4–2.6 ratio.

The digest protects the captured text, not the publisher's article or its applicability. The previous source-method record and its original excerpt remain unchanged; this is a supplemental published yield-source check.

## Code and regression checks

- Evidence is stored on the already reviewed `cur_mushroom_pasta` method record in `M2PublishedMethodReviewBatch3_20261024.kt`.
- `RecipeCookingFactorCalculator` should return `90 × 2.45 = 220.5 g` for pasta, return UNKNOWN for mushrooms, and return UNKNOWN for the whole finished recipe because every other ingredient lacks a numeric yield factor.
- The regression test also requires the original documentary review to remain valid, the full-yield estimate and measured cooked yield to remain absent, and the source snapshot SHA to match.

The exact implementation was tested at source/test SHA `4cb076bb33f5447a9c2525ea469f8ffb95ccc1cc`: Android CI [#47627055584](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47627055584) passed JVM/APK, **81/81** emulator instrumentation and **8/8** ADB cold restarts; M4 [#47627055616](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47627055616) and M6 [#47627055560](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47627055560) passed their workflow gates. Exact evidence and their limits are in [the 4cb Gauntlet report](GAUNTLET_20261206_4CB076B.md). The first emulator attempt failed before tests due to Maven Central HTTP 429; the same-SHA retry passed. The M6 output is unsigned and non-installable.
