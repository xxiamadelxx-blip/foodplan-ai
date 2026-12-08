# FoodPlan AI · функциональный аудит M1

Дата исходного аудита: 7 декабря 2026; фактическое состояние обновлено 8 декабря.
Аудит выполнен в существующей ветке `m4/integrated-retail-20261022`, draft PR #3.
Текущий source/test follow-up: [d166ded](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/d166dedf8f4fa8f73f5fc63fdddebb9cbfbd3357) (две адресные UI expectation правки, exact CI ожидается). Последний полностью проверенный PR head [bdb3920](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/bdb3920f50ead8c2d6c2c3b5896f5cd6885f5a75) Android CI [#48030567911](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030567911): static/JVM/APK и exports PASS; UI 103/105, две ошибки в portion dialog scroll и вложенной cost semantics; M5 OS force-stop/cold relaunch 8/8 PASS на эмуляторе. M4 #48030568028 и M6 #48030568161 прошли; live price reads skipped by PR guard. Host checks after follow-up: Python 227/227, git diff check PASS.
Подтверждённого backend/API в репозитории нет: бизнес-логика и хранилище работают локально на Android.

## Последнее обновление аудита · 8 декабря · exact PR head bdb3920

- Последний product source/test SHA — [8e7c553](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/8e7c553c81f9f47ee820fb3a03bd727daa27c3a0); test follow-up [d166ded](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/d166dedf8f4fa8f73f5fc63fdddebb9cbfbd3357) исправляет две эмуляторные Compose expectations. Exact CI для него ожидает повторного запуска.
- Run [#48030567911](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030567911): static/JVM/APK PASS; Android instrumentation 103/105, с двумя failures. Production flow до них сохранил точный бюджет 356 ₽, построил 7 дней / 21 приём пищи, заменил блюдо, сохранил COST reason, подтвердил готовку, закрепил блюдо и обновил день. Portion test failed before its serving-dialog click because test had not scrolled the second card into view. Follow-up scrolls the card and waits for the dialog node. Вложенная стоимость была скрыта только merged semantics selector; новый selector использует unmerged tree.
- M5 OS-level force-stop/cold relaunch — 8/8 PASS на Android emulator. Скриншоты [#16154653827](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030567911/artifacts/16154653827), M5 evidence [#16154439618](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030567911/artifacts/16154439618), debug APK [#16153452984](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030567911/artifacts/16153452984). Это emulator QA, не физический телефон.
- M4 [#48030568028](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030568028) passed offline/safety; public page reads skipped by PR guard. M6 [#48030568161](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030568161) passed update/profile restore with temporary test signing; no public-release signature.
- Exact flow дошёл до portion control, но остановился там; pantry and allergy steps after it are not yet verified. Pyaterochka basket total remains UNKNOWN. Profiles A–E, full basket affordability, nutrition adequacy, exact-SKU allergen/traces evidence, physical Android and permanent release signing remain open. M2 overall stays OPEN. Mass recipe expansion remains paused.
- Latest results and exact failures: [Gauntlet bdb3920](docs/qa/GAUNTLET_20261208_BDB3920.md). Latest local host check: Python 227/227, git diff check PASS. Cloud workspace has no Gradle/Android SDK and only 2.7 MB free; Kotlin/APK/emulator verification uses GitHub Actions.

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
| Кухня и инвентарь | **Частично интегрированы; кухня проверена в production E2E** | Анкета сохраняет доступные приборы; блюда из начального плана прошли проверку, что обязательная техника входит в сохранённый профиль. Не учитываются вместимость посуды, verified alternative methods, сроки хранения и безопасный разогрев. |
| Магазины и ассортимент | **Интегрированы частично** | Пользовательский магазин доходит в план/покупки; доступны Android-адаптеры Магнита и поиска названий ВкусВилла. Остальные сети не получают фиктивных предложений: E2E выбрал Пятёрочку, где цена осталась UNKNOWN. Нет полного унифицированного SKU-ассортимента и подтверждения наличия для выбранной корзины. |
| Цены и бюджет | **Частично интегрированы; точный бюджет сохранён, полная сумма UNKNOWN** | Production DataStore E2E сохранил 356 ₽; детерминированный refiner и расчёт упаковок прошли static/domain CI. Стоимость меню от использованных граммов отделена от стоимости покупок упаковками. UI проверка cost label завершилась из-за merged semantics selector; follow-up использует unmerged tree. В выбранной Пятёрочке нет актуальной цены, полный итог и affordability не заявляются. |
| Домашние запасы | **Модель и DataStore интегрированы; свежий pantry E2E не достигнут** | Количество и необязательный срок годности хранятся локально; просроченное не уменьшает доступный остаток; списание делается после подтверждения приготовления. В exact flow bdb3920 portion dialog check остановил сценарий до pantry шага; в последнем прогоне новый stock counterfactual ещё не подтверждён. Остатки целых упаковок между неделями не переносятся. |
| Рецепты | **Частично реализованы** | Каталог содержит черновики с нормализованными ingredient IDs, количеством, шагами, временем и техникой. На exact SHA M2 documentary method 150/150, raw input K/P/F/C 150/150, cooked-component audit 9 records. Это не доказывает выход/пищевую ценность всего готового блюда и не закрывает SKU label/traces. Массовое наполнение приостановлено. |
| Персонализация | **Интегрирована частично; основной путь E2E PASS** | Строгие фильтры по диете/ограничениям/технике/времени предшествуют ranking. Предпочтения продуктов, кухонь, вкуса, методов, навыка, КБЖУ, повторы и избранное участвуют в выборе. Exact production flow прошёл UI и DataStore, но профили A–E и контрфактические проверки budget/store/equipment/allergy ещё не завершены. |
| Генератор недельного меню | **Интегрирован; базовая генерация подтверждена E2E, цены требуют нового UI pass** | `SevenDayPlanner` детерминированно формирует 7 дней; E2E проверил 21 блюдо, порции, КБЖУ, рецепт и замену. Карточка показывает объяснение через `RecipeFeedbackScoring.explain()`; `MealCostEstimator` добавляет стоимость реально используемых продуктов на блюдо, день и неделю только при доступных ценах упаковки. Новый exact suite провалил проверки из-за неправильной семантики substring assertions, исправленных в рабочем дереве. Эти показатели не подтверждают диетологическую пригодность. Данные K/P/F/C предварительные; индивидуальная adequacy и полный недельный бюджет не доказаны. Не моделируются сроки хранения скоропортящихся продуктов и безопасный повторный разогрев. |
| Список покупок | **Интегрирован; основной UI путь проходит до portion control** | ShoppingAggregation объединяет ingredients, масштабирует семью/порции и вычитает домашний запас. Точный budget 356 ₽, недельное меню, замена блюда и day refresh прошли в production E2E; portion, pantry и allergy assertions не достигнуты после одной viewport failure. Полная стоимость упаковок Пятёрочки остаётся UNKNOWN. |
| Замена блюда и интерактивный план | **Интегрировано частично; replacement, cooking confirmation и day refresh E2E достигнуты** | Exact PR head bdb3920 дошёл через реальную замену, причину COST, cooking confirmation, pin и day refresh. Ошибка последовала при поиске serving button после клика по не прокрученной meal card; follow-up d166ded прокручивает карточку и ждёт dialog. Allergy edit и изменение порции ожидают exact повтор. |
| Обратная связь и адаптация | **Частично интегрированы** | UI сохраняет причины замены `TASTE`, `COST`, `TIME`, `EFFORT`, `EQUIPMENT`, `AVAILABILITY`, явные рейтинги и факт `COOKED`. Domain scorer использует повторные сигналы по разным рецептам; одиночный пропуск сам по себе не считается нелюбовью. Явные настройки приоритетнее выведенных сигналов. Открыто: сквозная проверка постепенной адаптации и объяснение результата изменения через интерфейс. |
| Сохранение пользовательских данных | **DataStore, budget, replacement и cooking сохранены; portion/pantry/allergy повтор открыт** | Production run сохранил 356 ₽, выбранную неделю, feedback, приготовление, pin и обновлённый день. M5 cold relaunch passed 8/8 на эмуляторе. Pantry и post-registration allergy edit находятся после portion step и в exact run не были достигнуты. |
| Полный путь нового пользователя | **Сквозной E2E подтверждён частично; exact bdb3920 run 103/105** | Production Compose/DataStore flow прошёл setup, 25 taste votes, budget/store, 7-day plan, replacement, cooking, pin and day refresh. Две ошибки: off-screen meal card не открыла portion dialog; nested meal cost label искали в merged semantics. M5 cold relaunch passed 8/8. d166ded корректирует ожидания; exact CI pending. Pantry and allergy steps не достигнуты. Store price remains UNKNOWN. |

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
завершился с 5/105 failures; последующий exact PR-head `bdb3920` прошёл
static/JVM/APK и 103/105 UI проверок. Целевые test-only изменения `d166ded`
ожидают точного CI повтора. Это не доказательство текущей цены при оплате.
Production Compose/DataStore E2E на `bdb3920` сохранил бюджет 356 ₽, построил
недельное меню, заменил блюдо, подтвердил готовку и обновил день; portion,
pantry и allergy edit не были достигнуты. Цена корзины для неподдержанного
магазина остаётся UNKNOWN.
Замена/партии идут через `RecipeBatchPlanner`, результат
сохраняется через `SavedWeekPlanner.capture` и DataStore.

Первый устранённый разрыв был в домашнем инвентаре: на `34c3934` активные
настройки получили редактор, а изменение запасов пересчитывает покупки без
сброса выбранной недели. В текущем M2 diff `FoodPortrait` доходит из анкеты
через DataStore до строгой фильтрации, ранжирования, расчёта КБЖУ и отображения.

## Очерёдность реализации по новому решению пользователя

Массовое наполнение базы приостановлено. M1 аудит выполнен; реализация идёт
по M2–M8 из `MILESTONES.md`.

1. **M2 — портрет:** структурированная модель, форма, JSON migration,
   предпочтения и ограничения участвуют в ранжировании. Полный E2E для
   allergy/exclusion профилей, exact-SKU evidence и приготовленного выхода
   остаётся открытым.
2. **M3 — кухня/магазин/склад/финансы:** DataStore хранит кухню, цены/фасовки
   и домашние запасы; меню и покупки учитывают порции и текущий остаток.
   Не подтверждены цены корзины выбранного магазина, упаковочные остатки между
   неделями, полные unit conversions и вместимость посуды.
3. **M4 — planning engine:** детерминированные ограничения, ранжирование,
   оптимизация недельного меню и перерасчёт замены реализованы частично. M4
   offline/safety gate [#48030568028](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030568028)
   прошёл; PR guard пропустил публичное чтение цен. Полная affordability и
   индивидуальная достаточность не доказаны.
4. **M5 — меню и покупки:** production E2E подтвердил 7 дней / 21 блюдо,
   замену и обновление дня. M5 cold relaunch прошёл 8/8 на эмуляторе.
   Проверки порции, pantry и allergy не были достигнуты в точном прогоне
   `bdb3920`; стоимость при отсутствующих предложениях остаётся UNKNOWN.
5. **M6 — интерактивность/обратная связь:** замена, pin, cooking confirmation,
   причины отказа и базовое масштабирование порций связаны с сохранённым планом.
   Повторная адаптация по сигналам и конфликт закреплённого блюда со строгим
   ограничением требуют сквозной проверки.
6. **M7 — интерфейс:** Compose onboarding, меню, покупки и настройки подключены
   к DataStore и доменным сервисам. Следующий проход должен подтвердить изменение
   покупок после portion, stock и store counterfactuals.
7. **M8 — приёмка:** PR head `bdb3920` прошёл static/JVM/APK и 103/105 Android
   UI tests; M5 8/8, M4 и M6 gates прошли с обозначенными границами. Две UI
   проверки исправлены в тестовом коммите `d166ded`; exact Android CI pending.
   Открыты профили A–E, полная стоимость и adequacy, physical Android и
   постоянная release signing.

Exact reports: [Gauntlet `bdb3920`](GAUNTLET_20261208_BDB3920.md),
[Gauntlet `9db16c9`](GAUNTLET_20261208_9DB16C9.md). Точный CI для
`d166ded` запускается после отправки коммита; M4 public reads были пропущены
PR guard, M6 emulator update/profile restore использовал временную тестовую
подпись. Screenshots [#16154653827](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030567911/artifacts/16154653827),
M5 evidence [#16154439618](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030567911/artifacts/16154439618),
debug APK [#16153452984](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030567911/artifacts/16153452984).
