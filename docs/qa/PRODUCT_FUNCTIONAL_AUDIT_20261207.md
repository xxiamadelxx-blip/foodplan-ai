# FoodPlan AI · функциональный аудит M1

Исходный аудит: 7 декабря 2026. Текущее исполнение сверено 8 декабря по
checkout `xxiamadelxx-blip/foodplan-ai`, ветка `m4/integrated-retail-20261022`,
draft PR #3. Точный pushed SHA `8fed8ea9f8b07be892aa6f8cf21a9a8bb1a97274`.
Новый проект и параллельная реализация не создавались.

Точный Android CI [#48144250001](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144250001)
на `8fed8ea` прошёл static/JVM/debug APK/evidence; Android instrumentation —
**115/116**. Единственный сбой — E2E смены сети: экран показал только Пятёрочку,
но независимый DataStore snapshot сохранил прежний набор магазинов. M5
force-stop/cold relaunch прошёл **9/9 на эмуляторе**. Нынешний незакоммиченный
fix сохраняет бюджет и магазин с явным результатом DataStore; exact Android CI
ещё не запускался.

M6 [#48144249912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144249912)
прошёл на эмуляторе: установлена версия из `main`, candidate установлен поверх
неё, профиль восстановлен. Подпись одноразовая CI, production signing нет.
M4 [#48144249930](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144249930)
экспортировал production planner week: 7 дней / 21 блюдо / 31 товар; цены и
cooked-yield safety **UNKNOWN**. Public SKU reads пропущены PR guard; это не
подтверждает полную сумму бюджета или пищевую достаточность.

На `8fed8ea` доступны настройка готовности пробовать новые блюда и E2E строгой
веганской диеты с исключённым ингредиентом: визуальные `NEVER_TRIED` теги и
подтверждённое приготовление дают мягкий score после строгих ограничений.
Профиль JSON v3 мигрирует v1/v2 в `BALANCED`. Предыдущий полный production flow
на f9c2f19 остаётся контрольной точкой, но не заменяет повторную проверку
текущего source SHA. Подтверждённого backend/API в репозитории нет: приложение
работает offline-first на Android DataStore и детерминированной Kotlin/domain
логике.
## Как читать статусы

Результаты ниже содержат и текущие ограничения, и более ранние контрольные точки. Для последнего состояния приоритетны блок «Последнее обновление» и строки, помеченные точными SHA/run. Более старые runs и исправленные дефекты являются историей, если явно не указаны как открытые.

Точный run `a9c9d68` [#47962105700](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105700)
прошёл static/JVM/APK, Android UI suite завершился **92/95**. Один E2E упал до
экрана: `InstrumentationRegistry.context` не имел `applicationContext` для
DataStore. Два persistence теста нашли перенос истёкшей даты через legacy
`savePantryGrams`; исправления и Android regression tests добавлены в
`ed89fc6`. Независимая Android emulator проверка force-stop/cold relaunch
прошла **8/8**; скриншоты выгружены artifact [#16124337692](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105700/artifacts/16124337692).
M6 update/profile restore [#47962105686](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105686)
прошёл с временной тестовой подписью. M4 offline gate
[#47962105685](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105685)
прошёл, но публичные чтения цен пропущены PR-защитой. На родительском SHA
`e40e0fc` Android CI [#47966607924](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47966607924)
и M6 [#47966608019](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47966608019)
обнаружили compile error: активный grocery composable использовал ручные цены
без передачи параметров. `5382b81` исправляет wiring и добавляет тест Compose
пути цены до меню; exact Android build/runtime ожидает CI. Локально на
`5382b81`: domain **463/463**, Python **226/226**, M0 audit, no-runtime-AI audit
и `git diff --check` PASS. Cloud workspace без Android SDK.

- **Отсутствует** — нет нужной модели или поведения.
- **Заглушка** — есть экран/интерфейс, но он не меняет конечный результат.
- **Частично реализован** — работает только часть условий или есть важные
  ограничения источников/данных.
- **Реализован** — модуль выполняет свою полную внутреннюю задачу.
- **Интегрирован** — данные реально проходят в следующий модуль и меняют
  пользовательский результат.
- **Подтверждён сквозным тестом** — путь проверен через интерфейс приложения,
  доменную логику и сохранение результата на Android runtime. Это не означает
  проверки физического телефона, полного ассортимента или пищевой безопасности.

## Модули и фактическое состояние

| Модуль | Статус на exact source `8fed8ea` | Фактическое поведение и границы |
|---|---|---|
| Пищевой портрет пользователя | **Частично реализован и интегрирован** | FoodPortrait отделяет строгие ограничения и гибкие сигналы; JSON v3 добавил readiness-to-try и сохраняет его из визуального опроса; v1/v2 мигрируют в `BALANCED`. Редактирование и 25 taste votes прошли через production DataStore до последующей ошибки теста регенерации. Все профили A–E и все поля не проверены. |
| Анкетирование и первичная настройка | **Интегрировано; сквозной сценарий 115/116** | Текущий `8fed8ea` прошёл onboarding, 25 визуальных ответов, профиль, бюджет и недельный план; длинный E2E дошёл до смены магазина и выявил рассинхронизацию видимого состояния и DataStore. Предыдущий полный E2E на f9c2f19 прошёл 106/106, но это предшествующий source. M5 cold restart 9/9 на эмуляторе; физический Android не проверялся. |
| Предпочтения и ограничения | **Интегрированы частично; strict diet/exclusion E2E пройден до последующей ошибки магазина** | Survey novelty и cooking history — soft scores; hard allergy/diet/exclusion/equipment/time gates предшествуют ранжированию. Текущий E2E сохранил vegan diet + mushroom exclusion и проверил неделю/покупки; milk-allergy fail-closed подтверждён предыдущим production flow. UNKNOWN SKU при аллергии не объявляется безопасным. |
| Кухня и инвентарь | **Частично интегрированы** | Выбранная техника сохраняется, production E2E проверяет требуемое оборудование у выданных блюд. Нет проверки вместимости посуды, всех альтернативных способов приготовления, холодильного объёма и безопасного повторного разогрева. |
| Магазины и ассортимент | **Частично интегрированы** | Магазин сохраняется как вход планировщика; реальные адаптеры есть для ограниченных источников Магнита и ВкусВилла. UI flow выбрал Пятёрочку, но не получил для неё цену. Нет полного нормализованного ассортимента и подтверждения наличия корзины в выбранной сети. |
| Цены и бюджет | **Частично интегрированы; сумма выбранной недели UNKNOWN** | Точная сумма 356 ₽ сохранена; planner/refiner пересчитывают меню по пригодным ценам. Цена использованного ингредиента отделена от покупки целой упаковки; устаревшие или неполные котировки не подтверждают бюджет. Public Magnit check получил 34/35 цен и subtotal 7 450,98 ₽, но полный total UNKNOWN. |
| Домашние запасы | **Интегрированы; current-SHA flow подтвердил pantry до ошибки смены магазина** | UI сохраняет количество и дату срока, DataStore использует snapshot, запас уменьшает покупку; генерация не списывает продукт, подтверждённое приготовление — списывает. Это проходило в E2E на f9c2f19 и повторилось до шага смены магазина на `8fed8ea`. Остатки целых упаковок между неделями не моделируются полноценно. |
| Рецепты | **Частично реализованы; M2 overall OPEN** | Детерминированный каталог использует структурированные ingredient IDs, порции, шаги, время, оборудование и пищевые метки. CI экспортирует 150 authored recipes для documentary/nutrition review. Это не доказывает полный выход блюда, complete nutrition/retention или exact-SKU allergen label/traces. Массовое заполнение приостановлено. |
| Движок персонализации | **Частично интегрирован; основной путь проверен UI** | RecipeConstructor соединяет строгую фильтрацию, RecipeRanker, планировщик недели, pantry, бюджетную оптимизацию и список покупок. Есть domain контрфакты аллергии, техники, времени, предпочтений и цены; полный набор профилей A–E через production UI не пройден. |
| Генератор недельного меню | **Интегрирован; export 7/21 и ограниченная диета подтверждены** | M4 production export на `8fed8ea` содержит 7 дней / 21 блюдо / 31 агрегированный продукт. E2E сохранил строгую vegan/exclusion настройку и проверил итог недели/корзины до шага смены магазина. Предыдущий full E2E проверил замены, day refresh и portions. Достаточность и affordability не подтверждены; хранение/разогрев неполны. |
| Список покупок | **Интегрирован; цена полной корзины UNKNOWN** | ShoppingAggregation сводит неделю, порции и pantry в покупаемые граммы/упаковки; текущее E2E требует точного соответствия агрегации после регенерации. В выбранной Пятёрочке цены не подтверждены; полная стоимость остаётся UNKNOWN. |
| Замена и изменение плана | **Интегрированы и подтверждены production E2E** | E2E заменил отдельный слот, сохранил reason COST, приготовление, pin, обновил один день и увеличил порцию; незатронутые слоты сохранились, покупки пересчитаны. Бюджет/магазин/equipment counterfactuals ещё требуют отдельных UI профилей. |
| Обратная связь и адаптация | **Частично интегрированы** | Сохраняются оценки, причины TASTE/COST/TIME/EFFORT/EQUIPMENT/AVAILABILITY и факт COOKED; domain scorer учитывает повторные сигналы, одиночный пропуск не означает dislike. Долговременная адаптация по серии реальных приготовлений отдельно не прошла E2E. |
| Сохранение пользовательских данных | **DataStore и emulator restore подтверждены; save callback магазина исправляется** | Профиль/novelty, вкусы, бюджет, неделя, pantry и feedback локальны. M5 OS force-stop/cold relaunch — 9/9; M6 update test [#48144249912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144249912) подтвердил restore после in-place update. Изменение магазина показало асинхронный save без UI-подтверждения; новый callback ждёт точной проверки. Физическое устройство не проверялось. |
| Backend/API | **Отсутствует по архитектуре offline-first** | Бизнес-логика не зависит от сервера или LLM. Розничные источники подключаются как обычные read-only adapters; недоступный источник даёт UNKNOWN, не синтезированную цену. |

## Наблюдаемый путь данных

UI FoodPlanApp → FoodPlanHomeScreen читает локальный ProfileStore.snapshot
из Android DataStore. Он включает FoodProfile/FoodPortrait, taste votes,
бюджет, выбранную сеть, equipment, pantry и сохранённые решения по неделе.
Планировщик передаёт профиль в RecipeConstructor.constructWeek →
SevenDayPlanner.plan → строгие diet/allergen/exclusion/equipment/time checks
→ RecipeRanker и MacroBalanceChooser → ShoppingAggregation.fromDays.
BudgetWeekRefiner, RetailerBasketPricing и BudgetBasketOptimizer могут
пересчитать слоты и число покупаемых упаковок только при сопоставимой цене,
городе/сети и единицах; пользовательские цены явно маркируются, а неизвестные
позиции оставляют полную сумму UNKNOWN. MealCostEstimator считает
использованную долю упаковки отдельно от суммы покупки упаковок.

При изменении меню SavedWeekPlanner сохраняет слоты, RecipeBatchPlanner
пересоздаёт только выбранный день/слот, а покупки агрегируются заново. Запись
home stock сохраняется отдельно и меняет количество к покупке, но не заменяет
пользовательские предпочтения и не списывается при генерации. Cooking
confirmation пишет feedback и списывает использованное количество.
Android E2E #48046423489 прошёл этот путь до allergy edit; аллергия была
сохранена и старый unconstrained план скрыт, пока точные SKU labels не
подтверждены. Текущая Пятёрочка корзина без цен остаётся UNKNOWN.

## Очерёдность и открытые критерии

Порядок M1–M8 и следующее действие хранятся только в [MILESTONES.md](../../MILESTONES.md).
Текущая exact evidence: Android [run #48144250001](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144250001), M4 [#48144249930](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144249930), M6 [#48144249912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144249912); previous [Gauntlet a0f919f](GAUNTLET_20261208_A0F919F.md),
[Gauntlet f9c2f19](GAUNTLET_20261208_F9C2F19.md) как предыдущая полная UI
контрольная точка и [M4 public price report](M4_PUBLIC_WEEK_PRICE_CHECK_20261208.md).

- M1 audit выполнен на фактическом Android UI path и существующих domain services.
- M2 portrait/constraints интегрированы; novelty через visual survey участвует
  в ранжировании. Строгая vegan/exclusion проверка прошла в части production UI,
  DataStore, недели и покупок на `8fed8ea`; последующий шаг смены магазина выявил
  сохранение-state race. Recipe evidence, cooked yield/nutrition и exact-SKU
  labels остаются OPEN.
- M3 kitchen/store/budget/pantry интегрированы частично. Pantry E2E был в
  предыдущем полном source run, но выбранная сеть не даёт подтверждённую цену;
  упаковки и вместимость посуды остаются неполными.
- M4 deterministic week export подтверждён 7/21/31; цены и cooked-yield safety
  UNKNOWN. Не утверждать полную стоимость или достаточность.
- M5 на `8fed8ea`: emulator UI **115/116**, M5 cold restart **9/9**. Единственный
  отказ — подтверждение выбора магазина: UI перешёл на новые значения раньше,
  чем тест увидел их в DataStore. Текущий fix ожидает exact CI.
- M6 interactive actions соединены. Installed update/profile restore
  подтверждён exact run #48144249912 на эмуляторе с одноразовой подписью.
- M7 Compose, DataStore, domain planner, profile, taste, menu and shopping
  connected. Нынешний длинный E2E дошёл до выбора магазина после ограниченного
  меню; save completion теперь возвращается в UI, exact повтор ожидается.
- M8 remains OPEN до exact follow-up, всех профилей A–E, бюджет/shop/equipment
  контрфактов, подтверждённых источников, physical Android и production signing.
