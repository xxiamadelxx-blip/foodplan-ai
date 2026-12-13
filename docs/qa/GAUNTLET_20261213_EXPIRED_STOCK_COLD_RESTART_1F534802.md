# Gauntlet · expired pantry warning after Android cold restart · 13 December 2026

**Verified code/test SHA:** [`1f53480213960528dcb8c53efbc4722ce4f9d0c6`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/1f53480213960528dcb8c53efbc4722ce4f9d0c6)
**Branch:** cloud checkout `codex/foodplan-store-e2e-4e83` → `origin/m4/integrated-retail-20261022`, draft PR #3.
**Android CI:** [#49074264914](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264914), success.

## Acceptance exercised

The M5 scenario seeds two independent pantry products through the existing test
fixture: usable broccoli and expired beef. It checks the expiry amount/date in
DataStore, verifies expired stock is not subtracted from its ingredient need,
and checks that usable stock still removes its covered shopping line. The test
then force-stops the Android app process through ADB, starts `MainActivity`
again, confirms the new process PID, and reads the production shopping UI.

After relaunch, the saved week remains selected, the expired beef lot still
shows `1,571 г` and its expiry warning, and the beef purchase remains required.
The usable pantry item still has no purchase row. This establishes process
death persistence on the CI Android emulator; it is not evidence from a
physical phone.

## Test-first and failure record

1. A red assertion required the cold-relaunch fixture to contain expired pantry
   stock. Android CI [#49071788175](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49071788175)
   failed at that assertion because the existing fixture had no expired lot.
2. The fixture and cold-relaunch assertions were added. The first emulator run
   [#49072896991](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49072896991)
   visibly rendered FoodPlan, but UIAutomator found an Android system modal:
   `Pixel Launcher isn't responding`. The failure was from the emulator
   launcher, not the FoodPlan app. A test of the ADB harness first failed while
   the modal was present; the harness then learned to tap `Wait` only when that
   exact launcher modal is detected, and to retry the original UI assertion.
3. On exact SHA `1f534802`, Android CI passed: **133/133 Android UI tests**,
   **14/14 Python ADB-harness tests**, and **17/17 M5 emulator force-stop / new
   process / shopping UI steps**. Static/JVM checks and debug APK build passed.

No production inventory-accounting change was made: the planner already
excluded expired stock from usable inventory. The changes add a distinct
expired-stock fixture, prove warning persistence in the production list, and
make the host test resilient to the observed emulator launcher modal.

## Artifacts and neighboring gates

- M5 evidence [artifact #16660010664](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264914/artifacts/16660010664), ZIP SHA-256 `dab55e6f7633e3de241c3a0a79d1bf1ea9b50589ad5d0950496ea3e4ac9fb66a`.
- UI screenshots [artifact #16659876274](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264914/artifacts/16659876274), ZIP SHA-256 `3afdd3fd89421beb65f2a3d377f945fbba42aa761a87cd96cb6592f454ea9073`. The post-relaunch screenshot shows the expired-stock warning and required purchase.
- M4 PR gate [#49074264902](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264902) passed offline checks only; no new live price observations were made.
- M6 emulator update/profile-restore smoke [#49074264903](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264903) passed with an ephemeral signer. Artifact [#16658943261](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264903/artifacts/16658943261), ZIP SHA-256 `1f697e844ac74f5902b61a2fbfd7757e6391faf5fe39d7ce0251bac874496dc0`, is explicitly unsigned and non-installable.

The functional MVP remains OPEN. Physical-device persistence/update,
production-signature release, complete week pricing, and M2 whole-dish
yield/retention, adequacy, and exact-SKU allergen/traces remain unverified.
Next: add the profile A production-UI counterfactual combining a 100 ₽ budget,
minimal kitchen, and disliked ingredients.
