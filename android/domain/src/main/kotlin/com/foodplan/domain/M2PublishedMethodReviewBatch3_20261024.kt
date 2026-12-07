package com.foodplan.domain

/**
 * M2 third documentary batch: real externally published method matches.
 * Captures are own-language factual summaries, not a snapshot of HTML.
 * Fixed SHA256 values and independent raw-nutrient arithmetic audited at
 * docs/qa/M2_METHOD_BATCH3_20261024.md.
 * No SKU allergy clearance, cooked yield or nutritional sufficiency implied.
 */
object M2PublishedMethodReviewBatch3_20261024 {
    private const val pastaYieldFact =
        "Carpentieri, Larrea-Wachtendorff & Ferrari (2024), §2.7 defines water absorption as cooked-vs-dry weight gain (%). Table 6, t=0 min (n=10), reports commercial durum spaghetti A/B/C means of 141 ± 8, 146 ± 13 and 148 ± 10 g gain/100 g dry pasta. Their mean is 145 g/100 g, so (100 + 145)/100 = 2.45 estimated cooked/dry component ratio. The results discuss a 2.4–2.6 ratio."
    private const val pastaYieldFactSha256 =
        "2459133fe91eccfa6745de444c27a10bcca58ccbfa1437d8966be4123399af26"
    private const val pastaCookedNutritionFact =
        "USDA FoodData Central SR Legacy CSV archive release 2018-04, FDC 168928 (NDB 20421), “Pasta, cooked, unenriched, without added salt” (SR Legacy; published 2019-04-01), per 100 g: energy 158.0 kcal (row 1399757; dp=0; d=49); protein 5.8 g (row 1399739; dp=19; d=1); total lipid 0.93 g (row 1399729; dp=19; d=1); carbohydrate by difference 30.86 g (row 1399756; dp=0; d=49); water 62.13 g (row 1399728; dp=26; d=1). The record does not specify its cooking method."
    private const val pastaCookedNutritionFactSha256 =
        "99d04ac1b0b216464a341a1458749558cc88f8f981c4c0b60ea3beba82a60548"

