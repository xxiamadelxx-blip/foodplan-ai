# FoodPlan AI · функциональный аудит M1

Дата исходного аудита: 7 декабря 2026; фактическое состояние обновлено 8 декабря.
Аудит выполнен в существующей ветке `m4/integrated-retail-20261022`, draft PR #3.
Текущий source/test commit [a78af82](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a78af8263d4f84af298b0edd4f9bd0f01953eaad) ждёт exact Android CI; он добавляет подтверждение результата записи pantry. На предыдущем точном PR head [522e4aa](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/522e4aa92d89596d7a2a7f17bb4778de55f9a5f5) Android CI [#48035167358](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358): static/JVM/APK и exports PASS; UI 104/105, один timeout при наблюдении pantry в DataStore; M5 OS force-stop/cold relaunch 8/8 PASS на эмуляторе. M4 #48035167580 и M6 #48035167351 прошли; live price reads skipped by PR guard. Host checks for a78af82: Python 227/227, git diff check PASS.
Подтверждённого backend/API в репозитории нет: бизнес-логика и хранилище работают локально на Android.

## Последнее обновление аудита · 8 декабря · exact PR head 522e4aa

- Product code `8e7c553` adds limited price refinement and sourced cost display; test follow-up `d166ded` scrolls the selected meal card into view and uses the unmerged semantics tree for nested meal cost.
- Run [#48035167358](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358) passed static/JVM/APK and evidence exports. UI instrumentation ran **105 tests, 1 failed**. Production flow saved 356 ₽, built 7 days / 21 meals, replaced a meal, saved COST feedback, confirmed cooking, pinned, refreshed a day, increased one portion and verified shopping recalculation. It timed out waiting for the newly entered pantry amount in the same DataStore snapshot; allergy editing was not reached.
- The source/test fix [a78af82](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a78af8263d4f84af298b0edd4f9bd0f01953eaad) waits for pantry save completion and shows an error on failure. Its flow test asserts exact input, enabled save button and UI result, and includes pantry contents in timeout diagnostics. Python suite is **227/227 PASS**; exact Android verification is pending.
- M5 OS-level force-stop/cold relaunch — **8/8 PASS** on Android emulator. Screenshots [#16156834138](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358/artifacts/16156834138), M5 evidence [#16158070189](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358/artifacts/16158070189), debug APK [#16157220067](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358/artifacts/16157220067). This is emulator QA, not physical-phone testing.
- M4 [#48035167580](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167580) passed offline/safety; public page reads and price comparison were skipped by PR guard. M6 [#48035167351](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167351) passed update/profile restore with temporary test signing; no public-release signature.
- Pyaterochka basket total remains UNKNOWN. Profiles A–E, full affordability, nutritional adequacy, exact-SKU allergen/traces evidence, physical Android and permanent release signing remain open. M2 overall stays OPEN. Mass recipe expansion remains paused.
- Latest results: [Gauntlet 522e4aa](docs/qa/GAUNTLET_20261208_522E4AA.md). This Cloud workspace has no Gradle/Android SDK and only 2.7 MB free; Kotlin/APK/emulator verification runs in GitHub Actions.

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
| Цены и бюджет | **Частично интегрированы; точный бюджет сохранён, полная сумма UNKNOWN** | Production DataStore E2E сохранил 356 ₽; детерминированный refiner и расчёт упаковок прошли static/domain CI. Стоимость меню от использованных граммов отделена от стоимости покупок упаковками. Exact `522e4aa` дошёл до UI стоимости блюда; selector correction прошла. В выбранной Пятёрочке нет актуальной цены, полный итог и affordability не заявляются. |
| Домашние запасы | **Модель и DataStore частично интегрированы; save counterfactual ожидает exact rerun** | Количество и необязательный срок годности хранятся локально; просроченное не уменьшает доступный остаток; списание делается после подтверждения приготовления. Exact `522e4aa` дошёл до pantry editor, но не наблюдал сохранённый объём в snapshot за 30 секунд. `a78af82` ждёт DataStore result перед закрытием редактора и показывает ошибку; exact UI rerun pending. Остатки целых упаковок между неделями не переносятся. |
| Рецепты | **Частично реализованы** | Каталог содержит черновики с нормализованными ingredient IDs, количеством, шагами, временем и техникой. На exact SHA M2 documentary method 150/150, raw input K/P/F/C 150/150, cooked-component audit 9 records. Это не доказывает выход/пищевую ценность всего готового блюда и не закрывает SKU label/traces. Массовое наполнение приостановлено. |
| Персонализация | **Интегрирована частично; основной путь E2E PASS** | Строгие фильтры по диете/ограничениям/технике/времени предшествуют ranking. Предпочтения продуктов, кухонь, вкуса, методов, навыка, КБЖУ, повторы и избранное участвуют в выборе. Exact production flow прошёл UI и DataStore, но профили A–E и контрфактические проверки budget/store/equipment/allergy ещё не завершены. |
| Генератор недельного меню | **Интегрирован; базовая генерация и portion UI подтверждены E2E** | `SevenDayPlanner` детерминированно формирует 7 дней; E2E проверил 21 блюдо, порции, КБЖУ, рецепт, замену и увеличение порции. Карточка показывает объяснение через `RecipeFeedbackScoring.explain()`; `MealCostEstimator` добавляет стоимость реально используемых продуктов на блюдо, день и неделю только при доступных ценах упаковки. В `522e4aa` portion recalculation и meal-cost UI прошли. Это не подтверждает диетологическую пригодность: K/P/F/C предварительные, individual adequacy и полный бюджет не доказаны. Не моделируются сроки хранения скоропортящихся продуктов и безопасный повторный разогрев. |
| Список покупок | **Интегрирован; generation, replacement и portion recalc прошли E2E; pantry save pending** | ShoppingAggregation объединяет ingredients, масштабирует семью/порции и вычитает домашний запас. Точный budget 356 ₽, недельное меню, замена, day refresh и пересчёт покупок при изменении порции прошли production E2E. Запись нового запаса не была видна в DataStore snapshot; `a78af82` добавляет подтверждение сохранения. Полная стоимость упаковок Пятёрочки остаётся UNKNOWN. |
| Замена блюда и интерактивный план | **Интегрировано частично; replacement, cooking, pin, day refresh и portion E2E достигнуты** | Exact PR head `522e4aa` прошёл реальную замену, причину COST, cooking confirmation, pin, day refresh и portion recalculation. Один failure пришёл позже, при наблюдении pantry write; аллергия после этой проверки не достигнута. |
| Обратная связь и адаптация | **Частично интегрированы** | UI сохраняет причины замены `TASTE`, `COST`, `TIME`, `EFFORT`, `EQUIPMENT`, `AVAILABILITY`, явные рейтинги и факт `COOKED`. Domain scorer использует повторные сигналы по разным рецептам; одиночный пропуск сам по себе не считается нелюбовью. Явные настройки приоритетнее выведенных сигналов. Открыто: сквозная проверка постепенной адаптации и объяснение результата изменения через интерфейс. |
| Сохранение пользовательских данных | **DataStore: profile, taste, budget, week, cooking and portion E2E PASS; pantry save follow-up pending** | Production run сохранил 356 ₽, выбранную неделю, feedback, приготовление, pin, обновлённый день и portion change. M5 cold relaunch passed 8/8 на эмуляторе. В `522e4aa` pantry snapshot не обновился как ожидалось; allergy edit после него не достигнут. |
| Полный путь нового пользователя | **Сквозной E2E подтверждён частично; exact 522e4aa run 104/105** | Production Compose/DataStore flow прошёл setup, 25 taste votes, budget/store, 7-day plan, replacement, cooking, pin, day refresh и portion change с обновлёнными покупками. Единственная ошибка — timeout ожидания pantry snapshot. Test follow-up `a78af82` добавляет callback результата и диагностику; exact CI pending. Allergy step не достигнут. Store price remains UNKNOWN. |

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
UNKNOWN. `522e4aa` прошёл static/JVM/APK и 104/105 UI проверок. Production
Compose/DataStore E2E сохранил бюджет 356 ₽, построил недельное меню, заменил
блюдо, подтвердил готовку, обновил день и пересчитал покупки после изменения
порции. После этого timeout возник при ожидании нового запаса в DataStore;
allergy edit не был достигнут. Source/test follow-up `a78af82` добавил явный
результат сохранения и UI ошибку при неудаче; exact CI pending. Это не
доказательство текущей цены при оплате. Цена корзины неподдержанного магазина
остаётся UNKNOWN.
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
   и домашние запасы; production UI подтвердил бюджет, магазин, menu portion и
   пересчёт покупок после изменения порции. На `522e4aa` сохранение нового
   остатка не было видно в DataStore snapshot; исправленный callback ожидает
   CI. Не подтверждены цены корзины выбранного магазина, упаковочные остатки
   между неделями, полные unit conversions и вместимость посуды.
3. **M4 — planning engine:** детерминированные ограничения, ранжирование,
   оптимизация недельного меню и перерасчёт замены реализованы частично. M4
   offline/safety gate [#48030568028](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030568028)
   прошёл; PR guard пропустил публичное чтение цен. Полная affordability и
   индивидуальная достаточность не доказаны.
4. **M5 — меню и покупки:** production E2E подтвердил 7 дней / 21 блюдо,
   замену, обновление дня и пересчёт после изменения порции. M5 cold relaunch
   прошёл 8/8 на эмуляторе. Pantry save не был подтверждён; allergy после него
   не достигнута. Стоимость при отсутствующих предложениях остаётся UNKNOWN.
5. **M6 — интерактивность/обратная связь:** замена, pin, cooking confirmation,
   причины отказа и базовое масштабирование порций связаны с сохранённым планом.
   Повторная адаптация по сигналам и конфликт закреплённого блюда со строгим
   ограничением требуют сквозной проверки.
6. **M7 — интерфейс:** Compose onboarding, меню, покупки и настройки подключены
   к DataStore и доменным сервисам. Следующий проход должен подтвердить изменение
   покупок после portion, stock и store counterfactuals.
7. **M8 — приёмка:** exact `522e4aa` прошёл static/JVM/APK и 104/105 Android
   UI tests; M5 8/8, M4 и M6 gates прошли с обозначенными границами. Source/test
   follow-up `a78af82` добавляет подтверждение сохранения pantry; exact CI
   pending. Открыты profiles A–E, полная стоимость и adequacy, physical Android
   и постоянная release signing.

Exact reports: [Gauntlet `522e4aa`](GAUNTLET_20261208_522E4AA.md),
[Gauntlet `bdb3920`](GAUNTLET_20261208_BDB3920.md),
[Gauntlet `9db16c9`](GAUNTLET_20261208_9DB16C9.md). CI run #48035167358 прошёл
static/JVM/APK, но M4 public reads пропустил PR guard; M6 emulator update/profile
restore использовал временную подпись. Screenshots [#16156834138](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358/artifacts/16156834138),
M5 evidence [#16158070189](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358/artifacts/16158070189),
debug APK [#16157220067](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358/artifacts/16157220067).
