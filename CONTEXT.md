# CONTEXT.md · FoodPlan AI: постоянные требования и продуктовые решения

**Дата последнего уточнения: 2026-12-16. Статус: AUTHORITATIVE PRODUCT CONTEXT.**

## Latest continuation checkpoint · 2026-12-16 · code/test SHA `3f22c130`

Working code is on draft PR #3 branch `m4/integrated-retail-20261022` at exact
SHA [`3f22c13017614200b20c1f4cc525ca6ab0090837`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/3f22c13017614200b20c1f4cc525ca6ab0090837).
The old helper branch `codex/foodplan-store-e2e-4e83` is stale at `b75623c1`;
do not push work to it. Android CI
[#49724674741](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741)
passed static/JVM, debug APK and **157/157 Android instrumentation tests**.
The independent ADB force-stop/cold relaunch probe passed **31/31 steps** on
the emulator. M5 evidence artifact
[#16967395591](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741/artifacts/16967395591),
SHA-256 `67b952d94b8d7d18d00724fde1e1e94b4e7eb7e418176e5054918fe7404829b7`;
actual app UI screenshots artifact
[#16967370270](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741/artifacts/16967370270),
SHA-256 `c8333f58480eb7cbb18a693a0384e37a9da82ab015d9c5b8845602fb5040647d`.
This is emulator evidence, not physical-device QA. Screenshots show the real
Products/Recipes/Settings interface and truthful UNKNOWN prices for the 100 ₽
Pyaterochka case.

The regression `branchStockClampsWeightedSaleQuantaBeforeApplyingStep` is now
compiled and covered by this exact CI. It asserts that stock 6, max 40, step 2
caps purchase at three whole sale quanta. M6 previous-APK update/profile restore
passed on exact SHA in run
[#49724674730](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674730);
the disposable signer output is not a distributable APK.

The full public search audit on this SHA completed 37/37 anonymous queries and
found 789 unique public SKU references / 897 visible result references:
[#49727316024](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727316024),
artifact [#16966744232](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727316024/artifacts/16966744232),
SHA-256 `e42f53456a634997971568c70ed24d968492c3dab8ef5c97b9ec4dbd0843b352`.
This search-only evidence has **zero** address-specific prices, confirmed
ingredient-to-SKU equivalences, or package labels; the M4 release gate remains
FAIL/OPEN.

Separate exact-SHA live Android audit [#49727977533](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727977533)
on `3f22c130` passed JUnit and API-35 instrumentation at alias 704. It queried
the same eight planner needs, parsed 27 candidates, and returned 18 exact-price
offers, including four weighed products. Parsed-only artifact
[#16967790091](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727977533/artifacts/16967790091),
SHA-256 `e157c9e7160f237719dd439a9fc2cc6ba0c5704a95dbbddd24952cddfdded211`.
The earlier live run [#49716854398](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49716854398)
provided the same partial source evidence on `bfabd2b7`. Neither live run scans
the full production week; full-week price remains UNKNOWN. The M4
production-week gate [#49724674804](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674804)
still reports 7 days / 21 meals / 31 needs and UNKNOWN whole-week cost.
M4/MVP and permanent release signing remain OPEN; no physical-device test or
signed distributable APK is claimed.

The tested live audit at `3f22c130` covered only eight needs. Commit `2ebb20ab`
expands the audit to all distinct ingredients in the production week and logs
per-ingredient offer gaps. Android CI [#49729469120](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49729469120)
passed on same-SHA rerun: `OK (157 tests)`, instrumentation code `-1`, M5
force-stop/cold relaunch 31/31. The first attempt had one store-switch UI
timeout; the rerun passed, so it was not reproducible, though the cause of the
first timeout is not established. UI screenshot artifact `16969904275`,
SHA-256 `e8c1c1d81d55f1fcb2bf47aba0e7c0d25c9c8c6ac381dcbbf14aebf0964b8ae6`;
M5 proof artifact `16970547467`, SHA-256
`cbb67039729edf141c84deaf0f7c151ba1b410e628954a5a8c3ef80282391fc2`.
Full-week parser run [#49736427398](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49736427398)
completed 31/31 queries but exposed false prepared/pet-food matches among its
114 price-shaped offers. Commit `ec2bcffc` adds fail-closed exclusions and
regression tests; exact Android CI `#50313814598` passed 157/157 and M5
31/31. The Lenta live rerun `#50317905758` failed before producing observations
because the catalog did not answer all requests. A bounded transport retry and
completed-query diagnostics are being added now. Do not use any of the first
run's raw offer counts in basket pricing. Physical-device and durable
release-signing checks remain open.

## Historical implementation and compile fixes · Lenta weighed sales · 2026-12-16

Committed implementation SHA
[`972372bd1b696a1b304164a540660a7958c00e6a`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/972372bd1b696a1b304164a540660a7958c00e6a)
is on remote branch `codex/lenta-weight-quanta-20261216`; compile correction
[`c78dab3b8dc0f86a040a839ffee08bb8a4eb851e`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/c78dab3b8dc0f86a040a839ffee08bb8a4eb851e)
is pushed to the same branch. First Android CI
[#49714526795](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49714526795)
failed at `:app:compileDebugKotlin` because Kotlin would not smart-cast
nullable properties from the domain module; the fix binds them to local values.
The next CI [#49715267905](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49715267905)
compiled production app and domain tests, then failed compiling the new UI test
because it missed an enum import. This was fixed in
[`641901f6af40e433cf4f12787424a1424c4b4131`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/641901f6af40e433cf4f12787424a1424c4b4131);
standard Android CI static/JVM/APK/M2/M3 steps passed on tree `a7f92480`, with
emulator UI still running. The opt-in live parser run
[#49715960894](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49715960894)
found a nullable-property smart-cast in the live audit test, fixed on
[`f68021271ccc4e3630b153f91b706e800121d0b8`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f68021271ccc4e3630b153f91b706e800121d0b8).
Live run must be repeated on that test-fix SHA; UI suite result is pending.
The M4 public chain price gate [#49714532101](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49714532101)
passed on implementation tree `80ac69ff`, exported 7 days / 21 meals / 31
needs, and still reports full-week cost/affordability as UNKNOWN. It does not
compile the Android app or exercise weighted Lenta details.
adds exact first-party Lenta weight-sale details to the production parser and
carries purchase quantum count, limits, cost and surplus through the shared
retailer offer model, basket optimization, DataStore and Products UI. The UI
uses a quantity label (`× 700 г`) rather than claiming the measured sale
quantum is a sealed package. Adapter, domain, DataStore and UI regressions are
authored. This SHA is local only and has **not yet been tested**; local Gradle
and Android SDK are unavailable, so GitHub Actions is the required verification
path. The live query only reads official public detail/search tools; no profile,
cart, checkout, login or raw source response is used.

The current official `tools/list` description confirms `storefront_product_details`
returns `saleLimit.min/max/step` and `stock` in cart quantity quanta for weighed
products. The cart schema confirms requested quantities are multiples of
`step`; these values are not grams. The adapter derives whole sale mass/cost by
multiplying `weightGrams` and the displayed base-quantum price by `step`, and
limits the offer to `min(saleLimit.max, stock)` rounded down by that step.
`stepGrams` and `quantityUnit` are legacy fields.

**Next action:** rerun Android CI plus the opt-in live Lenta
Android audit on API 35 and the M4 public-chain gate, inspect all outcomes, fix
and rerun failures. Until then this implementation is unverified. M4/MVP remain
OPEN, and whole-week price coverage remains UNKNOWN.

## Historical checkpoint · parser matcher and Android suite · `a1adfec9`

Exact code/test SHA is
[`a1adfec9436ec3fbe8c22249b0895ad7082253b0`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a1adfec9436ec3fbe8c22249b0895ad7082253b0)
on local branch `codex/foodplan-store-e2e-4e83`, pushed to
`m4/integrated-retail-20261022`, draft PR #3. The separate `/workspace/foodplan-ai`
checkout with user changes remains untouched.

Exact Android CI [#49707897500](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500)
passed static/JVM, debug APK, **152/152 Android instrumentation tests**, and
**31/31 Android emulator OS force-stop/cold-relaunch steps**. M5 evidence
[#16960565122](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500/artifacts/16960565122),
SHA-256 `87899e7e8e9e845b69973ba184e78672b5dd7f2fa136d27f3daab35e9328718b`;
UI screenshots [#16960200290](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500/artifacts/16960200290),
SHA-256 `dcaffdd705b4a279dc0abc2daf6b86b36341f18ad1e61dec2b9203543428f8b5`.
These are emulator results, not physical-device QA. M6 installed-update/profile
restore passed on [#49707897641](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897641).

The production Lenta adapter passed its live Android audit on the exact SHA in
[#49707913549](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707913549):
8 queries from a production 7-day plan at user-selected public alias 704 in
Saint Petersburg, 27 candidates and 14 mass+price package offers. Observed
prepared broccoli puree/mix and pepper bruschetta were filtered; banana offers
remain 0 in this selected subset. M4 price gate
[#49707897631](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897631)
passed, producing 7 days / 21 meals / 31 shopping needs while incomplete
whole-week cost remains UNKNOWN.

At this checkpoint, the weighed-sale detail path was the next task. It was
implemented later: the production adapter now carries validated quantum price,
minimum/maximum, stock limit and remainder through the basket and Products UI.
Exact Android CI passed at `3f22c130`. Current live coverage still has only the
eight-ingredient sample and the full week remains UNKNOWN; see the latest
continuation checkpoint at the top of this file.

The previous Android attempt on `fa8a9f11` passed 151/152. Its only failure was
a test predicate expecting both stores in a week seeded with only Magnit; the
saved app state correctly contained only Magnit. The predicate is corrected on
the current SHA and all 152 tests now pass. Local Gradle is unavailable; exact
GitHub Actions runs are the executable verification path.

## New M4 source · Lenta Tech official MCP · multi-ingredient app integration

The official Lenta Tech endpoint `https://mcp.lenta.com/mcp` and its own public
tool description were reachable without credentials. It advertises city store
listing, resolving a public shop address to a storefront `aliasId`, and product
search by that selected store. The official integration is documented at
[`lenta.tech`](https://lenta.tech/mediacenter/novosti-lenta-tech/lenta-tech-podklyuchila-mcp-server-dlya-pokupok-cherez-ii-pomoshhnikov)
and the server's own schema page at [`mcp.lenta.com/mcp`](https://mcp.lenta.com/mcp).
A direct anonymous read returned the Saint Petersburg store directory, resolved
public shop code `0704` to alias `704`, and returned oatmeal products with
visible pack mass, prices, price types and store stock. This is source
verification, not the app's live emulator evidence.

An Android read-only client is integrated into the ordinary Products flow. It
asks for a public Lenta branch from the city store directory (never a
home address), resolves that branch, searches the catalog with its alias, and
stores only offers for the selected branch. A branch/city change clears old
Lenta offers. `priceType=card` uses `priceRegular`; no card discount is assumed.
Only offers whose product title and catalog `package` agree on mass become
whole-package quotes. The client never invokes profile, cart-link or checkout tools, never
uses credentials, and never saves raw MCP responses; missing, loyalty-only or
ambiguous values stay unknown. On exact SHA `a1adfec9`, the opt-in audit passed
against public alias `704` with 8 production planner needs, 27 candidates and
14 package offers. Live search exposed false broccoli puree/mix and pepper
bruschetta matches; all are regression cases and are filtered from price
offers. Loose fruit and vegetables remain unpriced until a first-party
weight-sale conversion is implemented and verified.

M4 now has a manually dispatched, opt-in Android Emulator audit for the actual
production VkusVill adapter, added as a conditional job on the existing
registered M4 search workflow. It reads only `robots.txt` and permitted search
pages, observes the adapter's crawl delay, and stores parsed metadata without raw
HTML. It is not part of ordinary CI. Exact source/test SHA
`89b4d1c8` passed the live app adapter audit [#49679436849](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49679436849): API 35 emulator, 1/1 instrumentation test, two searches complete, 13 cards, 11 mass+visible per-item price offers. Availability remains UNKNOWN; SKU/allergen identity, checkout and local stock are not verified. Parsed evidence artifact
[#16945706017](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49679436849/artifacts/16945706017), SHA-256 `5f1cf4f5e593d8e7eb02b8e62159e8ef949a91cac6937a56c83e4f5a6cc694ff`. Full source table and test limits: [live adapter QA](docs/qa/M4_VKUSVILL_ANDROID_LIVE_ADAPTER_20261216_89B4D1C8.md).

A separate new workflow was rejected by the Actions API with
404 because GitHub had not registered it from the default branch; reusing the
existing manual workflow avoided changing `main` or bypassing that rule. The
first adapter harness run then exposed relative working-directory loss between
emulator script lines; absolute paths fixed it and the exact-SHA live rerun passed.
The earlier live Python scan found 37/37 ingredient searches
and 897 candidate links, but those are discovery references, not verified prices
or package offers.

Live Magnit run [#49676884913](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49676884913)
completed at base SHA `5f227c26`. It read 35/35 official product pages and observed
prices on 35/35, but the actual generated week still has 28/31 exact package-count
rows. The 28 exact package subtotal is 8,054.58 ₽, already above the 356 ₽ test
budget; three produce/recipe-unit conversions remain unresolved (banana, egg,
oil). A sourced-model partial range is 8,402.29 ₽ but is explicitly not a full
week total, checkout price or budget-verified basket. The separate 356 ₽ optimizer
result chose 7 products for 345.93 ₽ and left 25 ingredient needs uncovered; it is
not a nutritionally complete week. Full total, checkout price, local stock,
allergen labels and nutritional adequacy remain UNKNOWN/unverified. Artifact
[#16944368233](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49676884913/artifacts/16944368233),
ZIP SHA-256 `a0c6b3618b5070eb3d8ba2adaa50ad45a2421c7404668de69b690a59e31c7ad5`.

Direct Perekrestok, 5ka and Lenta checks returned HTTP 403 from this environment;
this does not establish their robots/terms. 5ka's published user agreement
prohibits scripts that alter or accelerate site use, so it is not an approved
direct-site scraper source. No 403 bypass or speculative scraper was added.
Lenta's separately published official MCP storefront was later verified and is
documented above; this does not convert the direct-site 403 into permission to
scrape its website. M4 remains OPEN.

Follow-up quality issue from the real VkusVill cards: the name matcher also
classified sweetened/crunchy oat cereal as a price offer for plain recipe oats.
A strict price-only matcher now excludes honey/sugar/chocolate/nut/fruit and
crunchy prepared variants while keeping them as visible search candidates. New
domain + Android fixture tests and a live-emulator assertion cover this. This
exact follow-up SHA `add74f51` passed the manual live adapter run
[#49681572419](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49681572419): 2/2 searches, 13 candidates, **10** exact mass+per-item-price offers; sweetened/honey crunchy oats remained candidates but failed the price offer filter. Instrumentation passed 1/1; parsed artifact [#16947046705](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49681572419/artifacts/16947046705), SHA-256 `e2996c135638ed79ddcd71fb5d08f90ced7f1ff2b6d4e07f2c8945c85070f79b`. Standard Android CI static/JVM + debug APK passed; full emulator UI smoke is still running. Prior SHA `89b4d1c8` truthfully records 11 offers before this filter.

## Previous code checkpoint · 15 Dec 2026 · verified SHA 11601f59

Current exact source/test SHA [`11601f59b67bb75b83f84fba745d000aa18ed349`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/11601f59b67bb75b83f84fba745d000aa18ed349), branch `m4/integrated-retail-20261022`, draft PR #3. Android CI [#49669712428](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428) passed JVM/debug build, **142/142 Android instrumentation tests**, and **31/31 M5 emulator OS force-stop/cold-relaunch steps**. UI screenshots [#16941783112](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428/artifacts/16941783112), ZIP SHA-256 `a1d44a8849767c5d9667945b6bd31fb6b76a31924a728f4699ea582550952905`; M5 evidence [#16942223652](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428/artifacts/16942223652), ZIP SHA-256 `1f29f5a97fac0ca7ff441182d73d5cb3e07b92d4bc7ffc30ec1e6cb7f00fcfc7`. Emulator only; physical-device QA remains open.

**Retail parser:** permitted VkusVill public search now produces an exact per-package quote from visible current card price `₽/шт` only when that same card title explicitly gives package mass. SKU #64315 “Хлопья овсяные, 400 г” displayed 65 ₽/шт; basket math for 650 g need is 2 packs, 130 ₽, 150 g leftover. Availability remains UNKNOWN and this is not a checkout-confirmed price. SKU #1248 at 54 ₽/400 g is excluded from planning due to supplier ambiguity. Chicken SKU #488 at 695 ₽/kg remains reference-only because package mass is unknown. `/goods/` remains robots-disallowed/HTTP 401; no bypass. The UI regression confirms VkusVill quote persistence through ProfileStore snapshot decoding, alongside Magnit offers. Full-week VkusVill pricing remains UNKNOWN; see [M4 parser QA](docs/qa/M4_VKUSVILL_ROBOTS_GATE_20261215.md).

M4 PR gate [#49669712429](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712429) passed offline; it did not read live retailer pages. M6 update/profile restore [#49669712376](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712376) passed on an emulator with a disposable signer; artifact [#16941009309](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712376/artifacts/16941009309) is unsigned and non-installable. Production signing and physical-device update remain unverified.

M2 documentary methods and raw K/P/F/C remain **150/150 PASS**; cooked-component audit contains **9 calculations**. Whole-dish yield/cooked nutrition, nutritional adequacy and exact-SKU allergen/trace labels remain OPEN. M3 production export remains 7 days / 21 meals / 31 needs; full-week retail price UNKNOWN. Emulator results do not claim physical-device coverage.

## Previous checkpoint · 15 Dec 2026 · verified SHA 58f100a9

At the previous checkpoint, code/test SHA [`58f100a98ec41d3a4c68b5cfa9530e918d562153`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/58f100a98ec41d3a4c68b5cfa9530e918d562153) on branch `m4/integrated-retail-20261022` passed Android CI [#49643057630](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057630): JVM/debug APK, **138/138 Android instrumentation tests**, and **31/31 M5 emulator OS force-stop/cold-relaunch steps**. UI screenshots [artifact #16930726640](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057630/artifacts/16930726640), ZIP SHA-256 `e57d8e5af11e7204d4ef96775783c3fcaeb1ea4da9dd253ffe0fdb68b19cf3e2`; M5 evidence [artifact #16931147229](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057630/artifacts/16931147229), ZIP SHA-256 `584a08931b8530bfbe659ce22d9c40d74f4bac86414979d238c629a824eb1109`. Emulator only; no physical-device claim.

The exact run reports M2 documentary methods **150/150 PASS**, raw K/P/F/C **150/150 PASS**, and independently recalculated cooked components **9**; M2 remains OPEN for whole-dish yield/cooked nutrition, exact current package allergen/trace labels, and nutritional adequacy. Production planner export was **7 days / 21 meals / 31 ingredient needs** with `price status UNKNOWN` (aggregation evidence only). The M3 audit schema now labels M2 gates `NOT_EVALUATED_BY_THIS_AUDIT` and separately reports whole-dish yield coverage; M4 tests confirm the renamed schema and reject the former ambiguous field. Full-week retail cost remains UNKNOWN. M4 PR gate [#49643057261](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057261) passed offline; PR guard skipped public price reads. Separate live run [#49147557408](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49147557408) remains latest live price evidence: 35/35 Magnit pages, 28/31 exact mass-pack coverage, known subtotal ₽7,847.58, full total unknown.

Retail parser update on `58f100a9`: VkusVill name discovery now applies robots wildcard and longest-rule precedence to each exact search URL and fails closed on a denied query. Exact Android CI added two parser regression tests (138 total instrumentation tests). Current source checks found public search allowed, while a hyphenated `/goods/` card is robots-disallowed and returns HTTP 401. VkusVill remains name-only; no price or package evidence is inferred from candidates. See [M4 VkusVill robots gate](docs/qa/M4_VKUSVILL_ROBOTS_GATE_20261215.md).

M6 latest packaging/update run [#49643057282](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057282) passed. The previous confirmed APK metadata and status remain: `com.foodplan.ai`, versionCode 9, SHA-256 `f9b7b706c48c40ae0bd4c1cf3243c75e145a663abce08ca83cf163e753589d53`; unsigned/non-installable for distribution. Production signing and physical-device update remain unverified; release remains BLOCKED.

The immediately preceding code/UI checkpoint is [9c1904ee](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/9c1904eea8a2d46a9eb2fc527105aa531e0b84ff); its screen-fit fix was revalidated in the new exact-SHA Android run above.

### Новая проверка exact SHA 9c1904ee · 13 Dec 2026

Код и UI исправление в [draft PR #3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3): короткая строка «На N чел. · … · КБЖУ на 1 чел.» объединена с существующей строкой меню. Ранее отдельная дополнительная строка сдвигала карточку блюда под нижнюю панель на маленьком экране; на новом фактическом скриншоте карточка снова видна. Android CI [#49152078967](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078967) прошёл **136/136 UI tests** и **31/31 M5 force-stop/cold-relaunch**. Скриншоты [artifact #16693017907](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078967/artifacts/16693017907), ZIP SHA-256 `b2bf86349a8324bfec125612eba16183b1fef4eec6d877ceb34c641372084c6d`; M5 [artifact #16693475420](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078967/artifacts/16693475420), SHA-256 `305ed81f2ab8ab7e7366e660ea3d9cdd126f21e32a097d4137a27ec62ec77124`. Эмулятор, не физическое устройство.

M2 exact CI gates в том же run: документарные методы **150/150 PASS**, raw K/P/F/C **150/150 PASS**, 9 cooked-component calculations. Это не закрывает whole-dish yield/cooked nutrition и SKU-specific аллергенные следы. M4 PR gate [#49152078956](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078956) прошёл офлайн, public reads skipped; manual live evidence остаётся 35/35 страниц, exact mass-pack coverage 28/31 и полный итог UNKNOWN. M6 [#49152078985](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078985) прошёл update/profile restore 8→9 на эмуляторе ephemeral signer; APK unsigned/non-installable. Release остаётся BLOCKED.

Cloud checkout `codex/foodplan-store-e2e-4e83` отслеживает
`origin/m4/integrated-retail-20261022`, draft PR #3. Точный кодовый SHA
[`10c90e57596f6806b275ef9220a70a199f1c240f`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/10c90e57596f6806b275ef9220a70a199f1c240f).
Android CI [#49143951736](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736)
прошёл static/JVM и debug APK, **136/136 Android UI tests**, а также **31/31 M5
force-stop/cold-relaunch шагов** на эмуляторе. M5 evidence
[#16690121282](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736/artifacts/16690121282),
ZIP SHA-256 `f380e032b8dc8b9a5891ac4bdfe16238c32b0ee2ba5f269531190efa74c4d918`;
скриншоты работающего UI [#16689623551](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736/artifacts/16689623551),
ZIP SHA-256 `3683a6476e31df04a0e529ddf0e459c9d84b22f9ff8ad9155d7034c0867737a8`;
debug APK [#16688658269](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736/artifacts/16688658269).
Это Android-эмулятор, не физический телефон.

Текущая проверка трёх официальных VkusVill карточек через Exa закреплена в
[`docs/qa/M2_CURRENT_RETAIL_CARD_RECHECK_20261213_A08ADB99.md`](docs/qa/M2_CURRENT_RETAIL_CARD_RECHECK_20261213_A08ADB99.md).
Все три карточки содержат варианты нескольких производителей, поэтому
конкретный производитель упаковки, её этикетка и следы аллергенов не установлены.
Прямые HTTP-запросы к страницам недоступны из облачного checkout и Actions;
provider-transformed captures не выдаются за фото упаковки.

Дополнительно текущие карточки Магнита для риса, овсяных хлопьев и гречки
сохранены в [`docs/qa/M2_MAGNIT_CARD_LABEL_RECHECK_20261213_CA0D09B1.md`](docs/qa/M2_MAGNIT_CARD_LABEL_RECHECK_20261213_CA0D09B1.md).
Карточка риса объединяет производителей, овсяная не показывает состав и следы,
а гречка «Мистраль» показывает состав, но не предупреждения о следах. Точная
этикетка конкретной упаковки и лота остаётся UNKNOWN. Страница Мистраль
показывает 335 ккал/100 г, карточка Магнита — 351; Magnit не публикует EAN,
поэтому идентичность маркировки и источник этого расхождения не разрешены.

M4 PR gate [#49143951651](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951651)
прошёл offline checks; публичное чтение цен пропущено PR guard. Последний
ручной M4 live run #49100302403 на `72eff237` подтвердил 35/35 ценовых страниц,
но только 28/31 точную массовую фасовку и subtotal 7 847,58 ₽; полный итог
UNKNOWN. M6 [#49143951637](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951637)
прошёл emulator update/profile restore с одноразовой CI-подписью. Artifact
[#16689003251](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951637/artifacts/16689003251)
SHA-256 `6dc4ffe0c48f98824ad014ac3c63a519c36010dea61e5467e9280711ae17bd14`
остаётся unsigned/non-installable. Текущий код не является пользовательским релизом.

Предыдущий полностью зелёный Android SHA — `a08adb99af0fc53d4f98c7abbe29ff9660eaca6c`.
TDD test-only commit [`ca0d09b105d2cc3f2546087c66ed16489b7b3672`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/ca0d09b105d2cc3f2546087c66ed16489b7b3672)
воспроизвёл старую подпись: CI [#49141298644](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49141298644)
прошёл static/JVM и debug APK, UI результат **134/135** с единственным
ожидаемым отказом `productsScreenAcceptsDrainedMassForAUserPricedChickpeaCan`
(`3 уп. по 240 г` вместо количества банок и слитой массы); M5 прошёл **31/31**.
Исправление [`10c90e57596f6806b275ef9220a70a199f1c240f`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/10c90e57596f6806b275ef9220a70a199f1c240f)
прошло точный Android CI [#49143951736](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736):
**136/136 UI tests**, **31/31 M5**. Тест подтверждает количество банок,
слитую массу и цену после пользовательского ввода; склонение для 1, 2, 5, 11
и 21 банки проверено отдельными unit cases. Локально Android SDK/Gradle нет,
поэтому Kotlin/эмулятор проверяются облачным CI.

Локальные проверки для последнего зелёного SHA `a08adb99`: Python **250/250**,
`audit_m0.py` PASS, `audit_no_runtime_ai.py` PASS, current supplier-snapshot
verifier PASS, `git diff --check` PASS. Android compile/UI/ADB evidence — exact
GitHub CI; физический телефон не проверялся.

Открыты M2 whole-dish yield/nutrition, dietary adequacy и exact-SKU labels/traces;
M4 complete weekly cost/affordability; физическое устройство и production
signing. Следующая проверяемая работа — отдельный current-source check для
точной упаковки и маркировки товара из выбранного магазина; если карточка не
идентифицирует поставщика, оставлять безопасность UNKNOWN. Масса слитого нута,
введённая пользователем, остаётся user estimate и не разрешает автоматически
конвертировать другие продукты.

## Приоритет разработки, утверждённый 2026-12-07

Приостановить массовое наполнение каталога рецептов. Количество рецептов не
является метрикой прогресса. Приоритет — сквозная бизнес-логика персонального
рациона и объединение уже имеющихся частей приложения. Текущий порядок M1–M8
зафиксирован в `MILESTONES.md`; детальная карта фактических связей —
`docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261213.md`. Старые M0–M6 результаты остаются
историей QA и не меняют новый порядок.

### Продуктовая спецификация, подтверждённая 08.12.2026

Главный результат — работающий пользовательский путь через существующее
Android-приложение, а не новые демонстрационные экраны или рост числа рецептов.
Пищевой портрет должен различать строгие ограничения и гибкие предпочтения и
влиять на выдачу: любимые/нежелательные продукты и блюда, кухни, вкусы, способы
приготовления, аллергии/непереносимости, режим будней/выходных, число приёмов,
цели, семья, время, навык, готовность пробовать новое, повторы и готовка заранее.
Его нужно редактировать и сохранять. Аллергии, строгая диета и исключения
всегда проверяются до ранжирования, бюджета и остатков.

Профиль кухни должен представлять доступную технику и инвентарь; рецептам нужны
обязательные/необязательные инструменты и проверенные альтернативы, а также
ограничения вместимости, хранения и разогрева там, где они значимы. Пользователь
задаёт привычные магазины и максимальное число сетей на одну закупку. Магазин,
товар, цена, фасовка и пользовательский запас должны участвовать в едином
расчёте. Сумма использованных граммов не равна сумме покупки целых упаковок;
неизвестные цены, масса и ассортимент остаются UNKNOWN, пока их не подтвердит
источник или пользователь. Нельзя выдумывать цену, скидку, наличие или упаковку.

Планировщик должен детерминированно построить неделю, проверить строгие
ограничения и оборудование, рассчитать порции/КБЖУ/стоимость, оптимизировать
целые упаковки и разнообразие, использовать домашние запасы без авто-списания,
сформировать объяснимые блюда и список покупок. Замена/перегенерация дня,
порции, бюджет, магазин и инвентарь пересчитывают только зависимые результаты,
сохраняя закреплённые совместимые блюда. Feedback различает вкус, цену, время,
сложность, оборудование и доступность; одиночный отказ не становится запретом.
Сквозная проверка должна включать профили A–E и контрфакты бюджета, магазина,
оборудования, аллергена, порций, запасов и перезапуска. Этапы и открытые
критерии ведутся только в [MILESTONES.md](MILESTONES.md).

Изменение домашних запасов должно обновлять необходимое количество покупок,
сохраняя выбранные пользователем блюда. Само создание плана не списывает
запас; списание возможно только после подтверждения приготовления/расхода.
Строгие ограничения безопасности всегда предшествуют гибкому ранжированию и
экономии бюджета.

### Дополнительное подтверждение критериев MVP от 08.12.2026

Для приёмки нужна совместная работа существующих компонентов через обычный UI:
профиль и кухня → выбранные сети/бюджет/домашние запасы → детерминированная
семидневная неделя → покупаемые упаковки и честная стоимость → изменение плана
с пересчётом → сохранённое состояние после повторного запуска. Кнопки, экраны и
изолированные модели сами по себе этот путь не подтверждают.

Вместимость посуды, хранение и разогрев учитываются там, где есть подтверждённые
требования; неизвестные пределы нельзя заменять выдуманными. Стоимость
использованных порций и целых приобретаемых упаковок показывается раздельно;
неопределённая сумма остаётся UNKNOWN. При недостаточном лимите приложение
объясняет дефицит и не называет частичную корзину полноценным рационом. Проверка
взаимодействий включает профили A–E и контрфакты бюджета, магазина, аллергии,
оборудования, порций, запасов и повторного запуска. Фактические статусы и
exact-SHA доказательства ведутся в `MILESTONES.md` и функциональном аудите.

Этот файл хранит прямые решения пользователя между рабочими сессиями. Он **не** является журналом успешных тестов или заменой исходному коду. Перед следующей задачей читать **сначала `CONTEXT.md` и `MILESTONES.md`**, затем `docs/USER_JOURNEY_CONTRACT.md` и применимые спецификации.

- **Текущее выполнение и фактические PASS/FAIL:** [MILESTONES.md](MILESTONES.md).
- **Авторитетный пользовательский сценарий:** [docs/USER_JOURNEY_CONTRACT.md](docs/USER_JOURNEY_CONTRACT.md).
- **Отложенные задачи с тестируемой приёмкой:** [docs/POST_RELEASE_BACKLOG.md](docs/POST_RELEASE_BACKLOG.md).
- **Историческая последовательность до пользовательского релиза:** [docs/ROADMAP.md](docs/ROADMAP.md) сохраняет прежние M0–M6 критерии и QA контрольные точки. Она не задаёт текущую очередь. Активные этапы M1–M8 находятся в `MILESTONES.md`; не создавать конкурирующую дорожную карту.

## Current development checkpoint · 9 December 2026 · source/test SHA 3c6f343

- Existing repository xxiamadelxx-blip/foodplan-ai, branch
  m4/integrated-retail-20261022, draft PR
  [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3). Exact
  application/test commit [3c6f343](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/3c6f343760d227571d0ae028b06835fdd179453b).
- Android CI [#48223953954](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953954): static audit, JVM tests and
  debug APK PASS; 121/121 Android production-UI tests PASS. Real emulator
  force-stop/cold relaunch passed 10/10 steps. Two TIME feedback events for
  distinct recipes persisted through process death and their adaptation
  explanation appeared in the actual UI after relaunch. Emulator evidence,
  not physical-phone testing.
- Actual Android screenshots: artifact
  [#16247986495](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953954/artifacts/16247986495), 19 files. M5 evidence:
  [#16247996545](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953954/artifacts/16247996545). Debug APK (QA only):
  [#16245939343](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953954/artifacts/16245939343).
- M2 subgates in the exact run: documentary methods 150/150, raw K/P/F/C
  recalculation 150/150 across 36 ingredient IDs, cooked-component
  recalculation 9 records. Overall M2 remains OPEN: whole-dish
  yield/retention/nutrition and current exact-SKU allergen/traces evidence are
  incomplete.
- Production planner export remains 7 days / 21 meals / 31 shopping needs.
  The last actual public Magnit read is run
  [#48199795205](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48199795205): 35/35 official pages, 28/31 exact pack
  costs, known subtotal 7,745.56 ₽. Banana, egg and oil conversions and the
  full weekly total remain UNKNOWN. Current PR gate
  [#48223953877](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953877) passed offline checks; public reads were
  skipped by the PR guard, so this is not new live-price evidence.
- M6 update/profile restore
  [#48223953833](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953833) passed an installed update from versionCode
  8 to 9 and profile restoration on emulator with a disposable CI signer.
  This is not production signing or a distributable APK.
- Recipe mass expansion remains paused. MVP blockers include complete
  affordable-week evidence, dietary adequacy, exact-SKU allergen clearance,
  cookware capacity/storage/reheating, physical-device QA and production
  signing. Next: close source-backed M2/M3/M4 gaps without presenting modeled
  costs as verified prices. See [MILESTONES.md](MILESTONES.md) and
  [Gauntlet 3c6f343](docs/qa/GAUNTLET_20261209_3C6F343.md).

## Previous development checkpoint · 8 December 2026 · exact pushed head `c265db5`

- Checkout remains the existing repository `xxiamadelxx-blip/foodplan-ai`,
  branch `m4/integrated-retail-20261022`, draft PR #3. Current exact pushed head
  [`c265db5`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/c265db527d0523f1c7c45a9a5c3f7922330e33f5).
- The app adds willingness-to-try-new preference to onboarding and editable
  settings. Visual `NEVER_TRIED` tags and confirmed COOKED history affect only
  soft ranking after hard safety/diet/kitchen/time checks. Profile JSON v3
  persists the field; v1/v2 records migrate to `BALANCED`.
- Exact Android CI [#48149447070](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48149447070)
  passed static audit, JVM, debug APK and evidence exports. Emulator UI was
  **116/117**; the confirmed-purchase E2E timed out with the saved week intact
  but `pantryGrams={}`. The failure screenshot showed the normal shopping page
  without the purchase dialog; the old diagnostics did not record dialog status,
  so callback completion versus readable persistence was not distinguished.
  M5 OS force-stop/cold relaunch passed **9/9 on an emulator**.
  No physical-phone test is claimed.
- Exact M6 installed-update run
  [#48144249912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144249912)
  passed: it installed the main baseline, updated the app in place and restored
  the profile. CI used a disposable signer; production release signing remains
  unavailable.
- M4 run [#48144249930](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48144249930)
  exported **7 days / 21 meals / 31 shopping ingredients**. Prices and
  cooked-yield safety are **UNKNOWN**, so full basket affordability and
  nutritional adequacy are not established.
- Local checks on the source before the current save-result fix: Python
  **236/236**, M0 static audit, no-runtime-AI audit and `git diff --check` passed.
  This cloud shell has no local Gradle or Android SDK; use GitHub Actions for
  exact Android compile/emulator verification.
- The current worktree reads the exact purchase lot back from `ProfileStore`
  before closing the dialog, shows a success message only after that read, and
  includes purchase-dialog tags in the failure diagnostics. Exact Android
  verification is pending. A separate local Profile A production E2E remains
  preserved in `FoodPlanScenarioFlowTest.kt` and is not included in the current
  diagnostic commit.
- Profiles A–E are not all independently verified.
  Selected-store complete pricing, whole-dish nutrition/yield, exact-SKU
  allergen evidence, cookware capacity, physical Android and production
  signing remain open. Recipe expansion stays paused.

The exact preceding CI finding and read-back candidate are tracked in
`MILESTONES.md` and [Gauntlet c265db5](docs/qa/GAUNTLET_20261208_C265DB5.md);
do not treat the candidate as verified until its exact Android workflow completes.

## Previous development checkpoint · 8 December 2026 · source/test SHA 2718383

- Branch `m4/integrated-retail-20261022`; draft PR #3. Product changes remain at
  [8e7c553](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/8e7c553c81f9f47ee820fb3a03bd727daa27c3a0).
  [d166ded](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/d166dedf8f4fa8f73f5fc63fdddebb9cbfbd3357)
  fixes off-screen meal and merged-semantics test checks. Source/test commit
  [2718383](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/271838321c32d5666698353528f4c3665ae0594f)
  fixes pantry-delete callback arity and tests failed-write UX. Exact Android CI
  is pending.
- Last UI-capable CI [#48035167358](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358)
  on [522e4aa](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/522e4aa92d89596d7a2a7f17bb4778de55f9a5f5):
  static/JVM/APK and evidence exports PASS; emulator UI **104/105**; M5 OS
  force-stop/cold relaunch **8/8 PASS**. It passed portion and meal-cost checks,
  then timed out waiting for a new stock amount in DataStore. Pantry was not
  confirmed and allergy edit was not reached.
- Newer PR head [e98839c](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/e98839cbffb9765aa2e6cc4c389964de4bcf4980)
  failed Kotlin compilation in the «Убрать» callback in debug and release;
  emulator and M6 update flows did not run. This was corrected in `2718383`.
- The production Compose/DataStore flow saved 356 ₽, generated 7 days / 21 meals,
  replaced a meal, confirmed cooking, pinned a meal, refreshed one day and
  increased one portion with shopping recalculated. M4 [#48040112816](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48040112816)
  passed offline/safety; public price reads were skipped by PR guard. M6 on
  `522e4aa` passed update/profile restore with temporary signing; the later
  `e98839c` compile failure stopped that check. No distributable APK exists.
- Host Python suite **227/227** and diff check pass for `2718383`. Pyaterochka
  total remains UNKNOWN. Full affordability/nutrition adequacy, exact-SKU
  allergy evidence, profiles A–E, physical Android QA and permanent release
  signing remain open. Recipe mass expansion stays paused.
- Next: exact CI for `2718383`, then continue allergy, store, price and stock
  counterfactuals. See [Gauntlet e98839c](docs/qa/GAUNTLET_20261208_E98839C.md),
  [Gauntlet 522e4aa](docs/qa/GAUNTLET_20261208_522E4AA.md) and
  [the functional audit](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261207.md).

## Previous code checkpoint · 8 December 2026 · source/test SHA f5d5011

- Working branch `m4/integrated-retail-20261022`; draft PR #3. Code commit
  [`f5d5011295c42a33de6afd54027afe0b76d09eec`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f5d5011295c42a33de6afd54027afe0b76d09eec).
- Single-meal replacement previews now use the exact whole-week budget
  optimizer with fresh, city/store-scoped user estimates and explicit package
  sizes. They retain price-source labels; current retailer observations still
  win, and incomplete quotes stay UNKNOWN. A domain regression verifies that
  a manual package estimate changes the replacement budget result.
- The active Products screen keeps price/package editors collapsed until the
  user chooses a line; saving closes the editor and leaves the normal grocery
  list visible. The Android onboarding test clears its emulator test DataStore
  before each case. M5's ADB probes now compare distinct rows collected while
  scrolling, including verified-pack and unknown-pack rows.
- Local checks on `f5d5011`: Python **226/226**, M0 audit,
  no-runtime-AI audit and `git diff --check` PASS. Gradle/Android SDK are not
  installed in this Cloud workspace; Kotlin/JVM, APK and emulator checks await
  exact CI.
- Exact prior Android run [#47969152842](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47969152842)
  on `474a915`: static/JVM/APK succeeded; emulator UI completed **98 tests
  with 2 onboarding failures** because first-run fields were not visible. M5
  confirmed a new process and restored the three-day selection; its final
  grocery assertion found one visible row and failed before the collapsed
  editor and multi-scroll scan were added. Screenshots from the actual E2E are
  in [artifact #16127524497](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47969152842/artifacts/16127524497);
  the cold-restart evidence is [artifact #16128256896](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47969152842/artifacts/16128256896).
- M6 update/profile restore [#47969153024](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47969153024)
  passed on `474a915` with a temporary test signer; release remains unsigned.
  M4 offline gate [#47969152942](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47969152942)
  passed, but live retailer reads were skipped by the PR guard. No new current
  price observations are claimed.
- Exact CI for `f5d5011`, complete-week affordability and nutritional
  adequacy, physical-device testing and a signed release APK remain open. See
  [Gauntlet f5d5011](docs/qa/GAUNTLET_20261208_F5D5011.md).

## Previous code checkpoint · 8 December 2026 · source/test SHA 5382b81

- Working branch `m4/integrated-retail-20261022`; draft PR #3. Code commit
  [`5382b81e9954fe7dfc79964db2ab3bb33f67bf68`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/5382b81e9954fe7dfc79964db2ab3bb33f67bf68).
- M4 connected fresh user package estimates to the weekly refiner; the active
  screen passed saved price maps and callbacks into grocery rows. Local domain
  **463/463** and Python **226/226** passed. Subsequent exact Android results
  are recorded above for documentation SHA `474a915`; the emulator job
  exposed onboarding and M5 probe failures addressed by the current code.

## Previous technical checkpoint · 8 December 2026 · source/test SHA ed89fc6

- Working branch `m4/integrated-retail-20261022`; draft PR #3. Code commit
  [`ed89fc67f5ea52c1481edf42d270ecb2963dab4f`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/ed89fc67f5ea52c1481edf42d270ecb2963dab4f).
- M3 now carries user-entered product prices through the active Products screen,
  DataStore and limited-budget fallback. Each estimate is scoped to city/store,
  requires a user-declared package weight, shows full-package cost and leftover,
  and expires from calculation after 30 days. Price-only legacy records remain
  stored but are not treated as purchased packages. User input never overrides
  a current retailer observation; pieces, peel, can liquid and non-comparable
  units remain UNKNOWN.
- `ProfileStore.savePantryGrams` now clears an old expiry date because this
  quantity-only API has no date field. The production UI's explicit stock editor
  keeps the date through `savePantryItem`. E2E now has its own filesDir and
  applicationContext, so it cannot write into the installed app's DataStore.
- Local verification on `ed89fc6`: domain **459/459**, Python **226/226**,
  M0 audit, no-runtime-AI audit and whitespace check PASS. Exact Android CI is
  pending a push. On parent `a9c9d68`, [#47962105700](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105700)
  passed static/JVM/APK but the UI suite was **92/95**: E2E used a Context with
  no applicationContext (NPE), and two DataStore assertions exposed an old
  expired-date carryover. The independent M5 force-stop/cold relaunch passed
  **8/8 on an emulator**; screenshot artifact [#16124337692](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105700/artifacts/16124337692).
- M6 update/profile restore [#47962105686](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105686)
  passed with a temporary test signer. M4 offline gates [#47962105685](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47962105685)
  passed; public retailer reads were skipped by the PR guard, so no new current
  prices are claimed. Full MVP acceptance, physical-device testing and signed
  release APK remain open. See [Gauntlet ed89fc6](docs/qa/GAUNTLET_20261208_ED89FC6.md)
  and [functional audit](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261207.md).

## Previous technical checkpoint · 7 December 2026 · source/test SHA fc8c549

- Working branch `m4/integrated-retail-20261022`; draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`. Exact source/test SHA [fc8c549](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/fc8c549b672f5eb21c9e033836ca0ceabdfc113f). [Exact Gauntlet](docs/qa/GAUNTLET_20261207_FC8C549.md).
- This checkpoint adds corroboration for Magnit's 250 g "Сельский Дом" tofu: its current retail page matches an Open Food Facts image of a historical 2021 package label and a second retailer listing. The historical image has GTIN 4650190240036 and soy in the ingredients. The current package label and precautionary traces remain UNKNOWN; allergy clearance is not established, and the label's macros do not match the generic USDA record closely enough to assert equivalence. See [source screen](docs/qa/M2_MAGNIT_TOFU_SKU_LABEL_SCREEN_20261207.md).
- Local checks on this exact source SHA: Python 226/226; M0 audit PASS; no-runtime-AI audit PASS. Gradle is unavailable in this workspace; GitHub CI ran JVM tests and built the debug APK successfully.
- Exact Android CI [#47915403447](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403447): JVM/APK/static gates PASS; UI **88/88**, 0 skipped/failed on API 35 emulator; M5 OS force-stop/cold relaunch **8/8** on emulator. M2 audits: documentary methods **150/150**, raw macros **150/150**, cooked components **9 records**; M3 export **7 days / 21 meals / 31 ingredients**, `PASS_AGGREGATION_ONLY`, prices UNKNOWN. The [exact-SHA APK artifact](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403447/artifacts/16100834553) is `com.foodplan.ai`, versionCode 9, debug-signed.
- M4 offline gate [#47915403555](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403555) passed; live reads were skipped by the PR guard. A fresh manual read on documentation-only branch HEAD `0a95a85` [#47919253312](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47919253312) observed 35/35 public prices. Actual-week coverage is 28/31 exact units with 7,807.96 ₽ known subtotal; banana/egg/oil and full-week total remain UNKNOWN. [Fresh report](docs/qa/M4_PUBLIC_WEEK_PRICE_CHECK_20261207_0A95A85.md).
- M6 [#47915403504](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403504) passed the emulator update/profile-restore flow from public `main` versionCode 8 to 9; it used a one-run signer. Its unsigned/non-installable artifact is [#16103646887](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403504/artifacts/16103646887). Persistent release signing and public distribution remain BLOCKED. The signed-internal workflow is only on the draft PR branch, absent from `origin/main`, and is guarded to run on `main`; GitHub's Actions secrets-list API returns 403 to this session, so secret availability is UNKNOWN.
- M2 full acceptance, M3 dietary adequacy and complete-week affordability, M4 full-week price coverage, physical-device Android verification, and M6 persistent signing remain open. No physical device test is claimed.

## Previous technical checkpoint · 7 December 2026 · source/test SHA f4a3042


- Рабочая ветка `m4/integrated-retail-20261022`; draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3) открыт против `m2/sku-evidence-gap-inventory-20261020`. Source/test SHA [f4a304261c35894f60978781d9d7f576852dd046](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f4a304261c35894f60978781d9d7f576852dd046). [Точный Gauntlet](docs/qa/GAUNTLET_20261207_F4A3042.md).
- Добавлен восьмой source-pinned cooked-component nutrition расчёт: FDC 170093 / NDB 11674 для печёного картофеля. Для 320 г сырого картофеля 0.81 factor Bognár даёт около 259.2 г компонента, с независимой арифметикой 241.056 kcal, P 6.48 g, F 0.33696 g, C 54.8208 g. Это approximate component estimate из двух отдельных источников, не matched batch, физическое измерение или nutrition всего блюда. [Source check](docs/qa/M2_BAKED_POTATO_COOKED_COMPONENT_SOURCE_CHECK_20261207.md).
- Полный 608-символьный FDC capture хранит published date, nutrient row IDs, data-point counts и derivation IDs. Source fact SHA-256 `ade7ffb0fe02361518748a7ef17ea88155f29da920bf378109272ab435a82113`; предел валидатора source snapshot изменён с 500 до 800 символов при сохранении обязательной проверки факта и хэша.
- Android CI [#47893901761](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761) прошёл static/JVM/APK и emulator jobs: UI **88/88**, 0 failed/skipped; M5 OS force-stop/cold relaunch **8/8 на эмуляторе** [artifact #16091704818](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16091704818). Физический телефон не проверялся.
- Текущий M2 gate: documentary methods **150/150**, raw K/P/F/C **150/150** (36 ingredient IDs / 37 sources), cooked components **8/8** [method](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16094071591), [raw](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16093053812), [cooked](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16093222103). Полное блюдо, retention и точные SKU composition/traces не доказаны; M2 OPEN.
- M3 export: 7 дней / 21 блюдо / 31 ингредиент, `PASS_AGGREGATION_ONLY` [artifact #16094425746](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16094425746); индивидуальная достаточность и полная доступность по бюджету не подтверждены.
- M4 offline PR gate [#47893901752](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901752) PASS, public reads skipped защитой PR [artifact #16091284398](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901752/artifacts/16091284398). Отдельный live capture остаётся 86aa8a4: 35/35 pages, units 28/31, known subtotal 7,807.96 ₽; full-week total UNKNOWN.
- M6 [#47893901801](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901801) PASS: update с actual main versionCode 8→9 и synthetic-profile restore на emulator. Artifact [#16094545146](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901801/artifacts/16094545146) unsigned/non-installable; signer ephemeral, постоянная release-подпись и public release BLOCKED.
- Локально: Python suite **217/217**, cooked audit tests **19/19**, `git diff --check` PASS. Gradle/JVM и APK подтверждены GitHub CI; Gradle не установлен в этом workspace. Debug QA APK artifact [#16092368619](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16092368619), не release APK.
- Следующая конкретная задача: продолжить независимую M2 source review для другого cooked component или доступного exact-SKU label evidence; не повторять rice `3152910005`, cottage-cheese SKU `1000091079` или отклонённые факторы без новых первичных данных. UNKNOWN остаётся UNKNOWN.

## Предыдущая техническая контрольная точка · 07.12.2026 · source/test SHA c193907

- На c193907 exact Android CI [#47851878535](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535) прошёл, UI 88/88 и M5 8/8 на эмуляторе. На том SHA M4 live чтение ещё не выполнялось; его latest evidence относилось к 7c39d2f. Исторический отчёт: [Gauntlet c193907](docs/qa/GAUNTLET_20261207_C193907.md).

## Предыдущая техническая контрольная точка · 07.12.2026 · source/test SHA 32edc7b

- Рабочая ветка `m4/integrated-retail-20261022`, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3), base `m2/sku-evidence-gap-inventory-20261020`; точный source/test SHA [32edc7bfe240d1d9b52e4076a5ee27e6309b187a](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/32edc7bfe240d1d9b52e4076a5ee27e6309b187a). Exact-SHA отчёт: [GAUNTLET_20261207_32EDC7B.md](docs/qa/GAUNTLET_20261207_32EDC7B.md). PR открыт и не слит.
- Для `cur_mushroom_pasta` добавлены pinned USDA SR Legacy snapshots для сухой и сваренной пасты, независимый cooked-component audit и компонентная арифметика. 90 г сухой пасты × 2,45 ≈ 220,5 г оценённого сваренного компонента; cooked-record состав даёт примерно 348,39 ккал и 12,789 г белка. Это компонентная оценка, не измеренный результат FoodPlan и не КБЖУ всего блюда. Подробности: [source check](docs/qa/M2_PASTA_COOKED_COMPONENT_NUTRITION_SOURCE_CHECK_20261207.md).
- Exact CI [#47833576729](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729) прошёл JVM/domain, debug APK и Android UI suite: **87/87**, 0 пропусков и сбоев. M5 force-stop → новый PID → восстановление недели **8/8 на эмуляторе** [evidence #16067531158](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16067531158); физический телефон не проверялся.
- Exact M2 gates: documentary methods **150/150**, raw K/P/F/C **150/150** (36 ingredient IDs / 37 pinned sources), cooked components **7/7**. Сохранённые точные JSON: [documentary](docs/qa/evidence/m2-documentary-method-gate-32edc7b.json), [raw audit](docs/qa/evidence/m2-raw-nutrition-audit-32edc7b.json), [cooked audit](docs/qa/evidence/m2-cooked-component-audit-32edc7b.json). M2 overall остаётся OPEN: finished-dish applicability, полный cooked yield/nutrition/retention и exact-SKU label/traces не подтверждены.
- M3 exact export: 7 дней / 21 блюдо / 31 ингредиент, `PASS_AGGREGATION_ONLY` [artifact #16064914825](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16064914825); цены и пищевая достаточность не доказаны. M4 offline workflow [47833576793](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576793) прошёл; live чтения пропущены PR guard. M6 [47833576824](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576824) подтвердил обновление `com.foodplan.ai` versionCode 8→9 и восстановление synthetic profile на эмуляторе с одноразовой подписью; permanent signer не проверен, публичный релиз заблокирован.
- Локально: Python unittest **186/186 PASS**, `audit_m0.py` PASS, `audit_no_runtime_ai.py` PASS. Gradle отсутствует в локальном Cloud workspace; JVM и Android сборка проверены в CI.
- Debug QA APK artifact [#16065928360](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16065928360), локальная копия [/workspace/foodplan-ai-debug-32edc7b/app-debug.apk](/workspace/foodplan-ai-debug-32edc7b/app-debug.apk), SHA-256 `4fd42c079fb6ef4bd5b13717e6db85eb02150bcb7a24567505ef1dcf5c87c13c`, 12,341,631 bytes. Это debug QA APK, не релиз.
- Следующая задача M2: проверить ещё один независимый опубликованный cooked-yield/retention источник по ингредиенту, методу и denominator; при несовпадении не добавлять коэффициент и оставить UNKNOWN. Проверка точного SKU творога `1000091079` остаётся открытой: актуальная обратная этикетка и подтверждённая связь EAN↔SKU отсутствуют.

## Предыдущая техническая контрольная точка · 07.12.2026 · source/test SHA 0c25cc2

- Рабочая ветка `m4/integrated-retail-20261022`, draft PR #3, base `m2/sku-evidence-gap-inventory-20261020`; проверенный source/test SHA [0c25cc2eddf52d73c16daa475346c13b7e135cc6](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/0c25cc2eddf52d73c16daa475346c13b7e135cc6). PR #1/#2/#3 открыты и не слиты.
- Добавлена независимая Python-проверка cooked-component полей очереди: закреплённые сырые/готовые FDC snapshots и хэши, соответствие вида/категории, URL, factor/fact hash и шаг, независимая арифметика массы и К/Б/Ж/У. Exact CI [#47774749734](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47774749734), компонентный артефакт [#16038953992](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47774749734/artifacts/16038953992): 2/2 PASS — гречка около 212 г, пшено около 192 г. Проверяются только компоненты; whole-dish nutrition/yield, retention и M2 acceptance остаются UNKNOWN/OPEN.
- Exact Android CI [#47774749734](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47774749734): JVM/domain и debug APK PASS, M2 documentary methods 150/150, сырой K/Б/Ж/У 150/150 по 36 ingredient IDs / 37 pinned sources, Android UI 87/87, M5 emulator force-stop/cold-relaunch 8/8 [#16038924833](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47774749734/artifacts/16038924833). Физическое устройство не тестировалось.
- M3 [#16038449957](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47774749734/artifacts/16038449957): 7 дней / 21 блюдо / 31 ингредиент, `PASS_AGGREGATION_ONLY`; персональная достаточность питания и полный бюджет не подтверждены.
- M4 [#47774749795](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47774749795) прошёл offline/negative checks и экспорт недели, но PR-защита пропустила live SKU reads/price cross-check. Известная часть корзины 7 802,96 ₽, полный итог UNKNOWN.
- M6 [#47774749729](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47774749729) прошёл сборку и emulator update/profile restore; artifact [#16040330787](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47774749729/artifacts/16040330787) unsigned/non-installable. Постоянная релизная подпись не проверена. M2 live-page workflow [#47774749717](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47774749717) пропущен PR-защитой.
- Следующая конкретная задача M2: продолжить exact-SKU label/traces verification по подтверждаемому GTIN/EAN; сохранять `MISSING_OR_UNVERIFIED_LABEL`, пока нет точной маркировки состава и следов. Точный отчёт: [GAUNTLET_20261207_0C25CC2.md](docs/qa/GAUNTLET_20261207_0C25CC2.md).

## Предыдущая техническая контрольная точка · 07.12.2026 · source/test SHA b2c674d

- Рабочая ветка `m4/integrated-retail-20261022`, draft PR #3, base `m2/sku-evidence-gap-inventory-20261020`; exact source/test SHA [b2c674d67fa875361c28bda8528d9662bf917fd8](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/b2c674d67fa875361c28bda8528d9662bf917fd8). PRs #1/#2/#3 остаются открытыми и неслитыми.
- M3 replacement preview считает известную ценовую сумму неполной корзины нижней границей: если она строго выше бюджета, `fitsBudget=false`; при равенстве или меньшей сумме полный статус остаётся UNKNOWN. Недостающие товары и null полной стоимости сохранены.
- Exact Android CI [#47758333485](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333485) прошёл JVM/domain, debug APK и emulator smoke. M5 ADB force-stop/cold relaunch **8/8 шагов только на эмуляторе**, [evidence #16033262175](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333485/artifacts/16033262175). Физический телефон не проверялся.
- M2 documentary methods **150/150** [gate #16033560667](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333485/artifacts/16033560667); сырой K/P/F/C пересчёт **150/150**, 36 ingredient IDs [#16032453383](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333485/artifacts/16032453383). M2 overall остаётся OPEN: компонентные коэффициенты не доказывают выход всего блюда, готовую пищевую ценность или retention.
- M3 export [#16032802613](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333485/artifacts/16032802613): 7 дней / 21 блюдо / 31 ингредиент, `PASS_AGGREGATION_ONLY`. Полная нутриционная достаточность и цена недели не подтверждены.
- M4 exact-SHA offline gate [#47758333607](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333607) прошёл; live reads пропущены PR guard. Сохранённый статус: 35/35 public observations, 28/31 точных единиц, 7 802,96 ₽ известной части; полный итог UNKNOWN из-за банана/яйца/масла.
- M6 [#47758333484](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333484) прошёл emulator update/profile restore с одноразовой подписью. [Артефакт #16033358283](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333484/artifacts/16033358283) unsigned/non-installable; постоянная подпись, сохранение существующей release signature и публичный APK остаются BLOCKED.
- Точный debug QA APK [#16033017143](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47758333485/artifacts/16033017143) — не релиз. Полный отчёт: [GAUNTLET_20261207_B2C674D.md](docs/qa/GAUNTLET_20261207_B2C674D.md).
- Следующая задача M2: добавить фактор Bognár (2002), Table 29, 2,40 ± 0,02 (`n=3`) только для отдельно варимого пшена в `cur_salmon_tomato_millet_bake`; полный выход блюда и готовые КБЖУ оставить UNKNOWN.

## Предыдущая техническая контрольная точка · 06.12.2026 · source/test SHA 80bb286

- Рабочая ветка `m4/integrated-retail-20261022`, draft PR #3; code/test SHA `80bb2860c828e43af0c372ad78335f8aac89b5d5`. Android CI [#47698669337](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669337) passed both jobs. На родительском `d860a47` Maven Central дважды ответил HTTP 429; `80bb286` добавил Google Maven Central mirror и точная CI-проверка прошла.
- Локальные результаты: `:domain:test` **397/397 PASS**, Python unittest **146/146 PASS**; Android instrumentation **81/81**, M5 force-stop/cold relaunch **8/8 только на эмуляторе**. [M5 evidence #16009130327](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47698669337/artifacts/16009130327) фиксирует `physical_android_verified=false`.
- M2 documentary-method gate **150/150**, но full M2 остаётся OPEN. Этот historical checkpoint включал только potato component estimates и отклонённый beef candidate; см. [Gauntlet 80bb286](docs/qa/GAUNTLET_20261206_80BB286.md).

## Предыдущая техническая контрольная точка · 06.12.2026 · source/test SHA e092d8a

- Рабочая ветка `m4/integrated-retail-20261022`, draft PR #3; source/test commit `e092d8a3ef75ba990bf5783a4d29c9de1eb7bca5`, pushed to the existing branch. Android CI [#47693427217](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217) passed both jobs: JVM/APK/static evidence and emulator instrumentation **81/81**. M5 ADB force-stop/cold relaunch **8/8** passed on an emulator only; physical Android remains untested. [M5 evidence #16006112909](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006112909).
- Local `:domain:test`: **395/395 PASS**; Python `unittest` suite: **146/146 PASS**. `pytest` is not part of this repository's Python test setup.
- M2 documentary-method gate: **150/150 reviewed, 0 pending, 0 invalid**, but overall M2 remains OPEN. Current gate [#16006043002](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006043002); the audit explicitly does not certify full cooked nutrition, SKU labels/traces, M3 adequacy or affordability. For `cur_chicken_rice_soup`, USDA-aligned published evidence supports only a limited approximate boiled chicken component factor: 155 g × 0.6949 ≈ **107.71 g**. Soup yield, cooked K/B/F/C, retention and physical/SKU equivalence remain UNKNOWN. [Source check](docs/qa/M2_CHICKEN_RICE_SOUP_BOILED_MASS_YIELD_SOURCE_CHECK_20261206.md).
- A distinct USDA candidate for `cur_turkey_potato_roast` was reviewed and rejected: the 72% table row is turkey breast **with skin**, one observation, under a different cooking protocol. No factor was added; the component remains UNKNOWN. [Candidate check](docs/qa/M2_TURKEY_BREAST_ROAST_YIELD_CANDIDATE_CHECK_20261206.md).
- M3 production week [#16006222451](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006222451): **7 days / 21 meals / 31 ingredients**, `PASS_AGGREGATION_ONLY`. Raw macro screen is preliminary; independent M2 recipes **0**, prices UNKNOWN, weekly affordability and dietary adequacy unverified. Existing tests cover budget inputs **100, 356, 2 500, 5 000, 63 218 and 100 000 ₽**; this does not establish full-week affordability.
- M4 [#47693427173](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427173) passed offline gates; current PR guard skipped live product-page reads and live basket comparison. Saved snapshot remains **35/35** observations, **28/31** exact week packs, known subset **7 802,96 ₽**, full total UNKNOWN.
- M6 packaging [#47693427240](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427240) passed with unsigned/non-installable artifact [#16004814957](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427240/artifacts/16004814957). QA debug APK [#16006470704](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47693427217/artifacts/16006470704) is available at `/workspace/foodplan-ai-debug-e092d8a.apk`, 12,292,479 bytes, SHA-256 `ad046d3bca86811c67578716bd0d5f02751e517d80bdf5cd924e73302a1cd594`. It is a debug build, not a signed public release. Persistent release signing, physical-device validation, complete M4 cost and installed-version update compatibility remain open.
- Exact evidence: [Gauntlet e092d8a](docs/qa/GAUNTLET_20261206_E092D8A.md).

## Предыдущая техническая контрольная точка · SHA 911aeb4

- Рабочая ветка `m4/integrated-retail-20261022`, draft PR [#3](https://github.com/xxiamadelxx-blip/foodplan-ai/pull/3); последний проверенный source/test SHA `911aeb46ac9d9b6a6a62f4f1c025cd7fe5e09475`. Android CI [#47657817298](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298) прошла после повторного запуска упавшей job; M4 [#47657817231](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231) и M6 [#47657817195](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817195) прошли. Первая Android попытка остановилась до UI-тестов из-за HTTP 429 Maven Central.
- Android `:domain:test`, debug APK и emulator smoke прошли; инструментальные тесты — **81/81**, 0 skipped/failed. M5 ADB force-stop/cold-relaunch — **8/8**. Проверен только эмулятор; физический телефон не проверялся. [M5 artifact #15991811347](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298/artifacts/15991811347).
- M2 documentary method queue содержит 150/150 записей. Добавлен ограниченный ориентир для тушёной капусты в `cur_pork_cabbage` (250 г × 0.93 ≈ **232.5 г**) и для тушёной моркови в `cur_turkey_buckwheat` (140 г × 0.96 ≈ **134.4 г**). Это только компонентные аналоги, не выход целого блюда, готовое КБЖУ или retention. Источники и ограничения: [cabbage](docs/qa/M2_CABBAGE_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md), [carrot](docs/qa/M2_CARROT_STEWED_MASS_YIELD_SOURCE_CHECK_20261206.md). Exact intake: **150 черновиков, 0 сертифицировано**; M2 остаётся OPEN.
- M3 production export [#15990724698](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298/artifacts/15990724698) прошёл `PASS_AGGREGATION_ONLY`: **21 блюдо, 31 продукт**, цена UNKNOWN. Это не подтверждает индивидуальную пищевую достаточность или стоимость недели.
- M4: [run #47657817231](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231), [evidence #15991685486](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817231/artifacts/15991685486). Прочитано **35/35** публичных цен; точные цена/упаковка известны для **28/31** продуктов; сумма известной части **7 802,96 ₽**. Полная недельная стоимость UNKNOWN из-за банана, яиц и масла.
- QA debug APK: [artifact #15991038995](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817298/artifacts/15991038995). M6 artifact [#15990454580](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47657817195/artifacts/15990454580) unsigned/non-installable; постоянная подпись и совместимость обновления не подтверждены.
- Полные результаты, M2 intake и ограничения: [Gauntlet 911aeb4](docs/qa/GAUNTLET_20261206_911AEB4.md). M2 overall acceptance, M3 adequacy/full affordability, M4 complete cost, physical M5, and signed-release/update compatibility remain open.
## Уточнение 23.10.2026: встроенный автоматический парсер, не ручная корзина

**Прямое требование пользователя:** Android-приложение самостоятельно собирает цены и недельную корзину из Интернета с использованием уже известных и ранее проверенных путей каталогов/публичных товарных страниц выбранной сети. Это работающий **внутри APK** парсер, а не ручной поиск цен помощником и не GitHub Actions как обязательная часть работы телефона. Цикл: сохранили магазин и бюджет → план составлен → приложение без отдельной инженерной страницы само открывает известные каталоги, читает наблюдаемые SKU/цены/фасовки, сопоставляет продукты и пересчитывает список целых упаковок и ориентировочную сумму. При смене меню/продуктов перепроверяются необходимые позиции с разумным кэшем/ограничением запросов. Адрес магазина не нужен для примерной цены сети.

**Непременные ограничения:** никаких генеративных ИИ, платных API, обязательного ПК, ручной разметки *каждой* корзины, обхода антибот-защит или выдуманных цен. Источники могут не отвечать, и тогда явно UNKNOWN; отключение сети не ломает офлайн-рецепты. Нельзя считать 10 яиц известными граммами съедобной части либо 900 мл масла равными 900 г. Публичная цена не подтверждает аллергены и наличие. Не смешивать отдельную CI-проверку парсера с его выполнением на телефоне. Пользователь видит только «Продукты», «Рецепты», «Настройки» и краткий статус обновления.

**Статус этого уточнения:** AUTHORIZED REQUIREMENT. Реализация и Gauntlet отмечаются отдельно в `MILESTONES.md`; запись здесь не является PASS.

## 1. Постоянный пользовательский контракт

FoodPlan AI предназначен для повседневной домашней еды в России. Пользователь заполняет профиль, цель, аллергии/нежелательные продукты и религиозно-диетические ограничения, кухонные приборы, размер семьи и вкусовые предпочтения. Затем пользуется **только тремя разделами**:

1. **Продукты:** выбирает сеть магазина и любой точный бюджет 100–100 000 ₽ на неделю, получает **недельный список покупок** с реальным количеством целых упаковок, ориентировочными ценами сети и явно неизвестными ценами.
2. **Рецепты:** выбирает день, завтрак/обед/ужин, желаемое усилие, другое совместимое блюдо и число последовательных дней готовки. Порции зависят от числа людей; замена меняет список.
3. **Настройки:** личные/пищевые параметры, ограничения, кухонная техника, предпочтения, повторный запуск вкусового опроса.

Внутренние продукт→рецепт связи, SKU-граф, рассуждения и аудит не показывать как четвёртый пользовательский раздел. Расчёт, рецептурное ранжирование, пересчёт корзины и локальное сохранение работают **детерминированно, без ИИ и платных API**. Публичные наблюдения цен сетей допустимы без выбора адреса. Частичная корзина **не** является подтверждённым полноценным рационом.

## 2. Уточнение пользователя: вкусовой опрос, НЕ выбор типа диеты

**Зафиксировано 2026-10-22.** Проблема пользователя относится к **25 карточкам примеров блюд для определения вкусов**, а не к обязанному выбору «веган/всеядный/халяль» через картинки.

### Что не устраивает
Текущий `android/domain/src/main/kotlin/com/foodplan/domain/TasteSurvey.kt` содержит, среди прочего, `tom_yum`, `ramen`, `shrimp_pasta`, `pad_thai`, `mushroom_risotto`. Пользователь справедливо не обязан знать эти блюда или готовить их дома каждый день. Анкета, построенная преимущественно на них, хуже выявляет привычные предпочтения.

`android/app/src/main/java/com/foodplan/ai/TasteSurveyScreen.kt` пока отображает **только название блюда, без изображения**. Ответ `NEVER_TRIED` уже есть и должен оставаться нейтральным: непопробованное **не значит нелюбимое**.

### Продуктовое решение
- Оставить **25 наглядных карточек** с фотографией/качественной иллюстрацией самого блюда, понятным названием и четырьмя действиями: «Нравится», «Нейтрально», «Не нравится», «Не пробовал».
- Основу сделать из **знакомой домашней еды**. Предварительная рабочая структура: **15 распространённых домашних блюд + 5 выразительных вкусов/текстур + до 5 более разнообразных блюд**. Это гипотеза состава теста для реализации и проверки, а не требование ежедневно готовить эти блюда.
- Не обязывать знать том-ям, рамен, пасту с креветками и прочую ресторанную еду. Заменить их в **обычном опросе** более знакомыми примерами или оставить в расширенном необязательном тесте, если он когда-либо понадобится.
- Оценивать отдельно **продукт/основу, способ приготовления, вкусовую характеристику, текстуру**. Не выводить неприязнь ко всем макаронам из неприязни к креветкам; не выводить нелюбовь к азиатской еде из «Не пробовал рамен».
- «Не пробовал» имеет вес **0**, а не «не нравится». Необходимо сохранять понятную кнопочную альтернативу и текстовое название для доступности изображения.
- Изображения доступны **офлайн**, входят в APK (законно используемые/собственные ресурсы), имеют текстовое описание и не скачиваются во время анкеты. Никаких обязательных ИИ-генераций.
- При замене примеров **не терять оценки тех карточек, чьи ID/смысл сохраняются**. Изменённые по смыслу ID версионировать, не переиспользовать старые оценки как оценки другого блюда; без насильственного сброса всего профиля.

**Статус:** РЕШЕНИЕ ЗАПИСАНО, **НЕ РЕАЛИЗОВАНО**. Работы и критерии приёмки: `docs/POST_RELEASE_BACKLOG.md`, P0-TASTE.

## 3. Домашняя применимость недельного меню

**Не путать вкусовой опрос и фактическую генерацию рациона.** Пользователь может любить рамен и не хотеть его готовить среди рабочей недели.

- Для обычного автоматического меню приоритет: простые домашние блюда, продукты российских магазинов, нормальное время готовки, повторное использование ингредиентов.
- Не превращать обычную неделю в последовательность том-яма, рамена, сложной пасты с морепродуктами и блюд с множеством редких ингредиентов.
- Отдельный контролируемый пользовательский режим: «простая домашняя еда», «иногда что-то интересное», «готов готовить сложное». **Бытовая привычность** отличается от времени/сложности приготовления.
- В обычном режиме редкие и многоэтапные блюда ограничить, а не запрещать вкусовые предпочтения пользователя. «Не пробовал» не порождает сложные блюда автоматически.

**Статус:** РЕШЕНИЕ ЗАПИСАНО, **НЕ РЕАЛИЗОВАНО В ДОСТАТОЧНО ПРОВЕРЕННОМ ВИДЕ**; см. P0-HOME в backlog.

## 4. Покупки: упаковки на первом плане, а не граммы

**Пользователь зафиксировал:** приоритет понятности **сколько купить**.

- В строке списка главным шрифтом: **«2 пачки», «1 лоток», «10 шт.», «1 бутылка», «2 банки»** в зависимости от фактически подтверждённой фасовки и единицы продажи SKU.
- Вторая строка или раскрытие: масса/объём пачки, сколько требуется на неделю, цена и дата наблюдения. Не показывать «860 г» как основное действие покупателя, если можно честно показать «1 лоток по 1 кг».
- Когда реальная фасовка/количество неизвестны, показывать **«Фасовка уточняется» / «Цена неизвестна»**, не подменять её удобным «1 уп.».
- Нельзя переводить 10 яиц в граммы упаковки без подтверждённого количества штук; нельзя преобразовывать объём в массу без валидной плотности. Внутренние нутриентные вычисления должны оставаться точными, а UI должен использовать **покупательские** единицы.
- Для яйца **не выводить в пользовательском интерфейсе «съедобная часть куриного яйца»**: это название внутреннего пищевого эталона. Для покупок «Яйца, 10 шт.» при подтверждённой десятке; для рецепта «2 яйца» там, где штуки корректны. Неподтверждённые числа не выдумывать.
- Первичный сценарий «магазин→корзина»: продукт → упаковки/штуки → ориентир суммы → при необходимости раскрытие граммов. Внутреннюю массу для КБЖУ не удалять.

**Статус:** РЕШЕНИЕ ЗАПИСАНО, **UX-ПРОВЕРКА ПОКА НЕ PASS**; см. P0-PACKS и P0-LABELS.

## 5. Сохранение после закрытия/повторного открытия

**Наблюдение пользователя 2026-10-22:** после закрытия и открытия приложения список покупок/неделя **сохраняется**. Это подтверждение обычного пользовательского сценария; **не считать этот сценарий сломанным** и не начинать его «исправлять» без воспроизводимой ошибки.

Технически `SavedWeekSelection` + Android DataStore и пересоздание Compose уже имеют отдельные тесты PASS. **Не путать** обычное закрытие/повторное открытие с ещё не доказанным стресс-сценарием: `force-stop → холодный запуск` на физическом телефоне. Последний критерий остаётся UNVERIFIED в `MILESTONES.md`, пока нет прямых доказательств.

При новом UX/миграции 25 карточек нельзя стирать недельный список, профиль, вкусовые ответы и настройки магазина без осознанного действия пользователя.

## 6. Цены и безопасность

- Цены **примерные по российской сети**, **адрес доставки не требуется**, не подтверждать кассовую цену/остатки филиала.
- Неполный список цен → полная сумма недели **UNKNOWN**. Известная часть может уже превышать бюджет. Не приписывать нулевую цену и не подменять один сырой ингредиент другим переработанным продуктом.
- Аллергии, диета, религиозные запреты и подтверждение пищевой маркировки независимы от ценового ориентирования.
- Режим 100 ₽ обязан честно отразить недостаточность рациона, а не симулировать сбалансированную неделю.

## 7. Правила выполнения изменений

1. **Каждое новое согласованное требование или уточнение сначала сохранять в `CONTEXT.md` и соответствующей спецификации/backlog**, а не только пересказывать в чате.
2. Обновлять `MILESTONES.md` после рабочего цикла: что изменено, PASS/FAIL доказательства, блокеры и следующий шаг. Не выдавать внесённый в backlog пункт за реализованный.
3. Активный порядок функционального MVP — M1–M8, заданный пользователем 2026-12-07 и отражённый в `MILESTONES.md`. Не добавлять конкурирующую дорожную карту. Старые M0–M6 и пострелизные P0/P1/P2 сохраняются как предыдущая история и не перебивают текущий приоритет.
4. Gauntlet Loop: реализация → тест → независимая проверка → точечное исправление (не больше 3 раз) → доказательная запись PASS/FAIL → переход к следующей независимой задаче.
5. Не вносить в сохранённое решение автоматические предположения, которые пользователь не подтверждал, как будто это его личное требование. Предложения/допущения помечать отдельно.


## 8. Изменение приоритета 23.10.2026: сначала основная работа приложения

**Прямое решение пользователя:** прекращаем многодневную полировку отдельных SKU (яиц, молока, масла, бананов и прочих) как подмену разработки приложения. Конечный смысл FoodPlan: автоматическая недельная корзина и рецепты по профилю/типу питания. Проверка точности отдельных упаковок не может удерживать весь проект на одной детали.

**Главный критерий продукта:** после первоначальных настроек пользователь выбирает бюджет и магазин, получает 7 дней × завтрак/обед/ужин и агрегированный список ингредиентов на неделю, может заменить рецепт, изменить усилие и количество дней/человек, после чего корзина пересчитывается и сохраняется. Всё это работает без ИИ и без актуальных цен магазина. Если цена/фасовка конкретного SKU неизвестна, недельный список и рецепты продолжают показываться; цена и возможность уложиться в бюджет честно UNKNOWN, не вымышленные.

**Рабочий приоритет:** сквозные тесты фактического приложения, корректность рациона и продуктового списка, экранные сценарии и сохранение → затем пакетная проверка каталога/цен. Никаких повторных исследований одного яйца/масла/молока после зафиксированного BLOCKED без новой независимой исходной информации. Два отдельных статуса: «меню и список работают» и «все цены/пищевые эталоны независимо подтверждены». Второе не заменяет первое и не выдаётся за PASS, если не подтверждено.


## 9. Уточнение 23.10.2026: парсер внутри Android, автоматическая реальная корзина

**Прямое обязательное требование пользователя:** источником автоматического расчёта цен является **встроенный в установленное Android-приложение парсер**, а не ручные прогоны в чате, разовые выгрузки из GitHub Actions или заранее вписанные ценники. В APK должны быть проверенные официальные пути карточек/каталогов как точки входа, **но не цены**.

**Штатный сценарий:** профиль → магазин и точный бюджет → автоматические 7 дней × приёмы пищи → агрегированные продукты → Android-парсер сам запрашивает разрешённые публичные страницы именно выбранного магазина, читает наблюдаемое название товара, фасовку и цену → реальная покупательская корзина с целыми упаковками и частичной суммой → любые изменения блюда, дней/порций/семьи или бюджета **немедленно пересчитывают количества и бюджет на телефоне** из свежих уже полученных офферов. Если набор физических товаров не изменился, для одного пересчёта корзины **не надо заново обходить сеть**. Если появились новые ингредиенты, запрашиваются новые допустимые пути; старые верифицированные предложения не теряются. Автоматическое обновление цен не должно блокировать доступ к рецептам и списку при отказе магазина.

**Безопасность:** не обращаться к запрещённым robots.txt путям, не обходить CAPTCHA/403/429 и не выдумывать фасовки, цены, остатки, массу очищенных/слитых ингредиентов, аллергенные сведения; частичная корзина и неизвестная полная сумма допустимы. Исторический поиск отдельной конкретной SKU только QA инфраструктура, **не рабочий движок**. Другие выбранные магазины не должны выдавать ценники Магнита; до реализации адаптера для них статус цены явно UNKNOWN. Никаких платных ключей, ИИ или обязательной авторизации.

**Критерий разработческой приёмки:** инструментированный Android тест с подставными официальными страницами доказывает весь поток без нажатия «сканировать»: автоматический GET/разбор товара → цена/упаковка внутри списка → пересчёт целых пачек при изменении потребности без повторного GET → сохранение/возобновление и корректный UNKNOWN при недоступном источнике. Реальные сетевые прогоны отдельно проверяют доступность источника, но не заменяют пользовательский сценарий.


## 10. Уточнение 24.10.2026: не требовать физически готовить 150 рецептов

**Прямая реакция пользователя:** требование независимого приготовления, взвешивания и фотографирования **каждого** из 150 блюд не является приемлемой целью приложения. Это избыточный критерий, ошибочно добавленный ассистентом, и он не должен искусственно удерживать M2/M6 в BLOCKED. Пользователь **не давал поручения** организовать 150 реальных готовок или двух персональных дегустаторов на каждый рецепт.

**Исправленное продуктово-инженерное правило:** 150 разных воспроизводимых домашних рецептов проверяются по независимым опубликованным инструкциям или обоснованной общепринятой технологии, с реальными весами ингредиентов, понятными шагами, временем и кухонными приборами. Расчёт КБЖУ делается из пищевых баз по определённому состоянию съедобного сырья, с учётом применимых справочных коэффициентов выхода/сохранности или имеющейся базы готовых ингредиентов. Эти показатели **оценочные**, не лабораторно измеренные; не выдумывать точные граммы готового блюда там, где данные отсутствуют. Допускается использование литературных коэффициентов, а не собственная кулинарная лаборатория на каждый рецепт.

**Проверка готовкой** проводится **выборочно и по риску** для сомнительных технологий/порций, если доступны реальные добровольные тесты. Это предложение процесса QA, **не согласованный фиксированный размер выборки** и не требование 150 приготовлений. Строгие диетические исключения сохраняются, аллергенный состав ингредиентов проверяется отдельно от сведений о следах аллергенов конкретного SKU, которые не должны считаться известными без маркировки.

**Важное следствие для кода:** нынешние `RecipeEvidenceAudit` и `m2_review_intake.py` моделируют чрезмерную схему «измеренный выход + два внешних эксперта на каждое блюдо». Пока код не мигрирован под документарную и расчётную проверку, **нельзя выдавать M2 PASS**. Однако запрещается и в дальнейших планах требовать готовить все 150 рецептов ради закрытия этапа. Не смешивать такую миграцию с ослаблением запретов по аллергиям или выдумыванием приготовленной массы.

**Методические источники:** FAO/INFOODS https://www.fao.org/4/ap810e/ap810e.pdf (расчёт готовых блюд с YF/RF; коэффициенты могут быть из литературы), EuroFIR https://www.eurofir.org/report-on-collection-of-rules-on-use-of-recipe-calculation-procedures-including-the-use-of-yield-and-retention-factors-for-imputing-nutrient-values-for-composite-foods/.
**Статус:** решение зафиксировано, критерии M2 нужно исправить в roadmap и QA, затем мигрировать технический аудит/тесты без фиктивной сертификации.

## 11. Решение пользователя 24.10.2026: два режима конструктора рецептов

**Пользователь:** «Задача создать конструктор рецептов то есть у тебя есть информация о диете ты пропускаешь через фильтр вкусовых предпочтений и фильтров диеты бюджета строишь рецепты составляешь список. И второй модуль когда человек просит заменить рецепт ты выводишь список продуктов и под них подбираешь рецепт на основе доп фильтров типа веган аллергия и любимых блюд».

Обязательный сквозной смысл:
- **A · Неделя:** настройки (диета, цель, аллергены, исключения, домашние запасы, приборы, время, количество людей) → вкусы → бюджет/магазин → подбор воспроизводимых блюд → 7 дней → один список покупок. Кошелёк не даёт отменять пищевые запреты; без полной цены не заявлять бюджетный PASS.
- **B · Замена:** в уже выбранном приёме пищи сначала показать товары текущей недели, затем выбирать рецепты по максимальному использованию продуктов из этого списка. Строгие фильтры — аллергены, диета и явно категорические исключения; мягкая неприязнь и вкусы влияют на ранжирование. При новом блюде честно показывать новые позиции и рост количества уже существующих продуктов, наглядно меняя целую недельную корзину (семья, порции, готовка несколько дней).
- Не создавать отдельную пользовательскую вкладку, показывать технологии графа пользователю или выдумывать способы приготовления с помощью ИИ. Автоматическая детерминированная композиция готовых технологий и количества ингредиентов допустима; статус опубликованного доказательства отдельный M2 gate.

[Подробный контракт, принят как задача для реализации](docs/RECIPE_CONSTRUCTOR_CONTRACT.md). **Статус на момент записи: спецификация зафиксирована, код и Android-приёмка ещё не подтверждены.**


## 2026-10-24 · Two-stage offline recipe constructor, integrated in Android

**User requirement:** dietary restrictions → taste ratings/favorites → available equipment/time/effort → weekly budget → recipes → unified grocery list. Second module: after user requests a recipe change, display weekly ingredient/product choices and build alternative recipes around the chosen products, while retaining vegan/allergen/dislike constraints and favorite dishes.

**Implemented seams, no runtime AI:** `RecipeConstructor.constructWeek` reuses `SevenDayPlanner` + `BudgetWeekRefiner` (only when actual retailer offers exist), `RecipeRanker` applies hard eligibility before taste and ingredient-network scoring, and `ShoppingAggregation` computes one shopping list for all 7 days. `RecipeConstructor.suggestReplacements` now accepts `selectedIngredientIds` and `favoriteRecipeIds`: only recipes linked to at least one chosen weekly product are candidates; hard eligibility precedes favorites, and the whole 7-day grocery list is recomputed for every preview via `RecipeBatchPlanner.apply`. Ranking considers source-product links, new product types, increased purchased quantities, preferences, and verified budget only when retailer data is complete. `fitsBudget=null` means **unknown**, not free or affordable. Product selection does not treat planned shopping as actual pantry stock.

**Android UI:** weekly recipe details → `Заменить блюдо` → `Замена из продуктов`. Show selectable weekly products, cooking effort, 1–remaining-days batch, suggested dishes, new ingredient types, exact updated basket preview and ♥ favorite controls. Apply replacement only via existing `RecipeBatchPlanner.apply` (preserves safety and weekly totals). The visible top-level tab scheme is unchanged; the extra controls are inside replacement dialog.

**Correction after the user's "Завис" report:** the production UI is `FoodPlanHomeScreen.kt`, NOT just the legacy `WeeklyPlanScreen.kt`. On the main 3-tab app's Recipes screen the "Другое блюдо" dialog now renders select/deselect product chips from the real weekly grocery list and filtered preview alternatives. Favorite ♥ buttons pass through `FoodPlanApp` to `ProfileStore.setRecipeFavorite`, persisted as `favorite_recipe_ids_v1` and restored via `ProfileSnapshot.favoriteRecipeIds`; starting a new week does not delete them. Recipe hard filters run before favorite ranking. Further remaining blockers: M2 external documentary review of 150 recipes, complete physical SKU label evidence for users with allergies, full M4 store price coverage. No API-backed LLM or fabricated prices. The preceding CI #40078046584 FAILED 1/284 JVM tests because a test falsely required an arbitrary weekly grocery ingredient to support a compatible meal substitution. Test corrected without making the recipe filter unsafely permissive; [latest exact-code Android CI #40081250873](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40081250873) static-and-unit PASS, emulator pending at this recording.


## Контрольная точка YAR-6 (24.10.2026, после второй пачки)

**M2 documentary-method gate 5/150 PASS, оставшиеся 145 OPEN.** Отбор именно по самостоятельным опубликованным технологиям с документированной применимостью к нашим авторским рецептам; лабораторная готовка всех 150 не нужна. Реестр `M2PublishedMethodReviews.kt` + `M2PublishedMethodReviewBatch20261024.kt`, записи `M2_FIRST_DOCUMENTARY_REVIEW_20261024.md` и `M2_METHOD_BATCH2_20261024.md`. Два уровня защиты: точный SHA-256 авторского рецепта и отдельный SHA-256 текстовой фактологической выжимки метода; сами по себе эти SHA **не являются подписью публикации**. Независимая арифметика предварительных КБЖУ по конкретным сырьевым значениям USDA и статус UNKNOWN для cooked-yield и аллергенов покупной упаковки.

**Доказательство инженерной проверки:** [GitHub Android #40111932330](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40111932330), точный исходный SHA `e4818102f0b27a60d20a79a1e2141e09b6c2bd5e`: JVM/два Kotlin модуля и debug APK PASS, **77/77 Android UI PASS**, **8/8 emulator force-stop/cold-relaunch PASS**. Первый прогон #40111639788 выявил и позволил исправить **только** 2 ошибочных тестовых счётчика (`1` в одиночном синтетическом отчёте vs `5` в реальном реестре). Изменения сохранены в git, а не только в чате.

**Дальше** продолжается YAR-6 с новыми непроверенными блюдами, без ковыряния уже зелёного конструктора или ранее подтверждённых методик. Отдельно M3/M4/M5-physical/M6 release BLOCKED.


## FoodPlan M2 · batch 3 source-method handoff (2026-10-24)

Three further candidate authored methods have actual published-source comparison and frozen Kotlin evidence records (`cur_oat_pancakes`, `cur_mushroom_pasta`, `cur_rice_egg_veg`). Independently calculated USDA-source **raw** ingredient kcal/protein/fat/carbs, SHA-pinned method summaries and recipe content fingerprints, and negative tamper tests are committed; [source details](docs/qa/M2_METHOD_BATCH3_20261024.md). Current exact executable commit `3ea53ae8ba36611bc7968a3bac4fd62f02e9f12a`, [Android CI #40118929391](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40118929391). **5/150 accepted from prior Gauntlet; 8/150 pending new CI PASS.** Not equivalent to 8 clinically/cooked-nutrition-certified meals.

Unaccepted source mismatch documented: lemon peeled whole flesh FDC for an explicitly squeezed lemon juice ingredient in chickpea salad; yogurt-oat 15-minute method versus 6–12h chilled published overnight oats. Neither is currently counted. Public signed APK and physical phone still separate.


### M2 YAR-6 · third batch verified PASS (24.10.2026)

Three additional authored recipes `cur_oat_pancakes`, `cur_mushroom_pasta`, `cur_rice_egg_veg` now have source-specific documented methods and independent **raw edible** K/B/F/C, pinned recipe and excerpt SHA, and regression/negative tampering checks. [Exact source/test SHA `3ea53ae8` Android CI #40118929391](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40118929391): JVM+APK PASS, Android emulator **77/77 PASS**, OS cold launch **8/8 PASS**. **Current M2 documentary 8/150 PASS, 142 methods OPEN**. No medical, cooked yield or retailer SKU allergens certified. Lemon-juice-versus-whole-lemon ingredient and 15-minute oats-versus-overnight method flagged and not counted.


### Смена темпа M2: пакетная документарная приёмка, 24.10.2026

По запросу пользователя **каждая итерация рассматривает порядка 20 самостоятельных домашних рецептов**. Автоматизировать машинно-проверяемые fingerprints, исходные питательные арифметические суммы, поиск недостающих ингредиентных базисов, CSV и негативные регрессионные тесты. Человеческая сверка **каждого реального внешнего опубликованного метода** обязательна: несовпадающие источники, небезопасные адаптации, фальшивые SHA не принимаются. Не тормозить всю партию из-за трёх отдельных отклонений, но и не переносить их в PASS. Текущий пакет [20 кандидатов, 17 сравненных источников](docs/qa/M2_BULK20_INTAKE_20261024.md) коммит `536bbecd1944658313479b80e9fc017271e91f7e` ожидает [Android CI #40120951034](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40120951034). Предыдущие подтверждённые **8/150**, предложение на новый gate **25/150** после точного CI PASS. Никакой runtime AI.


### M2 bulk-by-20 PASS, 24.10.2026

Переход от 3 рецептов к **20 кандидатам на итерацию** закреплён. Первая увеличенная партия: **17/20 пригодных опубликованных технологий**, три отклонены без принудительного PASS. Фактический прогресс документарного M2 **25/150, осталось 125**. [Отчёт](docs/qa/M2_BULK20_INTAKE_20261024.md), [точный Android CI #40120951034](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40120951034), код `536bbecd1944658313479b80e9fc017271e91f7e`, JVM+APK PASS, **77/77 Android**, **8/8 cold relaunch**. Дальше аналогичные пачки по 20 с отдельным учётом непрошедших, одним общим Gauntlet и без ИИ в runtime. Это документарная проверка технологии и ориентировочного КБЖУ сырья, не cooked-yield/SKU/micronutrient/full-release certification.


## M2 · 2026-10-24 · следующая крупная партия 20 (source check)

Воплощение пользовательского требования работать **пачками по 20–25, не по три**: 20 новых авторских блюд проверены на опубликованную технологию, 14 имеют source-reviewed Kotlin-записи и независимую нутриентную арифметику исходного сырья, 6 не прошли документарный gate. Подробности, URL, различия и причины отказов в [M2 bulk second QA](docs/qa/M2_BULK20_SECOND_20261024.md). **Подтверждено ранее 25/150, предложено 39/150 до Gauntlet**. Все алгоритмы приложения автономные без ИИ, выход готового блюда/этикетки SKU/цены вне этого пакета UNKNOWN.


### 2026-10-24 · M2 bulk20 second tranche ACCEPTED

**Engineering evidence:** [FoodPlan Android Actions #40128622385](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40128622385), SHA `538fecd39c53dfea7e2ca66e191af9331b247f68`, JVM/debug APK PASS, 77/77 Android emulator PASS, 8/8 force-stop/cold relaunch PASS. Second tranche **20 distinct source comparisons, 14 admitted, 6 rejected**, current total **39/150 documentary methods PASS; 111 pending**. [Evidence report and separate reasons for 6 rejection](docs/qa/M2_BULK20_SECOND_20261024.md). Frozen source excerpt SHA protects our own factual synopsis, not website HTML; cooked nutrition, actual packaged allergen trace, M3 nutritional adequacy, M4 full selected-chain products/real cost, M5 physical phone and M6 public signed APK remain unverified. Workflow remains deterministic and offline without any generative AI.


## YAR-6 2026-10-25 · Large-batch preparation

Bulk third review of **20 previously unaccepted authored IDs**, not 3: nine external published methods and independent raw-edible K/P/F/C documented in [M2_BULK20_THIRD_20261025.md](docs/qa/M2_BULK20_THIRD_20261025.md), 11 rejected with reasons. Reviewed records are immutable SHA-pinned Kotlin and include source URL, own-language excerpt, differences and arithmetic. [Exact commit `e2e4130c` Android CI #40143510795](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40143510795) testing. Confirmed previous 39/150; **48/150 proposed and NOT PASS until actual CI**. User-visible interface unchanged, no AI or false allergen/SKU/cooked-nutrition claims. Next large batch independent, not re-review of these 9.


## 2026-10-25 · M2 YAR-6 accepted 20-candidate bulk handoff

**48 of 150 authored methods documentary-reviewed PASS, 102 OPEN** after **20 new candidates inspected / 9 newly admitted / 11 rejected**. Source evidence and exact raw K/P/F/C: `docs/qa/M2_BULK20_THIRD_20261025.md`; registration `M2PublishedMethodBulkThird20261025.kt` and its 9-source immutable fingerprint/tamper JVM tests; previous reviewed methods cannot be overwritten. Test run [GitHub Actions #40143752638](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40143752638) at executable SHA `9c364d35596fb87b8a6e111d91d8199454edf10d`: JVM + debug APK PASS, emulator Android UI 77/77 PASS, 8/8 OS cold-relaunch PASS. Prior initial FAIL 2/308 due historical test asserting rejected recipes can never be separately source-reviewed in a later batch; corrected by scoping rejections to their historical batch. No new runtime AI, remote dependency or UX sections. Method-reviewed does NOT mean published cooked food macros, safe SKU labels or release-certified nutrient adequacy. M2 still OPEN, user target bulk 20–25 independently source-reviewed candidates per iteration; next work selects fresh 20–25 from remaining 102, not repetitious acceptance of existing 48.


## FoodPlan M2 / YAR-6: Fourth bulk PASS, 25 candidate dishes (2026-10-25)

Confirmed **66/150 authored cooking methods source-documentary PASS**, up from 48/150. This iteration evaluated 25 distinct previously pending user-friendly home recipe candidates, admitted **18** new published-method matches with explicit adaptations and independently summed raw edible ingredient kcal/protein/fat/carbs, and rejected **7** with material documented defects. 84 distinct authored methods still pending, 200 generated combinatorial prototypes excluded. No requirement for physically preparing all 150.

**Executable code and tests SHA `aa0d29bb3119e086725c771a87541c339ced5266`:** [FoodPlan Android CI #40151170972](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40151170972) **SUCCESS** both jobs (JVM/domain, debug APK and M2/whole-week exports; 77/77 real Android emulator instrumentation 0 failed/skipped and OS cold relaunch 8/8). Machine-auditable accepted records: `M2PublishedMethodBulkFourth20261025.kt`. Frozen source, recipe fingerprint and nutrition manifests: `docs/qa/M2_BULK25_FOURTH_20261025_EVIDENCE.json`; detailed source-linked source-versus-our-recipe comparison: `docs/qa/M2_BULK25_FOURTH_20261025.md`; negative Gauntlet: `M2PublishedMethodBulkFourth20261025Test.kt`.

**Known unadmitted source errors:** `cur_beef_cabbage_shchi` raw input includes 6g sunflower oil without any use in the cooking steps; several other candidates have unsafe unsupported raw meat methods, lentil/millet differences, binding agents missing or whole-peeled-lemon versus lemon-juice basis. Never cover these with a synthetic SHA. Publisher HTML SHA not independently authenticated; source excerpt digest only covers captured own-language method facts. Raw input macro estimates do not constitute tested cooked nutrition, complete weekly adequacy, SKU-label allergen clearance, retailer pack pricing, physical phone QA or signed public APK release.

**Continue:** process next distinct 20–25 pending recipes without re-reviewing accepted 66, then advance to independent M3/M4/M5/M6 gates per existing criteria when appropriate. YAR-6 still In Progress until 150 source-checked methods.


## 2026-10-25 · YAR-6 fifth 25-candidate methodology batch PASS

Actual current accepted published cooking-method records: **75 of 150**, **75 remain open**, following previous 66/150. This increment assessed **25 new pending recipes**, **9 independently sourced and raw-edible nutrient recomputed + pinned original SHA/digest**, **16 source/ingredients/thermal process/binder/edible-basis mismatches explicitly rejected** in [docs/qa/M2_BULK25_FIFTH_20261025.md](docs/qa/M2_BULK25_FIFTH_20261025.md). Kotlin `M2PublishedMethodBulkFifth20261025.kt` merges without override into the previously accepted 66; `M2PublishedMethodBulkFifth20261025Test.kt` covers frozen fingerprints, exact captured facts SHA, input K/P/F/C and negative tampering. Fixed legacy triage fixture now tests real review record instead of passing null. [Exact executable SHA `daeb46cf` CI #40229830630](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40229830630): JVM+debug APK PASS, 77/77 Android PASS, 8/8 emulator OS cold start PASS. Prior 1/319 old-fixture FAIL corrected in single iteration. **Method documentary only**; measured cooked yield, formula retention, SKU allergen labels and public release still unknown/not passed. Next independently review a new set of 20–25 from remaining 75, do not retest unchanged approved records.


## Active M2 checkpoint · 2026-10-26, sixth 25-candidate batch PASS

**Authoritative current YAR-6 M2 state: 87 of 150 source-method documentary-reviewed PASS; 63 PENDING**. Last independent 25-candidate batch added **12** real published-method comparisons with frozen recipe/excerpt SHA, raw edible input kcal/P/F/C and adaptation notes; **13 rejected** with reasons in `docs/qa/M2_BULK25_SIXTH_20261026.md`. Source `M2PublishedMethodBulkSixth20261026.kt`; regression `M2PublishedMethodBulkSixth20261026Test.kt` including direct forged-digest negative case. [GitHub Android CI #40281353345](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40281353345) SUCCESS at exact executable SHA `6af8e4cc50954423a23caac0f8788442d48a6b9e`: Kotlin JVM/domain+debug APK+documentary/week exports PASS, **77/77 real Android emulator instrumentation** 0 failures/skips, **8/8 emulator OS force-stop/cold-relaunch PASS**. No physical mobile-phone QA, measured cooked nutrient/yield, actual SKU labels, complete live retailer prices or signed release APK. Do NOT mistake the local factual excerpt SHA as authenticated original HTML. Continue next **20–25 other pending** authored dishes, while not reopening the passed 87.


## 2026-10-27 · M2 regression synchronization

The actual accepted source registry includes 87 sixth-batch reviews + 2 composed published-method reviews + 2 additional independently reviewed published methods = **91/150 documentary accepted, 59 remaining** (not the older 66/150 or 89/150 status). Existing `M2FourthBatchSourceTriageTest` still expected 89, which is stale and would fail the next fresh full JVM test run. Updated the global assertions to 91 without changing source registry or weakening source/step SHA, K/P/F/C, or food-safety checks. Exact code/test SHA `ffa6d9746b4739a84bb4a07335752685299797b0`, [CI #40417380636](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40417380636) started; record PASS only once all jobs finish. No new recipe approved in this test-only commit. Continue next independent 20–25 recipe methods without blocking on one candidate; preserve composite published-operations approach with per-step sources and conservative egg casserole temperature. M2 and M3/M4/M5/M6 remain separately gated.


## 2026-10-27 · FoodPlan meal replacement must accept selected pantry products

**User workflow stays THREE tabs** (Продукты / Рецепты / Настройки). In `Рецепты → Другое блюдо`, allow users to select an ingredient present at home even when the week's buy list needs **zero** of it. Root cause: `RecipeConstructor.suggestReplacements` intersected every explicitly selected ingredient with `oldTypes` from `current.shopping`; selected pantry-only ingredients became an empty set and suppressed every alternative. Further, the explicit ingredient-link preference mistakenly counted only shopping reuse. The fixed code uses the selected catalog ingredient IDs directly and ranks candidates by their actual matching ingredient links; empty selection still defaults to weekly shopping, all diet/allergy/equipment restrictions still precede ranking, no runtime AI, whole-week basket and budgets are recalculated, UNKNOWN pricing remains UNKNOWN.

**Implemented:** `RecipeConstructor.kt`, both `FoodPlanHomeScreen.kt` (production three-tab UI) and `WeeklyPlanScreen.kt` (legacy UI) now expose products already at home, with `· дома` on stock-only chips. `RecipeConstructorProductSelectionTest.kt` reproduces out-of-basket explicit choice and blocked allergy; `RecipeReplacementPantryAndroidTest.kt` inspects Compose chip visibility/selection. [RED CI #40462315394](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40462315394) had **337 JVM tests, 1 genuine regression FAIL**, other JVM tests passed. [Candidate #40462792576](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40462792576) compiled product APK+domain JVM green but failed test APK compilation because of a redundant `assertExists` import; removed without changing production behavior. Exact source/test commit **`426203dd1330ddb4fb5be39b34ca5009e5020401`** [GitHub Android CI #40463097230](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40463097230): `static-and-unit` PASS; first emulator [CI #40463097230](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40463097230) FAIL on three obsolete UI-copy expectations (new pantry selector). Updated those text checks, preserving assertions. **FINAL source/test SHA `edbe05cb475ea679b2f576a921e3c45f32c361b2`; [CI #40464156225](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/40464156225) BOTH jobs SUCCESS, 337 JVM tests, debug APK, 78/78 Android instrumentation, 8/8 emulator force-stop and cold-relaunch.** Physical handset and permanent signing not verified.

**Milestones not auto-closed:** 91/150 M2 documentary-reviewed (59 remaining), M3 nutritional sufficiency, M4 complete real chosen-store pack price, M5 physical phone, M6 permanently signed public APK remain independent release gates. Green debug APK is not M6 signed distribution.


## 2026-12-05 · YAR-6 seventh batch · exact GitHub CI pending

Current checkout remains the existing PR working branch `m4/integrated-retail-20261022` (PR #3), not `main`. Before this batch, the exact source-method count was **91/150 accepted, 59 pending**. We examined 25 different pending authored recipes: **14 method reviews are proposed in code and 11 candidates remain unaccepted** with evidence/reasons in [the seventh bulk QA report](docs/qa/M2_YAR6_BULK25_20261205.md). The candidate registry temporarily yields 105 records/45 remaining in code, but this count is **not accepted until the exact Android CI Gauntlet succeeds**.

Implementation changed source methods where the published technique exposed a defect: shchi now uses the listed sauté oil; turkey peppers fully cook rice and brown turkey before stuffing; chickpeas roast drained/dried with the vegetables; chicken skewers use a griddle pan and remove the mismatched whole-lemon input; salmon peppers use fully cooked rice, blanched pepper and precooked salmon; tofu/broccoli/oat patties use cooked broccoli, soaked/dry oats and pan-frying. The raw turkey soup and cod stuffed tomatoes now specify USDA FSIS poultry/fish center temperatures. The accepted 14 records freeze their authored recipe SHA, factual method excerpt SHA, input weights and independent approximate raw K/P/F/C; the 11 rejected candidates stay outside the registry. None of these local hashes authenticates publisher HTML, and no finished cooked yield, retailer SKU allergen label, diet adequacy or physical cooking trial is claimed.

**Local checks PASS:** 134 Python tests; `tools/audit_m0.py`; `tools/audit_no_runtime_ai.py`; `git diff --check`; independent SHA and raw input K/P/F/C recomputation for the 14 candidate records. Android Gradle/emulator execution is delegated to the repository's existing GitHub Actions workflow because this cloud shell has no local Gradle/Android SDK. Record the exact source/test SHA and CI result after it completes. M2 stays OPEN; M3/M4/M5-physical/M6 remain independent gates. Next task after this batch Gauntlet: review 20–25 other pending authored recipes.
