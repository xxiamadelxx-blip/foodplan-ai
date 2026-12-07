package com.foodplan.domain

/** Thirteenth YAR-6 batch: four remaining authored dishes with direct or composed methods. */
object M2PublishedMethodBulkThirteenth20261206 {
    private const val reviewRecord =
        "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_YAR6_BULK20_THIRTEENTH_20261206.md"
    private const val riceRetentionReviewRecord =
        "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_RICE_MACRONUTRIENT_RETENTION_SOURCE_CHECK_20261207.md"
    private const val grilledBeefYieldReviewRecord =
        "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_GRILLED_BEEF_FLANK_YIELD_SOURCE_CHECK_20261207.md"
    private const val milletYieldSourceReview =
        "https://doi.org/10.1002/cche.10227"
    private const val buckwheatYieldSourceReview =
        "https://ageconsearch.umn.edu/record/257642/files/18-6-Korzeniowska.pdf"
    private const val potatoYieldSourceReview =
        "https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf"
    private const val fsisTemperatures =
        "https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart"
    private const val pwwbSteakBowl =
        "https://playswellwithbutter.com/grilled-chimichurri-steak-bowl-recipe/"
    private const val tinaVesic = "https://www.tinavesic.com/2018/03/hearty-pork-stew.html"
    private const val olgaBuckwheat = "https://www.olgainthekitchen.com/how-to-cook-buckwheat/"
    private const val camilaBifeKoygua = "https://camilamade.com/steak-stew-bife-koygua/"
    private const val marthaMillet = "https://www.marthastewart.com/1527703/how-cook-millet"
    private const val apTurkeyCutlets = "https://www.post-gazette.com/life/food/2005/02/13/broiled-turkey-cutlets-are-low-fat-nutritious/stories/200502130214/"
    private fun rawInputs(weights: String): String =
        "Independent raw-edible input arithmetic from pinned per-100 g values in OfflineRecipes: $weights. K/P/F/C is Σ(ingredient grams × source value ÷ 100). Meat is raw edible input, grains are dry input, and listed oil is not measured uptake. Cooked nutrient retention and whole-dish finished yield remain unknown."

