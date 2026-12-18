# Архитектура

Android Kotlin + Jetpack Compose, offline-first и проверяемые расчёты. Нет обязательного сервера или AI API.

## Слои
1. UI (Compose): анкета, 25 карточек вкуса, меню, рецепты, корзина.
2. Профиль (DataStore Preferences для локального пользователя; `food_portrait_v1` хранит отдельные строгие ограничения, гибкие предпочтения и цели КБЖУ; далее Room для структурированных рецептов/планов/остатков/истории).
3. Domain: валидатор профиля, фильтр ингредиентов/аллергенов, калькулятор питательности, подборщик меню, расчёт корзины.
4. Data: проверенный локальный каталог, кэш источников пищевой ценности, отдельные адаптеры цен российских сетей.
5. Integrations: только opt-in; ненадёжный или отозванный источник цен не блокирует локальный каталог.

## Текущая исполняемая интеграция

`MainActivity/FoodPlanApp` читает профиль, вкусовые оценки, домашние запасы,
ценовые наблюдения и сохранённый выбор из Android DataStore. Основной маршрут
идёт через `FoodPlanHomeScreen` → `RecipeConstructor.constructWeek` →
`SevenDayPlanner`/`RecipeRanker`/`MacroBalanceChooser` →
`ShoppingAggregation`. Выбранные блюда и партия готовки проходят через
`RecipeBatchPlanner` и сохраняются через `SavedWeekPlanner`. Публичные цены
попадают в `RetailerOffer`, затем используются `BudgetWeekRefiner` и
`RetailerBasketPricing`.

`FoodProfile.foodPortrait` группирует `StrictFoodRestrictions`,
`FoodPreferences` и `NutritionTargets`. `RecipeRanker` выполняет аллергены,
непереносимости, явные исключения, диету, кухонное оборудование и навык до
мягкой оценки любимых и нелюбимых ингредиентов, кухонь и тегов. Сохранённый
legacy-текст `disliked` пока остаётся строгим исключением для совместимости;
новые soft dislikes хранятся отдельно в portrait. `SevenDayPlanner` использует
пользовательскую калорийность для масштаба порции и макроцели для мягкого
выбора; предупреждения и UI явно называют КБЖУ расчётами по сырому составу.

Количество домашнего запаса влияет на покупки, но не является командой менять
закреплённые блюда. Fingerprint недельного выбора исключает остатки, магазин,
город и бюджет; изменение остатков строит тот же набор блюд с новым списком
покупок. Ограничения питания, цели, кухня, домохозяйство и оценки вкуса остаются
частью fingerprint.

## Модель
Profile(id, age, sex, bodyMeasures, activity, goal, budget, city, selectedStores[], maxStoreVisits, diet, allergens[], exclusions[], household, kitchen, cookingEffort, cookingMinutes).
Recipe(id, ingredientRefs[quantity,basis], steps, yield, tags, allergens, completeness, nutritionSource, provenance).
PriceOffer(ingredientId, storeId, city, packGrams, priceKopeks, observedAt, provenance, status).
PantryStock(ingredientId, quantityGrams).
WeekPlan(days[7], meals[], recipe+portions, nutritionSummary, costingStatus).
Basket(lines[need, pantryUsed, packCount, packCost], verified, unavailable, total).
PreferenceVote(dishId, one of LIKE/OK/DISLIKE/UNKNOWN).

## Потоки
Профиль → безопасные ограничения → каталог → кандидаты → целевая функция для недели → граммовки → объединённый список ингредиентов → вычет остатков → целые упаковки → выбор из выбранных магазинов с лимитом посещений → бюджет и его достоверность → UI.
При изменении блюда инвалидация сметы производится атомарно по всей неделе.

## Валидация
Domain не обращается к сети и не зависит от Android. Цена хранится в целых копейках, граммы в целых единицах. Исключить переполнения при суммировании и умножении. Весь вход из внешних API недоверенный. Даты цен должны быть в локальном времени региона.

## Cooking effort (M1 extension)
DataStore key `cookingEffort` stores stable FAST/INVOLVED/ALL_OUT identifiers, not locale-dependent text. Backward-compatible missing value is FAST. Domain `RecipePreparationRules` currently provides deterministic metadata classification by active minutes, techniques, dishes to wash, and kitchen availability; real recipe records will be populated in M2. Maximum total preparation time is independent. `ALL_OUT` allows simpler recipes. Unsupported equipment is always an exclusion, irrespective of effort level.
