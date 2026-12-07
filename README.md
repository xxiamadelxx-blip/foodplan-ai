# FoodPlan AI

## Постоянный контекст и очередь разработки

**[CONTEXT.md](CONTEXT.md) — главный журнал пользовательских требований.**
Перед изменениями нужно читать его вместе с **[MILESTONES.md](MILESTONES.md)**.
[Пострелизные задачи](docs/POST_RELEASE_BACKLOG.md) и
[пользовательский сценарий](docs/USER_JOURNEY_CONTRACT.md)
содержат конкретные критерии приёмки. Правила автономной работы:
[AGENTS.md](AGENTS.md).

**Уточнение от 22.10.2026:** вкусовой опрос использует визуальные примеры 25 блюд, преимущественно знакомой домашней еды. В покупках приложение показывает обычные названия продуктов и предпочитает подтверждённые упаковки, штуки и знакомые единицы; неподтверждённая фасовка остаётся UNKNOWN. На ранее проверенном SHA `d10fd51` экран меню явно сообщал, что пищевая ценность рассчитана по продуктам до приготовления и полноценность недели не подтверждена. Текущий exact-SHA статус приведён ниже; физический телефон не тестировался.

**Статусы рабочей ветки и релиза различаются:** [PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3)
содержит код и инженерные проверки, которые могут отсутствовать в `main`.
Новые пострелизные решения не меняют дорожную карту M0→M6.

Бесплатное Android-приложение для России. **Цель:** персональный рацион на семь дней и собственный список продуктов с ценами выбранного магазина, отзывами и ограничением по бюджету.

**Корзина только в FoodPlan AI.** Никакого переноса в корзину магазина, оформления или оплаты заказа.

## Текущая рабочая ветка · 7 декабря 2026 · проверенный source/test SHA d32a1a2