    val reviews: Map<String, RecipeDocumentaryReview> = listOf(
        RecipeDocumentaryReview(
            recipeId = "cur_beef_zucchini_rice",
            recipeFingerprintSha256 = "12c633635066dfd698fac9a0f4b77397fdc267dcdf3518c2c3722aa02ce7174b",
            publishedMethodSource = pwwbSteakBowl,
            methodSnapshotSha256 = "d8998e991b7fc4c5104f4d09745a8f64b1abe486f30ea0f1b354358ce9bfc3f8",
            methodSnapshotText = "Source-checked 2026-12-06. Jess Larson's grilled steak bowls use flank steak grilled with zucchini and tomatoes, then sliced across the grain and served over rice. The author describes medium direct heat, about four minutes per side for the steak and roughly two to three minutes per side for the vegetables, with a five-to-ten-minute steak rest. FoodPlan omits corn, lemon rice, chimichurri and seasonings, uses plain rice and measured sunflower oil, and applies the USDA FSIS 63 °C plus three-minute rest safety endpoint: $fsisTemperatures.",
            methodApplicabilityNotes = "The publication directly uses flank steak, grilled zucchini, tomatoes and rice in a home dinner bowl. FoodPlan uses its pinned raw flank ingredient, omits the optional corn and sauce, and substitutes plain rice and sunflower oil. It requires an electric grill and checks the steak to 63 °C with a three-minute rest under USDA FSIS guidance: $fsisTemperatures. A separate USDA source supports only an approximate rice-component composition; no full-dish nutrition, retention or cooked yield is transferred.",
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw beef flank steak 190 g, raw zucchini 210 g, dry rice 85 g, raw tomato 140 g, sunflower oil 10 g"),
            independentlyRecalculatedRawNutrition = Nutrition(737.29925, 51.0240225, 23.78105, 80.2431775),
            publishedCookingFactors = listOf(
                PublishedCookingFactorEvidence(
                    ingredientId = "rice",
                    coveredRecipeStepNumbers = setOf(1),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 3.01,
                    sourceReference = "https://doi.org/10.1016/j.afres.2026.102104",
                    sourceRecordLocator = "Article 102104, abstract: rice method and raw-to-cooked yield factor",
                    ingredientState = "FoodPlan: dry white long-grain unenriched rice (USDA FDC 2512381); study: raw Sri Lankan Indica rice varieties",
                    cookingMethod = "Boiling with complete water absorption; abstract reports a 1:2.25 rice-to-water ratio",
                    applicabilityNotes = "This is an approximate rice-component estimate from 25 Sri Lankan Indica varieties, not a factor measured for FoodPlan's exact FDC rice cultivar or recipe batch. The abstract does not give the ratio measurement basis; FoodPlan step 1 says covered cooking until soft but has no water ratio. Do not infer beef yield, finished mixed-dish mass, nutrient retention, or SKU equivalence.",
                    sourceFactSnapshot = "This study developed and validated a standardized domestic cooking procedure for 25 Sri Lankan Indica rice varieties to establish yield factors (YF). Rice samples underwent standardized cooking using a 1:2.25 rice-to-water ratio with complete water absorption. The yield factor was 3.01; 100 g raw Indica rice produced 301 ± 17 g cooked rice.",
                    sourceFactSha256 = "48b6b8cdb85778f0c7c58cbf033de4439fb0ea9105b0fc3ffca2c04145fa2e64",
                    sourceNumericValue = 3.01,
                    sourceNumericUnit = PublishedCookingFactorUnit.RATIO
                ),
                PublishedCookingFactorEvidence(
                    ingredientId = "beef",
                    coveredRecipeStepNumbers = setOf(3, 4),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 0.81,
                    sourceReference = "https://www.ars.usda.gov/ARSUserFiles/80400535/Data/retn/USDA_CookingYields_MeatPoultry.pdf",
                    sourceRecordLocator = "USDA ARS Table of Cooking Yields for Meat and Poultry (2012), Beef Selected Cuts, food group 13/NDB 23654, PDF p. 31; method detail, printed pp. 5–6; pinned PDF: docs/qa/evidence/m2-grilled-beef-flank-yield-20261207/usda-cooking-yields-release1.pdf",
                    ingredientState = "FoodPlan raw flank steak, separable lean only, USDA FDC 168609 (choice; 190 g); USDA yield row: flank, separable lean only, 0-inch trim, all grades",
                    cookingMethod = "USDA table category: Broiled or Grilled; study cooked flank steaks on an electric Farberware Open-Hearth Broiler to 149°F/65°C and weighed them after a short rest. FoodPlan uses an electric grill at medium direct heat, at least 63°C, then rests at least 3 minutes.",
                    applicabilityNotes = "Approximate cooked beef-component estimate only. USDA row NDB 23654 matches flank and separable-lean-only raw basis and groups broiling/grilling as a direct-heat category. The specific study broiled on a different electric appliance to 65°C; FoodPlan grills at a minimum 63°C and rests 3 minutes. Source cut thickness/sample weight are not reported here, and the row is all grades while FDC 168609 is Choice. This 20-sample population estimate is not a FoodPlan batch measurement or a verified retail SKU. Do not infer whole-dish finished mass, cooked K/P/F/C, nutrient retention, package identity, or allergen clearance.",
                    sourceFactSnapshot = "USDA ARS, USDA Table of Cooking Yields for Meat and Poultry (2012), Beef Selected Cuts table, food group 13/NDB 23654 (PDF p. 31): “Beef, flank, separable lean only, trimmed to 0\" fat, all grades”; method “Broiled or Grilled”; cooking yield 81%; n=20; SD=4.1 percentage points; range 74–89%; moisture change −24.1%; fat change 0.01%. The table defines cooking yield as 100 × hot cooked sample weight / raw sample weight. The same report states flank steaks were broiled on electric Farberware Open-Hearth Broilers (model 350A) to 149°F/65°C and weighed after a short rest.",
                    sourceFactSha256 = "22a5864877ae8691800b3d8f9bbf32a266cfb14160c7efee9ead36ed90ccfd06",
                    sourceNumericValue = 81.0,
                    sourceNumericUnit = PublishedCookingFactorUnit.PERCENT
                )
            ),
            publishedCookedComponentNutritionEvidence = listOf(
                PublishedCookedComponentNutritionEvidence(
                    ingredientId = "rice",
                    coveredRecipeStepNumbers = setOf(1),
                    sourceReference = "https://fdc.nal.usda.gov/food-details/169757/nutrients",
                    sourceRecordLocator = "USDA FDC 169757, SR Legacy, per 100 g; downloaded record snapshot: docs/qa/evidence/m2-cooked-rice-fdc-169757-20261207.json",
                    cookedIngredientState = "USDA cooked white long-grain unenriched rice FDC 169757; FoodPlan raw rice FDC 2512381, step 1",
                    nutritionPer100g = Nutrition(130.0, 2.69, 0.28, 28.2),
                    applicabilityNotes = "Approximate rice-component only. Cooked FDC 169757 identifies long-grain white rice but does not report its cooking method; energy and carbohydrate are calculated/imputed with zero data points. The separate yield study covers 25 Sri Lankan Indica varieties, and its ratio measurement basis is not stated; FoodPlan step 1 specifies covered cooking until soft without a water ratio. This is not a matched cooking batch or a nutrient-retention factor. Do not infer beef, zucchini, tomato, oil uptake, the mixed dish, or whole-recipe cooked K/P/F/C.",
                    sourceFactSnapshot = "USDA FoodData Central FDC 169757, “Rice, white, long-grain, regular, unenriched, cooked without salt” (SR Legacy; published 2019-04-01), per 100 g: energy 130 kcal (calculated/imputed, 0 data points); protein 2.69 g (20 points); total lipid 0.28 g (6 points); carbohydrate by difference 28.2 g (calculated/imputed, 0 data points); water 68.4 g (23 points). The record does not specify its cooking method.",
                    sourceFactSha256 = "de31cacbcf709c459f4d2a8def94b498fc43cbab17c0015c876ff177471bb04f"
                )
            ),
            reviewRecordReference = grilledBeefYieldReviewRecord
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_pork_buckwheat",
            recipeFingerprintSha256 = "f16394421b6d8ae36aab7e238e48e5d38723845359439cf95e2f34d55c69b0ba",
            publishedMethodSource = tinaVesic,
            methodSnapshotSha256 = "f4258230a04063d12026f716d749a4c3a331eee3f3c991aec7679dd1e7751709",
            methodSnapshotText = "Source-checked 2026-12-06. Tina Vesić's pork-loin stew dries and sears bite-size pork in batches, cooks onion, carrot and mushrooms in sequence, then returns the pork with fresh tomatoes and stock for about an hour and a half until fork-tender. Olga Nagorna's home buckwheat kasha uses 1½ cups water per cup toasted groats, simmers covered for 13–15 minutes and rests covered off heat for 10 minutes. FoodPlan composes those methods, serves the stew over buckwheat and substitutes water for stock.",
            methodApplicabilityNotes = "This is an explicitly composed home method, not a single publisher's complete dish: Tina Vesić supplies the pork-loin, mushroom, vegetable and tomato braise; Olga Nagorna supplies covered buckwheat kasha, which she lists as a side for pork dishes. FoodPlan scales the raw ingredients, replaces stock with water and omits garlic and spices. The largest pork piece is checked to a conservative 71 °C using USDA FSIS guidance: $fsisTemperatures. A separate university study supports only an approximate pork-component braising-yield analogue; it does not provide FoodPlan nutrition or full-dish yield.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw pork loin 180 g, dry buckwheat 80 g, raw mushrooms 120 g, raw onion 65 g, raw carrot 90 g, raw tomato 150 g, sunflower oil 9 g"),
            independentlyRecalculatedRawNutrition = Nutrition(829.06, 51.496, 34.801, 84.4),
            publishedCookingFactors = listOf(
                PublishedCookingFactorEvidence(
                    ingredientId = "buckwheat",
                    coveredRecipeStepNumbers = setOf(1),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 2.65,
                    sourceReference = buckwheatYieldSourceReview,
                    sourceRecordLocator = "Table 2, p. 96, loose whole roasted groats (KL); docs/qa/M2_BUCKWHEAT_MASS_YIELD_SOURCE_CHECK_20261206.md",
                    ingredientState = "FoodPlan: dry roasted buckwheat FDC 170685; study: dry whole roasted domestic buckwheat groats (KL), cultivar and retail lot unspecified",
                    cookingMethod = "Add 100 g groats to 200 mL boiling water; gently boil 7–10 min, then rest off heat 20 min until absorbed",
                    applicabilityNotes = "Approximate yield for the buckwheat component only. The source uses measured water and a 7–10 min gentle boil with a 20 min rest; FoodPlan uses a separate 1½:1 volume ratio, a covered 13–15 min simmer and a 10 min rest, so this is not the same cooking method. Whole roasted groats are a category match, but cultivar and retail lot are not pinned. Do not infer pork or mushroom yield, finished dish mass, cooked nutrition or nutrient retention, or SKU equivalence.",
                    sourceFactSnapshot = "Table 2: 100 g dry whole roasted buckwheat (KL) cooked in 200 mL water yielded 264.52 g cooked grain (reported yield 2.65×). Method: add to boiling water, gently boil 7–10 min, then rest off heat 20 min until absorbed. Mean of three trials; no salt.",
                    sourceFactSha256 = "3f6af529ef555b372016278f2331098c3d9f986485141513e7e700680023ea98",
                    sourceNumericValue = 2.65,
                    sourceNumericUnit = PublishedCookingFactorUnit.RATIO
                ),
                PublishedCookingFactorEvidence(
                    ingredientId = "pork",
                    coveredRecipeStepNumbers = setOf(4),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 0.712,
                    sourceReference = "https://digitalcommons.unl.edu/coopext_swine/192",
                    sourceRecordLocator = "Table 1, Nebraska Swine Reports p. 35 (item 192), Braise row; docs/qa/M2_PORK_LOIN_BRAISE_COMPONENT_YIELD_SOURCE_CHECK_20261207.md",
                    ingredientState = "FoodPlan raw boneless pork loin, separable lean and fat (FDC 167818); study boneless pork loin trimmed to 1/8-inch fat",
                    cookingMethod = "Covered oven braise at 325°F (163°C) with 1.5 lb water per 3 lb roast; yield mean across 160°F and 180°F endpoints",
                    applicabilityNotes = "Approximate pork-component analogue only. The study's boneless loin cut and braising method broadly match, but it cooks full-size roasts in a covered oven pan; FoodPlan cuts the loin into bite-size pieces, sears it, then stovetop-braises it with vegetables for about 90 minutes to 71 °C. Geometry, heat transfer, fat trim and the sear differ. Do not infer full-dish yield, cooked K/P/F/C, nutrient retention or a retail SKU.",
                    sourceFactSnapshot = "Hamouz et al. (1996), Table 1, Nebraska Swine Reports 192: boneless Chef's Prime pork loin roasts trimmed to 1/8-inch fat; covered oven braise at 325°F (163°C) with 1.5 lb water per 3 lb roast; cooking yield 71.2% ± 2.42 percentage points, least-squares mean ± standard error; four replications. Yield was calculated from raw and cooked roast weights.",
                    sourceFactSha256 = "4ebd1f6241df70fab0fd439bd8a4e7f405e881c1585b39af7b670c2024764107",
                    sourceNumericValue = 71.2,
                    sourceNumericUnit = PublishedCookingFactorUnit.PERCENT
                )
            ),
            publishedCookedComponentNutritionEvidence = listOf(
                PublishedCookedComponentNutritionEvidence(
                    ingredientId = "buckwheat",
                    coveredRecipeStepNumbers = setOf(1),
                    sourceReference = "https://fdc.nal.usda.gov/food-details/170686/nutrients",
                    sourceRecordLocator = "USDA FDC 170686, SR Legacy, per 100 g; downloaded record snapshot: docs/qa/evidence/m2-cooked-buckwheat-fdc-170686-20261207.json",
                    cookedIngredientState = "USDA cooked roasted buckwheat FDC 170686 (Fagopyrum esculentum); FoodPlan dry roasted buckwheat FDC 170685, step 1",
                    nutritionPer100g = Nutrition(92.0, 3.38, 0.62, 19.94),
                    applicabilityNotes = "Approximate component-only composition. FDC identifies roasted cooked buckwheat and the species Fagopyrum esculentum, matching the raw ingredient category, but gives no water ratio, heating/rest, salt, or endpoint. The separate n=3 mass-yield analogue uses a different water basis and longer rest. This is not a matched batch or retention factor; do not infer whole-recipe cooked K/P/F/C or finished yield.",
                    sourceFactSnapshot = "USDA FoodData Central FDC 170686, “Buckwheat groats, roasted, cooked” (SR Legacy; published 2019-04-01), per 100 g: energy 92 kcal (calculated/imputed, 0 data points); protein 3.38 g (5 points); total lipid 0.62 g (8 points); carbohydrate by difference 19.94 g (calculated/imputed, 0 data points); water 75.63 g (5 points). The record does not specify a cooking method.",
                    sourceFactSha256 = "e80e86645d46edf22642405477f017b1be805cf97ae7d55872718201e453d894"
                ),
                PublishedCookedComponentNutritionEvidence(
                    ingredientId = "pork",
                    coveredRecipeStepNumbers = setOf(4),
                    sourceReference = "https://fdc.nal.usda.gov/food-details/167819/nutrients",
                    sourceRecordLocator = "USDA FDC 167819, SR Legacy CSV archive release 2018-04; downloaded record snapshot: docs/qa/evidence/m2-cooked-pork-fdc-167819-sr-legacy-201804-20261207.json",
                    cookedIngredientState = "USDA pork loin, whole, separable lean and fat, cooked, braised FDC 167819 (NDB 10021); paired raw item FDC 167818 (NDB 10020); FoodPlan braises pork at step 4",
                    nutritionPer100g = Nutrition(239.0, 27.23, 13.62, 0.0),
                    applicabilityNotes = "Approximate pork-component composition only. USDA SR Legacy pairs cooked-braised whole pork loin with its raw whole-loin NDB item, but does not report the cooking batch details. The separate 71.2% yield analogue is a covered oven-braised whole roast, while FoodPlan sears bite-size pieces and stovetop-braises them with vegetables. Do not treat the estimates as matched-batch nutrition or nutrient retention; do not infer whole-dish cooked K/P/F/C, finished yield, or SKU equivalence.",
                    sourceFactSnapshot = "USDA FoodData Central SR Legacy CSV archive release 2018-04, FDC 167819 (NDB 10021), “Pork, fresh, loin, whole, separable lean and fat, cooked, braised” (SR Legacy; published 2019-04-01), per 100 g: energy 239.0 kcal (row 1307142; dp=0; d=49); protein 27.23 g (row 1307112; dp=0; d=blank); total lipid 13.62 g (row 1307140; dp=0; d=blank); carbohydrate by difference 0.0 g (row 1307141; dp=0; d=68); water 58.27 g (row 1307143; dp=0; d=blank). The source reports no detailed cooking protocol.",
                    sourceFactSha256 = "ad1feb1104b07aa5e10cc2922fb08660ca64e4b5c103199003740985eaa18157"
                )
            ),
            methodBasis = RecipeMethodBasis.COMPOSED_PUBLISHED_TECHNIQUES,
            requiredCoreTemperatureC = 71,
            safeTemperatureSource = fsisTemperatures,
            composedTechniqueSteps = listOf(
                PublishedTechniqueStep(
                    stepNumber = 1,
                    authoredStepSha256 = "5507c09f0189ba318e67913e5b2fe748544d8cefbb7cd0a6634da9635d0ad293",
                    publishedMethodSource = olgaBuckwheat,
                    sourceMethodExcerpt = "Olga Nagorna rinses toasted buckwheat groats, brings water at a one-to-one-and-a-half volume ratio to a boil, then simmers the covered groats on low until the water is absorbed, about 13–15 minutes. She rests them covered off heat for 10 minutes and fluffs with a fork.",
                    sourceExcerptSha256 = "2d4c9beda30d0c95102967d25bfbaec93a2767a1dc9cd9e446c46df3b460cc19",
                    applicabilityNotes = "FoodPlan uses dry toasted buckwheat and the published water ratio, covered simmer and covered rest; water is not added to the nutrition calculation.",
                    coveredIngredientIds = setOf("buckwheat")
                ),
                PublishedTechniqueStep(
                    stepNumber = 2,
                    authoredStepSha256 = "fcdf357923533db266972ed9bae87eac60ab89e306440526f7b0cd5ffd382864",
                    publishedMethodSource = tinaVesic,
                    sourceMethodExcerpt = "Tina Vesić pats bite-size pork-loin cubes dry and sears them in several batches over medium-high heat for three to five minutes per batch, avoiding an overcrowded pot, then holds the browned meat warm.",
                    sourceExcerptSha256 = "c79be44de8d34997db4ad8de9ffe786cf3fad85d7268a42014f6bccc419c301b",
                    applicabilityNotes = "FoodPlan follows the same raw pork-loin cut, small pieces and batch sear, using only its measured sunflower oil and no added seasoning.",
                    coveredIngredientIds = setOf("pork", "oil")
                ),
                PublishedTechniqueStep(
                    stepNumber = 3,
                    authoredStepSha256 = "fca7c0dcf224d4153352250344ecd66b080a6eed05d7b4b05bb96dd44b7cfbba",
                    publishedMethodSource = tinaVesic,
                    sourceMethodExcerpt = "The published stew caramelizes finely diced onion, softens chopped carrots, then adds mushrooms and cooks until the liquid released by the mushrooms has evaporated before returning the pork.",
                    sourceExcerptSha256 = "5d1e067f27fc7ebbb603074fe9111ea04f79d9bc9e6d6e4316e47d52372390f5",
                    applicabilityNotes = "FoodPlan retains the source's onion, carrot and mushroom sequence, scales the amounts, and omits garlic and dry spices.",
                    coveredIngredientIds = setOf("onion", "carrot", "mushroom", "oil")
                ),
                PublishedTechniqueStep(
                    stepNumber = 4,
                    authoredStepSha256 = "d2989a46c22059bc02bfa84a29d48eb70adb7fd21d643f1d804fe438a54449c7",
                    publishedMethodSource = tinaVesic,
                    sourceMethodExcerpt = "Tina Vesić returns the seared pork to the pot, adds chopped fresh tomatoes and part of the stock, then simmers for about an hour and a half, adding more liquid as needed until the meat is fork-tender.",
                    sourceExcerptSha256 = "e24ec687bd7ce011711514deac9228c406f11beee1eca2456c98de857d7900e8",
                    applicabilityNotes = "FoodPlan keeps the pork-tomato braise and slow tenderizing process, uses water instead of stock, and verifies at least 71 °C at the centre of the largest pork piece.",
                    coveredIngredientIds = setOf("pork", "tomato")
                ),
                PublishedTechniqueStep(
                    stepNumber = 5,
                    authoredStepSha256 = "3a7b5d5200f9c16caafc1f045f16c6a365cd3040e3717e660ad42d75536d640a",
                    publishedMethodSource = olgaBuckwheat,
                    sourceMethodExcerpt = "Olga Nagorna presents buckwheat kasha as a savoury lunch or dinner side and names pork meatballs among the dishes it can accompany; she serves the cooked groats after the covered simmer and rest.",
                    sourceExcerptSha256 = "ce223808667da360fa5c6313122b59619006038ba02c89edd4190edb8acf80ed",
                    applicabilityNotes = "FoodPlan serves its hot pork-and-mushroom stew over this separately prepared buckwheat side, a documented grain-and-pork pairing rather than a claim that Olga published this full stew.",
                    coveredIngredientIds = setOf("pork", "buckwheat")
                )
            )
        ),
        RecipeDocumentaryReview(
            recipeId = "b5_beef_millet_tomato_bake",
            recipeFingerprintSha256 = "424d60b2e0508097ef6f0b729667885f25e22d30537125a69291c6e88ef209d1",
            publishedMethodSource = camilaBifeKoygua,
            methodSnapshotSha256 = "268b59cd4e1592f346fd35a68627e91b3e80ad1270ca432cc594be6eb674326e",
            methodSnapshotText = "Source-checked 2026-12-06. Camila Benitez's Paraguayan bife koygua places thin beef steak in a high-sided pan with onion and tomatoes, cooks the vegetables covered, then adds hot water and simmers until the beef and vegetables are tender. Eggs are cracked onto the stew and steamed covered; the author allows yolks to be cooked firm. Camila says potatoes and peppers may be omitted and serves the stew over rice. FoodPlan omits potatoes, peppers, garlic and bouillon, and composes the steak-and-egg stew with Martha Stewart's separately cooked covered millet method. Egg safety follows USDA FSIS: 71 °C for egg dishes: $fsisTemperatures.",
            methodApplicabilityNotes = "This composed adaptation uses Camila Benitez's thin-steak, tomato-onion pan stew and covered egg finish with Martha Stewart's two-to-one water-to-millet side. Camila explicitly allows omission of potatoes and peppers and accepts any thin steak; FoodPlan uses its pinned raw flank steak and substitutes millet for rice. Both egg and meat are cooked to a conservative 71 °C endpoint under USDA FSIS guidance: $fsisTemperatures. No source nutrition or cooked yield is transferred.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw beef flank steak 205 g, dry millet 75 g, raw tomato 220 g, raw onion 70 g, raw egg edible portion 55 g, sunflower oil 8 g"),
            independentlyRecalculatedRawNutrition = Nutrition(805.92, 62.317, 30.0475, 70.2615),
            publishedCookingFactors = listOf(
                PublishedCookingFactorEvidence(
                    ingredientId = "millet",
                    coveredRecipeStepNumbers = setOf(1),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 2.0,
                    sourceReference = milletYieldSourceReview,
                    sourceRecordLocator = "Section 2.4 method and Results text, 100 g → 200 g boiled grain; docs/qa/M2_MILLET_YIELD_SOURCE_CHECK_20261206.md",
                    ingredientState = "Study pearl millet; FoodPlan uses generic raw millet, FDC 169702",
                    cookingMethod = "Soak for 2 h, then pressure-cook for 15 min with two volumes of water",
                    applicabilityNotes = "Approximate component analogue only: the study specifies pearl millet, while FoodPlan's generic FDC 169702 millet entry does not pin a species. The study soaks and pressure-cooks; FoodPlan simmers without soaking. Do not infer an exact product match, beef yield, full dish mass, cooked nutrition, or retention.",
                    sourceFactSnapshot = "Anitha, Govindaraj & Kane-Potaka (2019), §2.4 reports 100 g of pearl millet soaked for 2 h, pressure-cooked for 15 min with two volumes of water, then weighed. The results state that this processing yielded 200 g boiled pearl millet from 100 g input, a 2.0 cooked/input mass ratio.",
                    sourceFactSha256 = "940adeb4221bbde96c8a4b4bc2002d1b47c80fc384317f045be14fba7a3b73f4",
                    sourceNumericValue = 2.0,
                    sourceNumericUnit = PublishedCookingFactorUnit.RATIO
                )
            ),
            methodBasis = RecipeMethodBasis.COMPOSED_PUBLISHED_TECHNIQUES,
            requiredCoreTemperatureC = 71,
            safeTemperatureSource = fsisTemperatures,
            composedTechniqueSteps = listOf(
                PublishedTechniqueStep(
                    stepNumber = 1,
                    authoredStepSha256 = "2bdba42fef310a009a6f4fad58bc96aa29a16d5d870217ce74ed99fe4e33c08e",
                    publishedMethodSource = marthaMillet,
                    sourceMethodExcerpt = "Martha Stewart Living combines one cup of millet with two cups of water, brings the saucepan to a simmer, covers it and cooks until tender for about 25 minutes, then rests it covered off heat for 10 minutes and fluffs it with a fork.",
                    sourceExcerptSha256 = "090cc3cc83e558536759aed53b8252081852f65640b651fe9a4e8c705ce66408",
                    applicabilityNotes = "FoodPlan follows the published dry-millet water ratio and covered simmer/rest; the separately cooked grain is not stirred into or counted as a cooked-yield measurement for the stew.",
                    coveredIngredientIds = setOf("millet")
                ),
                PublishedTechniqueStep(
                    stepNumber = 2,
                    authoredStepSha256 = "641fd06189ba24056e4a7329e039ae7f0e8e6123e7a97ab2b77f5b1e37714633",
                    publishedMethodSource = camilaBifeKoygua,
                    sourceMethodExcerpt = "Camila Benitez slices steak thinly, lays it in a wide high-sided pan with oil, onion and tomatoes, then covers the pan and cooks the vegetables and beef together for about 15 minutes, stirring occasionally.",
                    sourceExcerptSha256 = "07cc7a27180b065ba3b1f4a4d6e19253f3202a1a2ea69b03d9acb851cd702f37",
                    applicabilityNotes = "FoodPlan follows the thin-steak, onion and tomato pan method using its flank-steak ingredient; the source permits any thin steak and the recipe omits the optional garlic, peppers and added seasoning.",
                    coveredIngredientIds = setOf("beef", "oil", "onion", "tomato")
                ),
                PublishedTechniqueStep(
                    stepNumber = 3,
                    authoredStepSha256 = "185de89d78ffae52ccf9693807b9c33bb153f4d832eb57a581799e2150f9bb6a",
                    publishedMethodSource = camilaBifeKoygua,
                    sourceMethodExcerpt = "The published method adds hot water after the covered vegetable cook, brings the pan to a boil and simmers the stew until the beef is tender, replenishing water if the sauce begins to dry; its author says the potatoes may be omitted.",
                    sourceExcerptSha256 = "e614b03eca76be853a75782d56a59be41d8b756a6597df6386f86b23719a3abe",
                    applicabilityNotes = "FoodPlan omits the source's optional potatoes and therefore simmers until the thin flank strips are tender, adding water as needed to keep the tomato sauce moist.",
                    coveredIngredientIds = setOf("beef", "tomato", "onion")
                ),
                PublishedTechniqueStep(
                    stepNumber = 4,
                    authoredStepSha256 = "62c3985608d033bf135fadcb37bcdeb3d3f52fce5c5aa08aa6a394f1126e9f92",
                    publishedMethodSource = camilaBifeKoygua,
                    sourceMethodExcerpt = "Camila Benitez cracks eggs onto the hot stew, lowers the heat, covers the pan and cooks until the whites set; the author notes that the yolks can be cooked longer when a firm yolk is preferred.",
                    sourceExcerptSha256 = "7889f98f171f64c5c48b0838dcfa5afe2017634efafda79c7074edb0a017d6fb",
                    applicabilityNotes = "FoodPlan cooks both white and yolk fully and checks the egg-containing portion to at least 71 °C, the USDA FSIS minimum for egg dishes; Camila's runny-yolk preference is not copied.",
                    coveredIngredientIds = setOf("egg", "beef")
                ),
                PublishedTechniqueStep(
                    stepNumber = 5,
                    authoredStepSha256 = "c84bfd4f49baf1b6aa2227f8d254a5ded452713b5e87e8db7a5fa77767e6116e",
                    publishedMethodSource = marthaMillet,
                    sourceMethodExcerpt = "Martha Stewart Living finishes the covered millet by resting it off heat for 10 minutes and fluffing it with a fork; Camila Benitez serves the completed steak-and-egg stew over a cooked grain side.",
                    sourceExcerptSha256 = "569004741ae6d5f632683e568c6481c7b5fc60ae9cfa8fce85083233943ffe9f",
                    applicabilityNotes = "The separate millet technique replaces the rice suggested with Camila's stew. This is a declared side-grain substitution, not an assertion that either publisher authored the full FoodPlan combination.",
                    coveredIngredientIds = setOf("millet", "beef", "egg")
                )
            )
        ),
        RecipeDocumentaryReview(
            recipeId = "cur_turkey_potato_cheese_bake",
            recipeFingerprintSha256 = "39f69bc1d8a73697197539cc82c7c128044f79892816751ac7e22aee50949380",
            publishedMethodSource = apTurkeyCutlets,
            methodSnapshotSha256 = "1bee5126ad11dadd8016d8b97efbb8df920910511e938535777452b0ce9f6e0b",
            methodSnapshotText = "Source-checked 2026-12-06. The Associated Press republishes an Everyday Food magazine recipe in which potato pieces and button mushrooms are broiled on a pan, turned every five to six minutes, until tender and browned. Raw turkey cutlets are topped with Parmesan and broiled for six to eight minutes until opaque. FoodPlan substitutes Gouda for Parmesan and measured sunflower oil for bacon, scales the ingredients independently, and follows USDA FSIS poultry guidance requiring 74 °C: $fsisTemperatures.",
            methodApplicabilityNotes = "The Associated Press publication directly pairs raw turkey cutlets with potatoes, mushrooms and browned cheese under an oven broiler. FoodPlan follows that sequence, replaces Parmesan with Gouda, replaces bacon fat with measured sunflower oil, and scales the ingredients independently. The source's time is a guide only; USDA FSIS requires turkey to reach 74 °C at its thickest point: $fsisTemperatures.",
            reviewRecordReference = reviewRecord,
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes = rawInputs("raw potato 115 g, raw white button mushrooms 170 g, raw skinless turkey breast 170 g, Gouda cheese 15 g, sunflower oil 5 g"),
            independentlyRecalculatedRawNutrition = Nutrition(417.35, 51.5735, 12.3135, 26.2265),
            publishedCookingFactors = listOf(
                PublishedCookingFactorEvidence(
                    ingredientId = "potato",
                    coveredRecipeStepNumbers = setOf(1, 2),
                    factorType = PublishedCookingFactorType.FINISHED_YIELD,
                    factorValue = 0.81,
                    sourceReference = potatoYieldSourceReview,
                    sourceRecordLocator = "Table 21, PDF p. 32, potato with peel baked/barbecue (e/g); docs/qa/M2_POTATO_MASS_YIELD_SOURCE_CHECK_20261206.md",
                    ingredientState = "FoodPlan: raw skin-on potato FDC 170026; source category: fresh raw potato with peel",
                    cookingMethod = "Bognár category: baked with hot air or grill/broil/barbecue; FoodPlan: ~2.5 cm pieces under a top broiler for 20–25 min",
                    applicabilityNotes = "Approximate potato-component only. The source's category covers oven or grill/broil/barbecue but does not pin piece geometry, variety, broiler distance/intensity or this mixed tray. FoodPlan uses ~2.5 cm skin-on pieces with mushrooms and oil under a top broiler for 20–25 min. The tabulated 0.81 gross factor (including waste) is used for the skin-on potato component only; its 0.68 edible-part factor is not selected. Do not infer mushroom, turkey, cheese, oil uptake, finished bake mass, cooked nutrition, retention or retail cultivar/SKU equivalence.",
                    sourceFactSnapshot = "Bognár (2002), Table 21: “Potato, with peel, baked, barbecue”; raw product FR o.Z; cooking e/g. Yield factor including waste 0.81 ± 0.03; edible-part yield 0.68 ± 0.03; n=4. The report defines the yield factor as cooked weight divided by ready-to-cook ingredient weight, excluding cooking medium. Codes: e = oven hot-air cooking; g = grill/broil/barbecue.",
                    sourceFactSha256 = "f32fb8362dcaf276098aefd84a5196653c36b377a90f6a38452f200c541fa727",
                    sourceNumericValue = 0.81,
                    sourceNumericUnit = PublishedCookingFactorUnit.RATIO
                )
            ),
            methodBasis = RecipeMethodBasis.COMPOSED_PUBLISHED_TECHNIQUES,
            requiredCoreTemperatureC = 74,
            safeTemperatureSource = fsisTemperatures,
            composedTechniqueSteps = listOf(
                PublishedTechniqueStep(
                    stepNumber = 1,
                    authoredStepSha256 = "8d9aa02e9e876a68b5f4bb208ac9e4c08cf0790e2349151dab143a917b118e94",
                    publishedMethodSource = apTurkeyCutlets,
                    sourceMethodExcerpt = "The published recipe arranges red potato pieces and small white button mushrooms in a single layer on a broiler-safe pan, then seasons them with bacon, dried sage, salt and pepper.",
                    sourceExcerptSha256 = "1215b0d3843ad01e9b890fb5860b74e915a11733b49184c07873cb4fab182bc7",
                    applicabilityNotes = "FoodPlan keeps the potato-and-mushroom pan preparation, omits bacon and seasonings, and substitutes its measured sunflower oil.",
                    coveredIngredientIds = setOf("potato", "mushroom", "oil")
                ),
                PublishedTechniqueStep(
                    stepNumber = 2,
                    authoredStepSha256 = "26d8ecd421a8a26a4e981c196b98d4e4d549d135f509b5dc0d52d0ded22ff9bd",
                    publishedMethodSource = apTurkeyCutlets,
                    sourceMethodExcerpt = "The Everyday Food method broils the potatoes and mushrooms, turning them every five to six minutes, until the potatoes are tender and browned, about 20 to 25 minutes.",
                    sourceExcerptSha256 = "a96106129a330be003dd6464563b81b8b824566197e74892ec4692ca9b2ae733",
                    applicabilityNotes = "FoodPlan follows the same broiler, single-layer and turning method; the published range remains approximate and tenderness is the cue.",
                    coveredIngredientIds = setOf("potato", "mushroom")
                ),
                PublishedTechniqueStep(
                    stepNumber = 3,
                    authoredStepSha256 = "65e75030c8c609211e5b06ae25fd599644ae2f5b074a1b409e1bc84ea5528b55",
                    publishedMethodSource = apTurkeyCutlets,
                    sourceMethodExcerpt = "The recipe places raw turkey cutlets on the pan, seasons them, sprinkles grated Parmesan over the pieces, and broils until the cheese is golden and the turkey is opaque throughout, about six to eight minutes.",
                    sourceExcerptSha256 = "e6c27bcf1f8d5c9419665c8e0d866f677a095766f8332e61ee72cdccaad43f86",
                    applicabilityNotes = "FoodPlan follows the raw-cutlet and cheese-under-broiler method, using Gouda in place of the published Parmesan.",
                    coveredIngredientIds = setOf("turkey", "cheese")
                ),
                PublishedTechniqueStep(
                    stepNumber = 4,
                    authoredStepSha256 = "02770e12ccefaa4b408a9d602bc0e2864e2332a6f91caefce904156e0374fabe",
                    publishedMethodSource = fsisTemperatures,
                    sourceMethodExcerpt = "USDA FSIS says all poultry, including turkey breasts, should reach at least 165 °F (73.9 °C), checked with a food thermometer before removal from heat.",
                    sourceExcerptSha256 = "3af7533ff587f69e477dafc1774ad95406d3f151864f65b7ec74695409bbec11",
                    applicabilityNotes = "FoodPlan rounds the USDA endpoint to 74 °C and requires a check in the thickest turkey piece; the published clock time alone does not establish a safe temperature.",
                    coveredIngredientIds = setOf("turkey")
                ),
                PublishedTechniqueStep(
                    stepNumber = 5,
                    authoredStepSha256 = "1fc0ed681355b6068e210d3e05c1e4ba8dad5f012f066623f73fe2f32a7423bf",
                    publishedMethodSource = apTurkeyCutlets,
                    sourceMethodExcerpt = "The recipe transfers the cooked potato and mushrooms to a serving bowl, holds them warm, and serves them with the broiled turkey cutlets, alongside a mustard condiment.",
                    sourceExcerptSha256 = "84abe318918fd3523e5e63ff4e9dfc2f64c32d65f296102330b63f23aa1fc8c5",
                    applicabilityNotes = "FoodPlan follows the published side-and-cutlet serving arrangement and omits the optional mustard; it does not claim a measured cooked yield.",
                    coveredIngredientIds = setOf("potato", "mushroom", "turkey", "cheese")
                )
            )
        )
    ).associateBy { it.recipeId }
}
