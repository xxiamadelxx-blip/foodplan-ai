package com.foodplan.domain

/** Eleventh documentary batch: four source-supported authored recipes. */
object M2PublishedMethodBulkEleventh20261205 {
    private const val reviewRecord =
        "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_YAR6_BULK20_ELEVENTH_20261205.md"
    private const val fsisTemperatures =
        "https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart"
    private const val cottageMethod =
        "https://www.katheats.com/protein-oatmeal-recipe"
    private const val chickenMethod =
        "https://aliyahsrecipesandtips.com/chicken-rice-recipe/"
    private const val porkMethod =
        "https://miakouppa.com/pork-roast-with-greek-lemon-potatoes/"
    private const val codMethod =
        "https://www.delish.com/cooking/recipe-ideas/recipes/a45957/ginger-lemon-cod-with-roasted-broccoli-and-rice/"
    private const val milletMethod =
        "https://www.bobsredmill.com/recipes/how-to-make/basic-cooking-instructions-for-whole-grain-millet"

    private fun rawInputs(weights: String, references: String, states: String): String =
        "Independent raw-edible input arithmetic from pinned per-100 g values in OfflineRecipes: $weights. " +
            "Ingredient records cite these source IDs/records: $references. " +
            "K/P/F/C is Σ(ingredient grams × source value ÷ 100); $states. " +
            "Cooked nutrient retention, finished yield and retail SKU safety remain unknown."

    private const val cottageSnapshot =
        "Source-checked 2026-12-05. Kath Younger’s published stovetop protein oatmeal cooks rolled oats with thinly sliced banana until creamy, then stirs cottage cheese in off heat; Greek yogurt is listed as an optional topping. FoodPlan follows that bowl method with water and its measured ingredients."
    private const val chickenSnapshot =
        "Source-checked 2026-12-05. Aliyah’s Chicken and Carrot Rice briefly cooks chicken breast with aromatics, sets it aside, toasts washed rice in the same pan, returns the chicken with water under a lid, and stirs shredded carrot in near the end. FoodPlan follows this one-pan sequence."
    private const val porkSnapshot =
        "Source-checked 2026-12-05. Helen Bitzas places a boneless pork loin roast at the center of the roasting pan, inserts garlic slivers, arranges potato wedges around it, covers and roasts, checks the center temperature, rests the pork, and returns potatoes uncovered if needed."
    private const val codSnapshot =
        "Source-checked 2026-12-05. Judy Kim’s Delish method roasts broccoli florets on a sheet pan and pan-sears cod, then serves them with rice. Bob’s Red Mill separately publishes a covered stovetop simmer for hulled millet. FoodPlan combines these operations and uses USDA FSIS fish-temperature guidance."

    private const val milletExcerpt =
        "Bob’s Red Mill stovetop directions bring water to a boil, add hulled millet, return it to a boil, then cover and simmer until tender for about 20 minutes; any remaining water is drained."
    private const val broccoliExcerpt =
        "Judy Kim’s published recipe preheats the oven to 450 degrees Fahrenheit, spreads broccoli florets on a lined sheet pan with olive oil, and roasts them until golden, about 20 minutes."
    private const val codSearExcerpt =
        "Judy Kim’s directions season cod pieces and sear them in a hot cast-iron or nonstick pan, then prepare the ginger-lemon mixture and spoon the resulting sauce over the fish."
    private const val codAssemblyExcerpt =
        "After pan-searing the cod, Judy Kim’s published method combines the fish with cooked rice and roasted broccoli. FoodPlan uses plain cooked millet in place of rice pilaf and serves it beside the cod and broccoli."

