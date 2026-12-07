# M2 · exact-SKU label source check: Magnit cottage cheese · 7 December 2026

## Result

The live Magnit product page was read for SKU **1000091079**, titled “Творог Коровка из Кореновки 5% 180г”. Its structured product record identifies brand “Коровка из Кореновки”, manufacturer “Кореновский МКК”, 5% fat, and 0.18 kg net weight. The page's product photo is the front of the pack only. It does not expose the package composition panel or a precautionary trace statement.

The official manufacturer page for “Творог 5%” also specifies a 180 g pack and publishes the ingredients as “обезжиренное молоко, цельное молоко, с использованием закваски на основе молочнокислых микроорганизмов”. Its only product photograph is also the front of the pack. The producer page does not give a barcode/GTIN that binds its product record to Magnit's SKU 1000091079, and neither source provides the reverse package panel.

This corroborates a milk-containing 5% / 180 g product listing, but does **not** satisfy the exact-package composition-and-traces review. No `ProductLabelEvidence` is approved, and an allergy assessment for this SKU must remain `MISSING_OR_UNVERIFIED_LABEL`. This check does not assert that the package is safe for any allergy.

## Captured source facts

| Source | Exact record | Captured material |
|---|---|---|
| [Magnit public product page](https://magnit.ru/product/1000091079-korovka_iz_korenovki_tvorog_5_180g_fl_p_kmkk_12) | schema.org SKU `1000091079`, product title, brand, manufacturer, weight, fat, description | Decompressed response HTML SHA-256 `114a3250abe90424924f51cf4af27af6a766d4cf37a67021c69ddbb5449e112c`; product image SHA-256 `cd0a68956749330525c450d3675df799de7277dcf9811493fb7dee86905406a3` |
| [Official manufacturer product page](https://kizk.ru/catalog/molochnye-produkty/tvorog-tvorozhnye-syrki/tvorog-5-180-g/) | “Творог 5%”, net 180 g, composition and nutrition | Response HTML SHA-256 `3c1fb309f9745004eb50b1ba489d9af6f9533b1f2496a5a745ad187c9d06cf90`; product image SHA-256 `acf86f864359c3bfeeb5c3ed7aa56cd6d9b95c99ec98415544538df356edb8ca` |

The extracted page and image hashes, exact source URLs, checked attributes and review limits are saved in [the evidence record](evidence/m2-exact-sku-20261207/korovka_5_180_magnit.json). The two page reads and image downloads were performed on 7 December 2026 UTC; this was a Codex exact-source review, not an independent human label audit.

## Regression check

`AllergenLabelEvidenceTest.exactMagnitTvorogListingFrontPhotoDoesNotClearAnUnreviewedPackageLabel` pins the live listing URL, retailer SKU and front-image digest. It includes the published milk component but records `compositionAndTracesInspected=false`, and asserts the production evidence assessor returns `MISSING_OR_UNVERIFIED_LABEL` rather than a clear result. This is a fail-closed regression test, not a claim that the allergen gate passed.

## Remaining M2 work

- Obtain a reverse-side package image or authoritative exact-SKU label record with both ingredients and trace statements, including a defensible item/barcode mapping.
- Keep allergy plans fail-closed until the exact retail packages used by the plan have applicable label evidence.
- Continue separate cooked-component yield and prepared-nutrition evidence; this SKU check does not close any recipe gate.

**M2 remains OPEN.** No recipe was promoted to independently accepted status by this source check.
