# Gauntlet · store-scoped user price refines the saved week · 13 Dec 2026

## Exact checkout

- Repository: xxiamadelxx-blip/foodplan-ai
- Branch: m4/integrated-retail-20261022, draft PR #3
- Exact code/test SHA: [0fb0c50eff9c2028de59e80eced951b473c03001](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/0fb0c50eff9c2028de59e80eced951b473c03001)
- Android CI: [#49047269276](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269276)

## Change exercised

Added BudgetRefinementStorePriceE2ETest on the production Compose app and
DataStore. It starts with a seven-day selection and one pinned breakfast,
opens the real shopping editor, saves the selected store, enters a fresh user
estimate for the chicken pack, and waits for BudgetWeekRefiner to persist an
updated week. It verifies at least one unlocked meal changed, the pinned
breakfast and pin survive, shopping is recomputed from the saved week, and the
known basket subtotal falls. The UI also exposes the automatic refinement and
marks the estimate as user-entered.

All test catalog prices are synthetic user-estimate fixtures. This confirms
that a scoped user price reaches the planner and changes cost/selection; it
does not confirm a current retailer price, stock, full basket affordability,
or a store's SKU mapping.

## Exact evidence

- Android CI passed JVM/domain tests and debug APK build, **129/129 Android UI
  tests**, and **16/16 M5 emulator OS force-stop/cold-relaunch checks**.
- M5 evidence [artifact #16648087367](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269276/artifacts/16648087367),
  ZIP SHA-256 bde7c2e7660328f6484fcff4748ec0bed440d7423d5ae7238c1213f37232321b.
- UI screenshots [artifact #16648341595](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269276/artifacts/16648341595).
- Production planner export: 7 days / 21 meals / 31 ingredient needs; this
  proves deterministic generation and shopping aggregation only.
- Domain suite remains 531/531 PASS at source/test SHA 8f24150; no domain
  code changed in this E2E.
- M6 [#49047269147](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269147) passed an installed emulator update
  from public main and restored the synthetic profile using a disposable
  signer. The unsigned, non-installable APK is artifact
  [#16647797735](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269147/artifacts/16647797735), APK SHA-256
  a7b703087a6680c9efc0aed1aa678815b8df89b9d7dcb5281abb704e0fae889c,
  ZIP SHA-256 fe73feba94c3681a07ae7949342c68eb22723f76d6d4077e7de4b117d4cd8b74.
  It cannot be installed by a user as a release.
- M4 PR gate [#49047269163](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269163) passed offline checks.
  Public price reads were skipped by the PR guard. Separate live evidence
  remains 28/31 exact package conversions, known subtotal 7,786.98 ₽, with
  banana, egg, oil and full total UNKNOWN
  [#49007254912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49007254912).
- M2 documentary methods/raw K/P/F/C are 150/150 each and cooked-component
  audit has 9 records. Whole-dish yield/retention, nutritional adequacy and
  exact-SKU allergen labels/traces remain OPEN. Physical Android and production
  signing are not verified; functional MVP remains OPEN.

## Attempt history and next step

The first E2E attempt on commit 503b8e7 expected a store selector chip even
though the production UI intentionally hides that control when only one store
is selected. The test was corrected on 0144dbc to use the implicit sole store.
The next run revealed an over-specific assertion that chicken disappear
entirely. The actual contract is that price changes an unlocked selection and
lowers its known basket cost; the optimizer may still select a cheaper recipe
containing chicken. The corrected assertion passed at the exact SHA above.

One M6 attempt on 0144dbc displayed an Android system error dialog while the
test was creating its baseline profile, before the update. Retrying the failed
job passed, and the exact 0fb0c50 M6 run also passed. This transient run is not
evidence of a physical-device failure.

**Next concrete task completed:** the production UI store-switch counterfactual
at [cb0e8333](GAUNTLET_20261213_STORE_SELECTION_CB0E833.md) proves a Магнит
estimate stays out of the unsupported Лента quote and the price remains
UNKNOWN. Next, exercise profile E's three-product pantry entry through Settings
and verify the saved menu remains unchanged while shopping decreases.

