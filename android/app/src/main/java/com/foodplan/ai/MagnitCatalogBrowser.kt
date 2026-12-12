package com.foodplan.ai

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceError
import android.webkit.WebResourceResponse
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.foodplan.domain.*
import org.json.JSONObject
import org.json.JSONTokener

/** Reads only public product-card content from the user-visible Magnit browser page. */
object MagnitDomReader {
    const val ENTRY_URL = "https://magnit.ru/catalog/64121"
    const val SCRIPT = """
        (function() {
          // Read ONLY rendered public product cards; never hidden app state,
          // recommendations outside the listing or internal retailer APIs.
          const selectors = [
            'article.unit-catalog-product-preview',
            '[data-testid="product-card"]',
            '[class*="catalog-product-preview"]',
            '[class*="catalog-product-card"]',
            '[class*="product-card"]'
          ].join(',');
          const cards = Array.from(document.querySelectorAll(selectors)).slice(0,240);
          function visible(el) {
            return !!el && el.getClientRects().length > 0;
          }
          function text(el) {
            return el ? (el.innerText || el.textContent || '').trim() : '';
          }
          const pricePattern = /^\s*(?:\d{1,3}(?:[\s\u00a0\u2009\u202f]\d{3})+|\d{1,7})(?:[,.]\d{1,2})?\s*[₽]\s*$/;
          function currentPrice(card) {
            const known = card.querySelector(
              '.unit-catalog-product-preview-prices__regular, ' +
              '[data-testid="product-price"], [class*="price-current"], ' +
              '[class*="price__current"], [class*="price-actual"]'
            );
            if (visible(known) && pricePattern.test(text(known))) return text(known);
            // Last resort: only exact, visible leaf text under THIS card.
            // Never join old/new discount prices from a whole ancestor.
            const leaves = Array.from(card.querySelectorAll('*')).filter(
              el => visible(el) && el.children.length === 0 &&
                    pricePattern.test(text(el)) &&
                    !el.closest('del, s, strike, [class*="old-price"]')
            );
            return leaves.length > 0 ? text(leaves[0]) : '';
          }
          const items = cards.map(card => {
            const a = card.querySelector('a[href*="/product/"]');
            const title = card.querySelector(
              '.unit-catalog-product-preview-title, ' +
              '[data-testid="product-title"], [class*="product-title"], h3, h2'
            );
            const rating = card.querySelector('.unit-catalog-product-preview-rating-score');
            const reviews = card.querySelector('.unit-catalog-product-preview-rating-comments');
            const name = text(title) || (a ? a.title || text(a) : '');
            const weightNode = card.querySelector(
              '[data-testid="product-weight"], [data-testid="product-mass"], ' +
              '[class*="product-weight"], [class*="pack-weight"]'
            );
            const packText = visible(weightNode) ? text(weightNode) : '';
            return {
              title: name.slice(0,240),
              url: a ? a.href : '',
              priceText: currentPrice(card),
              packText: packText.slice(0,50),
              ratingText: text(rating),
              reviewsText: text(reviews)
            };
          }).filter(item => item.title && item.url && item.priceText);
          return JSON.stringify({page: location.href, items});
        })()
    """

