# FoodPlan AI · действующие M1–M8

Критерии/история сохранены в [MILESTONES](../MILESTONES.md), [ROADMAP](ROADMAP.md) и [функциональном аудите](qa/PRODUCT_FUNCTIONAL_AUDIT_20261213.md). Не менять оригинальный scope. Старый M0–M6 не текущая очередь. Статусы ниже не новый PASS.

| Этап | Состояние по исходному ledger / остаток |
|---|---|
| M1 | Compose/DataStore/planner/shopping связаны исторически; поддерживать функциональный аудит. |
| M2 | Частичная подтверждённость 150 методов/сырой КБЖУ; cooked-yield, retention, whole-week adequacy и exact SKU allergen/traces UNKNOWN. |
| M3 | Кухня/магазины/запасы/budget связаны; частичная корзина, не доказана полная стоимость/адекватность. |
| M4 | ACTIVE / OPEN — подтверждена часть интеграции; точные единицы egg/oil, composition/manufacturer/allergen evidence и полный total UNKNOWN; текущий live adapter имеет FAIL. |
| M5 | Реальные исторические emulator menu/save/cold-relaunch; физический телефон и полноценность недели OPEN. |
| M6 | Замены, batch, feedback и synthetic update; production signing/physical update OPEN. |
| M7 | Production UI предусмотрен; подтверждение на физическом устройстве и безопасность SKU OPEN. |
| M8 | OPEN — полноценный E2E, physical device, real signed release и остатки предыдущих критериев. |

Подробный источник состояния — исходный ledger; этот компактный индекс обновляется вместе с доказательством по изменённому критерию. Не использовать число тестов как доказательство nutrition, цены или релиза.
