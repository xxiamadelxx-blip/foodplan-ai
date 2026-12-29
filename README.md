# FoodPlan AI


## Текущая навигация

[AGENTS](AGENTS.md) → [актуальный контекст](docs/context.md) → [этапы](docs/milestones.md) → [карта docs](docs/README.md).

## Historical delivery status · 2026-12-18 (не текущая приёмка)

FoodPlan AI development is active on PR #3, branch `m4/integrated-retail-20261022`, exact SHA [`0a2c07f`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/0a2c07f050b144a5b17239acbe15874b6207fb1d). Android CI and the 31-step emulator force-stop/cold-relaunch proof passed ([run](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50344362876)). The live Lenta parser returned 92 exact-price offers across 25 of the 31 weekly ingredient needs at the selected Saint Petersburg branch; six needs remain uncovered. Whole-week cost is UNKNOWN, so M4/MVP remain OPEN and no affordability claim is made. See [CONTEXT.md](CONTEXT.md), [MILESTONES.md](MILESTONES.md), and the [M4 live audit evidence](docs/qa/M4_LENTA_OFFICIAL_MCP_20261216.md).

## Постоянный контекст и очередь разработки

**[docs/context.md](docs/context.md) — актуальный checkpoint.** [Корневые CONTEXT](CONTEXT.md) и [MILESTONES](MILESTONES.md) сохраняют исходные решения и доказательства; читать только по необходимости.
[Пострелизные задачи](docs/POST_RELEASE_BACKLOG.md) и
[пользовательский сценарий](docs/USER_JOURNEY_CONTRACT.md)
содержат критерии приёмки. Правила разработки: [AGENTS.md](AGENTS.md).

Приоритет пользователя от 07.12.2026 — завершить бизнес-логику и сквозную
интеграцию по M1–M8; массовое наполнение рецептов приостановлено. Старые
milestone записи ниже — исторические результаты; актуальная карта:
[docs/milestones.md](docs/milestones.md), аудит:
[PRODUCT_FUNCTIONAL_AUDIT_20261213.md](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261213.md).

## Последняя проверка · 16 декабря 2026

### Новейший результат продолжения

