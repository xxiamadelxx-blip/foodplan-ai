# M4 · ВкусВилл: robots-проверка публичного поиска · 15.12.2026

## Фактическая доступность источника

Из облачной среды выполнены только два read-only HTTP-запроса:

- `https://vkusvill.ru/robots.txt` вернул HTTP 200. Файл содержит `Disallow: */?*`, более конкретное `Allow: /search/?q=*` и `Crawl-delay: 2`.
- Официальная карточка `https://vkusvill.ru/goods/gerkules-ovsyanye-khlopya-1248/` вернула HTTP 401. Robots также запрещает `*/-*`, что совпадает с дефисной частью этого URL.

Поэтому текущая интеграция не читает карточки ВкусВилла и не извлекает оттуда цену, фасовку, наличие или данные этикетки. Разрешённый поисковый путь остаётся только поиском названий-кандидатов; он не создаёт retailer offer и не участвует как подтверждённая цена в недельной корзине. Не обходить 401, robots запрет или антибот-ограничение.

## Исправление парсерной политики

`VkusvillPublicSearchAdapter` раньше искал точное наличие `Allow: /search/?q=*` и отдельно блокировал общий `Disallow: /search/`. Такой подход не применял robots precedence по специфичности и не проверял запреты для конкретного query. Теперь политика сохраняет правила wildcard-группы, сопоставляет точный URL path + query, выбирает самое специфичное правило (при равной длине выигрывает Allow) и требует явного разрешающего правила. Задержка берётся из wildcard-группы с минимумом 2 секунды; при отсутствующем/ошибочном robots документе или отказе правила запросы остаются закрыты.

Android instrumentation регрессии покрывают широкое запрещение query с более узким разрешением поиска, более узкий запрет отдельного query, конфликт с одинаковой специфичностью, чужую user-agent группу, отсутствующее разрешение, captcha, placeholder HTML, сетевой отказ и отсутствие выдуманной цены.

## Статус проверки

Локальный cloud checkout не содержит Gradle wrapper, установленного Gradle или Android SDK, поэтому Kotlin проверялся в GitHub Actions. Code/test SHA [`58f100a98ec41d3a4c68b5cfa9530e918d562153`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/58f100a98ec41d3a4c68b5cfa9530e918d562153) прошёл Android CI [#49643057630](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057630): JVM/debug APK, **138/138 Android instrumentation tests**, **31/31 emulator force-stop/cold-relaunch steps**. M5 evidence artifact [#16931147229](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057630/artifacts/16931147229), SHA-256 `584a08931b8530bfbe659ce22d9c40d74f4bac86414979d238c629a824eb1109`. Это эмулятор, не физический телефон.

M4 PR gate [#49643057261](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057261) прошёл offline checks; живые price reads были пропущены PR guard. Gate PASS подтверждает тесты политики/планировщика, а не работающие цены ВкусВилла. Цена сети для этого магазина остаётся UNKNOWN.

## Точечное уточнение: видимая цена за килограмм · SHA d467a25b

Следующая read-only проверка разрешённого публичного поиска нашла цену в самой карточке результата: куриное филе, SKU #488, **695 ₽/кг**. У карточки нет подтверждённой фасовки. Поэтому `VkusvillPublicSearchAdapter` теперь сохраняет строго типизированное `pricePerKgKopeks`, исходный URL поиска и массу только если она явно указана в названии товара. Парсер берет только видимую `.ProductCard__price .Price--label`, проверяет единицу `/кг`, и игнорирует скрытые и зачёркнутые цены. Масса упаковки остаётся UNKNOWN.

В приложении цену показываем только как справочную цену за килограмм с отдельной пометкой неизвестной фасовки. Она не участвует в `RetailWeekQuoter`, списке стоимости покупок или бюджете. Парсер не выдаёт ₽/кг за цену пачки, не утверждает наличие товара и не читает карточки `/goods/`.

Exact code/test SHA [`d467a25b0cf822a517bb15c3dd500140a84b6773`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/d467a25b0cf822a517bb15c3dd500140a84b6773) passed Android CI [#49650760564](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49650760564): JVM/debug build, **139/139 Android instrumentation tests**, **31/31 emulator force-stop/cold-relaunch steps**. M4 PR gate [#49650760425](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49650760425) passed offline only; it skipped live retailer reads as required. M6 installed-update/profile-restore passed on emulator in [#49650760384](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49650760384), with a disposable signer. These checks do not prove a full VkusVill basket price or physical-device behavior.


## Точечная проверка цены упаковки и восстановления профиля · SHA 11601f59

На разрешённой публичной странице поиска результат SKU #64315 «Хлопья овсяные, 400 г» показывал видимую текущую цену **65 ₽/шт**. `VkusvillPublicSearchAdapter` создаёт package offer только когда цена `/шт` и явная масса находятся на одной точной карточке, URL соответствует разрешённому поиску, а название проходит ingredient matcher. Предложение имеет фасовку 400 г, сумму 6 500 копеек и `availability=UNKNOWN`. Значение ₽/кг для куриного SKU #488 остаётся только справочным; автоматически в цену упаковки оно не переводится.

SKU #1248, «Геркулес “Овсяные хлопья”, 400 г», показывал 54 ₽/шт, но неоднозначность поставщиков и manufacturer-review gate не позволяют включать его в планировщик. Это предложение не становится безопасным или точным лишь из-за известной массы. Для пригодного SKU #64315 тестовая корзина с потребностью 650 г рассчитывает 2 упаковки, 130 ₽, остаток 150 г. Это оценка по цене каталожной карточки; наличие и checkout цена не подтверждены. Полная неделя остаётся UNKNOWN.

Предложения сохраняются в профиле. Исправление в `ProfileStore.snapshot` разрешило восстановление canonical Magnit и VkusVill offer URLs; до этого snapshot decoder отбрасывал VkusVill данные, несмотря на успешное сохранение. Проверки включают `visiblePerItemPriceAndNamedMassBecomeExactPackageQuote`, `productsScreenShowsVkusvillPackPriceAndUnknownAvailability` и `vkusvillVisiblePackagePricePersistsWithUnknownAvailability`.

Exact code/test SHA [`11601f59b67bb75b83f84fba745d000aa18ed349`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/11601f59b67bb75b83f84fba745d000aa18ed349) прошёл Android CI [#49669712428](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428): **142/142 Android instrumentation tests** и **31/31 emulator force-stop/cold-relaunch**. M4 PR gate [#49669712429](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712429) прошёл offline only, live reads не выполнялись. M6 update/profile restore [#49669712376](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712376) прошёл на эмуляторе с одноразовой подписью; артефакт unsigned/non-installable. Реальные HTTP detail pages `/goods/` не запрашивались: robots запрет и HTTP 401 сохраняются. Эмуляторные проверки не являются проверкой физического устройства.
