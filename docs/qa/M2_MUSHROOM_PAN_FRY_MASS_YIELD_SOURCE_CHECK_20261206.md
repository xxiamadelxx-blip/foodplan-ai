# M2 source check · pan-fried mushroom component mass yield · 6 December 2026

## Published observation

Seray Erhan, Charalampos Proestos, Salim Manoharadas, and Fatih Öz, “Effect of different cooking methods on selected quality criteria and polycyclic aromatic hydrocarbon content of cultivated mushrooms (*Agaricus bisporus*),” *International Journal of Food Science & Technology* 58(11), 5689–5700 (2023), [DOI 10.1111/ijfs.16666](https://doi.org/10.1111/ijfs.16666). The publisher page is [Oxford Academic](https://academic.oup.com/ijfst/article/58/11/5689/7806567).

The study used cultivated *Agaricus bisporus* purchased from local markets in Erzurum, Türkiye; stems were removed and skins peeled. The described pan-frying treatment was 200 °C for 10 minutes (5 + 5 minutes). Cooking loss was calculated from the before/after weights. Table 1 reports **45.30 ± 1.78% cooking loss (mean ± SD, n=3)** for pan-frying. The paper does not state whether oil was added during this treatment or how any oil affected the measured mushroom weight.

The derived mean mass-yield factor is `100% − 45.30% = 54.70%`, represented as `0.547`. This is arithmetic from the published mean, not a FoodPlan measurement. The reported ±1.78 is a standard deviation, not a confidence interval or a prediction range for a FoodPlan batch.

Captured factual excerpt:

> Erhan et al. (2023), Table 1: cultivated Agaricus bisporus pan-frying cooking loss 45.30 ± 1.78% (mean ± SD), n=3. Pan-fried 10 min at 200 °C (5 + 5 min). Derived mean mass yield = 54.70% = 100% - 45.30%.

Excerpt SHA-256: `033366ce5303eb1d5d2d6a141dc9b79c26c079b3137c02c036cf8ebde924b7b4`. The digest identifies this captured text only; it does not authenticate the publisher or the underlying measurements.

## FoodPlan applicability and limits

`cur_mushroom_pasta` uses 180 g raw white button mushrooms (USDA FoodData Central FDC 169251). Its second step sautés the sliced mushrooms with sunflower oil until cooked, then the next step adds garlic and tomatoes and cooks the sauce. The study matches the cultivated button-mushroom species and broad pan-frying category. It differs in skin/stem preparation and specifies 200 °C for 10 minutes, while FoodPlan leaves the pan temperature and time unspecified. Oil use in the study is not stated, and oil absorption cannot be separated from mushroom mass.

The factor is therefore a **limited approximate component estimate for the mushroom at step 2 only**: `180 g × 0.547 = 98.46 g`. It is not an estimate of absorbed oil, mushroom mass after later tomato simmering, pasta or sauce mass, or the complete dish. Whole-recipe finished mass, cooked K/P/F/C, nutrient retention, exact batch yield, physical cooking results, and retail cultivar/SKU equivalence remain **UNKNOWN**. No physical cooking trial was performed.

## Regression and acceptance boundary

`M2MushroomPanFriedMassYieldSource20261206Test` pins the DOI, Table 1 locator, excerpt digest, cooking-loss value and unit conversion; limits the factor to the mushroom and authored step 2; checks the 98.46 g component arithmetic and review-queue export; and confirms that the later recipe mass, cooked nutrition, physical trial, and SKU-label clearance remain unknown. The factor does not increase the documentary recipe count or close overall M2.

Test-first record: commit `625899cea597932e242bf1f1859083300ba0f106` added the regression without the factor. Android CI [#47687723900](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47687723900) failed at the expected missing-factor lookup (`NoSuchElementException`); 393 other domain tests passed. The implementation and exact-SHA CI result are recorded in `MILESTONES.md` after they complete.
