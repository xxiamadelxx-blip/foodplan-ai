# M2 Magnit catalog-card recheck · 13 December 2026

**Observed while checking source/test commit:** [`ca0d09b105d2cc3f2546087c66ed16489b7b3672`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/ca0d09b105d2cc3f2546087c66ed16489b7b3672). That commit adds a test only; it does not change application behavior.

## Source route

The three official Magnit product pages were read with Exa's clean-page extraction on 13 December 2026. The provider-returned text is retained in [`current-product-cards-exa-response.txt`](evidence/m2-magnit-exa-20261213/current-product-cards-exa-response.txt), SHA-256 `6301b747cd3a707c5cf25403697a61874d22df5b75b35c4f48bbd4a04ef826b2`. Right-edge spaces from the provider's plain-text response were trimmed; the file remains transformed page text, not raw HTML, package photography, or the physical label on a shopper's package. The pages' public prices were not imported as a new M4 price observation.

For the Mistral 900 g card, the brand's own [product page](https://mistral.ru/products/56/) and trade-catalog [package record](https://tkmistral.ru/brands/products/buckwheat-900/) were also read on 13 December. Their Exa-returned text is preserved at [`mistral-official-and-distributor-response.txt`](evidence/m2-magnit-exa-20261213/mistral-official-and-distributor-response.txt), SHA-256 `294cc0daadc8bb7effb48bd9f8611fd352627cff6d2fe23473aa9ed68d2b6194`. Right-edge spaces from the provider's plain-text response were trimmed. The trade catalog gives barcode `4601916000502` for a 900 g Mistral buckwheat pack, but the Magnit card does not publish an EAN, so this is not a verified retailer-to-barcode match.

## Findings and limits

| Magnit card | Public-card facts observed | M2 safety evidence still missing |
|---|---|---|
| [Rice 800 g · article 3152910005](https://magnit.ru/product/3152910005-ris_dlinnozernyy_2_sort_800g_6) | The card says “Различные бренды” and warns that different manufacturers supply it; current package characteristics are on the package. | Physical manufacturer, composition, package label and cross-contact statement are unknown. This is not a manufacturer-specific SKU. |
| [Moya Tsena Hercules oats 400 g · article 3284010204](https://magnit.ru/product/3284010204-moya_tsena_krupa_gerkules_fas_400g_6) | The page identifies the product as oat flakes and names the chain brand. | It does not show a complete ingredient statement, manufacturer, allergen declaration or precautionary-trace statement. The physical label remains unknown. |
| [Mistral buckwheat groats 900 g · article 1342500014](https://magnit.ru/product/1342500014-grechka_yadritsa_mistral_900g) | The page names Mistral Trading as producer and lists the ingredient as buckwheat groats. Mistral's matching 900 g brand page lists 335 kcal/100 g; the Magnit card lists 351 kcal/100 g. | Magnit exposes no EAN to confirm the trade catalog's `4601916000502` identity. The nutrition conflict is unresolved. Neither source gives a current package trace statement or package photo. A composition line alone does not clear gluten cross-contact. |

## Decision

These observations improve product-card identity but do not meet the exact-package composition-and-traces evidence contract. Keep retailer label status UNKNOWN for strict allergy use; do not infer safety from a price card, brand name, product category, or one ingredient line. The selected retailer cards also do not identify a physical lot. Keep Mistral's two current public nutrition values separate pending exact package identification; do not silently substitute either into the recipe nutrient catalog. The existing fail-closed allergy behavior remains required.
