# M2 YAR-6: одиннадцатая документальная партия · 5 декабря 2026

## Результат exact-SHA

Проверены четыре из 11 рецептов, ожидавших методической проверки после партии 10. У каждого принятого метода зафиксированы ссылка на публикацию, frozen fingerprint рецепта, SHA снимка метода и повторно рассчитанная арифметика входных ингредиентов. Проверка не утверждает измеренную пищевую ценность готового блюда.

| Рецепт FoodPlan | Опубликованный метод | Применимость и адаптация |
|---|---|---|
| `cur_cottage_banana_bowl` | Kath Younger, [Protein Oatmeal](https://www.katheats.com/protein-oatmeal-recipe) | Подтверждает приготовление овсянки с бананом и добавление творога после снятия с огня. FoodPlan исключает добавки, не входящие в его состав; данные USDA и производителя творога остаются отдельным источником нутриентов. |
| `cur_lemon_chicken_rice` | Aliyah’s Recipes and Tips, [Chicken and Carrot Rice](https://aliyahsrecipesandtips.com/chicken-rice-recipe/) | Поддерживает обжаривание курицы, приготовление риса в той же посуде и добавление моркови к концу. Лимон удалён: опубликованный метод не подтверждает его, а FoodPlan располагает пищевым значением для целого очищенного плода, не сока. Курица готовится минимум до 74 °C по [USDA FSIS](https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart). |
| `b4_pork_potato_roast_lemon` | Mia Kouppa, [Pork Roast with Greek Lemon Potatoes](https://miakouppa.com/pork-roast-with-greek-lemon-potatoes/) | Подтверждает запекание цельной корейки с чесноком и картофелем, проверку термометром, отдых мяса и доведение картофеля без крышки. FoodPlan использует порционную корейку, картофель с кожурой, чеснок и масло; исключает лук, лимонный сок и другие отсутствующие ингредиенты. Для цельного свиного куска указано 63 °C с отдыхом 3 минуты по USDA FSIS; время зависит от температуры, не от времени для более крупного ростбифа. |
| `cur_lemon_cod_millet_broccoli` | Judy Kim / Delish, [Ginger-Lemon Cod with Roasted Broccoli and Rice](https://www.delish.com/cooking/recipe-ideas/recipes/a45957/ginger-lemon-cod-with-roasted-broccoli-and-rice/), и Bob’s Red Mill, [Whole Grain Millet](https://www.bobsredmill.com/recipes/how-to-make/basic-cooking-instructions-for-whole-grain-millet) | Составной метод: отдельно документированы запечённая брокколи, треска на сковороде и приготовление пшена. Пшено заменяет рис; лимон, имбирь, чеснок, вино и специи исключены. Рыба готовится до 63 °C по USDA FSIS. Ни один издатель не представлен автором всей адаптации. |

## Пределы данных

- K/P/F/U пересчитаны по указанным в рецептах массам и зафиксированным значениям на 100 г в `OfflineRecipes.kt`. Сухое зерно, сырые продукты, съедобное яйцо и добавленное масло остаются на своих исходных основаниях.
- Результаты являются арифметикой указанных входных масс. Это не лабораторные значения готовой еды; удержание нутриентов, фактическое поглощение масла и масса готового блюда неизвестны.
- Методическая проверка не подтверждает этикетки торговых SKU, следовые аллергены или перекрёстный контакт. Физические пробы приготовления не заявляются.

## Точный прогон

- Код партии внесён в `M2PublishedMethodBulkEleventh20261205.kt`; frozen проверки находятся в одноимённом тесте. Первый Android прогон на SHA `f04b49f9f6a92f6edf48684c91d5f869203bec60` выявил три несоответствия устаревших тестовых ожиданий, не рецептурных данных. После исправления тестов точный Android CI для `9ac3be5d4dc9feb8a480f458db19ef1bfe2943c7` завершил static/unit и emulator-smoke задания успешно: [run #47585746257](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47585746257).
- Артефакт очереди M2 [#15960391379](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47585746257/artifacts/15960391379) независимо разобран: **143 DOCUMENTARY_REVIEWED / 7 PENDING_DOCUMENTARY_REVIEW** из 150 строк.
- Эмуляторный cold-relaunch прошёл 8/8 шагов; это не является испытанием физического Android.
- Отдельный M4 ценовой прогон [#47585746262](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47585746262) завершился PASS. M6 packaging run [#47585746230](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47585746230) остановился при получении зависимостей из Maven Central с HTTP 429; signed/installable APK не собран.

M2 остаётся OPEN. На момент этой партии оставались рецепты `b4_beef_broccoli_patties`, `b4_cod_broccoli_yogurt_bake`, `b5_beef_millet_tomato_bake`, `cur_beef_zucchini_rice`, `cur_pork_buckwheat`, `cur_pork_millet_carrot_ragout`, `cur_turkey_potato_cheese_bake`.
