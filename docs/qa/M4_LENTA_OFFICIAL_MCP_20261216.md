# M4 · Lenta Tech official MCP storefront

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
That result is explicitly a false positive, not a passed live audit. The test
now returns `Unit`, and the workflow gate requires instrumentation code 0 plus
`OK (1 test)`. Local Gradle is unavailable, so the cloud runner is the supported
compile and Android verification path.
The registered workflow has an opt-in `lenta_mcp_live=true` input. Its live test
uses the public alias `704`, reads one oats query through the production Android
adapter, and archives only parsed candidates/instrumentation, never source HTML.

## Remaining M4 limits

- The MCP is a new source for Lenta only; it does not resolve Magnit's three
  remaining package-unit gaps or the previous incomplete basket.
- A successful single-ingredient live audit will not prove 37/37 ingredient
  coverage or a full week's price. The ordinary app's multi-ingredient request
  must complete before any subtotal is presented as a complete basket.
- Stock and prices are specific to the selected public branch and observation
  time; they are not checkout-confirmed.
- Exact-SKU allergy traces, manufacturer identity, nutritional adequacy, and
  physical-device behavior remain separate open gates.
