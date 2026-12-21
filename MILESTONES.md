Warning: truncated output (original token count: 55677)
Total output lines: 1542

# FoodPlan AI · MILESTONES


## Current exact checkpoint · 2026-12-21 · code/test `33590f40c47db10f1f08bfe608e42eeb0307d63c`

Working branch: `m4/integrated-retail-20261022`, draft PR #3. Verified code/test
SHA [`76cd4aab7456142c006d54747582d71efaafe962`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/76cd4aab7456142c006d54747582d71efaafe962).
Recipe expansion remains paused in favor of business logic and integration.
The latest change adds neutral search wording only; product acceptance remains
under the original strict matcher.

Local Python policy/parser suite passed 15/15. Exact-SHA Android CI
[#50876211208](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50876211208)
passed static/JVM, debug APK, **162/162 Android instrumentation tests** and
API 35 emulator UI smoke; M5 force-stop/cold-relaunch passed **31/31** on the
emulator. Screenshot artifact [#17471577191](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50876211208/artifacts/17471577191),
SHA-256 `46cf442ebe33711368eb6a99be8ae89518f9db195fe91567396008e6e14ff8fc`.
This is not physical-device QA. M6 update/profile restore passed in
[#50876211292](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50876211292)
using disposable CI signing; the artifact is not distributable.

M4 offline week structure/negative-price gate [#50876211201](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50876211201)
passed (7 days, 21 meals, 31 needs), while full-week price remains UNKNOWN.
Exact-SHA Lenta API-35 audit [#50877485981](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50877485981)
passed with 31 needs / 41 requests / 151 candidates / 86 exact prices across
26 needs / 34 count-volume pack-price candidates across 7 ingredients / 15
weighed offers. Additional searches did not improve coverage: `bell_pepper`,
`cod`, `salmon` have zero accepted candidates; `egg`, `oil` remain unconverted
unit packs. Artifact #17472155522 has SHA-256
`39c410468edee48b6197bb82f2e0e103b99a30f0c48f8418df625248e59e0f9b`.
VkusVill public search failed closed with `PUBLIC_SEARCH_UNAVAILABLE` and zero
SKU references; this is separate from the successful Lenta adapter.

Production-week chain-price and 356 ₽ partial-budget cross-check
[#50879623187](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50879623187)
passed. Official Magnit pages yielded 30 verified exact gram-priced offers;
four count/volume pack observations and three unverified pages were excluded.
The actual week has 27/31 priced needs and known subtotal **735,860 kopeks
(7,358.60 ₽)**; full-week total is UNKNOWN. At 356 ₽, the audit selected 7
products for **34,593 kopeks (345.93 ₽)** and left 25/31 needs uncovered.
This does not claim complete-week affordability or nutrition adequacy. Artifact
[#17471987024](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50879623187/artifacts/17471987024),
SHA-256 `edcaf05f4f0ff8560a6b065f3fdac3bd3df034747ab002b7e4321d486483a08c`.
M4/MVP remain OPEN.

Previous next-action complete: the selected-store path now has a real two-chain
adapter → DataStore → optimizer live audit below. Keep missing prices, unit
conversions, stock and full-week affordability UNKNOWN until directly supported.

Exact mixed-store Android audit [#50889683545](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50889683545)
passed on API 35 at code/test SHA `33590f40c47db10f1f08bfe608e42eeb0307d63c`.
It fetched real production adapter observations from both retailers, persisted
110 offers through DataStore, reloaded them through a new `ProfileStore`, and
ran the real multi-store optimizer. Lenta returned 86 offers across 26 needs;
Magnit returned 24 across 24 needs. Both stores were selected; the week quote
covered 29/31 needs with a known subtotal of **693,169 kopeks (6,931.69 ₽)**.
`egg` and `oil` remain unknown. The source-exclusive pair selected one item from
each chain. Artifact [#17477580291](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50889683545/artifacts/17477580291),
SHA-256 `d8579079a9165767215de3e017955892476aca3eddbaf5337b49e3222c8c497e`.
M4/MVP remain OPEN: product composition/manufacturer/allergen-label capture,
independent offer/equivalence review, full-week purchase total and physical
device QA are not established.

Next: inspect exact existing retailer source fields for composition, producer
identity and allergen declarations; add only fields the public page/API
actually exposes and preserve UNKNOWN otherwise. Do not retry modeled egg/oil
conversion as exact evidence or call the partial quote affordable.

## Historical continuation · verified weighted Lenta integration · 2026-12-16

Code/test SHA [`3f22c13017614200b20c1f4cc525ca6ab0090837`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/3f22c13017614200b20c1f4cc525ca6ab0090837)
is on PR #3 branch `m4/integrated-retail-20261022`. Exact Android CI
[#49724674741](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741)
passed static/JVM, debug APK, **157/157 instrumentation tests**, and **31/31
ADB force-stop/cold-relaunch steps** in API 35 emulator. Screenshots artifact
[#16967370270](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741/artifacts/16967370270),
SHA-256 `c8333f58480eb7cbb18a693a0384e37a9da82ab015d9c5b8845602fb5040647d`;
M5 proof [#16967395591](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741/artifacts/16967395591),
SHA-256 `67b952d94b8d7d18d00724fde1e1e94b4e7eb7e418176e5054918fe7404829b7`.
Both are emulator-only; physical-device QA remains open. M6 update/profile restore
passed on the same SHA in [#49724674730](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674730)
using a disposable CI signer, not a distribution APK.

Public search audit [#49727316024](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727316024)
passed all 37 anonymous queries and found 789 unique SKU references (897 visible
references). Artifact [#16966744232](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727316024/artifacts/16966744232),
SHA-256 `e42f53456a634997971568c70ed24d968492c3dab8ef5c97b9ec4dbd0843b352`.
This is discovery only: zero verified address prices, package labels, or
ingredient-to-SKU equivalences.

Prior Lenta production audit [#49716854398](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49716854398)
on `bfabd2b7` covers eight planner needs with 27 candidates / 18 exact-price
offers, four weighed. M4 production week
[#49724674804](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674804)
remains 7 days / 21 meals / 31 needs, full-week cost UNKNOWN. M4/MVP remain
OPEN; do not treat search references as product, price, stock or safety proof.
Exact-SHA live Android audit [#49727977533](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727977533)
passed on `3f22c130`: at alias 704 it issued 8 searches, parsed 27 candidates,
and returned 18 exact-price offers, including the same four weighed offers.
This run verified the corrected test/build on current code but still samples
eight ingredients. Its artifact is
[#16967790091](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727977533/artifacts/16967790091),
SHA-256 `e157c9e7160f237719dd439a9fc2cc6ba0c5704a95dbbddd24952cddfdded211`.
The live result remains a subset, not full-week affordability evidence.

The passed live test at `3f22c130` sampled 8 needs (`take(8)`). Commit
`2ebb20ab` expands it to every distinct production-week ingredient and emits
missing-offer IDs. The M4 week gate `#49729469138`, public search
`#49729469121` and M6 update/profile restore `#49729469133` passed. Same-SHA
Android CI rerun `#49729469120` passed: `OK (157 tests)`, instrumentation
code `-1`, M5 force-stop/cold relaunch 31/31. Its first attempt had one UI
timeout while switching stores; it did not reproduce on rerun, but the first
timeout's cause is not established. Full live audit is running. Then connect
only verified exact SKU/package prices to the week optimizer; missing offers
must remain UNKNOWN. The full-week live audit `#49736427398` completed all 31
queries but exposed false matches in the 114 price-shaped results. Live data
acceptance is FAIL. Commit `ec2bcffc` applies the fail-closed matcher; exact
Android CI `#50313814598` passed 157/157 plus M5 31/31. Its exact-SHA live
rerun `#50317905758` failed before observations because Lenta did not answer
all requests. The in-progress follow-up adds bounded retries for transient
transport failures and query-progress diagnostics; next action is Android CI,
serial full live Lenta rerun, then serial M6 update/restore. Do not use raw
price-shaped counts as verified offers.

## Historical implementation/debug record · M4 weighted Lenta sale quanta · 2026-12-16

Implementation SHA [`972372bd1b696a1b304164a540660a7958c00e6a`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/972372bd1b696a1b304164a540660a7958c00e6a),
with compile correction [`c78dab3b8dc0f86a040a839ffee08bb8a4eb851e`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/c78dab3b8dc0f86a040a839ffee08bb8a4eb851e)
on remote branch `codex/lenta-weight-quanta-20261216`. Exact CI
[#49714526795](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49714526795)
failed to compile: Kotlin cannot smart-cast nullable public properties declared
in another module. The correction captures their values locally. The next CI
[#49715267905](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49715267905)
compiled production app and domain tests, then failed compiling the new UI test
because it lacked the import for `RetailerOfferMassEvidence`. That import is
fixed in [`641901f6af40e433cf4f12787424a1424c4b4131`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/641901f6af40e433cf4f12787424a1424c4b4131);
this third SHA still needs exact CI and emulator verification. It extends the production Lenta
read-only adapter from fixed packs to verified weighted sale quanta: detail
records must match the exact searched SKU and selected branch; `weightGrams`,
`saleLimit.min/max/step`, stock and per-kg price are reconciled with the
visible price; card-only prices use regular price. The model carries sale
bounds through persistence, basket math, quote optimizers and the app screen.
The UI calls these `× N г`, not packages. Authored tests cover step-as-quanta,
min/max, regular-price fallback, branch identity, remainders, persistence,
adapter rejection and the actual Products screen. No test ran on the failed
SHA. Local Gradle/Android SDK are unavailable; use GitHub Actions.

The official `tools/list` description now confirms `stock` and
`saleLimit.min/max/step` are cart quantity quanta for weighed goods. The
adapter clamps max to `min(stock, saleLimit.max)` before applying `step`; no
gram interpretation is made.

M4 public price gate [#49714532101](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49714532101)
passed on the implementation tree at `80ac69ff`: production Kotlin export
remains 7 days / 21 meals / 31 shopping needs. It does not compile the Android
app or use Lenta details; whole-week cost and affordability remain UNKNOWN.

**Next:** rerun the opt-in live Lenta Android audit on `f6802127`; inspect the
current Android UI run. Standard Android CI's static/JVM/APK/M2/M3 steps have
passed on `a7f92480`; emulator UI is running. The opt-in live run
[#49715960894](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49715960894)
reached Android test compilation but failed on the same cross-module nullable
smart-cast pattern in its live audit assertion. That assertion now binds local
values in [`f68021271ccc4e3630b153f91b706e800121d0b8`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f68021271ccc4e3630b153f91b706e800121d0b8).
Rerun the opt-in live audit on that SHA, inspect emulator UI/test artifacts and
live weighted offers, then fix failures before marking this slice PASS. M4/MVP
remain OPEN.

## 2026-12-16 · exact-SHA Lenta matcher + Android E2E PASS

Code/test SHA [`a1adfec9436ec3fbe8c22249b0895ad7082253b0`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a1adfec9436ec3fbe8c22249b0895ad7082253b0)
is pushed to `m4/integrated-retail-20261022`, draft PR #3. Exact Android CI
[#49707897500](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500)
passed JVM/static + debug APK, **152/152 instrumentation tests**, and M5
**31/31 emulator force-stop/cold-relaunch steps**. M5 evidence
[#16960565122](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500/artifacts/16960565122),
SHA-256 `87899e7e8e9e845b69973ba184e78672b5dd7f2fa136d27f3daab35e9328718b`;
UI screenshot artifact [#16960200290](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500/artifacts/16960200290),
SHA-256 `dcaffdd705b4a279dc0abc2daf6b86b36341f18ad1e61dec2b9203543428f8b5`.
Emulator-only, not physical-device QA. M6 installed-update/profile restore
passed [#49707897641](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897641).

Live production Lenta Android audit [#49707913549](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707913549)
passed on API 35 at selected public alias `704` in Saint Petersburg: 8 real
planner needs, **27 candidates / 14 exact named-mass-price package offers**.
Processed banana, broccoli puree/mix and pepper bruschetta are excluded from
ingredient price offers. M4 week/price gate
[#49707897631](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897631)
passed and produced 7 days / 21 meals / 31 needs. Whole-week price and budget
affordability remain UNKNOWN because only a subset of needs have current exact
package offers.

Historical next-task note (superseded by the verified implementation above): use the official `storefront_product_details` fields
(`isWeight`, `weightGrams`, `pricePerKgRegular`, `saleLimit`) for weighed fruit
and vegetables. Alias-704 Gala apples are 700 g per base quantity quantum at
119.99 ₽/kg regular; `saleLimit` min/max/step are quantity quanta, not grams,
and the public cart schema says price is per `weightGrams` quantum. One 700 g
quantum is 83.99 ₽. This was implemented and its exact Android CI passed at
`3f22c130`; current follow-up work expands the live audit to all unique weekly
ingredients. M4/MVP remain OPEN; no public signed release or physical-device
test is claimed.

## Historical record · exact-SHA CI blocker and correction · 2026-12-16

Official Lenta MCP integration commit [`5dcb328f12c0088835521bcb2ce3523576322f49`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/5dcb328f12c0088835521bcb2ce3523576322f49)
was pushed to `m4/integrated-retail-20261022`. Exact Android CI
[#49687383504](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49687383504)
and unsigned packaging [#49687383581](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49687383581)
both FAILED at Kotlin compilation: public composables/store APIs exposed internal
Lenta DTOs, and the Lenta offer conversion was invoked as the VkusVill extension.
The first opt-in live Android run [#49687458794](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49687458794)
failed at the same compile step before reaching the retailer request. The source
visibility and converter call have now been corrected; they are not
accepted until exact-code verification. Follow-up Android
CI [#49688333032](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49688333032)
confirmed the production APK compiled, then failed compiling the new
instrumented test fixture because its fake MCP JSON helper had one extra
closing brace. Opt-in live run [#49688378541](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49688378541)
stopped at that same test compilation step before querying the MCP. The brace
was corrected. The next live run [#49689439963](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49689439963)
was marked success by Actions but its log showed JUnit `initializationError`:
the test method returned `Log.i`'s integer instead of `Unit`, so the MCP request
never ran. Exact SHA `83dfe90d` then ran the query and passed JUnit, exposing the
incorrect result-code assumption and flavored-oats matcher defect above. The
gate and matcher fixes were verified on SHA `8b059a99`; see the latest checkpoint.

The exact M4 offline price gate [#49687383518](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49687383518)
passed; it does not compile or exercise the Android connector. The independent
public VkusVill full scan [#49687383410](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49687383410)
failed closed at `PUBLIC_SEARCH_UNAVAILABLE`; the successful policy/parser tests
were 15/15 and no direct-site block was bypassed. Next: finish the running
Android UI smoke, then broaden live Lenta validation to a small real production
week subset, preserving UNKNOWN offers and budget results. M4/MVP remain OPEN.

## 2026-12-16 · parser hardening on exact SHA `add74f51`

Current checkout `codex/foodplan-store-e2e-4e83` is based on
`origin/m4/integrated-retail-20261022` at
[`add74f5187d3d7a4efe6d4ef7838b60b58bc708c`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/add74f5187d3d7a4efe6d4ef7838b60b58bc708c);
the older dirty checkout is preserved. Per owner direction, environment failures
must trigger another authorized route, not a stop or a policy bypass.

The existing registered M4 manual workflow now has an opt-in Android Emulator
job. It invokes production `VkusvillPublicSearchAdapter`
against real public pages and reads only robots-permitted `/search/?q=...` and
`robots.txt`, uses the adapter's minimum crawl delay, asserts a typed
exact-mass/visible per-item quote, records candidate metadata without HTML, and
is excluded from ordinary CI. A standalone new workflow could not be dispatched
because GitHub had not registered it from the default branch (API 404); reusing
the existing workflow avoids touching `main`. First attempt
[#49678856616](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49678856616)
passed the regular M4 search checks but the Android harness stopped before
compilation: the emulator action executes script lines in separate shells, so
the relative `cd android` did not persist. The job now uses absolute Gradle/APK
paths and captures instrumentation plus logcat status in one shell command.
Exact SHA `89b4d1c8` live adapter run [#49679436849](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49679436849)
passed: Android API 35 emulator; **1/1 instrumentation test**; 2/2 chicken/oat
searches complete, **13 cards / 11 exact per-item-price + named-mass offers**.
The test asserts availability is UNKNOWN. Artifact
[#16945706017](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49679436849/artifacts/16945706017),
digest `5f1cf4f5e593d8e7eb02b8e62159e8ef949a91cac6937a56c83e4f5a6cc694ff`.
The `89b4d1c8` standard Android CI run was canceled during UI smoke when the
follow-up commit was pushed; its static/JVM + debug APK job had passed. Current
Android CI [#49681556796](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49681556796)
passed static/JVM + debug APK, **143/143 Android instrumentation tests**, and
**31/31 emulator force-stop/cold-relaunch steps**. M5 evidence artifact
[#16948401238](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49681556796/artifacts/16948401238),
ZIP SHA-256 `56cb6a28245110d4c9873be28741936380657465b3cf5242e738286ae7c0953f`;
actual UI screenshot artifact
[#16948685008](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49681556796/artifacts/16948685008),
ZIP SHA-256 `4d69d74d7bcbe02adfa6b329346c4cd0bb2cc341efb0f3114409037e1bb16394`.
Emulator only, no physical-device claim. Detailed parser boundaries:
[`M4_VKUSVILL_ANDROID_LIVE_ADAPTER_20261216_89B4D1C8.md`](docs/qa/M4_VKUSVILL_ANDROID_LIVE_ADAPTER_20261216_89B4D1C8.md).

The live Magnit workflow [#49676884913](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49676884913)
passed on base SHA `5f227c26`: 35/35 official pages yielded public price
observations. Production week coverage remains 28/31 exact mass-pack rows with
28-line known subtotal **8,054.58 ₽**, already over the 356 ₽ fixture budget;
banana, egg, and oil unit conversions remain unknown. A research-model partial
range is **8,402.29 ₽**, explicitly not a full total. `full_week_total_kopeks`
remains null. The 356 ₽ optimizer chose seven items for 345.93 ₽ and left 25/31
needs uncovered, so this is not a complete or nutritionally adequate week. It
does not verify checkout price, local stock, labels, or allergy clearance.
Artifact [#16944368233](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49676884913/artifacts/16944368233),
digest `a0c6b3618b5070eb3d8ba2adaa50ad45a2421c7404668de69b690a59e31c7ad5`.

The 37-category public VkusVill candidate scan found 897 links, but it does not
prove package identity or price. Perekrestok/5ka/Lenta direct checks returned
403 in this environment. 5ka's public user agreement prohibits automated
scripts that alter/accelerate site use. These sources are not treated as
approved for direct website scraping, and no access controls are bypassed.
Lenta's separately published official MCP storefront is described below. Next: advance the production
parser's verified candidate-to-basket path while independently closing eligible
exact package and unit-conversion gaps. M4 remains OPEN; do not resume recipe
catalog expansion.

**Parser hardening PASS:** live VkusVill output exposed that the generic oats
alias accepted crunchy honey cereal as an indicative plain-oats price. The price
matcher now rejects honey/sugar/chocolate/nut/fruit and crunchy prepared variants
while keeping them visible as candidates. JVM and Android fixture tests were
added. Exact SHA `add74f51` live run [#49681572419](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49681572419)
passed **1/1 instrumentation**, two searches, 13 candidates and **10 valid
package offers** (one less than the prior unsafe output). Artifact
[#16947046705](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49681572419/artifacts/16947046705),
digest `e2996c135638ed79ddcd71fb5d08f90ced7f1ff2b6d4e07f2c8945c85070f79b`.
The live workflow's read-only policy tests passed. Standard Android CI
[#49681556796](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49681556796)
passed **143/143 instrumentation** and **31/31 cold-relaunch steps** on the
emulator. Detailed QA:
[`M4_VKUSVILL_ANDROID_LIVE_ADAPTER_20261216_89B4D1C8.md`](docs/qa/M4_VKUSVILL_ANDROID_LIVE_ADAPTER_20261216_89B4D1C8.md).

## 2026-12-16 · add a public Russian-store source through the retailer's MCP

Direct research and live read-only protocol discovery confirmed Lenta Tech's
official `https://mcp.lenta.com/mcp` exposes a public storefront directory,
public-address resolution, and product search scoped to the returned `aliasId`.
Its first-party announcement and tool schemas explicitly describe current price,
pack, stock, loyalty-card price type, and product details. A sample Saint
Petersburg public shop code `0704` resolved to `aliasId=704`; product search
returned exact named packs, visible current/regular prices and stock counts.
This verifies the source interface only, not the FoodPlan app integration or a
complete basket.

The app now has a read-only Android connector and a branch picker in Products
settings. Users choose a public store address from the retailer directory; the
app resolves the selected store, calls only `storefront_products_search`, and
stores quotes tied to that branch ID. Changing branch or city clears those
quotes. It never uses a home address, user profile, cart-link tool, token, or
raw response archive. Fixed-pack offers require the title's mass to agree with
the MCP `package` field. A card-only price is conservatively replaced with the
regular price; exact stock counts become branch-time availability and are not
checkout guarantees.

**Acceptance pending exact SHA:** deterministic Android adapter fixtures cover
pricing type, branch identity, package mismatch, processed-food mismatches,
incomplete requests and store resolution. UI and DataStore tests cover Products
integration and branch-scoped persistence. The registered manual workflow now
has `lenta_mcp_live=true` for a production-code Android emulator query. Run
static/JVM + debug APK + normal UI smoke on the exact pushed commit, then run
that live emulator check and independently record its parsed-only artifact.
M4 stays OPEN until these pass; M4/MVP also remain OPEN for complete weekly
coverage and other documented blockers.

## 2026-12-15 · previous fully verified checkpoint

Последняя ревизия: 15.12.2026. Cloud checkout `codex/foodplan-store-e2e-4e83`
отслеживает `origin/m4/integrated-retail-20261022`, draft PR #3. Последний
полностью проверенный кодовый SHA
[`11601f59b67bb75b83f84fba745d000aa18ed349`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/11601f59b67bb75b83f84fba745d000aa18ed349).

Точный Android CI [#49669712428](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428)
успешен: static/JVM, debug APK, **142/142 Android instrumentation tests**, **31/31 M5
force-stop/cold-relaunch steps** на эмуляторе. M5 evidence
[#16942223652](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428/artifacts/16942223652),
ZIP SHA-256 `1f29f5a97fac0ca7ff441182d73d5cb3e07b92d4bc7ffc30ec1e6cb7f00fcfc7`;
UI screenshots [#16941783112](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428/artifacts/16941783112),
ZIP SHA-256 `a1d44a8849767c5d9667945b6bd31fb6b76a31924a728f4699ea582550952905`.
Это эмулятор, не физический телефон. M4 PR gate [#49669712429](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712429)
успешен офлайн; живые страницы магазина PR guard не читал. M6 update/profile restore
на эмуляторе прошёл в [#49669712376](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712376),
одноразовый signer, APK остаётся unsigned/non-installable; физический update и release signing открыты.

На текущем exact run M2 documentary methods **150/150 PASS**, raw K/P/F/C **150/150 PASS**,
cooked-component audit **9 records**. M3 export остаётся 7 days / 21 meals / 31 ingredient needs,
price status UNKNOWN (aggregation only). M2 yield/cooked nutrition, nutritional adequacy и
exact-SKU label/traces остаются OPEN. M3 audit schema distinguishes `NOT_EVALUATED`
M2 subchecks from zero whole-dish yield coverage; this schema regression passed in M4
[#49511493664](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493664).

TDD RED на test-only SHA `ca0d09b105d2cc3f2546087c66ed16489b7b3672`
[#49141298644](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49141298644)
зафиксировал единственный UI провал: `3 уп. по 240 г` не сообщало число банок
и массу слитого нута. На `10c90e57` UI теперь показывает количество банок,
слитые граммы, стоимость и остаток; склонение для 1, 2, 5, 11 и 21 проверено.

На SHA `10c90e57` M4 PR gate [#49143951651](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951651)
прошёл offline checks; публичные страницы пропущены PR guard. Последний
ручной M4 live run #49100302403 на `72eff237` прочитал **35/35** официальных
Magnit страниц: точные массовые фасовки для **28/31** потребностей, известная
сумма **7 847,58 ₽**, полная стоимость UNKNOWN. Модельный ориентир 8 193,07 ₽
не является подтверждённой стоимостью покупки. При бюджете 356 ₽ выбраны
7 товаров за 344,93 ₽, 25 потребностей не покрыты. Количество яиц C1 и масла
из рецептурных граммов остаётся UNKNOWN.

M2 source recheck на `a08adb99` зафиксировал текущие карточки ВкусВилл для
овсяных хлопьев, яиц и гречки; карточки объединяют нескольких поставщиков и
не устанавливают, кто изготовил конкретную упаковку. Карточка Магнита и
производитель Mistral также не разрешили EAN/пищевое расхождение или
маркировку следов. Точные этикетки/следы, whole-dish yield/cooked nutrition и
adequacy остаются OPEN. M6
[#49143951637](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951637)
прошёл на эмуляторе для обновления и восстановления профиля с одноразовой
CI-подписью; artifact
[#16689003251](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951637/artifacts/16689003251)
явно unsigned/non-installable. Physical device, production signing и MVP
пока не подтверждены.

## Активный приоритет разработки — функциональный MVP

Массовое наполнение каталога приостановлено. Ниже зафиксировано фактическое
состояние M1–M8 с учётом текущего проверенного baseline SHA
`070628f06fb993b2aab7a29311936ed98cbbbc5f`; незавершённые локальные UI/key
изменения ниже остаются pending до exact-SHA Android CI. Исторические ссылки
сохраняют SHA своих исходных проверок.

| Этап | Фактический статус | Следующая проверяемая работа |
|---|---|---|
| M1 — аудит архитектуры и функций | Compose UI → DataStore → planner → shopping path связан; exact SHA `11601f59`, 142/142 instrumentation tests и M5 process-death flow 31/31 на emulator. | Поддерживать аудит в актуальном состоянии. |
| M2 — единая модель пищевого портрета | Production Settings → DataStore → planner E2E подтверждено; строгий запрет побеждает конфликтующее предпочтение. Документарные методы и сырой пересчёт К/Б/Ж/У проверены для 150/150 рецептов; отдельно пересчитаны 9 приготовленных компонентов. По выходам готового блюда имеется 28 компонентных факторов для 21/150 рецептов. Карточки Magnit/VkusVill и источники Mistral перепроверены, но это не фактические упаковки; гречка различается 335/351 ккал на 100 г, EAN Magnit отсутствует. | Полные факторы выхода/КБЖУ готового блюда, nutritional adequacy и exact-package allergen/trace labels остаются UNKNOWN. Число `0/150` относится только к полной количественной yield-покрытости блюда; это не количество документарных проверок и не требование физически приготовить 150 блюд. |
| M3 — кухня, магазины, продукты, запасы и финансы | Кухня, магазины, произвольный бюджет, пользовательские цены, pantry и покупки связаны с planner/shopping; production UI counterfactuals проходят. Live 356 ₽ audit selected 7 products for 345.93 ₽ and left 25/31 needs uncovered; full-week cost and dietary adequacy UNKNOWN. | Keep 356 ₽ result labeled as a partial basket; full-week price coverage and nutritional adequacy remain unknown. |
| M4 — единый движок персонального планирования | `33590f40` passed real Android adapter → DataStore → multi-store optimizer with 86 Lenta + 24 Magnit offers retained as 110/110, 29/31 needs covered, both stores selected, known subtotal 6,931.69 ₽. `egg`/`oil` remain unknown purchase units. Product composition/manufacturer/allergen evidence and independent offer/equivalence review are open. | Inspect current retailer fields for source-backed composition, producer and allergen declarations; retain UNKNOWN for fields absent from the source. |
| M5 — недельное меню и список покупок | Exact run #49669712428: 142/142 Android instrumentation tests and OS force-stop/cold-relaunch 31/31; real UI screenshots and M5 evidence artifacts published. | Физический телефон, полная стоимость и nutritional adequacy не подтверждены. |
| M6 — изменение плана и адаптация | Replace, portions, batch-cook, feedback and safe profile restore integrated; run #49669712376 confirmed installed update and profile restore on emulator with disposable signer; artifact #16941009309 remains unsigned/non-installable. | Production signing and physical-device update are not verified; artifact unsigned/non-installable. |
| M7 — интеграция пользовательского интерфейса | Production UI покрывает onboarding, профили A–E, строгие ограничения/исключения и fail-closed аллергию, цены/магазины, замену, batch cooking, pantry и saved-week recovery. | Текущие SKU allergen/trace evidence не позволяют обещать allergy-safe товар; physical-device UI не тестировался. |
| M8 — сквозная проверка и MVP | Functional MVP/release remains OPEN: M2 nutrition/safety evidence, UNKNOWN full-week purchase total, physical-device checks and production signing. Static/JVM, debug APK, 162/162 instrumentation tests, API 35 emulator UI smoke and 31/31 cold relaunches passed at `76cd4aab`; exact live mixed-store persistence/optimizer audit passed at `33590f40`. | Continue source evidence integration and real UI checks while keeping full-week cost, product safety labels, physical-device checks and signing open. |

## Проверенные сквозные изменения

На exact code/test SHA `1f53480213960528dcb8c53efbc4722ce4f9d0c6` Android-эмуляторный OS force-stop → новый PID → UI/DataStore подтверждает, что предупреждение о 1 571 г просроченной говядины и нужная покупка восстанавливаются после перезапуска. Пригодный продукт при этом не требует новой покупки. На `491e31a4` production onboarding впервые сохраняет рассчитанную неделю: **#49076683368** сначала выявил отсутствие сохранения до пользовательской правки; после исправления CI **#49078301306** прошёл 133/133 UI tests, 17/17 M5 cold-relaunch steps и ID-for-ID проверку первой недели. Новый first-week cold restart закрыт exact run #49086645854; полный скан покупок подтвердил 32 позиции. Профиль A Gauntlet: [profile A + initial week](docs/qa/GAUNTLET_20261213_PROFILE_A_INITIAL_WEEK_491E31A4.md); истёкшие запасы: [expired-stock cold-relaunch](docs/qa/GAUNTLET_20261213_EXPIRED_STOCK_COLD_RESTART_1F534802.md). Более ранний expiry UI контрфакт описан в [expiry UI Gauntlet](docs/qa/GAUNTLET_20261213_EXPIRY_UI_5182912.md).

На SHA d6f0369 production Settings UI → DataStore → planner E2E изменяет недельный результат по гибким предпочтениям и личной белковой цели, при этом строго исключённый лосось не попадает в меню, даже если пользователь отметил его любимым.

На SHA 0fb0c50 production shopping UI → DataStore → BudgetWeekRefiner E2E сохраняет scoped ручную цену, пересчитывает покупки, меняет хотя бы одно незакреплённое блюдо, сохраняет pin и снижает известную корзину. Цена задана только синтетической тестовой фикстурой; live retailer price от этого не подтверждается.

На SHA 4e83e75 production store selection UI → DataStore → MultiStoreBasketOptimizer E2E добавляет второй магазин, назначает покупки по цене именно выбранной сети, меняет видимую цену chicken и сохраняет всю закреплённую неделю. Цена синтетическая; ассортимент, SKU и актуальные магазинные цены не подтверждаются.

На code/test SHA 2f3a3e7 profile E production Settings → DataStore → planner → shopping E2E добавляет три продукта, уменьшает только покупки и сохраняет все рецепты выбранной недели. Android CI #49058564901 прошёл **131/131**; M5 force-stop/cold-relaunch **16/16** на эмуляторе. Цены в профиле не подтверждаются этим тестом.

## Предыдущее завершённое изменение · явный срок холодильного хранения

На SHA `358815f` `RecipeStorageGuidance.refrigeratorDays` ограничен 1–4 днями и отображается в тексте инструкции; TDD тест обнаружил отсутствие срока до исправления. Каталог пока использует общее значение 4 дня во всех рецептах; персональная пригодность заморозки, объём хранения и качество разогрева остаются OPEN.

## Предыдущее завершённое изменение · безопасная подсказка остатков

Для code/test SHA `14181ec` инструкция остатков больше не требует разогревать каждое блюдо: цель 74 °C указана только для подачи горячим. Тест сначала воспроизвёл старую ошибку, затем прошёл с обновлённым текстом. Хранение ограничено профилем: до 1 дня без холодильника, до 4 дней с холодильником, до 7 дней при наличии холодильника и морозильника. Это общая safety guidance, а не проверка заморозки конкретного рецепта.

**Следующая конкретная задача:** продолжить безопасное сопоставление ингредиентов без exact цены (`bell_pepper`, `cod`, `egg`, `oil`, `salmon`) и выяснить, можно ли получить допустимые публичные данные для них. Не принимать похожий SKU без доказательства эквивалентности; не обходить robots/401 и сохранять UNKNOWN для неполных предложений.

Exact current workflow links, artifacts and blockers: Android CI [#49669712428](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428), M4 offline gate [#49669712429](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712429), M6 installed update [#49669712376](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712376), and [VkusVill parser evidence](docs/qa/M4_VKUSVILL_ROBOTS_GATE_20261215.md). Existing source reviews: [profile E Gauntlet](docs/qa/GAUNTLET_20261213_PROFILE_E_PANTRY_2F3A3E7.md), [M4 public price check](docs/qa/M4_PUBLIC_WEEK_PRICE_CHECK_20261213_72EFF237.md), [M2 yield coverage review](docs/qa/M2_FINISHED_YIELD_FACTOR_COVERAGE_REVIEW_20261213_72EFF237.md), [VkusVill card recheck](docs/qa/M2_CURRENT_RETAIL_CARD_RECHECK_20261213_A08ADB99.md), [Magnit card recheck](docs/qa/M2_MAGNIT_CARD_LABEL_RECHECK_20261213_CA0D09B1.md), and [functional audit](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261213.md). Historical M0–M6 records below are unchanged.

## Историческая последовательность M0 → M6 — статус на предыдущем SHA

| Этап | Текущее подтверждение | Что остаётся открытым |
|---|---|---|
| M0: проект, контракт, CI | На `fc8c549` точный Android CI успешно собрал JVM/APK; локально Python 226/226, M0 static audit и no-runtime-AI audit PASS. | Нет локального Gradle; CI подтверждает сборку. Прочие продуктовые критерии остаются по этапам ниже. |
| M1: профиль и предпочтения | На точном SHA UI suite **88/88**, 0 пропусков и сбоев на API 35 emulator. | Физический Android не проверен. |
| M2: рецепты и пищевые данные | Documentary methods **150/150**, raw K/P/F/C **150/150** (36 ingredient IDs), cooked-component audit **9 records**; tofu label evidence исторически corroborated, но current traces UNKNOWN. | FULL M2 OPEN: применимость whole-dish yield/cooked nutrition и retention остаётся UNKNOWN; exact-SKU composition/traces неполны. |
| M3: недельный план и бюджет | Реальный production export: **7 days / 21 meals / 31 ingredients**, `PASS_AGGREGATION_ONLY`. | Individual adequacy и доступность полноценной недели по бюджету не установлены; цены в этом export UNKNOWN. |
| M4: публичные цены и единицы | Свежий manual live run на docs-only HEAD `0a95a85` [#47919253312](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47919253312): **35/35 pages** с подтверждёнными ценами; actual week **28/31** точных единиц, известная сумма **7,807.96 ₽**. | Банан/яйца/масло и полный недельный итог остаются UNKNOWN; [отчёт](docs/qa/M4_PUBLIC_WEEK_PRICE_CHECK_20261207_0A95A85.md). |
| M5: Android smoke и сохранение | На `fc8c549`: Android UI **88/88** и OS-level force-stop/cold relaunch **8/8** на эмуляторе [evidence #16104065908](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403447/artifacts/16104065908). | Физическое Android устройство не тестировалось. |
| M6: обновление и релиз | На эмуляторе установленное приложение обновлено с public `main` versionCode **8→9**, синтетический профиль восстановлен. | Подпись одноразовая. Signed workflow отсутствует в `origin/main`, а Actions secrets list недоступен этой сессии (HTTP 403); постоянная подпись и публичный релиз BLOCKED. |

На прежнем срезе первый открытый критерий был M2 full acceptance; это не является текущим порядком разработки. Tofu source screen: [M2_MAGNIT_TOFU_SKU_LABEL_SCREEN_20261207.md](docs/qa/M2_MAGNIT_TOFU_SKU_LABEL_SCREEN_20261207.md); это historical package evidence, не current-label clearance. Общий Android APK пока debug QA build.

## Текущее рабочее решение и антизацикливание

- Текущие exact-SHA результаты и границы записаны в [Gauntlet `fc8c549`](docs/qa/GAUNTLET_20261207_FC8C549.md). Exact CI #47915403447 дал JVM/APK PASS, Android UI 88/88, M5 8/8; M4 #47915403555 был offline-only; M6 #47915403504 прошёл emulator update/profile restore с одноразовой подписью.
- Latest M4 live evidence is [run #47919253312](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47919253312), on documentation-only HEAD `0a95a85`: 35/35 pages, 28/31 exact conversions, 7,807.96 ₽ known subtotal, 8,143.45 ₽ modeled partial amount, full total UNKNOWN. See [fresh report](docs/qa/M4_PUBLIC_WEEK_PRICE_CHECK_20261207_0A95A85.md).
- Exact SKU tofu historical label evidence is retained at [source screen](docs/qa/M2_MAGNIT_TOFU_SKU_LABEL_SCREEN_20261207.md). Current traces remain UNKNOWN; do not repeat lookups for this tofu SKU without new current-package evidence.
- M3 partial-basket audit and M4 fresh public-page capture now pass on the latest run; full affordability is still OPEN because 24 needs were uncovered at 356 ₽ and the current known subtotal for the whole week is 7,807.96 ₽. Next, continue only where new applicable primary evidence can resolve an existing M2/M4 gap or another accepted M0–M6 user-flow criterion. Keep adequacy and unknown purchase units UNKNOWN.
- Do not repeat CI on an unchanged SHA. After at most three focused attempts at one external blocker, document the reason and continue an independent task. Do not invent prices, yield factors, nutrition data or package sizes.

## Протокол каждого последующего цикла

1. Читать этот файл, дорожную карту и последний проверенный SHA.
2. Выбрать ближайший незакрытый проверяемый пункт в утверждённом этапе.
3. Не раздувать scope; выполнять только недостающую реализацию.
4. Запустить подходящий тест, собрать независимые доказательства, исправить при FAIL, не более 3 попыток одной проблемы.
5. Обновить этот файл точным SHA, ссылками на артефакты и остаточным блокером.
6. При полном PASS сразу перейти к следующему M. При BLOCKED перейти к независимой задаче, сохранив этап открытым.

## Критерии приёмки M2

1. Ровно 150 индивидуальных рецептов, не комбинаторные прототипы: PASS.
2. Оригинальный источник для каждого необходимого сырьевого нутриента: PASS по reference 37/37, но это не подтверждение готового блюда.
3. Независимый опубликованный источник технологии каждого блюда: 150/150 DOCUMENTARY_REVIEWED; локальный exact-source audit на 8f5c105, 0 pending / 0 invalid: docs/qa/evidence/gauntlet-20261207-8f5c105/m2-documentary-audit.json. Это документарное покрытие, не доказательство выхода всего блюда.
4. Независимый пересчёт сырого K/P/F/C: 150/150 на source SHA 8f5c105, 36 ingredient IDs / 37 pinned sources; см. docs/qa/evidence/gauntlet-20261207-8f5c105/m2-raw-nutrition-audit.json. Компонентная cooked nutrition проверена для 9 ограниченных компонентов локальным exact-SHA audit; см. docs/qa/evidence/gauntlet-20261207-8f5c105/m2-cooked-component-audit.json. Flank, braised beef и baked-potato estimates остаются ограниченными компонентными результатами; они не устанавливают full-dish yield/nutrition или общий retention factor. Неизвестное остаётся UNKNOWN. Физически готовить все 150 блюд не требуется.
5. Известные аллергенные ограничения ингредиентов обязательны. Этикетки конкретного SKU проверяются отдельно; UNKNOWN не является доказательством безопасности. SKU label/traces coverage остаётся OPEN.
6. Documentary methods, authored-recipe/method fingerprints и независимые калькуляции должны проверяться воспроизводимо. M2 overall остаётся OPEN по недоказанным whole-dish yield/nutrition and specific SKU label/traces; две внешние рецензии и физическая готовка каждого блюда не требуются.

## Журнал продуктовых решений и пострелизной очереди · 2026-10-22

**Событие:** пользователь уточнил, что проблема вкусового теста относится
к **25 примерам блюд**, а не к обязательной иллюстрации каждого типа диеты;
в текущем списке много непривычной ресторанной еды. Также требуется крупно
показывать **количество покупаемых упаковок/штук**, а не граммы, и не выводить
«съедобную часть куриного яйца». Обычное закрытие/открытие приложения
**сохраняет список по наблюдению пользователя**.

**Что сделано:** создан корневой [CONTEXT.md](CONTEXT.md) с сохранёнными
пользовательскими решениями, [docs/POST_RELEASE_BACKLOG.md](docs/POST_RELEASE_BACKLOG.md)
с задачами P0-TASTE-01/02, P0-HOME-01, P0-PACKS-01, P0-LABELS-01
и P1/P2; уточнён [UX-контракт](docs/USER_JOURNEY_CONTRACT.md);
обновлены агентские правила [AGENTS.md](AGENTS.md). Пункты
не являются реализованными исправлениями.

**Приёмка цикла документации: PASS.** `CONTEXT.md`,
`docs/POST_RELEASE_BACKLOG.md`, `MILESTONES.md`,
`docs/USER_JOURNEY_CONTRACT.md` и `AGENTS.md` теперь реально
созданы **в основной ветке `main`**, а также сохранены в рабочем PR #3;
`README.md` и `docs/ROADMAP.md` содержат навигацию к ним.
Проведена независимая перечитка содержимого через GitHub:
вкусовые карточки ≠ выбор диеты; дом/сложные блюда;
упаковки/яйца и сохранённая после открытия неделя присутствуют.
Новые P0/P1/P2 корректно помечены **NOT IMPLEMENTED** и не меняют
приёмку M0→M6. **Android CI не запускали**, поскольку это исключительно
изменения Markdown, без изменений APK или алгоритмов.

**Доказательства:** основная ветка, [CONTEXT.md](CONTEXT.md),
[backlog](docs/POST_RELEASE_BACKLOG.md) и [README.md](README.md);
проверенный основной docs-HEAD после обновления навигации
`58a365112f846e0644f52ab549e7eddfefc0baf3`.
Рабочий PR #3 содержит собственную актуальную копию документации.
Незавершённые этапы M2/M3/M4/M5/M6 сохраняют ранее зафиксированные
статусы, новых фиктивных релизных ворот не создано.

**Следующая задача по действующему протоколу:** продолжить первый доступный
непринятый критерий M0→M6, без расширения текущего этапа UX-полировкой.
После подтверждённого релиза начать пострелизный P0-TASTE-01 с конкретного
списка 25 примеров, проверки тегов и миграции старых голосов. После PASS
перейти к P0-TASTE-02 (локальные изображения) и другим P0 в порядке файла.

## Цикл 2026-10-22 · M4: три корректных массовых SKU и Android-подключение

**Выбранная незавершённая задача:** детерминированный примерный недельный
ценник Магнита с минимумом UNKNOWN, без требования адреса. M2 0/150 по-прежнему
внешне BLOCKED, ранее принятые M0/M1 не повторять без основания.

1. **Real-source кандидаты** из официальных открытых карточек:
   - `beef`: сырой говяжий стейк Мираторг 260г,
     https://magnit.ru/product/1000301762-steyk_miratorg_black_angus_tender_mramornaya_govyadina_260g
   - `milk`: Вкуснотеево 3.2% 900г,
     https://magnit.ru/product/1000091750-moloko_vkusnoteevo_ultrapasterizovannoe_3_2_900g
   - `salmon`: Fish&More лосось стейк 400г,
     https://magnit.ru/product/8000098000-fish_more_losos_steyk_s_m_na_kozhe_400g_v_u
   Все три пригодны только для **ценового сравнения**, **не** для признания
   исходных эталонов КБЖУ и аллергенов эквивалентными SKU.
2. **Исправление теста (1/3):** первый GitHub [#63](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39828670919)
   выдал FAIL на недопустимом ASCII для символа «г» в тесте; заменено на
   UTF-8 в `7518ecd`, [#64](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39828892065)
   запущен для реальных цен.
3. **Рабочий Android (новый код):** `MagnitPublicSkuPriceReader.kt`
   считывает только видимую цену *конкретной* официальной карточки,
   исключая старый перечёркнутый ценник и похожие товары;
   `MagnitScanCoordinator` направляет только три проверенных ID прямо
   на официальный URL, все прочие товары продолжают использовать
   прежние категории и обычный публичный поиск. Цены в APK не записаны.
   Новые Android UI-тесты: корректный хост, граммовая фасовка,
   отказ при мл/ложной цене. [Android CI #513](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39829467468)
   **PASS**: JVM, APK, **45 Android-тестов без ошибок**.
4. `egg` и `oil` остаются **UNKNOWN**: категория «яйца 10 шт.» не
   равна 700 г съедобной массы, объём бутылки подсолнечного масла не
   равен её массе без подтверждённой плотности. НЕ объявлять 33/33 по
   выдуманным граммам. Разрешённые продукты 31/33 только после live PASS.

**Следующий шаг:** снять независимо CI #64 и #513 и зафиксировать точный
результат. В случае FAIL сделать до трёх целевых исправлений; при
внешней невозможности завершить M4 оставить BLOCKED по названным
позициям и **перейти к следующей независимой задаче M5/M6**, не
переписывая успешные блоки.

## Цикл 2026-10-22 · переход M4 PARTIAL → M6 техническая сборка

- **Независимый реальный M4 PASS (по имеющимся SKU):** [#66](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39829467497) прочитал 31/33 публичных цен на официальных SKU Магнита, среди новых `beef`, `milk`, `salmon`; 11 Python tests PASS, реальная недельная корзина из production planner сопоставлена с ними. **783678 коп.** известной стоимости; 2 продукта с непроверенной ценой, полный итог = **null**, а не «7 836,78 ₽ за всё».
- **Android реализация PASS:** [#513](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39829467468) на коде `47bb394b` (и более ранние зависимые коммиты): `MagnitPublicSkuPriceReader` и переход к прямой официальной карточке в `MagnitScanCoordinator`, ЖКМ/JVM/APK PASS, **45/45 Android emulated UI tests**. Успех не подтверждает реальные пользовательские ограничения аллергенов.
- **M4 gate остаётся BLOCKED (не закрывать):** `egg`, `oil` требуют доказательного пересчёта единиц штуки/объёма и этикетки упаковки. Не запускать бесконечные попытки ради формальных 33/33 и не помечать всю неделю уложившейся в бюджет.
- **M5:** пользователь уже подтвердил обычное закрытие/открытие с сохранением списка, DataStore и Compose recreation ранее PASS; физический cold force-stop ещё не наблюдался. Не повторять принятые тесты без изменений/регрессии.
- **M6 независимый технический шаг PASS:** [CI unsigned release candidate #1](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/39830852376) на `da2cf94` собрал non-debug `app-release-unsigned.apk`. Независимый Python+`aapt`+`apksigner` проверил package/version, отсутствие debug, валидный APK и отсутствие подписи; SHA-256 `ffca1f869b9d76b2b3d5e9619d1259ceaf0f60b5bc57121d020ceb152b358520`. Техническая упаковка **PASS**, unsigned **не подходит для установки**. Архив GitHub `m6-UNSIGNED-noninstallable-release-build-DO-NOT-DISTRIBUTE` (artifact ID 12448827009). Release **BLOCKED** по внешним M2/M3/M4/M5 и постоянному секрету подписи. Не выпускать архив как релиз.
- **Последний тестируемый Android debug APK:** Android CI #513 exact Android SHA `47bb394bc4dfaa064ee2db8022cf0ea393f1860e`, 45 instrumented tests PASS; installable debug artifact ID `12448985599`, независимое SHA-256 после извлечения `5d670ecec3eb5b82e2c65b20ae150d7e78b7352962e3eef2eba4e77739e534f2`. Это только **тестовая** версия, не production signing.
- **Следующий конкретный шаг:** физич…25677 tokens truncated…o make UI tests green; do not rerun a blocked physical-phone test under mock evidence.


### 2026-10-24 · UI replacement Gauntlet capped, independent constructor work continued

**Evidence for the same product-first replacement UI blocker:**
- [#40082068881](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40082068881): JVM/static + APK **PASS**, Android **FAIL 2/75**; real Home replacement dialog did not reliably expose the expected selection UI.
- [#40084748536](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40084748536): JVM/static + APK **PASS**, Android **FAIL 2/75**; no tagged product row in test after opening replacement.
- [#40088702625](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40088702625): JVM/static + APK **PASS**, Android **FAIL 1/75**; 74 passed. The original opening-dialog failures cleared after relocating `Другое блюдо` to the fixed dialog footer and stabilizing the vertical scroll. Remaining assertion failed after tapping `Сбросить выбор продуктов`.
- [#40089346215](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40089346215): JVM/static + APK **PASS**, Android **FAIL 1/75**; 74 passed. After keeping the reset button mounted, the same instrumentation test failed earlier, after selecting an ingredient: the mode-dependent explanatory string `Подбираем только рецепты со связями` was not found. The failure shifted with UI changes; the exact state/semantics cause remains **UNVERIFIED**. Do not mischaracterize it as a recipe-logic test failure or claim it is definitely test-only. M5 force-stop proof was not run in these failed chains.

**Gauntlet decision:** UI replacement interaction **FAIL/BLOCKED** at the three-cycle retry cap. Preserve failing test and logs. No infinite rerun or declaration of finished Android acceptance. Next diagnostic must capture real UI state/semantics or a screenshot at the moment of selecting/clearing ingredient chips rather than blindly changing assertions. Do not bypass safety guards or delete the test to manufacture PASS.

**Next independent task actually committed:** `RecipeConstructor.suggestReplacements` now ranks **two selected product-to-recipe links ahead of one**, after the known-budget gate and the existing hard diet/allergen/equipment checks. When the user selects no specific products, prior basket-minimizing ranking is unchanged. Added `RecipeConstructorTest.explicitProductSelectionPrefersTwoRecipeLinksOverOne` regression asserting link-count priority and unchanged complete weekly groceries. Code [commit `815618ca`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/815618ca96e3409fe9fa6b77841291378a3996c3), test [commit `d0acd977`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/d0acd9771c3de782d13bdd045d70e0af7d695d25). New JVM test result must be observed before assigning PASS for this independent change.

**Other status:** M6 unsigned APK and narrow M4 retailer gate were successful on #40088702573/#40088702568, but they do not certify the blocked Android UI, complete retailer pricing, M2 documentary methods, or real-phone verification.


## 2026-10-24 · YAR-5 green emulator recovery + whole-week diet consistency hard gate

**Confirmed recovery at exact SHA `cfd854a89a90f1d5e1580480a0d56fb7ab1042f3`:** [FoodPlan Android CI #40095875582](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40095875582) **PASS**. Both jobs `static-and-unit` and `emulator-smoke` succeeded: JVM tests, debug APK, **75/75 emulator instrumentation** (0 failed, 0 skipped) and **8/8 ADB emulator force-stop → cold restart**. Earlier 1/75 replacement-dialog failure is resolved on this SHA. This is neither a physical-device test nor approval of M2/M3/M4/M6 gates.

**Next independent hard-safety fix:** A saved 7-day menu could be edited under *changed* diet/dislike settings by replacing one eligible meal while leaving incompatible dishes elsewhere in the week. `RecipeBatchPlanner.apply` now checks the full **resulting 7-day menu** against current diet and explicit ingredient exclusions; invalid input profiles, minors and negative pantry quantities return `PlanningResult.Blocked` instead of throwing or creating a misleading shopping list. The change is intentionally fail-closed: regenerate the full week first. Existing per-meal effort choices, deterministic recipe ranking and valid user's pantry deduction are unchanged.

**Code:** [313fa2b](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/313fa2b7732ba257bcc044190e343c95e14b374d); **3 new JVM regression cases:** [52df47e](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/52df47e114caf5e8fec6b9e0b0014ccec3ddbb02). **Gauntlet on the new SHA:** [Android CI #40105994089](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40105994089) STARTED; result must be checked before PASS. If FAIL, fix the demonstrated failure only (maximum 3 targeted cycles) and keep this subcriterion OPEN.

**Release truth unchanged:** M2 0/150 externally sourced recipe methods verified; M3 full nutrient adequacy NOT ACCEPTED; M4 complete chosen-store price+pack coverage UNKNOWN; M5 physical Android NOT VERIFIED; M6 publicly signed installable release BLOCKED. Continue with the next independent acceptance task, not repeated manual investigation of the same SKU.


## 2026-10-24 · End-to-end user journey: replacement → full basket → persistence → recreate

**Precondition Gauntlet is now confirmed PASS** for the earlier whole-week dietary safety fix, exact executable SHA `52df47e114caf5e8fec6b9e0b0014ccec3ddbb02`: [Android CI #40105994089](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40105994089), static/JVM/debug APK PASS; **75/75 Android instrumentation** (0 failed, 0 skipped); emulator OS force-stop cold relaunch **8/8 PASS**. [M4 public source #40105994087](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40105994087) PASS within its own narrow source contract, [M6 unsigned #40105994178](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40105994178) successful unsigned build only. No physical phone or signed release implied.

**Next independently testable user journey implementation:** Added real Android instrumentation scenarios, both on existing production seams, without adding UI tabs or any AI:
1. [UI integration test commit `98134568`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/98134568d5c33109ff5c23734672f1aa0fa0f176) starts on Products with no retailer offers, opens day-1 lunch, chooses a recipe that actually changes the grocery list, taps an actual alternative in `FoodPlanHomeScreen`, captures the persisted selection, recreates the whole Compose subtree and verifies the 7-day/21-meal menu, exact aggregated grocery needs, chosen recipe and truthful UNKNOWN week pricing.
2. [Android DataStore integration test commit `0db7a2aa`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/0db7a2aad48e35a2f7215d3f8cebc7db524a0eae) chooses a 3-day replacement from actual product-recipe links, saves the *entire* week into real Android DataStore, reads through a fresh `ProfileStore` instance, restores via `SavedWeekPlanner` and checks recipe/batch, 21 meals, complete basket and no false 356 ₽ affordability assertion.

**Gauntlet new scenarios: IMPLEMENTED; exact-code Android emulator CI still PENDING.** The earlier 75/75 run **does not** include these 2 new tests. Only claim feature end-to-end acceptance after observing a green Android workflow on `0db7a2aa` or a later exact test SHA. Failure rule: log real failure, up to 3 targeted corrections, then BLOCKED with evidence. No recurrent verification of already accepted source/parser gates without regression evidence.

**Next step:** collect matching Android workflow job result, investigate actual assertion/log on FAIL, update this record and Linear YAR-5. Full launch remains blocked by M2 independently sourced recipes (0/150), M3 nutritional adequacy, M4 complete retailer evidence, M5 physical device, M6 publicly signed installable APK.


## 2026-10-24 · YAR-5 complete user-journey Gauntlet: 77/77 PASS at exact runtime/test SHA

**Authoritative next check of the previously PENDING tests:** [GitHub Android CI #40106843985](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40106843985), exact SHA **`0db7a2aad48e35a2f7215d3f8cebc7db524a0eae`**, both jobs **SUCCESS**. JVM + debug APK + normal M2/M3 static exports PASS, Android emulator **77/77 instrumented tests, 0 failed, 0 skipped**, M5 emulator OS `force-stop→cold-relaunch` **8/8 PASS**. [Android UI test `98134568`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/98134568d5c33109ff5c23734672f1aa0fa0f176) and [DataStore round trip `0db7a2aa`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/0db7a2aad48e35a2f7215d3f8cebc7db524a0eae) both ran in the green 77/77 suite.

**YAR-5 two-mode deterministic constructor and UI acceptance: PASS for defined engineering criteria**: normal Products→Recipes replacement with complete basket recalculation, 7 days/21 meals, previously known/replacement product links and diet hard gates, persistence to actual Android DataStore, state restoration and truthful UNKNOWN affordability when prices are absent. This **does not constitute FoodPlan release PASS** or certify recipes to be nutritionally adequate or physically safe for allergic users.

**Separate remaining release gates:** M2 documentary independent cooking-method review **0/150 ACCEPTED**, no need to physically cook all 150; M3 total diet nutritional adequacy **OPEN** (6/7 sample days outside reference macro ratios); M4 complete physical pack/source matches and total actual selected-store cost **UNKNOWN**; M5 physical handset **NOT RUN**; M6 permanent public signed APK **NOT RELEASED**. **Next independent work:** progress M3 verified-nutrition logic and M2 documentary source assessment without cycling already green YAR-5 UI tests or hand-processing individual SKU mass guesses.


### Следующая независимая задача после YAR-5 PASS

[Linear YAR-6](https://linear.app/babymetalvi/issue/YAR-6/foodplan-m2-auditable-published-method-evidence-for-150-authored) зарегистрирована для документарного подтверждения применимых опубликованных технологий 150 авторских рецептов M2. **Статус TODO, не PASS**: источники, пригодность адаптаций и независимый пересчёт raw-edible КБЖУ ещё требуют фактических доказательств. Не возвращаться к старому требованию приготовить каждое блюдо; не повышать 0/150 за создание задачи. M3/M4/M5/M6 остаются собственными независимыми релизными gate.


## 2026-10-24 · YAR-6 M2 documented method gate: first real source, CI under review

**First externally published method selected:** `cur_omelette_tomato` is compared with the actual method from [1000.menu](https://1000.menu/cooking/50028-omlet-s-pomidorami-na-skovorode); FoodPlan's adapted recipe retains the tomato-first covered-skillet method, changes amounts/oil and removes optional seasonings. Independent literal input calculation using pinned egg/milk/tomato/sunflower-oil per-100g references: **270.64 approximate raw-input kcal, 17.196 g protein, 19.500 g fat, 7.732 g carbs**. Finished dish mass/cooked nutrient values/retailer SKU allergen traces remain **UNKNOWN**.

**Implemented and committed:** `M2PublishedMethodReviews.kt` contains exactly one frozen authored recipe fingerprint, real external recipe URL, reviewed method comparison, immutable digest plus factual snapshot-excerpt text, separately recomputed four nutrients and QA-document reference [M2 first published review](docs/qa/M2_FIRST_DOCUMENTARY_REVIEW_20261024.md). `RecipeEvidenceAudit` now rejects a **syntactically valid but fabricated SHA** and any missing/changed source excerpt. Generated templates never enter the M2 authored count. `M2DocumentaryReviewQueue` exports source columns and a single conditional `DOCUMENTARY_REVIEWED` vs 149 `PENDING_DOCUMENTARY_REVIEW`; invalidated method never silently stays reviewed. Added negative stale-content and arithmetic tests.

**External candidate explicitly rejected:** `cur_greek_salad` vs [Povar.ru pepper/cucumber/cheese salad](https://m.povar.ru/recipes/salat_s_percem_ogurcom_i_syrom-95031.html) lacks original FoodPlan tomato, includes additional greens/onion/acids and different oil units; CANDIDATE_ONLY, not counted.

**Integrity distinction:** SHA is over the local, paraphrased *captured-method excerpt*, **NOT a complete website HTML archive or proof that an arbitrary URL's present content matches**. Manual inspection of actual publication and applicability is recorded in the QA report. Do not claim that cryptography automatically authenticates a public website.

**Latest exact executable test code** `605863fd7c9d7b16e2a3a9372ad668bb0264661c`, [Android CI #40109755175](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40109755175) **PENDING when recorded**. Proposed M2 documentary progress **1/150 only if JVM/Android integration Gauntlet PASS**. If FAIL, keep numerical acceptance unconfirmed, apply at most three exact targeted fixes, log evidence.

**Still OPEN:** 149 other authored documentary methods, independently validated cooked-value methods where needed, M3 nutrient adequacy, M4 complete price/physical-pack evidence, M5 physical phone and M6 signed public release. No physical cooking of all 150 required. [Linear YAR-6](https://linear.app/babymetalvi/issue/YAR-6/foodplan-m2-auditable-published-method-evidence-for-150-authored) IN PROGRESS.


### 2026-10-24 · M2 YAR-6 first source-reviewed method: EXACT-SHA GAUNTLET PASS

[GitHub Android CI #40109755175](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40109755175) at **exact Kotlin source+test SHA `605863fd7c9d7b16e2a3a9372ad668bb0264661c`**: `static-and-unit` **SUCCESS** (new real-source and synthetic negative JVM tests, 150-row review export, production week export, debug APK); `emulator-smoke` **SUCCESS**, **77/77 Android instrumentation** (0 failed, 0 skipped), **8/8 ADB emulator OS force-stop→cold-relaunch PASS**. Signed release/physical phone not implied. CI remains tied to executable SHA; later documentation-only commits use `[skip ci]`.

**M2 DOCUMENTARY PROGRESS = 1/150**: real published omlet-with-tomatoes cooking method verified against adapted `cur_omelette_tomato`, pinned recipe/content fingerprints and independent approximate raw-input nutrient calculation. **149/150 still OPEN**, 200 templates excluded. This is documentary-method status, not lab nutrition, physical finished yield, store allergen trace or release readiness. Reject salad candidate; no arbitrary SHA accepted. [Detailed evidence](docs/qa/M2_FIRST_DOCUMENTARY_REVIEW_20261024.md). Continue YAR-6 on the next *distinct* recipe family without retesting green capture mechanics.


## 2026-10-24 · YAR-6 second documentary-method batch · acceptance pending CI

**Current committed slice:** four *distinct* externally published method comparisons added in `M2PublishedMethodReviewBatch20261024.kt`, with exact authored fingerprint, source URL, manually compared raw/preparation techniques, frozen SHA-256 of the own-language source fact excerpt, and independently recalculated four preliminary raw-edible nutrient totals. Sources and adaptations [documented](docs/qa/M2_METHOD_BATCH2_20261024.md):
- `cur_scrambled_mushrooms` ([Food.com](https://www.food.com/recipe/scrambled-eggs-with-spiced-mushrooms-63704)); 251.04 raw-input kcal, P18.588/F18.360/C5.064 g.
- `cur_shakshuka` ([The Mediterranean Dish](https://www.themediterraneandish.com/shakshuka-recipe/)); 334.32 raw-input kcal, P18.598/F20.797/C21.869 g.
- `cur_lentil_tomato_soup` ([CSPI](https://www.cspi.org/recipe/tomato-lentil-soup)); 454.38 raw-input kcal, P24.0165/F8.537/C75.0755 g.
- `cur_buckwheat_mushroom` ([GI Nutrition Foundation](https://www.ginutritionfoundation.org/recipes/buckwheat-with-mushrooms)); 487.04 raw-input kcal, P18.180/F14.262/C81.632 g. **Dry roasted buckwheat USDA FDC 170685 = 346 kcal per 100 g**; no generic value substitution.

**Tamper protection:** `M2PublishedMethodReviewBatch20261024Test` checks 4 fixed method and recipe SHA strings, independently tabulated nutrition, no SKU/cooked-weight assertions and negative tamper cases; previous synthetic-review tests remain. No automatic promotion beyond these four plus prior independently accepted omlet. Published method compatibility was checked manually, NOT inferred from hashes alone. `M2DocumentaryReviewQueue` emits 5 REVIEWED, 145 PENDING **only upon exact GitHub CI PASS**.

**Exact CI run for code/test SHA `fdf7d1bd7d44322737fafc537eee5ddf2bde46b6`:** [Android #40111639788](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40111639788) **PENDING** as documented. The already confirmed milestone count remains **1/150** until this code's JVM + Android Gauntlet is green, at which point update to 5/150. No reason to retry previously green 77 Android tests separately. 145 authored methods still await published evidence; M3/M4/M5/M6 are distinct release gates.


### 2026-10-24 · YAR-6 second batch acceptance VERIFIED (replace earlier pending)

**Exact code/test SHA** `e4818102f0b27a60d20a79a1e2141e09b6c2bd5e`; [FoodPlan Android CI #40111932330](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40111932330): **both jobs SUCCESS**. JVM suite and APK build, 150-dish export, whole-week export PASS; **77/77 emulator Android instrumentation** (0 failed/skipped), **8/8 actual emulator OS force-stop→cold-relaunch PASS**. Not physical device QA or public release.

**Current source-method documentary M2 count: 5/150 PASS (145 remain)**, specifically `cur_omelette_tomato` (previous exact PASS #40109755175) plus `cur_scrambled_mushrooms`, `cur_shakshuka`, `cur_lentil_tomato_soup`, `cur_buckwheat_mushroom`. Stable production registry and 150-row exported working queue acknowledge exactly **5 DOCUMENTARY_REVIEWED / 145 PENDING_DOCUMENTARY_REVIEW**; test fixtures do not promote unrelated recipes. Published method applicability documented in [M2 batch2](docs/qa/M2_METHOD_BATCH2_20261024.md).

**Gauntlet failed-first correction (1 targeted correction, not repeated recipe edits):** [Android #40111639788](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40111639788) failed JVM **2/295** because synthetic single-recipe fixture incorrectly expected 5 reviewed and global catalog still expected 1. Corrected to **1 for the synthetic scoped report**, **5 for full production catalog** in [`e4818102`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/e4818102f0b27a60d20a79a1e2141e09b6c2bd5e). No relaxation of SHA, nutrition or evidence conditions. Subsequent exact-SHA CI PASS: **295/295 JVM** (as implied by complete successful JVM job), 77/77 Android, 8/8 emulator restart.

**Release remains BLOCKED:** cooked-food nutrition values, verified whole-week micronutrients/adequacy M3, full M4 real chosen-store pack+price, M5 physical phone, M6 durable signed public APK. Local SHA seals *our paraphrased extraction*, not source HTML authenticity. Advance next distinct author-reviewed recipes; never require physically cooking every one of 150.


## 2026-10-24 · M2 YAR-6, third independently sourced method batch

**Input gate before this batch:** 5/150 documentary-reviewed authored recipes at exact Android CI [#40111932330](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40111932330). The current batch adds 3 distinct, independently published method comparisons and pinned raw ingredient K/B/F/C computations to the real Kotlin review registry: `cur_oat_pancakes` (Lifehacker), `cur_mushroom_pasta` (An Italian in my Kitchen), and `cur_rice_egg_veg` (Whisk Affair). [Full third-batch evidence, sources and calculations](docs/qa/M2_METHOD_BATCH3_20261024.md).

**Code evidence:** `android/domain/src/main/kotlin/com/foodplan/domain/M2PublishedMethodReviewBatch3_20261024.kt`, merged without overriding previous SHA-pinned records via `M2PublishedMethodReviews.kt`. `M2PublishedMethodReviewBatch3_20261024Test.kt` checks exact external-method paraphrase SHA-256 and exact original recipe fingerprint, four independent input-macro literals for every recipe; hard rejects changed recipe amounts, captured source text or nutrition. 150-row documentary queue and prior tests expect **8 reviewed, 142 pending**, but that count **remains PENDING until CI**. Last exact source/test SHA `3ea53ae8ba36611bc7968a3bac4fd62f02e9f12a`, [Android CI #40118929391](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40118929391). Do not state 8/150 PASS or Android green before examining actual job logs.

**Two selected candidates explicitly NOT admitted:** `cur_chickpea_salad` uses lemon **juice** by method but nutrient basis and grams are peeled whole lemon; `cur_yogurt_berries_oat` quotes just 15 minutes while matched Oregon State University / Nutrition.gov published overnight method uses 6–12 hours and added milk. Do not patch missing facts with arbitrary yield conversions; fix basis/method or find a better independent technological source before accounting for these IDs.

**Release gates still OPEN:** M2 remaining source-checked technology, cooked weights and nutrient method approximations as applicable, full 7-day M3 adequacy, complete real M4 selected-store prices and pack units, M5 physical Android QA and M6 permanent signed public APK. No demand to cook all 150 dishes.


### 2026-10-24 · YAR-6 third batch acceptance VERIFIED (supersedes pending above)

[GitHub FoodPlan Android CI #40118929391](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40118929391) at executable/test SHA **`3ea53ae8ba36611bc7968a3bac4fd62f02e9f12a`**: **both jobs SUCCESS**. JVM/domain regression suite including three new published-method checks and negative tamper, arithmetic and stale-fingerprint tests PASS; debug APK and M2 documentary export PASS; Android emulator **77/77 instrumented tests (0 failed, 0 skipped)**; emulator OS `force-stop → cold-relaunch` **8/8 PASS**. No physical Android/signed public APK claim.

**Current M2 accepted documentary authored recipe methods = 8/150; 142 PENDING**, 200 combinatorial templates excluded. New IDs: `cur_oat_pancakes`, `cur_mushroom_pasta`, `cur_rice_egg_veg`. Original sources and raw-food FDC calculations in [batch3](docs/qa/M2_METHOD_BATCH3_20261024.md). SHA protects local paraphrase and frozen recipe identity only; no automatic external website authentication, no cooked nutrition adequacy proof. Physical preparation of all 150 is NOT a gate.

**Next defect:** `cur_chickpea_salad` maps peeled whole lemon FDC 167746 to instructions specifying lemon *juice*, requiring an independent juice-specific nutrient+weight basis before acceptance. `cur_yogurt_berries_oat` quick 15-minute soak conflicts with independently sourced 6–12h overnight method. M3/M4/M5 physical/M6 signed release still OPEN.


## 2026-10-24 · YAR-6: переход к пакетам по 20 кандидатов

**Режим M2 изменён: не по 3 рецепта, а пакетами из 20 кандидатных методов**, с независимым открытием источников, сверкой порядка готовки и сырьевой базы, отдельно рассчитанными входными КБЖУ, SHA рецепта и собственной выжимки, одновременным Kotlin Gauntlet и общим Android-прогоном **после** фиксации Kotlin-кода. Не засчитывать отклонённые случаи, не выдумывать подтверждения ради ровно 20 PASS; максимум 3 точечных цикла исправления на блокер, затем независимые задачи. **Пакет 1:** 20 независимых кандидатов рассмотрены, **17 records поданы**; три отклонены по существенной смене технологии (`cur_turkey_stuffed_peppers`, `cur_baked_potato_chickpeas`, `cur_tomato_baked_eggs_cheese`). [Подробный разбор с URL, адаптациями, точными КБЖУ](docs/qa/M2_BULK20_INTAKE_20261024.md).

**Статус новой партии: PENDING CI**: исходный подтверждённый счёт **8/150**. При точном PASS JVM+Android `536bbecd1944658313479b80e9fc017271e91f7e` ([FoodPlan Android #40120951034](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40120951034)) станет **25/150; 125 ещё без источников**. Подтверждать фактический PASS **только** по завершённой GitHub Actions и журналу. Система не полагается на ИИ при работе Android-приложения. Не проводить 150 реальных готовок; документарная проверка не подтверждает ни cooked yield, ни trace allergen SKU, ни полноценность диеты.


### 2026-10-24 · M2 bulk-by-20: Gauntlet PASS

20 independently researched recipe-method candidates, **17 admitted and 3 rejected** for significant cooking-method mismatches. Current documented authored methods: **25/150 PASS, 125 PENDING**; 200 generated templates excluded. [Source comparisons and raw-food nutrition basis](docs/qa/M2_BULK20_INTAKE_20261024.md). Source/recipe fingerprints and 17 negative tamper tests are committed in Kotlin. Published-method evidence is not proof of cooked nutrient completeness or SKU allergen clearance.

[Exact-code Android CI #40120951034](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40120951034), SHA `536bbecd1944658313479b80e9fc017271e91f7e`: JVM/domain tests and APK PASS, **77/77 Android instrumentation**, 0 failed/skipped, **8/8 emulator force-stop/cold-relaunch PASS**. Physical M5 and public signed M6 remain OPEN. Per user request, **subsequent M2 iterations review 20 candidates in one pass**, accepting only supported matches; no mandatory physical cooking of all 150.


## 2026-10-24 · YAR-6 second large M2 batch · PENDING exact CI

User mandated **20–25 candidates each cycle**. Investigated 20 distinct authored recipes, 14 independently compared published cooking methods and provisional raw-input K/P/F/C submitted, 6 rejected without bypass. New immutable evidence and 14 negative tamper tests [QA evidence](docs/qa/M2_BULK20_SECOND_20261024.md). Source URL + excerpt SHA seals only the local paraphrase and authored source fingerprint, not external site authenticity. **Previously accepted 25/150; proposed 39/150 only after JVM + APK + Android emulator PASS**. Remaining 111 on acceptance. No generative AI in Android runtime; no 150 mandatory physical cooking trials; cooked yield, SKU allergy traces, complete weekly diet sufficiency, retailer prices, public signed APK remain separate unfinished gates.


### 2026-10-24 · M2 YAR-6 second batch of twenty EXACT-SHA PASS

[GitHub Android CI #40128622385](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40128622385), exact executable code/test SHA **`538fecd39c53dfea7e2ca66e191af9331b247f68`**: `static-and-unit` **SUCCESS** (JVM/domain tests, debug APK, 150-recipe documentary and seven-day plan exports), `emulator-smoke` **SUCCESS** (**77/77** Android instrumentation, 0 failed/skipped, **8/8** emulator OS force-stop→cold-relaunch). **M2 documentary authored methods = 39/150 PASS, 111 PENDING**. This second batch reviewed 20 candidates, admitted 14 independently sourced and separately calculated preliminary raw food-macro methods, rejected 6 with written reason in [batch review](docs/qa/M2_BULK20_SECOND_20261024.md). No 200 generated templates admitted.

**Gauntlet correction #1**: [initial Android #40128395578](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40128395578) FAIL: 2/304 JVM failures in a *historical* batch test expecting global 25 and outstanding 125. Corrected global 39/pending 111 on [`538fecd3`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/538fecd39c53dfea7e2ca66e191af9331b247f68) without changing review math, method snapshots, or fail-closed criteria; second run green. Earlier tests also held 125→111 fixed by `fcaaf952`.

**Limits:** these are documented published-method applicability and independent arithmetic on **raw edible input**, NOT measurements of cooked yield, externally authenticated page HTML, verified SKU allergen traces, complete weekly M3 nutrition, full M4 retailer pricing, physical M5 handset test or signed publicly distributable M6 release APK. Requiring physical cooking of 150 recipes is explicitly *not* part of the M2 gate. Next independent work: select 20 new unreviewed authored recipes, not re-audit the 39 already green.


## 2026-10-25 · YAR-6 M2 next 20-candidate source batch (test-run pending)

Previously confirmed **39/150** documentary accepted at [Android CI #40128622385](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40128622385), source SHA `538fecd39c53dfea7e2ca66e191af9331b247f68`. This iteration independently inspected **20 distinct previously unreviewed author-draft recipes**: **9 source-method comparisons admitted as review candidates**, **11 correctly rejected** for missing/mismatched technique, uncaught edible lemon-juice basis, uncertain poultry cooking sequence, wheat dough composition or oats type. Source selection, exact adaptations, raw-edible input macro arithmetic, 9 frozen recipe fingerprints, 9 local excerpt digests and 11 explicit rejection codes: [batch evidence](docs/qa/M2_BULK20_THIRD_20261025.md). Code `M2PublishedMethodBulkThird20261025.kt`, tests `M2PublishedMethodBulkThird20261025Test.kt`. Nine new reviews are linked without overriding prior 39.

**Exact executable Kotlin+test SHA `e2e4130c0cb03c6ee6b5b8dd49f2c2feb9806847`**; [Android CI #40143510795](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40143510795) PENDING when recorded. Full success would make **48/150 DOCUMENTARY_REVIEWED / 102 PENDING**. Until CI JVM/domain, debug APK, 77 Android emulator tests and OS cold-relauch actually PASS, record confirmed **39/150** only. All cooking yield, cooking nutrient retention, SKU allergen labeling, seven-day M3 nutrient adequacy, M4 complete store-price pack count, M5 physical handset and M6 durable signed APK gates are separate. Do not equate source-method review to medical or cooked-food verification.


### 2026-10-25 · YAR-6 M2 20-candidate bulk exact-SHA acceptance PASS

[Android CI #40143752638](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40143752638), executable code/test SHA **`9c364d35596fb87b8a6e111d91d8199454edf10d`**: JVM/domain and debug APK PASS, documentary 150-row export PASS, **77/77 Android instrumentation** without failures/skips, **8/8 emulator Android OS force-stop and cold-relaunch PASS**. Twenty new distinct authored methods examined, 9 admitted via original published method applicability and pinned individual recipe SHA/source-excerpt SHA/raw-food kcal-P-F-C, 11 rejected with reasons. **M2 documented method count = 48/150 PASS; 102 PENDING**. Details and food-basis caveats in [M2_BULK20_THIRD_20261025.md](docs/qa/M2_BULK20_THIRD_20261025.md).

Gauntlet first run #40143510795 had 2/308 JVM failures from old historical rejected-candidate tests checking against the entire *future* catalog. Single targeted change scoped assertions to the historical batch accepted sets; no change to source records, arithmetic or fail-closed audit. CI #40143752638 succeeded. No cooked yield, verified finished nutrition, allergens of physical SKU, physical Android, fully priced whole week, diet adequacy or signed public APK claim. M2 still OPEN; M3/M4/M5/M6 remain separate gates. Next independent input batch: 20-25 other pending authored dishes, not already accepted 48.


## 2026-10-25 · YAR-6 M2 documentary published-method fourth bulk · 25 candidates, PASS

**Source and test exact SHA:** `aa0d29bb3119e086725c771a87541c339ced5266`; [GitHub FoodPlan Android CI #40151170972](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40151170972) **both jobs SUCCESS**. Kotlin/JVM domain and debug APK PASS, 150 authored documentary evidence and one-week plan exports PASS; **77/77 Android emulator instrumentation, 0 failures/skips; 8/8 OS force-stop/cold-relaunch PASS**. Production application UI did not change.

**This increment:** **25 independent pending authored recipes evaluated, 18 method-reviewed PASS, 7 method/ingredient/source rejects**; previous 48/150 method-reviewed, current **66/150 PASS, 84 pending**. New records in `M2PublishedMethodBulkFourth20261025.kt`; individual source-method descriptions, published URLs, exact recipe and own-language source-excerpt SHA256, weights/raw FDC-based kcal/P/F/C and explicit reasons for all 7 not admitted are preserved in [M2 fourth 25-candidate review](docs/qa/M2_BULK25_FOURTH_20261025.md) and [frozen evidence JSON](docs/qa/M2_BULK25_FOURTH_20261025_EVIDENCE.json). `M2PublishedMethodBulkFourth20261025Test.kt` plus existing JVM regression fixtures enforce fail-closed altered excerpt, stale authored grams, tampered macros, non-overriding registry, 150 distinct authored/200 generated exclusion and pending count.

**Material newly detected original recipe defect:** `cur_beef_cabbage_shchi` enters **6g sunflower oil** into nutrient calculation but no authored step uses the oil. It remains pending until the ingredient input and actual recipe method are brought into alignment, with source and regression proof. Other rejected recipes fail method match, raw poultry processing, binder evidence, whole-lemon versus lemon juice or millet recipe consistency; no fake source acceptance.

**M2 overall still OPEN** (84 documentary methods pending); no demand for physical cooking of 150 dishes. Raw food input approximation is NOT cooked finished nutrition or dish yield. Publisher HTML is NOT authenticated by the local factual-excerpt SHA. Physical SKU allergens, independent M3 whole-week sufficiency, M4 real chosen retailer priced whole packs, M5 physical handset test and M6 public signed APK remain independent open gates. Next independent task: another 20–25 **different** pending authored recipes, not returning to green evidence.


## 2026-10-25 · YAR-6 fifth 25-candidate research queue, no source promotion

After checking actual fourth bulk accepted baseline **66/150 PASS, 84 PENDING**, started next 25 different authored IDs with `M2FourthBatchSourceTriage.kt` and `M2FourthBatchSourceTriageTest.kt`. Two initially selected IDs (`b5_lazy_cottage_dumplings_pear`, `b5_potato_egg_nests_oven`) were found ALREADY ACCEPTED in fourth-bulk evidence and replaced by `b5_buckwheat_banana_casserole`, `b5_baked_tomato_eggs_cottage`. Source discovery produced two partial method leads and one inapplicable lead; remaining 22 have no verified source and are explicitly UNSEARCHED. **Zero newly accepted; 66/150 remains the only supported baseline.** Exact candidate/blocker record: [M2_FOURTH_BATCH_TRIAGE_20261025.md](docs/qa/M2_FOURTH_BATCH_TRIAGE_20261025.md). Test guards distinct pending IDs, source lead not promoting M2, and dynamic removal after a genuine later review. This is source-discovery infrastructure, NOT completion of the next documentary review batch; 25 recipes still require independently pinned source, SHA and raw nutrition. CI of current exact source pending; no M2 gate completion claim.


## 2026-10-25 · YAR-6 FoodPlan M2 fifth 25-candidate source review GAUNTLET PASS

Previous 66/150 documentary PASS, 84 open. Fifth batch reviewed **25 previously unaccepted authored recipe IDs**, admitted **9 publication-backed cooking methods** with exact pinned authored fingerprints, own-language captured-method SHA-256, adapted source cooking notes and independently recomputed **raw edible input** K/P/F/C; **16 were rejected** with specific source/weight/method blockers. New totals: **75/150 DOCUMENTARY_REVIEWED PASS, 75 PENDING**. See [method-by-method report](docs/qa/M2_BULK25_FIFTH_20261025.md), production registry `M2PublishedMethodBulkFifth20261025.kt`, and `M2PublishedMethodBulkFifth20261025Test.kt`. No 200 synthetic generated recipes counted. Rejected food/juice mass, cooking-method mismatches and binder/safety gaps remain pending, never silently credited.

[GitHub FoodPlan Android CI #40229830630](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40229830630) at exact executable code/test SHA **`daeb46cfacf3a794abe7a5b94c2445de37bcb3af`** **both jobs SUCCESS**: JVM/domain tests+debug APK, documentary evidence exports PASS, Android emulator **77/77 instrumentation, zero failures, zero skips**, **8/8 emulator OS force-stop→cold-relaunch PASS**. Gauntlet #1 [#40229640652](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40229640652) FAILED one of 319 JVM tests: historical triage used `RecipeEvidenceAudit.inspect(recipe)` without the required approved review argument. Only the fixture invocation changed to pass current real registry review; no lowering of method/arithmetical criteria. Re-run passed, one correction loop.

**M2 OPEN** with 75 documents pending, M3 weekly nutrient adequacy OPEN, M4 chosen retailer verified complete prices/real purchasable packs OPEN, M5 physical Android device QA OPEN, M6 distribution-signed release OPEN. The passing Android OS emulator cold start is not physical handset testing. This is not cooked-food laboratory K/P/F/C or a live SKU allergen certification. No requirement to cook all 150 in real life.


## 2026-10-26 · YAR-6 sixth 25-candidate documentary batch · Gauntlet PASS

The sixth batch examined **25 distinct previously unreviewed authored recipes** and admitted **12 independently publication-matched method records**, with **13 explicit rejections**. Previous M2 accepted **75/150**; updated independently source-method documented accepted **87/150 PASS, 63 PENDING**. The 200 generated combinatorial templates never count toward 150. Each of 12 records contains the authored recipe SHA-256 fingerprint, published cooking-method URL, own-language factual method excerpt and local excerpt SHA-256, honest adaptation notes, and independently tabulated *raw edible ingredient* kcal/protein/fat/carbs, guarded by immutable and negative tampering JVM tests. See [sixth 25-dish source audit](docs/qa/M2_BULK25_SIXTH_20261026.md), `M2PublishedMethodBulkSixth20261026.kt`, `M2PublishedMethodBulkSixth20261026Test.kt`.

**Exact executable source/test commit:** `6af8e4cc50954423a23caac0f8788442d48a6b9e` at [GitHub FoodPlan Android CI #40281353345](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40281353345) **SUCCESS BOTH jobs**: Kotlin/JVM-domain regressions, debug APK, 150 authored-review export and planned week export **PASS**; Android emulator **77/77 instrumentation, 0 skipped, 0 failed**, actual emulator OS `force-stop` → cold relaunch **8/8 PASS**. Added distinct negative regression to invalidate a forged SHA digest without changing excerpt. Earlier code SHA runner #40281331512 was **cancelled** when the newer source/test commit superseded it, not a failing test.

**M2 overall remains OPEN** with 63 distinct authored source reviews pending. This is documentary cooking-method applicability and provisional *RAW EDIBLE INPUT* arithmetic, **not** a measured cooked-dish nutrient value/weight or authenticated publisher HTML digest. Full allergen/traces clearance for real SKU, M3 complete seven-day nutrition adequacy, M4 selected store verified all purchasable packs and prices, M5 real handset and M6 distribution-signed publicly releasable APK remain independent unpassed release gates. Next work: 20–25 other pending authored methods; do not rescan 87 already accepted.


## 2026-10-26 · YAR-6 reusable composed published-technique review · exact-SHA PASS

**Source/test SHA `dfba2c5bea83f66d884b0f7341c0ffbb68883857`, [FoodPlan Android CI #40317023735](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40317023735): `static-and-unit` SUCCESS, `emulator-smoke` SUCCESS, Android 77/77 instrumentation 0 failed/skipped, emulator OS force-stop→cold relaunch 8/8 PASS.** The 87 previously accepted source-methods remain immutable; two *different*, previously pending methods (`b4_savory_carrot_oat_bake` and `b4_buckwheat_apple_cups`) were accepted via the new strict `COMPOSED_PUBLISHED_TECHNIQUES` category. Exact tested M2 checkpoint: **89/150 DOCUMENTARY_REVIEWED PASS, 61 PENDING**, 200 generated prototypes excluded. This is NOT a statement of any later untested commits on this branch.

**Implementation:** `RecipeEvidenceAudit.kt` verifies authored step coverage 1:1, current exact step SHA, unique genuine published technique URLs, own-language source excerpt SHA, ingredient coverage and documented source-specific adaptations; a missing, cloned, forged, stale or incomplete step **FAILS CLOSED**. Egg-containing baked dishes require conservative food-thermometer instructions for 74 °C centre and an official food-safety source. Legacy one-published-recipe M2 reviews retain their original behavior. `M2DocumentaryReviewQueue.kt` exports method type and cited step-specific URLs instead of misrepresenting a combined author recipe as a single publisher's work. Reproducible input K/P/F/C pinned and independently checked. Full source matrix/limitations: [M2_COMPOSED_TECHNIQUE_PILOT_20261026.md](docs/qa/M2_COMPOSED_TECHNIQUE_PILOT_20261026.md). `M2ComposedMethodReviewTest.kt` exercises two author-draft SHA pins, arithmetic, tampering, duplicate/missing steps, wrong source URL, ingredient coverage, false safe temperature and false nutrition. First intermediate #40316377908 FAIL due historical global-count fixtures 87/63, corrected without weakening any food/source audit, final CI green.

**M2 remains OPEN** for unreviewed authored dishes. Composite published operations evidence is *not* physical cooking, remotely authenticated publisher HTML, whole-dish yield/texture proof or measured nutrition. Source per-100g data remains raw ingredient estimate, full SKU allergen clearance and M3 adequate seven-day nutrition/M4 real pack prices/M5 physical handset/M6 signed release remain separate unpassed gates. Every repeated candidate has maximum three correction loops, then PENDING/BLOCKED and next independent recipe; never stall on one casserole.


## 2026-10-27 · Recipe constructor user-facing bugfix (not an M2 source-count increase)

**Product feature:** recipe replacement now uses explicitly selected food IDs even when home inventory removes them from the week's purchase list. Candidate ranking counts actual recipe↔selected-ingredient links; empty explicit selection still defaults to week's shopping goods. Production Compose UI `FoodPlanHomeScreen.kt` and compatibility UI `WeeklyPlanScreen.kt` display positive pantry-only foods with `· дома` and retain the exact weekly shopping/servings/budget recomputation and allergy/food restriction gate.

**Gauntlet RED:** [CI #40462315394](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40462315394) reproducible **1 FAIL / 337** JVM tests when an explicit ingredient absent from the shopping basket was silently dropped. **FIRST GREEN attempt:** [CI #40462792576](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40462792576) failed AndroidTest compilation from one invalid new test import, with app build/domain tests otherwise passing; corrected import. **Current exact executable SHA `426203dd1330ddb4fb5be39b34ca5009e5020401`:** [GitHub CI #40463097230](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40463097230) static-and-unit **SUCCESS** (domain JVM, debug APK and evidence exports); Android emulator **SUCCESS 78/78 tests, 0 failed/skipped; 8/8 OS-level force-stop → cold-relaunch PASS**. First emulator [CI #40463097230](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40463097230) failed three stale UI copy assertions (new pantry text), while the new pantry-selection Android test itself passed; expected copy updated in two Android test files. **Final exact executable SHA `edbe05cb475ea679b2f576a921e3c45f32c361b2`, [CI #40464156225](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40464156225) BOTH jobs SUCCESS:** 337/337 JVM tests, debug APK + evidence exports, 78/78 emulator UI tests and 8/8 cold-relaunch OS checks. This source SHA is different from the preceding pre-UI-copy SHA. New tests `RecipeConstructorProductSelectionTest.kt` and `RecipeReplacementPantryAndroidTest.kt` added. Source contract [RECIPE_CONSTRUCTOR_CONTRACT.md](docs/RECIPE_CONSTRUCTOR_CONTRACT.md) and [CONTEXT.md](CONTEXT.md) updated.

**Release gates stay separate:** 91/150 documentary M2 verified in prior branch history (59 pending); no new recipe source reviews added by this feature. Nutritional adequacy M3, full retailer price/package validation M4, physical handset M5, and reproducibly signed release APK M6 are NOT closed by a debug APK success.


## 2026-12-05 · YAR-6 seventh 25-candidate batch · cumulative exact-SHA PASS

Рабочая ветка `m4/integrated-retail-20261022`, draft PR #3. Проверены **25 ранее ожидавших авторских рецептов**: 14 сопоставлены с независимыми опубликованными методами, 11 оставлены pending с конкретными несовпадениями метода или пищевого базиса. В [`M2_YAR6_BULK25_20261205.md`](docs/qa/M2_YAR6_BULK25_20261205.md) приведены источники, адаптации, сырьевые K/P/F/C и оба SHA для принятых записей. Изменены четыре авторских рецептурных файла: применены опубликованные последовательности приготовления, исправлено использование перечисленного масла, снято несовпадение lemon flesh/juice из принятого рецепта и добавлены безопасные температуры для сырой птицы/рыбы. Регистр не перезаписывает прежние 91 записи.

**Кумулятивный exact-SHA PASS:** седьмая партия включена в source/test SHA 5677a3ace0aa2df42f062c0ee27d7c8f2ce081aa и [Android CI #47569470314](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47569470314), где прошли оба job: 347/347 JVM, debug APK и exports, 78/78 Android instrumentation и эмуляторный force-stop/cold relaunch. Совместная очередь партии 7 и последующей партии 8 зафиксировала 118/150 reviewed / 32 pending в artifact [#15953443608](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47569470314/artifacts/15953443608). Локальные Python/audit проверки седьмого пакета перечислены выше; эмулятор не означает физический телефон. Последующий checkpoint седьмой партии superseded текущим подтвержденным статусом 133/150.

## 2026-12-05 · YAR-6 ninth 20-candidate documentary batch · exact-SHA Gauntlet PASS

The ninth batch examined 20 previously pending authored recipes. Fifteen source-method comparisons were accepted into the documentary registry and five remain pending with explicit method or ingredient-basis mismatches. Together with the exact eighth-batch baseline, the current status is **133/150 DOCUMENTARY_REVIEWED, 17 PENDING_DOCUMENTARY_REVIEW**; generated templates are excluded. [Detailed method and raw-input arithmetic report](docs/qa/M2_YAR6_BULK20_NINTH_20261205.md).

**Exact source/test SHA 877ea96c6fa0ac24ee3781c9d7b26d7ebe5b1c28:** [Android CI #47575397562](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47575397562), both static-and-unit and emulator-smoke jobs PASS. JVM tests **353/353**, debug APK and evidence exports PASS, Android instrumentation **78/78** with zero failed/skipped; ADB emulator OS force-stop to cold relaunch **8/8 PASS**. The resulting [documentary queue artifact](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47575397562/artifacts/15955848503) was parsed as exactly 150 rows, 133 reviewed and 17 pending. [Debug APK artifact](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47575397562/artifacts/15956321846).

The first candidate run #47574467559 failed 3/353 JVM assertions before APK/emulator gates: two outdated historical source-triage queue counts and one test that incorrectly required pork's 63 °C endpoint and three-minute rest in the same step. The correction changed the test expectations only; the exact follow-up SHA passed. The failure remains recorded in the QA report.

**Parallel milestone evidence on the same source SHA:** production planner week export = 7 days / 21 meals / 34 ingredients; [M4 public-price run #47575397579](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47575397579) read 34/35 pages, with 29/34 needed ingredients covered by complete price/package rows and known package subtotal 5,288.59 RUB. Banana, egg, oil, pork and salmon still block a full basket price. [M5 artifact](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47575397562/artifacts/15955989583) explicitly records EMULATOR and physical_android_verified=false. [M6 run #47575397646](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47575397646) passed unsigned release packaging and ephemeral CI signing smoke; permanent release signing remains unavailable.

M2 stays OPEN with 17 distinct authored methods to review. Documentary sources and raw-input arithmetic do not demonstrate measured cooked yield, finished-food nutrient retention, full diet adequacy, package-label/allergen trace clearance, or real-phone QA. No requirement to physically cook all 150 recipes.


## 2026-12-05 · YAR-6 tenth documentary batch · exact-SHA Gauntlet PASS

Six of the previous 17 pending methods were reviewed against named published home-cooking sources, recipe fingerprints, captured method excerpts and independent raw-input K/P/F/C arithmetic. The exact pass admits `cur_chickpea_salad`, `cur_chickpea_broccoli_skilet`, `cur_chickpea_veg_patties`, `cur_lentil_cucumber_salad`, `cur_salmon_lentil_salad` and `b4_egg_cucumber_buckwheat_breakfast`; the latest count is **139/150 DOCUMENTARY_REVIEWED, 11 PENDING**. Method adaptations and limits: [batch-ten QA report](docs/qa/M2_YAR6_BULK20_TENTH_20261205.md).

**Exact source/test SHA `6822f86645296a4f63826c8c35ae715d55b531ec`:** [Android CI #47579668778](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47579668778), both jobs PASS: 357/357 JVM tests, debug APK/evidence exports, production week export, 78/78 Android instrumentation and 8/8 emulator OS force-stop→cold-relaunch. The [150-row documentary queue](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47579668778/artifacts/15958031576) was downloaded and independently parsed as 139 reviewed / 11 pending. [Debug APK](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47579668778/artifacts/15957896684); [M5 evidence](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47579668778/artifacts/15958356008) records an emulator, not a physical handset.

**Gauntlet correction:** first batch-ten implementation SHA `66369df70c6922eee306c72dc244c6854aedc9d5` passed M4/M6 but Android run [#47579218110](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47579218110) failed one stale historical test asserting that `cur_chickpea_salad` was still unreviewed. Corrected the assertion in `6822f86`; the recipe evidence was unchanged. Exact retry #47579668778 passed. Current same-source M4 run [#47579668719](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47579668719) confirmed public rice and buckwheat pack prices only; current M6 run [#47579668642](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47579668642) produced an unsigned, explicitly non-installable release artifact. M3 adequacy, full M4 week pricing, physical M5 and signed installable M6 remain open.

M2 stays OPEN with 11 distinct authored methods pending. Raw-input nutrient arithmetic is not cooked-yield or finished-food laboratory evidence; local excerpt hashes do not authenticate source HTML. No physical cooking of all 150 recipes is required.


## Historical checkpoint · 2026-12-06 · YAR-6 thirteenth documentary batch · SHA `b48ae61`

Four remaining authored methods were source-compared and registered with recipe/method fingerprints, source excerpt hashes, independent raw-input macro arithmetic and regression tests. Unsupported cooked yield, nutrient retention, retail SKU composition and allergen traces remain explicitly UNKNOWN; the source excerpt hashes protect the local evidence record, not publisher HTML authenticity. Details: [thirteenth batch QA report](docs/qa/M2_YAR6_BULK20_THIRTEENTH_20261206.md).

**Exact source/test SHA `b48ae613f2f625702a52fa61aecabef58c86a946`:** [Android CI #47594024587](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024587), both jobs PASS. JVM/static and debug APK/evidence exports passed; Android emulator instrumentation **78/78, 0 failed / 0 skipped**; ADB OS force-stop → cold relaunch **8/8 PASS**. The [documentary queue artifact #15964531276](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024587/artifacts/15964531276) was downloaded and independently parsed as **150/150 DOCUMENTARY_REVIEWED, 0 pending**. This closes the documentary-method subgate, not full M2 or release acceptance.

The same Android run's [M3 actual-week artifact #15964850238](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024587/artifacts/15964850238) reports 7 days / 21 meals / 31 ingredients; preliminary raw macro distribution is inside the descriptive adult AMDR reference for 7/7 days. `dietary_adequacy_verified=false`, cooked yield/retention remains unverified, and the result is `PASS_AGGREGATION_ONLY`.

Independent [M4 source run #47594024614](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024614), artifact [#15964136807](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024614/artifacts/15964136807), read 35 public product pages: 34 yielded verified public price evidence, with 27/31 week ingredients having computable price-and-pack-count rows and 30 observed package prices. The known subtotal is **570,297 kopeks (5,702.97 RUB)**, already above the 356 RUB fixture budget; missing conversions are banana/egg/oil and salmon has no verified current price. It is not a complete week total or checkout quote.

The [M5 artifact #15964861072](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024587/artifacts/15964861072) confirms EMULATOR and `physical_android_verified=false`; a physical handset was not tested. [M6 run #47594024642](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024642) and artifact [#15963528118](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024642/artifacts/15963528118) confirm unsigned/non-installable packaging and an ephemeral test signer only; public signing remains blocked. The exact Android CI has a debug APK artifact [#15964326863](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47594024587/artifacts/15964326863).

**Gauntlet corrections:** initial candidate SHA `5ade32e39ab792d97fdf8b3692a78083fb08a699` failed 25 JVM assertions because two frozen method snapshot hashes did not match runtime-expanded source URLs. Recomputed the hashes and test fixtures without weakening acceptance; exact SHA `b48ae61` passed. The first exact-CI attempt stopped before tests after Maven Central HTTP 429; rerunning the same workflow at the same SHA passed.

**Open gates at that checkpoint:** full M2 cooked-output/retention and SKU/trace evidence; M3 proven dietary adequacy and whole-week affordability; M4 source-backed package conversion and salmon price; M5 physical Android; M6 persistent release signing and final acceptance. These values were superseded by the exact-SHA follow-up in [the current QA report](docs/qa/GAUNTLET_20261206_879C4E9.md): salmon now has a public price observation, while banana/egg/oil purchase counts remain UNKNOWN.

## Superseded follow-up · 2026-12-06 · exact SHA `879c4e9`

This earlier checkpoint is retained as history. It is superseded by the current source/test checkpoint at the top of this file and [Gauntlet report `261b80e`](docs/qa/GAUNTLET_20261206_261B80E.md).

[Android CI #47603987415](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47603987415), attempt 2, passed JVM/APK/evidence export and emulator smoke: **80/80 instrumentation, 8/8 ADB cold-restart steps**. The first attempt stopped on Maven Central HTTP 429 before tests; no source change preceded the successful retry.

M2 remains first unfinished: documentary method source gate 150/150 is closed, but the fresh queue has no finished-yield fields populated and the M3 audit reports zero fully independently accepted recipes. Continue with applicable published yield/retention estimates for a distinct recipe subset; record only source-supported values and preserve UNKNOWN otherwise. Do not require physical preparation of all 150 meals.

M4 run [#47603987538](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47603987538) read public prices on 35/35 pages and confirmed salmon 700g at 2,099.99 ₽. Exact weekly coverage is 28/31 ingredients, known subtotal 7,802.96 ₽, full total UNKNOWN because of banana/egg/oil conversions. M3 adequacy and full-week affordability, physical M5, persistent signing and final acceptance remain open. Full artifact digests and limits: [QA report](docs/qa/GAUNTLET_20261206_879C4E9.md).
# 2026-12-16 exact-SHA Android follow-up

On `8b059a990031fbfe40d7a3014d38c25d7ba5da15`, M4 Lenta official MCP live
adapter audit, M4 production-week eligibility gate, M6 update/package job, and
static/JVM Android CI passed. The follow-up `1a2f85f8268c1509b25b917c717b01cdfa90bba9`
passed static/JVM; 151/152 API 35 instrumentation tests passed and the
separate emulator OS force-stop/cold-relaunch probe passed 31 steps. The
unsupported-store UI test correction on `7f931b206d76333365c9116b37073e11ab09e07e`
still left one failing instrumentation test; its cold-relaunch probe passed
31/31 and M6 update/profile restoration passed.

The same SHA passed a live production Android Lenta audit: eight ingredient
queries from a real weekly planner input, 35 product candidates and 20 exact
mass/price offers. The live response exposed three banana-flavoured packaged
foods incorrectly priced as raw bananas. The price and ingredient matchers
now require a fresh-banana listing, with regressions for the observed product
names. Latest local Android UI test starts with both Magnit and Pyaterochka and
removes Magnit directly, avoiding the invalid empty-store intermediate state.
Exact source/test SHA `9ecd08e17bb70425ed3b3b3b5c985d6fa48e4209` is pushed with
the banana filter and UI test stabilization; exact CI and live rerun are the
next gate. M4 and MVP
remain OPEN; eight queries do not confirm complete basket coverage or weekly
affordability.
