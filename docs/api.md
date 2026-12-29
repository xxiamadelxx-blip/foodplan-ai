# Контракты данных и внутренние API

Нет LLM/обязательного backend. Kotlin domain: [domain](../android/domain/src/main/kotlin/com/foodplan/domain/), [app](../android/app/src/main/), [contracts](../contracts/). `SevenDayPlanner`, `SavedWeekPlanner`, `IngredientRestrictions`, `AllergenLabelEvidence`, `BasketCalculator`, `MultiStoreBasketOptimizer`; DataStore `ProfileStore`; production `MainActivity` → `FoodPlanHomeScreen`. `WeeklyPlanScreen` — исторический engineering preview, не маршрут пользователя. Не удалять до доказанной отсутствующей ссылки.

[Recipe constructor](RECIPE_CONSTRUCTOR_CONTRACT.md) · [Data and pricing](DATA_AND_PRICING.md) · [Planner](PLANNER.md) · [M4 parser](M4_AUTOMATED_RETAIL_PARSER.md). Адаптеры задействуют разрешённые источники: неизвестные этикетки/цены/покупная единица остаются UNKNOWN. Сохраняйте schema/prior profile migration и separate dietary eligibility. Точный публичный формат ответа магазина определяет адаптер/тест; это не checkout API.
