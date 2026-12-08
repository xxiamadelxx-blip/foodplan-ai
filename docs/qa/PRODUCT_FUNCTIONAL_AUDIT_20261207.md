# FoodPlan AI · функциональный аудит M1

Дата исходного аудита: 7 декабря 2026; фактическое состояние обновлено 8 декабря.
Аудит выполнен в существующей ветке `m4/integrated-retail-20261022`, draft PR #3.
Текущий committed source/test SHA: [`8e7c553c81f9f47ee820fb3a03bd727daa27c3a0`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/8e7c553c81f9f47ee820fb3a03bd727daa27c3a0). Parent Android CI [#48024504289](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48024504289) passed static/JVM/APK; emulator ran 105 tests with 5 failures and the M5 probe missed an off-screen label. Follow-up `8e7c553` has Python **227/227** and focused host **8/8**; exact Android #48029624198, M4 #48029624208 and M6 #48029624263 are in progress. M4 public reads were skipped on the parent; M6 uses temporary signing. Exact prior `4f0471e` passed 104 UI tests and M5 8/8 on API 35 emulator.
Подтверждённого backend/API в репозитории нет: бизнес-логика и хранилище работают локально на Android.

## Последнее обновление аудита · 8 декабря · SHA `8e7c553`

- Последние пакеты добавили week-scoped pin блюд и управление размером порции. Закреплённые рецепты переживают восстановление из DataStore, защищены от автоматической замены по бюджету и остаются на месте при обновлении одного дня. Если новое строгое ограничение делает закреплённый рецепт недопустимым, план пересобирает базовые совместимые блюда и показывает предупреждение.
- Без поля `pinned` старые сохранения читаются как незакреплённые. Compose экран рецепта даёт менять порцию шагом `0,25×` в диапазоне `0,75×–2,5×`; доменная операция обновляет КБЖУ, недельные покупки и каждый день одной партии приготовления, не перегенерируя остальные блюда.
- New `MealCostEstimator` prices ingredients actually used per recipe portion, day and week from eligible retailer offers or fresh user-entered package prices. These values are separate from whole-pack purchase outlay; incomplete totals remain UNKNOWN. The exact Android run [#48024504289](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48024504289) passed static/JVM/APK but its five UI failures included two incorrect exact-substring expectations on the new UI; those assertions are fixed in the working tree and awaiting exact rerun.
- M4 offline/safety gate [#48016556571](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48016556571) passed; live retailer reads are disabled for pull requests. M6 update/profile restore [#48016556602](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48016556602) passed with temporary test signing; its artifact is unsigned and non-distributable. Exact Android run [#48012656898](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48012656898) for `4f0471e` passed **104/104 UI tests**, M5 force-stop/cold relaunch **8/8** on API 35 emulator.
- `32d3e89` added the kitchen compatibility assertion, pantry stock counterfactual, and post-onboarding allergy edit. Static/JVM/APK passed; its emulator retry still failed the allergy-save E2E. In `9db16c9`, the production E2E did not reach allergy editing because budget save did not appear in DataStore; `8e7c553` scrolls the save button into view. Its exact emulator rerun is pending. Workspace disk is full, so Kotlin/APK verification uses GitHub Actions.
- Приёмка по-прежнему открыта: полный недельный budget с подтверждёнными ценами и упаковками; профили A–E на Android UI; полная пищевая достаточность; достоверность SKU аллергенов; физическое Android устройство; release signing. Не трактовать placeholder цены/каталог как подтверждённый ассортимент.

Exact Android CI [#47990770440](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47990770440) прошёл static/JVM/APK и Android UI **101/101** на API 35 emulator; M5 OS-level force-stop/cold relaunch **8/8 PASS**. E2E использовал production `FoodPlanApp`/DataStore и прошёл onboarding, 25 вкусовых оценок, бюджет `356 ₽`, меню, замену блюда и покупки. Скриншоты: [artifact #16136759019](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47990770440/artifacts/16136759019). M2 documentary methods 150/150, raw macro recalculation 150/150, cooked-component independent recalculation 9 records; full M2 remains open. Production export: 7 days / 21 meals / 31 ingredient aggregates, price status UNKNOWN. M4 public reads skipped by PR guard. M6 installed-update/profile restore used an ephemeral test signer. Physical Android remains untested.

## Как читать статусы

Базовый сквозной путь в таблице ниже подтверждён точным run `#47990770440`;
последние pin/portion additions await exact CI listed above. Следующие записи о `a9c9d68` и `e40e0fc` — история дефектов,
которые были исправлены до `62c7094`, а не текущие сбои.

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

| Модуль | Статус | Фактическое поведение и границы |
|---|---|---|
| Пищевой портрет пользователя | **Частично реализован, интегрирован в ранжирование; базовый пользовательский путь подтверждён** | `FoodPortrait` разделяет строгие ограничения, гибкие предпочтения, КБЖУ и режим питания. Форма содержит любимые/мягко нелюбимые/исключённые продукты, непереносимости, вкусы, кухни, методы, навык, режим выходных, повторы и готовку заранее. JSON v2 читает v1. Exact E2E `62c7094` сохраняет профиль, рисовую симпатию и нелюбовь к лососю; аллергические профили остаются fail-closed из-за отсутствия SKU label/traces. |
| Анкетирование и первичная настройка | **Подтверждено сквозным тестом на эмуляторе** | На exact CI `#47990770440` onboarding и 25 визуальных taste cards прошли в составе **101/101**. Отдельная Activity/DataStore изоляция исключает загрязнение профиля между тестами. Поля редактируются через Settings; все контрфактические профили A–E ещё не проведены. |
| Предпочтения и ограничения | **Интегрированы частично; taste ranking E2E PASS** | Строгие аллергены/непереносимости/исключения и оборудование фильтруются до гибкого ранжирования; мягкие оценки, продукты, кухни, методы, навык и повторы меняют рейтинг. Неизвестные ограничения блокируют план. E2E подтвердил визуальный taste survey и сохранение мягкого предпочтения; отдельные E2E профили аллергии и контрфактические удаления открыты. Доменный фильтр не подтверждает конкретную SKU маркировку. |
| Кухня и инвентарь | **Частично интегрированы** | Профиль содержит доступные приборы; рецепты декларируют обязательную технику, время и усилие; planner применяет фильтр до ранжирования. Старый production E2E сохраняет плиту, сковороду и кастрюлю. `32d3e89` сверяет каждое блюдо с сохранённой кухней, но точный Android UI run не прошёл из-за другого allergy-save шага; новая проверка ожидает CI. Не учитываются вместимость посуды, проверенная альтернативная техника, сроки хранения и безопасный разогрев. |
| Магазины и ассортимент | **Интегрированы частично** | Пользовательский магазин доходит в план/покупки; доступны Android-адаптеры Магнита и поиска названий ВкусВилла. Остальные сети не получают фиктивных предложений: E2E выбрал Пятёрочку, где цена осталась UNKNOWN. Нет полного унифицированного SKU-ассортимента и подтверждения наличия для выбранной корзины. |
| Цены и бюджет | **Частично интегрированы; экран и расчёты есть, production budget save требует повторного E2E** | `BudgetBasketOptimizer` считает целые подтверждённые упаковки или явные пользовательские pack size; источник `USER_ENTERED` отделён. Ручные цены ограничены городом/магазином и 30-дневным сроком, участвуют в корзине, refiner и preview замены. `MealCostEstimator` добавляет стоимость использованных количеств отдельно от целых упаковок; UI-подстрочные проверки исправлены после ошибки точного совпадения. На `9db16c9` реальный UI тест набрал `356`, но DataStore остался с пустым бюджетом; текущий тест прокручивает кнопку в видимую область, результат ожидает CI. В выбранной Пятёрочке стоимость **UNKNOWN**, доступность полной недели не доказана. |
| Домашние запасы | **Интегрированы; persistence проверен, новый UI counterfactual ожидает повтор** | DataStore хранит количество и необязательный срок годности; просроченное не уменьшает доступный запас; quantity-only update очищает старую дату. Запас вычитается из покупки, а списание происходит только после подтверждения приготовления. Предыдущий exact Android suite `#48012656898` прошёл **104/104**. Новая проверка из `9db16c9` до замены блюда не дошла: replacement dialog не появился после выбора карточки; `8e7c553` прокручивает карточку и ждёт фактического появления диалога, exact Android проверка выполняется. Перенос остатка целых покупных упаковок между неделями отсутствует. |
| Рецепты | **Частично реализованы** | Каталог содержит черновики с нормализованными ingredient IDs, количеством, шагами, временем и техникой. На exact SHA M2 documentary method 150/150, raw input K/P/F/C 150/150, cooked-component audit 9 records. Это не доказывает выход/пищевую ценность всего готового блюда и не закрывает SKU label/traces. Массовое наполнение приостановлено. |
| Персонализация | **Интегрирована частично; основной путь E2E PASS** | Строгие фильтры по диете/ограничениям/технике/времени предшествуют ranking. Предпочтения продуктов, кухонь, вкуса, методов, навыка, КБЖУ, повторы и избранное участвуют в выборе. Exact production flow прошёл UI и DataStore, но профили A–E и контрфактические проверки budget/store/equipment/allergy ещё не завершены. |
| Генератор недельного меню | **Интегрирован; базовая генерация подтверждена E2E, цены требуют нового UI pass** | `SevenDayPlanner` детерминированно формирует 7 дней; E2E проверил 21 блюдо, порции, КБЖУ, рецепт и замену. Карточка показывает объяснение через `RecipeFeedbackScoring.explain()`; `MealCostEstimator` добавляет стоимость реально используемых продуктов на блюдо, день и неделю только при доступных ценах упаковки. Новый exact suite провалил проверки из-за неправильной семантики substring assertions, исправленных в рабочем дереве. Эти показатели не подтверждают диетологическую пригодность. Данные K/P/F/C предварительные; индивидуальная adequacy и полный недельный бюджет не доказаны. Не моделируются сроки хранения скоропортящихся продуктов и безопасный повторный разогрев. |
| Список покупок | **Интегрирован; основной сценарий ранее E2E PASS, новая проверка бюджета/замены ожидает CI** | `ShoppingAggregation` объединяет ingredient IDs, масштабирует число человек и индивидуальную порцию, вычитает доступный stock. Замена блюда и `MealPortionPlanner` пересчитывают список; portion scaling также обновляет каждый день одной партии. Новый экран меню показывает стоимость использованных количеств, а Products оставляет сумму целых упаковок; неполные цены остаются UNKNOWN. Exact run `9db16c9` не достиг расширенного сценария из-за budget save failure. `8e7c553` добавил прокрутку действий; CI #48029624198 выполняется. Категории/штуки/упаковки и остатки упаковок между неделями унифицированы не полностью. |
| Замена блюда и интерактивный план | **Интегрировано частично; pin/day-refresh/portion ранее E2E PASS** | Production UI меняет одно блюдо без сброса остальных, пересчитывает недельный план и покупки. Previous exact run `#48012656898` прошёл 104/104, включая pin, обновление выбранного дня и масштабирование порции/партии. На `9db16c9` замена не была открыта в pantry UI test; current work adds scroll + wait before the replacement action. Allergy path is still unverified since the same exact end-to-end flow stopped at budget save. |
| Обратная связь и адаптация | **Частично интегрированы** | UI сохраняет причины замены `TASTE`, `COST`, `TIME`, `EFFORT`, `EQUIPMENT`, `AVAILABILITY`, явные рейтинги и факт `COOKED`. Domain scorer использует повторные сигналы по разным рецептам; одиночный пропуск сам по себе не считается нелюбовью. Явные настройки приоритетнее выведенных сигналов. Открыто: сквозная проверка постепенной адаптации и объяснение результата изменения через интерфейс. |
| Сохранение пользовательских данных | **DataStore persistence и force-stop ранее подтверждены; новая запись бюджета ожидает E2E повтор** | DataStore хранит профиль, вкусовые голоса, favorites, причины обратной связи, запасы, цены/фасовки, наблюдения и выбранную неделю; JSON v2 читается, JSON v1 мигрируется; optional `pinned` отсутствует в старых записях как `false`. Exact previous suite `#48012656898` прошёл 104/104; M5 cold relaunch прошёл 8/8 на эмуляторе. `9db16c9` budget UI E2E не увидел записанное значение; рабочий тест прокручивает кнопку перед нажатием. Allergy edit ещё не достигнут. |
| Полный путь нового пользователя | **Предыдущий базовый E2E подтверждён; точный новый сценарий завершился FAIL 5/105** | Previous Android UI run `#47990770440`, **101/101**: анкета → visual survey → бюджет `356 ₽` и магазин → 7-day menu → замена → покупки. Run `#48012656898` прошёл pin/regen одного дня/порцию/обновлённый список на production Compose/DataStore. Exact `9db16c9` прошёл static/JVM/APK, но Android suite `#48024504289` завершился с пятью UI failures: бюджет не сохранён в DataStore, два substring expectations были заданы как exact, price refiner превысил 90 секунд, replacement dialog не открылся, M5 не прокрутил batch label. Исправления в рабочем дереве ожидают exact Android rerun. Store prices remain UNKNOWN without applicable offers; this does not prove affordability or adequacy. |

## Наблюдаемый путь данных

`MainActivity` читает `ProfileStore.snapshot` из Android DataStore. Анкета
сохраняет `FoodProfile`; голоса вкусов сохраняются отдельно. `FoodPlanHomeScreen`
передаёт профиль и запасы, которые ещё не просрочены, в `RecipeConstructor.constructWeek` →
`SevenDayPlanner.plan` → строгие проверки и `RecipeRanker` → `MacroBalanceChooser`
→ `ShoppingAggregation.fromDays`. Магазинный сканер может сохранить
`RetailerOffer`; затем `BudgetWeekRefiner` пробует заменить блюда на основании
доступных цен, а `RetailerBasketPricing`/`BudgetBasketOptimizer` вычисляют
покупки по полным упаковкам. Явно введённая цена/фасовка из DataStore передаётся
в активный экран только для текущих города/магазина и срока до 30 дней.
`BudgetWeekRefiner` получает её как отдельный источник; актуальное retailer
observation имеет приоритет, а пользовательская оценка может заполнить только
непокрытую позицию. Пересчёт стоимости/меню и маркировки источников покрыт domain тестами;
`MealCostEstimator` рассчитывает использованные количества по цене за упаковку,
отдельно от суммы приобретаемых упаковок. Для неполных цен итоговая оценка остаётся
UNKNOWN. `9db16c9` статический/JVM/APK gate прошёл, но UI integration suite
завершился с 5/105 failures; follow-up фиксы ожидают exact Android rerun. Это не доказательство
текущей цены при оплате. Production Compose/DataStore E2E на `62c7094` прошёл UI и сохранение. Цена
корзины для неподдержанного магазина остаётся UNKNOWN.
Замена/партии идут через `RecipeBatchPlanner`, результат
сохраняется через `SavedWeekPlanner.capture` и DataStore.

Первый устранённый разрыв был в домашнем инвентаре: на `34c3934` активные
настройки получили редактор, а изменение запасов пересчитывает покупки без
сброса выбранной недели. В текущем M2 diff `FoodPortrait` доходит из анкеты
через DataStore до строгой фильтрации, ранжирования, расчёта КБЖУ и отображения.

## Очерёдность реализации по новому решению пользователя

Массовое наполнение базы приостановлено. M1 аудит выполнен; дальнейшая работа идёт по M2–M8, а не по исторической M0–M6 очереди.

1. **M2 — портрет:** модель, форма, JSON migration и ранжирование интегрированы; полный E2E pass. Контрфактические allergy/exclusion профили и exact-SKU доказательства открыты.
2. **M3 — кухня/магазин/склад/финансы:** пользовательские цены, фасовка и stock встроены; E2E сохраняет `356 ₽`. Остатки упаковок между неделями, полные unit conversions и выбранные магазинные цены открыты.
3. **M4 — planning engine:** deterministic eligibility, preferences, portions, batching, optimizer and one-meal recalculation реализованы частично. Не доказаны полная affordability и индивидуальная достаточность; PR run пропустил публичные price reads.
4. **M5 — меню и список:** 7 дней/21 блюдо, полная замена блюда и список подтверждены E2E; `UNKNOWN` для неподтверждённых цен. Открыты объяснение выбора, скоропортящиеся продукты и достаточность рациона.
5. **M6 — интерактивность/обратная связь:** замена и favorites работают. Следующий пакет — reason-specific feedback и повторное приготовление с устойчивыми сигналами; явные настройки имеют приоритет.
6. **M7 — интерфейс:** главная пользовательская цепочка проходит через production Compose/DataStore. Продолжить связывать store/stock/budget counterfactuals.
7. **M8 — приёмка:** previous exact CI `4f0471e` — static/JVM/APK PASS, Android UI **104/104**, M5 emulator restart **8/8**. Exact `9db16c9` static/JVM/APK PASS, UI **100/105** and M5 cold relaunch failed on an off-screen batch label; follow-up commit `8e7c553` has Python **227/227** and M5 host **8/8**, while Android workflow #48029624198 is in progress. Profiles A–E, full price/adequacy, physical Android and persistent release signing remain open.

Exact reports: [Gauntlet `9db16c9`](GAUNTLET_20261208_9DB16C9.md), [Gauntlet `62c7094`](GAUNTLET_20261208_62C7094.md), run [#47990770440](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47990770440). M4 public reads skipped by PR guard [#47990770434](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47990770434); M6 update/profile restore [#47990770409](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47990770409) used temporary test signing. Screenshot artifact [#16136759019](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47990770440/artifacts/16136759019); M5 evidence [#16137249846](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47990770440/artifacts/16137249846).
