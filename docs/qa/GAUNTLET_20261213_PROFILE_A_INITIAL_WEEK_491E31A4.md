# Gauntlet · profile A and first-week persistence · 13 December 2026

**Verified code/test SHA:** [`491e31a4a3ce36d8917826e65b89ced7f3f9d898`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/491e31a4a3ce36d8917826e65b89ced7f3f9d898)

**Branch:** `codex/foodplan-store-e2e-4e83` → `origin/m4/integrated-retail-20261022`, draft PR #3.
**Android CI:** [#49078301306](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301306), success.

## Implemented behavior

The first successful week produced by the production planner is now saved to
DataStore automatically. `FoodPlanHomeScreen` makes this opt-in so isolated
screen previews and direct component tests do not report persistence when their
default save callback is a no-op; the production app enables it and supplies its
real DataStore save callback.

The new-user E2E completes onboarding and the visual 25-dish taste survey,
selects a 100 ₽ weekly limit, and proceeds through the real Products and Recipes
screens. DataStore is checked for a saved seven-day, three-meal selection whose
21 recipe IDs match `RecipeConstructor.constructWeek` exactly. The portrait has
a minimal stove/pan/pot kitchen and salmon dislike. The test checks that all
selected recipes fit the available tools, and that removing the soft salmon
dislike in a deterministic control profile changes ranking when alternatives
exist. The UI states that the full basket cost is unknown because current prices
are insufficient; it does not claim an adequate 100 ₽ week.

## Test-first record

The first integrated test run [#49076683368](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49076683368)
reached the settled planner screen and persisted the profile/taste votes/budget,
but timed out waiting for `savedWeekSelection`. This exposed a production gap:
the first computed week was visible only in Compose state until an edit invoked
the save callback. The app was changed to persist the first successful plan.

On the exact resulting SHA `491e31a4`, Android CI [#49078301306](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301306)
passed static/JVM checks and debug APK build, **133/133 Android UI tests**, and
the existing **17/17 M5 emulator OS force-stop/cold-relaunch steps**. The suite
contains the production new-user/profile A flow and the existing distinct
profiles: high-budget/full-kitchen weekend routine (B), strict vegan/exclusion
and fail-closed milk-allergy paths (C), limited-time/batch cooking (D), and
substantial pantry stock (E). These Android results are emulator evidence.

The existing M5 force-stop fixture starts with a week already seeded in
DataStore. It does not yet kill the app directly after the new user's automatic
first-week save. That cold-start sequence is the next targeted verification.

## Artifacts and adjacent gates

- Android screenshot artifact [#16661124091](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301306/artifacts/16661124091), ZIP SHA-256 `8bfebabcb9adac585b581efbe65de7da7fa4a2d53ef157ea4156257064d56f79`.
- M5 force-stop evidence [#16661163965](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301306/artifacts/16661163965), ZIP SHA-256 `45359960e0dae6d61204a094d2c417cff61f6d9116118cad9705427cdcbec0de`.
- Debug QA APK artifact [#16661780709](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301306/artifacts/16661780709), ZIP SHA-256 `921a516664c38a75ef2480bb937f835914b75514f47ef1c01fbc249c95f09506`.
- M6 installed-update/profile-restore smoke [#49078301297](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301297) passed versionCode 8→9 with a disposable signer. Artifact [#16661561791](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301297/artifacts/16661561791), ZIP SHA-256 `3199d5ab3e68dfc2df7f6e49bc73bdaa2c707f38d895075081c2a12d000ca315`, is unsigned and non-installable.
- M4 PR gate [#49078301338](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301338) passed offline checks; public reads were skipped. Latest separate live evidence remains [#49058724328](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058724328), 28/31 exact pack conversions with complete price UNKNOWN.
- M2 subgates in this CI reported documentary methods 150/150, raw K/P/F/C 150/150 and 9 cooked-component recalculations. Overall M2 remains open for whole-dish yield/retention, adequacy and exact-SKU allergen/traces.

Functional MVP, physical-device QA and production-signed distribution remain
open. The next test will exercise OS force-stop and a cold app process after the
initial new-user plan has been auto-saved, then compare the restored week and
shopping result to the persisted selection.
