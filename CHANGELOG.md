# Unreleased · 2026-12-16

- Exact code/test SHA `3f22c13017614200b20c1f4cc525ca6ab0090837` passed
  Android CI [#49724674741](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49724674741):
  static/JVM, debug APK, **157/157 instrumentation tests**, and **31/31
  emulator ADB force-stop/cold-relaunch checks**. Screenshot artifact
  `16967370270` (SHA-256
  `c8333f58480eb7cbb18a693a0384e37a9da82ab015d9c5b8845602fb5040647d`); M5
  evidence `16967395591` (SHA-256
  `67b952d94b8d7d18d00724fde1e1e94b4e7eb7e418176e5054918fe7404829b7`). Emulator
  only; physical-device QA remains open. This exact run covers the weighted
  stock/step regression.
- The same SHA's public VkusVill search run
  `#49727316024` completed all 37 queries and recorded 789 unique public SKU
  references. It found **zero** verified locality prices, package labels, or
  ingredient-to-SKU equivalences. The search artifact `16966744232` has SHA-256
  `e42f53456a634997971568c70ed24d968492c3dab8ef5c97b9ec4dbd0843b352`; this
  does not satisfy M4 SKU or full-week price acceptance.
- Production Android Lenta audit `#49727977533` passed on exact SHA `3f22c130`
  on API 35 at alias 704: 8 needs, 27 candidates, 18 exact-price offers, and
  four weighed goods. It remains a partial slice; full-week cost is UNKNOWN.
  The current live test hard-capped at eight needs; commit `2ebb20ab` expands it
  to all distinct production-week ingredients. The same-SHA Android rerun is
  passed on same-SHA rerun `#49729469120`: 157/157 instrumentation tests and
  31/31 M5 ADB cold-relaunch steps. The first attempt had a non-reproduced
  store-switch UI timeout; cause not established. M4 week gate, public search
  and M6 update checks passed. Full-week scan `#49736427398` covered 31/31
  ingredient needs but exposed prepared/pet-food false matches. `ec2bcffc`
  added fail-closed matcher rules and Android CI passed 157/157 plus M5 31/31.
  Live rerun `#50317905758` failed closed before observations because Lenta did
  not answer all requests; bounded transport retry and progress diagnostics
  are in progress. Do not reuse the false-match offer counts.
- M6 previous-APK update/profile restore passed on exact SHA in `#49724674730`
  with an ephemeral signer. Permanent release signing and distributable APK
  remain unverified.

- Implemented and verified in exact Android CI a Lenta weighed-sale path: the Android adapter checks first-party
  product details against the exact search item and selected branch, reconciles
  sale quanta with weight, limits, stock, and unit price, and uses the regular
  price when the shown price is loyalty-card-only. Purchase quantity, bounds,
  price, and leftover grams now flow through persistence, basket optimizers and
  the Products screen. UI labels a sale quantum as `× N г` instead of a sealed
  pack. This is committed at `972372bd`; exact Android CI passed. The fresh live
  audit is tracked separately above.
- Added unit, adapter, DataStore and Products UI regressions for quantum step,
  minimum/maximum quantity, branch scoping, regular price, surplus, and weighed
  item labeling. Exact Android CI passed on `3f22c130`.
- The first exact Android CI `#49714526795` failed at Kotlin compilation because
  the app module smart-cast nullable domain properties. Commit `c78dab3b` binds
  them to local values; exact Android CI passed on `3f22c130`.
- M4 chain gate `#49714532101` passed on tree `80ac69ff`, exporting the real
  seven-day planner result (7 days, 21 meals, 31 needs). The week total and
  affordability remain UNKNOWN; this is not weighted-Lenta evidence.
- Android CI `#49715267905` compiled production app and JVM tests, then caught a
  missing test import during Android instrumentation compilation. Added the
  import in `641901f6`; another exact-SHA run is pending.
- Live Lenta run `#49715960894` built the production app but stopped during live
  instrumentation compilation on nullable-bound smart-casts. Fixed the live
  assertion in `f6802127`; a new exact-SHA live run is tracked above.
- Rechecked the official MCP schema: both `stock` and `saleLimit.min/max/step`
  are basket quantity quanta for weighed goods. The parser's stock clamp and
  step math match the first-party description; `stepGrams` is explicitly legacy.

- Hardened retailer price matching after a real eight-ingredient Lenta query
  returned broccoli puree/mix and pepper bruschetta alongside loose produce.
  Exact observed prepared products now fail closed; the live audit on exact
  SHA `a1adfec9` reports 27 candidates and 14 mass+price package offers.
- Fixed the seeded-store predicate in the weekly price UI test. The seeded week
  has only Magnit selected, and the test now expects that state before adding
  Pyaterochka through the UI.
- Exact Android CI [#49707897500](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500)
  passed **152/152 instrumentation tests** and **31/31 emulator cold-relaunch
  steps**; M6 installed-update/profile restore passed [#49707897641](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897641).
  UI screenshot artifact [#16960200290](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500/artifacts/16960200290),
  ZIP SHA-256 `dcaffdd705b4a279dc0abc2daf6b86b36341f18ad1e61dec2b9203543428f8b5`;
  M5 evidence [#16960565122](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49707897500/artifacts/16960565122),
  ZIP SHA-256 `87899e7e8e9e845b69973ba184e78672b5dd7f2fa136d27f3daab35e9328718b`.
- The official Lenta MCP product details expose a supported weighed-goods
  path: `isWeight`, `weightGrams`, `pricePerKgRegular`, and `saleLimit`. A
  first-party Gala apple detail showed 700 g per quantity quantum and
  119.99 ₽/kg regular. The MCP schema says sale steps are quantity quanta, not
  grams, and the listed price is for one `weightGrams` quantum (83.99 ₽ for
  this SKU). This is source capability, not app functionality yet; basket/UI
  support for weighed offers is the next parser task.
- Added an opt-in Android Emulator audit to the existing manual M4 workflow for the production
  VkusVill public-search adapter. It checks permitted live search behavior and
  exact per-item price plus named pack mass without retaining raw HTML. The
  production adapter passed on API 35 Emulator: 2/2 searches, 13 cards, 10
  valid package offers; availability remains UNKNOWN. A standalone workflow was
  not dispatchable before default-branch registration, so the existing
  registered workflow is reused.
- Corrected the emulator runner script to use absolute Gradle/APK paths after
  its first attempt revealed that working-directory changes did not persist
  between script lines.
- After inspecting real cards, added price matching that excludes sweetened or
  crunchy oat cereal from plain-oats offers, with JVM/Android/live regression
  assertions. Exact SHA `add74f51` passed the live Android audit and standard
  Android CI: 143/143 instrumentation tests and 31/31 emulator cold-relaunch
  steps; screenshot and M5 evidence artifacts were uploaded.
- Recorded current Magnit evidence: 35/35 public pages observed; the production
  week has 28/31 exact package-count rows and 8,054.58 ₽ known subtotal, already
  above the 356 ₽ test budget. Banana, egg and oil conversions remain unknown;
  there is no verified full-week total. This is a gate update, not an MVP claim.
- Added a read-only Android connector to Lenta Tech's official public MCP
  storefront. The Products flow requires the user to select a concrete public
  branch; branch ID, price-card rules, named package mass and catalog stock are
  validated before a retailer offer is saved. Exact-code Android CI and a live
  emulator audit are pending; no budget or stock-completeness claim is made.

## 2026-12-15 · точная цена упаковки в поиске ВкусВилла

- Android-адаптер сохраняет видимую текущую цену `₽/шт` как package offer только при явной массе в заголовке той же карточки. SKU #64315 «Хлопья овсяные, 400 г» показал 65 ₽/шт; 650 г потребности дают 2 упаковки за 130 ₽ и 150 г остатка. Наличие неизвестно, checkout не подтверждён. Цена `₽/кг` куриного SKU #488 остаётся справочной; SKU #1248 с неоднозначными поставщиками не предлагается для планирования.
- Исправлено восстановление VkusVill offers из ProfileStore snapshot: ранее сохранённые предложения отбрасывал decoder, разрешавший только Magnit. UI, exact-price и persistence regressions вошли в прогон.
- Exact SHA [`11601f59b67bb75b83f84fba745d000aa18ed349`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/11601f59b67bb75b83f84fba745d000aa18ed349): Android CI [#49669712428](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428) passed **142/142 Android instrumentation tests** and **31/31 emulator cold-relaunch checks**. M4 offline gate [#49669712429](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712429) and M6 update/profile restore [#49669712376](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712376) passed. Full-week store cost and current stock remain UNKNOWN; `/goods/` stays disallowed and unfetched.
- UI screenshots [artifact #16941783112](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428/artifacts/16941783112), SHA-256 `a1d44a8849767c5d9667945b6bd31fb6b76a31924a728f4699ea582550952905`; M5 evidence [#16942223652](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49669712428/artifacts/16942223652), SHA-256 `1f29f5a97fac0ca7ff441182d73d5cb3e07b92d4bc7ffc30ec1e6cb7f00fcfc7`. M6 artifact #16941009309 is unsigned/non-installable. Emulator only.


## 2026-12-15 · visible VkusVill unit-price reference in public search

- The Android VkusVill adapter reads only the robot-permitted public search page and binds a price to its exact product card. It accepts only the visible current `.ProductCard__price .Price--label` per-kilogram text; hidden and struck-through values are ignored. Candidate data retains source-search URL, optional price in kopeks per kg, and package mass only when present in the product title.
- The grocery UI labels this explicitly as a reference price per kilogram and says when package size is unknown. This value never enters package quotes, basket totals, or budget calculations. Public `/goods/` details remain off-limits under robots and returned HTTP 401; no retry or bypass was added.
- Live read-only public-search evidence: chicken SKU #488 showed 695 ₽/кг. The package size, stock, checkout price, and final purchase cost remain unknown. Magnit is still the only on-device automatic parser feeding observed package prices into basket math.
- Exact code/test SHA [`d467a25b0cf822a517bb15c3dd500140a84b6773`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/d467a25b0cf822a517bb15c3dd500140a84b6773) passed Android CI [#49650760564](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49650760564): JVM/debug build, **139/139 Android instrumentation tests**, **31/31 emulator force-stop/cold-relaunch checks**. M4 offline gate [#49650760425](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49650760425) and M6 emulator update/profile-restore [#49650760384](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49650760384) passed. UI screenshot [artifact #16931559878](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49650760564/artifacts/16931559878), ZIP SHA-256 `43cc9fa74262a624a094ee149b4d987705c4d9b722c01aad77a0c4e418176323`; M5 evidence [#16933272726](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49650760564/artifacts/16933272726), ZIP SHA-256 `397cb1b68665affc2fe1a4eb7aa06dfc1a5d4c2329e28aee2a0d5a3e375ca64b`. All Android UI evidence is emulator-only. M6 APK remains unsigned/non-installable; production signer, physical-device testing, full-week store pricing, and M4 remain OPEN.

## 2026-12-15 · VkusVill robots precedence in the Android parser

- The VkusVill public-search adapter now checks robots policy against each exact encoded query URL, applies wildcard and longest-rule precedence (Allow wins equal specificity), and enforces the published crawl delay with a two-second floor. If a query is denied or robots parsing fails, the adapter stops before sending it.
- Added Android instrumentation regression coverage for broad query disallow with a more specific allow, per-query disallow, equal specificity, unrelated user-agent groups, and the existing denied/placeholder/captcha paths.
- Direct read-only source check confirmed that current robots permits `/search/?q=*` but disallows hyphenated `/goods/` pages; the oats product detail endpoint returned HTTP 401. VkusVill stays name-only and cannot provide a confirmed basket price or package size.
- Exact code/test SHA [`58f100a98ec41d3a4c68b5cfa9530e918d562153`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/58f100a98ec41d3a4c68b5cfa9530e918d562153): Android CI [#49643057630](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057630) passed JVM/debug build, **138/138 instrumentation tests**, **31/31 emulator force-stop/cold-relaunch steps**; M4 offline gate [#49643057261](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49643057261) passed. This does not certify live VkusVill price parsing. Evidence and limits: [M4 VkusVill robots gate](docs/qa/M4_VKUSVILL_ROBOTS_GATE_20261215.md).

## 2026-12-15 · clarify M2/M3 evidence and revalidate compact UI

- M3 independent audit output now distinguishes M2 checks it does not evaluate from whole-dish yield coverage. Regression tests assert the new explicit fields and reject the former ambiguous `M2_independently_verified_recipes` key.
- Android CI on exact code/test SHA [`4f2812852b79fbb21d703bcafb5dd90d5312619f`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/4f2812852b79fbb21d703bcafb5dd90d5312619f), run [#49511493700](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493700), passed static/JVM + debug APK, **136/136 Android UI tests**, and **31/31 M5 emulator OS force-stop/cold-relaunch steps**. Screenshot artifact [#16866927308](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493700/artifacts/16866927308), M5 evidence [#16866622670](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493700/artifacts/16866622670). These are emulator results.
- M2 documentary methods and raw K/P/F/C remain 150/150 PASS; 9 cooked components were independently recalculated. Whole-dish yield/cooked nutrition, nutritional adequacy, and current exact-SKU allergen/traces remain OPEN. M3 week export has 7 days / 21 meals / 31 needs with price status UNKNOWN.
- M4 offline PR gate [#49511493664](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493664) passed. M6 [#49511493811](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49511493811) passed emulator update/profile restore; APK versionCode 9 is unsigned/non-installable, SHA-256 `f9b7b706c48c40ae0bd4c1cf3243c75e145a663abce08ca83cf163e753589d53`. Production signing and physical-device update remain unverified.

## 2026-12-13 · clarify user-priced chickpea cans

- Exact TDD RED on test-only commit [`ca0d09b105d2cc3f2546087c66ed16489b7b3672`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/ca0d09b105d2cc3f2546087c66ed16489b7b3672): Android CI [#49141298644](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49141298644) passed static/JVM and debug APK, then **134/135 UI tests passed**. The sole failure showed the production text `3 уп. по 240 г` where the UI test expects the user-priced count of cans and declared drained mass. M5 OS force-stop/cold-relaunch passed **31/31** on the emulator.
- The failed-run UI screenshot artifact [#16687954617](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49141298644/artifacts/16687954617) has ZIP SHA-256 `7dd01f21ee3142361de48df48f8b0429addf392d7e9ebde9d08cc992c5ebdaea`. The M5 process-death evidence [#16688981756](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49141298644/artifacts/16688981756) has ZIP SHA-256 `db89bf9ce56eac9ab664569f91c84f0e6d05b5930373d6d71d2c74adb70813f7`.
- Code/test SHA [`10c90e57596f6806b275ef9220a70a199f1c240f`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/10c90e57596f6806b275ef9220a70a199f1c240f) formats a user-priced chickpea purchase as a number of cans, the declared drained grams per can, price, and drained chickpea remainder. Russian count forms for 1, 2, 5, 11 and 21 cans are covered while generic rice package text stays unchanged.
- Exact Android CI [#49143951736](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736) passed static/JVM and debug APK, **136/136 Android UI tests**, and **31/31 M5 emulator OS force-stop/cold-relaunch steps**. M5 evidence [#16690121282](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736/artifacts/16690121282), ZIP SHA-256 `f380e032b8dc8b9a5891ac4bdfe16238c32b0ee2ba5f269531190efa74c4d918`; actual app UI screenshots [#16689623551](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951736/artifacts/16689623551), ZIP SHA-256 `3683a6476e31df04a0e529ddf0e459c9d84b22f9ff8ad9155d7034c0867737a8`. Emulator evidence only.
- M4 offline gate [#49143951651](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951651) and M6 installed-update/profile-restore smoke [#49143951637](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951637) passed on this candidate. M6 artifact [#16689003251](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49143951637/artifacts/16689003251) remains unsigned/non-installable; public reads were skipped by the M4 PR guard. Full M2, M4, functional MVP and user-installable release remain OPEN.

## 2026-12-13 · expired pantry explanation survives Android process death

- Exact source/test SHA [1f53480213960528dcb8c53efbc4722ce4f9d0c6](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/1f53480213960528dcb8c53efbc4722ce4f9d0c6) extends the M5 ADB flow with separate usable and expired stock. After Android OS force-stop and a new process, the saved week, expired lot and date, warning, and purchase need persist; usable stock still removes its covered purchase. The app already excluded expired stock, so this change strengthens process-death evidence and handles an emulator Pixel Launcher ANR overlay in the test harness only.
- Android CI [#49074264914](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264914) passed static/JVM, debug APK, **133/133 UI tests**, and **17/17 M5 emulator cold-relaunch steps**. M5 evidence [#16660010664](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264914/artifacts/16660010664), ZIP SHA-256 `dab55e6f7633e3de241c3a0a79d1bf1ea9b50589ad5d0950496ea3e4ac9fb66a`; screenshots [#16659876274](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264914/artifacts/16659876274), ZIP SHA-256 `3afdd3fd89421beb65f2a3d377f945fbba42aa761a87cd96cb6592f454ea9073`.
- M4 PR gate [#49074264902](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264902) passed offline only. M6 installed-update/profile-restore smoke [#49074264903](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264903) passed with an ephemeral signer; artifact [#16658943261](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49074264903/artifacts/16658943261) is unsigned/non-installable. Physical-device persistence/update and production signing remain open.
- Next: exercise profile A as one production flow combining a 100 ₽ budget, minimal equipment and disliked ingredients. Keep the hard gates effective and communicate the partial-budget result accurately. See the expired-stock cold-relaunch [Gauntlet](docs/qa/GAUNTLET_20261213_EXPIRED_STOCK_COLD_RESTART_1F534802.md) for the prior verified package.

## 2026-12-13 · selected store changes the package quote

- Exact code/test SHA [4e83e75b2207a23152900012510ff945b586549f](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/4e83e75b2207a23152900012510ff945b586549f) adds a production shopping UI → DataStore → MultiStoreBasketOptimizer E2E. Starting from a Magnit-only profile, the user adds Пятёрочка; the basket assigns its priceable items to Пятёрочка's scoped lower estimate, the chicken quote changes, and pinned meals remain intact. The estimates are synthetic, not current retailer prices or SKU observations.
- Android CI [#49051465290](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49051465290) passed JVM/domain and debug APK build, **130/130 Android UI tests**, and **16/16 M5 emulator force-stop/cold-relaunch checks**. M5 evidence [#16649599495](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49051465290/artifacts/16649599495), ZIP SHA-256 84ad2fe3af312c7ea55e7ab5b549e54b93af5baa002b114efd6a1b1d5d4fdb00; screenshots [#16649858486](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49051465290/artifacts/16649858486).
- M6 [#49051465333](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49051465333) passed emulator installed-update/profile restore with a disposable signer. Artifact [#16649374193](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49051465333/artifacts/16649374193) is unsigned and non-installable; ZIP SHA-256 88007e86d0eeb4d85583bf917b74adab0bba02e7dc68826d9b7f7b4cb52cc546, APK SHA-256 a7b703087a6680c9efc0aed1aa678815b8df89b9d7dcb5281abb704e0fae889c.
- M4 PR gate [#49051465302](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49051465302) passed offline checks; public price reads and basket comparison were skipped by the PR guard. Live coverage is still 28/31 exact full-pack conversions with complete cost UNKNOWN. Full M2, functional MVP and user-installable release remain OPEN.
- The first store UI attempt failed because the test expected a unique store-label node while the same label appears in multiple grocery lines. The assertion now checks all matching nodes and the exact 4e83e75 emulator suite passes.
- Next: run profile E's substantial pantry inventory through production Settings for three products and verify shopping decreases while the pinned week stays unchanged. See the [latest unsupported-store Gauntlet](docs/qa/GAUNTLET_20261213_STORE_SELECTION_CB0E833.md) for the completed store-scope proof.

## 2026-12-13 · store-scoped user price changes the saved week

- Exact code/test SHA [0fb0c50eff9c2028de59e80eced951b473c03001](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/0fb0c50eff9c2028de59e80eced951b473c03001) adds a production shopping UI → DataStore → BudgetWeekRefiner E2E. It enters a fresh Magnit-scoped user estimate, verifies an unlocked meal changes, a pinned breakfast survives, shopping is recomputed, and the known basket subtotal falls. The test's prices are synthetic estimates; they are not observed retailer prices.
- Android CI [#49047269276](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269276) passed JVM/domain and debug APK build, **129/129 Android UI tests**, and **16/16 M5 emulator force-stop/cold-relaunch checks**. M5 evidence [#16648087367](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269276/artifacts/16648087367), ZIP SHA-256 bde7c2e7660328f6484fcff4748ec0bed440d7423d5ae7238c1213f37232321b; UI screenshots [#16648341595](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269276/artifacts/16648341595).
- M6 [#49047269147](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269147) passed emulator installed-update/profile restore with a disposable signer. Artifact [#16647797735](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269147/artifacts/16647797735) is unsigned and non-installable; ZIP SHA-256 fe73feba94c3681a07ae7949342c68eb22723f76d6d4077e7de4b117d4cd8b74. APK SHA-256 a7b703087a6680c9efc0aed1aa678815b8df89b9d7dcb5281abb704e0fae889c.
- M4 PR gate [#49047269163](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49047269163) passed offline checks; public reads were skipped by the PR guard. Live price coverage remains 28/31 exact package conversions, known subtotal 7,786.98 ₽, full total UNKNOWN. Full M2, functional MVP and user-installable release remain OPEN.
- The initial UI test asserted chicken must disappear entirely. Emulator evidence showed the cost-reducing alternative can retain chicken while changing the unlocked selection and lowering the basket subtotal; the corrected test checks the product contract instead. A first M6 attempt hit a system error dialog while creating the baseline profile, before update; rerunning the failed M6 job and the exact 0fb0c50 M6 workflow both passed.
- Next: prove in production UI that switching the selected store changes its scoped quote and unknowns. See [Gauntlet](docs/qa/GAUNTLET_20261213_STORE_PRICE_0FB0C50.md).

## 2026-12-13 · food-portrait edits change the saved visible week

- Exact code/test SHA [d6f03696e64d83af51b60f69e2ae1135934bf5b2](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/d6f03696e64d83af51b60f69e2ae1135934bf5b2) adds a production Settings → DataStore → planner counterfactual. Cuisine, taste and cooking-method selections plus a personal protein target are saved and change the visible week and shopping. Salmon is marked liked and strictly excluded; the safety rule wins. The E2E verifies 7 days / 21 meals and the target-gap warning.
- Android CI [#49041001377](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49041001377) passed JVM/domain and debug APK build, **128/128 Android UI tests**, and **16/16 M5 emulator force-stop/cold-relaunch checks**. Domain code was unchanged from the prior **531/531** local suite at source/test SHA 8f24150.
- M5 evidence [#16645910714](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49041001377/artifacts/16645910714), ZIP SHA-256 5cf342e42cafbe4b4397e87b5d3ff9f5d719d551137b72cb621c297a81b1b418; UI screenshots [#16645566410](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49041001377/artifacts/16645566410).
- M6 [#49041001331](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49041001331) passed emulator installed-update/profile restore with a disposable signer. Artifact [#16645765787](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49041001331/artifacts/16645765787) is unsigned/non-installable, ZIP SHA-256 b09b6291c2468dd977a7cb8c92427066e2e859bceaac898c35ad7f5338f0c6f0. M4 [#49041001338](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49041001338) passed offline checks only; public reads skipped by the PR guard. Live pricing stays 28/31 exact packs with full basket UNKNOWN.
- Full M2, M4, functional MVP and user-installable release remain OPEN. Next: test through the production shopping UI that a fresh store-scoped price changes the automatically refined unlocked menu and basket estimate. See [Gauntlet d6f0369](docs/qa/GAUNTLET_20261212_D6F03696.md).

# Changelog

## 2026-12-13 · restore compact menu actions and clarify per-person macros

- Code/test SHA [`9c1904eea8a2d46a9eb2fc527105aa531e0b84ff`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/9c1904eea8a2d46a9eb2fc527105aa531e0b84ff) replaces a separate nutrition-basis row with a concise household/menu/macro line. This fixes compact-screen clipping; the recipe card remains accessible. Android CI [#49152078967](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078967): **136/136 UI tests**, **31/31 M5 emulator cold-relaunch steps**, static/JVM and debug APK passed. Screenshots [#16693017907](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078967/artifacts/16693017907), SHA-256 `b2bf86349a8324bfec125612eba16183b1fef4eec6d877ceb34c641372084c6d`.
- M4 offline gate [#49152078956](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078956) passed with public reads skipped. M6 [#49152078985](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49152078985) passed emulator update 8→9 and synthetic profile restore; artifact unsigned/non-installable. Full price coverage, whole-dish cooked nutrition, physical-device testing and production signing remain open.
- The M3 evidence exporter field `M2_independently_verified_recipes=0` was ambiguous: that audit did not measure documentary recipe reviews. The follow-up renames it to an explicit whole-dish yield/cooked-nutrition count and marks documentary/raw-macro gates as not evaluated by that audit.

## 2026-12-13 · verify manual pack quote and refresh exact E2E evidence

- Exact test SHA [72eff237b01f2ad38f51a243f0d3e01c2e12cc9d](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/72eff237b01f2ad38f51a243f0d3e01c2e12cc9d) fixes a false-negative assertion for the manually priced chickpea can. The production string already displayed 3 packs × 240 g at about 179.97 ₽; the test now asserts the intended substring. No app behavior changed.
- Android CI [#49098569964](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49098569964) passed static/JVM, debug APK, **135/135 Android UI tests**, and **31/31 M5 emulator OS force-stop/cold-relaunch steps**. M5 artifact [#16670029776](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49098569964/artifacts/16670029776), ZIP SHA-256 `185f29a37230771a662ddf9a483a3a1c4ccaba92cc416f641169c753aebf6114`; real app UI screenshots [#16670139318](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49098569964/artifacts/16670139318), ZIP SHA-256 `a01032f5f7edc998f87a3ae52c2ce64b0a643bb727d356f51281de51baaf0d35`. Emulator only; no physical phone tested.
- Manual M4 [#49100302403](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49100302403) read 35/35 official Magnit pages. Current production-week exact package coverage remains 28/31 with known subtotal 7,847.58 ₽ and full total UNKNOWN. The 8,193.07 ₽ modeled estimate is not confirmed checkout cost. A 356 ₽ partial basket spends 344.93 ₽ on 7 goods and leaves 25 needs uncovered. Official unit prices include 10 eggs for 99.99 ₽ and 900 mL sunflower oil for 109.99 ₽, but required package counts from recipe amounts remain UNKNOWN.
- M2 yield coverage: 28 source-backed component factors across 21/150 recipes; **0/150** complete factor sets. Whole-dish yield/cooked nutrition remain UNKNOWN. M6 [#49098569971](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49098569971) passed update/profile restore from versionCode 8 to 9 with a disposable signer; artifact is unsigned and non-installable. Physical-device QA, production signing, full-week affordability, adequacy and exact-SKU allergen traces remain OPEN.
- Full current checkpoint: [MILESTONES.md](MILESTONES.md), [functional audit](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261213.md), [M2 yield coverage review](docs/qa/M2_FINISHED_YIELD_FACTOR_COVERAGE_REVIEW_20261213_72EFF237.md). Next: collect current exact-SKU label and precautionary-trace evidence for selected products; keep UNKNOWN when it cannot be verified.

## 2026-12-13 · verify first-week shopping after OS force-stop

- Exact code/test SHA [4b921f4aafe96123da4bfdd41c5f94e343e093f8](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/4b921f4aafe96123da4bfdd41c5f94e343e093f8) stabilizes the M5 shopping scan. The prior scanner used a fast screen fling and could miss visible rows even though DataStore restored the full week. The revised scanner slowly walks the real list viewport, stops when all expected labels appear, and reports missing labels.
- TDD checks: focused host tests 21/21; full Python suite 247/247; M0 audit and git diff --check PASS.
- Android CI [#49086645854](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49086645854) passed static/JVM, debug APK, **134/134 Android UI tests**, and **31/31 M5 emulator cold-relaunch steps**. The newly generated first week survives adb force-stop and a new PID; all 7 days, 21 meals, and 32 shopping labels return. Evidence [#16665291903](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49086645854/artifacts/16665291903), ZIP SHA-256 c6c8acc1f49169db5572b6831f43a9ba4e1cefae394cadf47111cf2e2781d005; screenshots [#16664604386](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49086645854/artifacts/16664604386).
- M4 manual run [#49087347264](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49087347264) read 35/35 official product pages; 28/31 weekly pack conversions are exact, while banana/egg/oil and complete total remain UNKNOWN. M6 update smoke [#49086645860](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49086645860) passed versionCode 8→9 with a disposable signer; the artifact is unsigned/non-installable. Physical-device checks and production signature remain open.
- Full evidence and remaining gates: [Gauntlet](docs/qa/GAUNTLET_20261213_INITIAL_WEEK_COLD_RESTART_4B921F4A.md), [functional audit](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261213.md), and [MILESTONES.md](MILESTONES.md). Next: inspect existing source evidence for applicable estimated finished-yield factors; keep unsupported values UNKNOWN.


## 2026-12-13 · save the first generated week and exercise profile A in production UI

- Exact code/test SHA [491e31a4a3ce36d8917826e65b89ced7f3f9d898](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/491e31a4a3ce36d8917826e65b89ced7f3f9d898) fixes a real persistence gap: a successful first generated week was held only in Compose state until the user edited it. Production `FoodPlanApp` now saves that initial plan to DataStore; isolated previews keep the feature opt-in. The onboarding UI E2E verifies the saved 21 recipe IDs exactly match deterministic planner output.
- The same full journey exercises profile A through real onboarding/taste survey: 100 ₽, stove/pan/pot, salmon dislike. Equipment compatibility is checked, and a control plan without the soft dislike changes ranking when safe alternatives exist. Shopping UI says full basket cost is unknown for lack of current prices; no claim is made that this budget buys a nutritionally complete week.
- Android CI [#49078301306](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301306) passed static/JVM, debug APK, **133/133 Android UI tests**, and **17/17 M5 emulator cold-relaunch steps**. M5 evidence [#16661163965](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301306/artifacts/16661163965), ZIP SHA-256 `45359960e0dae6d61204a094d2c417cff61f6d9116118cad9705427cdcbec0de`; screenshots [#16661124091](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301306/artifacts/16661124091), ZIP SHA-256 `8bfebabcb9adac585b581efbe65de7da7fa4a2d53ef157ea4156257064d56f79`.
- The red run [#49076683368](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49076683368) had one E2E timeout because the first plan was not persisted; 132 other Android UI tests passed. The exact-SHA green rerun verifies the fix. M6 [#49078301297](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301297) passed emulator installed update/profile restore using a disposable signer; its artifact [#16661561791](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301297/artifacts/16661561791), ZIP SHA-256 `3199d5ab3e68dfc2df7f6e49bc73bdaa2c707f38d895075081c2a12d000ca315`, is unsigned and non-installable. M4 PR gate [#49078301338](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49078301338) passed offline checks; no new live price reads were made.
- Functional MVP remains OPEN. Next: extend M5 OS force-stop coverage to a newly generated/auto-saved first week and verify menu plus shopping after cold relaunch. See [Gauntlet](docs/qa/GAUNTLET_20261213_PROFILE_A_INITIAL_WEEK_491E31A4.md).

## 2026-12-13 · expired pantry stock and shopping integration

- Exact app/test SHA [518291200d5c19c9380598b3f5b67da9b204bb2b](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/518291200d5c19c9380598b3f5b67da9b204bb2b) adds a production UI counterfactual for expiry: yesterday-dated rice stays visible in Settings, is excluded from usable pantry and still needed on the shopping list; updating the date in Settings makes it usable, removes the covered purchase, and preserves the chosen seven-day week.
- The Android UI suite passed **133/133** and M5 cold-relaunch passed **16/16** on an emulator: [CI #49067045317](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49067045317). Screenshot artifact [#16657266426](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49067045317/artifacts/16657266426), SHA-256 `5e8d9061539294680cc14c341f1c42c890a803ad859bf1dad394f651f4d92623`.
- The first run failed only because a Compose text assertion used whole-string matching; the actual expired label was correct. The assertion was made an explicit substring check, and the exact-SHA rerun passed.
- M6 [#49067045334](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49067045334) passed emulator update/profile restore 8→9 with an ephemeral signer. APK remains unsigned/non-installable. Full M2, full price coverage, physical Android and production signing remain open.
- Next: explain excluded expired stock beside shopping needs and continue end-to-end counterfactual coverage.

## 2026-12-13 · pantry profile E and verified live price snapshot

- Exact app/test SHA `2f3a3e7be85cb8f195f15125bccf84cad23013d5`: production Settings UI adds three pantry items; DataStore persists them, the selected week is unchanged, and covered needs leave shopping. Exact Android CI [#49058564901](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058564901) passed 131/131 Android UI tests and 16/16 emulator OS force-stop/cold-relaunch checks.
- Manual M4 live read [#49058724328](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49058724328) observed 35/35 official Magnit pages; exact full-pack coverage is 28/31 with known subtotal 7,847.58 ₽. Banana, egg, oil, and the full total remain UNKNOWN. A 356 ₽ partial budget covers 7 products for 344.93 ₽ and leaves 25 needs uncovered.
- M6 emulator update/profile restore passed with disposable signing; its APK is unsigned and non-installable. Production signing and physical-device update remain unverified. Whole-dish nutrition, exact-SKU allergen data and an affordable complete week remain open.
- Next: test the complete 900 g rice package purchase through production UI, including the package surplus saved to pantry. Details: [profile E Gauntlet](docs/qa/GAUNTLET_20261213_PROFILE_E_PANTRY_2F3A3E7.md), [M4 price check](docs/qa/M4_PUBLIC_WEEK_PRICE_CHECK_20261213_2F3A3E7.md), [functional audit](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261213.md).


## 2026-12-13 · unsupported store keeps previous user price unknown

- Exact code/test SHA [cb0e8333b60fd63463942a28ce143a9220dbf14e](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/cb0e8333b60fd63463942a28ce143a9220dbf14e) adds a production shopping UI → DataStore → MultiStoreBasketOptimizer E2E. The user removes Магнит and selects unsupported-price chain Лента. The old estimate stays scoped to Магнит, Lenta chicken price and total remain UNKNOWN, and the pinned week stays unchanged. The test also adds a stable per-ingredient tag to the existing visible unknown-price line; no quote behavior or copy changes. The estimate is synthetic, not a retailer observation.
- Android CI [#49055146532](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532) passed JVM/domain and debug APK, **131/131 Android UI tests**, and **16/16 M5 emulator OS force-stop/cold-relaunch steps**. M5 evidence [#16651457374](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532/artifacts/16651457374), ZIP SHA-256 `e25511127cb592f06be8fc464aae7e977337d7bbf3f7e91520cf399f11a62c76`; screenshots [#16651267755](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146532/artifacts/16651267755), ZIP SHA-256 `45bc227d278aceec960003f69e20532b5411140bd8d5e225f2912daa11a45c84`.
- The test first failed to compile on `4aa04a65` because of one missing UI test import; after fixing that, `2b6cfff4` reproduced the missing semantic tag at runtime while 130 existing tests passed. The production tag fix passed the exact suite. See [the unsupported-store Gauntlet](docs/qa/GAUNTLET_20261213_STORE_SELECTION_CB0E833.md).
- M4 [#49055146525](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146525) passed offline tests; public page reads and basket comparisons were skipped by PR guard. M6 [#49055146572](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146572) passed installed emulator update/profile restore using disposable signing; artifact [#16651685692](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49055146572/artifacts/16651685692) is unsigned/non-installable. Functional MVP remains OPEN.
- Next: exercise profile E's three-product home inventory through production Settings UI and prove shopping decreases without changing the saved week.

## 2026-12-12 · real week planner responds to food-portrait signals

- Code/test SHA [`8f24150d68fd28cbb42eca4adfa66b14fce01eae`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/8f24150d68fd28cbb42eca4adfa66b14fce01eae) adds two tests against the production seven-day planner. Flexible Italian/spicy/baked preferences change recipe representation; a personal low-protein target changes recipe selection, weekly nutrition estimates and shopping. Both preserve 7 days / 21 meals and surface macro-target gaps. This confirms planner-level sensitivity only; full nutrition adequacy is still unverified.
- Android CI [#49038358766](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49038358766) passed JVM/domain build and debug APK, **127/127 Android UI tests**, and **16/16 M5 force-stop/cold-relaunch checks**. Full domain suite: **531/531 PASS** in the isolated local Gradle harness. Settings UI → DataStore → changed visible week remains the next production E2E.
- M6 [#49038358793](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49038358793) passed emulator installed-update/profile restore with a disposable signer. Artifact [#16644531818](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49038358793/artifacts/16644531818) is unsigned/non-installable (ZIP SHA-256 `8ca9fa61bbdcf48cf0cbd09d85999cb660a5b715f5a3154c21197f6ef0590113`). M4 [#49038358776](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49038358776) passed offline gates and skipped new live reads under the PR guard. Previous live price evidence remains 28/31 exact pack conversions; full cost UNKNOWN.
- Full M2, M4, functional MVP and user-installable release remain OPEN. See [Gauntlet 8f24150](docs/qa/GAUNTLET_20261212_8F24150.md).

## 2026-12-12 · kitchen edit survives OS force-stop and cold launch

- Exact code/test SHA [`900a476cae9e30354bad7699263e85342f5452ab`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/900a476cae9e30354bad7699263e85342f5452ab) extends M5 from Compose remount to real emulator process death: production Settings removes the oven; host ADB force-stops FoodPlan; `MainActivity` is cold-launched; assertions confirm the oven-dependent meal stays absent, compatible pin returns, and shopping equals the saved week.
- Android CI [#49034129181](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49034129181) passed **127/127 Android UI tests** and **16/16 M5 emulator checks**. Screenshot artifact [#16642552579](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49034129181/artifacts/16642552579); M5 evidence artifact [#16643365364](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49034129181/artifacts/16643365364), ZIP SHA-256 `a98ec369ab9755d4280a50b255fc6ba6c9fa0611fc680e6f18260a7011833db5`.
- M6 [#49034129170](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49034129170) passed emulator update/profile restore using disposable signing. Its release artifact [#16641844445](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49034129170/artifacts/16641844445) is unsigned/non-installable. M4 offline gate [#49034129197](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49034129197) passed; public reads were skipped by the PR guard. Physical-phone behavior and production signing are not verified.
- Functional MVP/release remain OPEN. Next: verify end-to-end influence of flexible food-portrait parameters and personal macro targets on the real week planner. See [Gauntlet 900a476](docs/qa/GAUNTLET_20261212_900A476.md).

## 2026-12-12 · restore kitchen-replanned week from DataStore

- Test SHA [`effc7308c99af56d0faa6f5cba105101369848da`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/effc7308c99af56d0faa6f5cba105101369848da) remounts the complete production Compose app after the user removes the oven. The app reloads the same DataStore, keeps the compatible pinned meal, does not restore the incompatible oven meal, and preserves the recomputed shopping aggregation.
- Exact Android CI [#49031031977](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49031031977): 529/529 domain tests, 1/1 app unit test, debug APK, 126/126 Android UI tests, and 10/10 emulator OS force-stop/cold-relaunch checks passed. The separate M5 force-stop scenario still uses the general seed fixture, so the kitchen-edit journey is not yet covered by OS process death.
- Exact M6 [#49031031992](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49031031992) passed emulator update/profile restore with a disposable signer. Artifact [#16641521501](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49031031992/artifacts/16641521501) is an unsigned, non-installable APK. M4 offline checks [#49031031963](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49031031963) passed; public reads were skipped by the PR guard. Previous separate live evidence remains [#49007254912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49007254912), 28/31 exact package conversions, full total UNKNOWN.
- Functional MVP/release remain OPEN. Full status and next test: [Gauntlet effc7308](docs/qa/GAUNTLET_20261212_EFFC7308.md).

## 2026-12-12 · save the repaired week after a kitchen profile edit

- Code/test SHA [`fb6c0555b930965f1cbc34f081f1c0e9ee76f670`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/fb6c0555b930965f1cbc34f081f1c0e9ee76f670) fixes a production state bug: after an equipment edit, the visible week was safe but DataStore kept the old saved selection. The initial planner effect now saves the restored week under the current profile fingerprint; the save callback rejects a stale profile fingerprint and stale callbacks cannot overwrite a newer save.
- TDD E2E confirms an oven-dependent pinned meal is removed, an eligible pinned meal remains, and shopping is recalculated through the production Android UI. Exact Android CI [#49028734737](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49028734737): 529/529 domain, 1/1 app unit, debug APK, **126/126 Android UI**, and **10/10** emulator OS force-stop/cold-relaunch checks passed.
- M6 [#49028734741](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49028734741) passed versionCode 8→9 update/profile restore on an emulator with a disposable signer. Artifact [#16640226644](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49028734741/artifacts/16640226644) is unsigned and non-installable, SHA-256 `a7b703087a6680c9efc0aed1aa678815b8df89b9d7dcb5281abb704e0fae889c`.
- M4 [#49028734768](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49028734768) passed offline checks; fresh public reads were skipped by the PR guard. Previous live snapshot: [#49007254912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49007254912), 28/31 full-pack conversions; banana, egg, oil and full total remain UNKNOWN.
- MVP/release remain OPEN. Full evidence: [Gauntlet fb6c0555](docs/qa/GAUNTLET_20261212_FB6C0555.md).

## 2026-12-12 · recipe-specific refrigerator limit and exact-SHA MVP Gauntlet

- Code/test SHA [`358815f83a46941741410f4d22bca56386eb73ac`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/358815f83a46941741410f4d22bca56386eb73ac) now validates the 1–4 day per-recipe refrigerator limit and shows the configured duration in the user guidance with correct Russian grammar. A regression test failed before the fix because the configured duration was not displayed. All current catalog entries still use the general four-day value; no recipe-specific shorter durations are authored yet.
- Exact Android CI [#49020192266](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49020192266): 529/529 domain, 1/1 app unit, debug APK, 125/125 Android UI, and 10/10 emulator OS cold-relaunch checks passed.
- M6 emulator update/profile restore [#49020192271](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49020192271) passed versionCode 8→9 with disposable signing. Its release APK artifact is unsigned and non-installable. M4 offline PR checks [#49020192244](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49020192244) passed; live public reads were skipped by the PR guard.
- Last separate live price snapshot [#49007254912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49007254912): 35/35 official pages, exact purchase-unit coverage 28/31, known subtotal 7,786.98 ₽. Banana, egg, oil and full total remain UNKNOWN.
- Functional MVP and distributable release remain OPEN. Details: [Gauntlet](docs/qa/GAUNTLET_20261212_358815F.md), [functional audit](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261212.md).

## 2026-12-12 · safe hot-serving advice

- Code/test SHA [`14181ecabc62534c3c2409ad8286cdbb52d1f5ff`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/14181ecabc62534c3c2409ad8286cdbb52d1f5ff) changes general leftovers guidance so only hot-served dishes are reheated to 74 °C. Added a regression test; the old instruction failed the new test before the fix.
- Exact Android CI [#49017730940](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49017730940): 528/528 domain, 1/1 app unit, debug APK, 125/125 Android UI, and 10/10 emulator OS cold-relaunch checks passed.
- M6 emulator update/profile restore [#49017730957](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49017730957) passed versionCode 8→9 with disposable signing. Its release APK artifact is unsigned and non-installable. M4 offline PR checks [#49017730963](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49017730963) passed; live public reads were skipped by the PR guard.
- Last separate live price snapshot [#49007254912](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49007254912): 35/35 official pages, exact purchase-unit coverage 28/31, known subtotal 7,786.98 ₽. Banana, egg, oil and full total remain UNKNOWN.
- Functional MVP and distributable release remain OPEN. Details: [Gauntlet](docs/qa/GAUNTLET_20261212_14181ECA.md), [functional audit](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261212.md).

## 2026-12-09 · planner timeout stack capture moved to Android Logcat

- Exact code/test SHA [479ad8c4bd304b2a1c993da9cae7c2d8e698faa4](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/479ad8c4bd304b2a1c993da9cae7c2d8e698faa4), Android CI [#48332817715](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48332817715): static/JVM/debug APK PASS; Android UI 119/121; the same 30s and 90s initial-plan waits failed.
- The System.err worker snapshot added for this run was not present in the Actions log; it did not provide thread state evidence. M5 cold restart passed 10/10, and M6 installed update/profile restore passed with disposable signing.
- Timeout capture now writes the dispatcher snapshot through the FoodPlanPlanTrace Android Logcat tag consumed by CI. This follow-up diagnostic awaits exact-SHA verification; no planner behavior changed.
- M4 public reads were skipped by PR guard. The QA artifact remains unsigned and non-installable. Full MVP is still OPEN.
- Details: [Gauntlet 479ad8c4](docs/qa/GAUNTLET_20261209_479AD8C4.md).

## 2026-12-09 · UI planner dispatch trace localized; thread snapshot queued

- Exact code/workflow SHA [`1b95a28e327fec9f90cac2b38becd52f7f4870de`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/1b95a28e327fec9f90cac2b38becd52f7f4870de), Android CI [#48327409698](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48327409698): static/JVM/debug APK PASS; Android UI 119/121. The same 30s and 90s initial-plan waits failed.
- Lifecycle trace shows each failing Compose effect started, but did not enter the body of `withContext(Dispatchers.Default)` before timeout; successful construct/restore calls take about 45–301ms. This localizes the hang before menu calculation, but does not yet prove why dispatcher work is delayed.
- M5 emulator OS force-stop/cold relaunch passed 10/10. M4 live-page reads were skipped by PR guard. M6 installed update/profile restore passed with disposable CI signing; its artifact remains unsigned and non-installable.
- Added timeout-only worker-state/stack capture in the Android test helper. The follow-up diagnostic is pending exact-SHA CI. No timeout was increased and no planner behavior changed.
- Details: [Gauntlet 1b95a28](docs/qa/GAUNTLET_20261209_1B95A28.md).

## 2026-12-09 · emulator planner trace is running

- Diagnostic commit [697f79d3d1d276887bb9b980a8a0293820abaf54](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/697f79d3d1d276887bb9b980a8a0293820abaf54) adds internal lifecycle log markers around the initial plan effect, construction, saved-week restore and state commit. The emulator workflow prints those markers after instrumentation.
- The two previously repeated Android UI waits remain unchanged at 30s and 90s. Tests also capture the exact stuck screen. Android CI is pending; this patch only gathers root-cause evidence and does not change planning behavior.


## 2026-12-09 · repeated initial-week UI timeout and diagnostic instrumentation

- Exact test SHA [4dd9114a7ace64d18ed66efcacbc0aebb4751a4c](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/4dd9114a7ace64d18ed66efcacbc0aebb4751a4c) passes the new invalid-budget contract check, static gates, JVM tests and debug APK build.
- Android emulator UI reproduced the same two initial-plan timeouts (119/121). No timeout was extended. The `home-plan-computing` state alone does not identify whether the effect never starts, computation stalls, or state commit is missed.
- Added internal planner lifecycle trace lines and captured the stuck screen through the existing UI artifact step, so the next exact emulator run can isolate the failing stage. This diagnostic does not change planning behavior.
- M5 force-stop/cold relaunch passed 10/10 on emulator. M4 live reads were skipped by the PR guard. M6 update/profile restore passed with a disposable signer; the artifact remains unsigned and non-installable.
- Detailed evidence: [Gauntlet 4dd9114](docs/qa/GAUNTLET_20261209_4DD9114.md). MVP and release remain open.


## 2026-12-09 · strict profile checks on saved-week changes

- App/test SHA [493dca112d87a3b3192e4825761fb5261351bbfc](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/493dca112d87a3b3192e4825761fb5261351bbfc) adds a shared week eligibility check before meal replacement or batch edits. It rechecks retained meals against strict exclusions, diet, equipment, cooking time and skill while preserving each meal's effort override.
- Two regression tests were added first and failed on the old behavior; the common guard fixed both paths. Android CI [#48307368355](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48307368355): 515/515 JVM tests and debug APK passed; M2 documentary/raw recalculation gates are 150/150 and cooked-component audit is 9 records.
- Current UI suite **failed 2/121**: first-budget flow waited 30 seconds; the offline primary flow waited 90 seconds and still showed `home-plan-computing`. M5 OS force-stop/cold relaunch independently passed **10/10 on emulator**. The slow suite was not concealed by a larger timeout; cause remains under investigation.
- M4 gate [#48307368384](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48307368384) passed offline checks but skipped public SKU reads by PR guard. Latest usable live quote evidence remains the earlier 35/35-page sample with 28/31 exact pack lines; complete total is UNKNOWN.
- M6 [#48307368359](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48307368359) passed emulator update/profile restore with a disposable signer. The QA artifact is unsigned/non-installable; production signing is not verified.
- Detailed result and open blockers: [Gauntlet 493dca1](docs/qa/GAUNTLET_20261209_493DCA1.md) and [MILESTONES.md](MILESTONES.md).

## 2026-12-09 · C1 purchase model, exact replacement E2E, fresh M4 prices

- Source/test SHA [cf2792dd](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/cf2792ddc67702dc4126740405e2f3fb9afc0ee9) contains stronger production UI E2E assertions: selected day, source meal, feedback reason, visible replacement title, and exact persisted replacement ID. Android CI [#48259217615](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48259217615): 513/513 JVM, 121/121 Android UI, M5 emulator force-stop/cold relaunch 10/10. The earlier run had one timeout; this run passed with the stricter target checks.
- The code at [376c1adb](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/376c1adb064d33966dc538f27f54c130f05a2fe8) restricts the C1 egg estimate to exact C1, ten-piece titles and adds source-scoped conversion notes. Model estimates remain advisory and do not alter exact purchase quotes.
- Manual M4 live workflow [#48261934587](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48261934587) observed public prices on 35/35 product pages. Actual week coverage is 28/31, known subtotal 7,745.56 ₽; banana, egg and oil remain unit-conversion UNKNOWN. Full total and budget fit remain unknown. Evidence: [artifact #16263980562](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48261934587/artifacts/16263980562).
- The 356 ₽ M3 partial budget audit selected 7 products at 337.51 ₽ and left 25 needs uncovered; it explicitly does not claim a complete diet or adequacy.
- M6 [#48259217756](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48259217756) passed ephemeral emulator update/profile restore; unsigned non-installable QA artifact [#16261653916](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48259217756/artifacts/16261653916). Physical phone, production signature and public release remain open.
- Exact scope and sources: [M4 public week replay report](docs/qa/M4_PUBLIC_WEEK_QUOTE_REPLAY_20261209_CF2792D.md).

## 2026-12-09 · M4 price identity, retailer title and whole-week replay

- Exact app/test SHA [a696c15](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a696c156771a93fa51db81406034e9fa41833f12) adds price-only retailer matching for frozen broccoli, 5% cottage cheese, chicken fillet and buckwheat groats while keeping strict nutrition/allergen identity separate. Regression tests reject mixed broccoli, chicken thigh/marinade, cottage cheese variants, buckwheat flour and flakes.
- Shopping UI now shows the observed retailer product title beside its quote, only when the product belongs to the price source store. The UI test exercises the injected automatic reader and ensures a selected different store does not inherit a Magnit title or pack price.
- M4 Kotlin replay of live capture [#48237550091](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48237550091) verifies the actual planner week: 7 days / 21 meals / 31 needs, 28 package-quoted lines, known subtotal 7,745.56 ₽, missing banana/egg/oil unit conversions, full total UNKNOWN. Modeled 8,080.25 ₽ remains advisory only.
- Android CI [#48250586278](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586278) — **SUCCESS**: 512/512 JVM, debug APK, 121/121 Android UI tests and M5 force-stop/cold relaunch 10/10 on emulator. Screenshots [#16259492064](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586278/artifacts/16259492064); M5 evidence [#16258603901](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586278/artifacts/16258603901).
- Current M4 PR gate [#48250586199](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586199) passed offline controls and skipped new public reads by PR guard. M6 package run [#48250586143](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586143) produced unsigned QA artifact [#16258437675](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48250586143/artifacts/16258437675), not a distributable APK.
- M2 remains OPEN: documentary methods 150/150, raw K/P/F/C 150/150, cooked-component audit 9 records; whole-dish evidence and exact-SKU allergen labels remain incomplete. Physical Android and production signing have not been verified.
- Full evidence and next work: [MILESTONES.md](MILESTONES.md) and [M4 quote replay report](docs/qa/M4_PUBLIC_WEEK_QUOTE_REPLAY_20261209_A696C156.md).


## 2026-12-09 · актуальность цен и сохранение batch cooking

- Кодовый commit [5e46010](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/5e460106f9b8acbe8aa104de0eaaa3cb2954f59a) передаёт время наблюдения цены от retailer offer через single-store/multi-store quote до списка покупок. UI показывает относительную свежесть точной магазинной цены и упаковки; пользовательские оценки не получают фиктивную дату, а неизвестное/будущее время не объявляется свежим.
- Тестовые коммиты [a13da5b](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a13da5b60cd3c65b1dbd03835ead7013d5690df2) и [4a68709](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/4a687091a23098db5424b2aee1d62437479f93c9) исправили проверку подписи UI текста и запуск наблюдателя DataStore до сохранения блюда, готовящегося на несколько дней.
- Android CI [#48234385926](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48234385926) — **SUCCESS**: static/JVM/debug APK PASS, **121/121 Android production UI tests**, M5 OS force-stop/cold relaunch **10/10** на Android эмуляторе. Фактические UI скриншоты: artifact [#16252139894](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48234385926/artifacts/16252139894); M5 evidence: [#16251389616](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48234385926/artifacts/16251389616). Это не подтверждение физического телефона.
- M6 workflow [#48234385872](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48234385872) прошёл update/profile restore versionCode **8→9** на эмуляторе с disposable CI signer. Собранный unsigned release artifact не является устанавливаемым дистрибутивом; production signing не проверялась.
- M4 gate [#48234385887](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48234385887) успешно проверил offline parser, упаковочную агрегацию и отрицательные сценарии. Публичные live reads были пропущены PR guard, поэтому это не новое подтверждение цен. Последняя full-week live оценка остаётся 28/31 конверсий и 7,745.56 ₽ известной части; полный итог UNKNOWN.
- M2 subgates остаются documentary method **150/150**, raw K/P/F/C **150/150**, cooked-component recalculation **9 records**; overall M2 остаётся OPEN.
- Полный статус и следующий пакет: [MILESTONES.md](MILESTONES.md); точный отчёт: [Gauntlet 4a68709](docs/qa/GAUNTLET_20261209_4A68709.md).

## 2026-12-09 · M5 — обратная связь переживает force-stop

- Коммиты [20f02ef](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/20f02ef3ee0af5916460bf9b2bf35fcd457a990e) и [3c6f343](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/3c6f343760d227571d0ae028b06835fdd179453b) усилили Android cold-restart E2E: реальные TIME feedback events двух разных блюд записываются через production DataStore; после process kill и нового PID сценарий открывает именно тот день недели, где production planner показывает объяснение адаптации, и проверяет текст в UI.
- Android CI [#48223953954](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953954) — SUCCESS: static audit, JVM, debug APK, 121/121 Android production-UI tests PASS и M5 force-stop/cold relaunch 10/10 PASS на эмуляторе.
- Фактические экраны — artifact [#16247986495](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953954/artifacts/16247986495) (19 PNG); M5 evidence — [#16247996545](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953954/artifacts/16247996545); debug APK для QA — [#16245939343](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953954/artifacts/16245939343). Ни один артефакт не заменяет проверку на физическом телефоне.
- M2 subgates: documentary method 150/150, raw K/P/F/C 150/150 по 36 ingredient IDs, cooked-component recalculation 9 records; overall M2 остаётся OPEN.
- M4 PR gate [#48223953877](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953877) прошёл parser/aggregation checks, но пропустил публичное чтение страниц магазинов согласно PR guard. Последний live Magnit evidence остаётся run [#48199795205](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48199795205): 28/31 точных pack conversions, 7,745.56 ₽ известной части; полный недельный итог UNKNOWN.
- M6 [#48223953833](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48223953833) прошёл installed update/profile restore versionCode 8→9 на Android emulator с disposable CI signer. Production signing не подтверждена. Физическое Android-устройство не тестировалось.
- Полный статус и следующие задачи: [MILESTONES.md](MILESTONES.md); точный отчёт: [Gauntlet 3c6f343](docs/qa/GAUNTLET_20261209_3C6F343.md).

## 2026-12-09 · подтверждённое сохранение покупки и production E2E

- Кодовый commit [`93834286e14e51aa4a1c77661a9d24fe4fb10e0e`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/93834286e14e51aa4a1c77661a9d24fe4fb10e0e) устраняет гонку подтверждения покупки: UI ждёт до 5 секунд, пока DataStore вернёт точную новую партию продукта и количество, и показывает успех только после подтверждения. E2E подписывается на snapshot до нажатия и сохраняет промежуточные состояния для диагностики.
- Точный Android CI [#48210285707](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48210285707) — **SUCCESS**: static audit, JVM tests, debug APK, **120/120 Android production UI tests**, confirmed purchase flow and M5 cold restart **9/9 на эмуляторе**. Реальные скриншоты — artifact [#16242610400](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48210285707/artifacts/16242610400); M5 — [#16240892885](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48210285707/artifacts/16240892885); debug QA APK — [#16241250275](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48210285707/artifacts/16241250275).
- Предыдущий run [#48205565251](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48205565251) имел один сбой покупки с пустым последним наблюдённым запасом; повторная попытка того run прошла, но сама по себе не исключала гонку. Нынешний exact run подтвердил исправленный callback и UI сценарий.
- M2 subgates в текущем CI: documentary method **150/150 PASS**, raw macro recalculation **150/150, 36 ingredient IDs**, cooked-component recalculation **9 записей PASS**. Overall M2 остаётся OPEN. M3 export подтвердил **7/21/31**; цены и безопасность cooked-yield остаются UNKNOWN.
- M4 PR gate [#48210285706](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48210285706) успешно проверил offline parser/aggregation controls; по guard PR он не читал публичные страницы магазинов. Последний live Magnit probe остаётся #48199795205: 35/35 страниц, 28/31 упаковочных конверсий, известная часть 7,745.56 ₽; полный итог UNKNOWN.
- M6 [#48210285679](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48210285679) прошёл installed update/profile restore 8→9 на Android emulator с disposable CI signer. Production signing остаётся BLOCKED. Физическое устройство не тестировалось.
- Статусы и следующий пакет: [MILESTONES.md](MILESTONES.md); точные ограничения и артефакты: [Gauntlet 9383428](docs/qa/GAUNTLET_20261209_9383428.md).

## 2026-12-09 · низкий бюджет, полный UI прогон и актуальные блокеры MVP

- На source/test SHA `292f723c9bab626f7245c8495b26ba90531cc855` точный Android CI
  [#48201888840](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48201888840) прошёл static/JVM/debug APK и **120/120
  Android UI tests**; M5 force-stop/cold relaunch прошёл **9/9 на эмуляторе**.
- Production UI counterfactual уменьшает пользовательский бюджет с 63,218 ₽ до
  100 ₽, показывает дефицит известной части корзины и сохраняет закреплённые блюда.
  Цены этого теста — пользовательские оценки, не магазинные.
- Live публичный M4 run [#48199795205](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48199795205) прочитал 35/35
  официальных страниц «Магнита». Точная упаковочная стоимость установлена для
  28/31 потребности: известная часть 7,745.56 ₽; конверсии банана, яйца и масла,
  полная недельная сумма и checkout price остаются UNKNOWN.
- M6 [#48201888889](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48201888889) подтвердил update/profile restore 8→9
  на эмуляторе с одноразовым CI signer. Production signing и физический телефон
  не подтверждены; unsigned release artifact запрещён к распространению.
- Полный статус и следующая задача: [MILESTONES.md](MILESTONES.md); точные
  доказательства и ограничения: [Gauntlet 292f723](docs/qa/GAUNTLET_20261209_292F723.md).

## 2026-12-08 · подтверждение покупки и проверка сохранённого запаса

- Exact Android CI на `c265db5` собрал JVM/APK и прошёл 116/117 UI-тестов;
  force-stop/cold relaunch — 9/9 на эмуляторе. E2E подтверждения покупки
  истёк по ожиданию: профиль и неделя сохранены, запас пустой.
- Кандидат теперь читает точный lot из DataStore перед закрытием диалога и
  показывает пользователю успех только после этого read-back. Добавлены видимое
  подтверждение и состояние диалога в QA-диагностику. Exact Android CI pending.
- [MILESTONES.md](MILESTONES.md) остаётся источником статусов; подробности
  исходного сбоя — [Gauntlet c265db5](docs/qa/GAUNTLET_20261208_C265DB5.md).

## 2026-12-08 · подтверждение сохранения бюджета и магазина

- Повторный Android CI на exact pushed SHA `8fed8ea`: static/JVM/APK PASS,
  эмуляторный UI **115/116**, M5 cold relaunch **9/9**. Оставшийся UI сбой
  показал, что после смены магазина экран обновился при старом DataStore snapshot.
- Сохранение настроек покупок теперь возвращает явный результат DataStore.
  Экран закрывается только после успеха; при сбое редактор остаётся открыт и
  показывает сообщение. Добавлены Compose тест отказа и E2E проверка сообщения
  об успешной записи. Exact Android CI этого fix ожидается.
- Полный актуальный статус: [MILESTONES.md](MILESTONES.md) и
  [функциональный аудит](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261207.md).

## 2026-12-08 · willingness-to-try-new scoring and strict-diet E2E follow-up

- The exact app commit `a0f919f` persists a three-way willingness-to-try-new preference in ProfileStore JSON v3; older v1/v2 profiles migrate to `BALANCED`. The visual survey's `NEVER_TRIED` tags now provide a bounded first-week novelty score; confirmed cooking history remains a soft signal after strict gates.
- Exact Android CI [#48062840119](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48062840119): static/JVM/APK/evidence PASS, UI **107/108**, M5 force-stop/cold relaunch **8/8**. The single failure asserted that regenerating a day must change the shopping rows; that implication is false when recipes share the same ingredient quantities. The test now compares the persisted week with a fresh `ShoppingAggregation.fromDays` calculation.
- M6 installed update and profile restore [#48062840139](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48062840139) **PASS on emulator** with disposable CI signing. This does not create a production-signed APK.
- M4 [#48062840037](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48062840037) exported 7 days / 21 meals / 31 shopping ingredients; prices and cooked-yield safety remain UNKNOWN.
- Added a second production Compose/DataStore E2E for vegan diet + strict excluded ingredient, including the resulting shopping list. Exact CI for the follow-up change is pending; see [Gauntlet a0f919f](docs/qa/GAUNTLET_20261208_A0F919F.md).
- MVP remains open for selected-store prices, whole-dish nutrition/yield, exact-SKU allergen evidence, cookware capacity, remaining A–E profiles, physical phone and production signing.

## 2026-12-08 · M6 update driver tracks the focused field after keyboard scroll

- Exact M6 run [#48052341796](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48052341796) exposed the UI automation check comparing a height field's focus against its old screen coordinate after Android moved the form to show the keyboard. The profile entry had not reached the in-place update step.
- The driver now resolves a focused input by the bounds of its visible label, and retains coordinate fallback only when the label is absent. Regression tests cover an IME-shifted field and ensure the neighboring input is not mistaken for it.
- M6 driver tests: **14/14**; Python suite: **234/234**; M0 static audit, no-runtime-AI audit and `git diff --check`: PASS. The exact update rerun is pending. App-unchanged Android CI [#48052341766](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48052341766) passed static/JVM/APK, had **105/106 UI tests**, and M5 8/8; the E2E timed out waiting for persisted COOKED feedback after the confirmation tap. The same test previously timed out waiting for pin persistence on #48050026502. The next E2E now checks the visible callback result and reports saved feedback, prepared keys and pinned slots on failure.

## 2026-12-08 · baseline onboarding field visibility for M6

- Exact M6 run [#48050026580](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48050026580) logged the selected nodes and showed the height field extending below its ScrollView. The script tapped its clipped lower edge and never focused the field.
- The driver now scrolls clipped editable controls into view, rereads the actual accessibility tree and only then taps/types. Added unit coverage for scroll distance and fresh-node reselection.
- Focused M6 driver tests: **13/13**; full Python suite: **233/233**; `git diff --check`: PASS. Exact emulator update/profile restore is pending.

## 2026-12-08 · production flow, pantry and allergy E2E verified

- Exact app SHA `f9c2f19` passed Android CI [#48046423489](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48046423489): JVM/debug APK/evidence exports, **106/106 UI tests**, and emulator force-stop/cold relaunch **8/8**.
- The real Compose/DataStore flow now confirms pantry save and shopping reduction, then allergy persistence and fail-closed hiding of the old plan. It also exercised a 7-day / 21-meal plan, replacement, cooking, pin, day refresh and portion recalculation.
- M6 update workflow [#48046423488](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48046423488) built the candidate but stopped before in-place installation because the baseline UI driver could not focus the height field. A diagnostic-only harness update and regression test are being prepared.
- Manual M4 public check [#48044951107](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48044951107) verified 34/35 Magnit page prices; known subtotal 7,450.98 ₽; full week UNKNOWN. See [price evidence](docs/qa/M4_PUBLIC_WEEK_PRICE_CHECK_20261208.md).
- Functional milestones remain open for profiles A–E, selected-store complete basket, dietary adequacy, physical phone and release/update signing. Recipe mass intake remains paused. See [MILESTONES.md](MILESTONES.md) and [Gauntlet f9c2f19](docs/qa/GAUNTLET_20261208_F9C2F19.md).

## 2026-12-08 · исправление callback удаления запасов

- Android CI на exact PR head `e98839c`: debug compile [#48040113003](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48040113003) и M6 release compile [#48040112823](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48040112823) выявили пропущенный четвёртый аргумент pantry-delete callback. Эмуляторные E2E не запускались.
- Локальный `2718383` исправляет callback удаления, сообщает об ошибке при отказе записи и добавляет Compose regression test. Python — **227/227 PASS**, `git diff --check` — PASS; exact Android CI pending.
- M4 [#48040112816](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48040112816) прошёл offline/safety, но реальные чтения цен были пропущены PR-защитой. Последние UI evidence и нерешённый pantry save timeout описаны в [Gauntlet 522e4aa](docs/qa/GAUNTLET_20261208_522E4AA.md); compile error — в [Gauntlet e98839c](docs/qa/GAUNTLET_20261208_E98839C.md).

## 2026-12-08 · pantry save confirmation and exact emulator evidence

- Exact Android CI [#48035167358](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167358)
  on `522e4aa` passed static/JVM/APK and exports; UI **104/105**, M5 cold
  force-stop/relaunch **8/8 PASS** on emulator. The flow verified portion and
  shopping recalculation, then timed out before the pantry write appeared in
  DataStore. Allergy edit was not reached.
- `a78af82` changes pantry save to return an explicit success result. The
  editor closes after a successful DataStore write and displays an error if it
  fails. The Android E2E verifies entered grams, enabled save and the result.
  Python **227/227** and `git diff --check` pass; exact Android verification is
  pending. See [Gauntlet 522e4aa](docs/qa/GAUNTLET_20261208_522E4AA.md).
- M4 [#48035167580](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167580)
  and M6 [#48035167351](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48035167351)
  passed with public price reads skipped and temporary test signing respectively.

## 2026-12-08 · точный Android прогон и адресные E2E правки

- На PR head bdb3920 static/JVM/APK и exports прошли; Android instrumentation
  завершился **103/105**, M5 force-stop/cold relaunch — **8/8 PASS на эмуляторе**.
  Трасса показала две UI проверки: второй meal card не был прокручен в видимую
  область перед нажатием, а nested meal-cost label искался в merged semantics.
- Test follow-up d166ded добавил прокрутку карточки, ожидание dialog node и
  selector unmerged tree. Python **227/227**, git diff check PASS; exact Android
  CI ожидает повторного запуска. См. [Gauntlet bdb3920](docs/qa/GAUNTLET_20261208_BDB3920.md).
- M4 [#48030568028](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030568028)
  и M6 [#48030568161](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48030568161)
  прошли; live public prices пропущены PR guard, а тестовая подпись M6 не является
  распространяемым релизом.


## 2026-12-08 · стоимость использованных продуктов в меню

- Добавлен детерминированный `MealCostEstimator`: для каждого блюда, дня и недели
  он распределяет цену целой упаковки по фактически использованному количеству.
  Стоимость купленных упаковок остаётся отдельной оценкой в «Продуктах».
- В меню показывается источник расчёта и допустимая свежесть данных; если хотя бы
  один продукт не имеет сопоставимой цены, итог остаётся **UNKNOWN** и список
  недостающих цен показывается отдельно.
- Добавлены domain/UI проверки цены по упаковке, неизвестных цен и связи с
  weekly shopping. Android CI [#48024504289](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48024504289)
  прошёл static/JVM/APK, но emulator suite завершился с **5/105 failures**.
  Исправления ожиданий и пользовательских действий описаны в
  [Gauntlet `9db16c9`](docs/qa/GAUNTLET_20261208_9DB16C9.md); их exact Android
  verification ещё не запускался.
- Продолжен production DataStore E2E: покрытие запасом должно убрать позицию из
  списка, не сбрасывая неделю; allergy edit проверяется по фактическому значению
  поля и выходу из формы. На SHA `32d3e89` allergy edit не прошёл после retry;
  на `9db16c9` полный E2E остановился раньше, на сохранении бюджета, и
  allergy edit не был достигнут. Все цены без источника остаются UNKNOWN.

## 2026-12-08 · исправления Android E2E и ограничение поиска бюджета

- Исправлены две Compose проверки, которые искали отображаемую подстроку как
  полное совпадение; E2E перед нажатием прокручивает бюджетную кнопку и карточку
  блюда в видимую область и ждёт реальный dialog node.
- По exact CI UI регрессии `BudgetWeekRefiner` ограничил перепроверку до 48
  топовых calorie-comparable вариантов на слот. Доменный тест по дешёвым
  пользовательским ценам сохраняет требование фактически изменить меню.
- M5 ADB сценарий прокручивает экран после cold relaunch до приготовленной
  партии и обратно к выбору дня; host suite **8/8**, Python suite **227/227**.
  Повторный emulator/JVM/APK прогон ещё не выполнен.

## 2026-12-08 · закрепление блюд и управление порциями

- `SavedWeekSelection` хранит `pinned`; старые JSON без поля по-прежнему
  загружаются с незакреплёнными блюдами. Планировщик дня сохраняет закреплённые
  слоты и не переписывает их автоматической оптимизацией бюджета; строгие
  ограничения могут снять закрепление с явным сообщением.
- В диалоге рецепта появились кнопки порции `−/+` с шагом `0,25×`. Новая
  `MealPortionPlanner` пересчитывает нутриенты, недельные покупки и все дни
  приготовления одной партии; остальные блюда недели сохраняются.
- На exact source/test SHA [`4f0471e`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/4f0471e96ddacbc658a3dbdf2bbe4f145cde430d) локальный offline domain suite прошёл **494/494**. M4 offline/safety gate [#48012657069](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48012657069) прошёл; public SKU/price reads пропущены PR guard. M6 installed-update/profile restore [#48012657030](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48012657030) прошёл с временной тестовой подписью. Android UI CI [#48012656898](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/48012656898) выполняется; эмуляторный pin/portion результат пока не заявлен.
- Exact evidence: [Gauntlet 4f0471e](docs/qa/GAUNTLET_20261208_4F0471E.md). Все цены без свежих подтверждённых наблюдений остаются UNKNOWN; mass recipe enrichment остаётся paused.

## 2026-12-08 · E2E synchronization and full user journey

- The real Compose/DataStore E2E now waits for UI idle after taste-vote persistence, checks the home screen, verifies the exact budget field and enabled button, and then confirms the saved profile. This removes a test race where its IO observer saw DataStore before Compose had switched screens.
- Exact code/test SHA [`62c7094`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/62c7094b464a145ee564d81e75dca25738d6353b): static/JVM/APK PASS, Android UI **101/101**, M5 ADB OS force-stop/cold relaunch **8/8 on emulator**. Full E2E reached profile → taste survey → `356 ₽` budget/store → 7-day menu → single-meal replacement → shopping.
- Screenshots [artifact #16136759019](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47990770440/artifacts/16136759019); M5 proof [artifact #16137249846](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47990770440/artifacts/16137249846). Basket price is UNKNOWN at the selected store due absent verified offers. Profiles A–E, full-week affordability and adequacy, physical-device QA and persistent release signing remain open.
- Exact results / next work: [Gauntlet 62c7094](docs/qa/GAUNTLET_20261208_62C7094.md). M4 public reads were skipped by PR guard; M6 installed-update/profile restore used a temporary test signer, not the release signing key.


## 2026-12-08 · бюджет замены и список покупок

- `RecipeConstructor.suggestReplacements` теперь передаёт свежие пользовательские
  цены/фасовки в оптимизатор полной недельной корзины. Preview сохраняет
  происхождение оценок и не называет неполную корзину доступной по бюджету.
- Поля цены и размера упаковки свернуты в обычном списке; они раскрываются
  только для выбранного продукта и скрываются после сохранения.
- Изолирован onboarding Activity test; M5 ADB проверка собирает уникальные
  строки списка в нескольких прокрутках. Это адресует два onboarding FAIL и
  неверное ожидание двух строк на одном viewport в run #47969152842.
- Текущий код/test SHA: [`f5d5011`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f5d5011295c42a33de6afd54027afe0b76d09eec).
  Локально Python **226/226**, M0/no-runtime-AI audits и whitespace PASS.
  Android/JVM/APK и emulator CI exact SHA pending; Gradle/SDK недоступны в Cloud
  workspace. См. [Gauntlet](docs/qa/GAUNTLET_20261208_F5D5011.md).

## 2026-12-08 · ручные цены теперь влияют на выбор меню

- `BudgetWeekRefiner` получает свежие пользовательские цены и явные фасовки,
  сохранённые для текущего города и магазина. `BudgetBasketOptimizer` использует
  пользовательскую оценку только для позиции без подходящей актуальной цены
  сети; источник остаётся `USER_ENTERED`, без фиктивного SKU или наличия.
- Подсчёт стоимости использует число целых упаковок. Неподходящие для массовой
  конверсии яйца, бананы, масло и нут остаются UNKNOWN. При доказанном превышении
  известной части бюджета refiner может заменить незакреплённые блюда, не
  переписывая пользовательские выборы и партии.
- Исправлена передача ручных цен в активный grocery composable; в `e40e0fc`
  GitHub CI выявил отсутствие этих параметров, поэтому exact Android compile
  этого коммита ожидается.
- Локально на `5382b81`: domain **463/463**, Python **226/226**, M0 audit,
  no-runtime-AI audit и `git diff --check` PASS. Добавлены domain tests и Compose
  regression для ручной цены, меняющей меню; эмуляторный прогон pending.
- Отчёт: [Gauntlet `5382b81`](docs/qa/GAUNTLET_20261208_5382B81.md).

## 2026-12-08 · ручные магазинные цены подключены к активному экрану

- Активный список покупок теперь принимает цену и вес упаковки с этикетки,
  сохраняет данные по городу и магазину, показывает дату ввода и остаток после
  покупки целых упаковок. Расчёт использует только явную фасовку пользователя;
  старые записи цены без фасовки не выдают сумму покупки.
- Ручная оценка исключается из расчёта через 30 дней. Наблюдаемая цена магазина
  при наличии имеет приоритет; неподтверждённые единицы остаются UNKNOWN.
- Исправлен quantity-only апдейт запаса: он снимает прежнюю дату годности,
  вместо того чтобы оставлять новое количество просроченным. E2E тест использует
  отдельный каталог DataStore, а не профиль установленного приложения.
- TDD: на `ed89fc6` domain **459/459**, Python **226/226**, M0 audit и
  no-runtime-AI audit PASS. Android build/UI для этого коммита ожидают CI.
  Предыдущий точный run `a9c9d68` прошёл build/static/JVM, UI suite был 92/95;
  M5 cold relaunch прошёл 8/8 на Android emulator.

## 2026-12-08 · M3 срок годности запасов и исправление E2E изоляции

- Домашний запас получил необязательную пользовательскую дату «годен до».
  DataStore пишет версионированные записи и читает прежний `ingredient|grams`
  формат; дата неизвестна, если пользователь её не указал. Просроченные остатки
  остаются видны для редактирования, но не вычитаются из покупок.
- В активных настройках добавлено поле с проверкой календарной даты и статусом
  просрочки. Списание запасов при генерации по-прежнему не выполняется.
- Exact CI `f383d20` (#47956683751) подтвердил static/JVM/APK и полный новый
  маршрут пользователя. Общий UI suite завершился 91/93: два Activity-теста
  получили профиль от предшествующего E2E. Исправлено локально использованием
  отдельного DataStore instrumentation package. Screenshot export и M5 не
  выполнялись после ошибки suite.
- Добавлены domain/DataStore/UI проверки expiry и старого storage path. Локально:
  domain **452/452**, Python **226/226**, M0 audit и no-runtime-AI audit PASS.
  Android сборка/эмулятор новых изменений ожидают CI: Android SDK отсутствует в
  текущем workspace.

## 2026-12-08 · M2 режим питания и захват Android UI

- Профиль теперь разделяет число приёмов пищи в будни и выходные, учитывает
  отношение к повторению блюд и хранит число дней готовки заранее. Эти поля
  меняют число блюд за неделю, штраф/бонус повторов в ранжировании и исходный
  выбор периода готовки при замене. Сроки хранения остаются непроверенными и
  так указаны в анкете.
- `FoodPortrait` сохраняется в JSON v2; версия v1 читается с безопасными
  значениями по умолчанию. Поля проверяются валидатором и имеют UI/DataStore
  регрессионные тесты.
- TDD: добавлены проверки расписания, повтора рейтингов, комфортного повтора,
  формы и round-trip DataStore. Domain suite **449/449 PASS**; `git diff --check`
  PASS. Новый Android пакет ещё не запускался в CI.
- Для точного SHA `21709bc` emulator instrumentation завершилась **91/91 PASS**,
  но CI screenshot export завершился из-за неверного пути в workflow; cold-relaunch
  не выполнялся. Отчёт: [Gauntlet 21709bc](docs/qa/GAUNTLET_20261208_21709BC.md).
  Текущая правка сохраняет PNG внутри приватного каталога приложения и извлекает
  через `run-as`; это и M2 UI ждут проверки следующим Android CI.
- M6 installed-update gate на SHA `21709bc` прошёл с временной тестовой
  подписью. Она не создаёт постоянную релизную подпись.

## 2026-12-07 · активный приоритет функционального MVP

- Зафиксирован новый приоритет M1–M8: сквозная бизнес-логика и интеграция
  важнее количества рецептов; текущая структура и разрывы описаны в
  [аудите](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261207.md).
- Добавлен редактор домашних запасов в активный экран настроек. Сохранение
  количества через DataStore подключено к `MainActivity`; значение 0 удаляет
  запас. Пересчёт списка покупок не должен сбрасывать выбранную неделю.
- Добавлены доменный регрессионный тест, UI-тест редактора и DataStore-тест.
  На точном SHA `34c3934` Android CI #47935708748 прошёл сборку JVM/APK,
  UI smoke и force-stop/cold relaunch на эмуляторе. Подробности в
  [аудите M1](docs/qa/PRODUCT_FUNCTIONAL_AUDIT_20261207.md).

## 2026-12-07 · структурированный пищевой портрет M2 · локальная проверка

- Добавлена типизированная `FoodPortrait` с отдельными строгими ограничениями,
  гибкими предпочтениями и индивидуальными целями КБЖУ. DataStore сохраняет
  эту часть профиля в versioned JSON; старые поля профиля остаются читаемыми.
- Форма настроек принимает непереносимости, отдельно строгие исключения,
  любимые и мягко нелюбимые продукты, доступные в каталоге теги кухни/вкуса/
  метода, навык и цели. Мягкая неприязнь снижает рейтинг, не исключая блюдо;
  категорический запрет остаётся строгим фильтром. Избранные блюда
  влияют на следующую генерацию и безопасную замену.
- TDD: регрессия мягкой неприязни сначала падала без штрафа ранжирования,
  затем прошла с ним. Domain suite: **445/445**, Python: **226/226**,
  `git diff --check` PASS. Android
  компиляция, UI формы и round-trip DataStore ожидают CI точного коммита.
- M2 остаётся открытым: нет слотов рабочий/выходной день, настройки новизны и
  повторов, предпочтения готовить на несколько дней; полные dish nutrition,
  SKU состав/следы и adequacy остаются UNKNOWN.

## 2026-12-07 · exact code/test source SHA fc8c549

Source/test SHA [fc8c549b672f5eb21c9e033836ca0ceabdfc113f](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/fc8c549b672f5eb21c9e033836ca0ceabdfc113f); [exact Gauntlet](docs/qa/GAUNTLET_20261207_FC8C549.md).

- Added reproducible corroboration for the historical 250 g Magnit "Сельский Дом" tofu package label using an official retailer product page, a community-supplied Open Food Facts package image/API record, and a second retailer listing. The label is dated 2021-05-03; its ingredient list contains soy. The current package label/traces remain UNKNOWN, and the community image is historical rather than proof of current packaging. Allergy clearance and equivalence to the generic USDA tofu record are not established.
- Exact Android CI [#47915403447](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403447) passed JVM/APK/static gates, Android UI **88/88** with 0 skipped/failed, and M5 force-stop/cold relaunch **8/8 on emulator**. M2 documentary methods/raw K/P/F/C each passed **150/150**; cooked-component audit covered **9 records**. M3 export was **7 days / 21 meals / 31 ingredients**, aggregation-only, with prices UNKNOWN.
- Local Python suite: **226/226**; M0 and no-runtime-AI audits PASS. Gradle is absent from this workspace; exact-SHA CI built the JVM targets and debug APK.
- M4 [#47915403555](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403555) passed offline/negative gates; official public reads were skipped by the PR guard. M6 [#47915403504](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47915403504) passed installed emulator update 8→9 and synthetic profile restore using an ephemeral signer; permanent signing and public release remain blocked. A subsequent manual public capture on documentation-only HEAD `0a95a85` [#47919253312](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47919253312) read 35/35 pages; week coverage remains 28/31 exact units and 7,807.96 ₽ known subtotal, with full total UNKNOWN ([report](docs/qa/M4_PUBLIC_WEEK_PRICE_CHECK_20261207_0A95A85.md)).
- Overall M2 remains OPEN; M3 affordability/adequacy, complete M4 weekly prices, physical-device verification, and permanent M6 signing remain open.

## 2026-12-07 · exact code/test source SHA 8f5c105

Source/test SHA [8f5c105e9107f5804a93eda94928d63cf8543a28](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/8f5c105e9107f5804a93eda94928d63cf8543a28); [exact Gauntlet](docs/qa/GAUNTLET_20261207_8F5C105.md).

- Added pinned USDA cooked broccoli composition for one component in cur_broccoli_cheese_pasta_sauce and independent Python source/yield audit coverage. Estimated component only: 260.85 g, 91.2975 kcal, 6.20823 g protein, 1.069485 g fat and 18.72903 g carbohydrate. No whole-dish yield, cooked nutrition or retention claim.
- Local exact-SHA Gauntlet: Gradle domain/JVM 432/432; debug APK build PASS; M2 documentary methods 150/150, raw macros 150/150, cooked components 9/9; M3 7-day export PASS_AGGREGATION_ONLY; Python 218/218; static M0 and no-runtime-AI audits PASS.
- Debug QA APK package com.foodplan.ai, versionCode 9, SHA-256 ded349338cf205dad0517d7274cfa9068d7d7063d6a7dcb3ef4e2dfa6de48c8f. This is not a release APK.
- Exact Android CI [#47900413749](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47900413749) did not start during the GitHub Actions major outage; it is queued without jobs. Same-SHA M2/M6 workflows ended startup_failure with no jobs. UI/M5 emulator results remain unverified on 8f5c105.
- M2 full acceptance stays OPEN for whole-dish yield/nutrition, retention and exact-SKU labels/traces. M3 affordability/adequacy, full M4 price and permanent M6 signing remain open.

## 2026-12-07 · exact code/test SHA f4a3042

Source/test SHA [`f4a304261c35894f60978781d9d7f576852dd046`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/f4a304261c35894f60978781d9d7f576852dd046); [exact Gauntlet](docs/qa/GAUNTLET_20261207_F4A3042.md).

- Added USDA FDC 170093 cooked potato composition and independent component arithmetic for `cur_baked_potato_cottage_cucumber`: 320 g raw potato × Bognár's approximate 0.81 baked-with-peel factor = 259.2 g estimated component; 241.056 kcal, 6.48 g protein, 0.33696 g fat, 54.8208 g carbohydrate. This is not a matched batch, physical measurement or whole-dish result.
- The captured USDA nutrient rows are 608 characters. Expanded the bounded source-fact length check from 500 to 800 so the complete published date, nutrient row IDs, data-point counts and derivation IDs remain captured and independently auditable. Exact SHA validation and source-archive checks remain required.
- Exact Android CI [#47893901761](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761) passed JVM/APK and emulator jobs; Android UI **88/88**, 0 failed/skipped, M5 force-stop/cold relaunch **8/8 on emulator** [artifact #16091704818](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901761/artifacts/16091704818). M2 documentary methods and raw macros are **150/150**; cooked components are **8/8**. Full M2 remains OPEN.
- M4 [#47893901752](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901752) passed its offline PR gate; public reads were skipped by the PR guard. M6 [#47893901801](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901801) passed actual-main versionCode 8→9 update/profile restore on an emulator. Its artifact [#16094545146](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47893901801/artifacts/16094545146) is unsigned/non-installable; persistent signing and release remain blocked.
- Two exact-SHA Gauntlet corrections are preserved in the report: first the captured fact exceeded the old 500-character cap; then a shortened fact failed the independent FDC capture audit. Restoring the complete source capture and raising the finite cap to 800 resolved both without relaxing content hashes.

## 2026-12-07 · exact code/test SHA e8ee180

Source/test SHA [`e8ee1804c747797b6af81753577dcdac293a1f9c`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/e8ee1804c747797b6af81753577dcdac293a1f9c); [exact Gauntlet](docs/qa/GAUNTLET_20261207_E8EE180.md).

- Added a fail-closed M2 screen for Magnit rice article `3152910005`. The listing is variable-brand, the official 2nd-grade product candidate returns HTTP 404, and the available 1st-grade page is not a match. GTIN, back-label composition, traces and allergen clearance remain UNKNOWN. The listing is price evidence only.
- Exact Android CI [#47885160087](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160087) passed static/JVM/APK and emulator jobs; 88 UI test cases completed, M5 emulator force-stop/cold relaunch passed 8/8. No physical device was tested.
- Current M2 independent gates: documentary methods 150/150, raw macros 150/150, cooked components 7/7; M2 remains OPEN. M3 is aggregation-only; M4 current PR gate was offline; M6 emulator update/profile restore passed with an ephemeral signer.
- M4 offline gate [#47885160092](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160092) passed; public live reads were skipped by PR guard. M6 [#47885160233](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47885160233) passed versionCode 8→9 update/profile restore; its APK artifact is unsigned and non-installable.

## 2026-12-07 · exact code/test SHA e72cd6a

Source/test SHA [`e72cd6ac2e857f920f0c138c6171d05acc6a7f1a`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/e72cd6ac2e857f920f0c138c6171d05acc6a7f1a); [exact Gauntlet](docs/qa/GAUNTLET_20261207_E72CD6A.md).

- Added bounded USDA ARS braised boneless-retail-beef yield evidence for `cur_beef_chickpea_braise`: 200 g raw × 0.67 ≈ 134 g beef component, with the source sample range mapped to 112–168 g. The source is not flank-specific or a FoodPlan measurement; whole-dish yield, cooked K/P/F/C, retention and exact SKU allergens remain UNKNOWN.
- Exact Android CI [#47877400291](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291) passed JVM/APK, Android UI 88/88 and M5 emulator force-stop/cold relaunch 8/8. M2 remained 150/150 method reviews, raw macros 150/150, cooked components 7/7; full M2 remains OPEN.
- M4 offline PR gate [#47877400764](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400764) passed; live public-page reads were skipped by the PR guard. M6 [#47877400685](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400685) passed emulator update/profile restore using an ephemeral signer; persistent signing and public release remain blocked.
- Local Python suite 211/211 and focused braised-yield tests 7/7 passed; source audit, M0 and no-runtime-AI audits passed. Debug QA APK [#16086600644](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47877400291/artifacts/16086600644), local copy [/workspace/foodplan-ai-debug-e72cd6a/app-debug.apk](/workspace/foodplan-ai-debug-e72cd6a/app-debug.apk), 12,341,631 bytes, SHA-256 `627ffd5a53681093713e008e095f22dac66225f5812d0d67337fc135769c5038`. QA/debug only; not a release APK.

## 2026-12-07 · exact code/test SHA 86aa8a4

Source/test SHA [`86aa8a46a5921cf874dbe95b0798fb5afe0e4785`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/86aa8a46a5921cf874dbe95b0798fb5afe0e4785); [exact Gauntlet](docs/qa/GAUNTLET_20261207_86AA8A4.md).

- Added bounded USDA ARS NDB 23654 flank-yield evidence for one cooked beef component: 190 g raw × 0.81 ≈ 153.9 g. The source's direct-heat method is approximate for the FoodPlan grill; whole-dish yield, cooked K/P/F/C, retention and SKU allergens remain UNKNOWN.
- Exact Android CI [#47870216488](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870216488) passed JVM/domain, APK build, UI 88/88 and M5 emulator force-stop/reopen 8/8. No physical Android test was performed.
- M2 exact gates: documentary methods 150/150, raw macros 150/150, cooked components 7/7; overall M2 remains OPEN. M3 remains aggregation-only; a 356 ₽ live pilot covered 7 of 31 shopping needs and left 24 uncovered.
- M4 manual live capture [#47870038369](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870038369): 35/35 product pages, 28/31 exact units, 7,807.96 ₽ known subtotal; modeled 8,143.45 ₽ partial is not a full-week total. [Independent report](docs/qa/M4_PUBLIC_WEEK_PRICE_CHECK_20261207_86AA8A4.md).
- M6 [#47870035911](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870035911) passed actual-main versionCode 8→9 emulator update and profile restore with an ephemeral signer; permanent signing and release remain blocked.
- Debug QA APK [#16082926234](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47870216488/artifacts/16082926234), local copy [/workspace/foodplan-ai-debug-86aa8a4/app-debug.apk](/workspace/foodplan-ai-debug-86aa8a4/app-debug.apk), 12,341,631 bytes, SHA-256 `5d8f9d57b4bebe108b6f3e6f5d455a20efd73f8ab545fc2e87e96b4408dc23b5`. QA/debug only; not a release APK.

### Previous exact code/test checkpoint · c193907

Latest exact code/test checkpoint: c193907d42b93bf06ea797a8ddb0b6282f64f8b7; report: [GAUNTLET_20261207_C193907.md](docs/qa/GAUNTLET_20261207_C193907.md).

- Added a source-pinned USDA Release 6 rice retention absence screen. The 26-record cooked-water-used row contains no energy/protein/fat/carbohydrate retention IDs, so no factor was adopted. Regression keeps cur_beef_zucchini_rice on the raw edible-input estimate. [Source report](docs/qa/M2_RICE_MACRONUTRIENT_RETENTION_SOURCE_CHECK_20261207.md).
- Exact Android CI [#47851878535](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535): domain/JVM and debug APK pass, Android UI 88/88, M5 emulator force-stop/cold relaunch 8/8. M2 methods 150/150, raw macros 150/150, cooked components 7/7. M3 export remains aggregation-only.
- M4 exact PR gate [#47851878437](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878437) passed offline; live public reads were skipped by the PR guard.
- M6 [#47851878738](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878738) passed emulator versionCode 8→9 update and profile restore on retry. The signer was ephemeral; permanent signing and public release remain blocked.
- Debug QA APK [#16073118421](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47851878535/artifacts/16073118421), local copy [/workspace/foodplan-ai-debug-c193907/app-debug.apk](/workspace/foodplan-ai-debug-c193907/app-debug.apk), 12,341,631 bytes, SHA-256 c6916bfb62213fd745e5eed807f5ad8659a96662f6bb9450f66211b40bf504a5. QA/debug only; not a release.

### Previous exact code/test checkpoint · 7c39d2f

Historical exact code/test checkpoint: `7c39d2fc97e29058a5cb46b380c29aa54b98de52`; exact evidence: [GAUNTLET_20261207_7C39D2F.md](docs/qa/GAUNTLET_20261207_7C39D2F.md).

- Screened official USDA Retention Factors Release 6 for `cur_mushroom_pasta`; its boiled-and-drained pasta row has no energy, protein, fat, or carbohydrate retention factor. No factor was added, and a Kotlin regression keeps the recipe at raw-input basis. [Source check](docs/qa/M2_PASTA_MACRONUTRIENT_RETENTION_SOURCE_CHECK_20261207.md).
- Exact Android CI [#47838707528](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47838707528) passed JVM/domain, debug APK and emulator jobs. Android UI **87/87**, M5 force-stop/cold relaunch **8/8 on emulator** [#16068413087](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47838707528/artifacts/16068413087). Physical Android was not tested.
- M2 methods **150/150**, raw macros **150/150** (36 ingredient IDs / 37 pinned sources), cooked components **7/7**. Full M2 remains OPEN. M3 export is `PASS_AGGREGATION_ONLY`; a 356 RUB partial basket selected 7 of 31 needs and left 24 uncovered.
- Manual M4 workflow [#47839366453](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47839366453) verified public prices for 35/35 products. Exact package units cover 28/31 ingredients; banana, egg and oil conversions remain UNKNOWN. Exact priced subtotal is 7,807.96 RUB; 8,143.45 RUB is a sourced model, not a verified full-week total. [M4 report](docs/qa/M4_PUBLIC_WEEK_PRICE_CHECK_20261207_7C39D2F.md).
- M6 [#47838707587](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47838707587) passed emulator update from versionCode 8 to 9 and synthetic-profile restoration using an ephemeral signer. The release candidate remains unsigned/non-installable; persistent signing and release gates are blocked.
- Local Python unittest passed **186/186**; `audit_m0.py` and `audit_no_runtime_ai.py` passed. Debug QA APK artifact [#16068917627](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47838707528/artifacts/16068917627), local copy [/workspace/foodplan-ai-debug-7c39d2f/app-debug.apk](/workspace/foodplan-ai-debug-7c39d2f/app-debug.apk), SHA-256 `6b1b02ab9f56ce8cf0d2e206cbd582d049b218f12b041edd0d0741cb6ec629c6`. Not a release APK.

### Previous exact code/test checkpoint · 32edc7b

- Added pinned USDA SR Legacy dry/cooked pasta snapshots and an independently recalculated cooked-pasta component for `cur_mushroom_pasta`. The factor estimates only 220.5 g cooked pasta from 90 g dry input; full-dish yield, cooked nutrition and retention remain UNKNOWN. The audit covers 7/7 component records.
- Exact Android CI [#47833576729](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729) passed JVM/domain and debug APK build; Android UI was **87/87**, 0 skipped/failed, and M5 ADB force-stop/cold relaunch **8/8 on emulator** [#16067531158](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16067531158). Physical Android was not tested.
- M2 documentary methods **150/150**, raw macros **150/150** (36 ingredient IDs / 37 sources), cooked components **7/7**. Full M2 remains OPEN. M3 export remains `PASS_AGGREGATION_ONLY`; M4 exact workflow [47833576793](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576793) passed offline and skipped live page reads under the PR guard.
- M6 [47833576824](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576824) passed update/profile restore versionCode 8→9 on emulator with an ephemeral signer. The unsigned release candidate is non-installable; persistent signing and public release remain blocked.
- Local Python unittest passed **186/186**; `audit_m0.py`, `audit_no_runtime_ai.py` and `git diff --check` passed. Debug QA APK [#16065928360](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47833576729/artifacts/16065928360), local copy [/workspace/foodplan-ai-debug-32edc7b/app-debug.apk](/workspace/foodplan-ai-debug-32edc7b/app-debug.apk), SHA-256 `4fd42c079fb6ef4bd5b13717e6db85eb02150bcb7a24567505ef1dcf5c87c13c`. This is not a release APK.

### Previous exact code/test checkpoint · de35bd1


Exact report for the prior checkpoint `de35bd1c248b6a26c7b375a883947b010a1941b1`: [GAUNTLET_20261207_DE35BD1.md](docs/qa/GAUNTLET_20261207_DE35BD1.md).

- Added a source-pinned USDA SR Legacy cooked-braised pork component record for `cur_pork_buckwheat`. The independent audit passes **6/6** components and checks original USDA CSV rows against the normalized snapshot. This estimates only the pork component; complete dish yield, nutrition and retention remain unknown.
- Exact Android CI [#47823917844](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844) passed static/JVM/APK and emulator jobs; UI **87/87**, 0 skipped/failed, M5 ADB force-stop/cold relaunch **8/8 on emulator** [#16061233929](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844/artifacts/16061233929). Local Python unittest passed **185/185**; Gradle domain tests and debug APK assembly passed in CI. Physical Android was not tested.
- Exact-SHA M2 gates passed documentary methods **150/150**, independent raw macros **150/150** (36 ingredient IDs / 37 pinned sources), and cooked components **6/6**. Full M2 remains open, including whole-dish applicability/nutrition and exact-SKU label/traces.
- M3 exact export [#16061407596](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844/artifacts/16061407596): 7 days / 21 meals / 31 ingredients, `PASS_AGGREGATION_ONLY`. Price and dietary-adequacy status are unknown. Existing partial-budget evaluations at 100/356/2,500/25,000 RUB left 28/24/13/6 needs uncovered.
- M4 [#47823917951](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917951) passed offline checks; PR protection skipped all public price reads. The latest retained live snapshot remains from `3f8b7e0`: 35/35 public pages, 28/31 exact purchase conversions, known subtotal 7,807.96 RUB, sourced-model partial 8,143.45 RUB, full-week total unknown.
- M6 [#47823917821](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917821) passed versionCode 8 → 9 installed update and synthetic-profile restore on emulator with an ephemeral signer. Persistent release signing and public release remain blocked.
- Debug QA APK artifact [#16062795051](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47823917844/artifacts/16062795051), local copy [/workspace/foodplan-ai-debug-de35bd1/app-debug.apk](/workspace/foodplan-ai-debug-de35bd1/app-debug.apk), SHA-256 `bebad1bd976db2962051eef5b2b7c9fdca941b5955f3563f083bf98795154bf3`. It is not a release APK.

### Previous exact code/test checkpoint · 3f8b7e0

The 3f8b7e0 M3 package-selection fix, 5/5 cooked-component state, exact CI and M4 live capture are preserved in [GAUNTLET_20261207_3F8B7E0.md](docs/qa/GAUNTLET_20261207_3F8B7E0.md). Its results apply only to that SHA.

### Superseded exact source/test checkpoint · bc7d39a

The previous checkpoint and its evidence remain in [GAUNTLET_20261207_BC7D39A.md](docs/qa/GAUNTLET_20261207_BC7D39A.md); those results apply only to SHA bc7d39a.

### Previous exact source/test checkpoint · 0c25cc2

- Added independent cooked-component audit for buckwheat and millet. Exact CI [#47774749734](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47774749734) passed **2/2** component records; this did not close M2 or validate whole-dish nutrition.
- Android UI passed **87/87** and M5 emulator cold restart passed **8/8**. M4 live reads were skipped by PR protection; M6 update smoke used an unsigned build. See [GAUNTLET_20261207_0C25CC2.md](docs/qa/GAUNTLET_20261207_0C25CC2.md).

### Previous exact source/test checkpoint · b2c674d

Exact evidence: [GAUNTLET_20261207_B2C674D.md](docs/qa/GAUNTLET_20261207_B2C674D.md).

- Incomplete basket checks now use the known priced subtotal as a lower bound: only a strict over-budget subtotal proves over-budget; equality and lower totals remain UNKNOWN when any item is unpriced.
- Replacement and weekly-basket UI copy no longer calls a partial subtotal the full weekly cost. Regression coverage checks strict-over, equality, no prices and ambiguous SKU evidence.
- Exact Android CI #47758333485 passed JVM/domain, debug APK and emulator UI smoke; M5 emulator cold restart passed 8/8 steps. M4 #47758333607 and M6 #47758333484 passed; live M4 public reads were skipped by the PR guard, and M6 artifact #16033358283 is unsigned/non-installable.

### Previous exact source/test checkpoint · 869f73b

- Added a peer-reviewed roasting-loss source for a limited salmon component estimate in `cur_salmon_tomato_millet_bake`: 190 g raw salmon × 0.884 ≈ 167.96 g component. The factor derives from 11.6% mean loss in a 180°C papillote roast to 70°C core; FoodPlan uses a smaller portion, tomato/oil and a 63°C endpoint. Whole-dish yield, cooked K/P/F/C, retention and SKU equivalence remain UNKNOWN. [Source assessment](docs/qa/M2_SALMON_ROASTED_COMPONENT_YIELD_SOURCE_CHECK_20261207.md).
- Added exact source digest, locator, arithmetic, step coverage, whole-dish UNKNOWN and tampering regression checks. A separate official-source review of Magnit SKU `1000091079` identified milk in the matching product type but found no back-panel/trace image or GTIN binding; status remains `MISSING_OR_UNVERIFIED_LABEL`, not allergen-cleared. [Label report](docs/qa/M2_EXACT_SKU_COTTAGE_CHEESE_LABEL_CHECK_20261207.md).
- Exact Android CI [#47754089671](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47754089671) passed JVM/domain, debug APK, Android UI **87/87** with 0 skipped/failed, and M5 emulator OS force-stop/cold relaunch **8/8 steps**. [M5 artifact #16030928878](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47754089671/artifacts/16030928878) is emulator evidence; physical Android remains unverified.
- M2 documentary method and independent raw macro gates each passed **150/150**; raw macro audit covered 36 ingredient IDs. M2 overall remains OPEN. M3 week export passed aggregation only: 7 days / 21 meals / 31 ingredients; dietary adequacy and full-week budget are not certified.
- Exact-SHA M4 offline [#47754089574](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47754089574) passed; live reads were skipped by the PR guard. Retained exact coverage is 28/31 and 7,802.96 ₽ known subtotal; full total remains UNKNOWN for banana/egg/oil conversions.
- M6 [#47754089568](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47754089568) passed emulator update/profile restore using an ephemeral signer. Artifact [#16031915262](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47754089568/artifacts/16031915262) is unsigned/non-installable; permanent signing and public distribution remain blocked.
- Exact-run debug QA artifact [#16030644383](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47754089671/artifacts/16030644383) was produced. Direct Cloud workspace download returned Forbidden; the APK is not a release-signed package.

### Previous exact source/test checkpoint · d32a1a2

The preceding [d32a1a2 Gauntlet](docs/qa/GAUNTLET_20261207_D32A1A2.md) covers the brined-chickpea Android regression and the budget stress grid. Its CI and APK evidence remain historical and are not relabeled as the current SHA.

- Android UI regression `brinedChickpeaPackShowsUnitGapAndAddsNoNutritionToAffordableBasket` covers the partial-budget user flow: a brined canned pack cannot satisfy drained chickpea grams or inflate basket nutrition. The domain fix is in parent [b59b51e](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/b59b51e80593651a59002d74e5554249f17d4770).
- Exact Android CI [#47744172834](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834) passed static/JVM/APK and emulator jobs: JVM suite 413 tests; Android UI 87/87, 0 skipped/failed; M5 emulator force-stop/cold relaunch 8/8. Transient emulator startup warnings recovered during the job.
- M2 documentary methods and independent raw macro recalculation each cover 150/150. Bognár's scrambled-egg yield was rejected; Chen & Hsu's accessible abstract gives no numeric yield or matching denominator. No factor was inserted; overall M2 remains OPEN.
- M3 export [#16027421233](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16027421233): 7 days / 21 meals / 31 ingredients, PASS_AGGREGATION_ONLY; it does not establish individualized adequacy or complete-week affordability.
- Exact-SHA M4 offline [#47744172713](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172713) passed; PR guard skipped current public reads. Re-running retained prices against the exact exported week gives 28/31 units and a 7,802.96 ₽ known subtotal; banana, egg and oil remain unresolved and exact full total is UNKNOWN. The result by budgets 100/356/2,500/63,218/100,000 ₽ is recorded in [the evidence grid](docs/qa/evidence/m4-public-chain-20261206/budget-stress-grid-20261207.json). The older manual-run summary reports 7,807.96 ₽; its artifact could not be re-downloaded (HTTP 403), so the 5 ₽ discrepancy is retained explicitly.
- M6 [#47744172657](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172657) passed emulator update/profile restore with an ephemeral signer and test-only baseline. Artifact [#16027990048](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172657/artifacts/16027990048) is unsigned/non-installable; persistent signing remains blocked.
- Debug QA APK artifact [#16026578448](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47744172834/artifacts/16026578448) is available at [/workspace/foodplan-ai-debug-d32a1a2.apk](/workspace/foodplan-ai-debug-d32a1a2.apk), SHA-256 `3718f6706c87e296cdb3c5c0afc11e718db6c9bba124354c5a807c82390fc5f4`. It is not a release APK.

## Previous source/test checkpoint · 18d5016

The [18d5016 exact-SHA report](docs/qa/GAUNTLET_20261207_18D5016.md) records the previous green run, M3 partial-basket gaps, and the limited Bognár onion component estimate.

## 2026-12-06

The latest fully verified code/test SHA is 45395dea61947326b0b466bae8649aa9d425f5d0; exact evidence is in [docs/qa/GAUNTLET_20261206_45395DE.md](docs/qa/GAUNTLET_20261206_45395DE.md).

- Added an independent raw K/P/F/C recalculation for all 150 authored recipes using the exported weights and pinned 37-source ingredient evidence. Exact Android CI [#47711720341](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47711720341) passed the JVM/static and APK build, **83/83** emulator UI tests, and M5 **8/8** force-stop/cold-relaunch steps. Python suite: **160/160**.
- M2 documentary methods: **150/150**. Independent raw macro audit: **150/150**, zero missing/mismatched records. These are raw edible-input arithmetic checks; overall M2 and cooked nutrition/yield/retention remain OPEN.
- M3 actual week: **7 days / 21 meals / 31 ingredients**, PASS_AGGREGATION_ONLY. Its narrow adult-reference macro screen passes 7/7 days for the fixed fixture only; no individualized adequacy or complete budget result is claimed.
- M4 [#47711720328](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47711720328) passed offline checks; public reads were skipped by the PR guard. Saved price evidence remains 35/35 observed prices and 28/31 exact week-pack counts; known subtotal 7,802.96 ₽, modeled estimate 8,138.45 ₽, exact full-week total UNKNOWN.
- M6 [#47711720357](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47711720357) passed installed update/profile restoration on the emulator with the same disposable signer and a test-only baseline version override. Persistent release signing is not verified; public release stays BLOCKED. Debug APK artifact #16013866772 is a QA build, not a release.
- The latest manual M2 public-page read [#47710714264](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47710714264) failed closed on two rice product pages and one supplier identity page; no label evidence was approved.

- **Previous exact-source checkpoint:** `80bb286` adds Google's Maven Central mirror after two HTTP 429 failures on parent `d860a47`. Exact Android CI #47698669337 passed both jobs. Local Kotlin/domain tests **397/397**; Python unittest **146/146**; emulator instrumentation **81/81** and M5 ADB force-stop/cold restart **8/8** (emulator only).
- **M2 component evidence:** the potato salad now estimates approximately 208 g boiled peeled potato from 260 g skin-on raw potato; the jacket-potato recipe estimates approximately 259.2 g baked skin-on potato from 320 g raw. These are component estimates only, not complete-dish yield, retention or cooked nutrition. The beef/chickpea braise candidate was rejected because its USDA row differs in fat state and cooking method; no factor was applied. [Source report](docs/qa/M2_POTATO_SALAD_BOILED_EDIBLE_MASS_SOURCE_CHECK_20261206.md), [baked-potato report](docs/qa/M2_JACKET_POTATO_BAKED_MASS_YIELD_SOURCE_CHECK_20261206.md), [beef candidate](docs/qa/M2_BEEF_CHICKPEA_BRAISE_YIELD_CANDIDATE_CHECK_20261206.md).
- M2 documentary-method gate remains **150/150**, but overall M2 remains OPEN. M3 production export is 7 days / 21 meals / 31 products and `PASS_AGGREGATION_ONLY`; it confirms neither dietary adequacy nor price affordability. M4 #47698669338 passed offline gates and skipped live page reads; M6 #47698669351 passed unsigned packaging. QA debug APK artifact #16008845557 is for development and is not a signed release.
- **Previous exact-source checkpoint:** code/test SHA `e092d8a3ef75ba990bf5783a4d29c9de1eb7bca5` adds a limited approximate boiled-chicken component estimate for `cur_chicken_rice_soup` (155 g raw × 0.6949 ≈ 107.71 g); complete soup yield, cooked K/B/F/C and retention remain UNKNOWN. Exact-SHA report: [Gauntlet e092d8a](docs/qa/GAUNTLET_20261206_E092D8A.md).
- Android CI #47693427217 passed static/unit/APK/evidence export and emulator smoke (**81/81** UI tests); M5 ADB force-stop/cold restart passed **8/8** on the emulator. Local Kotlin/domain tests **395/395**; Python unittest **146/146**. M2 documentary-method gate **150/150**, while overall M2 remains open.
- **M2 candidate rejected:** USDA ARS 72% turkey breast roast row covers meat and skin, n=1; it does not match FoodPlan skinless strips roasted with vegetables. No yield factor was applied. [Candidate source check](docs/qa/M2_TURKEY_BREAST_ROAST_YIELD_CANDIDATE_CHECK_20261206.md).
- **Previous exact-source checkpoint:** SHA `18c1a894083761d9e8c0cd6d0a628e220f51ba3c` adds a limited Bognár Table 17 pan-fried onion factor to `cur_beef_cabbage_shchi`: 65 g raw onion × 0.83 ≈ 53.95 g estimated cooked component. It does not estimate soup yield or cooked nutrition. Android CI #47661836230 passed 81/81 emulator tests and 8/8 emulator restarts; M6 packaging #47661836255 passed unsigned. M4 #47661836267 failed closed before product reads because robots access was unavailable (0/35 prices verified). Its 150 drafts / 0 certified result came from a superseded external intake form, not the documentary method gate. QA APK artifact #15993076060; unsigned M6 artifact #15993296594. See [exact-SHA report](docs/qa/GAUNTLET_20261206_18C1A89.md) and [M2 gate migration](docs/qa/M2_DOCUMENTARY_GATE_MIGRATION_20261206.md).
- **Previous exact-source checkpoint:** SHA `911aeb46ac9d9b6a6a62f4f1c025cd7fe5e09475` hardens the M2 rice-page verifier to require a semantic composition heading and prevents unrelated prose from satisfying it; the live check at parent SHA `8d38eb6` correctly rejected a public product composition mismatch. Android CI #47657817298 passed on rerun with 81/81 instrumentation and 8/8 emulator cold restarts; M4 #47657817231 and M6 #47657817195 passed. M4 observed 35/35 public prices; 28/31 products had exact price/package, with known subtotal 7,802.96 ₽; full-week total remains UNKNOWN. The QA debug APK is artifact #15991038995; the M6 release artifact #15990454580 remains unsigned/non-installable. M2 intake remains 150 drafts / 0 certified. See [exact-SHA report](docs/qa/GAUNTLET_20261206_911AEB4.md).
- **Previous exact-source checkpoint:** SHA `40bd08dbbf460162a3fe904be4878a152cb173e9` adds a limited Bognár Table 18 stewed-cabbage component estimate for `cur_pork_cabbage` (232.5 g from 250 g raw). Android CI #47651053588 passed with 81/81 instrumentation tests and 8/8 emulator force-stop/cold relaunches; M4 #47651053596 and M6 #47651053625 passed. M4 observed 35/35 public prices; 28/31 products had exact price/package, with known subtotal 7,802.96 ₽; full-week total remains UNKNOWN. The QA debug APK is artifact #15988247357; the M6 release artifact #15988706703 remains unsigned/non-installable. M2 intake remains 150 drafts / 0 certified. See [exact-SHA report](docs/qa/GAUNTLET_20261206_40BD08D.md).
- **Previous exact-source checkpoint:** SHA `f2ab7e732d0a482be6fe6b7fbe5513bd4e61b27f` adds a limited approximate Bognár Table 19 boiled-broccoli component yield for `cur_broccoli_cheese_pasta_sauce` (260.85 g from 235 g raw) and fixes an M5 evidence test that was sensitive to fractional timestamps. Android CI #47645722636 passed with 81/81 instrumentation tests and 8/8 emulator force-stop/cold relaunches; M4 #47645722702 and M6 #47645722668 passed. See [exact-SHA report](docs/qa/GAUNTLET_20261206_F2AB7E7.md).
- **Previous exact-source checkpoint:** SHA `951d1f826140c6bde52a7b7f45670ca90f5cdd34` adds an approximate Bognár Table 21 yield for the skin-on potato component in `cur_salmon_potato_salad`: 254.8 g estimated cooked potato from 260 g raw. It does not claim a whole-salad yield or cooked nutrition. See [exact-SHA report](docs/qa/GAUNTLET_20261206_951D1F8.md).
- **Previous exact-source checkpoint:** SHA `c58510d3c791949301d6a7b2a025823259048726` adds an approximate Bognár Table 21 yield for the skin-on potato component in `cur_turkey_potato_cheese_bake`: 93.15 g estimated cooked potato from 115 g raw. It does not claim a whole-bake yield or cooked nutrition. Android CI #47638161731 passed JVM/APK and emulator smoke; M4 #47638161592 and M6 #47638161449 passed. See [exact-SHA report](docs/qa/GAUNTLET_20261206_C58510D.md).
- **M2 potato source check:** the published category is skin-on potato baked/barbecued, `0.81 ± 0.03`, n=4; FoodPlan applicability is approximate because tray, potato geometry, cultivar and broiler conditions differ. Other ingredients and the complete recipe remain unknown. [Source check](docs/qa/M2_POTATO_MASS_YIELD_SOURCE_CHECK_20261206.md).
- **Previous exact-source checkpoint:** SHA `cef835c5a71d9b07b848d5379cd0b8be28d22ad1` adds an approximate 2.65× yield for the buckwheat component in `cur_pork_buckwheat`, with explicit method mismatch and no whole-dish estimate. See [exact-SHA report](docs/qa/GAUNTLET_20261206_CEF835C.md).
- **M2 source check:** a 2016 study reports 264.52 g cooked whole roasted buckwheat from 100 g dry groats. Because its method differs from the FoodPlan recipe method, only an approximate component factor was applied; complete recipe yield, cooked nutrition, retention, and SKU equivalence remain UNKNOWN. [Source check](docs/qa/M2_BUCKWHEAT_MASS_YIELD_SOURCE_CHECK_20261206.md).

- **Previous exact-source checkpoint:** source/test SHA `d10fd51bcbf24eff59b5f097d72051e72cd08ebc` clarifies that displayed nutrition is estimated from ingredients before cooking and does not prove weekly adequacy. Android CI #47620275763 passed **81/81** instrumentation and **8/8** emulator restart steps; M4 #47620275788 passed with 28/31 whole-week price/package coverage; M6 #47620275759 passed packaging-only. Full M2, dietary adequacy, complete weekly cost, physical-device QA and release signing remain open. See [docs/qa/GAUNTLET_20261206_D10FD51.md](docs/qa/GAUNTLET_20261206_D10FD51.md).
- **Previous exact-source checkpoint:** source/test SHA `4a74ca8af72a45da7d2c4ea8d4998a20859e0d26` replaces algorithm-oriented user copy in the recipe/product journey. Android CI #47618497490 passed **81/81** instrumentation and **8/8** emulator restart steps; M4 #47618497514 passed with 28/31 whole-week price/package coverage; M6 #47618497474 passed packaging-only. Full M2, dietary adequacy, complete weekly cost, physical-device QA and release signing remain open. See [docs/qa/GAUNTLET_20261206_4A74CA8.md](docs/qa/GAUNTLET_20261206_4A74CA8.md).
- **Previous exact-source checkpoint:** source/test SHA `4cda7d5a28e7a258714c05ce881e3ece59446c7c` replaced technical ingredient and cooking-effort labels. Android CI #47616761735 passed **81/81** instrumentation and **8/8** emulator ADB cold restarts; M4 #47616761763 and M6 #47616761702 attempt 2 passed. See [exact-SHA QA report](docs/qa/GAUNTLET_20261206_4CDA7D5.md).
- **Previous exact-source checkpoint:** source/test SHA `10f7ad0e1a43fe385c326d2bbc1435a577536545` labels the plan's meal slots «Завтрак», «Обед» and «Ужин», with Android UI assertions. All four PR checks passed: Android CI #47613405108 (81/81 instrumentation; 8/8 emulator ADB cold restarts), M4 #47613405136 and M6 #47613405215. See [exact-SHA QA report](docs/qa/GAUNTLET_20261206_10F7AD0.md).
- **Previous exact-source checkpoint:** source/test SHA `261b80e49bb13c7bb1ed7e36edc4fd1497fd1b3c` improved budget feedback on the Products screen. Unknown price/package needs are named; partial affordable food reports its raw-calorie gap or calorie-target reach and states that this is not nutritional adequacy. Android test passed in CI #47611866822 (81/81 instrumentation; 8/8 emulator ADB cold restarts). M4 #47611866866 and M6 #47611866849 passed on the same SHA. See [exact-SHA QA report](docs/qa/GAUNTLET_20261206_261B80E.md).
- **M2 source check:** independently checked a pork-loin braise yield candidate against USDA FDC and the USDA ARS cooking-yield workbook. The 73% result for boneless top-loin chops does not establish applicability to FoodPlan's whole-loin record; no factor was applied. Full M2 remains open. [Source report](docs/qa/M2_PORK_YIELD_CANDIDATE_CHECK_20261206.md).
- **Previous exact-source checkpoint:** source/test SHA `c1211c822da9d9688074fe28db9bd2a45aa10a4c` hardened cooking-yield/nutrient-retention evidence: factors require a numeric value, normalized unit, source locator and captured numeric source fact. URL/prose-only factors and incomplete finished-yield calculations fail closed. Android CI #47609117254 passed, including 80/80 emulator instrumentation and 8/8 ADB cold-restart steps; the M4 public-price gate #47609117220 and M6 unsigned packaging gate #47609117260 also passed. See [exact-SHA QA report](docs/qa/GAUNTLET_20261206_C1211C8.md).
- **M2 source check:** rejected applying USDA ARS 81% flank yield to FoodPlan's lean-only ingredient; an exact cooked FDC counterpart documents per-100g composition but not cooked mass yield or total nutrient retention. No unsupported factor was added. Full M2 remains open.
- **Current M4 evidence:** 35/35 public prices observed, 28/31 exact week price/package rows, known subtotal 7,802.96 ₽; banana/egg/oil purchase counts remain UNKNOWN. M6 output is unsigned/non-installable; no release APK is available.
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
