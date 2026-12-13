# M2 finished-yield coverage review · 13 December 2026

**Reviewed source SHA:** [`72eff237b01f2ad38f51a243f0d3e01c2e12cc9d`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/72eff237b01f2ad38f51a243f0d3e01c2e12cc9d)
**Scope:** existing authored recipes and source-backed `FINISHED_YIELD` factors only. Recipe intake was not expanded.

## Result

The current registry contains **28** numeric `FINISHED_YIELD` component factors across **21 of 150** authored recipe reviews. **0 of 150** recipes has a current unique factor for every listed ingredient, so no complete recipe-level finished yield can be calculated from this evidence. No `estimatedFinishedYieldGrams` or `FinishedYieldCalculationEvidence` is currently recorded in the production review registry.

The factors are deliberately limited to the referenced ingredient and method. Examples include boiled millet (2.40 ± 0.02, n=3), pan-fried onion (0.83 ± 0.02, n=3), boiled/drained lentils (2.72), and individual stewed or roasted components. These observations cannot be transferred to another raw/canned state or cooking method. A component estimate is not the finished weight of a mixed dish.

## Audit method

Counted the production `RecipeDocumentaryReview` records and nested `PublishedCookingFactorEvidence` declarations in the 18 current `M2PublishedMethod*.kt` registry files, matching factors by ingredient ID and type. Coverage was assessed against the exact ingredient IDs in the authored recipes in `OfflineRecipes` and curated recipe batches. A recipe only qualifies when each listed ingredient has exactly one numeric factor; the recipe audit also requires calculation evidence to list included ingredients and disclose any untracked added mass such as water.

The implementation enforces this boundary in `RecipeCookingFactorCalculator.estimateFinishedYieldGrams()` and `RecipeEvidenceAudit`: incomplete coverage yields `null`/UNKNOWN, component factors are not summed into a mixed dish without the explicit calculation record, and estimates are not written into the physical `cookedYieldGrams` field. The independent M2 reports in `docs/qa/M2_*YIELD*` support their named component and method only.

## Decision

No factor or finished-dish estimate was added: the current evidence does not support a complete set. Whole-dish finished yield, cooked macros and retention remain **UNKNOWN**. Preserve all supported component estimates and the existing fail-closed behavior. This is a source-coverage audit, not a cooking trial or proof of nutrition adequacy.

Android CI on the reviewed code/test SHA [#49098569964](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49098569964) passed static/JVM checks, debug APK, **135/135 Android UI tests**, and **31/31 M5 emulator OS force-stop/cold-relaunch steps**. M5 evidence [#16670029776](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49098569964/artifacts/16670029776), ZIP SHA-256 `185f29a37230771a662ddf9a483a3a1c4ccaba92cc416f641169c753aebf6114`; actual app UI screenshots [#16670139318](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49098569964/artifacts/16670139318), ZIP SHA-256 `a01032f5f7edc998f87a3ae52c2ce64b0a643bb727d356f51281de51baaf0d35`. These are emulator results, not physical-device verification.

A separate manual M4 run [#49100302403](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49100302403) read 35/35 official Magnit product pages. Exact mass-pack coverage remains 28/31 with 7,847.58 ₽ known subtotal and full total UNKNOWN; the 356 ₽ partial basket buys 7 items and leaves 25 needs uncovered. Egg and oil pack prices were observed as 99.99 ₽ / 10 pieces and 109.99 ₽ / 900 mL, but recipe grams cannot be converted to pack counts from those observations alone.

## Next concrete work

Continue with an independent open M2/M3/M4 acceptance item. Do not retry whole-dish estimation from these partial component sources. The next concrete evidence task is current exact-SKU composition and precautionary-trace review for selected retailer goods; historical or variant-product labels cannot clear a current SKU. Keep catalog expansion paused and preserve UNKNOWN when package evidence is unavailable.
