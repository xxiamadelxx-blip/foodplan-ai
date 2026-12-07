# M2 · exact-SKU label source check: Magnit cottage cheese · 7 December 2026

## Result

The live Magnit product page was read for SKU **1000091079**, titled “Творог Коровка из Кореновки 5% 180г”. Its structured product record identifies brand “Коровка из Кореновки”, manufacturer “Кореновский МКК”, 5% fat, and 0.18 kg net weight. The page's product photo is the front of the pack only. It does not expose the package composition panel or a precautionary trace statement.

The official manufacturer page for “Творог 5%” also specifies a 180 g pack and publishes the ingredients as “обезжиренное молоко, цельное молоко, с использованием закваски на основе молочнокислых микроорганизмов”. Its only product photograph is also the front of the pack. The producer page does not give a barcode/GTIN that binds its product record to Magnit's SKU 1000091079, and neither source provides the reverse package panel.

An additional Roskachestvo 2024 product card for this 5% / 180 g brand variant lists manufacturer ЗАО «Кореновский молочно-консервный комбинат», ingredients matching the manufacturer's published list, and EAN **4602358004653**. The card strengthens product-variant identity, but Magnit's own listing still does not expose that EAN. The retrieved page and its image do not provide a current exact-package reverse panel or a precautionary trace statement.

The evidence now corroborates the marketed product variant and its milk-containing ingredients, but does **not** satisfy the exact Magnit-SKU composition-and-traces review. The direct mapping of EAN 4602358004653 to retailer SKU 1000091079 remains unverified. No `ProductLabelEvidence` is approved, and an allergy assessment for this SKU must remain `MISSING_OR_UNVERIFIED_LABEL`. This check does not assert that the package is safe for any allergy.

## Captured source facts

| Source | Exact record | Captured material |
|---|---|---|
| [Magnit public product page](https://magnit.ru/product/1000091079-korovka_iz_korenovki_tvorog_5_180g_fl_p_kmkk_12) | schema.org SKU `1000091079`, product title, brand, manufacturer, weight, fat, description | Decompressed response HTML SHA-256 `114a3250abe90424924f51cf4af27af6a766d4cf37a67021c69ddbb5449e112c`; product image SHA-256 `cd0a68956749330525c450d3675df799de7277dcf9811493fb7dee86905406a3` |
| [Official manufacturer product page](https://kizk.ru/catalog/molochnye-produkty/tvorog-tvorozhnye-syrki/tvorog-5-180-g/) | “Творог 5%”, net 180 g, composition and nutrition | Response HTML SHA-256 `3c1fb309f9745004eb50b1ba489d9af6f9533b1f2496a5a745ad187c9d06cf90`; product image SHA-256 `acf86f864359c3bfeeb5c3ed7aa56cd6d9b95c99ec98415544538df356edb8ca` |
| [Roskachestvo product card](https://rskrf.ru/goods/tvorog-massovaya-dolya-zhira-5-korovka-iz-korenovki-/) | 2024 tested item: 5%, 180 g, manufacturer, ingredient list, EAN `4602358004653`; sample purchased at Auchan, Moscow | Extracted fact excerpt SHA-256 `b34aa7734bfe745f60c774953c9ffa4c0647c77d3b14fa158f4d05a270529858`; this is a digest of retained extracted text, **not** a raw-page digest or package-label image hash |

The extracted page and image hashes, exact source URLs, checked attributes and review limits are saved in [the evidence record](evidence/m2-exact-sku-20261207/korovka_5_180_magnit.json). The two original page reads and image downloads were performed on 7 December 2026 UTC; the additional Roskachestvo fact was captured as extracted page text on the same date, not as original response bytes. This was a Codex exact-source review, not an independent human label audit.

## Regression check

`AllergenLabelEvidenceTest.exactMagnitTvorogListingFrontPhotoDoesNotClearAnUnreviewedPackageLabel` pins the live listing URL, retailer SKU and front-image digest. It includes the published milk component but records `compositionAndTracesInspected=false`, and asserts the production evidence assessor returns `MISSING_OR_UNVERIFIED_LABEL` rather than a clear result. This is a fail-closed regression test, not a claim that the allergen gate passed.

## Remaining M2 work

- Obtain a current reverse-side package image or authoritative exact-SKU label record with precautionary trace statements, and directly bind the EAN to Magnit's SKU `1000091079`.
- Keep allergy plans fail-closed until the exact retail packages used by the plan have applicable label evidence.
- Continue separate cooked-component yield and prepared-nutrition evidence; this SKU check does not close any recipe gate.

**M2 remains OPEN.** No recipe was promoted to independently accepted status by this source check.

## Follow-up · exact EAN/manufacturer search · 07 December 2026

A targeted follow-up on the listed EAN `4602358004653` and the manufacturer's product record did not identify an authoritative source that simultaneously binds that EAN to Magnit SKU `1000091079` and supplies a current reverse-side composition plus precautionary trace statement. The existing manufacturer ingredient statement and Roskachestvo product card still corroborate the marketed variant only; they do not provide the missing exact-retailer mapping or reverse package panel. No new label evidence was accepted, and the allergy state remains `MISSING_OR_UNVERIFIED_LABEL`.

This follow-up is a documented blocker, not a further claim of label verification. Move to an independent milestone task until applicable exact-package evidence becomes available.
