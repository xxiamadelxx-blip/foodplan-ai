# Сборка / релиз

Android Gradle проект [android](../android/): JDK17, Gradle 8.13 (пин CI, wrapper отсутствует), compileSdk36 / target35. Из android: `gradle --no-daemon :domain:test :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest`. [CI](../.github/workflows/android-ci.yml) выполняет static/unit + API35 emulator. [M6 unsigned gate](../.github/workflows/m6-unsigned-release-candidate.yml), [signed internal QA](../.github/workflows/m6-signed-internal-qa.yml): постоянная защищённая production signing отдельно; unsigned candidate не распространять. Нет нового релиза при docs PR.

Live store data только opt-in workflows ([M4 public search](../.github/workflows/m4-public-search.yml), [chain price](../.github/workflows/m4-public-chain-price.yml)). Не запускать paid services, пользовательские аккаунты, checkout. [Проверки](testing.md).
