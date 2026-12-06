package com.foodplan.domain

/**
 * Manually reviewed, externally published cooking methods. This registry is
 * intentionally small: never promote 150 draft recipes merely because they
 * have generated instructions or nutrient URLs.
 *
 * Each fingerprint and evidence SHA is a frozen literal verified independently
 * of the runtime recipe calculation. A change to a method invalidates it.
 */
object M2PublishedMethodReviews {
    private const val omeletteCapture =
        "Captured method facts from 1000.menu/cooking/50028-omlet-s-pomidorami-na-skovorode on 2026-10-24: " +
        "the published tomato omelette uses eggs, milk, tomatoes and olive oil. " +
        "Tomatoes are prepared and softened in a skillet first; eggs are mixed with milk separately; " +
        "the liquid egg mixture is poured into the pan and cooked covered until set. " +
        "FoodPlan adaptation omits optional seasoning, uses sunflower rather than olive oil, " +
        "and changes ingredient weights without reversing the published method."

    val reviews: Map<String, RecipeDocumentaryReview> = listOf(
        RecipeDocumentaryReview(
            recipeId = "cur_omelette_tomato",
            // Frozen hash of name, raw ingredients, steps, equipment and times.
            recipeFingerprintSha256 =
                "8f711d7e9336b2d01cfaa37731fb51d10c784f225642d5a867fd32c7fb693592",
            publishedMethodSource =
                "https://1000.menu/cooking/50028-omlet-s-pomidorami-na-skovorode",
            // Digest of the factual METHOD EXCERPT above; NOT the page HTML.
            methodSnapshotSha256 =
                "14731f00cdb252a84b9bc3f0114ebe767d28bae170d434cb35864c7346b0f2ce",
            methodSnapshotText = omeletteCapture,
            methodApplicabilityNotes =
                "Same egg-milk mixture and tomato-first covered-skillet technique; " +
                "FoodPlan uses 120 g edible egg, 40 g milk, 120 g tomato and 6 g " +
                "sunflower oil rather than the publication's different quantities, " +
                "olive oil and optional seasoning. Time is 16 rather than 12 min. " +
                "No equivalence of egg count to edible mass or oil mL to grams claimed.",
            reviewRecordReference =
                "https://github.com/xxiamadelxx-blip/foodplan-ai/blob/m4/integrated-retail-20261022/docs/qa/M2_FIRST_DOCUMENTARY_REVIEW_20261024.md",
            nutritionBasis = RecipeNutritionBasis.RAW_EDIBLE_INPUT_ESTIMATE,
            nutritionCalculationNotes =
                "Independent exact decimal sum of raw edible egg 120g, milk 40g, " +
                "raw tomato 120g and sunflower oil 6g, each multiplied by published " +
                "per-100g pinned ingredient values from FDC IDs 748967, 172217, " +
                "170457, 171025. Oil stays edible grams, egg excludes shell. " +
                "Cooked nutrient retention, finished dish yield and SKU safety UNKNOWN.",
            // Independently recomputed from pinned per-100g nutrient values.
            independentlyRecalculatedRawNutrition =
                Nutrition(270.64, 17.196, 19.5, 7.732)
        )
    ).associateBy { it.recipeId }.let { base ->
        val batch = M2PublishedMethodReviewBatch20261024.reviews
        require(base.keys.intersect(batch.keys).isEmpty()) {
            "M2 documentary records cannot override previously reviewed recipes"
        }
        (base + batch).let { firstFive ->
            val thirdBatch = M2PublishedMethodReviewBatch3_20261024.reviews
            require(firstFive.keys.intersect(thirdBatch.keys).isEmpty()) {
                "M2 published-method batches must never override prior evidence"
            }
            (firstFive + thirdBatch).let { firstEight ->
                val bulk = M2PublishedMethodBulk20261024.reviews
                require(firstEight.keys.intersect(bulk.keys).isEmpty()) {
                    "Bulk intake must never override earlier accepted source evidence"
                }
                (firstEight + bulk).let { known ->
                    val next = M2PublishedMethodBulkSecond20261024.reviews
                    require(known.keys.intersect(next.keys).isEmpty()) {
                        "M2 cannot override previously accepted source evidence"
                    }
                    (known + next).let { accepted39 ->
                        val thirdBulk = M2PublishedMethodBulkThird20261025.reviews
                        require(accepted39.keys.intersect(thirdBulk.keys).isEmpty()) {
                            "Documentary bulk intake cannot shadow earlier reviews"
                        }
                        (accepted39 + thirdBulk).let { existing48 ->
                            val newBulk = M2PublishedMethodBulkFourth20261025.reviews
                            require(existing48.keys.intersect(newBulk.keys).isEmpty()) {
                                "M2 source evidence for a recipe ID cannot be overwritten by a later bulk"
                            }
                            (existing48 + newBulk).let { accepted66 ->
                                val fifth = M2PublishedMethodBulkFifth20261025.reviews
                                require(accepted66.keys.intersect(fifth.keys).isEmpty()) {
                                    "An independently published M2 method cannot replace an accepted older review"
                                }
                                (accepted66 + fifth).let { accepted75 ->
                                    val sixth = M2PublishedMethodBulkSixth20261026.reviews
                                    require(accepted75.keys.intersect(sixth.keys).isEmpty()) {
                                        "Sixth batch must not override existing recipe source evidence"
                                    }
                                    (accepted75 + sixth).let { accepted87 ->
                                        val composed = M2PublishedMethodComposed20261026.reviews
                                        require(accepted87.keys.intersect(composed.keys).isEmpty()) {
                                            "A composed method cannot override a prior published recipe method"
                                        }
                                        (accepted87 + composed).let { accepted89 ->
                                            val additional = M2PublishedMethodAdditionalDirect20261026.reviews
                                            require(accepted89.keys.intersect(additional.keys).isEmpty()) {
                                                "Additional source methods cannot override any accepted authored review"
                                            }
                                            (accepted89 + additional).let { accepted91 ->
                                                val seventh = M2PublishedMethodBulkSeventh20261205.reviews
                                                require(accepted91.keys.intersect(seventh.keys).isEmpty()) {
                                                    "Seventh source-review batch cannot override accepted recipe evidence"
                                                }
                                                (accepted91 + seventh).let { accepted105 ->
                                                    val eighth = M2PublishedMethodBulkEighth20261205.reviews
                                                    require(accepted105.keys.intersect(eighth.keys).isEmpty()) {
                                                        "Eighth source-review batch cannot override accepted recipe evidence"
                                                    }
                                                    (accepted105 + eighth).let { accepted118 ->
                                                        val ninth = M2PublishedMethodBulkNinth20261205.reviews
                                                        require(accepted118.keys.intersect(ninth.keys).isEmpty()) {
                                                            "Ninth source-review batch cannot override accepted recipe evidence"
                                                        }
                                                        (accepted118 + ninth).let { accepted133 ->
                                                            val tenth = M2PublishedMethodBulkTenth20261205.reviews
                                                            require(accepted133.keys.intersect(tenth.keys).isEmpty()) {
                                                                "Tenth source-review batch cannot override accepted recipe evidence"
                                                            }
                                                            (accepted133 + tenth).let { accepted139 ->
                                                                val eleventh = M2PublishedMethodBulkEleventh20261205.reviews
                                                                require(accepted139.keys.intersect(eleventh.keys).isEmpty()) {
                                                                    "Eleventh source-review batch cannot override accepted recipe evidence"
                                                                }
                                                                (accepted139 + eleventh).let { accepted143 ->
                                                                    val twelfth = M2PublishedMethodBulkTwelfth20261206.reviews
                                                                    require(accepted143.keys.intersect(twelfth.keys).isEmpty()) {
                                                                        "Twelfth source-review batch cannot override accepted recipe evidence"
                                                                    }
                                                                    (accepted143 + twelfth).let { accepted146 ->
                                                                        val thirteenth = M2PublishedMethodBulkThirteenth20261206.reviews
                                                                        require(accepted146.keys.intersect(thirteenth.keys).isEmpty()) {
                                                                            "Thirteenth source-review batch cannot override accepted recipe evidence"
                                                                        }
                                                                        accepted146 + thirteenth
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
