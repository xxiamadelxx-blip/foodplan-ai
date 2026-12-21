# M4 actual-week chain-price cross-check · 2026-12-21

## Exact revision and runs

- Code/test SHA: `76cd4aab7456142c006d54747582d71efaafe962`.
- Android CI: [#50876211208](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50876211208) — static/JVM, debug APK, 162/162 Android instrumentation tests, API 35 emulator UI smoke and 31/31 M5 force-stop/cold-relaunch checks passed.
- M6 installed-update/profile restore: [#50876211292](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50876211292) — emulator update with disposable CI signing; not a distributable signed build.
- Exact-week live price and budget audit: [#50879623187](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50879623187) — successful.
- Exact-week audit artifact [#17471987024](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50879623187/artifacts/17471987024), SHA-256 `edcaf05f4f0ff8560a6b065f3fdac3bd3df034747ab002b7e4321d486483a08c`.
- Lenta live adapter evidence: [#50877485981](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50877485981), artifact [#17472155522](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50877485981/artifacts/17472155522), SHA-256 `39c410468edee48b6197bb82f2e0e103b99a30f0c48f8418df625248e59e0f9b`.

## Confirmed source and basket observations

The audit exported the production planner's actual seven-day, 21-meal week
with 31 ingredient needs. It independently inspected 35 public Magnit product
pages. Thirty pages had an accepted exact gram-priced offer. Four count/volume
observations and three unverified pages were excluded from exact gram-priced
offer coverage.

The full week has price coverage for 27 of 31 needs and a known subtotal of
**735,860 kopeks (7,358.60 ₽)**. The complete package purchase total is
**UNKNOWN**. One need has no accepted offer. Banana, eggs and oil have observed
prices in retailer units, but recipe edible grams do not establish exact
unpeeled-fruit yield, carton egg edible mass or the specific oil's volume to
mass conversion. These lines are not included in the exact subtotal.

The 356 ₽ partial-budget audit selected seven first-party priced products for
**34,593 kopeks (345.93 ₽)** and left **25 of 31** weekly needs uncovered. It
correctly reported a partial basket, not a complete week. Checkout pricing,
local stock, product-label allergens, nutritional adequacy and ability to feed
the household for seven days were not verified.

## Acceptance state

- Exact-week source capture and conservative arithmetic: **PASS** for the
  reported partial coverage and known subtotal.
- Full-week purchasable package quote / within-budget claim: **UNKNOWN / OPEN**.
- 356 ₽ full-week affordability and nutrition adequacy: **NOT ESTABLISHED**.
- Retailer stock and checkout price: **NOT VERIFIED**.
- Android functional smoke: **PASS on API 35 emulator only**; physical-device
  QA remains open.
- MVP and M4 remain **OPEN**.

## Next concrete work

Feed real first-party Lenta and Magnit observations through the existing
selected-store basket path, preserving each offer's source, package basis,
freshness and unknown unit state. Verify a mixed-store result against the
optimizer and a true partial result. Do not treat the Python evidence audit as
runtime integration and do not invent cross-store SKU equivalence.
