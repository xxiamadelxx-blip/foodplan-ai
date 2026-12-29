# Безопасность

[SAFETY_PRIVACY](SAFETY_PRIVACY.md) — каноническое описание. Детерминированный offline-first, профиль/ограничения локально, no runtime AI. Unknown allergen, trace, dietary certification или недостаточные данные не разрешают товар; источник nutrition/метод и конкретная магазинная упаковка — разные доказательства. Не подменять отсутствие цены, состава, производителя, label или наличия предположением. Только permission-respecting публичные запросы (robots/rate limit/fail closed), без checkout или unwanted auth. Не хранить ключи/профили/реальные receipts в Git.

[Gradle signing config](../android/app/build.gradle.kts), [signed QA workflow](../.github/workflows/m6-signed-internal-qa.yml) — внешние protected secrets; никогда не копировать их значения. Сигнатурный поиск не гарантирует отсутствия секретов в истории; scope в [testing](testing.md).