    fun parseResult(jsResult: String?): List<ObservedProduct> {
        if (jsResult.isNullOrBlank() || jsResult == "null") return emptyList()
        return try {
            val jsonPayload = JSONTokener(jsResult).nextValue() as? String ?: return emptyList()
            val page = JSONObject(jsonPayload)
            if (!page.optString("page").startsWith("https://magnit.ru/")) return emptyList()
            val array = page.optJSONArray("items") ?: return emptyList()
            buildList {
                for (i in 0 until minOf(array.length(), 120)) {
                    val item = array.optJSONObject(i) ?: continue
                    val rawName = item.optString("title").trim().take(240)
                    val pack = item.optString("packText").trim()
                    val name = if (CatalogValueParser.packageGrams(rawName) != null) rawName
                        else if (pack.matches(Regex(
                                """\d{1,5}(?:[.,]\d{1,3})?\s*(?:кг|г|гр)""",
                                RegexOption.IGNORE_CASE)))
                            "$rawName $pack".take(240)
                        else rawName
                    val url = item.optString("url").trim()
                    val price = CatalogValueParser.parseDisplayedRubles(item.optString("priceText"))
                    val ratingText=item.optString("ratingText").trim().replace(',','.')
                    val stars=ratingText.toDoubleOrNull()?.takeIf { it in 0.0..5.0 && it.isFinite() }
                    val reviews=Regex("""(\d[\d\s]*)\s+отзы""").find(item.optString("reviewsText"))
                        ?.groupValues?.getOrNull(1)?.replace(" ","")?.toIntOrNull()
                    if (name.isNotBlank() &&
                        Regex("""^https://magnit\.ru/product/[A-Za-z0-9_-]+/?$""").matches(url) &&
                        price != null && price>0) {
                        val registered = MagnitPackOnlySkuCatalog.forUrl(url)
                        val observed = ObservedProduct(name, url,
                            if (registered == null) CatalogValueParser.packageGrams(name)
                            else null, price, ListingAvailability.UNKNOWN, stars, reviews,
                            purchasePack = registered?.pack)
                        // Even a store listing must NEVER translate a gross
                        // banana kilo or a canned gross weight into edible grams.
                        if (registered == null ||
                            MagnitPackOnlySkuCatalog.matching(observed) == registered)
                            add(observed)
                    }
                }
            }.distinctBy { it.productUrl }
        } catch (_: Exception) { emptyList() }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MagnitCatalogBrowser(
    shopping: List<ShoppingNeed>,
    city: String,
    budgetRub: Long = 0L,
    onCaptured: (RetailerOffer) -> Unit,
    onClose: () -> Unit,
    strictAllergenVerification: Boolean = false
) {
    val ctx = LocalContext.current
    var browser by remember { mutableStateOf<WebView?>(null) }
    val genericQueries = remember(shopping) { AnonymousRetailPlanner.build(shopping) }
    var automaticScan by remember { mutableStateOf<MagnitScanCoordinator?>(null) }
    var autoEvidence by remember { mutableStateOf<List<RetailProductEvidence>>(emptyList()) }
    var autoFailures by remember { mutableStateOf<List<String>>(emptyList()) }
    var autoMessage by remember { mutableStateOf("") }
    var autoRunning by remember { mutableStateOf(false) }
    var autoFinished by remember { mutableStateOf(false) }
    var submittedEstimates by remember { mutableIntStateOf(0) }
    var scanned by remember { mutableStateOf<List<ObservedProduct>>(emptyList()) }
    var status by remember { mutableStateOf("Ориентировочные цены из каталога сети Магнит. Адрес не нужен.") }
    var assigned by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var proposed by remember { mutableStateOf<List<SuggestedRetailerProduct>>(emptyList()) }
    var variants by remember { mutableStateOf<List<SuggestedRetailerProduct>>(emptyList()) }
    DisposableEffect(browser) {
        val viewToRelease = browser
        onDispose { viewToRelease?.destroy() }
    }
    Column(Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Каталог Магнита · $city", style = MaterialTheme.typography.titleLarge)
        Text("Примерные цены сети Магнит, без привязки к адресу. На кассе они могут отличаться.",
            style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onClose) { Text("К моему списку") }
            Button(onClick = {
                val w = browser
                if (w == null || w.url?.startsWith("https://magnit.ru/") != true) {
                    status = "Нет открытого каталога magnit.ru."; return@Button
                }
                w.evaluateJavascript(MagnitDomReader.SCRIPT) { json ->
                    val results = MagnitDomReader.parseResult(json)
                    scanned = results
                    proposed = emptyList()
                    variants = emptyList()
                    status = if (results.isEmpty())
                        "Не удалось извлечь товары: страница пуста, недоступна или изменилась её структура."
                    else "Прочитано ${results.size} цен с открытой страницы. Для сохранения укажите товар из корзины."
                }
            }) { Text("Считать цены") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                enabled = !autoRunning && genericQueries.isNotEmpty() && browser != null,
                onClick = {
                    val view = browser ?: return@Button
                    autoEvidence = emptyList()
                    autoFailures = emptyList()
                    autoFinished = false
                    submittedEstimates = 0
                    autoRunning = true
                    val scan = MagnitScanCoordinator(
                        view, genericQueries, city,
                        onProgress = { autoMessage = it },
                        onCompleted = { evidence, failures ->
                            autoEvidence = evidence
                            autoFailures = failures
                            autoRunning = false
                            autoFinished = true
                            automaticScan = null
                            // Normal shopping is one action, not 37 individual
                            // "save product" taps. Only deterministic, comparable
                            // public-card estimates can enter the ordinary basket.
                            // Unknown local stock and physical labels remain unknown.
                            if (!strictAllergenVerification && budgetRub in 100L..100_000L) {
                                val quote = RetailWeekQuoter.build(
                                    genericQueries, evidence, "Магнит", city,
                                    budgetRub, System.currentTimeMillis()
                                )
                                var submitted = 0
                                quote.lines.forEach { line ->
                                    val url = line.skuUrl ?: return@forEach
                                    val evidenceRow = evidence.firstOrNull {
                                        it.product.productUrl == url
                                    } ?: return@forEach
                                    val pack = evidenceRow.product.packGrams ?: return@forEach
                                    onCaptured(RetailerOffer(
                                        line.ingredientId, "Магнит", city,
                                        evidenceRow.product.productName,
                                        evidenceRow.product.productUrl, pack,
                                        evidenceRow.product.priceKopeks,
                                        evidenceRow.observedAtEpochMs, false,
                                        evidenceRow.product.availability,
                                        evidenceRow.product.ratingStars,
                                        evidenceRow.product.reviewCount
                                    ))
                                    submitted++
                                }
                                submittedEstimates = submitted
                            }
                        }
                    )
                    automaticScan = scan
                    scan.begin()
                }
            ) { Text("Автопрогон списка") }
            if (autoRunning) {
                OutlinedButton(onClick = {
                    automaticScan?.cancel()
                    automaticScan = null
                    autoRunning = false
                }) { Text("Стоп") }
            }
        }
        if (autoMessage.isNotEmpty())
            Text(autoMessage, style = MaterialTheme.typography.bodySmall)
        if (autoFinished && submittedEstimates > 0)
            Text("Передано в продуктовый список: ${submittedEstimates} " +
                "предварительных цен. Пропущенные товары остались неизвестными.",
                style = MaterialTheme.typography.bodySmall)
        if (autoFinished && strictAllergenVerification)
            Text("При аллергии публикации магазина не заменяют проверку " +
                "этикетки конкретной упаковки. Автосохранение товаров отключено.",
                style = MaterialTheme.typography.bodySmall)
        if (autoFinished) {
            val quotation = if (budgetRub in 100L..100_000L)
                RetailWeekQuoter.build(
                    genericQueries, autoEvidence, "Магнит", city,
                    budgetRub, System.currentTimeMillis(), strictAllergenVerification)
            else null
            val hasPrices = quotation?.pricedIngredientCount ?: 0
            val total = quotation?.completeEstimateKopeks?.let {
                ManualBasketPrices.formatKopeks(it) + " ₽"
            } ?: "пока неизвестна"
            Text("Примерные цены Магнита: $hasPrices из ${genericQueries.size} продуктов. " +
                "Недельная сумма: $total.", style = MaterialTheme.typography.bodyMedium)
            if (quotation != null) {
                if (quotation.completeEstimateKopeks == null) {
                    quotation.modeledWeekCostRange?.let { range ->
                        ModeledWeeklyCostSummary(range, "magnit-modeled-week-price-range")
                    }
                }
                when (quotation.estimatedWithinBudget) {
                    true -> Text("По найденным ценам укладывается в бюджет.")
                    false -> Text("По найденным ценам превышает бюджет.")
                    null -> Text(if (quotation.knownSubtotalExceedsBudget)
                        "Даже известные товары уже превышают бюджет."
                        else "Не хватает цен, чтобы проверить бюджет.")
                }
            }
            Text("Цены сети ориентировочные; итог в магазине может отличаться.",
                style = MaterialTheme.typography.bodySmall)
            Column(
                Modifier.fillMaxWidth().heightIn(max = 260.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                quotation?.lines.orEmpty().forEach { line ->
                    val cost = line.estimatedCostKopeks
                    val observedPack = line.observedPack
                    val observedUnitPrice = line.observedPackPriceKopeks
                    val modeledPurchase = line.modeledPurchaseConversion
                    if (cost != null) {
                        Text("${line.ingredientName}: ${line.skuName} · " +
                            "${line.packages} уп. · ~" +
                            ManualBasketPrices.formatKopeks(cost) + " ₽",
                            style = MaterialTheme.typography.bodySmall)
                    } else if (modeledPurchase != null && observedPack != null) {
                        val estimate = modeledPurchase
                        val quantity = approximatePurchaseQuantityText(estimate, observedPack)
                        val modeledCost = approximatePurchaseCostText(estimate)
                        Text("${line.ingredientName}: $quantity" +
                            (modeledCost?.let { " · ориентир ~${it} ₽" } ?: ""),
                            style = MaterialTheme.typography.bodySmall)
                        Text("Ориентировочно; фактическое количество может отличаться. " +
                            estimate.userCaveat,
                            style = MaterialTheme.typography.bodySmall)
                    } else if (observedPack != null && observedUnitPrice != null) {
                        val pack = observedPack
                        val readableName = ShoppingDisplayNames.forIngredient(
                            line.ingredientId)
                        val (quantityText, priceBasis) = when (pack.unit) {
                            PurchaseUnit.PIECE -> "${pack.quantity} шт." to "за коробку"
                            PurchaseUnit.MILLILITRE -> "${pack.quantity} мл" to "за бутылку"
                            PurchaseUnit.GRAM -> "${pack.quantity} г" to "за упаковку"
                            PurchaseUnit.UNPEELED_GRAM ->
                                "${pack.quantity / 1000} кг вместе с кожурой" to
                                    "за указанную массу, не за готовую упаковку"
                            PurchaseUnit.NET_WITH_LIQUID_GRAM ->
                                "банка ${pack.quantity} г вместе с заливкой" to "за банку"
                        }
                        Text("$readableName: $quantityText · ~" +
                            ManualBasketPrices.formatKopeks(observedUnitPrice) +
                            " ₽ $priceBasis. Количество для рецептов неизвестно.",
                            style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("${line.ingredientName}: цена неизвестна",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                autoFailures.forEach { Text("Не удалось получить цену: $it",
                    style = MaterialTheme.typography.bodySmall) }
            }
        }
        Text(status, style = MaterialTheme.typography.bodySmall)
        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = {
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    webChromeClient = WebChromeClient()
                    webViewClient = object: WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            automaticScan?.onPageFinished(url)
                        }
                        override fun onReceivedError(
                            view: WebView?, request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            super.onReceivedError(view, request, error)
                            if (request?.isForMainFrame == true)
                                automaticScan?.onMainFrameError(
                                    request.url.toString(), "сеть или загрузка страницы")
                        }
                        override fun onReceivedHttpError(
                            view: WebView?, request: WebResourceRequest?,
                            errorResponse: WebResourceResponse?
                        ) {
                            super.onReceivedHttpError(view, request, errorResponse)
                            if (request?.isForMainFrame == true &&
                                (errorResponse?.statusCode ?: 0) >= 400)
                                automaticScan?.onMainFrameError(
                                    request.url.toString(), "HTTP ${errorResponse?.statusCode}")
                        }
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val uri = request?.url ?: return true
                            return !(uri.scheme == "https" &&
                                uri.host in setOf("magnit.ru","www.magnit.ru"))
                        }
                    }
                    loadUrl(MagnitDomReader.ENTRY_URL)
                    browser = this
                }
            }
        )
        if (scanned.isNotEmpty()) {
            Button(onClick = {
                variants=CatalogCandidateSelector.allMatchingVariants(shopping,scanned)
                proposed=CatalogCandidateSelector.suggestForBudget(
                    shopping,scanned,city,budgetRub,System.currentTimeMillis())
                status="Подобрано: ${proposed.size} из ${shopping.count { it.grams>0 }}. Бюджет ${budgetRub} ₽ на всю неделю; неполный каталог не считается готовой корзиной."
            }) { Text("Подобрать варианты под бюджет") }
            Text("Найдено вариантов товаров: ${variants.size}. Приложение сравнит " +
                "подходящие упаковки с недельным списком. Цены примерные.",
                style=MaterialTheme.typography.bodySmall)
            if (variants.isNotEmpty()) {
                Button(
                    enabled=!strictAllergenVerification,
                    onClick={
                        val saved=variants.toList()
                        val capturedAt=System.currentTimeMillis()
                        saved.forEach { candidate ->
                            val product=candidate.product
                            onCaptured(RetailerOffer(
                                candidate.ingredientId,"Магнит",city,
                                product.productName,product.productUrl,
                                requireNotNull(product.packGrams),
                                product.priceKopeks,capturedAt,false,
                                product.availability,product.ratingStars,product.reviewCount
                            ))
                        }
                        status="Внутри FoodPlan сохранено ${saved.size} вариантов. " +
                            "Теперь можно сравнить их по бюджету и отзывам."
                        variants=emptyList()
                        proposed=emptyList()
                    }
                ) { Text("Сохранить все подходящие варианты") }
            }
            if (proposed.isNotEmpty()) {
                Text("Варианты учтены по недельной сумме и оценкам покупателей. Цены ориентировочные; наличие в магазине не проверяется.",
                    style=MaterialTheme.typography.bodySmall)
                Button(
                    enabled=!strictAllergenVerification &&
                        proposed.all { it.product.packGrams != null },
                    onClick={
                        val accepted=proposed.toList()
                        accepted.forEach { choice ->
                            onCaptured(RetailerOffer(
                                choice.ingredientId,"Магнит",city,
                                choice.product.productName,choice.product.productUrl,
                                requireNotNull(choice.product.packGrams),
                                choice.product.priceKopeks,System.currentTimeMillis(),false,
                                choice.product.availability,choice.product.ratingStars,
                                choice.product.reviewCount
                            ))
                        }
                        proposed=emptyList()
                        status="Сохранено ${accepted.size} товарных предложений. Возвращайтесь в корзину, чтобы проверить список."
                    }
                ) { Text("Подтвердить весь подобранный список") }
                Column(
                    Modifier.fillMaxWidth().heightIn(max=165.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    proposed.forEach { candidate ->
                        val product=candidate.product
                        Text(
                            "${ShoppingDisplayNames.forIngredient(candidate.ingredientId)} → " +
                            "${product.productName} · ${candidate.requiredPacks} уп. · " +
                            "${ManualBasketPrices.formatKopeks(candidate.approximateCostKopeks)} ₽ · " +
                            (product.ratingStars?.let { "★ $it (" + (product.reviewCount?.let { n -> "$n отзывов" } ?: "количество отзывов неизвестно") + ")" } ?: "Нет данных о рейтинге"),
                            style=MaterialTheme.typography.bodySmall
                        )
                        TextButton(
                            enabled=!strictAllergenVerification &&
                                product.packGrams != null,
                            onClick={
                                onCaptured(RetailerOffer(
                                    candidate.ingredientId,"Магнит",city,
                                    product.productName,product.productUrl,
                                    requireNotNull(product.packGrams),
                                    product.priceKopeks,System.currentTimeMillis(),false,
                                    product.availability,product.ratingStars,product.reviewCount
                                ))
                                proposed=proposed.filterNot { it.ingredientId==candidate.ingredientId }
                                status="Подтверждено: ${product.productName}. Запись появится в корзине."
                            }
                        ) { Text("Использовать этот товар") }
                    }
                }
            }
            Box {
                OutlinedButton(onClick = { menuOpen = true }) {
                    Text(shopping.firstOrNull { it.ingredient.id==assigned }
                        ?.ingredient?.id?.let(ShoppingDisplayNames::forIngredient) ?:
                        "Выберите продукт из списка, для которого проверяете цену.")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest={ menuOpen=false }) {
                    shopping.filter { it.grams>0 }.forEach { need ->
                        DropdownMenuItem(
                            text = { Text(ShoppingDisplayNames.forIngredient(need.ingredient.id)) },
                            onClick = { assigned=need.ingredient.id;menuOpen=false }
                        )
                    }
                }
            }
            Text("Цену можно сохранить только для товара, подходящего к выбранной позиции списка.",
                style = MaterialTheme.typography.bodySmall)
            Column(Modifier.fillMaxWidth().heightIn(max=180.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                scanned.forEach { product ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(product.productName, style = MaterialTheme.typography.bodySmall)
                            Text("${ManualBasketPrices.formatKopeks(product.priceKopeks)} ₽ · ${product.packGrams?.let { "$it г" } ?: "вес не определён"}",
                                style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = {
                            if(product.productUrl.startsWith("https://magnit.ru/product/")) {
                                browser?.loadUrl(product.productUrl)
                                status = "Открыта карточка товара на сайте Магнита. " +
                                    "Там можно посмотреть реальные отзывы и подробный состав. " +
                                    "Ничего не добавляется в корзину магазина."
                            }
                        }) { Text("Карточка и отзывы") }
                        TextButton(
                            enabled = !strictAllergenVerification &&
                                assigned.isNotEmpty() &&
                                product.packGrams != null &&
                                RetailerProductMatcher.matchesIngredient(assigned,product.productName),
                            onClick = {
                                val grams = product.packGrams ?: return@TextButton
                                onCaptured(RetailerOffer(
                                    assigned,"Магнит",city,product.productName,product.productUrl,
                                    grams,product.priceKopeks,System.currentTimeMillis(),false,
                                    product.availability,product.ratingStars,product.reviewCount
                                ))
                                status = "Сохранена примерная цена: ${product.productName}. Можно проверить ещё один товар."
                            }
                        ) { Text("Сохранить цену") }
                    }
                }
            }
        }
    }
}
