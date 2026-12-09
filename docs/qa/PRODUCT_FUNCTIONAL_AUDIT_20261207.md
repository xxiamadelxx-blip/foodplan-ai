# FoodPlan AI · функциональный аудит M1

## Срез и подтверждение

Аудит основан на exact application/test SHA
[4a687091a23098db5424b2aee1d62437479f93c9](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/4a687091a23098db5424b2aee1d62437479f93c9),
ветке m4/integrated-retail-20261022, draft PR #3 и exact Android CI
[#48234385926](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48234385926). Static/JVM/debug APK,
121/121 Android production UI tests и M5 OS force-stop/cold relaunch 10/10 PASS на emulator. E2E готовки на несколько дней наблюдает production DataStore до действия Save и подтверждает persisted batch selection. M6 installed update/profile restore 8→9 PASS на emulator с disposable CI signer. Ни один результат не является физическим телефоном или production-signing доказательством.

Последний exact full-week live M4 run [#48199795205](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48199795205) прочитал 35/35 официальных страниц «Магнита». Production-неделя: 7 дней / 21 блюдо / 31 покупочная потребность; 28/31 потребностей имеют подтверждённые упаковочные цены, известная часть — 7,745.56 ₽. Конверсии банана, яйца, масла и полный недельный итог остаются UNKNOWN. Текущий PR gate [#48234385887](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48234385887) выполнил offline проверки и пропустил live reads по guard; это не подтверждение цены при checkout, локального наличия или SKU safety.

## Фактическое состояние модулей · code/test SHA 4a68709

| Модуль | Статус | Что подтверждено и что ещё открыто |
|---|---|---|
| Пищевой портрет | Интегрирован частично | Structured FoodPortrait отделяет строгие ограничения от мягких предпочтений; редактирование и visual taste survey сохраняются. Representative profiles пройдены, но не каждый параметр имеет отдельный UI-контрфакт. |
| Анкетирование и первый запуск | Интегрировано, production E2E подтверждён | Android UI проходит профиль → семидневное меню → покупки → замену и изменения. Force-stop/relaunch тестируется на эмуляторе, не на физическом телефоне. |
| Предпочтения и строгие ограничения | Частично интегрированы, fail-closed подтверждён | Vegan/exclusion и молочная аллергия проходят production UI flow; неизвестные SKU labels не объявляются безопасными. Полный exact-SKU состав и следы аллергенов остаются UNKNOWN. |
| Кухонное оборудование и инструменты | Интегрированы частично, проверено на UI-профилях | Оборудование участвует в фильтрации; low-equipment profile сохраняет допустимость меню. Вместимость посуды, место хранения и повторный разогрев проверены не полностью. |
| Магазины и ассортимент | Частично интегрированы | Store/city ограничивают выбор price offers; смена сети не переносит цену другого магазина. Полный SKU каталог, точное локальное наличие и свежесть всех позиций не подтверждены. |
| Цены и бюджет | Интегрированы частично; полный итог UNKNOWN | Произвольный бюджет, slider, ручные оценки упаковки и перерасчёт корзины работают. Контрфакт 63,218 ₽→100 ₽ показывает дефицит известной части и сохраняет pinned meals. UI передаёт и отображает возраст подтверждённых retailer/pack observations; это не меняет неизвестные цены и единицы. Full-week live покрытие остаётся 28/31 pack conversions; checkout price и полный итог неизвестны. |
| Домашние запасы | Интегрированы, ключевые действия подтверждены E2E | Запас уменьшает покупки; генерация недели не списывает pantry. Покупка создаёт новую партию после подтверждения DataStore, приготовление списывает только по действию пользователя. Force-stop E2E повторно читает сохранённое состояние; срок хранения смоделирован не полностью. |
| База рецептов | Структурирована; M2 открыт | 150 authored recipes имеют documentary method review 150/150 и raw K/P/F/C recalculation 150/150 по 36 ingredient IDs; 9 cooked-component records пересчитаны независимо. Это не подтверждает применимость whole-dish yields, retention, текущую маркировку SKU или нутриционную достаточность. Массовое наполнение остановлено. |
| Движок персонализации | Детерминированный, частично интегрирован и production UI проверен | Safety/diet/exclusion/equipment/time gates предшествуют ranking; порции, pantry, бюджет и покупки связаны. Representative profiles A–E пройдены; dietary adequacy и полная цена недели не подтверждены. |
| Семидневное меню | Интегрировано; production E2E подтверждён | Production export: 7 дней / 21 блюдо / 31 need. UI проверяет ограничения, замену, закрепление, refresh дня и порции. Batch cooking на 3 дня сохраняется через DataStore, 121/121 UI tests PASS. Неделя не сертифицирована как нутриционно достаточная. |
| Умный список покупок | Интегрирован, price coverage частичный | Список строится из утверждённой недели, объединяет потребности и вычитает pantry. Покупка и сохранение списка/остатков проверены через production UI/DataStore. Цены и unit conversions неполны; full total UNKNOWN. |
| Замена блюд и корректировка плана | Интегрированы и подтверждены production E2E | Замена слота, pin, refresh дня, порции и budget counterfactual пересчитывают зависимые покупки; остальные сохранённые блюда не перегенерируются без необходимости. |
| Обратная связь и адаптация | Реализованы; production UI и process-restart проверены | Эмуляторный M5 E2E записывает две причины TIME для разных рецептов в production DataStore, завершает процесс, запускает новый PID и видит соответствующее объяснение в правильном дне меню. Отдельная production UI E2E проверяет мягкое влияние повторных сигналов на ranking следующей недели. Явные настройки и safety gates выше inferred preferences; одиночный пропуск не считается нелюбовью к продукту. |
| Сохранение пользовательских данных | DataStore интегрирован; emulator evidence PASS | Сохранённые неделя, профиль, feedback и pantry читаются после force-stop/cold launch; M5 прошёл 10/10; точный run 48234385926. Update/profile restore 8→9 проходит с disposable CI подписью. Физическое устройство и production signature не проверены. |
| Backend/API | Отсутствует по принятой offline-first архитектуре | Планирование локальное, без обязательного LLM/backend. Retailer adapters сохраняют только наблюдаемые факты; при пробелах UI показывает UNKNOWN. |

## Наблюдаемый путь данных

Экран `FoodPlanApp / FoodPlanHomeScreen` читает `ProfileStore.snapshot` из
Android DataStore. Snapshot содержит профиль и FoodPortrait, taste votes,
пользовательский бюджет, city/stores, оборудование, запасы и обратную связь.
План строится через `RecipeConstructor.constructWeek` и
`SevenDayPlanner.plan`: строгие allergy/diet/exclusion/equipment/time gates,
затем детерминированное ранжирование и порции. `BudgetWeekRefiner`,
retailer offers и price inputs уточняют только подтверждённые цены; неизвестные
и несопоставимые единицы остаются UNKNOWN. `ShoppingAggregation.fromDays`
объединяет потребности и вычитает пригодные домашние остатки. При редактировании
меню `SavedWeekPlanner` сохраняет затронутые изменения, а shopping
пересчитывается из утверждённой недели. Pantry не списывается при создании
плана; подтверждённая покупка создаёт lot после DataStore read-back, а
приготовление расходует запас только после действия пользователя.

## Сквозное покрытие и оставшиеся блокеры

Production UI suite [#48223953954](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953954) прошла 121/121. Representative profiles: A — малый бюджет, минимальная кухня и мягкое нелюбимое блюдо; B — полная кухня и режим выходного дня; C — строгая vegan/exclusion настройка и fail-closed milk allergy; D — мало времени и batch cooking на три дня; E — значительный pantry и ограниченная сеть. Counterfactuals покрывают 63,218→100 ₽ при pinned meals, оборудование, аллерген, ручные упаковочные цены, магазин, порции, запасы, замену и сохранение после relaunch. User-entered prices в budget flow не являются retailer quotes. M5 10/10 OS force-stop/cold relaunch включает реальные feedback events и adaptation explanation.

Остаются OPEN: точные package conversions и полная недельная стоимость; применимость cooked-yield/retention и dietary adequacy; current SKU allergens/traces; cookware capacity, storage/reheating; физический Android и production release signing. M4 gate [#48223953877](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953877) проверял offline поведение PR и пропустил live чтение страниц магазинов.

Следующий конкретный Gauntlet: закрывать только подтверждаемые source-backed M2/M3/M4 gaps без выдуманных коэффициентов и цен; при недостаточности доказательств оставлять UNKNOWN. Точные результаты: [Gauntlet 3c6f343](GAUNTLET_20261209_3C6F343.md).
