# Changelog

## 2026-12-06

- Completed the thirteenth M2 documentary review batch: all 150 authored recipes now have a reviewed published-method record; no recipe was promoted to measured cooked-nutrition or SKU/allergen certification.
- Corrected two frozen M2 method snapshot hashes to cover the runtime-expanded source URLs. Exact Android CI #47594024587 passed at `b48ae613f2f625702a52fa61aecabef58c86a946`, including the 78-test emulator suite and 8-step force-stop/cold-relaunch proof.
- Refreshed the production week evidence to 7 days, 21 meals and 31 ingredients. Its preliminary raw-macro screen is within the cited adult reference ranges on 7/7 days; nutritional adequacy remains unverified.
- Updated the M4 public-price checkpoint to 27/31 price-and-pack-count lines. The known subtotal is 5,702.97 ₽, already over the 356 ₽ fixture budget; missing unit conversions and salmon price remain unknown.
- Built a debug APK and repeated the M6 packaging smoke. A persistent release signature and distributable APK are still unavailable.
- Replaced the cooking-effort choice labels with clear Russian copy while preserving persisted IDs `FAST`, `INVOLVED` and `ALL_OUT`; added a regression test and aligned `docs/PRD.md`.
- Exact SHA `879c4e9d7e210cd17d62a2f6d5179cc01c111348`: [Android CI #47603987415](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47603987415) passed on attempt 2 after an initial Maven Central HTTP 429; JVM/APK and emulator instrumentation **80/80** passed, with ADB cold-restart evidence **8/8**.
- M4 [run #47603987538](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47603987538) observed public prices on 35/35 product pages. Exact price/package coverage is 28/31 and the known subtotal is 7,802.96 ₽; banana, egg and oil purchase counts remain UNKNOWN. The current 700g salmon listing was observed at 2,099.99 ₽.
- M6 [run #47603987454](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47603987454) passed unsigned packaging and disposable signing smoke; the release artifact remains `installable=false`. Debug APK [artifact #15968204663](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47603987415/artifacts/15968204663) is available for development testing only.
- Local checks: Python **141/141**, M0 audit PASS, no-runtime-AI audit PASS (195 Android source/config files), and `git diff --check` PASS. Current open gates and artifact digests are listed in [the exact-SHA QA report](docs/qa/GAUNTLET_20261206_879C4E9.md).
