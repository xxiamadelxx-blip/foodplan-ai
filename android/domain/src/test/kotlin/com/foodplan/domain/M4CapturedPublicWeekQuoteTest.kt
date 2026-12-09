package com.foodplan.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Replays the public offers captured by M4 workflow run 48237550091,
 * artifact 16252963091 (sha256 ce6a457eee5e504ff5b881a1bc177b825ad05325deffc2a1307133090a0c047b).
 * Quote time is anchored to capture time so this tests the exact freshness and
 * unit-conversion rules without making network calls or pretending the prices
 * are current checkout prices.
 */
class M4CapturedPublicWeekQuoteTest {
    private data class Offer(
        val ingredientId: String,
        val title: String,
        val url: String,
        val packGrams: Int?,
        val priceKopeks: Long,
        val observedAtEpochMs: Long,
        val purchasePack: PurchasePack? = null
    ) {
        fun evidence() = RetailProductEvidence(
            ObservedProduct(
                title, url, packGrams, priceKopeks,
                purchasePack = purchasePack
            ),
            "Магнит",
            "Санкт-Петербург",
            observedAtEpochMs,
            false
        )
    }

    private fun capturedOffers() = listOf(
        Offer("apple", "Яблоки новый урожай 800г",
            "https://magnit.ru/product/9039215501-yabloki_novyy_urozhay",
            800, 7_999L, 1_796_794_812_343L),
        Offer("banana", "Бананы 1кг",
            "https://magnit.ru/product/9072651501-banany",
            null, 15_999L, 1_796_794_842_124L,
            PurchasePack(PurchaseUnit.UNPEELED_GRAM, 1000)),
        Offer("beef", "Стейк Black Angus Тендер мраморная говядина Мираторг 260г",
            "https://magnit.ru/product/1000301762-steyk_miratorg_black_angus_tender_mramornaya_govyadina_260g",
            260, 33_999L, 1_796_794_838_258L),
        Offer("bell_pepper", "Перец сладкий желтый 300г",
            "https://magnit.ru/product/1444282021-perets_zhyeltyy_1kg",
            300, 8_069L, 1_796_794_827_419L),
        Offer("broccoli", "Капуста брокколи быстрозамороженная Premiere of Taste 400г",
            "https://magnit.ru/product/1000348801-premiere_of_taste_kapusta_brokkoli_bystrozamorozhennaya_400g_polietilenovaya_upakovka_ooo_agama_roya",
            400, 17_999L, 1_796_794_782_727L),
        Offer("buckwheat", "Крупа Мистраль Гречневая ядрица 900г",
            "https://magnit.ru/product/1342500014-grechka_yadritsa_mistral_900g",
            900, 12_999L, 1_796_794_731_480L),
        Offer("cabbage", "Капуста белокочанная 3кг",
            "https://magnit.ru/product/9072651205-kapusta_belokochannaya_1kg",
            3000, 19_797L, 1_796_794_808_753L),
        Offer("carrot", "Морковь мытая 1кг",
            "https://magnit.ru/product/1445100176-morkov_mytaya_fasovannaya_1upak",
            1000, 9_999L, 1_796_794_756_746L),
        Offer("chicken", "Филе цыпленка-бройлера 1кг",
            "https://magnit.ru/product/1000233462-file_tsb_okhl_lotok_1_kg_v_lotok_ooo_soyuzptitseprom_5",
            1000, 48_499L, 1_796_794_753_201L),
        Offer("cod", "Треска филе Магнит 600г",
            "https://magnit.ru/product/1000239574-treska_file_600g",
            600, 44_999L, 1_796_794_786_949L),
        Offer("cucumber", "Огурцы среднеплодные 500г",
            "https://magnit.ru/product/3412110001-ogurtsy_gladkie",
            500, 12_499L, 1_796_794_775_027L),
        Offer("egg", "Куриное яйцо C1 10шт в ассортименте",
            "https://magnit.ru/product/3454700001-yaytso_stolovoe_s1_10sht_boks_20",
            null, 9_999L, 1_796_794_849_605L,
            PurchasePack(PurchaseUnit.PIECE, 10)),
        Offer("flour", "Мука Пшеничная 2кг в ассортименте",
            "https://magnit.ru/product/1042229921-muka_pshenichnaya_khlebopekarnaya_2kg",
            2000, 5_299L, 1_796_794_745_994L),
        Offer("garlic", "Чеснок 100г",
            "https://magnit.ru/product/3412060011-chesnok",
            100, 4_499L, 1_796_794_805_133L),
        Offer("lentils", "Чечевица Красная колотая Premiere of Taste 450г",
            "https://magnit.ru/product/1000567452-premiere_of_taste_chechevitsa_krasnaya_kolot_0_45kg_p_up",
            450, 11_999L, 1_796_794_742_334L),
        Offer("milk", "Молоко ультрапастеризованное Вкуснотеево 3.2% 900г",
            "https://magnit.ru/product/1000091750-moloko_vkusnoteevo_ultrapasterizovannoe_3_2_900g",
            900, 11_999L, 1_796_794_834_593L),
        Offer("millet", "Крупа Пшено 800г",
            "https://magnit.ru/product/3139480009-krupa_psheno_1s_fas_800g_6",
            800, 2_999L, 1_796_794_738_669L),
        Offer("mushroom", "Шампиньоны М Свежесть 400г",
            "https://magnit.ru/product/9019013117-griby_shampinony_400g",
            400, 15_999L, 1_796_794_767_619L),
        Offer("oats", "Хлопья Моя цена Геркулес овсяные 400г",
            "https://magnit.ru/product/3284010204-moya_tsena_krupa_gerkules_fas_400g_6",
            400, 1_999L, 1_796_794_735_076L),
        Offer("oil", "Масло подсолнечное 900мл",
            "https://magnit.ru/product/1000029331-maslo_podsolnechnoe_rafinirovannoe_dezodorirovannoe_900ml",
            null, 9_919L, 1_796_794_853_353L,
            PurchasePack(PurchaseUnit.MILLILITRE, 900)),
        Offer("onion", "Лук репчатый 700г",
            "https://magnit.ru/product/9072651204-luk_repchatyy",
            700, 3_457L, 1_796_794_801_517L),
        Offer("pasta", "Макароны Makfa Рожки 450г",
            "https://magnit.ru/product/1319600015-makfa_makarony_rozhki_v_s_450g_20",
            450, 6_999L, 1_796_794_749_538L),
        Offer("pear", "Груши Голден 700г",
            "https://magnit.ru/product/1000521260-grushi_golden",
            700, 15_399L, 1_796_794_823_758L),
        Offer("potato", "Картофель 2кг",
            "https://magnit.ru/product/9072651210-kartofel_1kg",
            2000, 9_998L, 1_796_794_771_332L),
        Offer("rice", "Рис длиннозерный 800г",
            "https://magnit.ru/product/3152910005-ris_dlinnozernyy_2_sort_800g_6",
            800, 5_499L, 1_796_794_727_017L),
        Offer("salmon", "Филе лосося с кожей 700г",
            "https://magnit.ru/product/1000128708-pf_iz_ryby_file_lososya_s_kozhey_izgot_iz_morozh_syrya_sp_gm",
            700, 209_999L, 1_796_794_797_687L),
        Offer("tofu", "Продукт пищевой соевый Тофу классический Сельский дом 4.8% 250г",
            "https://magnit.ru/product/1000237883-syr_tofu_selskiy_dom_klassicheskiy_4_8_250g",
            250, 13_999L, 1_796_794_790_469L),
        Offer("tomato", "Томаты М Свежесть 600г",
            "https://magnit.ru/product/1445100286-tomaty_600g",
            600, 16_999L, 1_796_794_778_834L),
        Offer("turkey", "Филе грудки индейки Индилайт 500г",
            "https://magnit.ru/product/1000261026-indilayt_file_grudki_indeyki_okhl500g_lotok_penzamolinvest_4",
            500, 38_899L, 1_796_794_816_119L),
        Offer("yogurt", "Йогурт натуральный Солнышко Кубани 2.5% 160г",
            "https://magnit.ru/product/8000094915-solnyshko_kubani_yogurt_natur_2_5_160g_pl_st_molpromkuban",
            160, 3_499L, 1_796_794_794_045L),
        Offer("zucchini", "Кабачки 700г",
            "https://magnit.ru/product/3412080003-kabachki",
            700, 23_099L, 1_796_794_830_957L)
    )

