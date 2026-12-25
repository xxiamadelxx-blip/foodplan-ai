package com.foodplan.domain

/** Ninth YAR-6 batch: 20 pending authored recipes examined; 15 matched to
 * applicable published methods and five remain pending with explicit reasons. */
object M2PublishedMethodBulkNinth20261205 {
    private const val reviewRecord =
        "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_YAR6_BULK20_NINTH_20261205.md"
    private const val fsisTemperatures =
        "https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart"

    private fun rawInputs(weights: String): String =
        "Independent raw-edible input arithmetic from pinned per-100 g values recorded in OfflineRecipes: $weights. K/P/F/C is Σ(ingredient grams × source value ÷ 100). Dry grains and lentils are dry input; meat and fish are raw edible input; canned chickpeas are drained input; listed oil is not measured uptake. Cooked retention and finished yield remain unknown."

    val reviews: Map<String, RecipeDocumentaryReview> = listOf(
        RecipeDocumentaryReview(
            recipeId = "b4_lentil_zucchini_cakes",
            recipeFingerprintSha256 = "2b346797e310391aeff55767dd5d3ee494dbc91b7e4784769bcdac2447560362",
            publishedMethodSource = "https://talkingmeals.com/easiest-lentils-zucchini-cakes-recipe/",
            methodSnapshotSha256 = "4402df55903023badd8d0969be650c6d8f748d3f381db30a86622f7db43de33b",
            methodSnapshotText = "Source-checked 2026-12-05. Talking Meals cooks lentils until tender, partly mashes them, squeezes moisture from grated zucchini, mixes the vegetables with flour and egg, shapes cakes, then pan-fries them on both sides. FoodPlan starts with 95 g dry lentils, drains them, mashes some, combines with squeezed zucchini and flour without egg or Parmesan, and serves plain yogurt separately.",
            methodApplicabilityNotes = "The publication directly supports cooked-lentil and squeezed-zucchini patties with a flour binder and skillet finish. FoodPlan omits egg, Parmesan, scallions and seasonings; the mashed lentils plus flour provide its disclosed binder adaptation. The 95 g ingredient quantity is dry lentil input, not cooked lentil mass. Published nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("dry lentils 95 g, raw zucchini 180 g, wheat flour 40 g, sunflower oil 12 g, plain yogurt 70 g"),
            independentlyRecalculatedRawNutrition = Nutrition(658.58, 32.8055, 16.538, 98.8825)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_mushroom_buckwheat_cream_soup",
            recipeFingerprintSha256 = "1b38347bfaf794c3439d3286119992e4e3f5282a175810f2b2f284027f77a290",
            publishedMethodSource = "https://polishfoodies.com/buckwheat-mushroom-soup-recipe/",
            methodSnapshotSha256 = "e33835a6d0afc85d83b8466fbc7842644bfdaf82808c46851c1045cf2a4cd964",
            methodSnapshotText = "Source-checked 2026-12-05. Polish Foodies cooks buckwheat in broth or water until soft, fries sliced mushrooms and onion, adds them to the buckwheat broth, then stirs sour cream into the soup after taking it off the heat. FoodPlan follows the buckwheat-and-mushroom soup sequence, adds garlic and uses milk as a thinner dairy finish; it no longer purées the dish.",
            methodApplicabilityNotes = "The source supports a home-style buckwheat and mushroom soup, including a dairy finish after heating. FoodPlan uses button mushrooms, milk rather than sour cream, garlic and water instead of the published broth. Its name and equipment now describe a soup rather than an unsupported blended cream soup. Publisher time, nutrition and yield are not claimed.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw mushrooms 230 g, dry buckwheat 70 g, whole milk 145 g, onion 80 g, raw garlic 6 g, sunflower oil 7 g"),
            independentlyRecalculatedRawNutrition = Nutrition(483.71, 21.1627, 14.5233, 76.058)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_salmon_millet_fish_soup",
            recipeFingerprintSha256 = "93221002a2626f88982a88ccfe0c54c025032d6b89d38a0553ddd06e93382b31",
            publishedMethodSource = "https://alittlelunch.com/2575-fish-soup-with-salmon-millet.html",
            methodSnapshotSha256 = "bfb570709c4b6ec1a2e4e37c19e0eae0cec717161cc64f0f201afa3824382960",
            methodSnapshotText = "Source-checked 2026-12-05. A Little Lunch simmers salmon in water, removes the cooked fish, prepares onion and carrot, then cooks potato and millet in the fish broth before returning the salmon to the finished soup. FoodPlan adapts that order to boneless salmon fillet, sautés its onion and carrot in listed oil, and uses USDA FSIS fish temperature guidance.",
            methodApplicabilityNotes = "The publication is a direct salmon-and-millet fish-soup method with vegetables cooked in fish broth and the salmon returned at the end. FoodPlan uses boneless fillet and omits dill and dried parsley; its fish reaches 63 °C before removal under USDA FSIS guidance: $fsisTemperatures. No lemon is listed because the previous instructions used juice while the nutrient reference represents peeled whole edible lemon. Published nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw Atlantic salmon 175 g, dry millet 70 g, raw potato 175 g, carrot 85 g, onion 60 g, sunflower oil 5 g"),
            independentlyRecalculatedRawNutrition = Nutrition(847.6645, 48.3098125, 31.318, 95.3495)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_salmon_zucchini_oven_fritters",
            recipeFingerprintSha256 = "4ff11d1d268481eee74c4be5fa1951a22edf6c55458d3850272910c4b86e4ee1",
            publishedMethodSource = "https://www.dietdoctor.com/recipes/keto-zucchini-salmon-fritters",
            methodSnapshotSha256 = "a19c648bd136704b0655819b6b96b3d41c17f7a6580f69e85cfb33d22184c155",
            methodSnapshotText = "Source-checked 2026-12-05. Diet Doctor combines drained salmon, grated zucchini with its moisture squeezed out, egg and a binder, shapes small fritters, and pan-fries them on both sides. FoodPlan uses freshly cooked salmon, flaked after reaching 63 °C, with squeezed zucchini, egg and flour; the finished cakes are pan-fried in measured oil to a 74 °C center.",
            methodApplicabilityNotes = "The published recipe directly supports salmon-zucchini egg-bound fritters and their skillet shaping and frying. It uses canned salmon and psyllium; FoodPlan instead cooks fresh salmon first, uses wheat flour, adds measured oil and serves plain yogurt. Fish and egg-containing cakes use conservative USDA FSIS endpoints of 63 °C and 74 °C respectively: $fsisTemperatures. Source macros and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw Atlantic salmon 180 g, raw zucchini 170 g, edible egg 55 g, wheat flour 40 g, plain yogurt 60 g, sunflower oil 7 g"),
            independentlyRecalculatedRawNutrition = Nutrition(705.9592, 52.33275, 39.25, 38.451)
        ),
        RecipeDocumentaryReview(
            recipeId = "b5_baked_tomato_eggs_cottage",
            recipeFingerprintSha256 = "7bd8e0e8d290d36dac8d851a807e3f761731ec74c0993af41fb3deb371809dff",
            publishedMethodSource = "https://www.double-thyme.com/blog/2014/11/6/baked-eggs-tomatoes-broccoli-mint-pesto",
            methodSnapshotSha256 = "037d85e0506deb024fcaf99781a76bcf5327adeaadb8ae779f1971c701f4f088",
            methodSnapshotText = "Source-checked 2026-12-05 using Grace Elkus's Double Thyme baked-eggs-in-tomatoes method and Quaker/Tasty Rewards broccoli-stuffed-tomatoes method. Double Thyme hollows and stabilizes tomato cups, cracks eggs into them and bakes until set; Quaker combines broccoli with cottage cheese, fills hollow tomatoes and bakes them. FoodPlan combines these two published techniques and checks egg centers to 74 °C.",
            methodApplicabilityNotes = "This is an explicitly composed method, not one publisher's complete FoodPlan recipe: Quaker supports the broccoli-cottage-cheese tomato filling, while Double Thyme supports baking eggs inside tomato cups. FoodPlan omits oats, herbs, pesto and cheese, uses fresh broccoli and requires egg to reach 74 °C under USDA FSIS guidance: $fsisTemperatures. The two sources do not certify its cooked yield or nutrient values.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw tomato 260 g, edible egg 115 g, ROSSMOL 5% cottage cheese 120 g, raw broccoli 105 g, sunflower oil 6 g"),
            independentlyRecalculatedRawNutrition = Nutrition(443.09, 38.4465, 24.331, 21.4225),
            methodBasis = RecipeMethodBasis.COMPOSED_PUBLISHED_TECHNIQUES,
            requiredCoreTemperatureC = 74,
            safeTemperatureSource = fsisTemperatures,
            composedTechniqueSteps = listOf(
                PublishedTechniqueStep(
                    stepNumber = 1,
                    authoredStepSha256 = "b763e0a72a6cad221650de891f36638ee04f6deef801a3490b57fbd0ac6e6fb7",
                    publishedMethodSource = "https://www.double-thyme.com/blog/2014/11/6/baked-eggs-tomatoes-broccoli-mint-pesto",
                    sourceMethodExcerpt = "Double Thyme cuts the tops from tomatoes, scoops out the centers, forms foil seats to keep the tomatoes upright, and oils the rims before filling them.",
                    sourceExcerptSha256 = "b1bb0d8c0b2a17229c1cb6afa6b26ce5209744e7f0ddad81829ca4c45832f4c7",
                    applicabilityNotes = "FoodPlan uses the same hollowed and supported tomato cup, with its measured oil. The publisher's broccoli pesto is omitted.",
                    coveredIngredientIds = setOf("tomato", "oil")
                ),
                PublishedTechniqueStep(
                    stepNumber = 2,
                    authoredStepSha256 = "939157981cbd27b5980c49438c6102be75bd4bd2f40d4c27bdd466cfdab007ae",
                    publishedMethodSource = "https://www.tastyrewards.com/en-ca/brands/quaker/recipes/broccoli-stuffed-tomatoes",
                    sourceMethodExcerpt = "Quaker's broccoli-stuffed-tomato method drains chopped broccoli, mixes it with cottage cheese and other filling ingredients, then bakes the filled tomato shells.",
                    sourceExcerptSha256 = "647fac95da0ae7e8ba2e96b796efb705a9021bd52e4d46f0c2d83f5929a60405",
                    applicabilityNotes = "FoodPlan uses fresh broccoli that is briefly cooked and drained, combines it with cottage cheese, and omits oats, onion, herbs and topping cheese.",
                    coveredIngredientIds = setOf("broccoli", "cottage_cheese")
                ),
                PublishedTechniqueStep(
                    stepNumber = 3,
                    authoredStepSha256 = "9c833f1bfd8a7d11358ee5f105dba09a5ac23321cf864334ce0246dafeed5046",
                    publishedMethodSource = "https://www.double-thyme.com/blog/2014/11/6/baked-eggs-tomatoes-broccoli-mint-pesto",
                    sourceMethodExcerpt = "Double Thyme cracks an egg into each hollowed tomato cup after preparing the tomatoes and uses foil seats to keep the filled tomatoes upright on the baking sheet.",
                    sourceExcerptSha256 = "4a9f4f927a97cecb5c8279c342edbe565a0a7eeac501064ee05f748b78a7a067",
                    applicabilityNotes = "FoodPlan places an egg into the center of the broccoli-cottage-cheese filling. This composes the separate published stuffing and baked-egg methods.",
                    coveredIngredientIds = setOf("tomato", "egg", "broccoli", "cottage_cheese")
                ),
                PublishedTechniqueStep(
                    stepNumber = 4,
                    authoredStepSha256 = "10d004b09f0871029d6a20885193ebf0d6e0fe409fd2e196a399614fd5cc3c67",
                    publishedMethodSource = "https://www.double-thyme.com/blog/2014/11/6/baked-eggs-tomatoes-broccoli-mint-pesto",
                    sourceMethodExcerpt = "Double Thyme bakes the stuffed tomatoes until the egg white is set; FoodPlan adds an independent USDA FSIS endpoint of at least 74 Celsius in the center.",
                    sourceExcerptSha256 = "453d1d6c7b4467adb62b0c93923d4afbb35e4a146ca1b8292d43b78e9fde4938",
                    applicabilityNotes = "The 74 °C endpoint is a conservative safety adaptation for this oven-baked egg dish, not a cooking time or cooked-nutrition claim.",
                    coveredIngredientIds = setOf("tomato", "egg", "broccoli", "cottage_cheese", "oil")
                )
            )
        ),
        RecipeDocumentaryReview(
            recipeId = "b5_cod_lentil_cucumber_salad",
            recipeFingerprintSha256 = "d6f0b63bf3767b28623729c9ce6117a49ae179c07b7deb9332efbd27bf1afbc7",
            publishedMethodSource = "https://scliving.coop/food/recipes/sauteed-cod-and-lentil-salad/",
            methodSnapshotSha256 = "8d2b547ba2abb2163eb11327c4f733572c694085fb231ffcae74390b54f3f562",
            methodSnapshotText = "Source-checked 2026-12-05. SC Living Coop combines cooked lentils and diced cucumber with a dressing, sears cod in a skillet and serves the fish over the lentil salad. FoodPlan cooks its dry lentils, uses tomato as an additional fresh vegetable, pan-cooks cod to 63 °C and dresses with measured sunflower oil; the source's onion, mint, sundried tomato and lemon dressing are omitted.",
            methodApplicabilityNotes = "The published recipe directly supports a cooked-lentil and cucumber salad topped with skillet-cooked cod. FoodPlan begins with dry lentil input and cooks it fully, adds fresh tomato, omits the published lemon juice/mustard/herbs, and uses USDA FSIS 63 °C fish guidance: $fsisTemperatures. The former lemon entry was removed because its method used juice but its nutrient basis represented whole peeled lemon. Published nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw cod 195 g, dry lentils 85 g, raw cucumber 160 g, raw tomato 125 g, sunflower oil 9 g"),
            independentlyRecalculatedRawNutrition = Nutrition(555.383725, 54.3695625, 11.736625, 63.434)
        ),
        RecipeDocumentaryReview(
            recipeId = "b5_pork_apple_rice_skillet",
            recipeFingerprintSha256 = "48e07d34d7349948cb013da69ee91877bb0292c5e2f8684f5bb09a499280a5fa",
            publishedMethodSource = "https://www.koolsfamilyfavorites.com/recipe/pork-tenderloin-with-apple-cinnamon-rice",
            methodSnapshotSha256 = "3bea19d017157d1e7d9827286bec1dd6bb1abf461b6ef17c6afc0273f9e0c413",
            methodSnapshotText = "Source-checked 2026-12-05. Kools Family Favorites simmers chopped apple together with uncooked long-grain rice until the liquid is absorbed, separately pan-cooks pork tenderloin medallions, then serves the pork over the apple rice. FoodPlan retains that separation and uses onion with sunflower oil for its pork, omitting raisins, cinnamon, juice, maple syrup, mustard and parsley.",
            methodApplicabilityNotes = "The published home recipe directly supports apple cooked with rice and pork tenderloin pan-cooked separately for serving. FoodPlan uses a smaller amount of apple and no raisins, sweetener or sauce, adds onion, and requires pork to reach 63 °C followed by a three-minute rest under USDA FSIS guidance: $fsisTemperatures. Lemon was removed because the previous steps used juice while the nutrient basis was whole peeled fruit. Source nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw pork loin 185 g, raw apple 155 g, dry rice 80 g, onion 70 g, sunflower oil 9 g"),
            independentlyRecalculatedRawNutrition = Nutrition(841.424, 43.32308, 33.4329, 92.19402)
        ),
        RecipeDocumentaryReview(
            recipeId = "b5_salmon_mushroom_rice_milk_soup",
            recipeFingerprintSha256 = "5b8f74d5c3cca2947f1186eebb46f0a873ffcacc548761995c97485802489d77",
            publishedMethodSource = "https://chickenofthesea.com/seafood-recipes/salmon-and-mushroom-wild-rice-soup/",
            methodSnapshotSha256 = "70a7b8dc682cf0785bd93cf9609f0c69f1a4f4e6e0442c00dd02179985c7109d",
            methodSnapshotText = "Source-checked 2026-12-05. Chicken of the Sea cooks rice separately, softens onion, garlic, mushrooms and carrots in a soup pot, adds broth, thickens with milk and flour, then adds cooked rice and canned salmon near the end. FoodPlan omits flour and broth, uses fresh salmon instead of canned, and cooks the raw fish in the simmering soup until 63 °C.",
            methodApplicabilityNotes = "The published source supports a mushroom, carrot, rice, milk and salmon soup assembly, but its salmon is canned and already cooked. FoodPlan instead adds fresh raw salmon and reaches 63 °C at the center under USDA FSIS guidance: $fsisTemperatures; it uses water, no flour thickener, and separately cooked rice. Publisher nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw Atlantic salmon 175 g, dry rice 70 g, raw mushrooms 160 g, whole milk 155 g, raw carrot 80 g"),
            independentlyRecalculatedRawNutrition = Nutrition(758.908, 51.0555075, 29.4701, 76.508205)
        ),
        RecipeDocumentaryReview(
            recipeId = "b5_warm_chickpea_mushroom_broccoli_salad",
            recipeFingerprintSha256 = "3acda3b61953d672744df1534efa4d2fd2965d26ac8066f880ba59326e98b39d",
            publishedMethodSource = "https://www.bravabod.com/recipe/shiitake-mushroom-and-chickpea-salad/",
            methodSnapshotSha256 = "31b306b599b2e2473b8878a1997c220a73e7e98667c8a4e1b294c423d42759ad",
            methodSnapshotText = "Source-checked 2026-12-05. Bravabod warms drained chickpeas with sautéed mushrooms and broccoli, places the mixture over fresh salad greens and finishes with a dressing. FoodPlan drains canned chickpeas, sautés mushrooms and broccoli in measured oil, and serves the warm mixture over chopped tomato; it omits arugula, garlic, nuts and lemon dressing.",
            methodApplicabilityNotes = "The published plant-based method directly supports warm chickpeas with mushrooms and broccoli. FoodPlan uses button mushrooms, adds raw tomato as its fresh base, omits garlic, greens, seeds and lemon-mustard dressing, and uses only its listed sunflower oil. The prior lemon entry was removed because the steps called for juice but the nutrient basis represented peeled whole fruit. Source nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("canned chickpeas drained 230 g, raw mushrooms 175 g, raw broccoli 185 g, raw tomato 125 g, sunflower oil 10 g"),
            independentlyRecalculatedRawNutrition = Nutrition(528.3, 27.477, 17.845, 74.023)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_salmon_potato_salad",
            recipeFingerprintSha256 = "f138f1c0aba849afe20b0b270f6eddb7c1c88aa6d9362670bf917aa485188afc",
            publishedMethodSource = "https://www.foodnetwork.com/recipes/warm-salmon-and-potato-salad-with-creamy-dill-dressing-4614477",
            methodSnapshotSha256 = "dd7efe12e7acb1d0d1bc1675cdd3baca4899721e109f4179d704a178cd9f972f",
            methodSnapshotText = "Source-checked 2026-12-05. Food Network bakes salmon, steams potatoes, flakes the cooked fish, and serves it with the potatoes and a yogurt dressing. FoodPlan follows the baked-salmon and warm-potato salad structure, adds cucumber, omits green beans, arugula, capers, mustard, dill and lemon, and uses USDA FSIS fish-temperature guidance.",
            methodApplicabilityNotes = "The published recipe directly supports baked salmon with steamed potatoes in a warm salad and a yogurt-based dressing. FoodPlan adds cucumber, omits the source's other vegetables, herbs, mustard and lemon, keeps the potato skin to match its raw ingredient basis, and reaches 63 °C at the thickest salmon point under USDA FSIS guidance: $fsisTemperatures. Its previous lemon juice instructions did not match the whole peeled lemon nutrient basis, so that ingredient was removed. The Bognár factor is only an approximate potato-component mass estimate; source nutrition and full-recipe yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw Atlantic salmon 185 g, raw potato 260 g, raw cucumber 150 g, plain yogurt 95 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(717.72515, 47.1536875, 35.84125, 54.32975),
            publishedCookingFactors = listOf(
                PublishedCookingFactorEvidence(
                    ingredientId = "potato",
                    coveredRecipeStepNumbers = setOf(1),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 0.98,
                    sourceReference = "https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
                    sourceRecordLocator = "Table 21, PDF p. 32, potato with peel boiled (a) and steamed (b); docs/qa/M2_POTATO_BOILED_MASS_YIELD_SOURCE_CHECK_20261206.md",
                    ingredientState = "FoodPlan: raw skin-on potato FDC 170026; source: fresh raw potato with peel, FR o.Z/m.S",
                    cookingMethod = "FoodPlan: boil cut skin-on potato or steam until tender; source reports separate boiled and steamed rows with the same mean factor",
                    applicabilityNotes = "Approximate potato-component only. Bognár reports the boiled and steamed rows separately; they are not pooled. FoodPlan's ingredient basis includes skin and its preparation explicitly retains it. The table does not pin cultivar, chunk geometry, pot/steam conditions or the FoodPlan portion. Do not infer salmon, cucumber, yogurt, oil uptake, full-salad yield, cooked nutrition, retention or retail cultivar/SKU equivalence.",
                    sourceFactSnapshot = "Bognár (2002), Table 21, PDF p. 32: “Potato, with peel, boiled” (FR o.Z/m.S; cooking code a) and “Potato, with peel, steamed” (FR o.Z/m.S; cooking code b) each report a yield factor with waste of 0.98 ± 0.01 and an edible-part factor of 0.80 ± 0.02. The data are reported separately, not pooled: n=86 for boiled potato and n=50 for steamed potato. The report defines yield factor as cooked weight divided by ready-to-cook ingredient weight; cooking media are excluded from the input denominator.",
                    sourceFactSha256 = "1d2071e2451bc7c0523ff79e25af1013042aba0e7cb0d2ffeb783d3f07309fe0",
                    sourceNumericValue = 0.98,
                    sourceNumericUnit = PublishedCookingFactorUnit.RATIO
                )
            )
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_salmon_tomato_millet_bake",
            recipeFingerprintSha256 = "28b08cbdef460a75ce18c8a245387292a5b9daf16c63b1fdddf9bd4a9ceeab65",
            publishedMethodSource = "https://chicagolovespanini.com/2017/06/28/delicious-salmon-with-heirloom-tomatoes-and-millet-celebrating-fresh-produce-celebrating-life/",
            methodSnapshotSha256 = "3fa374b81ce004a5faf4e50a99472905ae4a83bc30d859cb80d77fe10e534e36",
            methodSnapshotText = "Source-checked 2026-12-05. Chicago Loves Panini places fresh salmon on foil, covers it with tomato slices, seals the foil and bakes the fish; millet is rinsed and cooked separately in water. The post discloses a conversation with greenhouse-produce company Pure Flavor. FoodPlan uses this fish-and-tomato foil bake with its separately cooked millet and checks fish to 63 °C.",
            methodApplicabilityNotes = "The source directly pairs oven-baked fresh salmon and tomato with separately cooked millet. Its disclosed Pure Flavor product promotion and its lemon/herbs/cucumber salad are not adopted. FoodPlan uses measured sunflower oil, omits lemon because whole-fruit basis did not match juice instructions, and reaches 63 °C under USDA FSIS guidance: $fsisTemperatures. No source nutrition or yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw Atlantic salmon 190 g, raw tomato 215 g, dry millet 80 g, sunflower oil 7 g"),
            independentlyRecalculatedRawNutrition = Nutrition(777.8386, 49.313625, 35.715, 66.6435),
            publishedCookingFactors = listOf(
                PublishedCookingFactorEvidence(
                    ingredientId = "salmon",
                    coveredRecipeStepNumbers = setOf(3),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 0.884,
                    sourceReference = "https://doi.org/10.3390/molecules25235661",
                    sourceRecordLocator = "Table 1 R180 (23 min), Methods roasting and cooking-loss replication; docs/qa/M2_SALMON_ROASTED_COMPONENT_YIELD_SOURCE_CHECK_20261207.md",
                    ingredientState = "FoodPlan: raw farmed Atlantic salmon FDC 2684441, 190 g; study: farmed Atlantic salmon fillet, 276±21 g",
                    cookingMethod = "FoodPlan sealed foil with tomato/oil to 63°C core; study papillote roast at 180°C to 70°C core",
                    applicabilityNotes = "Approximate salmon-component yield only. Species and farmed/raw basis align, but FoodPlan uses a smaller 190 g portion, adds tomato and oil, stops at 63°C rather than 70°C, and does not specify fillet thickness. Study replication counts are inconsistent. Do not infer tomato, millet, oil uptake, whole-dish yield, cooked K/P/F/C, nutrient retention, or retail SKU equivalence.",
                    sourceFactSnapshot = "Głuchowski, Czarniecka-Skubina & Rutkowska (2020), Table 1: Atlantic salmon fillet roasting at 180°C (R180), 23 min, cooking loss 11.6 ± 1.1% (reported mean ± SE). Derived cooked-weight yield = 100% - 11.6% loss = 88.4% = 0.884. Methods: farmed Atlantic salmon, fillet sections 25±2 mm, about 276±21 g, aluminium papillote to 70°C core. The paper separately says cooking loss was measured in 12 replications, while cooking variants were three replicates (nine fillets); Table 1 n is ambiguous.",
                    sourceFactSha256 = "dd8056f3f3d3b7130276d72c2571901c24d2b37813e5a1cebe922bb4887aa1dc",
                    sourceNumericValue = 88.4,
                    sourceNumericUnit = PublishedCookingFactorUnit.PERCENT
                ),
                PublishedCookingFactorEvidence(
                    ingredientId = "millet",
                    coveredRecipeStepNumbers = setOf(1),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 2.40,
                    sourceReference = "https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf",
                    sourceRecordLocator = "Table 29, PDF p. 38, ‘Millet (shacked corn), boiled’; legend p. 38; docs/qa/M2_MILLET_BOILED_COMPONENT_YIELD_SOURCE_CHECK_20261207.md",
                    ingredientState = "FoodPlan: generic raw dry millet FDC 169702, 80 g; source: TR dried/raw millet (shacked corn)",
                    cookingMethod = "FoodPlan rinses and boils millet separately at step 1; source code a = boil or pressure boil, m.S = with salt and spice",
                    applicabilityNotes = "Approximate millet-component yield only: source row is dry millet boiled and aligns with FoodPlan step 1, but it is generic, n=3, includes salt and spice, and does not specify FoodPlan species, water ratio or draining. Do not infer fish, tomatoes, oil uptake, whole-dish yield, cooked nutrition, retention, or exact retail SKU equivalence.",
                    sourceFactSnapshot = "Bognár (2002), Table 29, PDF p. 38: “Millet (shacked corn), boiled”; TR m.S, cooking code a; edible-part yield factor 2.40 ± 0.02, n=3. Legend: TR=dried, raw; a=boil or pressure boil; m.S=with salt and spice. The report defines ± as a confidence interval at p=0.05 and says yield inputs are ready-to-cook ingredients without boiling water.",
                    sourceFactSha256 = "0855408890d86f7d60f943c3a78f2225a942ba22482a7bb234466d1a7fef14f8",
                    sourceNumericValue = 2.40,
                    sourceNumericUnit = PublishedCookingFactorUnit.RATIO
                )
            ),
            publishedCookedComponentNutritionEvidence = listOf(
                PublishedCookedComponentNutritionEvidence(
                    ingredientId = "millet",
                    coveredRecipeStepNumbers = setOf(1),
                    sourceReference = "https://fdc.nal.usda.gov/food-details/168871/nutrients",
                    sourceRecordLocator = "USDA FDC 168871, SR Legacy, per 100 g; downloaded record snapshot: docs/qa/evidence/m2-cooked-millet-fdc-168871-20261207.json",
                    cookedIngredientState = "USDA generic ‘Millet, cooked’; FoodPlan: millet rinsed and boiled separately at recipe step 1",
                    nutritionPer100g = Nutrition(119.0, 3.51, 1.0, 23.67),
                    applicabilityNotes = "Approximate component-only composition. FDC identifies generic cooked millet but provides no cultivar, cooking method, water ratio, salt/spice, endpoint, or draining; its energy and carbohydrate values are calculated/imputed with zero data points. Combined with the separate Bognár n=3 yield analogue, this is not a FoodPlan batch measurement or a nutrient-retention factor. Do not infer whole-recipe cooked K/P/F/C.",
                    sourceFactSnapshot = "USDA FoodData Central FDC 168871, “Millet, cooked” (SR Legacy; published 2019-04-01), per 100 g: energy 119 kcal (calculated/imputed, 0 data points); protein 3.51 g (1 point); total lipid 1.00 g (1 point); carbohydrate by difference 23.67 g (calculated/imputed, 0 data points); water 71.41 g (1 point). The record does not specify a cooking method.",
                    sourceFactSha256 = "9b0084dcac53f817467d7e12d06fcf7c88d4c7533bc4d4ece584c50ef4796f50"
                ),
                PublishedCookedComponentNutritionEvidence(
                    ingredientId = "salmon",
                    coveredRecipeStepNumbers = setOf(3),
                    sourceReference = "https://fdc.nal.usda.gov/food-details/175168/nutrients",
                    sourceRecordLocator = "USDA FDC 175168, SR Legacy, per 100 g; downloaded record snapshot: docs/qa/evidence/m2-cooked-salmon-fdc-175168-20261207.json",
                    cookedIngredientState = "USDA farmed Atlantic salmon cooked with dry heat FDC 175168; FoodPlan raw farm-raised Atlantic salmon FDC 2684441, recipe step 3",
                    nutritionPer100g = Nutrition(206.0, 22.1, 12.4, 0.0),
                    applicabilityNotes = "Approximate salmon-component composition only. Raw FDC 2684441 identifies Atlantic salmon, farm raised, and the cooked SR Legacy description identifies Atlantic salmon, farmed, dry heat; the record groups match, but the cooked record has no NCBI taxon or FoodOn category to compare. FDC does not specify a particular dry-heat technique, time, temperature, endpoint, piece size or batch. Combined with the separate papillote yield analogue (276 ± 21 g, 180 °C to 70 °C), this is not a matched FoodPlan batch: its 190 g piece is covered with tomato and oil and reaches 63 °C. Energy is calculated/imputed with zero data points and carbohydrate is assumed zero. Do not infer tomato, millet, oil uptake, whole-dish yield, nutrient retention or whole-recipe cooked K/P/F/C.",
                    sourceFactSnapshot = "USDA FoodData Central FDC 175168, “Fish, salmon, Atlantic, farmed, cooked, dry heat” (SR Legacy; published 2019-04-01), per 100 g: energy 206 kcal (calculated/imputed, 0 data points); protein 22.1 g (2 points); total lipid 12.4 g (2 points); carbohydrate by difference 0.0 g (assumed zero, 0 data points); water 64.8 g (2 points). The FDC record identifies dry-heat cooking but does not specify the exact technique, time, temperature, endpoint, piece size, or batch conditions.",
                    sourceFactSha256 = "4d12763687be7889c300f2309a6af4fab091e1fdc090617cbb5962b6c7206211"
                )
            )
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_salmon_zucchini_pasta",
            recipeFingerprintSha256 = "7cb271dd120d9cdcf10a4901b5cc07c9a06ffb6e3bd8504e827735ea409596eb",
            publishedMethodSource = "https://www.seafoodfromnorway.us/recipes/salmon/pasta-with-norwegian-salmon-and-zucchini/",
            methodSnapshotSha256 = "7ca0d292c289aaee1feaaf6b3b86b3ede89637bdab1e4e1e847e0383f6a764dc",
            methodSnapshotText = "Source-checked 2026-12-05. Seafood from Norway cooks pasta separately, sautés sliced zucchini, pan-cooks salmon in a second pan, then brings the pasta and vegetables together with salmon and reserved pasta water. FoodPlan follows that order and core three ingredients, omitting the publisher's garlic, basil and cream, and verifies salmon to 63 °C.",
            methodApplicabilityNotes = "The Norwegian Seafood Council page directly supports salmon, pasta and zucchini prepared in separate pans and combined at the end. FoodPlan omits garlic, basil and cream and uses a smaller sunflower-oil amount; it reaches 63 °C inside the thickest salmon piece under USDA FSIS guidance: $fsisTemperatures. Lemon was removed because it appeared as juice in the prior steps while its nutrient basis was peeled whole fruit. No publisher nutrition or yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw Atlantic salmon 180 g, dry pasta 90 g, raw zucchini 180 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(790.3492, 50.48775, 33.533, 72.801)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_tofu_garlic_rice_cucumber",
            recipeFingerprintSha256 = "7cc19769754f47cac72c8cda1a7f98389cf5a5011728026ca6e410ddb34ca0e8",
            publishedMethodSource = "https://theyummyvegan.com/blog/garlickytofubowlw/carrotgingerdressing",
            methodSnapshotSha256 = "319a7cbeb9a80c923e829ce9cb0f797143ec0e39287c38079ca69e439802cc8c",
            methodSnapshotText = "Source-checked 2026-12-05. The Yummy Vegan separately cooks brown rice, marinates cubed tofu in garlic, browns tofu in a skillet and assembles a bowl with sliced cucumber. FoodPlan follows the rice, garlic-tofu and cucumber-bowl sequence, uses its measured sunflower oil, and omits soy sauce, sesame oil, broccoli, tomato, avocado and carrot-ginger dressing.",
            methodApplicabilityNotes = "The author's published bowl directly supports tofu seasoned with garlic, browned in a skillet, and served with rice and cucumber. FoodPlan omits soy sauce and sesame oil (the tofu itself remains a known soy allergen), and removes lemon because the prior method used juice while its nutrient reference was peeled whole lemon. No source nutrition, yield or SKU-allergen clearance is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("firm tofu 200 g, dry rice 85 g, raw cucumber 165 g, raw garlic 7 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(567.876625, 25.5576725, 17.537525, 80.8118025)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_turkey_millet_soup",
            recipeFingerprintSha256 = "d7c4f79dead2bc60fadb4f852877f4ff828b876166f5ab782558fc4d39e9de91",
            publishedMethodSource = "https://www.say7.info/cook/recipe/926-Sup-indeykoy.html",
            methodSnapshotSha256 = "f7d3452febc31a86951297a4c07097b7db53e9e1d1597e040ba47420cc5620da",
            methodSnapshotText = "Source-checked 2026-12-05. Anastasia Skripkina's Say7 turkey-and-millet soup fries onion and grated carrot in oil, lightly browns turkey, simmers it in water, then adds washed millet and diced potato and cooks until done. FoodPlan uses the same five core ingredients and staged soup method, with amounts scaled to its authored portion and a 74 °C poultry endpoint.",
            methodApplicabilityNotes = "The published Russian home recipe is a direct turkey, millet, potato, carrot and onion soup and provides the same sauté-then-simmer sequence. FoodPlan adds 5 g sunflower oil to match the sautéed base, scales the quantities, and verifies turkey reaches 74 °C under USDA FSIS guidance: $fsisTemperatures. Publisher nutrition, yield and timing are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw skinless turkey breast 165 g, dry millet 65 g, raw carrot 85 g, raw potato 140 g, onion 60 g, sunflower oil 5 g"),
            independentlyRecalculatedRawNutrition = Nutrition(644.65, 50.5225, 10.575, 85.8165)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_turkey_potato_roast",
            recipeFingerprintSha256 = "f7b2c05da86e4d4276deb2a26be49ffb8c8778b12e4b6be5ace6a8daf278c7d5",
            publishedMethodSource = "https://britishturkey.org.uk/recipes/mediterranean-turkey-gratin/",
            methodSnapshotSha256 = "268794cffcf8868cfbad229553af722e952ffca62411f1cf1885611e1085070a",
            methodSnapshotText = "Source-checked 2026-12-05. British Turkey attributes the Mediterranean turkey gratin to Angharad Banner, winner of the 2013 British Turkey dietitian recipe award. It places turkey breast over onion and peppers, bakes them, separately pre-boils thin sweet-potato slices, layers the potato over the turkey and continues baking. FoodPlan adapts this staged order to ordinary potato and omits the published yogurt, tomato and breadcrumb topping.",
            methodApplicabilityNotes = "The named award-winning home recipe directly supports baked turkey breast with onion and pepper followed by a pre-boiled potato layer. FoodPlan uses regular potato, omits tapenade, yogurt, tomato and breadcrumb topping, and checks the turkey reaches 74 °C under USDA FSIS guidance: $fsisTemperatures. Published cook times, nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw skinless turkey breast 200 g, raw potato 310 g, raw red bell pepper 150 g, onion 75 g, sunflower oil 11 g"),
            independentlyRecalculatedRawNutrition = Nutrition(632.94, 55.985, 14.764, 70.549)
        )
    ).associateBy { it.recipeId }
}
