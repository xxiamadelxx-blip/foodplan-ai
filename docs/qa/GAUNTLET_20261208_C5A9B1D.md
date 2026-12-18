# Gauntlet · `c5a9b1d` · 8 December 2026

## Checkout

- Repository: `xxiamadelxx-blip/foodplan-ai`
- Branch: `m4/integrated-retail-20261022`; draft PR #3
- Exact pushed head: [`c5a9b1d2be7aaa617d78b41cb876c6ee5066c610`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/c5a9b1d2be7aaa617d78b41cb876c6ee5066c610)
- Android application source is unchanged from exact-tested `f9c2f19`.

## Exact CI evidence

- Android CI [#48052341766](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48052341766): static/JVM/APK and evidence exports passed; emulator UI ran **106 tests, one failed**. M5 emulator force-stop/cold relaunch passed **8/8**.
- M6 installed-update workflow [#48052341796](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48052341796): candidate APK build and identity/signature audit passed. The baseline-profile UI driver failed entering the height field, before candidate installation or profile restore. The field gained focus, then Android moved its bounds after the keyboard appeared; the assertion reused the old tap point.
- M4 workflow [#48052341779](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48052341779) exported the production planner's 7-day / 21-meal / 31-ingredient week and explicitly reported all prices and cooked-yield safety UNKNOWN. It did not capture public store-price observations. Earlier public Magnit price evidence is recorded in [M4_PUBLIC_WEEK_PRICE_CHECK_20261208.md](M4_PUBLIC_WEEK_PRICE_CHECK_20261208.md).
- The c5a9b1d production flow timed out waiting for `COOKED` feedback after the confirmation tap; the latest snapshot still had the profile, 25 taste votes, 356 ₽ budget and saved week, but no cooking feedback. The same E2E at [#48050026502](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48050026502) instead timed out waiting for a pinned meal in DataStore. Both runs used the same Android source `f9c2f19`; the failure point moved within the same multi-action flow. This is not yet enough evidence to identify a product persistence defect.

## Local corrective work after c5a9b1d

- Added `_field_matches_label`, which maps the current focused editable field to its visible label after the IME moves the layout. The stale tap coordinate is used only if the label is absent.
- Regression coverage confirms the moved height field is recognized and its adjacent weight field is not.
- M6 focused Python tests: **14/14**. Full Python suite: **234/234**. M0 static audit, no-runtime-AI audit and `git diff --check`: PASS.
- This driver change is not yet pushed and has not yet passed the M6 installed-update workflow. It changes no Android application source.
- The real Android E2E now asserts the cooking confirmation button is enabled, waits for either a visible save error or dialog dismissal, checks the UI reports success, verifies the pin label changes, and reports feedback/prepared/pinned DataStore state if a wait expires. These diagnostics have not yet passed exact Android CI.

## Remaining verification

- Commit/push the M6 field-association fix and E2E diagnostics; inspect the next exact result for a visible callback failure or stale DataStore read.
- Rerun baseline install → profile save → in-place candidate update → restored profile on the emulator.
- Full selected-store pricing, nutrition adequacy, profiles A–E, physical-device verification and production release signing remain OPEN.
