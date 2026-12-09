package com.foodplan.domain

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

/**
 * Runs the production limited-budget selector against captured official public
 * retailer offers and the real deterministic seven-day planner output.
 * The export is a partial-basket observation, not a checkout quote or diet
 * adequacy result.
 */
object M3LimitedBudgetActualWeekExport {
    private data class CapturedOffer(
        val offer: RetailerOffer,
        val sourceSha256: String
    )

    @JvmStatic fun main(args: Array<String>) {
        require(args.size == 4) {
            "Provide offer TSV, budget rubles, evaluation epoch milliseconds, and output JSON paths"
        }
        val offerPath = Path.of(args[0])
        val budgetRub = args[1]
        val evaluatedAtEpochMs = args[2].toLongOrNull()
            ?: error("Invalid evaluation time: ${args[2]}")
        val outputPath = Path.of(args[3])
        require(Files.isRegularFile(offerPath)) { "Missing captured offer file: $offerPath" }

        val capturedOffers = Files.readAllLines(offerPath, StandardCharsets.UTF_8)
            .drop(1)
            .filter { it.isNotBlank() }
            .mapIndexed { index, row -> parseOffer(row, index + 2) }
        val offers = capturedOffers.map { it.offer }
        val profile = M3ActualWeekExport.fixtureProfile().copy(budgetRub = budgetRub)
        val plan = SevenDayPlanner.plan(profile) as? PlanningResult.Success
            ?: error("M3 fixture profile did not produce a seven-day plan")
        val needs = ShoppingAggregation.fromDays(plan.days, profile.household.toInt())
            .filter { it.grams > 0 }
        require(plan.shopping == ShoppingAggregation.fromDays(
            plan.days, profile.household.toInt()
        )) { "Production plan and canonical weekly needs differ" }

        val basket = LimitedBudgetFoodPlanner.choose(
            profile = profile,
            store = "Магнит",
            offers = offers,
            manualPricesKopeks = emptyMap(),
            nowEpochMs = evaluatedAtEpochMs,
            calorieTargetPerPerson = plan.calorieTargetEstimate,
            plannedNeeds = needs
        )
        val eligiblePublicOffers = RetailerOfferChecks.unambiguousOffers(
            offers, profile.city, "Магнит", evaluatedAtEpochMs
        )
        val json = buildString {
            appendLine("{")
            appendLine("  \"schema_version\": 1,")
            appendLine("  \"origin\": \"PRODUCTION_M3_WEEK_AND_MAGNIT_PUBLIC_PAGES\",")
            appendLine("  \"evaluated_at_epoch_ms\": $evaluatedAtEpochMs,")
            appendLine("  \"days\": ${plan.days.size},")
            appendLine("  \"meals\": ${plan.days.sumOf { it.meals.size }},")
            appendLine("  \"planned_ingredient_count\": ${needs.size},")
            appendLine("  \"captured_public_offer_count\": ${capturedOffers.size},")
            appendLine("  \"unambiguous_offer_count\": ${eligiblePublicOffers.size},")
            appendLine("  \"budget_kopeks\": ${basket.budgetKopeks},")
            appendLine("  \"spent_kopeks\": ${basket.spentKopeks},")
            appendLine("  \"limited_basket_status\": ${quote(basket.status.name)},")
            appendLine("  \"prices_are_checkout_verified\": false,")
            appendLine("  \"allergen_labels_verified\": false,")
            appendLine("  \"full_week_total_kopeks\": null,")
            appendLine("  \"full_week_within_budget\": null,")
            appendLine("  \"dietary_adequacy_verified\": false,")
            appendLine("  \"planned_needs\": [")
            appendLine(needs.mapIndexed { index, need ->
                "    {\"ingredient_id\": ${quote(need.ingredient.id)}, " +
                    "\"display_name\": ${quote(ShoppingDisplayNames.forIngredient(need.ingredient.id))}, " +
                    "\"grams\": ${need.grams}}" +
                    if (index == needs.lastIndex) "" else ","
            }.joinToString("\n"))
            appendLine("  ],")
            appendLine("  \"selected_products\": [")
            appendLine(basket.lines.mapIndexed { index, line ->
                val unitPrice = line.totalKopeks / line.packages
                require(line.totalKopeks % line.packages == 0L) {
                    "Selected package line has a non-integral unit price"
                }
                val source = capturedOffers.singleOrNull { captured ->
                    captured.offer.ingredientId == line.ingredientId &&
                        captured.offer.productName == line.productName &&
                        captured.offer.packGrams == line.packageGrams &&
                        captured.offer.priceKopeks == unitPrice
                } ?: error("Selected product lacks one exact captured public source: ${line.productName}")
                "    {" +
                    "\"ingredient_id\": ${quote(line.ingredientId)}, " +
                    "\"product_title\": ${quote(line.productName)}, " +
                    "\"product_url\": ${quote(source.offer.productUrl)}, " +
                    "\"source_sha256\": ${quote(source.sourceSha256)}, " +
                    "\"package_grams\": ${line.packageGrams}, " +
                    "\"packages\": ${line.packages}, " +
                    "\"unit_price_kopeks\": $unitPrice, " +
                    "\"line_cost_kopeks\": ${line.totalKopeks}, " +
                    "\"price_origin\": ${quote(line.origin.name)}}" +
                    if (index == basket.lines.lastIndex) "" else ","
            }.joinToString("\n"))
            appendLine("  ],")
            appendLine("  \"uncovered_weekly_needs\": [")
            appendLine(basket.uncoveredWeeklyNeeds.mapIndexed { index, gap ->
                "    {" +
                    "\"ingredient_id\": ${quote(gap.ingredientId)}, " +
                    "\"display_name\": ${quote(gap.displayName)}, " +
                    "\"required_grams\": ${gap.requiredGrams}, " +
                    "\"covered_grams\": ${gap.coveredGrams}, " +
                    "\"uncovered_grams\": ${gap.uncoveredGrams}, " +
                    "\"reason\": ${quote(gap.reason.name)}}" +
                    if (index == basket.uncoveredWeeklyNeeds.lastIndex) "" else ","
            }.joinToString("\n"))
            appendLine("  ],")
            appendLine("  \"raw_nutrition_estimate\": {")
            appendLine("    \"kcal\": ${basket.totalNutritionEstimate.kcal},")
            appendLine("    \"protein_g\": ${basket.totalNutritionEstimate.protein},")
            appendLine("    \"fat_g\": ${basket.totalNutritionEstimate.fat},")
            appendLine("    \"carbs_g\": ${basket.totalNutritionEstimate.carbs}")
            appendLine("  },")
            appendLine("  \"energy_equivalent_days\": ${numberOrNull(basket.equivalentDaysByCalories)},")
            appendLine("  \"remaining_week_energy_gap_kcal\": ${numberOrNull(basket.remainingWeekEnergyGapKcal)},")
            appendLine("  \"missing_food_groups\": [${basket.missingFoodGroups.sortedBy { it.ordinal }
                .joinToString(", ") { quote(it.name) }}],")
            appendLine("  \"warnings\": [${basket.warnings.joinToString(", ") { quote(it) }}],")
            appendLine("  \"scope\": ${quote(
                "Partial food basket from captured public prices and the production M3 week; " +
                    "not a checkout total, allergen clearance, or proof of dietary adequacy."
            )}")
            appendLine("}")
        }
        outputPath.parent?.let(Files::createDirectories)
        Files.writeString(outputPath, json, StandardCharsets.UTF_8)
        println("M3 public-price budget pilot: ${plan.days.size} days, " +
            "${plan.days.sumOf { it.meals.size }} meals, ${needs.size} ingredients, " +
            "${basket.lines.size} selected products, ${basket.uncoveredWeeklyNeeds.size} needs uncovered; " +
            "checkout total and dietary adequacy remain UNKNOWN.")
    }

    private fun parseOffer(row: String, lineNumber: Int): CapturedOffer {
        val columns = row.split('\t')
        require(columns.size == 7) { "Expected seven tab-separated fields on offer line $lineNumber" }
        val ingredientId = columns[0]
        val title = columns[1]
        val url = columns[2]
        val packRaw = columns[3]
        val priceRaw = columns[4]
        val observedRaw = columns[5]
        val sourceSha256 = columns[6]
        require(sourceSha256.matches(Regex("[a-f0-9]{64}"))) {
            "Invalid source SHA-256 on offer line $lineNumber"
        }
        val packGrams = packRaw.toIntOrNull()?.takeIf { it > 0 }
            ?: error("Invalid pack mass on offer line $lineNumber")
        val priceKopeks = priceRaw.toLongOrNull()?.takeIf { it > 0 }
            ?: error("Invalid package price on offer line $lineNumber")
        val observedAtEpochMs = observedRaw.toLongOrNull()
            ?: error("Invalid observation time on offer line $lineNumber")
        require(listOf(ingredientId, title, url).none { it.isBlank() || it.any(Char::isISOControl) }) {
            "Invalid text field on offer line $lineNumber"
        }
        return CapturedOffer(
            RetailerOffer(
                ingredientId = ingredientId,
                storeName = "Магнит",
                city = "Санкт-Петербург",
                productName = title,
                productUrl = url,
                packGrams = packGrams,
                priceKopeks = priceKopeks,
                observedAtEpochMs = observedAtEpochMs,
                addressSelectedByUser = false,
                availability = ListingAvailability.UNKNOWN
            ),
            sourceSha256
        )
    }

    private fun quote(value: String): String = "\"" + value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t") + "\""

    private fun numberOrNull(value: Double?): String =
        value?.takeIf { it.isFinite() }?.toString() ?: "null"
}