    val reviews: Map<String, RecipeDocumentaryReview> = listOf(
        RecipeDocumentaryReview(
            recipeId = "cur_cottage_banana_bowl",
            recipeFingerprintSha256 = "d546812998b7ac87fd15140dcdd5db03097cb83823a32f0a238482493e6e1835",
            publishedMethodSource = cottageMethod,
            methodSnapshotSha256 = "87b91e2ebb8a27530281b75719c7149d360cd84563facd7f35ef44c4d918780f",
            methodSnapshotText = cottageSnapshot,
            methodApplicabilityNotes =
                "Kath Eats supports the stovetop sequence of cooking oats with banana and stirring cottage cheese in off heat. FoodPlan omits the source's milk, protein powder, almond butter and cinnamon, uses water, and uses a measured Russian 5% tvorog product rather than claiming that its composition matches US cottage cheese. No source nutrition or finished yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs(
                "dry rolled oats 35 g, raw banana 70 g, ROSMOL 5% tvorog 100 g",
                "USDA FDC 173904, USDA FDC 173944, producer record https://rossmol.ru/tvorog",
                "oats and fruit are dry/raw edible inputs; the curd value is its cited producer label; cooking-water mass is not counted"
            ),
            independentlyRecalculatedRawNutrition = Nutrition(315.95, 21.3655, 7.513, 42.683)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_lemon_chicken_rice",
            recipeFingerprintSha256 = "cb0af53b2767fc7bb12b9d162cdcaa1d60dcd0b444c87606c361d16bc56af1c8",
            publishedMethodSource = chickenMethod,
            methodSnapshotSha256 = "04ed11e7926f3aedca2b4b816f3cb97a28f14a39d21d39840ccff5421b887a44",
            methodSnapshotText = chickenSnapshot,
            methodApplicabilityNotes =
                "Aliyah's source supports the one-pan chicken-breast, rice, carrot, garlic and oil sequence. FoodPlan uses its listed sunflower oil and ordinary dry rice instead of the source's parboiled rice, so rice water and timing follow the package and doneness check. Lemon was removed because it is absent from the source and the pinned nutrient record is for peeled whole fruit, not juice. Chicken is cooked to at least 74 °C under USDA FSIS guidance: $fsisTemperatures. No source nutrition or yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs(
                "raw chicken breast 185 g, dry rice 80 g, raw carrot 155 g, raw garlic 7 g, sunflower oil 9 g",
                "USDA FDC 2646170, 2512381, 170393, 1104647, 171025",
                "chicken and vegetables are raw edible input, rice is dry input, and all listed oil is counted as input rather than measured uptake"
            ),
            independentlyRecalculatedRawNutrition = Nutrition(636.2469, 49.20723, 13.8029, 81.07352)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_pork_potato_roast_lemon",
            recipeFingerprintSha256 = "77ac645561e4b15d497f4008804a61fb09b82c83a12a879ec7caae18afce6a9b",
            publishedMethodSource = porkMethod,
            methodSnapshotSha256 = "a7eff1ad2907a0623c82db12701f4e037d806a234a13b80c01228349860b18b5",
            methodSnapshotText = porkSnapshot,
            methodApplicabilityNotes =
                "Mia Kouppa's recipe supports a boneless pork loin roast with inserted garlic and potato wedges arranged around it, followed by covered roasting, thermometer-guided removal and an uncovered potato finish. FoodPlan scales to a single weighed loin portion, keeps potato skin to match its pinned raw-input basis, uses sunflower oil, and omits the source's lemon juice, carrots and seasonings; onion was removed because the author recipe does not include it. Its lemon juice does not match FoodPlan's whole-peeled-lemon nutrient basis. USDA FSIS specifies pork roasts at 145 °F (62.8 °C) plus a 3-minute rest: $fsisTemperatures. Cooking time must follow the thermometer, not the larger source roast's clock. No source nutrition or yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs(
                "raw pork loin 190 g, raw potato 290 g, raw garlic 7 g, sunflower oil 12 g",
                "USDA FDC 167818, 170026, 1104647, 171025",
                "meat and produce are raw edible inputs; all listed oil is counted as input rather than measured uptake"
            ),
            independentlyRecalculatedRawNutrition = Nutrition(715.59, 43.9144, 36.1896, 52.695)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_lemon_cod_millet_broccoli",
            recipeFingerprintSha256 = "915d56a2e9824eca26c9b87ce447a1b7715cda71aab4746633cc655bf3e8289e",
            publishedMethodSource = codMethod,
            methodSnapshotSha256 = "56c2572b4c57682d9e3fe4652b5355a6e172e9a57e28672dd94f13c256dca799",
            methodSnapshotText = codSnapshot,
            methodApplicabilityNotes =
                "This is a composed method: Judy Kim/Delish supports roasted broccoli plus pan-seared cod served with a cooked grain; Bob's Red Mill supports covered stovetop millet; USDA FSIS supports fish at 145 °F (62.8 °C), rounded upward to 63 °C. FoodPlan replaces the source's rice pilaf with plain millet, uses sunflower oil, and omits lemon (the published recipe uses lemon wheels while FoodPlan's pinned nutrient basis is peeled whole fruit), ginger, garlic, wine, parsley and seasoning. No source nutrition or finished yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs(
                "raw Atlantic cod 220 g, dry millet 80 g, raw broccoli 160 g, sunflower oil 8 g",
                "USDA FDC 2684444, 169702, 321900, 171025",
                "fish and broccoli are raw edible input, millet is dry input, and all listed oil is counted as input rather than measured uptake"
            ),
            independentlyRecalculatedRawNutrition = Nutrition(569.4881, 48.27925, 13.3885, 68.344),
            methodBasis = RecipeMethodBasis.COMPOSED_PUBLISHED_TECHNIQUES,
            composedTechniqueSteps = listOf(
                PublishedTechniqueStep(
                    stepNumber = 1,
                    authoredStepSha256 = "f54d7fe8c13cedc5fb5dd6d2024c9492244369f91b5a02c3f5215ecdb3808d14",
                    publishedMethodSource = milletMethod,
                    sourceMethodExcerpt = milletExcerpt,
                    sourceExcerptSha256 = "fea3507f1916c33540a6279fee67704cda862121356464938cdb4abf5d6ac619",
                    applicabilityNotes = "FoodPlan follows the cited stovetop method for its dry millet: boil in water, cover and simmer until tender, then drain if needed. Water is not part of the nutrient-input calculation.",
                    coveredIngredientIds = setOf("millet")
                ),
                PublishedTechniqueStep(
                    stepNumber = 2,
                    authoredStepSha256 = "a9bc14025dc7f50ab8f30415fa43490fcf194571755b41fa5972cfa539e55654",
                    publishedMethodSource = codMethod,
                    sourceMethodExcerpt = broccoliExcerpt,
                    sourceExcerptSha256 = "146c6753aa81045d8a0bc22ef9ffab97e1c203ac9a7f44bab24d4343d81329be",
                    applicabilityNotes = "FoodPlan follows the cited sheet-pan roasting technique for broccoli at the converted oven temperature, using its measured sunflower oil and omitting the publication's salt and pepper.",
                    coveredIngredientIds = setOf("broccoli", "oil")
                ),
                PublishedTechniqueStep(
                    stepNumber = 3,
                    authoredStepSha256 = "0c2e4ab4d1e1d094e9821e3e504beed257b14d379cd045f70eba7c5df4269fb7",
                    publishedMethodSource = codMethod,
                    sourceMethodExcerpt = codSearExcerpt,
                    sourceExcerptSha256 = "9a47924a6cb39dc0706d78eb61244c00d292e1df7ee212543db5657c51278861",
                    applicabilityNotes = "FoodPlan follows Delish's pan-searing operation and omits the ginger-lemon sauce. USDA FSIS supplies the safety endpoint layered onto this method; use a food thermometer and reach at least 63 °C before serving.",
                    coveredIngredientIds = setOf("cod", "oil")
                ),
                PublishedTechniqueStep(
                    stepNumber = 4,
                    authoredStepSha256 = "51f7c769a03b7b0ab158efdf22bdd5d250a4e3748ae8ac9a4c990559f867bfec",
                    publishedMethodSource = codMethod,
                    sourceMethodExcerpt = codAssemblyExcerpt,
                    sourceExcerptSha256 = "269952f25ad3b4d3a842ff08905e9c9cade518d2eafb84ae0150c6dd0bd1c4c1",
                    applicabilityNotes = "FoodPlan combines the two documented operations by serving the pan-cooked cod and roasted broccoli with Bob's Red Mill plain millet instead of the source's rice pilaf; it does not claim that either publisher authored the full adaptation.",
                    coveredIngredientIds = setOf("cod", "millet", "broccoli", "oil")
                )
            ),
            requiredCoreTemperatureC = 63,
            safeTemperatureSource = fsisTemperatures
        )
    ).associateBy { it.recipeId }
}
