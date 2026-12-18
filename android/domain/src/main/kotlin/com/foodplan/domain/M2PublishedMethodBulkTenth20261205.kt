package com.foodplan.domain

/** Tenth documentary batch: six directly matched authored recipes. */
object M2PublishedMethodBulkTenth20261205 {
    private const val reviewRecord =
        "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_YAR6_BULK20_TENTH_20261205.md"
    private const val fsisTemperatures =
        "https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart"

    private fun rawInputs(weights: String, fdcIds: String): String =
        "Independent raw-edible input arithmetic from pinned per-100 g values in OfflineRecipes: $weights. " +
            "Ingredient records cite USDA FoodData Central FDC IDs $fdcIds. " +
            "K/P/F/C is Σ(ingredient grams × source value ÷ 100). Dry lentils and buckwheat are dry input; " +
            "canned chickpeas are drained input; egg excludes shell; listed oil is not measured uptake. " +
            "Cooked nutrient retention, finished yield and retail SKU safety remain unknown."

    val reviews: Map<String, RecipeDocumentaryReview> = listOf(
        RecipeDocumentaryReview(
            recipeId = "cur_chickpea_salad",
            recipeFingerprintSha256 = "fb9c97249ea88db2d6e38110dcaf74f97cdf5a411dcd83964bc18c3667b182e4",
            publishedMethodSource = "https://www.skinnytaste.com/chickpea-salad/",
            methodSnapshotSha256 = "5673ba141791da48e24e138d6fa47bf8b93fc732cb8ff18c0bbf530f09e37339",
            methodSnapshotText = "Source-checked 2026-12-05. Gina Homolka's published no-cook salad rinses and drains canned chickpeas, then combines them in a bowl with diced cucumber and tomato. FoodPlan uses the same base with measured oil, omitting red onion, parsley and lemon-juice dressing.",
            methodApplicabilityNotes = "The publication directly supports a no-cook salad built from drained chickpeas, cucumber and tomato. FoodPlan retains those ingredients and bowl assembly, uses its listed sunflower oil, and omits the published red onion, parsley, seasoning and lemon juice. The nutrient database represents edible whole lemon, so the juice-only ingredient was removed. Source nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs(
                "drained canned chickpeas 210 g, raw cucumber 150 g, raw tomato 130 g, sunflower oil 10 g",
                "173800, 2346406, 170457, 171025"
            ),
            independentlyRecalculatedRawNutrition = Nutrition(427.56125, 16.8865, 16.34325, 56.79875)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_chickpea_broccoli_skilet",
            recipeFingerprintSha256 = "c3149fa9a8ee8929f3dbe69f017f94f297cf45c1646fb58324d1b724daaa3002",
            publishedMethodSource = "https://naturesplus.com/blogs/recipes/broccoli-and-chickpeas",
            methodSnapshotSha256 = "3cec8cf42270d96da1ebe5908e546e5206d20ab8e31f4968a3c8389728cc10db",
            methodSnapshotText = "Source-checked 2026-12-05. The NaturesPlus reprint of Laura B. Russell's method warms garlic in oil, coats drained chickpeas, stirs in chopped broccoli, then adds water and covers the pan to steam until tender. FoodPlan omits salt, pepper, lemon and tarragon.",
            methodApplicabilityNotes = "The NaturesPlus page identifies this method as reprinted with permission from Laura B. Russell's Brassicas. Its garlic-oil, chickpea, chopped-broccoli and covered-steaming sequence matches FoodPlan's skillet dish. FoodPlan uses its listed sunflower oil and omits salt, pepper, lemon zest/juice and tarragon. Lemon was removed because the nutrient reference represents whole peeled fruit rather than extracted juice. Publisher nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs(
                "drained canned chickpeas 230 g, raw broccoli 220 g, raw garlic 7 g, sunflower oil 13 g",
                "173800, 321900, 1104647, 171025"
            ),
            independentlyRecalculatedRawNutrition = Nutrition(515.03, 22.3324, 20.1456, 67.631)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_chickpea_veg_patties",
            recipeFingerprintSha256 = "6e3b33657284019f87725ead1962e33a57c2097cf008df9c46eb659b6084047d",
            publishedMethodSource = "https://www.goeatgreen.com/easy-chickpea-patties/",
            methodSnapshotSha256 = "ef1e98fd4d9a24c79f9318a9def8252f9c4ebfb7cda4cef1d5dbfa77900f4d20",
            methodSnapshotText = "Source-checked 2026-12-05. Marinela Malcheva mashes cooked chickpeas, mixes them with shredded carrot, chopped onion and flour, forms patties, then pan-fries them on medium about three minutes per side. FoodPlan uses wheat flour, omits aquafaba, herbs and spices, and uses its listed oil.",
            methodApplicabilityNotes = "The published patty method directly supports mashed cooked chickpeas bound with flour, shredded carrot and chopped onion, shaped by hand and pan-fried. Its own substitutions allow all-purpose wheat flour. FoodPlan omits aquafaba, herbs and spices and uses its measured sunflower oil; the small amount of added water is only a binder adjustment. No published nutrition or yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs(
                "drained canned chickpeas 250 g, raw carrot 110 g, raw onion 70 g, wheat flour 35 g, sunflower oil 13 g",
                "173800, 170393, 170000, 790018, 171025"
            ),
            independentlyRecalculatedRawNutrition = Nutrition(662.22, 23.618, 20.854, 99.511)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_lentil_cucumber_salad",
            recipeFingerprintSha256 = "98df2bcfa543ecb73d01ef3e65e97e7d07a57e724d23fc1651d2462103e65c5e",
            publishedMethodSource = "https://www.makingthymeforhealth.com/garden-fresh-lentil-cucumber-tomato-salad/",
            methodSnapshotSha256 = "a0d68ad4b1dcf02d6ad4c5d3d0c077a32ddb6f83e938c67369035633599c7532",
            methodSnapshotText = "Source-checked 2026-12-05. Sarah Rotavera cooks lentils until tender, drains and cools them, chops cucumber and tomato, then combines the salad and dresses it. FoodPlan follows that cold lentil-salad sequence and omits the published lemon, vinegar, herbs, onion and feta.",
            methodApplicabilityNotes = "The named-author publication directly supports a cold lentil, cucumber and tomato salad after the lentils are cooked, drained and cooled. FoodPlan uses dry lentil input and its listed oil, while omitting the source's lemon juice, vinegar, herbs, red onion and feta. The lemon entry was removed because FoodPlan's nutrient basis is a whole peeled lemon, not the juice used in the published dressing. Source nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs(
                "dry lentils 95 g, raw cucumber 180 g, raw tomato 130 g, sunflower oil 9 g",
                "172420, 2346406, 170457, 171025"
            ),
            independentlyRecalculatedRawNutrition = Nutrition(465.9935, 25.6675, 10.5865, 70.554),
            publishedCookingFactors = listOf(
                PublishedCookingFactorEvidence(
                    ingredientId = "lentils",
                    coveredRecipeStepNumbers = setOf(1),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 2.72,
                    sourceReference = "https://doi.org/10.12957/demetra.2025.84700",
                    sourceRecordLocator = "Table 2, p. 11, generic Lentil row, no soaking, boiling; " +
                        "docs/qa/M2_LENTIL_YIELD_SOURCE_CHECK_20261206.md",
                    ingredientState = "FoodPlan: generic raw/dry lentils (USDA FDC 172420); " +
                        "study: raw dry net lentils, no soaking",
                    cookingMethod = "Study: open-pot boiling over moderate heat, 100 g dry lentils with " +
                        "1,000 mL water, then drained without broth",
                    applicabilityNotes = "The study's unspecified generic Lentil row is a closer category " +
                        "match than its separate red, black or green lentils. FoodPlan simmers on low heat " +
                        "without a fixed water ratio, so 2.72 is an approximate yield for the lentil component only. " +
                        "Do not infer full salad mass, cooked nutrients, nutrient retention, oil uptake or SKU equivalence.",
                    sourceFactSnapshot = "Table 2: unspecified lentils cooked without soaking by open-pot boiling: " +
                        "conversion index 2.72 ± 0.01; 33.00 ± 2.89 min; al dente/soft. CI = cooked drained " +
                        "weight ÷ net weight. Methods: 100 g dry net lentils; 1,000 mL water; no additives; " +
                        "final weight measured without broth. Samples were cooked in duplicate or triplicate.",
                    sourceFactSha256 = "95a8648e291ca646020eeee3c4702a337b9ed3c78ee92df561581e86a83abb25",
                    sourceNumericValue = 2.72,
                    sourceNumericUnit = PublishedCookingFactorUnit.RATIO
                )
            )
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_salmon_lentil_salad",
            recipeFingerprintSha256 = "58266380c9035fcc983f2bfb6527d17a418443461415bde52c097c82c63210bd",
            publishedMethodSource = "https://www.carolinescooking.com/poached-salmon-salad/",
            methodSnapshotSha256 = "03b3967b9fa75dc476849401caa6b93f8e7438d1ad96257c67d40b0ae1110711",
            methodSnapshotText = "Source-checked 2026-12-05. Caroline's Cooking simmers lentils until just tender, poaches uniformly sized salmon pieces in simmering liquid, then serves the fish with the lentils and salad vegetables, dressed with oil and lemon juice. FoodPlan poaches to 63 °C and omits avocado, asparagus and lemon.",
            methodApplicabilityNotes = "Caroline's Cooking directly publishes a poached-salmon salad with lentils and fresh vegetables. FoodPlan follows its lentil-cooking, gentle fish-poaching and salad-assembly sequence, but omits avocado, asparagus and lemon. The raw salmon reaches 63 °C in its thickest part under USDA FSIS fish guidance: $fsisTemperatures. Lemon juice was removed because the nutrient reference represents peeled whole lemon. Published nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs(
                "raw farmed Atlantic salmon 180 g, dry lentils 85 g, raw cucumber 140 g, raw tomato 140 g, sunflower oil 11 g",
                "2684441, 172420, 2346406, 170457, 171025"
            ),
            independentlyRecalculatedRawNutrition = Nutrition(799.0397, 59.61625, 36.0275, 63.427)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_egg_cucumber_buckwheat_breakfast",
            recipeFingerprintSha256 = "6532cb7bb1bbb393fcb5cc42dd8a8c519866e49471f0c3ad5f546a4c813b02f8",
            publishedMethodSource = "https://shecanteatwhat.substack.com/p/tangy-tomato-and-egg-buckwheat-salad",
            methodSnapshotSha256 = "62d0d1b69f112c620b2faa647f3123b33c43b62087039e306107c7362bead4ee",
            methodSnapshotText = "Source-checked 2026-12-05. Emma Hatcher cooks and cools buckwheat, hard-boils and cools eggs, chops cucumber and combines the chilled salad before dressing it. FoodPlan uses yogurt instead of sour cream and omits tomato, cornichons, spring onion, basil, olive oil and seasoning.",
            methodApplicabilityNotes = "Emma Hatcher's published prep-ahead salad directly supports cooked, cooled buckwheat, boiled eggs and cucumber assembled cold. FoodPlan adapts the method to fully hard-cooked eggs and natural yogurt in place of sour cream, and omits tomato, cornichons, spring onion, basil, olive oil and seasoning. Its former lemon-juice ingredient was removed because the nutrient basis was whole peeled fruit. Source nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs(
                "dry roasted buckwheat 70 g, raw edible egg 110 g, raw cucumber 140 g, plain whole-milk yogurt 50 g",
                "170685, 748967, 2346406, 171284"
            ),
            independentlyRecalculatedRawNutrition = Nutrition(452.2705, 24.461, 14.7265, 59.9845)
        )
    ).associateBy { it.recipeId }
}
