# Тестирование и фактический аудит

Base `a54e0f57ecc0b53e060c25d60a12e0a4115f6ca9` (25.12), проверено 29.12.2026. Полный shallow clone этого HEAD: 1172 entries / 1073 blobs, все Git hashes совпали; 1038 UTF-8 payload scanned. История всех веток и binary reverse-engineering не выполнялись.

| Проверка | Результат |
|---|---|
| `python3 -m unittest discover -s tools -v` | PASS 251/251 (source and parser evidence tools; не Android app). |
| [Android CI 51862530590](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/51862530590) on exact base | SUCCESS static-and-unit и emulator-smoke (реальные завершившиеся jobs, не этот docs commit). |
| [M4 public search 51862532948](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/51862532948) | FAIL live-android-adapter, step Run production adapter on Android Emulator; read-only public-search success. [Chain price 51862526904](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/51862526904) success; не эквивалент complete basket/safety. |
| [Unsigned 51862526984](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/51862526984) | SUCCESS технической упаковки на exact base, unsigned не distributable. |
| Gradle/Kotlin/Android local / real device / permanent signing | NOT RUN здесь; Android SDK и Gradle отсутствуют. Не отменяет приведённые exact CI результаты. |
| Секреты | 1038 UTF-8 blobs, private-key/token/credential URL signatures: 0 совпадений; history/binary scan NOT RUN. |
| Дубли и ссылки | 11 exact duplicate groups, все исторические evidence/fixtures, не удалены; 25 неработающих абсолютных workspace APK links были переведены в исторические текстовые пути, без выдуманной загрузки. |

Команды Android в [deploy](deploy.md); [QA acceptance](qa/ACCEPTANCE.md), [user journey](USER_JOURNEY_CONTRACT.md). `python3 tools/check_docs_contract.py` проверяет active routes, не заменяет продуктовую или диетическую приёмку. Все прежние evidence сохранены.