    val reviews: Map<String, RecipeDocumentaryReview> = listOf(
        RecipeDocumentaryReview(
            recipeId = "cur_oat_pancakes",
            recipeFingerprintSha256 = "18f82cf2b6ad8865df6499d99f06841c6d5c83f97a89242da522771dbccce179",
            publishedMethodSource = "https://lifehacker.ru/recipe/ovsyanye-oladi-s-bananami/",
            methodSnapshotSha256 = "93bc08b734f88835aa302757b18947c8e92eaae08e008aeda9fd306719cb5917",
            methodSnapshotText = "Source checked 2026-10-24: Lifehacker banana-oat pancakes mash ripe bananas with a fork, add eggs and rolled oats, rest the batter five minutes, spoon portions onto a lightly oiled skillet and fry both sides. FoodPlan preserves this sequence but excludes vanilla extract and cinnamon. Different weights and total time are explicitly documented.",
            methodApplicabilityNotes = "Recipe matches the source's banana/egg/oats mixture, rest and small pancakes pan-fried on both sides. FoodPlan omits optional cinnamon and vanilla, scales to oats 65g, banana 110g, edible egg 60g and sunflower oil 8g; published 25-minute recipe and our 22-minute total are separate estimates.",
            reviewRecordReference =
                "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_METHOD_BATCH3_20261024.md",
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = "Independent decimal reconstruction from exactly 65g DRY oats FDC 173904, 110g raw banana FDC 173944, 60g edible egg without shell FDC 748967 and 8g sunflower oil FDC 171025. All oil counted as raw recipe input, not established absorption or post-cook yield.",
            independentlyRecalculatedRawNutrition =
                Nutrition(500.77, 17.1865, 18.577, 69.705)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_mushroom_pasta",
            recipeFingerprintSha256 = "52160b8976d3f5f49ecf6bc626aece5d818ef31794844ae3ab465c4ab5ee45b7",
            publishedMethodSource = "https://anitalianinmykitchen.com/fusilli-with-fresh-tomatoes-and-mushrooms/",
            methodSnapshotSha256 = "ce90189ec5572e856107d271838671269f687f4cb704a5a76dc1768146d432dd",
            methodSnapshotText = "Source checked 2026-10-24: An Italian in my Kitchen Fresh Tomatoes and Mushroom Fusilli sautes sliced mushrooms with olive oil and garlic until tender, mixes in chopped fresh tomatoes and cooks until the sauce thickens, then tosses with separately cooked fusilli. FoodPlan follows these stages but uses sunflower oil and excludes herbs and parmesan.",
            methodApplicabilityNotes = "Both boil pasta separately, saute sliced raw mushrooms and fresh garlic, cook fresh tomatoes until saucy and combine cooked pasta. Source uses olive oil, basil, parsley, oregano and optional parmesan; FoodPlan omits garnishes and uses sunflower oil, dry pasta 90g (not 90g cooked), raw tomato/mushroom 180g each and 30-minute total.",
            reviewRecordReference =
                "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_METHOD_BATCH3_20261024.md",
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = "Independent decimal reconstruction from 90g DRY pasta FDC 168927, 180g raw white button mushrooms FDC 169251, 180g raw red tomato FDC 170457, 7g raw garlic FDC 1104647 and 10g sunflower oil FDC 171025. No source cooked-pasta serving or per-100g values substituted.",
            publishedCookingFactors = listOf(
                PublishedCookingFactorEvidence(
                    ingredientId = "pasta",
                    coveredRecipeStepNumbers = setOf(1),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 2.45,
                    sourceReference = "https://doi.org/10.3389/frfst.2024.1416654",
                    sourceRecordLocator = "Section 2.7 and Table 6, t=0 min mean water-absorption column; results discussion; see docs/qa/M2_PASTA_YIELD_SOURCE_CHECK_20261206.md",
                    ingredientState = "FoodPlan: dry unenriched wheat pasta, FDC 168927; study: commercial durum-wheat spaghetti A–C; FoodPlan shape unspecified",
                    cookingMethod = "Water absorption measured as weight gain versus dry pasta; cooking properties measured at spaghetti optimum time per AACC 66.50",
                    applicabilityNotes = "Approximate component factor 2.45 is the arithmetic-mean estimate from three published spaghetti sample means at t=0, not the exact FoodPlan product. Study samples are commercial durum-wheat spaghetti; FoodPlan FDC 168927 is generic dry pasta and recipe step 1 does not name shape or brand. Do not infer sauce or full-dish yield, nutrient retention, exact product equivalence, or measured recipe-batch weight.",
                    sourceFactSnapshot = pastaYieldFact,
                    sourceFactSha256 = pastaYieldFactSha256,
                    sourceNumericValue = 2.45,
                    sourceNumericUnit = PublishedCookingFactorUnit.RATIO
                ),
                PublishedCookingFactorEvidence(
                    ingredientId = "mushroom",
                    coveredRecipeStepNumbers = setOf(2),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 0.547,
                    sourceReference = "https://doi.org/10.1111/ijfs.16666",
                    sourceRecordLocator = "Erhan et al. (2023), Table 1, 'Cooking loss value of cooked mushrooms'; DOI 10.1111/ijfs.16666; see docs/qa/M2_MUSHROOM_PAN_FRY_MASS_YIELD_SOURCE_CHECK_20261206.md",
                    ingredientState = "FoodPlan: fresh raw white button mushroom, USDA FoodData Central FDC 169251; source material: cultivated Agaricus bisporus bought at local markets, stems removed and skins peeled",
                    cookingMethod = "Pan-fry mushroom at step 2; study: 200 °C for 10 min (5+5). FoodPlan time/temperature and study oil use are unstated.",
                    applicabilityNotes = "Approximate component-only analogue after authored step 2. The species and pan-fry category are comparable, but the study cleaned stems and peeled skins and used a fixed 200 °C/10-minute treatment, unlike FoodPlan's unspecified until-tender step. Oil addition and uptake are not specified by the study and are not estimated. The reported ±1.78 is SD, not a FoodPlan confidence or prediction interval; n=3. Later tomato simmering, full-dish yield, cooked nutrition, nutrient retention, exact batch result, and retail equivalence remain UNKNOWN.",
                    sourceFactSnapshot = "Erhan et al. (2023), Table 1: cultivated Agaricus bisporus pan-frying cooking loss 45.30 ± 1.78% (mean ± SD), n=3. Pan-fried 10 min at 200 °C (5 + 5 min). Derived mean mass yield = 54.70% = 100% - 45.30%.",
                    sourceFactSha256 = "033366ce5303eb1d5d2d6a141dc9b79c26c079b3137c02c036cf8ebde924b7b4",
                    sourceNumericValue = 54.70,
                    sourceNumericUnit = PublishedCookingFactorUnit.PERCENT
                )
            ),
            publishedCookedComponentNutritionEvidence = listOf(
                PublishedCookedComponentNutritionEvidence(
                    ingredientId = "pasta",
                    coveredRecipeStepNumbers = setOf(1),
                    sourceReference = "https://fdc.nal.usda.gov/food-details/168928/nutrients",
                    sourceRecordLocator = "USDA FDC 168928; per 100 g; snapshot: docs/qa/evidence/m2-cooked-pasta-fdc-168928-sr-legacy-201804-20261207.json; see docs/qa/M2_PASTA_COOKED_COMPONENT_NUTRITION_SOURCE_CHECK_20261207.md",
                    cookedIngredientState = "USDA cooked pasta FDC 168928 (NDB 20421); FoodPlan dry pasta FDC 168927 (NDB 20420), step 1",
                    nutritionPer100g = Nutrition(158.0, 5.8, 0.93, 30.86),
                    applicabilityNotes = "Approximate cooked-pasta component only. USDA dry and cooked records are separate per-100 g compositions paired by NDB. The 2.45 mass factor comes from commercial durum-wheat spaghetti, not a matched FoodPlan batch. No nutrient retention or whole-dish K/P/F/C is inferred.",
                    sourceFactSnapshot = pastaCookedNutritionFact,
                    sourceFactSha256 = pastaCookedNutritionFactSha256
                )
            ),
            independentlyRecalculatedRawNutrition =
                Nutrition(504.31, 19.3454, 12.3576, 82.047)
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_rice_egg_veg",
            recipeFingerprintSha256 = "df28e9b221b20192f3d2884d27b0573d77f678c625dc59a203c11c9e725441dc",
            publishedMethodSource = "https://www.whiskaffair.com/egg-fried-rice-recipe/",
            methodSnapshotSha256 = "5a5030ac804b3c83a63e306de294a80e103e1707d3c994df3b5d7913ebe89156",
            methodSnapshotText = "Source checked 2026-10-24: Whisk Affair Egg Fried Rice uses cooked and cooled rice, stir-fries chopped vegetables, moves the vegetables aside and scrambles whisked eggs in the cleared skillet, then folds in the cooked rice and reheats. Carrot is used and broccoli is an explicitly supported vegetable substitution. FoodPlan excludes soy sauce and chili paste and starts by boiling dry rice.",
            methodApplicabilityNotes = "Core order matches: cook rice, fry vegetables, move vegetables aside to scramble whisked eggs, fold in cooked rice and warm. Broccoli is named as an approved vegetable substitution in publication. FoodPlan skips sauces, aromatics and sesame-oil finish and uses freshly cooked rice from 80g DRY grain rather than cold day-old rice. Texture and exact frying time not certified.",
            reviewRecordReference =
                "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_METHOD_BATCH3_20261024.md",
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = "Independent decimal reconstruction from exactly 80g DRY white rice FDC 2512381, 110g edible raw egg FDC 748967, 90g raw carrot FDC 170393, 130g raw broccoli FDC 321900 and 10g sunflower oil FDC 171025. No added soy/ginger or extra ingredients in this version; raw-input nutrition not cooked.",
            independentlyRecalculatedRawNutrition =
                Nutrition(611.164, 23.44908, 22.4404, 82.10552)
        ),
    ).associateBy { it.recipeId }
}
