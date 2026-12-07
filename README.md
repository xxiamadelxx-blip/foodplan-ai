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

## Текущая рабочая ветка · 7 декабря 2026 · проверенный source/test SHA bc7d39a

- Ветка `m4/integrated-retail-20261022`, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`; exact source/test SHA [bc7d39a8bc96aa10982a478531a47b721e6a4375](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/bc7d39a8bc96aa10982a478531a47b721e6a4375). Exact report: [Gauntlet](docs/qa/GAUNTLET_20261207_BC7D39A.md).
- Добавлен независимый cooked-component source/evidence audit лосося в рецепте `cur_salmon_tomato_millet_bake`; он считает только компонент блюда и явно оставляет complete-dish yield/nutrition/retention UNKNOWN.
- Exact Android CI [#47800958975](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975) прошёл static/JVM/APK, Android UI **87/87**, M5 force-stop/cold relaunch **8/8 на эмуляторе** [#16052580910](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16052580910). Физическое устройство не проверялось. Local Python unittest: **176/176 PASS**.
- M2: documentary methods **150/150**, raw macros **150/150** (36 ingredient IDs / 37 sources), cooked-component audit **5/5**. Полный M2 остаётся OPEN: завершённое блюдо, retention и точная маркировка SKU `1000091079` не подтверждены; UNKNOWN не означает безопасность.
- M3 actual-week audit [#16051845791](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16051845791): **7 дней / 21 блюдо / 31 ингредиент**, `PASS_AGGREGATION_ONLY`; персональная достаточность и полная стоимость не подтверждены.
- Отдельный live M4 workflow на этом SHA [#47801006863](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47801006863): **35/35** публичных цен, **28/31** точных конверсий покупок; известная часть — **7 807,96 ₽**, модельная частичная сумма — **8 143,45 ₽**, полная сумма UNKNOWN для banana/egg/oil. Это не цена checkout.
- M2 live retailer check [#47801006553](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47801006553) сохранил точные причины отказа: состав rice SKU не совпал с заявленным, другой запрос завершился transport error, egg public page не показала ожидаемого поставщика. Никакой physical package label или allergy clearance не получено.
- M6 [#47800958905](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958905) прошёл update/profile smoke на эмуляторе с одноразовым CI signer; постоянная подпись не проверена. M6 unsigned artifact не installable и не является релизом.
- Debug QA APK: [workflow artifact #16052400002](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47800958975/artifacts/16052400002), локально `/workspace/foodplan-ai-debug-bc7d39a8/app-debug.apk`, SHA-256 `83ebb5ffb5cfb34f5cc6c286d9cb3744d595dd4207595cc1a50dc531a55d7b7b`. Это installable debug build, не release APK.
- Следующая задача M2: найти актуальную обратную этикетку, напрямую связанную с EAN `4602358004653` и SKU Магнита `1000091079`; при отсутствии источника сохранить `MISSING_OR_UNVERIFIED_LABEL` и продолжить независимую открытую задачу. Остальные блокеры M3/M4/M5/M6 — в [точном отчёте](docs/qa/GAUNTLET_20261207_BC7D39A.md).

## Предыдущий checkpoint · source/test SHA 0c25cc2

## Предыдущий checkpoint · source/test SHA b2c674d

- Exact Android CI [#47758333485](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333485) passed JVM/domain, debug APK and emulator UI smoke; M5 force-stop/cold relaunch was **8/8 on an emulator**. M2 documentary methods and raw macros were 150/150. M3 budget lower-bound behavior was the change at this checkpoint. [Exact report](docs/qa/GAUNTLET_20261207_B2C674D.md).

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
