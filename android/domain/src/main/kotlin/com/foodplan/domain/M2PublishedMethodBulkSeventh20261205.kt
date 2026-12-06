package com.foodplan.domain

/**
 * Seventh YAR-6 source-review batch: 25 pending authored recipes examined,
 * 14 method reviews admitted and 11 left pending. This is documentary evidence
 * and raw-edible-input arithmetic, not cooked nutrition, finished yield, SKU
 * allergen clearance, or physical cooking trials.
 */
object M2PublishedMethodBulkSeventh20261205 {
    private const val reviewRecord =
        "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_YAR6_BULK25_20261205.md"
    private const val fsisTemperatures =
        "https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart"

    private fun rawInputs(weights: String): String =
        "Independent raw-edible input arithmetic from pinned per-100 g nutrient values recorded in OfflineRecipes: $weights. K/P/F/C is the sum of ingredient grams × source per-100 g value ÷ 100. Dry grains are weighed dry; meat/fish and produce are raw edible input; oil is listed recipe mass, not measured uptake. Cooked retention, finished yield and retail SKU traces remain unknown."

    val reviews: Map<String, RecipeDocumentaryReview> = listOf(
        RecipeDocumentaryReview(
            recipeId = "cur_beef_cabbage_shchi",
            recipeFingerprintSha256 = "b7142d7b8b99f71ffa38dc4f49a2fadb87b2ec0de3368ae7ef5903a7c5abc0f4",
            publishedMethodSource = "https://thatswhatshehad.com/shchi-russian-cabbage-soup/",
            methodSnapshotSha256 = "66bc60ce2f1bb7060cabbde7b8e6843bc1df485b9727a1e2bab219ac240abeaf",
            methodSnapshotText = "Source-checked 2026-12-05. Yulia Dyukova's fresh-cabbage shchi method simmers beef for broth, sautés onion and grated carrot in sunflower oil, then cooks potato and cabbage in the beef broth. FoodPlan now uses the same broth and obzharka sequence, with smaller portions and no tomato paste, tomato puree, celery or lemon.",
            methodApplicabilityNotes = "The source describes a longer beef-chuck broth and adds tomato products and aromatics. FoodPlan uses small raw beef pieces and a shorter recipe schedule; the captured match is the beef broth, onion-carrot oil sauté, fresh cabbage and potato sequence, not source timing or flavor equivalence.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("beef 170 g, cabbage 230 g, potato 160 g, carrot 75 g, onion 65 g, sunflower oil 6 g"),
            independentlyRecalculatedRawNutrition = Nutrition(558.57325, 43.827375, 17.60525, 55.922625),
            publishedCookingFactors = listOf(
                PublishedCookingFactorEvidence(
                    ingredientId = "onion",
                    coveredRecipeStepNumbers = setOf(3),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 0.83,
                    sourceReference = "https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
                    sourceRecordLocator = "Bognár (2002), Table 17, PDF p. 28, row ‘Onion, transparent, roasted’; docs/qa/M2_ONION_PAN_FRY_MASS_YIELD_SOURCE_CHECK_20261206.md",
                    ingredientState = "fresh/raw onion (USDA FDC 170000)",
                    cookingMethod = "Pan-fry onion with grated carrot in sunflower oil until soft, then add to soup",
                    applicabilityNotes = "Limited approximate component-only analogue: uses the ‘Onion, transparent, roasted’ FR m.F, pan-fry row, which includes fat uptake. FoodPlan pan-fries onion with carrot in 6 g sunflower oil until soft; the source's transparent endpoint and common German recipe are not an exact match, and the n=3 source does not measure FoodPlan's oil uptake. The factor applies only to onion in step 3; no whole-soup yield or cooked nutrition is inferred.",
                    sourceFactSnapshot = "Bognár (2002), Table 17 PDF page 28: Onion, transparent, roasted; raw state FR m.F; cooking code d; edible-part yield 0.83 ± 0.02; n=3. Legend: FR=fresh/raw; m.F=with ingredients and fat uptake, common German recipe; d=pan-frying.",
                    sourceFactSha256 = "ba3cb290384006c5b1bc5fc904f668759533b89311a468bdd88d6eb60458854c",
                    sourceNumericValue = 0.83,
                    sourceNumericUnit = PublishedCookingFactorUnit.RATIO
                )
            )
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_beef_mushroom_yogurt_buckwheat",
            recipeFingerprintSha256 = "3b3add5ce396c4cbb77fb0c2cd88c1839d60a7ecb2e6861e3111024348e52ba8",
            publishedMethodSource = "https://www.pbs.org/food/recipes/beef-stroganoff-2",
            methodSnapshotSha256 = "847183e2acbaff3924cf9df3a92d19bbd7ae0a1a38a922a2586f8d590b5c2e6e",
            methodSnapshotText = "Source-checked 2026-12-05. PBS Food's beef stroganoff cooks buckwheat separately, sautéing beef and onion before mushrooms, stock and cream; sour cream finishes the sauce. FoodPlan preserves the separately cooked buckwheat and beef-mushroom skillet method, replaces cream/sour cream with yogurt and omits flour, stock and pasta.",
            methodApplicabilityNotes = "The publication uses tenderloin, portabella mushrooms, flour, cream, stock and a buckwheat-pasta side. FoodPlan uses lean beef strips, champignons and plain yogurt, with no flour or stock; the source supports the separate grain and beef-mushroom sauce method, not its macros or timing.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("beef 175 g, mushroom 150 g, yogurt 80 g, onion 65 g, buckwheat 75 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(698.77, 54.9335, 24.215, 70.9015)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_rice_pear_pudding",
            recipeFingerprintSha256 = "6cae94b4663827f2c5a039622d6207246a48797bf2eca3526afb90bb0face440",
            publishedMethodSource = "https://www.womensweeklyfood.com.au/recipe/baking/rice-custard-with-caramelised-pears-26618/",
            methodSnapshotSha256 = "c5cda4dfd7eb6c40b637ce2670ee34efc29210570a3a784f40bef91e90f7dfd2",
            methodSnapshotText = "Source-checked 2026-12-05. Australian Women's Weekly combines cooked rice with an egg-and-milk custard and bakes it in a water bath; pears are baked separately. FoodPlan cooks the dry rice in milk and water first, then adds egg and pear and bakes the mixture in one dish. This is a declared baked rice-custard adaptation, not a transfer of publisher nutrition or yield.",
            methodApplicabilityNotes = "The published recipe uses cooked rice, a water bath and separately roasted pear halves. FoodPlan cooks dry rice in milk/water, mixes in egg and fresh diced pear, and bakes as one pudding; its authored method specifies a 74 °C center. The source supports baked rice custard, not identical sequence, time or yield.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("dry rice 65 g, whole milk 200 g, pear 145 g, edible egg 60 g"),
            independentlyRecalculatedRawNutrition = Nutrition(533.267135, 18.7683775, 13.725835, 83.7522775)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_tomato_baked_eggs_cheese",
            recipeFingerprintSha256 = "7f63cdb6376bd66b9a7788cc3671f1f155e82ba7dd214a31a012067408901e8e",
            publishedMethodSource = "https://www.bbcgoodfood.com/recipes/tomato-baked-eggs",
            methodSnapshotSha256 = "4db1dd1f83e213978b85ad1459e0003bda36a763f5626278e331177d4bd54033",
            methodSnapshotText = "Source-checked 2026-12-05. BBC Good Food roasts tomato wedges with oil until softened, makes spaces for eggs, then covers and bakes until set. FoodPlan now pre-bakes its tomato and bell-pepper base, adds eggs and Gouda for the final covered stage, and requires a 74 °C center.",
            methodApplicabilityNotes = "The BBC recipe seasons tomato wedges and bakes them for longer before adding eggs. FoodPlan adds bell pepper and Gouda, scales the vegetable bed down, and uses a shorter staged bake; the authored 74 °C center requirement remains explicit. No publisher nutrition or yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("edible egg 125 g, tomato 180 g, Gouda 60 g, red bell pepper 90 g, sunflower oil 7 g"),
            independentlyRecalculatedRawNutrition = Nutrition(510.03, 32.939, 36.544, 14.961)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_turkey_stuffed_peppers",
            recipeFingerprintSha256 = "95403775d1bce8f6edfedef5b2dbb41529529d5fb1d62430b9e42421440d8941",
            publishedMethodSource = "https://recipes.heart.org/en/recipes/stuffed-peppers",
            methodSnapshotSha256 = "a03acea709ebf7b26a62406046211a2c125f2e85521e0827ca8a30f7e6e14fb4",
            methodSnapshotText = "Source-checked 2026-12-05. American Heart Association's turkey-stuffed peppers fully cooks the rice, browns ground turkey with aromatics, fills peppers with the mixture and bakes them with tomato sauce. FoodPlan now cooks its rice fully, browns finely chopped turkey breast to 74 °C, adds tomato and bakes covered.",
            methodApplicabilityNotes = "The publication uses ground turkey, brown rice and tomato sauce; FoodPlan finely chops raw turkey breast, uses white rice and fresh tomatoes, and browns the turkey before stuffing. The recipe now requires 74 °C poultry center temperature per USDA FSIS guidance ($fsisTemperatures). Neither source certifies a retail SKU.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw turkey breast 180 g, red bell pepper 230 g, dry rice 70 g, onion 55 g, tomato 170 g, sunflower oil 10 g"),
            independentlyRecalculatedRawNutrition = Nutrition(657.0935, 51.893195, 14.4721, 82.090205)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_chickpea_roasted_carrot_pepper",
            recipeFingerprintSha256 = "01035077e6ff3fdec7fcb00e3e6014c1284e090f572678bc89717f341cbb8cc7",
            publishedMethodSource = "https://drmasley.com/roasted-chickpeas-bell-pepper-and-cauliflower-with-a-lemon-yogurt-sauce/",
            methodSnapshotSha256 = "5b5190c9cb208f11d0e4e1730e0da72270a13c581eb6ffea5e857c7892a5f6ed",
            methodSnapshotText = "Source-checked 2026-12-05. Dr Steven Masley's method tosses drained chickpeas, bell peppers and cauliflower with oil and spices, roasts the mixture, and serves it with a lemon-yogurt sauce. FoodPlan now roasts drained chickpeas with carrot and bell pepper and serves plain yogurt; it omits cauliflower, onion, lemon and spices.",
            methodApplicabilityNotes = "FoodPlan replaces cauliflower with carrot and omits onion, curry spices and lemon; the recipe now roasts drained chickpeas with the vegetables, following the source's tray-roast sequence, and serves plain yogurt on the side. Source time and yield are not claimed for this smaller ingredient mix.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("drained canned chickpeas 190 g, carrot 180 g, red bell pepper 140 g, yogurt 85 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(496.87, 19.4045, 16.8775, 72.454)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_banana_cottage_oven_pancakes",
            recipeFingerprintSha256 = "45f53535ca289272fbf5eef3dd922ae838f957c46412e4e5c75f90a667af47ef",
            publishedMethodSource = "https://www.rednumberone.com/syrniki-baked/",
            methodSnapshotSha256 = "e7e322d3a2d0c67e8925a5eaeac34221be1ada58be187c239f1ab91b166d4487",
            methodSnapshotText = "Source-checked 2026-12-05. RedNumberONE bakes cottage-cheese syrniki with egg and flour in small cups at 180 °C; mashed banana is an optional addition. FoodPlan uses banana and oats instead of flour, shapes small portions on parchment and bakes them. The source supports the baked curd-and-banana cake method, not exact shape or timing.",
            methodApplicabilityNotes = "The published Russian-style baked syrniki rest their cottage cheese, egg, flour and optional banana mixture before baking in small silicone cups. FoodPlan replaces flour with ground oats, forms flatter parchment portions, and serves yogurt separately; it uses a similar baked curd-and-banana mixture without claiming the same texture or cook time.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("cottage cheese 165 g, banana 125 g, edible egg 55 g, dry oats 40 g, yogurt 45 g"),
            independentlyRecalculatedRawNutrition = Nutrition(568.6, 41.404, 18.211, 63.205)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_turkey_millet_cabbage_soup",
            recipeFingerprintSha256 = "d279e2befc3c8f3b1cd31177180da007571fe7d989fff4b9b80be7113e5f98f4",
            publishedMethodSource = "https://alittlelunch.com/5591-cabbage-soup-with-fresh-cabbage.html",
            methodSnapshotSha256 = "169a134d4ecd8ffda968513e773b4cf696b75dbed691ce80fbb7872354481b56",
            methodSnapshotText = "Source-checked 2026-12-05. A Little Lunch's kapustnyak cooks turkey in water until done, then adds potato, fresh cabbage and millet; carrot and onion are sautéed before joining the soup. FoodPlan uses diced turkey and omits potato and fresh herbs, follows the same broth/cabbage/millet sequence, and now specifies a 74 °C turkey center per USDA FSIS guidance.",
            methodApplicabilityNotes = "The source's family recipe uses turkey fillet, potato, fresh cabbage and millet, with a carrot-onion sauté. FoodPlan omits potato/herbs and dices turkey before simmering; 74 °C poultry guidance comes from USDA FSIS ($fsisTemperatures), not the recipe publisher. Source includes no weighed finished yield and none is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw turkey breast 160 g, dry millet 75 g, cabbage 175 g, carrot 95 g, onion 55 g"),
            independentlyRecalculatedRawNutrition = Nutrition(581.848125, 49.2916875, 6.214125, 80.2710625)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_cod_stuffed_tomatoes",
            recipeFingerprintSha256 = "97da4e359513529b144ce29ce9cd85fd3e1ad11d140b8b392d489458df113f0a",
            publishedMethodSource = "https://www.gzrecipes.com/en/loscrignodelbuongusto/cod-and-rice-stuffed-tomatoes/",
            methodSnapshotSha256 = "3b158d92d196401a6fed7f7d194e9db3aa1a3ade84c18b076ecf5cdcd8f8dcbe",
            methodSnapshotText = "Source-checked 2026-12-05. Loscrignodelbuongusto's cod-and-rice tomatoes hollow firm tomatoes, prepare a rice and cod filling, stuff the tomatoes and bake them covered before browning uncovered. FoodPlan fully cooks its rice before mixing it with raw chopped cod, onion and tomato pulp, bakes covered to at least 63 °C at the fish center, then removes the lids to brown. Herbs, garlic and parboiled rice from the source are omitted.",
            methodApplicabilityNotes = "The publication directly covers cod-and-rice filling in hollowed tomatoes, with covered oven cooking followed by an uncovered finish. FoodPlan cooks rice fully before mixing, adds onion and uses fresh tomato pulp; 63 °C fish guidance comes from USDA FSIS ($fsisTemperatures), not the recipe publisher. It does not transfer the source's serving nutrition, time or yield.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw cod 200 g, tomato 260 g, dry rice 70 g, onion 50 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(520.5845, 39.902695, 10.6281, 71.003205)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_tofu_mushroom_millet_soup",
            recipeFingerprintSha256 = "c981fdec2133d4d9722c87387154ad3c068fdbcf2536666766717379f2ca89da",
            publishedMethodSource = "https://wearechiyo.com/blogs/recipes/adzuki-millet-shiitake-tofu-soup",
            methodSnapshotSha256 = "ea4dd670fed8895c069705a04aa1c05ee521903bae222b2b6ce595df631fa872",
            methodSnapshotText = "Source-checked 2026-12-05. Chiyo's adzuki-millet soup cooks millet in broth and adds rehydrated shiitake, tofu and separately cooked beans after the grain softens. FoodPlan uses fresh mushrooms, carrots and onion, sautés them first, cooks millet in the soup and adds tofu at the end; beans and broth are omitted.",
            methodApplicabilityNotes = "The publication supports a millet soup finished with tofu and mushrooms, but uses rehydrated dried shiitake, cooked adzuki beans and vegetable broth. FoodPlan uses fresh champignons and water, adds carrots/onion and sautés mushrooms before simmering; no bean nutrition or published timing is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("tofu 165 g, mushroom 185 g, dry millet 65 g, carrot 110 g, onion 65 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(556.92, 29.5335, 18.5815, 74.695)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_tofu_cabbage_rolls",
            recipeFingerprintSha256 = "559d97487240f03c1574c51e644534523db3664d041d309ba0af68de8bc8f64b",
            publishedMethodSource = "https://www.redgoldtomatoes.com/redgoldtomatoes/recipe/tofu-cabbage-rolls-in-tomato-stew/",
            methodSnapshotSha256 = "25476111ac5f6e7daca9904ea5eac81657c8537fbaf270a43f8a9d7d95e10526",
            methodSnapshotText = "Source-checked 2026-12-05. Red Gold's tofu cabbage rolls blanch cabbage leaves, mix tofu with cooked rice and vegetables, wrap the filling and simmer rolls in tomato stew. FoodPlan uses tofu and carrot without rice, wraps blanched leaves and braises them with chopped fresh tomato; it omits eggs and branded sauces.",
            methodApplicabilityNotes = "The published method is a direct tofu-stuffed cabbage roll simmered in tomato stew. FoodPlan omits cooked rice, egg, mushroom and sauces, uses a simple tofu-carrot filling and fresh tomato, and braises on the stovetop instead of the publisher's fuller sauce; no branded product or cooked macro values are transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("tofu 205 g, cabbage 235 g, carrot 115 g, tomato 155 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(379.524625, 23.2244375, 17.669125, 37.8908125)
        ),
        RecipeDocumentaryReview(
            recipeId = "b5_chicken_pepper_skewers",
            recipeFingerprintSha256 = "407fbe4b0baf9e1dc6ca4e95fb57cb79e4d72f469376c1734a78d7cd53f38b7f",
            publishedMethodSource = "https://uk.bensoriginal.com/rice-recipes/chicken-and-pepper-skewers",
            methodSnapshotSha256 = "b9aacbbbf9f49eb1291ddcf5221bc5dda9947a8da70d346bb3d630866cb02b2b",
            methodSnapshotText = "Source-checked 2026-12-05. Ben's Original threads seasoned chicken and bell pepper onto skewers, griddles them while turning, and serves with cooked rice. FoodPlan adds a yogurt marinade, uses white rice boiled in a pot and cooks the skewers on a griddle pan until chicken reaches 74 °C; it omits peppers of the second color and seasonings.",
            methodApplicabilityNotes = "The publisher uses oil and seasoning on chicken chunks, alternating red/green bell pepper on skewers, griddling and serving with microwave rice. FoodPlan keeps its plain yogurt marinade and one pepper color, but now uses the same griddle-skewer sequence; poultry must reach 74 °C per USDA FSIS guidance ($fsisTemperatures). The recipe's prior lemon juice ingredient was removed so its listed nutrient basis matches the actual inputs.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw chicken breast 205 g, red bell pepper 210 g, dry rice 80 g, yogurt 85 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(681.5037, 56.83583, 16.1836, 80.87452)
        ),
        RecipeDocumentaryReview(
            recipeId = "b5_salmon_stuffed_peppers",
            recipeFingerprintSha256 = "5fc0de5470bce719683f4c7a19dd0ac725726ba65416de65d8194ae549ad4d6a",
            publishedMethodSource = "https://www.tasteofhome.com/recipes/salmon-stuffed-peppers/",
            methodSnapshotSha256 = "3471a38e6b3dac0c9b0157bd735e5bc16eb8b233c8e3e2647330e49c8d9336ee",
            methodSnapshotText = "Source-checked 2026-12-05. Taste of Home's test-kitchen-approved salmon peppers parboil peppers, broil salmon, flake it into hot rice with sauce and cheese, then bake the stuffed peppers. FoodPlan now pre-cooks its salmon to 63 °C, fully cooks rice, blanches pepper halves, fills them with salmon, tomato and Gouda and bakes until hot.",
            methodApplicabilityNotes = "The published recipe was tested by Taste of Home's test kitchen and uses cooked rice, broiled salmon, parboiled peppers, tartar sauce, sour cream and Parmesan. FoodPlan omits these sauces, uses fresh tomato/Gouda and now precooks salmon to 63 °C per USDA FSIS guidance ($fsisTemperatures) before stuffing; source time, portions and macros are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("red bell pepper 270 g, raw salmon 185 g, dry rice 70 g, Gouda 45 g, tomato 135 g, sunflower oil 7 g"),
            independentlyRecalculatedRawNutrition = Nutrition(932.6674, 57.6008825, 45.4046, 78.750705)
        ),
        RecipeDocumentaryReview(
            recipeId = "b5_tofu_broccoli_oat_cutlets",
            recipeFingerprintSha256 = "1a501d35be616e1af4b8c27259e21ae053babc1b608cacf58a7dbbfb773c4e92",
            publishedMethodSource = "https://healthyplanbyann.com/vegetarian-broccoli-cutlets/",
            methodSnapshotSha256 = "2ec838a448b573751998521e653c84167aafe5fc593bee665cae37c2428219f0",
            methodSnapshotText = "Source-checked 2026-12-05. Anna Lewandowska's broccoli cutlets boil broccoli, mash it with tofu, combine dry and soaked oats, rest the mixture, form patties and pan-fry them. FoodPlan now follows that binder and pan-frying sequence, adding grated carrot while omitting seeds, garlic and lemon.",
            methodApplicabilityNotes = "FoodPlan uses the published broccoli-tofu-oat patty structure and the source's two-part dry/soaked-oat binder and pan-frying sequence, with grated carrot instead of sunflower seeds and no garlic or lemon. FoodPlan uses different weights; source nutrition and cooking time are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("tofu 210 g, broccoli 180 g, dry oats 55 g, carrot 105 g, sunflower oil 10 g"),
            independentlyRecalculatedRawNutrition = Nutrition(561.3, 31.819, 23.207, 64.601)
        )
    ).associateBy { it.recipeId }
}
