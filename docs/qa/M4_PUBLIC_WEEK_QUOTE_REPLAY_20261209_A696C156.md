# M4 · replay of public weekly prices through production quote and UI

Date: 9 December 2026  
Verified app/test SHA: [a696c156771a93fa51db81406034e9fa41833f12](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a696c156771a93fa51db81406034e9fa41833f12)  
Branch: `m4/integrated-retail-20261022`, draft PR #3.

## Source and exact replay

The official public Magnit product pages were read in live workflow [#48237550091](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48237550091), against the then-current app/test SHA `45041daedfb76680cb5f61fd1592df8154879479`. The source artifact is [#16252963091](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48237550091/artifacts/16252963091), SHA-256 `ce6a457eee5e504ff5b881a1bc177b825ad05325deffc2a1307133090a0c047b`. It contains 35 observed official SKU pages; this is a timestamped public catalogue snapshot, not current stock or checkout verification.

The captured observations were replayed in `M4CapturedPublicWeekQuoteTest` through the current Kotlin `SevenDayPlanner`, `AnonymousRetailPlanner` and `RetailWeekQuoter` in Android CI [#48250586278](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586278). The current PR M4 gate [#48250586199](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586199) passed its offline controls; its public page reads were skipped by the PR guard.

## Production week and quote

The planner produced 7 days, 21 meals and 31 distinct shopping needs. The captured offers provide whole-package quotes for 28 needs, with a known subtotal of **774,556 kopeks (7,745.56 ₽)**. For banana, egg and oil, a physical pack price was observed but a defensible recipe-unit conversion was not; those needs remain UNKNOWN. The complete weekly amount and `estimatedWithinBudget` remain null. The known subtotal alone already exceeds the test budget of 356 ₽; this does not establish the full cost or nutritional adequacy.

The separate model range is **808,025 kopeks (8,080.25 ₽)**. It is advisory, not a confirmed shopping total or proof of budget fit. No price, stock, package size, or calorie coverage is inferred for missing needs.

## Price identity versus food identity

Price-only matching now accepts the observed retail category for frozen broccoli, 5% cottage cheese in a different package, generic chicken fillet, and buckwheat groats. This allows a catalogue price quote without claiming exact nutritional equivalence. The strict matcher remains separate and fail-closed for broccoli frozen state, generic chicken fillet without breast identity, buckwheat retail variant, and cottage-cheese SKU evidence. These price matches do not establish allergen safety, nutrition identity, availability, or a successful purchase.

The shopping screen displays the observed product title next to a quote and scopes the title/physical pack to the selected store. The UI regression test uses a bounded injected reader response; it verifies the UI/data handoff, not an independent live HTTP session on an Android device.

## Verification and remaining limits

- Android CI [#48250586278](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586278): 512/512 JVM tests, debug APK, 121/121 production Android UI tests; the title display test passed.
- M5 OS force-stop/cold relaunch: 10/10 steps on an Android emulator; evidence [artifact #16258603901](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586278/artifacts/16258603901). No physical Android phone was used.
- Actual UI screenshots: [artifact #16259492064](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586278/artifacts/16259492064).
- M2 remains OPEN: whole-dish yield/nutrition applicability and exact SKU allergen/traces are not fully evidenced.
- The quote snapshot does not establish today's catalogue prices, local inventory, checkout totals, or complete dietary adequacy.

## Next concrete task

Find independently sourced, applicable purchase-unit conversion evidence for banana, egg and oil. Add each conversion only with unit/source scope and conservative tests; until then keep the quantities and full-week total UNKNOWN.