Точный code/test SHA [`3f22c13017614200b20c1f4cc525ca6ab0090837`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/3f22c13017614200b20c1f4cc525ca6ab0090837),
ветка `m4/integrated-retail-20261022`, draft PR #3. Android CI
[#49724674741](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741)
прошёл static/JVM, debug APK, **157/157 UI instrumentation tests** и
**31/31 M5 ADB cold-restart checks** на эмуляторе. Реальные скриншоты из APK:
[artifact #16967370270](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741/artifacts/16967370270)
(SHA-256 `c8333f58480eb7cbb18a693a0384e37a9da82ab015d9c5b8845602fb5040647d`);
M5 evidence [#16967395591](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741/artifacts/16967395591)
(SHA-256 `67b952d94b8d7d18d00724fde1e1e94b4e7eb7e418176e5054918fe7404829b7`).
Это эмулятор, не физическое устройство.

Публичный поиск на том же SHA выполнил 37/37 запросов и нашёл 789 уникальных
ссылок на SKU. Из них нельзя получить подтверждённые адресные цены, упаковки
или составы; цены недели остаются UNKNOWN. Exact-SHA live Android Lenta audit
[#49727977533](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727977533)
прошёл на восьми ингредиентах: 27 кандидатов, 18 exact-price offers, включая
четыре весовых товара. Это не весь план из 31 потребности. Commit `2ebb20ab`
расширяет live test на все уникальные ингредиенты плана и пишет список без
предложений. M4 price gate, public search и M6 restore прошли на этом SHA.
Повторный Android CI на том же commit завершился: 157/157, M5 cold relaunch
31/31; первый прогон имел один UI timeout смены магазина, который не
воспроизвёлся при повторе. Полный live-аудит парсера для 31 уникальной
потребности завершён (31/31 запросов, 177 кандидатов), но проверка качества
данных выявила ложные совпадения: готовые блюда, корм для животных и смеси.
Исправление matcher на `ec2bcffc` прошло CI (157/157 UI/JVM, cold relaunch
31/31), но повторный live запрос `#50317905758` завершился fail-closed до
наблюдений: каталог не ответил на все запросы. Добавляю ограниченный retry
для временных транспортных ошибок и затем повторю весь live-аудит.
M4/MVP открыты. См. [текущий milestone](MILESTONES.md) и
[QA отчёт парсера](docs/qa/M4_LENTA_OFFICIAL_MCP_20261216.md).

## Историческая проверка · 16 декабря · SHA `a1adfec9`

На этом более раннем SHA Android CI [#49707897500](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500) прошёл 152/152 UI tests и 31/31 force-stop/cold-relaunch; weighted sale ещё не был подключён. Дальнейшие результаты находятся в актуальном checkpoint выше.

**Автономный парсер магазинов:** production Lenta adapter прошёл live Android audit [#49707913549](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707913549) на выбранном публичном магазине alias 704 в Санкт-Петербурге: 8 запросов из недельного плана, 27 кандидатов и 14 exact mass+price фасованных предложений. Matcher отсекает живые ложные совпадения для банановых десертов, пюре/овощных смесей с брокколи и брускетты со сладким перцем. Цена всей недели не подтверждена: фрукты и часть овощей продаются на вес и не входят в фасованные предложения.

Официальный Lenta `storefront_product_details` отдаёт `isWeight`, `weightGrams`, `pricePerKgRegular` и `saleLimit`. В деталях Gala на alias 704 наблюдались 700 г и 119,99 ₽/кг (83,99 ₽ за квант). Эта историческая проверка привела к квантовой модели, которая реализована в более новом checkpoint выше. Полная цена недели остаётся UNKNOWN; M4/MVP и публичный подписанный релиз открыты.

M2 documentary methods и raw K/P/F/C остаются 150/150 PASS; cooked-component audit содержит 9 независимых расчётов. Whole-dish yield/cooked nutrition, nutritional adequacy и точная маркировка конкретных SKU остаются OPEN. Полное состояние и следующий этап: [CONTEXT.md](CONTEXT.md), [MILESTONES.md](MILESTONES.md), [QA парсера Lenta](docs/qa/M4_LENTA_OFFICIAL_MCP_20261216.md).

## Previous development checkpoint · 9 December 2026 · verified app/test SHA a696c15

Branch `m4/integrated-retail-20261022`, draft PR #3. Exact app/test SHA
[`a696c156771a93fa51db81406034e9fa41833f12`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a696c156771a93fa51db81406034e9fa41833f12).
Android CI [#48250586278](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586278)
passed 512/512 JVM tests, debug APK, 121/121 Android UI tests and emulator OS
force-stop/cold relaunch 10/10. Screenshots [artifact #16259492064](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586278/artifacts/16259492064);
M5 evidence [#16258603901](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586278/artifacts/16258603901).

The shopping list now shows the retailer product title beside its quote, scoped
to the store that supplied the price. The offline M4 replay confirms 7 days,
21 meals, 31 needs, 28 package-quoted lines and a known subtotal of 7,745.56 ₽.
Banana, egg and oil conversions remain UNKNOWN; the modeled 8,080.25 ₽ range is
advisory, and full cost/budget fit is not verified. The source pages came from
live capture [#48237550091](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48237550091);
current PR gate [#48250586199](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586199)
skipped fresh public reads by guard. See [M4 replay report](docs/qa/M4_PUBLIC_WEEK_QUOTE_REPLAY_20261209_A696C156.md).

M2 remains open (150/150 documentary methods, 150/150 raw macro recalculations,
9 cooked-component records; whole-dish nutrition and exact SKU allergen labels
remain unverified). M6 generated unsigned QA artifact
[#16258437675](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586143/artifacts/16258437675);
it is not an installable distribution. No physical-phone test or production
signature is claimed. The next accepted commerce task is source-backed unit
conversion for the three unknown needs, with all unknowns preserved until then.
## Previous development checkpoint · 8 December 2026 · exact pushed head `a0f919f`

- Existing branch `m4/integrated-retail-20261022`, draft PR #3; exact head
  [`a0f919f`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a0f919f87f2c8766ba0fd1c2dc27c752285b5265).
- The app now learns readiness for new meals from the visual survey and
  confirmed cooking, as a soft rank score after safety and compatibility checks.
  Profile JSON v3 stores the preference and migrates older v1/v2 records to
  `BALANCED`.
- Android CI [#48062840119](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48062840119)
  passed static/JVM/APK and evidence exports. Emulator UI was **107/108**; the
  sole failure expected a changed grocery list after day regeneration, although
  the new meals can aggregate to the same ingredient quantities. M5
  force-stop/cold relaunch passed **8/8 on an emulator**.
- M6 [#48062840139](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48062840139)
  passed baseline installation → in-place app update → profile restore on the
  emulator using disposable CI signing. Permanent release signing remains open.
- M4 [#48062840037](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48062840037)
  exported the real planner's 7 days / 21 meals / 31 shopping ingredients;
  all prices and cooked-yield safety remain **UNKNOWN**. No full-week budget or
  nutrition adequacy is claimed.
- The follow-up worktree corrects the basket assertion to compare against
  `ShoppingAggregation.fromDays` and adds a real vegan + strict-exclusion
  production UI/DataStore flow. Exact Android verification is pending. Screenshots,
  debug APK and M5 proof are linked from
  [Gauntlet a0f919f](docs/qa/GAUNTLET_20261208_A0F919F.md).
- Profiles A–E are not all independently tested. Selected-store price coverage,
  whole-dish nutrition/yield, exact-SKU allergen evidence, cookware capacity,
  physical Android and production signing remain open. Recipe expansion stays
  paused.

## Previous development checkpoint · 8 December 2026 · source/test SHA 2718383

- Branch `m4/integrated-retail-20261022`, draft PR #3. Product source is
  [8e7c553](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/8e7c553c81f9f47ee820fb3a03bd727daa27c3a0);
  test follow-up [d166ded](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/d166dedf8f4fa8f73f5fc63fdddebb9cbfbd3357)
  fixed off-screen meal and merged-semantics checks. The latest source/test
  commit [2718383](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/271838321c32d5666698353528f4c3665ae0594f)
  also handles delete completion/errors and adds a UI regression for failed
  pantry writes. Exact Android CI is pending.
- The last UI-capable exact run [#48035167358](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358)
  on [522e4aa](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/522e4aa92d89596d7a2a7f17bb4778de55f9a5f5)
  passed static/JVM/APK and evidence exports. Emulator UI ran **105 tests, 1 failed**
  (104 passed); M5 OS force-stop/cold relaunch passed **8/8**. The flow passed
  portion recalculation and meal-cost UI checks, then timed out waiting for the
  pantry amount in DataStore. Details are in [Gauntlet 522e4aa](docs/qa/GAUNTLET_20261208_522E4AA.md).
- Newer PR head [e98839c](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/e98839cbffb9765aa2e6cc4c389964de4bcf4980)
  did not reach UI: debug and release compilation found the missing fourth
  callback at pantry deletion. M4 safety passed; M6 stopped at the same compile
  error. The failure and correction are in [Gauntlet e98839c](docs/qa/GAUNTLET_20261208_E98839C.md).
- The production Compose/DataStore flow saved 356 ₽, generated seven days / 21
  meals, replaced/cooked/pinned a meal, refreshed a day and changed portion size.
  The pantry counterfactual did not observe the saved amount; allergy editing
  was not reached. Current host checks: Python **227/227**, `git diff --check` PASS.
- M4 [#48040112816](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48040112816)
  passed offline/safety checks; PR protection skipped public retailer reads.
  M6 [#48040112823](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48040112823)
  could not reach update/restore because release compilation failed. No distributable signed APK was produced.
- Pyaterochka basket prices remain UNKNOWN. Complete affordability and nutrition
  adequacy, exact-SKU allergen evidence, profiles A–E, physical-device QA and
  permanent release signing remain open. Mass recipe expansion stays paused.
- Next: run exact CI for `2718383`, then continue allergy, store, price and
  stock counterfactuals. Current audit and evidence: [functional audit](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261207.md),
  [Gauntlet e98839c](docs/qa/GAUNTLET_20261208_E98839C.md),
  [Gauntlet 522e4aa](docs/qa/GAUNTLET_20261208_522E4AA.md),
  [Gauntlet bdb3920](docs/qa/GAUNTLET_20261208_BDB3920.md).

## Previous development checkpoint · 8 December 2026 · source/test SHA f5d5011

- Branch `m4/integrated-retail-20261022`, draft PR #3. Exact code commit
  [`f5d5011295c42a33de6afd54027afe0b76d09eec`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f5d5011295c42a33de6afd54027afe0b76d09eec).
- Fresh city/store-scoped manual prices and package sizes now reach both weekly
  budget refinement and single-meal replacement previews. The same whole-week
  optimizer recalculates each replacement; user estimates remain labeled,
  retailer observations take precedence, and unknown lines remain unknown.
- Price/package input fields now open only when a user selects a grocery line.
  Android tests also reset onboarding's test DataStore and scan distinct M5
  shopping rows across scroll positions.
- Local checks on this code SHA: Python **226/226**, M0 audit,
  no-runtime-AI audit and `git diff --check` PASS. This Cloud workspace has no
  Gradle or Android SDK; exact domain/JVM/APK and emulator checks are pending.
- Exact previous Android run [#47969152842](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47969152842)
  on `474a915`: static/JVM/APK passed; emulator UI had **2 onboarding failures
  out of 98 tests**. M5 confirmed force-stop, a new process and restored
  three-day cooking, but its grocery assertion counted only one visible row.
  New isolation, list-layout and scroll-scan fixes await exact CI. [M6 update
  run #47969153024](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47969153024)
  passed with a temporary signer; release APK remains unsigned. M4 offline run
  [#47969152942](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47969152942)
  passed, while live retailer reads were skipped by PR guard.
- The prior Android flow screenshots are in [Actions artifact #16127524497](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47969152842/artifacts/16127524497).
  They show the working week, replacement dialog and shopping view on an
  emulator; the current collapsed-price layout awaits a new screenshot.
- Full MVP acceptance, complete-week affordability, nutritional adequacy,
  physical-device testing and signed release APK remain open. See
  [Gauntlet f5d5011](docs/qa/GAUNTLET_20261208_F5D5011.md) and
  [functional audit](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261207.md).

## Previous development checkpoint · 8 December 2026 · source/test SHA ed89fc6

- Branch `m4/integrated-retail-20261022`, draft PR #3. Code commit
  [`ed89fc67f5ea52c1481edf42d270ecb2963dab4f`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/ed89fc67f5ea52c1481edf42d270ecb2963dab4f).
- Manual product prices now reach the active weekly shopping and limited-budget
  screens. Calculation requires the user's package weight, stores city/store
  scope and confirmation time, shows package count/cost/remainder, and excludes
  entries older than 30 days. Price-only legacy records are preserved but are
  not used to claim a purchasable quantity.
- Local: domain **459/459**, Python **226/226**, M0 audit, no-runtime-AI audit
  and `git diff --check` PASS. New Android build/UI tests await exact CI.
- Parent run [#47962105700](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105700)
  passed static/JVM/APK, while emulator UI was **92/95**. E2E DataStore setup
  hit a null applicationContext, and two stock persistence assertions exposed
  an expired-date carryover; fixes and regressions are in `ed89fc6`. M5
  force-stop/cold relaunch passed **8/8 on an emulator**; screenshot artifact
  [#16124337692](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105700/artifacts/16124337692).
- M6 installed-update/profile restore [#47962105686](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105686)
  passed with a temporary test signer. M4 offline gates [#47962105685](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105685)
  passed; public retailer reads were skipped by the PR guard. MVP acceptance,
  physical-device testing and signed release APK remain open. See
  [exact-SHA Gauntlet](docs/qa/GAUNTLET_20261208_ED89FC6.md) for test commands
  and open work.

## Previous historical checkpoint · 7 December 2026 · source/test SHA fc8c549

- Branch `m4/integrated-retail-20261022`, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`. Exact report: [Gauntlet `fc8c549`](docs/qa/GAUNTLET_20261207_FC8C549.md).
- Exact Android CI [#47915403447](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403447) passed JVM/APK/static gates, Android UI **88/88** (0 failed/skipped) on API 35 emulator, and M5 force-stop/cold relaunch **8/8** on emulator. M2 documentary/raw audits: 150/150 each; cooked-component audit: 9 records. M3 week export: 7 days / 21 meals / 31 ingredients, aggregation-only, prices UNKNOWN.
- Exact-SHA debug APK: [download from Actions artifact #16100834553](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403447/artifacts/16100834553), package `com.foodplan.ai`, versionCode 9. This is not a release APK.
- M4 offline workflow [#47915403555](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403555) passed negative tests; a fresh manual public read [#47919253312](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47919253312) observed 35/35 prices. Exact weekly units remain 28/31, known subtotal 7,807.96 ₽, total UNKNOWN ([report](docs/qa/M4_PUBLIC_WEEK_PRICE_CHECK_20261207_0A95A85.md)). M6 [#47915403504](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403504) verified an emulator update from `main` versionCode 8 to 9 and test-profile restore using an ephemeral signer.
- Full M2, M3 dietary adequacy and full-week affordability, current complete M4 prices, physical Android, and persistent M6 release signing remain open.

## Historical checkpoint · 7 декабря 2026 · source/test SHA f4a3042

- Ветка `m4/integrated-retail-20261022`, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`; exact source/test SHA [f4a304261c35894f60978781d9d7f576852dd046](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f4a304261c35894f60978781d9d7f576852dd046). [Exact-SHA Gauntlet](docs/qa/GAUNTLET_20261207_F4A3042.md).
- Android CI [#47893901761](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761) passed static/JVM/APK and emulator jobs: Android UI **88/88**, 0 failed/skipped; M5 force-stop/cold relaunch restored the profile, saved week and shopping list **8/8 on emulator** [artifact #16091704818](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16091704818). Physical Android remains unverified.
- M2 gates: documentary methods **150/150**, raw K/P/F/C **150/150** across 36 ingredient IDs / 37 sources, cooked components **8/8** [method](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16094071591), [raw](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16093053812), [cooked](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16093222103). Full M2 remains OPEN for whole-dish evidence, retention and exact-SKU composition/traces. [Baked-potato component source check](docs/qa/M2_BAKED_POTATO_COOKED_COMPONENT_SOURCE_CHECK_20261207.md).
- M3 export remains 7 days / 21 meals / 31 ingredients, `PASS_AGGREGATION_ONLY` [artifact #16094425746](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16094425746); personalized adequacy and full-week affordability remain unknown.
- M4 [#47893901752](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901752) passed offline PR checks; public reads were skipped by the PR guard [artifact #16091284398](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901752/artifacts/16091284398). Latest separate live capture remains 86aa8a4: 35/35 product pages, exact units 28/31 and 7,807.96 ₽ known subtotal; full-week total remains UNKNOWN.
- M6 [#47893901801](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901801) passed actual-main versionCode 8→9 update/profile restore on an emulator. Artifact [#16094545146](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901801/artifacts/16094545146) is unsigned and non-installable; persistent signing and public release remain blocked.
- Debug QA APK artifact [#16092368619](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16092368619) is for development only, not a release APK.

## Предыдущий checkpoint · source/test SHA c193907

- Exact Android CI [#47851878535](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535) passed JVM/domain, APK and Android UI 88/88; M5 force-stop/cold relaunch 8/8 on emulator. The M4 live read was still from 7c39d2f at that checkpoint. Details: [Gauntlet c193907](docs/qa/GAUNTLET_20261207_C193907.md). QA APK SHA-256 `c6916bfb62213fd745e5eed807f5ad8659a96662f6bb9450f66211b40bf504a5`.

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
- M6 packaging [#47693427240](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427240) прошёл, но артефакт [#16004814957](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427240/artifacts/16004814957) unsigned/non-installable. QA debug APK [#16006470704](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006470704), SHA-256 `ad046d3bca86811c67578716bd0d5f02751e517d80bdf5cd924e73302a1cd594`: скачать APK (исторический локальный путь `/workspace/foodplan-ai-debug-e092d8a.apk`; не ссылка на действующий APK).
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
