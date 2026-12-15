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