    @Test fun officialCapturedPricesQuoteTheActualProductionWeekConservatively() {
        val profile = M3ActualWeekExport.fixtureProfile()
        val plan = SevenDayPlanner.plan(profile) as? PlanningResult.Success
            ?: error("The production planner must generate the fixture week")
        assertEquals(7, plan.days.size)
        assertEquals(21, plan.days.sumOf { it.meals.size })

        val requests = AnonymousRetailPlanner.build(plan.shopping)
        assertEquals(31, requests.size)

        val offers = capturedOffers()
        assertEquals(31, offers.size)
        assertEquals(31, offers.map { it.ingredientId }.distinct().size)
        val evaluationTime = offers.maxOf { it.observedAtEpochMs } + 1L
        val quote = RetailWeekQuoter.build(
            requests, offers.map { it.evidence() },
            store = "Магнит",
            city = "Санкт-Петербург",
            budgetRub = 356L,
            nowEpochMs = evaluationTime
        )

        assertEquals(
            "priced=${quote.pricedIngredientCount}; missing=${quote.missingIngredientIds}; " +
                quote.lines.filter { it.estimatedCostKopeks == null }
                    .joinToString { "${it.ingredientId}:${it.skuName}:${it.explanation}" },
            28, quote.pricedIngredientCount
        )
        println(
            "M4_CAPTURE requests=" + requests.map { it.ingredientId } +
                " priced=${quote.pricedIngredientCount}/${quote.requiredIngredientCount} " +
                "subtotal=${quote.knownSubtotalKopeks} missing=${quote.missingIngredientIds}"
        )
        println("M4_CAPTURE rows=" + quote.lines.joinToString(" | ") {
            "${it.ingredientId}: ${it.skuName} / ${it.packages} packs / ${it.estimatedCostKopeks} kopeks / ${it.explanation}"
        })
        assertEquals(31, quote.requiredIngredientCount)
        assertEquals(774_556L, quote.knownSubtotalKopeks)
        assertEquals(setOf("banana", "egg", "oil"), quote.missingIngredientIds.toSet())
        assertNull(quote.completeEstimateKopeks)
        assertNull(quote.estimatedWithinBudget)
        assertTrue(quote.knownSubtotalExceedsBudget)
        assertFalse(quote.hasCompleteQuotedWeek)
        assertFalse(quote.actualAddressBasketVerified)
        assertFalse(quote.physicalAllergenClearance)

        val modeledRange = requireNotNull(quote.modeledWeekCostRange)
        assertEquals(808_025L, modeledRange.minimumKopeks)
        assertEquals(808_025L, modeledRange.maximumKopeks)
        quote.lines.filter { it.ingredientId in setOf("banana", "egg", "oil") }
            .forEach { line ->
                assertNull(line.packages)
                assertNull(line.estimatedCostKopeks)
                assertTrue(requireNotNull(line.modeledPurchaseConversion)
                    .sourceUrls.isNotEmpty())
            }
    }
}
