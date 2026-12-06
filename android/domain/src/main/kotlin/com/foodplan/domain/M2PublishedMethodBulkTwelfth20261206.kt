package com.foodplan.domain

/** Twelfth YAR-6 batch: two direct dinner methods and one composed pork-and-millet method. */
object M2PublishedMethodBulkTwelfth20261206 {
    private const val reviewRecord =
        "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_YAR6_BULK20_TWELFTH_20261206.md"
    private const val fsisTemperatures =
        "https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart"
    private const val blueApron =
        "https://www.blueapron.com/recipes/standard-meal-kit/brown-butter-steaks-with-creamy-mashed-potatoes-zesty-lemon-broccoli"
    private const val doctorsKitchen =
        "https://www.thedoctorskitchen.com/recipes/cod-potato-and-broccoli-traybake-with-romesco-sauce"
    private const val tinaVesic = "https://www.tinavesic.com/2018/03/hearty-pork-stew.html"
    private const val marthaStewart = "https://www.marthastewart.com/1527703/how-cook-millet"

    private fun rawInputs(weights: String): String =
        "Independent raw-edible input arithmetic from pinned per-100 g values in OfflineRecipes: $weights. K/P/F/C is Σ(ingredient grams × source value ÷ 100). Meat and fish are raw edible input; millet is dry input; listed oil is not measured uptake. Cooked retention and finished yield remain unknown."

