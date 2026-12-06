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

## Текущая рабочая ветка · 6 декабря 2026 · source/test SHA 0b3495c

- Ветка `m4/integrated-retail-20261022`, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), source/test SHA `0b3495c6602fddfb6ae9adaf9f14f4417e1238e8`. Android CI [#47679046766](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47679046766): JVM/APK и **81/81** UI tests PASS; **8/8** emulator cold-restart steps PASS after the first M5 attempt hit a system Pixel Launcher ANR. Физический телефон не проверялся.
- M2 documentary-method subgate: **150/150 PASS**, full M2 remains OPEN. [Gate artifact #16000307158](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47679046766/artifacts/16000307158). A limited approximate chicken-component yield was added for `cur_oven_chicken_vegetables`; no whole-dish yield or cooked nutrition is claimed. [Source report](docs/qa/M2_CHICKEN_BREAST_OVEN_MASS_YIELD_SOURCE_CHECK_20261206.md).
- M3 actual-week export [#15999723748](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47679046766/artifacts/15999723748) contains 7 days / 21 meals / 31 products and `PASS_AGGREGATION_ONLY`. Python suite: **146/146**. Limited-budget basket selection favors estimated raw-energy value inside safe whole-pack stages; this does not prove dietary adequacy or full-week affordability.
- M4 guarded run [#47679046798](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47679046798) passed offline gates and skipped live product reads. Saved snapshot is 35/35 observations, 28/31 exact week packs, known subtotal **7 802,96 ₽**, full total UNKNOWN. [Evidence #16000432308](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47679046798/artifacts/16000432308).
- M6 [#47679046767](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47679046767) passed unsigned packaging; artifact [#15999607779](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47679046767/artifacts/15999607779) is non-installable. QA debug APK: [#16000675705](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47679046766/artifacts/16000675705). Persistent signing and update compatibility remain open.
- Exact-SHA report: [docs/qa/GAUNTLET_20261206_0B3495C.md](docs/qa/GAUNTLET_20261206_0B3495C.md). M2 overall, M3 adequacy/full-week budget, M4 full price, physical M5, and signed-release/update compatibility remain open.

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