- Рабочая ветка m4/integrated-retail-20261022, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base m2/sku-evidence-gap-inventory-20261020. Проверенный source/test SHA [d32a1a21ce757e4e4f1157002b182b223c62b64d](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/d32a1a21ce757e4e4f1157002b182b223c62b64d); PR #1/#2/#3 остаются открытыми и неслитыми.
- Android CI [#47744172834](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834) прошла static/JVM/APK и emulator jobs: JVM 413 tests, Android UI 87/87, 0 skipped/failed. При старте эмулятора были временные ADB ошибки; повторная инициализация завершилась штатно.
- M5 evidence [#16026579210](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16026579210): ADB force-stop и холодный запуск с восстановлением недели прошли 8/8 на эмуляторе. Физический Android не проверялся.
- M2 documentary methods [#16026384227](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16026384227): 150/150; raw K/P/F/C recalculation [#16027401250](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16027401250): 150/150 без расхождений, 36 ingredient IDs. M2 остаётся OPEN; cooked yield, retention и точные SKU allergen traces не сертифицированы.
- M3 export [#16027421233](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16027421233): 7 дней / 21 блюдо / 31 ингредиент, PASS_AGGREGATION_ONLY. Android regression проверяет, что нут с рассолом не становится слитым нутом по граммам или питательной ценности. Недельная полноценность и точный бюджет не подтверждены.
- Budget stress grid на той же реальной 31-позиционной неделе: 100, 356, 2 500, 63 218 и 100 000 ₽. В каждом случае точный итог и `within_budget` остаются UNKNOWN; известная часть 7 802,96 ₽ превышает первые три лимита. Источник цены подтверждён для 28/31; непреобразованные единицы банана, яйца и масла остаются UNKNOWN. [Evidence JSON](docs/qa/evidence/m4-public-chain-20261206/budget-stress-grid-20261207.json).
- M4 exact-SHA offline workflow [#47744172713](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172713) прошёл; live reads пропущены PR guard. Последний manual read [#47738294077](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47738294077): 35/35 публичных цен; полный итог UNKNOWN. Модельная оценка 8 138,45 ₽ не меняет exact quote.
- M6 [#47744172657](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172657) прошёл update/profile restore с тестовым baseline и ephemeral signer. Артефакт [#16027990048](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172657/artifacts/16027990048) unsigned/non-installable; постоянная подпись и публичный релиз заблокированы.
- Debug QA APK [artifact #16026578448](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16026578448): [скачать](/workspace/foodplan-ai-debug-d32a1a2.apk), SHA-256 `3718f6706c87e296cdb3c5c0afc11e718db6c9bba124354c5a807c82390fc5f4`. Это debug-сборка для QA, не релиз.
- Точный отчёт: [GAUNTLET_20261207_D32A1A2.md](docs/qa/GAUNTLET_20261207_D32A1A2.md). Следующая конкретная задача — новый применимый M2 cooked-yield/retention источник; не повторять отказавшие страницы риса и поставщика.

## Предыдущий checkpoint · source/test SHA 80bb286

- Ветка `m4/integrated-retail-20261022`, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), source/test SHA `80bb2860c828e43af0c372ad78335f8aac89b5d5`. Android CI [#47698669337](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669337) прошёл: обе jobs, Android UI **81/81**, M5 cold restart **8/8** на эмуляторе. Физическое устройство не проверялось.
- Локально: Kotlin/domain **397/397**, Python unittest **146/146**. M2 documentary-method gate **150/150**, 0 pending/invalid; full M2 остаётся OPEN.
- M2: ограниченные оценки отдельных картофельных компонентов: очищенный варёный картофель около **208 г**; печёный картофель с кожурой около **259,2 г**. Кандидат yield для говяжьего рагу отклонён. Полный выход, готовое КБЖУ, retention и SKU-эквивалентность не подтверждены. [Картофельный салат](docs/qa/M2_POTATO_SALAD_BOILED_EDIBLE_MASS_SOURCE_CHECK_20261206.md), [печёный картофель](docs/qa/M2_JACKET_POTATO_BAKED_MASS_YIELD_SOURCE_CHECK_20261206.md), [кандидат говядины](docs/qa/M2_BEEF_CHICKPEA_BRAISE_YIELD_CANDIDATE_CHECK_20261206.md).
- M3 export [#16008198150](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669337/artifacts/16008198150): 7 дней / 21 блюдо / 31 продукт, `PASS_AGGREGATION_ONLY`; полноценность питания и доступность по бюджету не подтверждены.
- M4 [#47698669338](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669338) прошёл offline; live price reads пропущены защитой PR. Снимок 35/35 наблюдений, 28/31 точных фасовок, известная часть **7 802,96 ₽**, полный итог UNKNOWN.
- M6 packaging [#47698669351](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669351) прошёл, но [#16007694437](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669351/artifacts/16007694437) — unsigned/non-installable. QA debug APK [#16008845557](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669337/artifacts/16008845557) не является релизом.
- Точный отчёт: [Gauntlet 80bb286](docs/qa/GAUNTLET_20261206_80BB286.md). Открыты M2 overall, M3 adequacy и полный недельный бюджет, полный M4 total, физический M5, постоянная подпись релиза и совместимость обновления.

## Предыдущий checkpoint · source/test SHA e092d8a

- Ветка `m4/integrated-retail-20261022`, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), source/test SHA `e092d8a3ef75ba990bf5783a4d29c9de1eb7bca5`. Android CI [#47693427217](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217) прошёл: обе jobs, Android UI **81/81**, M5 cold restart **8/8** на эмуляторе. Физическое устройство не проверялось.
- Локально: Kotlin/domain **395/395**, Python unittest **146/146**.
- M2 documentary-method gate **150/150**, 0 pending/invalid; full M2 остаётся OPEN. Приближённая масса курицы в `cur_chicken_rice_soup` — **107.71 г** по ограниченному коэффициенту 0.6949. Это не масса супа или измеренное КБЖУ. USDA-кандидат индейки с кожей для `cur_turkey_potato_roast` не применён из-за другого состояния сырья и метода. [Отчёт источника](docs/qa/M2_CHICKEN_RICE_SOUP_BOILED_MASS_YIELD_SOURCE_CHECK_20261206.md); [отклонённый кандидат](docs/qa/M2_TURKEY_BREAST_ROAST_YIELD_CANDIDATE_CHECK_20261206.md).
- M3 export [#16006222451](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006222451): 7 дней / 21 блюдо / 31 продукт, `PASS_AGGREGATION_ONLY`. Полная пищевая достаточность и affordability не подтверждены; реальные цены в weekly export UNKNOWN.
- M4 guarded run [#47693427173](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427173) прошёл offline; live product reads пропущены. Сохранённый снимок: 35/35 наблюдений, точная фасовка 28/31, известная часть **7 802,96 ₽**, полный итог UNKNOWN.
- M6 packaging [#47693427240](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427240) прошёл, но артефакт [#16004814957](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427240/artifacts/16004814957) unsigned/non-installable. QA debug APK [#16006470704](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006470704), SHA-256 `ad046d3bca86811c67578716bd0d5f02751e517d80bdf5cd924e73302a1cd594`: [скачать APK](/workspace/foodplan-ai-debug-e092d8a.apk).
- Точный отчёт [Gauntlet e092d8a](docs/qa/GAUNTLET_20261206_E092D8A.md). Открыты M2 overall, M3 adequacy и полный недельный бюджет, полный M4 total, физический M5, постоянная подпись релиза и совместимость обновления.

## Предыдущий checkpoint · source/test SHA 911aeb4

- Рабочая ветка `m4/integrated-retail-20261022`, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3); проверенный source/test SHA `911aeb46ac9d9b6a6a62f4f1c025cd7fe5e09475`. Android CI [#47657817298](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298), M4 [#47657817231](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231), M6 [#47657817195](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817195) прошли. Android CI потребовала повторения после первой ошибки Maven Central HTTP 429.
- JVM/domain и debug APK build PASS; Android emulator smoke — **81/81** instrumentation, **0** skipped/failed; M5 ADB cold restart — **8/8**. Физический телефон не тестировался. [M5 evidence #15991811347](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298/artifacts/15991811347).
- M2 documentary method queue: **150/150 source-reviewed**. Ограниченные компонентные оценки: капуста в `cur_pork_cabbage` ≈ **232.5 г** и морковь в `cur_turkey_buckwheat` ≈ **134.4 г** после указанной обработки. Это не выход целых блюд, измеренное КБЖУ или retention. Независимая intake-проверка: **150 черновиков, 0 сертифицировано**. [Cabbage](docs/qa/M2_CABBAGE_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md); [carrot](docs/qa/M2_CARROT_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md); full M2 остаётся OPEN.
- M3 current production export [#15990724698](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298/artifacts/15990724698): `PASS_AGGREGATION_ONLY`, 21 meals / 31 ingredients; price UNKNOWN. Он не подтверждает индивидуальную достаточность питания или полную доступность по бюджету.
- M4 [run #47657817231](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231), [evidence #15991685486](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231/artifacts/15991685486): **35/35** public prices read, exact price/package for **28/31** ingredients, known subset **7,802.96 ₽**. Full-week total остаётся UNKNOWN для banana/egg/oil unit conversions.
- QA debug APK: [artifact #15991038995](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298/artifacts/15991038995). M6 [artifact #15990454580](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817195/artifacts/15990454580) unsigned and `installable=false`; persistent signing and update compatibility remain unverified.
- Exact-SHA report: [docs/qa/GAUNTLET_20261206_911AEB4.md](docs/qa/GAUNTLET_20261206_911AEB4.md). M2 overall acceptance, M3 adequacy/whole-week affordability, M4 full-week total, physical M5, and signed release/update compatibility remain open.
## Историческая отправная точка · 20 октября 2026
- M0–M1: репозиторий, анкета, локальное сохранение, тесты.
- M2: 25 оценок блюд; **200 комбинаторных шаблонов + 76 отдельно составленных черновых рецептов**. Импортёры двух наборов USDA FoodData Central с независимой сверкой оригинальных архивов, точные источники КБЖУ для 37 из 37 ингредиентов (36 USDA, 1 российский производитель) и реестр состояний массы 37 ингредиентов (сырое/сухое/без рассола/упакованное). Подтверждено независимо **0 из требуемых 150**: этап ещё не принят.
- M3: семь дней, предварительные граммовки/КБЖУ, добавлен черновой подбор безопасных замен с ограничением по бюджету.
- M4: список на неделю, запасы, полный учёт фасовки и цен, экспериментальное чтение Магнита, подбор вариантов по цене и реальным отзывам, статус доступности по адресу. Другие магазины пока не подключены.
- M5: замены блюд и пересчёт списка.
- M6: неполная приёмка и тестирование. **Финальная APK ещё не готова.**

Бюджет выбирается непрерывным ползунком **100–100 000 ₽** с точным вводом любого целого рубля, включая **356 ₽ и 63 218 ₽**. При невозможности собрать полноценную неделю приложение показывает отдельно частичный, строго ограниченный известными ценами список продуктов с предварительным КБЖУ и предупреждением о дефиците. Оно не называет такой набор сбалансированным рационом.

Бюджет 2 500 ₽ запрещает заведомо неподъёмную корзину, 25 000 ₽ расширяет выбор продуктов/возможности разнообразия, но деньги не тратятся искусственно. Оценка товара без подтверждённых отзывов не придумывается, а при отсутствии цен соответствие бюджету не подтверждается.

См. [дорожную карту](docs/ROADMAP.md), [критерии выпуска](docs/qa/RELEASE_GATE.md), [Gauntlet](docs/qa/BUDGET_GAUNTLET.md) и [источники данных](docs/DATA_AND_PRICING.md).

Код: Kotlin, Jetpack Compose, offline-first DataStore, детерминированное доменное ядро, GitHub Actions. Никаких обязательных платных AI-API.
