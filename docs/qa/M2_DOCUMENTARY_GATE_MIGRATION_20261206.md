# M2 documentary gate migration · 6 December 2026

## Accepted scope

The current M2 protocol in [CONTEXT.md §10](../../CONTEXT.md) and [the review protocol](M2_INDEPENDENT_RECIPE_REVIEW_PROTOCOL.md) accepts independent published home-cooking methods, documented recipe adaptations, sourced raw ingredient nutrition and calculation checks. It does not require two external reviewers, a physical cooked-yield measurement for every recipe, or retailer SKU trace-label evidence on each recipe. Full M2 remains open for its separate applicable-yield, nutrition, allergy and risk-based QA criteria.

The old `M2IndependentRecipeReviewExport` and `m2_review_intake.py` did not implement that correction. Their CI artifact returned **150 drafts / 0 certified** for every run because its form required all six proof columns on every recipe, including two reviewer identifiers, a physical cooked weight and exact SKU trace evidence. This output was not an evaluation of the live 150/150 documentary method registry and presented unrelated evidence as a release gate.

## Replacement

CI now audits the existing `M2DocumentaryReviewQueue` populated from the actual documentary review registry. The Python verifier checks the exact 150-row schema, unique authored recipe IDs and titles, review status, source URLs, recipe and method snapshot SHA-256 syntax, method snapshot digest, adaptation notes, raw nutrition fields, raw energy consistency, and per-step published source coverage for composed methods. The `INGREDIENT_SPECIFIC_PUBLISHED_FACTORS` path still requires complete numeric cooked-nutrition fields and factor evidence.

Source-backed cooking factors, cooked-mass estimates, cooked nutrition, finished-recipe yield and physical trials stay optional when source evidence does not support them. SKU trace-label evidence remains a separate retail safety check. The verifier reports only the documentary-method subgate and explicitly leaves overall M2 **OPEN / not evaluated**.

The verifier does not authenticate publishers, independently recompute every nutrient macro from the food database, certify the full recipe yield, or clear retail allergy traces. Existing Kotlin audit tests check source records, recipe fingerprints, raw K/P/F/C calculations and factor-specific limits.

## Local checks and exact CI

- Seven Python regressions cover 150 reviewed rows with no physical/SKU evidence, pending or stale review states, snapshot tampering, missing arithmetic, duplicate identity, malformed CSV width and composed-step coverage.
- Replayed the verifier against the exact `18c1a89` Android CI documentary queue artifact [#15992318567](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47661836230/artifacts/15992318567): **150/150 DOCUMENTARY_REVIEWED**, 0 pending, 0 invalid. This replay validates the verifier on the previously built queue; it is not exact-source CI for the new code.
- Exact source/test SHA `0871ca52b72ed8aac59986bc3efedcfa2e80fdae`; Android CI [#47665913952](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665913952) passed both jobs. The static job exported the current production queue and the replacement verifier reported **150/150 PASS**, 0 pending and 0 invalid; exact gate artifact [#15994278188](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47665913952/artifacts/15994278188). Emulator smoke passed **81/81**, and M5 emulator OS cold relaunch passed **8/8**. The run followed one same-SHA retry after the first Android attempt stopped on Maven Central HTTP 429 before tests.

This closes the documentary-method subgate only. Continue M2 with a distinct applicable published yield or retention factor; do not repeat the blocked M4 robots probe without new access evidence. The overall M2 acceptance remains OPEN.
