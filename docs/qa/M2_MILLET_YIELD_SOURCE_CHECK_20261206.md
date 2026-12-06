# M2 source check · millet component yield · 2026-12-06

## Source and reported mass change

Anitha, Govindaraj and Kane-Potaka, “Balanced amino acid and higher micronutrients in millets complements legumes for improved human dietary nutrition,” *Cereal Chemistry* (2019), [DOI 10.1002/cche.10227](https://doi.org/10.1002/cche.10227). The open-access article is also available from the [ICRISAT repository PDF](https://oar.icrisat.org/11344/1/Anitha_et_al-2019-Cereal_Chemistry%20(1).pdf).

Section 2.4 says a 100 g pearl-millet portion was soaked for two hours, pressure-cooked for 15 minutes with two volumes of water, then weighed. The Results text reports that 100 g of soaked and pressure-cooked pearl millet produced 200 g of boiled millet, a 100% increase. This supports a study-method component ratio of `200 / 100 = 2.0` for the reported pearl millet sample and process.

## FoodPlan mapping and limits

FoodPlan's `millet` ingredient is USDA FoodData Central FDC 169702, “Millet, raw,” displayed as «Пшено сухое». The recipe `b5_beef_millet_tomato_bake` uses 75 g of this dry ingredient. Its first authored step rinses it, simmers it covered at one part millet to two parts water for about 25 minutes, and rests it covered for 10 minutes. That is an absorption-style home method, but the study soaked pearl millet for two hours and used a pressure cooker for 15 minutes. The FoodPlan source record does not pin the millet species or cultivar; the paper discusses pearl millet and names Dhanashakti and Proagro 9444 among its study varieties. Exact product and method equivalence are not established.

FoodPlan stores `2.0` as an **approximate component-yield analogue** for the 75 g millet input (`150 g` estimated cooked millet component). This value must not be read as an exact FDC 169702 result or a measured FoodPlan batch. It does not estimate the beef/tomato dish's finished mass, cooked K/P/F/C, nutrient retention, or SKU/allergen properties. The full dish's finished yield and the physical cooked yield remain **UNKNOWN**.

The local captured fact is 281 characters and has SHA-256 `940adeb4221bbde96c8a4b4bc2002d1b47c80fc384317f045be14fba7a3b73f4`:

> Anitha, Govindaraj & Kane-Potaka (2019), §2.4 reports 100 g of pearl millet soaked for 2 h, pressure-cooked for 15 min with two volumes of water, then weighed. The results state that this processing yielded 200 g boiled pearl millet from 100 g input, a 2.0 cooked/input mass ratio.

This digest protects the local factual summary, not the publisher HTML or the transferability to FoodPlan's generic millet ingredient and stovetop recipe.

## Regression checks

- The evidence is attached only to ingredient `millet`, recipe step 1, in the already reviewed M2 record for `b5_beef_millet_tomato_bake`.
- At 75 g dry input the calculator returns `150 g` as the approximate millet component only; beef has no factor and the full-recipe yield remains null.
- No measured `cookedYieldGrams`, cooked nutrient estimate, or SKU clearance is created. The documentary method review remains valid.
