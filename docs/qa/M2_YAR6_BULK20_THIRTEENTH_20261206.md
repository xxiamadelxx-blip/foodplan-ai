# M2 YAR-6: тринадцатая документальная партия · 6 декабря 2026

Эта партия разбирает четыре последних авторских ID из очереди 150 рецептов. Источники проверены по тексту самих публикаций, пригодность метода оценена отдельно для каждого блюда. После exact-SHA Android CI все четыре записи добавлены: documentary method queue составляет 150/150, 0 pending.

## Сравнение технологий

| Рецепт FoodPlan | Опубликованный метод | Решение и оговорки |
|---|---|---|
| `cur_beef_zucchini_rice` · «Стейк с кабачком и рисом» | Jess Larson, Plays Well with Butter, [Grilled Chimichurri Steak Bowls](https://playswellwithbutter.com/grilled-chimichurri-steak-bowl-recipe/) | Прямая опора на пашину, кабачок, помидоры, рис и гриль: стейк готовится на среднем прямом жаре примерно по 4 минуты с каждой стороны, овощи — по 2–3 минуты, мясо отдыхает и режется поперёк волокон. FoodPlan исключает кукурузу, лимонный рис и чимичурри, использует обычный рис и отмеренное подсолнечное масло. Для цельного стейка добавлен минимум 63 °C и отдых 3 минуты по [USDA FSIS](https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart); приготовление ниже этой температуры из блога не переносится. Требуется электрогриль. |
| `cur_pork_buckwheat` · «Тушёная свинина с грибами и гречкой» | Tina Vesić, [Hearty Pork Stew](https://www.tinavesic.com/2018/03/hearty-pork-stew.html), плюс Olga Nagorna, [How to Cook Buckwheat](https://www.olgainthekitchen.com/how-to-cook-buckwheat/) | Составной метод. Tina использует корейку, обсушивает и подрумянивает кусочки партиями по 3–5 минут, затем последовательно готовит лук, морковь и шампиньоны и тушит свинину с томатами около 1½ часа до мягкости. Olga готовит гречку под крышкой на 1½ части воды к 1 части обжаренной крупы 13–15 минут, выдерживает закрытой ещё 10 минут и описывает её как гарнир к свинине. FoodPlan заменяет бульон водой и исключает чеснок/специи. Проверяется 71 °C в центре крупнейшего куска по USDA FSIS. |
| `b5_beef_millet_tomato_bake` · «Говядина в томатах с яйцом и пшеном» | Camila Benitez, [Bife Koygua](https://camilamade.com/steak-stew-bife-koygua/), плюс Martha Stewart, [How to Cook Millet](https://www.marthastewart.com/1527703/how-cook-millet) | Составной метод. Camila готовит тонкие куски стейка с луком и томатами в глубокой сковороде, добавляет горячую воду и тушит до мягкости; яйца доводятся под крышкой. Автор прямо разрешает исключить картофель и перец и дольше готовить желток до плотного состояния. FoodPlan использует свою пашину, убирает чеснок и бульон, а рис заменяет отдельно приготовленным пшеном по Martha (1 часть крупы к 2 частям воды, около 25 минут и закрытый отдых 10 минут). Яйцо и блюдо доводятся до 71 °C по USDA FSIS. |
| `cur_turkey_potato_cheese_bake` · «Индейка с сыром, картофелем и шампиньонами» | The Associated Press, [Broiled Turkey Cutlets with Potatoes and Mushrooms](https://www.post-gazette.com/life/food/2005/02/13/broiled-turkey-cutlets-are-low-fat-nutritious/stories/200502130214/), плюс [USDA FSIS Safe Temperature Chart](https://www.fsis.usda.gov/food-safety/safe-food-handling-and-preparation/food-safety-basics/safe-temperature-chart) | AP перепечатывает рецепт из номера Everyday Food: картофель и белые шампиньоны раскладывают одним слоем и запекают под верхним грилем 20–25 минут, переворачивая каждые 5–6 минут; сырые индюшиные котлеты посыпают пармезаном и готовят под грилем 6–8 минут до непрозрачности. FoodPlan следует этому домашнему методу, заменяет пармезан на Гауду и бекон на отмеренное подсолнечное масло, масштабирует массу на одну порцию. Кандидат Just Short of Crazy отклонён: страница не устанавливала, была ли индейка сырой или уже приготовленной. Время не является доказательством безопасности: термометр должен показать минимум 74 °C в самой толстой части индейки. |

## Предварительная арифметика сырого входа

Таблица — независимый пересчёт сумм сырьевых масс по закреплённым значениям на 100 г в `OfflineRecipes`. Это не лабораторный результат готового блюда: удержание нутриентов, поглощение масла и масса готового выхода неизвестны.

| Рецепт | ккал | Белок, г | Жир, г | Углеводы, г |
|---|---:|---:|---:|---:|
| Стейк с кабачком и рисом | 737,29925 | 51,0240225 | 23,78105 | 80,2431775 |
| Свинина с грибами и гречкой | 829,06 | 51,496 | 34,801 | 84,4 |
| Говядина с яйцом и пшеном | 805,92 | 62,317 | 30,0475 | 70,2615 |
| Индейка с сыром, картофелем и шампиньонами | 417,35 | 51,5735 | 12,3135 | 26,2265 |

Порядок ингредиентов, шагов, времени и оборудования закреплён в рецептурных fingerprints в `M2PublishedMethodBulkThirteenth20261206.kt`. Снимки фактических технологических сведений каждого источника имеют отдельные SHA-256. Хэши защищают точность нашего резюме и рецептной записи; сами по себе они не аутентифицируют HTML издателя.

## Статус Gauntlet

- Exact source/test SHA `b48ae613f2f625702a52fa61aecabef58c86a946`: [Android CI #47594024587](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024587), оба job PASS. JVM/static checks, debug APK, M2/M3 evidence exports и Android emulator smoke прошли.
- [150-row documentary queue artifact #15964531276](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024587/artifacts/15964531276) независимо скачан и разобран: **150 строк, 150 DOCUMENTARY_REVIEWED, 0 pending**. M2 documentary-method subgate завершён.
- [M5 artifact #15964861072](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024587/artifacts/15964861072) подтверждает 8/8 ADB cold force-stop/relaunch шагов на EMULATOR; `physical_android_verified=false`. Android instrumentation — 78/78, 0 failed / 0 skipped.
- Первый тестовый прогон на SHA `5ade32e39ab792d97fdf8b3692a78083fb08a699` выявил 25 сбоев тестов из-за некорректных hashes раскрытого runtime URL в двух записях. В `b48ae61` поправлены лишь method snapshot hashes и frozen assertions; источники и тестовые барьеры не ослаблялись. Первая попытка Android CI на точном `b48ae61` завершилась до тестов из-за Maven Central HTTP 429; повтор той же workflow на том же SHA [#47594024587](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024587) прошёл.
- Физическая готовка не заявляется. Публичные источники не подтверждают этикетку SKU, перекрёстный контакт аллергенов или фактическую массу готовой порции. Поэтому полный M2 и пищевую достаточность M3 не закрываем.

## Addendum · отклонённый кандидат на коэффициент выхода · 6 декабря 2026

Первичная строка USDA ARS с yield 81% относится к пашине `separable lean and fat`, а FoodPlan закрепил USDA FDC ID 168609 / NDB 13068 — `separable lean only`. Сходство отруба и категории `Broiled or Grilled` не устраняет различие состояния продукта. В FDC найден точный приготовленный counterpart 168611 / NDB 13069 (`separable lean only`, `cooked, broiled`), но его значения на 100 г не дают выход массы или retention общего количества нутриентов. Кандидат USDA **отклонён**; 81% и расчёт 153,9 г не добавлялись к компоненту или блюду. Подробная сверка и ссылки: [отчёт проверки источника](M2_COOKING_YIELD_SOURCE_CHECK_20261206.md).

Для `cur_beef_zucchini_rice` готовый выход остаётся UNKNOWN. Сырьевой расчёт КБЖУ не менялся; физически измеренный `cookedYieldGrams` отсутствует. Также в аудите устранён ложный проход полного выхода по одному URL/описанию: теперь нужны числовые факторы для всех ингредиентов, явное покрытие входов и точно совпадающая сумма. Источники всё равно требуют независимой проверки применимости.

## Follow-up Gauntlet · numeric factor gate · exact SHA `c1211c8`

В `c1211c822da9d9688074fe28db9bd2a45aa10a4c` Kotlin-аудит дополнен структурированными числовыми факторами выхода и сохранности, а prose-only/URL-only подтверждение перестало проходить. Сверка в [M2_COOKING_YIELD_SOURCE_CHECK_20261206.md](M2_COOKING_YIELD_SOURCE_CHECK_20261206.md) отклонила USDA flank yield 81% для данного lean-only ингредиента; точная FDC cooked запись 168611 не является доказательством выхода массы или retention.

[Android CI #47609117254](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47609117254) прошёл JVM/static, debug APK и exports; Android instrumentation **80/80**, ADB emulator force-stop/cold relaunch **8/8**. Очередь [artifact #15970652087](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47609117254/artifacts/15970652087) остаётся 150/150 документарно проверенных методов; она не означает 150 оценённых выходов. M2 overall остаётся OPEN, физическая готовка всех блюд не требуется.
