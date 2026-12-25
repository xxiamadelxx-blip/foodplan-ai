# Gauntlet · unsupported store keeps prior scoped price UNKNOWN · 13 Dec 2026

## Exact checkout

- Repository: `xxiamadelxx-blip/foodplan-ai`
- Branch: `m4/integrated-retail-20261022`, draft PR #3
- Exact code/test SHA: [cb0e8333b60fd63463942a28ce143a9220dbf14e](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/cb0e8333b60fd63463942a28ce143a9220dbf14e)
- Android CI: [#49055146532](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532)

## Production flow exercised

`switchingToUnsupportedStoreKeepsMagnetEstimateUnknown` launches the real
Compose app with an isolated production DataStore, a saved week, and a fresh
user-entered chicken estimate scoped to Магнит. Through the shopping editor,
the user removes Магнит, selects Лента, and saves the new choice.

The test checks that the week remains fully pinned and unchanged; the price and
pack remain stored under the original Магнит key; Лента is explicitly shown as
unsupported for automatic price reads; and the chicken line has the ordinary
user-facing text “Цена магазина неизвестна”. The old user estimate is absent
from the displayed quote and no basket line is assigned to Магнит. The complete
basket remains unknown. Prices are synthetic test inputs and are not retailer
observations, package mapping, availability, or proof of affordability.

The existing shopping row already displayed the unknown price. The RED run
found that the row lacked a stable per-ingredient semantic tag, so the test
could not prove the visible status for the specific ingredient. The change adds
`home-unknown-quote-{ingredientId}` to that existing unknown-price text; it does
not change price calculation or product copy.

## Exact verification

- Android CI passed static/domain audits, JVM/domain tests, debug APK and
  instrumentation compile, then **131/131 Android UI tests** on an Android
  emulator.
- M5 host ADB force-stop → cold-relaunch proof passed **16/16 steps**. Evidence
  [artifact #16651457374](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532/artifacts/16651457374),
  ZIP SHA-256 `e25511127cb592f06be8fc464aae7e977337d7bbf3f7e91520cf399f11a62c76`.
- Emulator UI screenshots:
  [artifact #16651267755](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532/artifacts/16651267755),
  ZIP SHA-256 `45bc227d278aceec960003f69e20532b5411140bd8d5e225f2912daa11a45c84`.
- The Android production planner exported 7 days, 21 meals and 31 shopping
  needs. This verifies generation and aggregation, not nutritional adequacy or
  the cost of all required packages.
- M4 gate [#49055146525](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146525)
  passed its offline tests and planner export. Public SKU reads, week-price
  comparison and public basket checks were skipped by the PR guard. Latest
  separate live evidence remains 35/35 official pages and 28/31 exact package
  conversions, known subtotal 7,786.98 ₽, with banana, egg, oil and complete
  total UNKNOWN ([#49007254912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49007254912)).
- M6 [#49055146572](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146572)
  passed installed emulator update/profile restore with a disposable signer.
  Artifact [#16651685692](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146572/artifacts/16651685692)
  is unsigned and non-installable, ZIP SHA-256
  `4aa86242ec5410755ef76dfaca887966c192627aa69914ad2a3a482c14ab9321`.
- M2 documentary methods and raw K/P/F/C remain 150/150; nine cooked-component
  records exist. Whole-dish yield/retention, whole-week adequacy and exact-SKU
  allergen/traces remain open. Physical-device QA and production signing remain
  unverified. Functional MVP remains OPEN.

## Attempt history

- Test-only commit `4aa04a65` did not compile because the new assertion omitted
  the Compose `onNodeWithText` import. This was corrected in `2b6cfff4`; the
  compile-only failure is not a behavior result.
- Exact Android CI [#49053887086](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49053887086)
  on `2b6cfff450656daeaba4e34d16918d001406638b` compiled and ran all 131 tests.
  The 130 existing tests passed; the new store-switch test correctly reproduced
  the missing per-product UNKNOWN semantic tag. Its assertion stopped at
  `home-unknown-quote-chicken` after the saved Lenta selection, preserved
  Магнит estimate, pinned week and unsupported-store message had already been
  verified.
- Code/test commit `cb0e8333` adds the tag to the existing visible unknown-price
  label. Exact CI #49055146532 passed the full 131-test suite and M5 emulator
  process-death scenario.

## Next concrete task

Exercise profile E's three-product pantry scenario through the production
Settings editor. Verify saved inventory amounts reduce the weekly shopping list
while the selected seven-day menu remains unchanged.