    val reviews: Map<String, RecipeDocumentaryReview> = listOf(
        RecipeDocumentaryReview(
            recipeId = "b4_beef_broccoli_patties",
            recipeFingerprintSha256 = "0cc143c62e104a9fadb8f35ab701bbb815624925a857ae1eecf182529927a1bb",
            publishedMethodSource = blueApron,
            methodSnapshotSha256 = "0a73547b8ed74974d923962661a5c51e1ee2d47e9f8c176435abfbb48a612831",
            methodSnapshotText = "Source-checked 2026-12-06. Blue Apron's flank-steak plate boils diced potatoes until fork-tender and mashes them, cooks broccoli in a covered skillet until tender, then sears flank steak and rests it before slicing across the grain. Its published recipe uses sour cream in the mash and additional butter, garlic, dates, lemon and seasonings; FoodPlan uses warm milk in the mash, measured sunflower oil and no sauce or added seasoning.",
            methodApplicabilityNotes = "The publication's grass-fed flank steak matches FoodPlan's pinned flank-steak ingredient, and it directly supports the broccoli and mashed-potato sides. FoodPlan substitutes whole milk for sour cream, uses sunflower oil, and omits the published lemon-date-garlic pan sauce and seasonings. Steak is checked to 63 °C and rested for 3 minutes under USDA FSIS guidance: $fsisTemperatures. Source nutrition and yield are not transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw beef flank steak 195 g, raw broccoli 140 g, raw potato 250 g, whole milk 90 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(653.47, 53.912, 23.9095, 56.833)
        ),
        RecipeDocumentaryReview(
            recipeId = "b4_cod_broccoli_yogurt_bake",
            recipeFingerprintSha256 = "cd5a162abe57ff5e900888b21e05c18717ecf15d47aded5bed05f21088c19fca",
            publishedMethodSource = doctorsKitchen,
            methodSnapshotSha256 = "0e11d94d0904b5941e85c9205f21f1812793380876213e22e76864dcc37a447b",
            methodSnapshotText = "Source-checked 2026-12-06. Dr Rupy Aujla's traybake starts evenly cut potatoes with oil and water in a hot oven, then adds cod and broccoli in one layer and roasts until the potatoes are tender and the fish is cooked. FoodPlan uses ordinary broccoli, a single weighed cod portion and sunflower oil; the separate romesco sauce, green beans, seasoning and lemon are omitted. The fish endpoint is 63 °C under USDA FSIS guidance: $fsisTemperatures.",
            methodApplicabilityNotes = "The named-author recipe directly combines oven-roasted cod, potatoes and broccoli, matching FoodPlan's core foods and staged tray method. FoodPlan omits the source's green beans and romesco sauce and uses sunflower rather than olive oil. It reaches 63 °C in the thickest cod portion under USDA FSIS guidance: $fsisTemperatures. No published nutrition, finished yield or SKU-allergen clearance is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw Atlantic cod 210 g, raw broccoli 185 g, raw potato 190 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(414.78955, 42.393875, 10.20175, 44.8675)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_pork_millet_carrot_ragout",
            recipeFingerprintSha256 = "018e83f6420899e47f5921709d81191b2aff4614311f5f970366e9e2cd0ad48c",
            publishedMethodSource = tinaVesic,
            methodSnapshotSha256 = "41a8f7627217f1267e3a0b15c4b86bf470880f49b4cac02e12c2607ce2c2f577",
            methodSnapshotText = "Source-checked 2026-12-06. Tina Vesić's pork-loin stew sears bite-size pork cubes in batches, caramelizes onion, softens carrot, returns the meat to fresh tomato and stock, and braises until fork-tender for about 1½ hours. Martha Stewart's plain millet method uses twice as much water by volume, cooks the grain covered, and rests it covered off heat before fluffing. FoodPlan pairs these two techniques, omits Tina's mushrooms, garlic and spices, replaces stock with water, and uses a conservative 71 °C endpoint for small pork pieces.",
            methodApplicabilityNotes = "This review composes Tina Vesić's raw pork-loin and tomato braise with Martha Stewart's separate covered-millet method; it does not claim either source published the complete FoodPlan dish. FoodPlan retains pork loin, onion, carrot and tomato, omits mushrooms, garlic, herbs and stock, and uses water instead. It uses a conservative 71 °C check for cubed pork; USDA FSIS lists 63 °C plus a 3-minute rest for whole pork cuts and 71 °C for ground meat: $fsisTemperatures. The long source braise is reflected in FoodPlan's 115-minute total time. No source nutrition or yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw pork loin 185 g, dry millet 80 g, raw carrot 145 g, raw onion 75 g, raw tomato 145 g, sunflower oil 7 g"),
            independentlyRecalculatedRawNutrition = Nutrition(846.13, 48.7845, 34.362, 84.8165),
            methodBasis = RecipeMethodBasis.COMPOSED_PUBLISHED_TECHNIQUES,
            requiredCoreTemperatureC = 71,
            safeTemperatureSource = fsisTemperatures,
            composedTechniqueSteps = listOf(
                PublishedTechniqueStep(
                    stepNumber = 1,
                    authoredStepSha256 = "644d946660eb8b87652eb180df5f42799eb5e9ba1060305703df6d4f599a0089",
                    publishedMethodSource = tinaVesic,
                    sourceMethodExcerpt = "Tina Vesić dries bite-size pork-loin cubes, seasons them, and sears them in batches over medium-high heat for 3–5 minutes before holding the browned meat warm.",
                    sourceExcerptSha256 = "18882d3209846787c772d27f3585bf620238e1f3fd8672979cc94f94e5c65f06",
                    applicabilityNotes = "FoodPlan follows the pork-loin cut, bite-size pieces and batch searing with its measured sunflower oil; source seasoning and the larger six-serving quantity are not copied.",
                    coveredIngredientIds = setOf("pork", "oil")
                ),
                PublishedTechniqueStep(
                    stepNumber = 2,
                    authoredStepSha256 = "857b63342d438e3ea2335387bd718f81ec993bb57473584208818b26a5f18603",
                    publishedMethodSource = tinaVesic,
                    sourceMethodExcerpt = "The published stew caramelizes finely diced onion, softens the carrots for another 5–10 minutes, then continues with aromatics and mushrooms before returning the pork.",
                    sourceExcerptSha256 = "8d2e2249fdfb840c4bc67dd57dbe0a4102db347300dd97fe9ff0e20f7c6efd00",
                    applicabilityNotes = "FoodPlan keeps onion and carrot in the source order but omits garlic and mushrooms; their omission is explicit and does not change the cut or braising technique.",
                    coveredIngredientIds = setOf("onion", "carrot", "oil")
                ),
                PublishedTechniqueStep(
                    stepNumber = 3,
                    authoredStepSha256 = "49b5349bc3ec67ce8ecf2696a107f9ae5e8b465d901fed4799a24870a8eea53c",
                    publishedMethodSource = tinaVesic,
                    sourceMethodExcerpt = "Tina Vesić returns the browned pork to the pot, adds chopped fresh tomatoes and half the vegetable stock, adds more liquid as needed, and braises the stew for about 1½ hours until the pork is fork-tender.",
                    sourceExcerptSha256 = "ec4732b01469b095417581adba7339035eb87b2a5fa00a54295e1954039db569",
                    applicabilityNotes = "FoodPlan uses its listed fresh tomato and water instead of vegetable stock, follows the long covered braise, and checks the largest pork piece to its stated conservative 71 °C endpoint.",
                    coveredIngredientIds = setOf("pork", "tomato", "carrot", "onion")
                ),
                PublishedTechniqueStep(
                    stepNumber = 4,
                    authoredStepSha256 = "354452656f7577bec33bf4d82c063b32a028bc23940094b753b2a12861d26194",
                    publishedMethodSource = marthaStewart,
                    sourceMethodExcerpt = "Martha Stewart Living's basic millet method uses 1 cup millet to 2 cups water, simmered covered for about 25 minutes until tender, then rests covered off heat for 10 minutes and is fluffed with a fork.",
                    sourceExcerptSha256 = "1f9b511c3f142ca644009607d3d49ac9705aa381080fbb852d32c969df94c356",
                    applicabilityNotes = "FoodPlan uses the published water-to-millet ratio and covered simmer/rest sequence for its dry millet quantity while the pork braises; no salt or optional oil is added to the nutrition calculation.",
                    coveredIngredientIds = setOf("millet")
                ),
                PublishedTechniqueStep(
                    stepNumber = 5,
                    authoredStepSha256 = "0dd24ecdec3ccdf99d2e6563d0147ae2023a363b079b4eceebf6fcd8935ff57b",
                    publishedMethodSource = tinaVesic,
                    sourceMethodExcerpt = "Tina Vesić finishes the pork-loin stew with seasoning to taste and serves it hot with crusty bread and a salad.",
                    sourceExcerptSha256 = "0f8c989858aa3219c3e303ecb6e669f6a0d0ce476563d39570b693adc5b7cdb5",
                    applicabilityNotes = "FoodPlan serves its hot pork and tomato stew with separately cooked millet instead of the author's bread and salad; this is a composed adaptation, not the publisher's full dish.",
                    coveredIngredientIds = setOf("pork")
                )
            )
        )
    ).associateBy { it.recipeId }
}
