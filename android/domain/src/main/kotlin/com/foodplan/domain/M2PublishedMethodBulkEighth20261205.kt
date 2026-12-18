package com.foodplan.domain

/**
 * Eighth YAR-6 source-review batch: 25 pending authored recipes examined,
 * 13 method reviews admitted and 12 left pending. This is documentary method
 * evidence and raw-edible-input arithmetic, not cooked nutrition, measured
 * yield, retail SKU allergen clearance, or physical cooking trials.
 */
object M2PublishedMethodBulkEighth20261205 {
    private const val reviewRecord =
        "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_YAR6_BULK25_EIGHTH_20261205.md"
    private const val fsisTemperatures =
        "https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart"

    private fun rawInputs(weights: String): String =
        "Independent raw-edible input arithmetic from pinned per-100 g nutrient values recorded in OfflineRecipes: $weights. K/P/F/C is the sum of ingredient grams × source per-100 g value ÷ 100. Dry grains are weighed dry; meat/fish and produce are raw edible input; oil is listed recipe mass, not measured uptake. Cooked retention, finished yield and retail SKU traces remain unknown."

    val reviews: Map<String, RecipeDocumentaryReview> = listOf(
        RecipeDocumentaryReview(
            recipeId = "cur_cod_rice_fishballs",
            recipeFingerprintSha256 = "01c9357860134e8d7db2d54f35ff1a9ec784ed788eac5450c299c3fb498d3d8e",
            publishedMethodSource = "https://www.tortelliniandco.com/en/grandmas-white-fish-balls-recipe/",
            methodSnapshotSha256 = "84ccfe5aae1c4dc37c315f338ea11da65df39055aed3093c56fd6a9026e1a069",
            methodSnapshotText = "Source-checked 2026-12-05. Tortellini&CO's white-fish-ball method cooks fish and rice separately, then binds them with egg, Parmesan, herbs and breadcrumbs, forms balls and pan-fries or bakes them. FoodPlan cooks Atlantic cod to 63 °C and rice until soft, combines flaked fish with cooked rice, onion, carrot and raw egg, shapes balls and fries them to 74 °C at the center; Parmesan, breadcrumbs and herbs are omitted.",
            methodApplicabilityNotes = "The publication supports a cooked-fish-and-rice egg-bound ball and its skillet finish. FoodPlan uses cod, adds onion and carrot, omits the publication's extra binders, and relies on cooked rice plus egg to hold the mixture. Fish reaches 63 °C before mixing and the egg-containing balls reach 74 °C; USDA FSIS guidance is linked here: $fsisTemperatures. Published nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw cod 215 g, dry rice 85 g, edible egg 55 g, onion 65 g, carrot 110 g, sunflower oil 7 g"),
            independentlyRecalculatedRawNutrition = Nutrition(658.398075, 49.088835, 15.120175, 85.4031775)
        ),
        RecipeDocumentaryReview(
            recipeId = "b5_cod_zucchini_roulades",
            recipeFingerprintSha256 = "ea6e6909ab46e082e52d295f23f81db6cb722dd0d42980a8d3ddbc8d31d74875",
            publishedMethodSource = "https://www.epicurious.com/recipes/food/views/zucchini-wrapped-fish-fillets-239249",
            methodSnapshotSha256 = "d00ceb9dcc1ce864fc3018796d8658d4d1b2618a3dde713b7da7234516dd6e47",
            methodSnapshotText = "Source-checked 2026-12-05. Epicurious shaves zucchini into ribbons, wraps the fish fillets, sets the seam down in an oiled skillet, covers and cooks without turning. FoodPlan wraps cod strips in zucchini ribbons and uses the same seam-down covered-skillet method until the thickest cod reaches 63 °C; boiled potato and garlic yogurt are served alongside, while basil and lemon are omitted.",
            methodApplicabilityNotes = "The published recipe is a direct zucchini-wrapped fish fillet skillet method. FoodPlan uses cod, adds a potato side and yogurt-garlic sauce, and omits the publisher's basil and lemon. The publication's cook time is not copied; fish reaches 63 °C per USDA FSIS guidance: $fsisTemperatures. No source nutrition, yield or SKU clearance is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw cod 210 g, zucchini 270 g, yogurt 70 g, garlic 6 g, potato 210 g, sunflower oil 7 g"),
            independentlyRecalculatedRawNutrition = Nutrition(459.32955, 44.142575, 11.75255, 50.08)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_cabbage_carrot_egg_nests",
            recipeFingerprintSha256 = "d95c35b2972b876d1097e216712669cf922b05e586516ac4a0ad5de353a1b22b",
            publishedMethodSource = "https://www.munchkintime.com/eggs-in-a-nest/",
            methodSnapshotSha256 = "d9e0102d2ca94136a880554e00b3f7f36023aca0eb2a504ab6116a711f12bacb",
            methodSnapshotText = "Source-checked 2026-12-05. Munchkin Time combines chopped cabbage and grated carrot with a binder egg, forms skillet nests, cracks additional eggs into the centers, covers the pan and cooks until set. FoodPlan now uses one egg to bind cabbage and carrot and one egg in each of two nests; it cooks covered on low heat until the whites and yolks are fully firm.",
            methodApplicabilityNotes = "The source directly supports the cabbage-carrot skillet nest and center-egg method. FoodPlan uses two center eggs plus one binder egg, omits extra seasoning and flips no nests so set yolks remain intact. This is a declared quantity adaptation; publisher nutrition, yield and timing are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw cabbage 170 g, edible egg 180 g, carrot 85 g, sunflower oil 7 g"),
            independentlyRecalculatedRawNutrition = Nutrition(407.55675, 24.744625, 25.51875, 20.723375)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_millet_apple_fritters",
            recipeFingerprintSha256 = "ca7f589e1f1a6bdd6da7af43df729d47620a2579b35cf447987d2f7fda418aee",
            publishedMethodSource = "https://www.tastingtable.com/687675/gluten-free-millet-fritters-recipe/",
            methodSnapshotSha256 = "cdc94b6b910a846f30ddd4a14b6066f81a8463a35ba0d137f6afe41db5098dbd",
            methodSnapshotText = "Source-checked 2026-12-05. Tasting Table's millet fritters cook and cool the millet, combine it with egg and a binder, rest the mixture, form patties and pan-fry them in batches. FoodPlan follows that cooked-cooled grain, egg-bound patty and skillet method with grated apple and wheat flour instead of the source's herbs, feta and breadcrumbs.",
            methodApplicabilityNotes = "The publication is adapted from Shauna James Ahern's cookbook and supports cooked millet fritters with a binder and pan-fry. FoodPlan adds apple and substitutes wheat flour for breadcrumbs; it does not claim gluten-free suitability, publisher timing, nutrition or yield. Its egg center is cooked until firm.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("dry millet 65 g, apple 135 g, edible egg 60 g, wheat flour 25 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(562.92, 17.954, 17.3735, 85.222)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_savory_oat_mushroom_flatbreads",
            recipeFingerprintSha256 = "3ff4d26ad00e71911a1533a9feb9a0259d441ec79ef3c1b37809c830ba4975a7",
            publishedMethodSource = "https://www.alive.com/recipe/savoury-pancakes-with-wild-mushrooms-and-grains/",
            methodSnapshotSha256 = "0a8e0503773031151731eddf25190f4c4aeeaec6b9165396ceb69a9c2f08a5a3",
            methodSnapshotText = "Source-checked 2026-12-05. alive magazine's savory pancake method sautés mushrooms with garlic and oil, mixes eggs with flour, cooked grains and cheese, folds in mushrooms, then portions and pan-fries the batter on both sides. FoodPlan grinds dry oats for its batter, adds egg and cheese with cooked mushrooms, rests the mixture briefly, shapes small flatbreads and pan-fries them; lemon is omitted.",
            methodApplicabilityNotes = "The published recipe is a grain-and-egg savory pancake with sautéed mushrooms and cheese. FoodPlan uses ground oats instead of flour and a separately cooked grain, omits garlic and lemon, and uses a smaller ingredient set. No source cooking time, nutrition or yield is transferred; egg is cooked through in the skillet.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("dry oats 70 g, edible egg 60 g, mushroom 125 g, cheese 40 g, sunflower oil 7 g"),
            independentlyRecalculatedRawNutrition = Nutrition(582.88, 30.4835, 28.941, 52.929)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_lentil_pepper_millet_stuff",
            recipeFingerprintSha256 = "9b5c737558d0ab8b5a3561131289d96bcacbaf84993a310e7446ed6b8f9a6134",
            publishedMethodSource = "https://showmemovegan.com/vegan-stuffed-peppers/",
            methodSnapshotSha256 = "33ad7741d9e80294e2fb44ef7750bad37bd8c5bba714c60331aa6d59a2099ee7",
            methodSnapshotText = "Source-checked 2026-12-05. Show Me MO Vegan fully cooks lentils and millet, combines them with sautéed vegetables, stuffs halved peppers and bakes the filled peppers at 375 °F. FoodPlan separately cooks lentils and millet, mixes them with tomato and onion, fills pepper halves and bakes at 190 °C until the peppers are tender and the filling is hot.",
            methodApplicabilityNotes = "The publication supports the lentil-millet filling, halved pepper and oven-bake sequence. FoodPlan uses a smaller tomato-onion filling and omits the source's other vegetables and seasoning; the quantities were reduced to fit the pepper portions. Source timing, nutrition and yield are not claimed.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("bell pepper 260 g, dry lentils 45 g, dry millet 35 g, tomato 110 g, onion 40 g, sunflower oil 5 g"),
            independentlyRecalculatedRawNutrition = Nutrition(438.3, 18.9225, 7.994, 77.698)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_cabbage_lentil_lazy_rolls",
            recipeFingerprintSha256 = "2b1c0a0820825c2e9ec7842c715d6e8f297c0ab9a0e60e77fc427667bc005337",
            publishedMethodSource = "https://savouritall.com/2021/03/30/lazy-vegan-cabbage-rolls/",
            methodSnapshotSha256 = "a507bd3cbfa89a2603d1f060fbe720102cd147255e5d02ebd654c954357fac05",
            methodSnapshotText = "Source-checked 2026-12-05. Savour It All simmers dry brown rice in tomato sauce, adds cabbage and canned lentils near the end, and cooks until the rice is done. FoodPlan cooks lentils separately, simmers dry white rice in a fresh tomato-onion base, then adds shredded cabbage and cooked lentils and continues until the cabbage is tender.",
            methodApplicabilityNotes = "The publication supports a one-pot tomato-rice cabbage-roll filling finished with lentils. FoodPlan uses separately cooked lentils, white rice, fresh tomato and no vegan mince; the dry rice is cooked fully before cabbage and lentils are added. Published timing, nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("cabbage 240 g, dry lentils 85 g, dry rice 45 g, tomato 180 g, onion 65 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(665.16325, 28.7089825, 10.33685, 118.3824175)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_yogurt_berries_oat",
            recipeFingerprintSha256 = "37f1dfe0f3932df711e73b6084d36febb072c3954ed47027177628f57349346e",
            publishedMethodSource = "https://emmasnutrition.com/breakfast-berry-bowl/",
            methodSnapshotSha256 = "56a2dcf56621f4bb28296e082fbe0e5fd7828896b693b6159f654748da92bff2",
            methodSnapshotText = "Source-checked 2026-12-05. Emma's Nutrition mixes oats with yogurt or kefir and berries and allows the mixture to soak overnight. FoodPlan mixes oats into plain yogurt until they soften, then tops the bowl with thawed berries; seeds and kefir are omitted.",
            methodApplicabilityNotes = "The source directly supports the no-cook oats, cultured dairy and berry breakfast bowl. FoodPlan uses plain yogurt, does not require overnight soaking and omits optional seeds; ingredient quantities, nutrient values and yield are FoodPlan-specific.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("plain yogurt 220 g, dry oats 35 g, frozen unsweetened strawberries 100 g"),
            independentlyRecalculatedRawNutrition = Nutrition(301.85, 12.6665, 9.542, 43.077)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_salmon_fishcakes",
            recipeFingerprintSha256 = "a8fd1ee8160c1d762dc61c853cbb257b22ec0af2ac30597759fcf32999607a69",
            publishedMethodSource = "https://www.bbc.co.uk/food/recipes/salmon_potato_and_pea_62780",
            methodSnapshotSha256 = "e7e5d54501a18416bb7302fcfcb476c6e595c60985ed957b78dbdee5431c5e49",
            methodSnapshotText = "Source-checked 2026-12-05. BBC Food boils potatoes and peas, mashes and steam-dries them, folds in tinned salmon, binds the mixture with egg, flour and breadcrumbs, chills the cakes and pan-fries them. FoodPlan cooks fresh salmon to 63 °C, combines it with mashed potato, egg and flour, chills and fries the cakes to 74 °C at the center; peas and breadcrumbs are omitted and cucumber-yogurt is served alongside.",
            methodApplicabilityNotes = "The source supports the salmon-potato cake structure, binder, chilling and skillet finish. FoodPlan uses fresh salmon cooked separately to 63 °C and cooks the egg-containing cakes to 74 °C, with no peas or breadcrumbs and a smaller portion with cucumber-yogurt sauce. Both center-temperature limits follow USDA FSIS guidance: $fsisTemperatures. Source nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw salmon 150 g, potato 180 g, edible egg 55 g, wheat flour 20 g, cucumber 100 g, yogurt 60 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(708.8185, 46.095125, 35.7725, 52.6785)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_cod_potato_tray",
            recipeFingerprintSha256 = "b79890fa545300eae21f337c5e94b220d60e667f18fbdb716c2d9f945158ed98",
            publishedMethodSource = "https://www.bbc.co.uk/food/recipes/cod_with_pesto_roast_14470",
            methodSnapshotSha256 = "fecf2c42fc52f9dd4985e7a13ba5deb565245fc5452c49638383dcac8c46f6ad",
            methodSnapshotText = "Source-checked 2026-12-05. BBC Food roasts a covered potato-and-pepper vegetable base first, then places cod and pesto on top and finishes the tray uncovered. FoodPlan starts the potatoes, adds zucchini and then cod, and returns the tray to the oven until the vegetables are soft and the thickest cod reaches 63 °C; pepper, pesto and lemon are omitted.",
            methodApplicabilityNotes = "The publication supports staged tray-baking with the longer-cooking potato base before cod is added. FoodPlan uses zucchini instead of pepper, no pesto and no lemon; its fish safety endpoint follows USDA FSIS guidance: $fsisTemperatures. Source cooking time, nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw cod 210 g, potato 280 g, zucchini 180 g, sunflower oil 12 g"),
            independentlyRecalculatedRawNutrition = Nutrition(490.84955, 41.662375, 14.22975, 54.57)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_salmon_broccoli_tray",
            recipeFingerprintSha256 = "3c0bab5a2763201f91961550f31db01f3af4c954f04112f77284a55cad24314d",
            publishedMethodSource = "https://www.bbcgoodfood.com/recipes/oriental-salmon-broccoli-traybake",
            methodSnapshotSha256 = "ad46fac77cc2ba788de5012419d5097b440441e77ac5cdb89b85e31d8134f230",
            methodSnapshotText = "Source-checked 2026-12-05. BBC Good Food roasts salmon in a tray with broccoli around it, then adds soy sauce for the final stage; the published version uses lemon and cooks the fish briefly. FoodPlan starts potato wedges first, then adds broccoli and salmon and continues until vegetables are tender and the thickest salmon reaches 63 °C; soy sauce and lemon are omitted.",
            methodApplicabilityNotes = "The source supports a salmon-and-broccoli tray bake. FoodPlan adds potato and uses a staged bake to account for its longer cooking time; it does not adopt the publisher's soy sauce, lemon, timing or serving nutrition. Fish reaches 63 °C under USDA FSIS guidance: $fsisTemperatures.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw Atlantic salmon 180 g, broccoli 240 g, potato 200 g, sunflower oil 10 g"),
            independentlyRecalculatedRawNutrition = Nutrition(674.3292, 46.84175, 34.594, 50.076)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_greek_salad",
            recipeFingerprintSha256 = "e11fee5caf4c1b211eceaadfa652444037779bb012b3c54dd864c89b096a900b",
            publishedMethodSource = "https://www.seriouseats.com/the-best-greek-salad-tomato-feta-summer-recipe",
            methodSnapshotSha256 = "351ef776e1ef85e9b7974c6db92077e7296c82acf8c743b73ec915405b6f356d",
            methodSnapshotText = "Source-checked 2026-12-05. Serious Eats dresses ripe tomato and cucumber with oil, quickly pickles onion in vinegar, and places slabs of feta on top of the raw vegetables. FoodPlan keeps a raw tomato-cucumber base with bell pepper and oil, then places Gouda slices over it; onion, vinegar, olives and feta are omitted.",
            methodApplicabilityNotes = "The source confirms the uncooked tomato-cucumber salad, oil dressing and cheese-on-top assembly method. FoodPlan omits the Greek salad's onion, vinegar and olives and substitutes Gouda for feta, so it is only a method adaptation for a raw vegetable-and-cheese salad, not an exact Greek salad or ingredient match. No source nutrition or yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("tomato 220 g, cucumber 180 g, bell pepper 110 g, Gouda-style cheese 75 g, sunflower oil 12 g"),
            independentlyRecalculatedRawNutrition = Nutrition(469.9135, 22.855, 33.6695, 22.1705)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_cod_fish_soup",
            recipeFingerprintSha256 = "74f75b3c351c90baefea4372e16c842492fa7072862a91687842ca73d6ea6d82",
            publishedMethodSource = "https://www.womansday.com/food-recipes/food-drinks/recipes/a10971/fish-potato-stew-recipe-122287/",
            methodSnapshotSha256 = "92d0b03a4baa622b0a0ce31f0284444110d057b6344702aa0519c7ef5efcd2a5",
            methodSnapshotText = "Source-checked 2026-12-05. Woman's Day Kitchen sautés onion and carrot in oil, adds potato and broth and simmers until tender, then adds tomato and cod near the end. FoodPlan sautés onion and carrot, adds potato and water, and simmers cod last until the thickest pieces reach 63 °C; broth, tomato and additional aromatics are omitted.",
            methodApplicabilityNotes = "The publication supports the fish-and-potato stew order: sauté aromatics, simmer potato in liquid and add cod near the end. FoodPlan uses water rather than stock, omits tomato and added aromatics, and keeps fish at 63 °C under USDA FSIS guidance: $fsisTemperatures. Published time, nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw cod 210 g, potato 230 g, carrot 110 g, onion 75 g, sunflower oil 6 g"),
            independentlyRecalculatedRawNutrition = Nutrition(443.80955, 40.307375, 7.94775, 57.77)
        )
    ).associateBy { it.recipeId }
}
