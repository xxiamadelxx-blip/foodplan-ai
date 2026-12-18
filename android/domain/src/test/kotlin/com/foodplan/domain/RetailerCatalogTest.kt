package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class RetailerCatalogTest {
    @Test fun countAndVolumePacksNeedMatchingTitleAndCatalogPackage() {
        assertEquals(PurchasePack(PurchaseUnit.PIECE, 10),
            CatalogValueParser.purchasePack("Яйцо куриное С1, 10шт", "10 шт"))
        assertEquals(PurchasePack(PurchaseUnit.MILLILITRE, 900),
            CatalogValueParser.purchasePack("Масло подсолнечное, 900мл", "900 мл"))
        assertEquals(PurchasePack(PurchaseUnit.MILLILITRE, 1000),
            CatalogValueParser.purchasePack("Масло подсолнечное, 1л", "1 л"))
        assertNull(CatalogValueParser.purchasePack("Масло подсолнечное, 1л", "900 мл"))
        assertNull(CatalogValueParser.purchasePack("Яйцо куриное, 10шт", "15 шт"))
        assertNull(CatalogValueParser.purchasePack("Масло подсолнечное, 900мл", "900г"))
        assertNull(CatalogValueParser.purchasePack("Масло 0.75л и 250мл", "1 л"))
    }

    @Test fun parsesRenderedMagnitCatalogueExamples() {
        assertEquals(8999L,CatalogValueParser.parseDisplayedRubles("89,99 ₽"))
        assertEquals(17999L,CatalogValueParser.parseDisplayedRubles("179,99 ₽"))
        assertEquals(500,CatalogValueParser.packageGrams("Сода пищевая 500г в ассортименте"))
        assertEquals(800,CatalogValueParser.packageGrams("Рис Националь Здоровье 800г"))
        assertEquals(2500,CatalogValueParser.packageGrams("Картофель фасованный 2.5кг"))
        assertEquals(400,CatalogValueParser.packageGrams("Рис сухой 5х80 г"))
        assertEquals(450,CatalogValueParser.packageGrams("Крупа 3×150г"))
        assertEquals(1000,CatalogValueParser.packageGrams("Гречка 2 по 500 г"))
        assertEquals(1500,CatalogValueParser.packageGrams("Пшено 2x0,75 кг"))
        assertNull(CatalogValueParser.packageGrams("Молоко 1л"))
        assertNull(CatalogValueParser.packageGrams("Цена за 1 шт"))
        assertNull(CatalogValueParser.parseDisplayedRubles("сегодня"))
    }
    private fun offer(store: String="Магнит",city: String="Санкт-Петербург",
        grams: Int=800,price: Long=17999L,timestamp: Long=100_000L,
        addressConfirmed:Boolean=true) =
        RetailerOffer("rice",store,city,"Рис 800г","https://magnit.ru/product/100-rice",
            grams,price,timestamp,addressConfirmed)
    private val rice = OfflineRecipes.ingredients.getValue("rice")
    private val shopping = listOf(ShoppingNeed(rice,950,2))
    @Test fun observedPackSizeOverridesCatalogueAssumption() {
        val quote=RetailerBasketPricing.estimate(shopping,listOf(offer()),
            "Санкт-Петербург","Магнит","1000",110_000L)
        assertEquals(2L,quote.lines.single().packages)
        assertEquals(800,quote.lines.single().chosenPackGrams)
        assertEquals(35998L,quote.knownTotalKopeks)
        assertEquals(false,quote.verifiedForCheckout)
        assertEquals(true,quote.budgetEstimate)
    }
    @Test fun userEnteredPriceUsesOnlyThePackSizeTheUserDeclared() {
        val quote = RetailerBasketPricing.estimate(
            shopping, emptyList(), "Санкт-Петербург", "Пятёрочка", "1000", 110_000L,
            manualPriceKopeksByIngredient = mapOf("rice" to 4_500L),
            manualPackGramsByIngredient = mapOf("rice" to 500)
        )

        val line = quote.lines.single()
        assertEquals(2L, line.packages)
        assertEquals(500, line.chosenPackGrams)
        assertEquals(9_000L, line.costKopeks)
        assertEquals(50L, line.remainderGrams)
        assertEquals(BasketPriceSource.USER_ENTERED, line.priceSource)
        assertFalse(quote.verifiedForCheckout)
    }

    @Test fun manualPriceWithoutUserDeclaredPackSizeStaysUnknown() {
        val quote = RetailerBasketPricing.estimate(
            shopping, emptyList(), "Санкт-Петербург", "Пятёрочка", "1000", 110_000L,
            manualPriceKopeksByIngredient = mapOf("rice" to 4_500L)
        )

        assertEquals(1, quote.missingLines)
        assertNull(quote.lines.single().costKopeks)
        assertNull(quote.budgetEstimate)
    }

    @Test fun manuallyDeclaredDrainedChickpeaMassStaysAUserEstimate() {
        val chickpeaNeed = ShoppingNeed(
            OfflineRecipes.ingredients.getValue("chickpeas"), 450, 1
        )
        // Synthetic catalog row: title gives only gross can mass. It cannot
        // take precedence over the user's explicit drained-mass label entry.
        val grossCanOffer = RetailerOffer(
            "chickpeas", "Магнит", "Санкт-Петербург", "Нут консервированный 400 г",
            "https://magnit.ru/product/test-chickpeas-400", 400, 1L, 100_000L, false
        )
        val quote = RetailerBasketPricing.estimate(
            listOf(chickpeaNeed), listOf(grossCanOffer), "Санкт-Петербург", "Магнит",
            "1000", 110_000L,
            manualPriceKopeksByIngredient = mapOf("chickpeas" to 5_999L),
            manualPackGramsByIngredient = mapOf("chickpeas" to 240)
        )

        val line = quote.lines.single()
        assertEquals(2L, line.packages)
        assertEquals(240, line.chosenPackGrams)
        assertEquals(11_998L, line.costKopeks)
        assertEquals(30L, line.remainderGrams)
        assertEquals(BasketPriceSource.USER_ENTERED, line.priceSource)
        assertNull(line.productName)
        assertNull(line.productUrl)
        assertFalse(quote.verifiedForCheckout)
    }

    @Test fun retailerCanMassNeedsExplicitDrainedMassBeforeMatchingRecipeGrams() {
        val need = ShoppingNeed(OfflineRecipes.ingredients.getValue("chickpeas"), 450, 1)
        val gross = RetailerOffer(
            "chickpeas", "Магнит", "Санкт-Петербург", "Нут консервированный 400 г",
            "https://magnit.ru/product/test-chickpeas-gross", 400, 5_999L, 100_000L,
            false
        )
        val declaredDrained = gross.copy(
            productName = "Нут консервированный 400 г, масса основного продукта 240 г",
            productUrl = "https://magnit.ru/product/test-chickpeas-drained",
            packGrams = 240
        )

        assertFalse(RetailerOfferChecks.isUsable(
            gross, "chickpeas", "Санкт-Петербург", "Магнит", 110_000L
        ))
        assertTrue(RetailerOfferChecks.isUsable(
            declaredDrained, "chickpeas", "Санкт-Петербург", "Магнит", 110_000L
        ))

        val quote = RetailerBasketPricing.estimate(
            listOf(need), listOf(declaredDrained), "Санкт-Петербург", "Магнит",
            "1000", 110_000L
        )
        assertEquals(2L, quote.lines.single().packages)
        assertEquals(240, quote.lines.single().chosenPackGrams)
        assertEquals(BasketPriceSource.RETAILER_OBSERVATION,
            quote.lines.single().priceSource)
    }

    @Test fun visibleVkusvillPackageQuoteCanPriceWholePacksWithoutClaimingStock() {
        val now = 900_000L
        val need = ShoppingNeed(OfflineRecipes.ingredients.getValue("oats"), 650, 1)
        val offer = RetailerOffer(
            "oats", "ВкусВилл", "Санкт-Петербург",
            "Хлопья овсяные 400 г",
            "https://vkusvill.ru/goods/khlopya-ovsyanye-64315/",
            400, 6_500L, now, false, ListingAvailability.UNKNOWN
        )

        assertTrue(RetailerOfferChecks.isUsable(
            offer, "oats", "Санкт-Петербург", "ВкусВилл", now
        ))
        val quote = RetailerBasketPricing.estimate(
            listOf(need), listOf(offer), "Санкт-Петербург", "ВкусВилл", "1000", now
        )

        assertEquals(2L, quote.lines.single().packages)
        assertEquals(400, quote.lines.single().chosenPackGrams)
        assertEquals(13_000L, quote.lines.single().costKopeks)
        assertEquals(150L, quote.lines.single().remainderGrams)
        assertEquals(ListingAvailability.UNKNOWN, offer.availability)
        assertFalse(quote.verifiedForCheckout)
    }

    @Test fun currentObservedStoreQuoteTakesPrecedenceOverPersonalEstimate() {
        val quote = RetailerBasketPricing.estimate(
            shopping, listOf(offer(grams = 800, price = 5_000L)),
            "Санкт-Петербург", "Магнит", "1000", 110_000L,
            manualPriceKopeksByIngredient = mapOf("rice" to 1_000L),
            manualPackGramsByIngredient = mapOf("rice" to 100)
        )

        val line = quote.lines.single()
        assertEquals(2L, line.packages)
        assertEquals(800, line.chosenPackGrams)
        assertEquals(10_000L, line.costKopeks)
        assertEquals(BasketPriceSource.RETAILER_OBSERVATION, line.priceSource)
    }
    @Test fun chainEstimateNeverRequiresSameCityOrDeliveryAddress() {
        for (entry in listOf(offer(city="Москва"),offer(addressConfirmed=false))) {
            val quote=RetailerBasketPricing.estimate(shopping,listOf(entry),
                "Санкт-Петербург","Магнит","1000",110_000L)
            assertEquals(true, quote.budgetEstimate)
            assertEquals(0, quote.missingLines)
            assertFalse(quote.verifiedForCheckout)
        }
        val wrongChain=RetailerBasketPricing.estimate(shopping,
            listOf(offer(store="Лента")),"Санкт-Петербург","Магнит","1000",110_000L)
        assertNull(wrongChain.budgetEstimate)
        assertEquals(1,wrongChain.missingLines)
    }
    @Test fun stalePriceMustNotBeUsed() {
        val quote=RetailerBasketPricing.estimate(shopping,listOf(offer()),
            "Санкт-Петербург","Магнит","1000",
            100_000L + RetailerBasketPricing.MAX_OFFER_AGE_MS + 1)
        assertNull(quote.budgetEstimate)
    }
    @Test fun unpricedLinesAreNeverFreeProducts() {
        val quote=RetailerBasketPricing.estimate(shopping,emptyList(),
            "Санкт-Петербург","Магнит","500",110_000)
        assertEquals(0L,quote.knownTotalKopeks)
        assertEquals(1,quote.missingLines)
        assertNull(quote.budgetEstimate)
    }
    @Test fun knownPriceLowerBoundAloneProvesBudgetExceededButFullQuoteUnknown() {
        val chicken = OfflineRecipes.ingredients.getValue("chicken")
        val week = shopping + ShoppingNeed(chicken, 400, 1)
        val result = RetailerBasketPricing.estimate(
            week, listOf(offer()), "Санкт-Петербург", "Магнит", "100", 110000L,
            indicativePriceOnly = true)
        assertEquals(1, result.missingLines)
        assertNull(result.budgetEstimate)
        assertEquals(35998L, result.knownTotalKopeks)
        assertTrue(result.knownSubtotalExceedsBudget)
    }

    @Test fun retailerQuotePreservesTimestampForFreshnessDisplay() {
        val observedAt = 105_000L
        val quote = RetailerBasketPricing.estimate(
            shopping, listOf(offer(timestamp = observedAt)),
            "Санкт-Петербург", "Магнит", "500", 110_000L,
            indicativePriceOnly = true
        )
        assertEquals(observedAt, quote.lines.single().observedAtEpochMs)
    }

    @Test fun quotedPriceIsNotCheckoutPrice() {
        val quote=RetailerBasketPricing.estimate(shopping,
            listOf(offer(price=99999L)),"Санкт-Петербург","Магнит","100",110_000L)
        assertEquals(false,quote.budgetEstimate)
        assertFalse(quote.verifiedForCheckout)
    }
    @Test fun unrelatedSodaCannotBeSilentlyPricedAsRice() {
        assertFalse(RetailerProductMatcher.matchesIngredient("rice","Сода пищевая 500г"))
        assertTrue(RetailerProductMatcher.matchesIngredient("rice","Рис Националь Золотистый 900г"))
        assertFalse(RetailerProductMatcher.matchesIngredient("rice","Рисовый уксус 400мл"))
        assertTrue(RetailerProductMatcher.matchesIngredient("buckwheat","Гречка ядрица 900г"))
    }

    @Test fun salmonMatcherAcceptsInflectedOfficialRawFilletTitle() {
        assertTrue(RetailerProductMatcher.matchesIngredient(
            "salmon", "Филе лосося с кожей 700г"))
        assertTrue(RetailerProductMatcher.matchesIngredient(
            "salmon", "Филе сёмги охлажденное 400г"))
        // The pinned nutrition basis is raw; the catalog must not silently
        // promote a generic frozen product to nutritional equivalence.
        assertFalse(RetailerProductMatcher.matchesIngredient(
            "salmon", "Филе сёмги замороженное 400г"))
        assertFalse(RetailerProductMatcher.matchesIngredient(
            "salmon", "Филе минтая 700г"))
    }

    @Test fun mismatchedProductNamesNeverConvertPotatoOrSodaPriceToRice() {
        val counterfeit=offer(price=100L).copy(productName="Сода пищевая 800г")
        val quote=RetailerBasketPricing.estimate(shopping,listOf(counterfeit),
            "Санкт-Петербург","Магнит","100",110_000L)
        assertEquals(1,quote.missingLines)
        assertNull(quote.budgetEstimate)
        assertNull(quote.lines.single().costKopeks)
    }

    @Test fun soldOutOrUntrustedRetailerLinksAreNeverAcceptedAsCheapOffers() {
        val invalid=listOf(
            offer(price=100L).copy(availability=ListingAvailability.OUT_OF_STOCK),
            offer(price=100L).copy(productUrl="https://fake-magnit.ru/product/rice"),
            offer(price=100L).copy(productUrl="https://magnit.ru@evil.test/product/rice"),
            offer(price=100L).copy(productUrl="https://magnit.ru/product/rice#old"),
            offer(price=100L).copy(ratingStars=Double.NaN),
            offer(price=100L).copy(reviewCount=-1)
        )
        invalid.forEach { bad ->
            val quote=RetailerBasketPricing.estimate(shopping,listOf(bad),
                "Санкт-Петербург","Магнит","100",110_000L)
            assertEquals(bad.toString(),1,quote.missingLines)
            assertNull(bad.toString(),quote.budgetEstimate)
        }
    }

    @Test fun everyBudgetPathRejectsUncanonicalSkuUrlsAndPreservesUnknownCost() {
        val malicious = listOf(
            "https://magnit.ru/product/rice?source=discount",
            "https://magnit.ru/product/rice#old",
            "https://magnit.ru/product/rice/other",
            "https://magnit.ru/product/%72ice",
            "https://magnit.ru.evil.example/product/rice",
            "https://magnit.ru/product/../rice",
            "https://magnit.ru/product/rice@store",
            "http://magnit.ru/product/rice"
        )
        for (url in malicious) {
            val bad = offer(price = 100L).copy(productUrl = url)
            assertFalse(url, RetailerOfferChecks.isUsable(
                bad, "rice", "Санкт-Петербург", "Магнит", 110_000L
            ))
            val basket = RetailerBasketPricing.estimate(
                shopping, listOf(bad), "Санкт-Петербург", "Магнит", "100", 110_000L
            )
            assertEquals(url, 1, basket.missingLines)
            assertNull(url, basket.budgetEstimate)
            val optimized = BudgetBasketOptimizer.choose(
                shopping, listOf(bad), "Санкт-Петербург", "Магнит", 100L, 110_000L
            )
            assertNull(url, optimized.fitsBudget)
        }
        val vkusBad = offer(store = "ВкусВилл").copy(
            productUrl = "https://vkusvill.ru/goods/ris-bez-arkticula/"
        )
        assertFalse(RetailerOfferChecks.isUsable(
            vkusBad, "rice", "Санкт-Петербург", "ВкусВилл", 110_000L
        ))
        val vkusQuery = vkusBad.copy(
            productUrl = "https://vkusvill.ru/goods/ris-800-g-12345/?promo=1"
        )
        assertFalse(RetailerOfferChecks.isUsable(
            vkusQuery, "rice", "Санкт-Петербург", "ВкусВилл", 110_000L
        ))
    }

    @Test fun acceptedKnownShopQuotesStayEstimatesNotConfirmedCheckout() {
        val vkusvill=offer(store="ВкусВилл",price=9000L)
            .copy(productUrl="https://vkusvill.ru/goods/ris-800-g-12345/")
        val quote=RetailerBasketPricing.estimate(shopping,listOf(vkusvill),
            "Санкт-Петербург","ВкусВилл","356",110_000L)
        assertEquals(18_000L,quote.knownTotalKopeks)
        assertEquals(true,quote.budgetEstimate)
        assertFalse(quote.verifiedForCheckout)
        val unsupported=RetailerBasketPricing.estimate(shopping,
            listOf(vkusvill.copy(storeName="Лента")),
            "Санкт-Петербург","Лента","356",110_000L)
        assertNull(unsupported.budgetEstimate)
    }

    @Test fun conflictingPricesForOneOfficialSkuNeverProduceFalseBudgetQuote() {
        val first = offer(price = 9_000L)
        val contradictory = first.copy(priceKopeks = 100L, observedAtEpochMs = 100_001L)
        val quote = RetailerBasketPricing.estimate(
            shopping, listOf(first, contradictory), "Санкт-Петербург",
            "Магнит", "100", 110_000L
        )
        assertEquals(1, quote.missingLines)
        assertNull(quote.budgetEstimate)
        assertEquals(0L, quote.knownTotalKopeks)

        val backup = first.copy(
            productUrl = "https://magnit.ru/product/independent-rice",
            priceKopeks = 20_000L
        )
        val accepted = RetailerBasketPricing.estimate(
            shopping, listOf(first, contradictory, backup),
            "Санкт-Петербург", "Магнит", "356", 110_000L
        )
        assertEquals(0, accepted.missingLines)
        assertEquals(40_000L, accepted.knownTotalKopeks)
        assertEquals("https://magnit.ru/product/independent-rice",
            accepted.lines.single().productUrl)
        assertEquals(false, accepted.budgetEstimate)
    }

    @Test fun repeatedIdenticalSkuObservationsDeduplicateAndUseLatestTimestamp() {
        val first = offer(price = 9_000L)
        val later = first.copy(observedAtEpochMs = 105_000L)
        val eligible = RetailerOfferChecks.unambiguousOffers(
            listOf(first, later), "Санкт-Петербург", "Магнит", 110_000L
        )
        assertEquals(1, eligible.size)
        assertEquals(105_000L, eligible.single().observedAtEpochMs)
        assertEquals(9_000L, eligible.single().priceKopeks)
    }

    @Test fun conflictingPackAndAvailabilityForOneSkuAreNotTrusted() {
        val baseline = offer(price = 9_000L)
        val wrongPack = baseline.copy(
            productName = "Рис 900г", packGrams = 900
        )
        val differentStock = baseline.copy(
            availability = ListingAvailability.IN_STOCK
        )
        val candidates = listOf(
            listOf(baseline, wrongPack),
            listOf(baseline, differentStock)
        )
        for (offers in candidates) {
            val usable = RetailerOfferChecks.unambiguousOffers(
                offers, "Санкт-Петербург", "Магнит", 110_000L
            )
            assertTrue(offers.toString(), usable.isEmpty())
        }
    }

    @Test fun nonContractBudgetCannotBeMarkedAsAffordable() {
        for (amount in listOf("99","100001","3.56","")) {
            val quote=RetailerBasketPricing.estimate(shopping,listOf(offer()),
                "Санкт-Петербург","Магнит",amount,110_000L)
            assertNull(amount,quote.budgetEstimate)
        }
    }

    @Test fun rawAndDryFoodMustNotInheritPricesFromCookedOrProcessedProducts() {
        assertFalse(RetailerProductMatcher.matchesIngredient("rice","Рис вареный 800г"))
        assertFalse(RetailerProductMatcher.matchesIngredient("rice","Рис с овощами 800г"))
        assertFalse(RetailerProductMatcher.matchesIngredient("potato","Картофель фри 1кг"))
        assertFalse(RetailerProductMatcher.matchesIngredient("potato","Картофель пюре 500г"))
        assertFalse(RetailerProductMatcher.matchesIngredient("pasta","Паста томатная 500г"))
        assertFalse(RetailerProductMatcher.matchesIngredient("berries","Малина замороженная 300г"))
        assertFalse(RetailerProductMatcher.matchesIngredient("berries","Клубника свежая 300г"))
        assertFalse(RetailerProductMatcher.matchesIngredient("berries","Клубника замороженная с сахаром 300г"))
        assertFalse(RetailerProductMatcher.matchesIngredient("rice","Рис Увелка круглозерный шлифованный 800г"))
        assertFalse(RetailerProductMatcher.matchesIngredient("rice","Рис Увелка длиннозерный пропаренный 800г"))
        assertFalse(RetailerProductMatcher.matchesIngredient("rice","Рис Увелка для плова по-узбекски 800г"))
        assertTrue(RetailerProductMatcher.matchesIngredient("rice","Рис длиннозерный сухой 800г"))
        assertTrue(RetailerProductMatcher.matchesIngredient("potato","Картофель свежий 2кг"))
        assertTrue(RetailerProductMatcher.matchesIngredient("berries","Клубника замороженная 300г"))
    }

    @Test fun realVkusvillChickenSearchNeverTreatsReadyMealsOrThighsAsRawBreast() {
        // Actual public-search SKU titles archived by M4 scan #39626906347.
        val validNames = listOf(
            "Филе грудки цыпленка-бройлера",
            "Филе грудки цыпленка-бройлера на зерновом откорме, 700 г",
            "Стейк из филе грудки цыпленка-бройлера, 450 г"
        )
        val mismatchedNames = listOf(
            "Окорочок цыпленка-бройлера",
            "Бедро цыпленка-бройлера бескостное (филе бедра)",
            "Куриное филе запеченное с овощами, 210 г",
            "Филе куриной грудки запеченное, 160 г",
            "Куриное филе гриль, 120 г",
            "Филе грудки цыпленка-бройлера для запекания в маринаде Сливочно-пряный, 750 г",
            "Филе куриной грудки с прованскими травами, 182 г",
            "Филе куриной грудки с перцем и чесноком, 182 г",
            "Филе куриной грудки Классическое, 180 г",
            "Куриное филе в хрустящей корочке с кисло-сладким соусом, 200 г",
            "Куриное филе с кускусом и зеленым горошком, 210 г"
        )
        for (name in validNames)
            assertTrue("Should remain a candidate: $name",
                RetailerProductMatcher.matchesIngredient("chicken", name))
        for (name in mismatchedNames)
            assertFalse("Must reject preparation or cut: $name",
                RetailerProductMatcher.matchesIngredient("chicken", name))
    }

    @Test fun cookedChickenCannotBorrowRawChickenRetailQuote() {
        val rawChicken = OfflineRecipes.ingredients.getValue("chicken")
        val quoted = RetailerOffer(
            "chicken", "Магнит", "Санкт-Петербург",
            "Куриное филе грудки гриль 300 г",
            "https://magnit.ru/product/ready-chicken", 300, 5000L, 100_000L, true
        )
        val result = RetailerBasketPricing.estimate(
            listOf(ShoppingNeed(rawChicken, 290, 1)), listOf(quoted),
            "Санкт-Петербург", "Магнит", "100", 110_000L
        )
        assertNull(result.budgetEstimate)
        assertEquals(1, result.missingLines)
    }

    @Test fun cheapReadyMealDoesNotPassAsRawRiceAtAnyBudget() {
        val wrong=offer(price=100L).copy(productName="Рис отварной 800г")
        val basket=RetailerBasketPricing.estimate(shopping,listOf(wrong),
            "Санкт-Петербург","Магнит","100",110_000L)
        assertEquals(1,basket.missingLines)
        assertNull(basket.budgetEstimate)
    }

    @Test fun ambiguousRetailerSupplierMustNotBePricedAsKnownNutrition() {
        val oats=OfflineRecipes.ingredients.getValue("oats")
        val need=listOf(ShoppingNeed(oats,350,1))
        val ambiguous=RetailerOffer(
            "oats","ВкусВилл","Санкт-Петербург",
            "Геркулес Овсяные хлопья 400 г",
            "https://vkusvill.ru/goods/gerkules-ovsyanye-khlopya-1248/",
            400,5400L,100_000L,true
        )
        val risk=RetailerVariantRiskRegistry.riskFor(ambiguous.productUrl)
        assertNotNull(risk)
        assertEquals(3,risk!!.observedSupplierCount)
        assertTrue(RetailerVariantRiskRegistry.needsManufacturerReview(ambiguous))
        val quote=RetailerBasketPricing.estimate(need,listOf(ambiguous),
            "Санкт-Петербург","ВкусВилл","100",110_000L)
        assertNull(quote.budgetEstimate)
        assertEquals(1,quote.missingLines)
        val optimized=BudgetBasketOptimizer.choose(need,listOf(ambiguous),
            "Санкт-Петербург","ВкусВилл",100,110_000L)
        assertNull(optimized.fitsBudget)
        assertEquals(listOf("oats"),optimized.missingIngredientIds)
        val p=FoodProfile(age="30",heightCm="165",weightKg="65",
            budgetRub="100",city="Санкт-Петербург")
        val fallback=LimitedBudgetFoodPlanner.choose(
            p,"ВкусВилл",listOf(ambiguous),emptyMap(),110_000L,2000
        )
        assertEquals(LimitedFoodStatus.NO_RELIABLE_PRICES,fallback.status)
    }

    @Test fun buckwheatFourSupplierCardIsBlockedForGenericNutritionAtEveryBudget() {
        val buckwheat=OfflineRecipes.ingredients.getValue("buckwheat")
        val shopping=listOf(ShoppingNeed(buckwheat,850,1))
        val ambiguous=RetailerOffer(
            "buckwheat","ВкусВилл","Санкт-Петербург",
            "Крупа гречневая ядрица, 900 г",
            "https://vkusvill.ru/goods/krupa-grechnevaya-yadritsa-17699/",
            900,9000L,100_000L,true
        )
        val risk=RetailerVariantRiskRegistry.riskFor(ambiguous.productUrl)
        assertNotNull(risk)
        assertEquals(4,risk!!.observedSupplierCount)
        assertTrue(RetailerVariantRiskRegistry.needsManufacturerReview(ambiguous))
        val estimate=RetailerBasketPricing.estimate(shopping,listOf(ambiguous),
            "Санкт-Петербург","ВкусВилл","100",110_000L)
        assertEquals(1,estimate.missingLines)
        assertNull(estimate.budgetEstimate)
        val optimized=BudgetBasketOptimizer.choose(shopping,listOf(ambiguous),
            "Санкт-Петербург","ВкусВилл",100,110_000L)
        assertNull(optimized.fitsBudget)
        assertEquals(listOf("buckwheat"),optimized.missingIngredientIds)
        val fallback=LimitedBudgetFoodPlanner.choose(
            FoodProfile(age="30",heightCm="165",weightKg="65",budgetRub="100",
                city="Санкт-Петербург"),
            "ВкусВилл",listOf(ambiguous),emptyMap(),110_000L,2000
        )
        assertEquals(LimitedFoodStatus.NO_RELIABLE_PRICES,fallback.status)
    }

    @Test fun exactSupplierReviewRiskIsNotGeneralBanOnAllOatListings() {
        val offer=RetailerOffer(
            "oats","ВкусВилл","Санкт-Петербург",
            "Геркулес Русский продукт Традиционный 500 г",
            "https://vkusvill.ru/goods/gerkules-russkiy-produkt-traditsionnyy-500-g-55980/",
            500,12000L,100_000L,true
        )
        assertNull(RetailerVariantRiskRegistry.riskFor(offer.productUrl))
        val estimate=RetailerBasketPricing.estimate(
            listOf(ShoppingNeed(OfflineRecipes.ingredients.getValue("oats"),400,1)),
            listOf(offer),"Санкт-Петербург","ВкусВилл","356",110_000L)
        assertEquals(true,estimate.budgetEstimate)
        assertFalse(estimate.verifiedForCheckout)
        assertEquals("egg",RetailerVariantRiskRegistry.riskFor(
            "https://vkusvill.ru/goods/yaytso-kurinoe-s1-15544/?ref=home")?.ingredientId)
        assertEquals(7,RetailerVariantRiskRegistry.riskFor(
            "https://vkusvill.ru/goods/yaytso-kurinoe-s1-15544/?ref=home")?.observedSupplierCount)
    }

    @Test fun multiPackWholeMassDeterminesNumberOfPackages() {
        val need=listOf(ShoppingNeed(OfflineRecipes.ingredients.getValue("rice"),950,1))
        val multi=RetailerOffer("rice","Магнит","Санкт-Петербург",
            "Рис сухой длиннозерный 5х80 г",
            "https://magnit.ru/product/rice-5x80g",
            400,12000L,100_000L,true)
        val quote=RetailerBasketPricing.estimate(need,listOf(multi),
            "Санкт-Петербург","Магнит","356",110_000L)
        assertEquals(3L,quote.lines.single().packages)
        assertEquals(400,quote.lines.single().chosenPackGrams)
        assertEquals(36_000L,quote.knownTotalKopeks)
        assertEquals(false,quote.budgetEstimate)
        val wrong=RetailerBasketPricing.estimate(need,
            listOf(multi.copy(packGrams=80)),
            "Санкт-Петербург","Магнит","356",110_000L)
        assertNull(wrong.budgetEstimate)
        assertEquals(1,wrong.missingLines)
    }

    @Test fun productTitleMassMismatchCannotFabricateAnAffordableWholePack() {
        val potato=OfflineRecipes.ingredients.getValue("potato")
        val shopping=listOf(ShoppingNeed(potato,1900,1))
        val actualTwoKg=RetailerOffer(
            "potato","Магнит","Санкт-Петербург","Картофель 2 кг",
            "https://magnit.ru/product/potato-2kg",2000,10000L,
            100_000L,true
        )
        val fakeMass=actualTwoKg.copy(packGrams=500)
        val wrong=RetailerBasketPricing.estimate(shopping,listOf(fakeMass),
            "Санкт-Петербург","Магнит","100",110_000L)
        assertNull(wrong.budgetEstimate)
        assertEquals(1,wrong.missingLines)
        val correct=RetailerBasketPricing.estimate(shopping,listOf(actualTwoKg),
            "Санкт-Петербург","Магнит","100",110_000L)
        assertEquals(10000L,correct.knownTotalKopeks)
        assertEquals(true,correct.budgetEstimate)
        assertEquals(1L,correct.lines.single().packages)
    }

    @Test fun everyFoodIngredientNowHasRetailerNameMatcherPolicy() {
        assertEquals(37, OfflineRecipes.ingredients.size)
        assertEquals(OfflineRecipes.ingredients.keys,
            RetailerProductMatcher.supportedIngredientIds())
    }

    @Test fun elevenPreviouslyMissingIngredientNamesCanBeMatchedToExplicitFoodForms() {
        val names=mapOf(
            "egg" to "Яйца куриные С1 600 г",
            "cottage_cheese" to "Творог РОСМОЛ 5% 350г",
            "flour" to "Мука пшеничная 1кг",
            "onion" to "Лук репчатый 1кг",
            "garlic" to "Чеснок свежий 100г",
            "cucumber" to "Огурцы свежие 500г",
            "bell_pepper" to "Перец сладкий красный 500г",
            "lemon" to "Лимоны свежие 250г",
            "lentils" to "Чечевица сухая 450г",
            "yogurt" to "Йогурт натуральный без добавок 400г",
            "cheese" to "Сыр Гауда 200г"
        )
        assertEquals(11,names.size)
        for((id,name) in names) {
            assertTrue("$id: $name",
                RetailerProductMatcher.matchesIngredient(id,name))
            val offer=RetailerOffer(id,"Магнит","Санкт-Петербург",name,
                "https://magnit.ru/product/test-"+id,
                requireNotNull(CatalogValueParser.packageGrams(name)),
                9900L,100_000L,true)
            assertTrue("$id price was ignored",
                RetailerOfferChecks.isUsable(offer,id,
                    "Санкт-Петербург","Магнит",110_000L))
        }
    }

    @Test fun visiblyDifferentFoodOrPreparationCannotInheritRawAndSpecificMacros() {
        val wrong=mapOf(
            "egg" to "Яйца перепелиные 400г",
            "cottage_cheese" to "Творог 9% 350г",
            "flour" to "Мука рисовая 1кг",
            "onion" to "Лук зелёный 100г",
            "garlic" to "Чеснок гранулированный 100г",
            "cucumber" to "Огурцы маринованные 500г",
            "bell_pepper" to "Перец чили острый 100г",
            "lemon" to "Лимоны сушеные 100г",
            "lentils" to "Чечевица консервированная 400г",
            "yogurt" to "Йогурт клубничный сладкий 400г",
            "cheese" to "Сыр плавленый Гауда 200г",
            "chickpeas" to "Нут сухой 400г"
        )
        for((id,name) in wrong)
            assertFalse("$id: $name",
                RetailerProductMatcher.matchesIngredient(id,name))
        assertTrue(RetailerProductMatcher.matchesIngredient(
            "chickpeas","Нут консервированный 400г"))
    }

}
