# M2 source screen · Magnit tofu article 1000237883 · 7 December 2026

## Retailer item and composition

The official Magnit page for [article 1000237883](https://magnit.ru/product/1000237883-syr_tofu_selskiy_dom_klassicheskiy_4_8_250g) identifies “Продукт пищевой соевый Тофу классический Сельский дом 4.8% 250г”, brand “Сельский Дом”, manufacturer “Едемский Сад”, and net mass 250 g. The page's composition field says: “Соевые бобы, вода питьевая, соль, уплотнитель — кальция хлорид, регулятор кислотности — ГДЛ. В упаковке допускается рассол”. It names soy as an ingredient.

The Magnit rendered page does not expose a GTIN or a package image; its digest covers only the retained rendered-text excerpt, **not** original HTML. A [community Open Food Facts record](https://world.openfoodfacts.org/product/4650190240036/) has a photographed ingredient-label image for GTIN `4650190240036`. I inspected the image itself: it shows the product name, 250 g net mass, manufacturer ООО «Едемский сад», the printed date `03.05.2021`, composition and nutrition. The 400 px image SHA-256 is `0071d9395a1a322f724c00f548776ce24b0a0c02448a0cd643160bc0df7879d0`; the saved API response SHA-256 is `864a56c497ea05025d05e07b18a0d23bc4183fb4d49e8b37e64c54b326ad6347` ([captured response](evidence/m2-magnit-tofu-openfoodfacts-api-20261207.json)). The [second retailer listing](https://vodovoz.ru/catalog/myagkiy/94933/) names the same 250 g “Тофу Сельский дом классический” and lists the same barcode; that seller also says packaging appearance can change.

This supports a historical package-to-GTIN match for the product listing. It does not establish that the 2021 label is still current or that the current Magnit pack uses unchanged packaging. No explicit precautionary trace statement is visible in the historical image, but that cannot establish the current package's trace status. Keep allergen clearance **UNKNOWN**; the ingredient list names soy.

## Nutrition reference mismatch

The Magnit card and historical package image both display 121 kcal, 14 g protein, 4.8 g fat and 5.3 g carbohydrate per 100 g. FoodPlan's generic USDA FDC 172448 tofu reference is 78 kcal, 9.04 g protein, 4.17 g fat and 2.85 g carbohydrate per 100 g. These records are not nutritionally interchangeable. The retailer data and historical image do not certify the app's generic tofu nutrient reference for this SKU.

The evidence record keeps the exact retailer article, captured excerpt digest, and previously retained price-page digest in [the JSON record](evidence/m2-magnit-tofu-sku-label-screen-20261207.json). Its source boundaries and fail-closed checks are reproducible with `tools/m2_magnit_tofu_sku_label_screen.py` and the associated unittest file. The digest scope is deliberately limited to the saved rendered excerpt.

## Decision

**Historical package/GTIN match is corroborated; current trace status and allergy clearance remain UNKNOWN.** The package was not physically inspected; the image is a community-contributed 2021 photo. The current Magnit page has no GTIN, and the second seller warns its packaging may change. The observed product's nutrition values differ from the app's generic tofu reference. No recipe is promoted to independently accepted status, and overall M2 remains OPEN. The offline source audit and eight focused tests are in `tools/m2_magnit_tofu_sku_label_screen.py` and `tools/test_m2_magnit_tofu_sku_label_screen.py`.
