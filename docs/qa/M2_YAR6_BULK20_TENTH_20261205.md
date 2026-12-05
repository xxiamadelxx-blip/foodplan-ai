# M2 YAR-6 tenth documentary batch — 5 December 2026

## State before exact CI

This candidate batch examined six of the 17 recipes still pending after the ninth batch. The Android domain record and tests now bind these candidates to exact recipe fingerprints, source-method excerpt hashes and independently recalculated raw-input K/P/F/C. **Do not add them to the M2 accepted total until the complete Android workflow passes on the exact pushed source/test SHA.** M2 remains open either way.

The six published recipe pages below were read directly on 5 December 2026. A captured excerpt is a concise factual paraphrase, not a copied full recipe. The runtime audit checks its SHA and exact recipe fingerprint; that local check does not authenticate the publisher's page.

| FoodPlan recipe | Published method checked | Adaptation recorded |
|---|---|---|
| `cur_chickpea_salad` | Gina Homolka, Skinnytaste, [Chickpea Salad with Cucumbers and Tomatoes](https://www.skinnytaste.com/chickpea-salad/) | Retains drained canned chickpeas, cucumber, tomato and no-cook bowl assembly. Omits red onion, parsley and lemon-juice dressing; removes the lemon input because the nutrient basis is a whole peeled lemon, not extracted juice. |
| `cur_chickpea_broccoli_skilet` | Laura B. Russell, *Brassicas*, method reprinted by NaturesPlus, [Broccoli and Chickpeas](https://naturesplus.com/blogs/recipes/broccoli-and-chickpeas) | Matches garlic warmed in oil, drained chickpeas, chopped broccoli, water and covered skillet steaming. Omits salt, pepper, lemon and tarragon; the recipe now uses the published skillet order. |
| `cur_chickpea_veg_patties` | Marinela Malcheva, Go Eat Green, [Easy Chickpea Patties](https://www.goeatgreen.com/easy-chickpea-patties/) | Matches mashed cooked chickpeas, shredded carrot, chopped onion, flour binding, hand-shaped patties and medium-heat pan-frying. Uses the source's wheat-flour substitution and omits aquafaba, herbs and spices. |
| `cur_lentil_cucumber_salad` | Sarah Rotavera, Making Thyme for Health, [Lentil Cucumber and Tomato Salad](https://www.makingthymeforhealth.com/garden-fresh-lentil-cucumber-tomato-salad/) | Matches simmered, drained and cooled lentils with chopped cucumber and tomato. Omits lemon, vinegar, herbs, onion and feta; removes the juice-only lemon input. |
| `cur_salmon_lentil_salad` | Caroline, Caroline's Cooking, [Poached Salmon Salad](https://www.carolinescooking.com/poached-salmon-salad/) | Changes FoodPlan's former oven method to the published gentle poach and cold lentil-salad assembly. Uses plain water and oil, omitting lemon, avocado and asparagus. Salmon is instructed to reach 63 °C at the thickest point under the separate [USDA FSIS temperature chart](https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart). |
| `b4_egg_cucumber_buckwheat_breakfast` | Emma Hatcher, She Can't Eat What, [Tangy Tomato and Egg Buckwheat Salad with Sour Cream Dressing](https://shecanteatwhat.substack.com/p/tangy-tomato-and-egg-buckwheat-salad) | Changes the FoodPlan recipe to a cold salad of cooked and cooled buckwheat, hard-boiled eggs, cucumber and dressing. Uses plain yogurt instead of sour cream and omits tomato, cornichons, spring onion, basil, olive oil and seasoning; removes juice-only lemon. |

## Nutrition and evidence limits

- Raw-input K/P/F/C is recalculated from ingredient weights and the pinned per-100 g records in `OfflineRecipes.kt`, citing the FDC IDs embedded in each review record. Dry lentils/buckwheat, drained canned chickpeas, raw produce/meat/fish, edible egg without shell and listed oil are kept on their explicit input bases.
- Values are not cooked-food measurements. Oil uptake, cooked nutrient retention, finished yield and package-specific composition remain unknown; published publisher nutrition and yield are not copied into FoodPlan.
- The recipe-method review does not certify allergens, cross-contact, retailer labels or SKU safety. No physical cooking trial is claimed.
- Recipe fingerprints, captured-method SHA values, raw arithmetic, pending queue and negative tamper cases are pinned by `M2PublishedMethodBulkTenth20261205Test`.

## Candidate outcomes

**Six proposed for documentary admission after exact CI:** `cur_chickpea_salad`, `cur_chickpea_broccoli_skilet`, `cur_chickpea_veg_patties`, `cur_lentil_cucumber_salad`, `cur_salmon_lentil_salad`, `b4_egg_cucumber_buckwheat_breakfast`.

**Remain pending:** `b4_beef_broccoli_patties`, `b4_cod_broccoli_yogurt_bake`, `b4_pork_potato_roast_lemon`, `b5_beef_millet_tomato_bake`, `cur_beef_zucchini_rice`, `cur_cottage_banana_bowl`, `cur_lemon_chicken_rice`, `cur_lemon_cod_millet_broccoli`, `cur_pork_buckwheat`, `cur_pork_millet_carrot_ragout`, `cur_turkey_potato_cheese_bake`.

**Exact pushed source/test SHA:** pending. **Android CI link and final disposition:** pending.
