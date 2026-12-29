# FoodPlan AI · актуальный контекст

GitHub HEAD на 29.12.2026: `m4/integrated-retail-20261022`, PR #3, `a54e0f57ecc0b53e060c25d60a12e0a4115f6ca9` (25.12, fix retailer evidence assertions). Версия по [app gradle](../android/app/build.gradle.kts) `0.4.1-cart-handoff-dev` code 9. Это development candidate, не выпущенный signed APK.

Цель: полностью детерминированное меню, профиль/строгие ограничения, 7-дневный список и покупки; пользовательские 3 экрана. [User journey](USER_JOURNEY_CONTRACT.md), [архитектура](ARCHITECTURE.md). Основной путь Compose → DataStore → Kotlin domain, только обычные разрешённые внешние источники цен. Текущий этап — M4 в порядке M1–M8; остальные принимаются по [критериям](milestones.md).

Из последнего исторического проверенного прикладного checkpoint (21.12, `33590f40`): mixed-store 110 offers сохранено, 29/31 потребностей, известная сумма 6931,69 ₽, egg/oil неизвестны; ни полного покрытия, ни безопасности этикеток, ни stock. [Корневой CONTEXT](../CONTEXT.md) — первичный подробный факт. На текущем HEAD Android CI и public chain gate дали success, live public Android adapter в одном workflow failure — [точные проверки](testing.md). Не переносить частичные старые числа на новую цену.

Следующий допустимый шаг: M4 composition/manufacturer/allergen-source evidence и реальная воспроизводимость failed live adapter; нужны первичные данные, иначе UNKNOWN. Продолжить независимый функциональный критерий при недоступном источнике. Не расширять каталог без этого результата. [Техдолг](known-issues.md).

После принятия PR обновлять этот компактный checkpoint и owning spec; подробный старый CONTEXT сохраняется по месту как история, не обязательная загрузка.
