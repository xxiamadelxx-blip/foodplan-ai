# M2 lentil component yield source check — 6 December 2026

## Source and reported result

Primary source: Dias, Bruna Soares; Gomes, Debora Ramalho; Santana, Isabelle. “A Técnica Dietética no pré-preparo e preparo de leguminosas: alterações de peso e tempos de cocção.” *DEMETRA: Alimentação, Nutrição & Saúde* 20 (2025), e84700. [DOI 10.12957/demetra.2025.84700](https://doi.org/10.12957/demetra.2025.84700); [publisher full text](https://www.e-publicacoes.uerj.br/demetra/article/view/84700).

Table 2 (English text, p. 11; Portuguese text, p. 11) reports the generic `Lentil` entry with no soaking and open-pot boiling: conversion index **2.72 ± 0.01**, average cooking time **33.00 ± 2.89 minutes**, and an al dente/soft texture. The adjacent red, black and green lentil rows are separate varieties and are not the selected evidence. The paper defines conversion index as cooked weight after draining divided by net raw weight.

For the preparation trials, the authors used 100 g raw/dry net weight. Unsoaked legumes received 1,000 mL filtered room-temperature water. No salt, oil, acid, seasoning or bicarbonate was added. Boiling used an uncovered pan over moderate heat; the clock ran from placing the pan on heat until the grains were fully cooked. The cooked sample was drained and weighed without broth. Each sample was cooked in duplicate or triplicate. These are published study conditions, not FoodPlan measurements.

## FoodPlan application and limits

The selected FoodPlan item is `cur_lentil_cucumber_salad`. It starts with 95 g dry lentils, simmers them until tender while keeping the grains intact, then drains and cools them before assembling cucumber, tomato and oil. The ingredient maps to generic raw USDA FDC 172420; neither that entry nor the recipe pins a lentil cultivar. The study's unspecified `Lentil` row is a closer category match than its separately measured red, black or green varieties.

The study's open moderate-heat boil and 1,000 mL-per-100 g ratio do not exactly match FoodPlan's low simmer with no fixed water ratio. Applying the reported mean is therefore an **approximate yield for the lentil component only**: 95 g × 2.72 = **258.4 g drained cooked lentils**. It is not a measurement of this recipe or a guarantee for a retail package.

## Independent published cross-check

The same Bognár report used elsewhere in the M2 review was downloaded again on 2026-12-06; its SHA-256 is `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`. This identifies the captured PDF bytes, not publisher authenticity or its underlying study data. Table 20 (PDF p. 31) separately lists dry lentils, boiled/stewed with salt and spice (`TP m.S`, cooking `a/c`), at **2.73 ± 0.06**, `n=6`. This independently supports a similar approximate yield for boiled dry lentils, although the Bognár preparation includes salt/spice and groups boiling with stewing. For 95 g input it gives **259.35 g**, 0.95 g above the primary study's 258.4 g nominal estimate. The app keeps the closer Dias et al. coefficient; this cross-check does not add a duplicate competing factor. The frozen row excerpt digest is `a8d9f41bd7d77c5ecba35f60011a7b21589a7a2f31285c5eb37f27685f6c92dd`.

Table 20 also lists **“Lentils, stew”** (`TP m.Z`, cooking `c`) at **2.81**, `n=1`, with no confidence interval. Because `m.Z` is a lentil dish cooked with ingredients from a common German recipe, that value is not an isolated lentil-component factor and its ingredient denominator is not specified for FoodPlan. It was reviewed and rejected for component transfer. The frozen row excerpt digest is `7754e447b934f27e3a0eeb445f7512691122fa6a9c586cb423b4a13c8ab40208`. Both Bognár rows and their locators are pinned in `M2BognarLentilYieldCrossCheck20261206Test`.

Do not use this factor to infer the full salad's cooked mass, cooked nutrient values, nutrient retention, oil uptake, finished serving weight or SKU-specific equivalence. FoodPlan's raw-input nutrition basis and unknown full-recipe finished yield remain unchanged. The evidence is pinned by `M2LentilBoilingYieldSource20261206Test` and embedded in the review for `cur_lentil_cucumber_salad`.

## Exact source/test validation

At source/test SHA `b78b2640735144bfc5efcea52161b9421ee5c20f`, `M2BognarLentilYieldCrossCheck20261206Test` and the domain/JVM suite passed in [Android CI #47671537176](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47671537176). The CI M2 documentary-method artifact [#15996834885](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47671537176/artifacts/15996834885) reports 150/150; this subgate does not close overall M2.
