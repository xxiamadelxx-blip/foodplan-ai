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

## Текущая рабочая ветка · 6 декабря 2026 · source/test SHA 0871ca5

- Ветка `m4/integrated-retail-20261022`, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3). Точный Android CI [#47665913952](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665913952) прошёл JVM/APK и эмуляторные тесты **81/81**, без пропусков и ошибок; M5 ADB force-stop/cold relaunch **8/8**. Проверялся эмулятор, не физический телефон.
- Исправлен M2 gate: Android CI artifact [#15994278188](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665913952/artifacts/15994278188) подтвердил **150/150 DOCUMENTARY_REVIEWED**, 0 pending, 0 invalid. Это документарная очередь методов; общий M2 остаётся OPEN по применимым факторам выхода/удержания и другим независимым критериям. [Migration report](docs/qa/M2_DOCUMENTARY_GATE_MIGRATION_20261206.md).
- M3 exact-run evidence [#15993983694](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665913952/artifacts/15993983694) экспортирован вместе с планом на 7 дней / 21 приём / 31 продукт. Предварительные сырьевые макродоли в диапазонах 7/7 дней не подтверждают пищевую достаточность.
- M4: 35/35 публичных цен наблюдались двумя пакетами; проверка фактической недели даёт 28/31 строк с массой упаковки и известный минимум **7 802,96 ₽**. Бананы, яйца и масло имеют публичную цену упаковки, но число упаковок остаётся UNKNOWN. Известная часть уже выше тестового бюджета 356 ₽; полный итог не утверждается. [M4 evidence report](docs/qa/M4_PUBLIC_PRICE_SNAPSHOT_20261206.md).
- M5 artifact [#15995600702](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665913952/artifacts/15995600702) фиксирует 8/8 эмуляторных перезапусков; физическое устройство не проверено. Debug APK [#15993794444](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665913952/artifacts/15993794444) доступен для QA.
- M6 packaging [#47665913980](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665913980) passed unsigned packaging; artifact [#15994344571](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665913980/artifacts/15994344571) is non-installable and not for distribution. Persistent signing and update compatibility remain open.
- Полный exact-SHA отчёт: [docs/qa/GAUNTLET_20261206_0871CA5.md](docs/qa/GAUNTLET_20261206_0871CA5.md). M2 overall, M3 sufficiency, M4 full price/pack conversion, physical M5 and signed release/update compatibility remain open.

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
