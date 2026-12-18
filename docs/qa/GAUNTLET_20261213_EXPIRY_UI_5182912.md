# FoodPlan AI · Pantry expiry production UI Gauntlet · 13 Dec 2026

## Exact checkout

- Repository: `xxiamadelxx-blip/foodplan-ai`
- Branch: `m4/integrated-retail-20261022`; draft PR #3
- Verified code/test SHA: [`518291200d5c19c9380598b3f5b67da9b204bb2b`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/518291200d5c19c9380598b3f5b67da9b204bb2b)
- Android CI: [#49067045317](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49067045317)
- M6 installed-update smoke: [#49067045334](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49067045334)
- M4 PR gate: [#49067045365](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49067045365); it ran offline checks and produced no new public-price observations.

## Pantry expiry scenario

The test uses an isolated production `ProfileStore`/DataStore, a real seven-day `SavedWeekSelection`, and the ordinary Compose application UI. The selected week contains a pinned chicken-and-rice main meal on each day, so the rice need is fixed and observable across inventory edits.

The test stores the exact required rice amount with yesterday's ISO date. Before UI launch, the snapshot confirms that the lot remains in `pantryItems` but is absent from usable `pantryGrams`. In the Products tab, the rice purchase row is present. Settings shows the lot and the expired date. The test changes that date to tomorrow using the actual pantry editor and saves it through the production callback. DataStore then reports the amount as usable, the same pinned seven-day sequence remains selected, and the rice purchase row disappears after the planner settles. This confirms expiry changes purchase demand without substituting a different week.

Android CI passed **133/133** instrumentation tests. The separate M5 host-ADB force-stop/cold-relaunch evidence passed **16/16** steps. Screenshot artifact [#16657266426](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49067045317/artifacts/16657266426), ZIP SHA-256 `5e8d9061539294680cc14c341f1c42c890a803ad859bf1dad394f651f4d92623`, includes `foodplan-expired-rice-in-pantry.png` and `foodplan-expiry-corrected-shopping.png`. M5 artifact [#16657051974](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49067045317/artifacts/16657051974), ZIP SHA-256 `1e22a2e81926359c77e21c2cfdec9bcb78f43ea61a3d0cf26b468e63503bb951`.

The first attempt [#49065684028](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49065684028) reached Settings and exposed the correct row text, `Рис · 447 г · просрочено 2026-12-12`, but the Compose assertion omitted `substring = true`. The matcher compared the whole row against only its expired-date substring. Making substring matching explicit fixed the test; the exact-SHA rerun passed. Production expiry accounting did not require a fix.

## Other gates on the verified SHA

- JVM/domain checks and debug APK build passed in Android CI. M5 is emulator evidence; no physical Android device was tested.
- M6 installed a public-main versionCode 8 APK, updated in place to versionCode 9, and restored a synthetic profile. The ephemeral signer passed only this CI run. Artifact [#16656881044](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49067045334/artifacts/16656881044), ZIP SHA-256 `088add16fa740da066e08bd8ce695e173b283168cdbbb65613892da319dd4795`; candidate APK SHA-256 `310bea0c4afa76203cc5e4a67865c07e374ec06c9929bb46902d20f4bd91449f`. The APK is unsigned and non-installable.
- Latest live M4 evidence remains [#49058724328](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058724328): 35/35 official Magnit pages read; 28/31 exact current-week package conversions; known subtotal 7,847.58 ₽. Banana, egg, oil and complete total remain UNKNOWN. A ₽356 partial budget covers seven needs for ₽344.93 and leaves 25 needs uncovered. The PR gate on this SHA is offline and does not change those figures.
- M2 documentary methods and raw K/P/F/C are 150/150 each, with nine cooked-component recalculations. Whole-dish yield/retention, nutritional adequacy, and exact-SKU allergen labels/traces remain open.

## Current status and next action

The expiry path is integrated and covered through the production UI on an emulator. The MVP, full M2/M4 acceptance, physical-device QA, production signing, and a user-installable APK remain open. The next useful UI improvement is to explain beside a required purchase when a recorded expired pantry quantity is excluded, then continue the remaining profile A–E counterfactuals. Keep recipe expansion paused.
