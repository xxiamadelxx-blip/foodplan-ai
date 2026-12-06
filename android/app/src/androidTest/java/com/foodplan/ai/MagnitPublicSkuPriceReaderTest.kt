package com.foodplan.ai

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class MagnitPublicSkuPriceReaderTest {
    private val url = "https://magnit.ru/product/1000091750-moloko_vkusnoteevo_ultrapasterizovannoe_3_2_900g"

    @Test fun parserRequiresMatchingCanonicalSkuPositiveKopeksAndExactMass() {
        fun wrap(title: String, price: String, page: String = url) =
            JSONObject.quote(JSONObject().put("page",page)
                .put("title",title).put("priceText",price).toString())
        val real = MagnitPublicSkuPriceReader.parseResult(
            wrap("Молоко Вкуснотеево ультрапастеризованное 3.2% 900г", "114,99 ₽"),
            url
        )
        assertNotNull(real)
        assertEquals(900,real!!.packGrams)
        assertEquals(11499L,real.priceKopeks)
        assertEquals(url,real.productUrl)
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap("Молоко Вкуснотеево 3.2% 900мл","114,99 ₽"), url))
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap("Молоко 900г","114,99 ₽","https://magnit.ru/product/wrong"),url))
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap("Молоко 900г","нет цены"),url))
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap("Молоко 900г","0 ₽"),url))
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Test fun directSkuWebViewNeverBorrowsOldPriceOrRelatedProducts() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val done = CountDownLatch(1)
        val raw = AtomicReference<String?>()
        val viewHolder = AtomicReference<WebView>()
        val html = """
            <html><body>
              <h1>Молоко Вкуснотеево ультрапастеризованное 3.2% 900г</h1>
              <del><span>999,99 ₽</span></del>
              <div><span>114,99 ₽</span></div>
              <h2>Похожие</h2>
              <div><span>1,00 ₽</span></div>
            </body></html>
        """.trimIndent()
        instrumentation.runOnMainSync {
            val view = WebView(instrumentation.targetContext)
            viewHolder.set(view)
            view.settings.javaScriptEnabled = true
            view.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    view?.evaluateJavascript(MagnitPublicSkuPriceReader.SCRIPT) {
                        raw.set(it)
                        done.countDown()
                    }
                }
            }
            view.loadDataWithBaseURL(url,html,"text/html","UTF-8",null)
        }
        try {
            assertTrue("WebView direct SKU timeout", done.await(15,TimeUnit.SECONDS))
            val parsed = MagnitPublicSkuPriceReader.parseResult(raw.get(), url)
            assertNotNull(parsed)
            assertEquals(11499L,parsed!!.priceKopeks)
            assertEquals(900,parsed.packGrams)
        } finally {
            instrumentation.runOnMainSync { viewHolder.get()?.destroy() }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Test fun directSalmonWebViewReadsVisibleGroupedThousandsPrice() {
        val salmonUrl = "https://magnit.ru/product/1000128708-pf_iz_ryby_file_lososya_s_kozhey_izgot_iz_morozh_syrya_sp_gm"
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val done = CountDownLatch(1)
        val raw = AtomicReference<String?>()
        val viewHolder = AtomicReference<WebView>()
        val html = """
            <html><body>
              <h1>Филе лосося с кожей 700г</h1>
              <div><span>2 099,99 ₽</span></div>
              <del><span>2 999,99 ₽/1кг</span></del>
              <h2>Похожие</h2><div><span>1,00 ₽</span></div>
            </body></html>
        """.trimIndent()
        instrumentation.runOnMainSync {
            val view = WebView(instrumentation.targetContext)
            viewHolder.set(view)
            view.settings.javaScriptEnabled = true
            view.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    view?.evaluateJavascript(MagnitPublicSkuPriceReader.SCRIPT) {
                        raw.set(it)
                        done.countDown()
                    }
                }
            }
            view.loadDataWithBaseURL(salmonUrl,html,"text/html","UTF-8",null)
        }
        try {
            assertTrue("Salmon WebView direct SKU timeout", done.await(15,TimeUnit.SECONDS))
            val parsed = MagnitPublicSkuPriceReader.parseResult(raw.get(),salmonUrl)
            assertNotNull(parsed)
            assertEquals(209_999L,parsed!!.priceKopeks)
            assertEquals(700,parsed.packGrams)
        } finally {
            instrumentation.runOnMainSync { viewHolder.get()?.destroy() }
        }
    }

    @Test fun countAndVolumePublicCardsReadPriceWithoutInventingEdibleGrams() {
        fun wrap(url: String, title: String, price: String) =
            JSONObject.quote(JSONObject().put("page", url)
                .put("title", title).put("priceText", price).toString())
        val eggsUrl = "https://magnit.ru/product/3454700001-yaytso_stolovoe_s1_10sht_boks_20"
        val oilUrl = "https://magnit.ru/product/1000029331-maslo_podsolnechnoe_rafinirovannoe_dezodorirovannoe_900ml"
        val eggs = MagnitPublicSkuPriceReader.parseResult(
            wrap(eggsUrl, "Яйцо куриное столовое С1 10шт", "85,39 ₽"), eggsUrl)
        assertNotNull(eggs)
        assertNull(eggs!!.packGrams)
        assertEquals(10, eggs.purchasePack?.quantity)
        assertEquals(com.foodplan.domain.PurchaseUnit.PIECE, eggs.purchasePack?.unit)
        assertEquals(8539L, eggs.priceKopeks)

        val oil = MagnitPublicSkuPriceReader.parseResult(
            wrap(oilUrl, "Масло подсолнечное рафинированное 900мл", "125,99 ₽"),
            oilUrl)
        assertNotNull(oil)
        assertNull(oil!!.packGrams)
        assertEquals(900, oil.purchasePack?.quantity)
        assertEquals(com.foodplan.domain.PurchaseUnit.MILLILITRE, oil.purchasePack?.unit)
        assertEquals(12599L, oil.priceKopeks)

        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap(eggsUrl, "Яйцо куриное 10г", "85,39 ₽"), eggsUrl))
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap(eggsUrl, "Яйцо куриное 30шт", "85,39 ₽"), eggsUrl))
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap(oilUrl, "Масло подсолнечное 900г", "125,99 ₽"), oilUrl))
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap(oilUrl, "Масло подсолнечное 450мл", "125,99 ₽"), oilUrl))
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap(eggsUrl, "Яйцо куриное 10шт", "0 ₽"), eggsUrl))
    }

    @Test fun bananaGrossAndChickpeaBrineDirectCardsShowPricesButNoEdibleMass() {
        fun wrap(url: String, title: String, price: String) =
            JSONObject.quote(JSONObject().put("page", url)
                .put("title", title).put("priceText", price).toString())
        val bananaUrl = "https://magnit.ru/product/9072651501-banany"
        val chickpeaUrl =
            "https://magnit.ru/product/8000013399-green_ribbon_nut_400g_zh_b_s_kl"
        val banana = MagnitPublicSkuPriceReader.parseResult(
            wrap(bananaUrl, "Бананы 1кг", "149,99 ₽"), bananaUrl)
        assertNotNull(banana)
        assertNull(banana!!.packGrams)
        assertEquals(com.foodplan.domain.PurchaseUnit.UNPEELED_GRAM,
            banana.purchasePack?.unit)
        assertEquals(1000, banana.purchasePack?.quantity)
        val chickpeas = MagnitPublicSkuPriceReader.parseResult(
            wrap(chickpeaUrl, "Нут Green Ribbon 400г", "59,99 ₽"), chickpeaUrl)
        assertNotNull(chickpeas)
        assertNull(chickpeas!!.packGrams)
        assertEquals(com.foodplan.domain.PurchaseUnit.NET_WITH_LIQUID_GRAM,
            chickpeas.purchasePack?.unit)
        assertEquals(400, chickpeas.purchasePack?.quantity)
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap(bananaUrl, "Бананы 2кг", "149,99 ₽"), bananaUrl))
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap(chickpeaUrl, "Фасоль Green Ribbon 400г", "59,99 ₽"), chickpeaUrl))
        assertNull(MagnitPublicSkuPriceReader.parseResult(
            wrap(chickpeaUrl, "Нут Green Ribbon 200г", "59,99 ₽"), chickpeaUrl))
    }
}
