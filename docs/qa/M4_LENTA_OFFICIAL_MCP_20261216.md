# M4 · Lenta Tech official MCP storefront

## Current exact-SHA verification · 2026-12-18 · `0a2c07f050b144a5b17239acbe15874b6207fb1d`

Exact source/test SHA [`0a2c07f050b144a5b17239acbe15874b6207fb1d`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/0a2c07f050b144a5b17239acbe15874b6207fb1d)
passed Android CI [#50344362876](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50344362876): static/JVM checks, debug APK
build and UI smoke passed. The M5 ADB OS force-stop/cold relaunch proof
passed 31/31 on an API 35 emulator. Artifact [#17250106384](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50344362876/artifacts/17250106384),
SHA-256 `03a3ee0df47461fa19e02c4262d35da1b1653deac7f273e81ddde6cd9c5c7e62`.
Screenshots artifact [#17249684925](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50344362876/artifacts/17249684925), SHA-256
`648c9523fddabe7fea2b40f32f220dde2fae28d03e29d337c06a2e9ca065a9e9`. No
physical Android device was tested. M6 installed-update/profile restore passed
in [#50344362627](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50344362627) with an ephemeral CI signer.

The read-only production Lenta audit at branch alias 704 completed in
[#50348776355](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50348776355) on the exact SHA: 31 distinct needs, 38 search
requests (seven neutral-synonym fallbacks), 157 candidates, 92 exact-price
offers across 25 ingredients and 14 weighed offers. Missing exact-price IDs:
`bell_pepper`, `cod`, `egg`, `oil`, `salmon`, `zucchini`. Salmon now has zero
accepted exact-price offers; the observed prepared product “Оливки с лососем
ITLV зеленые, 300г” is rejected by the matcher and guarded by both offline and
live regression assertions. Instrumentation is `OK (1 test)` / code `-1`.
Parsed-only artifact [#17250885627](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50348776355/artifacts/17250885627), SHA-256
`43efbf0f416b6f8939f7aa25522380f21cd58c4950915d53da38a6f98f646acf`.

The run's separate public VkusVill pilot ended `PUBLIC_SEARCH_UNAVAILABLE`
with zero visible SKU references; the Lenta Android adapter job succeeded.
The M4 week price gate [#50344362607](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50344362607) produced 7 days, 21
meals and 31 needs but full-week cost remains UNKNOWN. These are source-scoped
parser observations, not complete weekly pricing or an affordability result.
M4/MVP remain OPEN. Next task is to add source-backed mappings for count and
volume pack units, improve exact coverage for remaining needs without
loosening safety exclusions, then recompute real purchase-pack cost.

## Historical exact-SHA verification · 2026-12-16


Implementation/test SHA
[`3f22c13017614200b20c1f4cc525ca6ab0090837`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/3f22c13017614200b20c1f4cc525ca6ab0090837)
passed the full Android workflow [#49724674741](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741):
`OK (157 tests)`, instrumentation code `-1`, static/JVM and debug APK pass.
The production stock-bound test verifies stock 6, sale max 40, step 2 yields
no more than three whole sale quanta. M5 ADB force-stop/cold relaunch passed
31/31 emulator steps. UI screenshot artifact
[#16967370270](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741/artifacts/16967370270),
SHA-256 `c8333f58480eb7cbb18a693a0384e37a9da82ab015d9c5b8845602fb5040647d`;
M5 proof artifact
[#16967395591](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741/artifacts/16967395591),
SHA-256 `67b952d94b8d7d18d00724fde1e1e94b4e7eb7e418176e5054918fe7404829b7`.
These are Android emulator results; physical-device behavior is not verified.

Full public VkusVill search [#49727316024](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727316024)
completed 37/37 anonymous queries, discovering 789 unique SKU references and
897 visible result references. Artifact
[#16966744232](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727316024/artifacts/16966744232),
SHA-256 `e42f53456a634997971568c70ed24d968492c3dab8ef5c97b9ec4dbd0843b352`.
This source exposes discovery references only: verified locality prices,
ingredient-to-SKU equivalences and physical package labels are all zero. It
cannot be counted as retailer offers or parser coverage.

Exact-SHA production Android audit [#49727977533](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727977533)
completed successfully on SHA `3f22c130`: JUnit `OK (1 test)`, instrumentation
code `-1`, API 35, public Lenta alias 704. It queried eight needs, parsed 27
candidates and returned 18 exact-price offers, including four weighed offers.
Ingredient coverage in the actual run was oats 6, apples 1, bananas 1, beef 1,
bell pepper 0, broccoli 2, buckwheat 6, cabbage 1. Artifact
[#16967790091](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49727977533/artifacts/16967790091),
SHA-256 `e157c9e7160f237719dd439a9fc2cc6ba0c5704a95dbbddd24952cddfdded211`,
contains parsed observations and instrumentation output, not source documents.

The tested SHA `3f22c130` used `take(8)`, so that live result was partial.
Commit `2ebb20ab` removes that cap, submits all distinct production-week
ingredient needs, and reports missing-offer IDs. Same-SHA Android CI rerun
[#49729469120](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49729469120)
passed: `OK (157 tests)`, instrumentation code `-1`, and M5 force-stop/cold
relaunch 31/31. The first attempt had one store-switch UI timeout; this was not
reproduced on rerun and its cause is unknown. Screenshot artifact
[#16969904275](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49729469120/artifacts/16969904275),
SHA-256 `e8c1c1d81d55f1fcb2bf47aba0e7c0d25c9c8c6ac381dcbbf14aebf0964b8ae6`;
M5 artifact [#16970547467](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49729469120/artifacts/16970547467),
SHA-256 `cbb67039729edf141c84deaf0f7c151ba1b410e628954a5a8c3ef80282391fc2`.
Full-week live run [#49736427398](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49736427398)
passed its instrumentation transport test on exact SHA `2ebb20ab`: API 35,
alias 704, 31/31 distinct production needs queried, 177 candidates, 114
price-shaped offers across 28 ingredient IDs, and 16 weighed detail results.
Three IDs had no exact-price offer (`bell_pepper`, `egg`, `oil`). Parsed-only
artifact [#16969634445](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49736427398/artifacts/16969634445),
SHA-256 `cd858fb2c9e7c37e5e03ff8b3a38b7f229125c4e2b88129c05021f9f2985f790`,
contains the observed instrumentation/parser output.

**Business-data acceptance failed despite the JUnit PASS.** Live offers
included false raw-ingredient matches: carrot salad (`по-корейски`), chicken
cat food and flavored chicken, cod liver/roe, lentil pasta/prepared dal, a
mixed millet/rice product, prepared mushroom dish, pear dairy/desserts, salmon
riet/crackers/pancake, flavored tofu pâté, turkey ham, and zucchini in adjika.
These must not enter basket pricing. Commit `ec2bcffc` adds fail-closed matcher
rules, 9 domain regression tests and independent assertions in the live test.
Android CI [#50313814598](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50313814598)
passed on that SHA: `OK (157 tests)`, instrumentation code `-1`, and M5
force-stop/cold relaunch 31/31. M4 weekly planner gate
[#50313815050](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50313815050)
also passed; the VkusVill public search was unavailable in this run and gives
no coverage.

Live rerun [#50317905758](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50317905758)
failed before any parser observations were emitted: the Lenta catalog did not
answer all requests, and its instrumentation failed closed rather than using
partial offers. The log artifact [#17236761402](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/50317905758/artifacts/17236761402),
SHA-256 `576e131c962a0b74c825d1153aca9388fcabe87c63bd4e2b4aa997b24a1aec42`,
contains the test failure and an empty observations log. The test lacked a
completed-query count; the current uncommitted follow-up adds that diagnostic
and bounded retries for transient transport errors/timeouts/HTTP 408, 429 and
5xx (1s, then 2s). New regression coverage verifies a one-off IOException
recovers on a read-only query. Re-run CI and the full live audit on the next
SHA. M4 remains OPEN and full basket cost remains UNKNOWN.

## Latest exact-SHA production adapter audit · 2026-12-16

Run [#49716854398](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49716854398)
passed the read-only policy/parser job and the production Android adapter test
on API 35, SHA `bfabd2b77392e412cd80a949439a55af295e18db`. Against the selected
public alias `704` in Saint Petersburg, the actual planner supplied eight
ingredient needs. The adapter parsed 27 candidates and returned 18 exact-price
offers, including four first-party weighed sale offers:

| Ingredient | Public item | Sale quantum | Price per quantum | Maximum quanta |
|---|---|---:|---:|---:|
| Apple | Яблоки Гала, весовые | 700 g | 83.99 ₽ | 80 |
| Banana | Бананы, весовые | 1,000 g | 149.99 ₽ | 5 |
| Broccoli | Капуста брокколи замороженная, весовая | 300 g | 78.00 ₽ | 7 |
| Cabbage | Капуста белокочанная, весовая | 2,500 g | 89.98 ₽ | 30 |

The Android instrumentation output was `OK (1 test)` with
`INSTRUMENTATION_CODE: -1`. This is evidence that the production app queried
official read-only search/details tools and parsed measured quantum/price/limits
for those results. It does not cover all 31 weekly needs, calculate a complete
weekly total, establish checkout price, or prove affordability. Full basket
cost remains UNKNOWN. The artifact route returned HTTP 403 through GitHub CLI.
The GitHub connector retrieved parsed-only artifact
[#16962753272](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49716854398/artifacts/16962753272),
SHA-256 `d980a76208190d479142602edc91a798240441c24b8efac35c50357333d94d65`.
It contains parser logs and instrumentation output, no raw MCP responses.

The follow-up regression `branchStockClampsWeightedSaleQuantaBeforeApplyingStep`
was added in `448a549e`. It pins stock independently from the max sale bound:
with stock 6, max 40 and step 2, the adapter must expose no more than three
whole sale increments. Exact Android verification is pending.

First PR Android run [#49723445745](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49723445745)
failed compiling that test because it asserted `RetailerOffer.stock`, which is
not part of the public model. Removed only that invalid assertion; the exact
maximum-purchasable-quanta assertion remains. The adapter already applies the
stock clamp before creating the offer. Exact-SHA rerun is pending.

On PR head `e8f103dd`, the M4 production-week gate
[#49723445795](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49723445795)
and public search audit
[#49723445828](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49723445828)
passed. Production planning remains 7 days / 21 meals / 31 needs; the week
price is UNKNOWN. M6 [#49723445846](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49723445846)
passed emulator update/profile restore. The failed Android CI was isolated to
compilation of the invalid test assertion above; app production code compiled.
Exact Android rerun with the corrected test is pending.

The preceding Android CI [#49715957902](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49715957902)
passed on source/test SHA `a7f9248043e3c52c4e2fad28ba2a4e23747deac9`:
156/156 instrumentation tests, 31/31 emulator force-stop/cold relaunch,
static/JVM/debug APK and independent M2/M3 evidence. Screenshots artifact
[#16961629654](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49715957902/artifacts/16961629654),
SHA-256 `1fc4ccc919ab5ded81773030d52f94e7ecea7f64abdd698d11e9be94e954ce0b`;
M5 artifact [#16962504958](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49715957902/artifacts/16962504958),
SHA-256 `f28044ce5985fb0c052944fc0396f628b683328d408acdab8acbc94e5d489066`.
It predates the stock-bound regression. M6 update/profile restore is being
repeated serially in run #49718920283 after the prior run hit an Android
app-not-responding dialog while emulator workflows overlapped.

Serial M6 rerun [#49718920283](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49718920283)
passed on exact head `bb35e7b5a961a6078dcd30d5c52995a3108b2337`:
`PASS_EMULATOR_INSTALLED_VERSION_UPDATE_AND_PROFILE_RESTORE`, profile restored
`True`. This is emulator update evidence using a disposable CI signer. It does
not verify durable signing or distribution. The previous attempt overlapped
other emulator jobs and showed an app-not-responding dialog; the serial pass
narrows the issue to a transient emulator-load condition without establishing
its precise root cause.

## Historical weighted-sale compile failures · resolved on `3f22c130`

Implementation code/test SHA
[`972372bd1b696a1b304164a540660a7958c00e6a`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/972372bd1b696a1b304164a540660a7958c00e6a)
has compile correction [`c78dab3b8dc0f86a040a839ffee08bb8a4eb851e`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/c78dab3b8dc0f86a040a839ffee08bb8a4eb851e)
on branch `codex/lenta-weight-quanta-20261216`. Android CI
[#49714526795](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49714526795)
failed at `:app:compileDebugKotlin`: nullable data-class properties from the
domain module cannot be smart-cast in the app module. The fix captures local
values, but has not run yet.

The following Android CI [#49715267905](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49715267905)
compiled production app and domain code, then failed during instrumentation
test compilation due to a missing `RetailerOfferMassEvidence` import in the
new UI test. Commit `641901f6` adds that import; exact rerun is pending.

Live-audit run [#49715960894](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49715960894)
also compiled the production app but stopped before its public MCP call because
the live test assertion smart-cast nullable fields from the domain module. The
assertion now binds local values in `f6802127`; rerun this live workflow before
claiming a first-party weighted-offer result.

M4 public chain gate [#49714532101](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49714532101)
passed on tree `80ac69ff` and exported 7 days / 21 meals / 31 needs. It does not
build the Android app or query weighted offers; total cost remains UNKNOWN.

adds a bounded first-party detail lookup for up to three package-less candidate
SKUs per ingredient. It accepts only the exact product ID/name/URL and selected
branch, a positive gram quantum, sale limits, and a regular/current price whose
per-kg conversion reconciles within one kopek. `saleLimit.step` multiplies the
base weight and price quantum; it never means grams. The count bounds and
remainder then flow through the domain basket/optimizers and persistent offer
model; the user-facing quantity is shown as `× N г`.

Tests now cover the 700 g / 83.99 ₽ Gala quantum, a step of two yielding 1,400 g
per purchase increment, min/max limits, card-price fallback, branch collisions,
rejected mismatched detail records, DataStore round-trip, and Products UI. These
are authored evidence only. Android CI and the API-35 live adapter audit are
being rerun on the corrected branch head. Local Gradle and Android SDK are
absent. Do not promote the slice to PASS until those results are inspected. The
weekly basket remains incomplete and its total remains UNKNOWN.

## Historical exact-SHA production audit · `a1adfec9`

Live Android audit [#49707913549](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707913549)
passed on API 35: JUnit `OK (1 test)`, instrumentation code `-1`, selected
public alias `704`, Saint Petersburg, eight queries from the production
seven-day planner. The adapter parsed **27 candidates** and returned **14
whole-package offers** with matching named mass and visible price. Per-need
offers: oats 6, apple 0, banana 0, beef 1, bell pepper 0, broccoli 1,
buckwheat 6, cabbage 0. The previous live sample contained banana-flavoured
dairy, broccoli purees/mix and a sweet-pepper bruschetta; these no longer pass
the price matcher. This subset is not a complete weekly quote and makes no
checkout, availability, nutrition or allergen claim.

An additional read-only call to the official `storefront_product_details` for
public alias 704 / Gala apple product 305270 returned `isWeight=true`,
`quantityUnit=g`, `weightGrams=700`, `pricePerKgRegular=119.99` RUB and
`saleLimit` min 1 / max 80 / step 1. The official tool description says
`saleLimit.min/max/step` are **quantity quanta, not grams**, and that `price`
is for the `weightGrams` quantum. Therefore a purchase quantum is 700 g and
costs 83.99 ₽ at the current regular price; `step=1` must not be interpreted as
a one-gram sale step. `stepGrams` and `quantityUnit` are legacy fields. The
Android app has not integrated this detail/quantum model yet; the current 14
fixed-package quotes are not full coverage.

The same exact SHA passed Android CI [#49707897500](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500):
152/152 instrumentation and 31/31 emulator force-stop/cold-relaunch steps;
M6 update/profile restore passed [#49707897641](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897641).
Screenshot artifact [#16960200290](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500/artifacts/16960200290),
SHA-256 `dcaffdd705b4a279dc0abc2daf6b86b36341f18ad1e61dec2b9203543428f8b5`;
M5 evidence artifact [#16960565122](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500/artifacts/16960565122),
SHA-256 `87899e7e8e9e845b69973ba184e78672b5dd7f2fa136d27f3daab35e9328718b`.
Emulator only; a physical-device update test remains unperformed.

## First-party source review

- Official Lenta Tech announcement: <https://lenta.tech/mediacenter/novosti-lenta-tech/lenta-tech-podklyuchila-mcp-server-dlya-pokupok-cherez-ii-pomoshhnikov>
- Official MCP endpoint and tool descriptions: <https://mcp.lenta.com/mcp>
- The public MCP transport accepted a normal JSON-RPC `initialize` and exposed
  `tools/list` without an authorization token. The read-only tools are marked
  idempotent/read-only by the endpoint. `storefront_stores_list` provides public
  stores by city; `storefront_resolve_store` resolves a public shop address to
  an `aliasId`; `storefront_products_search` searches a specific alias and
  returns visible price, regular price, price type, package, stock, and canonical
  Lenta URL. The connector does not use `storefront_user_profile` or
  `storefront_cart_link_create`.

The public `tools/list` schema for `storefront_product_details` explicitly says
that, for `isWeight=true`, `saleLimit.min/max/step` and `stock` are **basket
quantity quanta**, not grams. `storefront_cart_link_create` repeats that a
requested quantity is a whole number of quanta divisible by `step`. The app
therefore clamps purchasable quanta to `min(saleLimit.max, stock)`, rounds down
to the step, and multiplies base `weightGrams` and base `price` by that step to
derive a whole sale increment. It does not use legacy `stepGrams` or infer that
one increment is 1 kg.

## Direct source observation (not app/CI evidence)

On 2026-12-16, a read-only request for Saint Petersburg stores returned public
shop code `0704` at `пр-т Юрия Гагарина 71 лит.А`. Resolving that public store
address returned `aliasId=704` for nearby Lenta supermarket `ТК704`. Searching
"овсяные хлопья" at alias `704` returned fixed-pack cards including:

| Product | Visible package | `price` | `priceRegular` | `priceType` | `stock` |
|---|---:|---:|---:|---|---:|
| Ясно Солнышко №2 | 800 g | 144.99 ₽ | 179.99 ₽ | promo | 6 |
| Лента Экстра | 500 g | 49.99 ₽ | 59.99 ₽ | promo | 17 |

These are store-specific public catalog observations. They are not checkout
prices, final sale guarantees, allergen-label verification, manufacturer proof,
or proof that the whole weekly basket is affordable. A card-only `priceType`
must use the public `priceRegular`; the current implementation assumes no user
loyalty card. Promo pricing follows the official tool description and can still
change before purchase.

## Android integration added; exact-code evidence pending

The production Android adapter now:

- asks the user to select a concrete public store address returned for their
  chosen city; it never sends a home address;
- resolves the selected store to the MCP `aliasId` and checks that the returned
  hub type/distance match the selected public point;
- calls only read-only product search, one generic ingredient query at a time;
- validates the selected `storeId`, canonical `lenta.com/product/...-<id>/`
  URL, ingredient matcher, positive price, and matching title/package mass;
- quotes whole packages only; mass mismatch, non-equivalent variants, absent
  price, loyalty-only price without regular price, or incomplete scans remain
  unpriced;
- maps source stock counts to branch-time status without claiming checkout
  certainty;
- persists branch ID with each offer and clears Lenta offers when city or branch
  changes; no user profile, cart, credentials, or raw response body is stored.

Automated coverage was added for package filtering, loyalty-card pricing,
selected branch identity, directory resolution, partial failure, DataStore
branch scoping, and the production Products flow. Exact run #49687383504 found
Kotlin visibility and converter-call compile errors; live run #49687458794
stopped there before querying the MCP. Follow-up CI #49688333032 confirmed the
production APK compiled but failed on one extra closing brace in the new
instrumented JSON fixture; live run #49688378541 stopped at the same test
compile step. The fixture syntax is corrected locally, pending a new exact-SHA
Android CI and live emulator run. Run #49689439963 was marked success by GitHub
Actions, but its JUnit output showed `initializationError` because the live test
method returned the integer from `Log.i`; it did not call the official MCP.
The test was fixed to return `Unit`. On exact SHA
`83dfe90d4edd875c9e93479defad572f881b8b17`, the API 35 emulator executed the
test (`OK (1 test)`) and queried alias 704: 7 oat product cards parsed into 7
named-mass/visible-price offers. This is a one-category observation, not
complete store/basket coverage. The job was marked FAIL because the guard
expected code 0; Android's successful `RESULT_OK` is -1. The source response
also exposed a matcher false positive: “БЫСТРОВ Клубника с молоком, 6х40г” was
accepted as plain oats. Matcher rules now reject flavored/milk/ready-to-eat oat
products, with a regression for that exact observed title. The workflow gate
requires code -1 and `OK (1 test)`. These changes were verified on SHA
[`8b059a990031fbfe40d7a3014d38c25d7ba5da15`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/8b059a990031fbfe40d7a3014d38c25d7ba5da15):
live Android run [#49692744360](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49692744360)
passed, queried alias 704 and yielded **6 appropriate named-mass/price offers**.
Parsed-only artifact [#16952535007](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49692744360/artifacts/16952535007),
SHA-256 `92e430eb12502a4ecd23e720c16183461e2ac0d5a02b041afb11c5d87840422e`.
The M4 production-week gate #49692740595 passed and generated 7 days, 21 meals,
31 shopping needs; whole-week prices remain UNKNOWN. Exact Android CI
#49692740619 passed static/JVM and debug build; emulator UI smoke is running.
Local Gradle is unavailable, so the cloud runner is the supported verification
path.
The registered workflow has an opt-in `lenta_mcp_live=true` input. Its live test
uses the public alias `704`, reads one oats query through the production Android
adapter, and archives only parsed candidates/instrumentation, never source HTML.

## Remaining M4 limits

## Android emulator follow-up

Full CI run [#49692740619](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49692740619)
on SHA `8b059a990031fbfe40d7a3014d38c25d7ba5da15` passed static/JVM and APK but
reported 5/152 emulator test failures. Exact follow-up SHA
`1a2f85f8268c1509b25b917c717b01cdfa90bba9` fixed JSON-null branch decoding and
three persistence/UI assertions; it passed **151/152** instrumentation tests.
The remaining failure was the unsupported-store UI scenario selecting Lenta
without selecting a public branch, which correctly left Save disabled after
the parser integration. The test now chooses Pyaterochka, the unsupported
price-reader chain, to check the intended UNKNOWN-price behavior. On the same
SHA the independent OS force-stop/cold-relaunch probe passed **31 steps**, M6
update/profile restoration passed in [#49696718951](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49696718951),
and the M4 price gate passed in [#49696718837](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49696718837).
Exact-SHA full CI rerun with the corrected scenario is pending. Local Gradle is
unavailable, so CI is the executable verification path.

## Production-week subset audit and category-matcher correction

On exact SHA `7f931b206d76333365c9116b37073e11ab09e07e`, the opt-in live Android
test [#49700368597](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49700368597)
passed `OK (1 test)` / `INSTRUMENTATION_CODE: -1` on API 35. It sent eight
generic ingredient searches from the production planner's real week to public
Lenta alias `704` in Saint Petersburg: oats, apple, banana, beef, bell pepper,
broccoli, buckwheat, and cabbage. The adapter parsed 35 candidate cards and
returned 20 title-mass-price package offers. The real response revealed that
banana search candidates included banana-flavoured biolact, cottage-cheese
dessert, and ice cream; the broad keyword matcher was incorrectly treating
those three packaged foods as raw bananas. Code/test SHA
[`9ecd08e17bb70425ed3b3b3b5c985d6fa48e4209`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/9ecd08e17bb70425ed3b3b3b5c985d6fa48e4209)
limits both ingredient and price matching to fresh-banana listings and adds the
observed names as negative JVM cases; live result logging is grouped per
ingredient so the next run can confirm the offers are gone. Do not use the prior 20-offer count as
current matcher coverage. Whole-week cost remains UNKNOWN: eight queries are
only a subset, not the basket's complete priced coverage. The public search
workflow job also passed its no-AI policy checks.

The full Android CI on that same SHA passed static/JVM but reported 151/152
instrumentation tests. Its one unsupported-store test was still selecting
Pyaterochka through a transient empty selection after starting with only
Magnit. Code/test SHA `9ecd08e1` initializes both supported Magnit and unsupported
Pyaterochka, removes only Magnit, and asserts chip selection and save readiness.
The M5 OS-level probe passed 31/31 cold-relaunch steps and M6 update/profile
restoration passed. Exact-SHA rerun with this UI-test adjustment and the
banana matcher change remains pending.

- The MCP is a new source for Lenta only; it does not resolve Magnit's three
  remaining package-unit gaps or the previous incomplete basket.
- A successful single-ingredient live audit will not prove 37/37 ingredient
  coverage or a full week's price. The ordinary app's multi-ingredient request
  must complete before any subtotal is presented as a complete basket.
- Stock and prices are specific to the selected public branch and observation
  time; they are not checkout-confirmed.
- Exact-SKU allergy traces, manufacturer identity, nutritional adequacy, and
  physical-device behavior remain separate open gates.
