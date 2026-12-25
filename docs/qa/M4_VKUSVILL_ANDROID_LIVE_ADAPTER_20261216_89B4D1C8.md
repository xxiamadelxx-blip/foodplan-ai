# M4 · Live VkusVill production Android adapter · 2026-12-16

## Exact source and execution

- Code/test SHA: [`89b4d1c8cbc4a35fe8e65c77f1ff4a03935956e2`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/89b4d1c8cbc4a35fe8e65c77f1ff4a03935956e2)
- Existing registered manual workflow, opt-in `android_adapter_live=true`: [run #49679436849](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49679436849)
- Android API 35 x86_64 Google APIs emulator; this is emulator coverage, not physical-device coverage.
- The run built the existing Android app and invoked `VkusvillPublicSearchAdapter` itself for chicken and oats. The adapter fetched its robots file, admitted the exact search URLs, and enforced its configured crawl delay. It did not fetch `/goods/` pages or preserve response HTML.
- Instrumentation: **1/1 PASS**. Discovery completed **2/2 queries**, yielding **13 candidate cards** and **11 typed per-package offers**. The test asserted exact package mass, positive visible per-item price, and `availability=UNKNOWN`; it also asserted both searches completed and at least one oat package offer was present.

## Observed public search cards

These are time-stamped public search-page observations from the run, not checkout prices, address-specific stock, label/allergen validation, or nutrition equivalence:

| Search | Card (public SKU) | Visible card amount | Parser result |
|---|---|---:|---|
| Chicken | Breast fillet steak, 450 g (#23995) | 373.00 ₽/pack | exact mass-pack quote |
| Chicken | Chicken breast fillet (#488) | 695.00 ₽/kg | reference only; pack mass unknown |
| Chicken | Grain-fed chicken breast, 700 g (#83024) | 673.00 ₽/pack | exact mass-pack quote |
| Oats | “Геркулес «Овсяные хлопья»”, 400 g (#1248) | 54.00 ₽/pack | price-only candidate; producer identity remains ambiguous |
| Oats | “Хлопья овсяные”, 400 g (#64315) | 65.00 ₽/pack | exact mass-pack quote |

No package availability is inferred. The generic #1248 product remains excluded from
any nutrition/food-safety equivalence claim; its displayed price may only be treated
as an indicative price for the named pack. A displayed offer cannot clear allergen
traces, confirm the shipped manufacturer, or prove local stock.

## Evidence and limits

- Parsed instrumentation and Logcat artifact: [#16945706017](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49679436849/artifacts/16945706017), 1,290 bytes, GitHub artifact SHA-256 `5f1cf4f5e593d8e7eb02b8e62159e8ef949a91cac6937a56c83e4f5a6cc694ff`.
- The ZIP was independently downloaded and checked against the GitHub artifact digest. It contains only instrumentation output and parsed candidate metadata, no raw HTML.
- The separate read-only public-search and no-AI/policy tests in the same workflow passed. It ran the single-query pilot; the historical full-scan result remains [#49676658639](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49676658639) with 37/37 queries and 897 candidate links, none of which alone proves product price or identity.
- The first Android harness attempt, [#49678856616](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49678856616), stopped before compilation because the emulator action ran each script line in a separate shell and a relative `cd android` did not persist. The corrected exact-SHA rerun uses absolute paths and passed. A standalone new workflow was not dispatchable until default-branch registration (API 404), so the check was added as an opt-in job to the repository's existing registered manual workflow; `main` was not changed.
- M4 remains OPEN: the parser proves public search-card extraction only. Full-week pricing, exact purchasable inventory, current checkout price, local stock, allergen-label verification, and the complete basket total are not established by this run.

## Follow-up · reject flavored oats for plain-oats price matching

Live card inspection found SKU #106948 (“Хлопья овсяные хрустящие с медом”)
was being turned into a price offer for the plain oats ingredient. The Android
adapter now routes package offers through `matchesPriceIngredient`, whose oat
policy rejects honey/sugar/chocolate/nut/fruit and crunchy prepared cereal while
leaving the search card available for review. JVM, Android fixture, and live
emulator negative assertions were added.

- Exact follow-up SHA: [`add74f5187d3d7a4efe6d4ef7838b60b58bc708c`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/add74f5187d3d7a4efe6d4ef7838b60b58bc708c)
- Live exact-code rerun: [#49681572419](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49681572419), 1/1 instrumentation PASS. Both searches completed; candidate count remained 13 and valid named-mass/per-item offers decreased **11 → 10**; the honey cereal stayed a candidate and was not a plain-oats offer.
- Updated parsed-only artifact [#16947046705](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49681572419/artifacts/16947046705), 1,290 bytes, GitHub artifact SHA-256 `e2996c135638ed79ddcd71fb5d08f90ced7f1ff2b6d4e07f2c8945c85070f79b`. Downloaded ZIP digest independently matched GitHub metadata; the ZIP contains no raw HTML.
- Standard Android CI on this SHA has passed its static/JVM + debug APK job; emulator UI smoke remains in progress. Do not mark the full Android Gauntlet green until it completes.
