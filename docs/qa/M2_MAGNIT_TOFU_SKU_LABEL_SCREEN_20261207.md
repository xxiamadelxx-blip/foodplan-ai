# M2 source screen · Magnit tofu article 1000237883 · 7 December 2026

## Retailer item and composition

The official Magnit page for [article 1000237883](https://magnit.ru/product/1000237883-syr_tofu_selskiy_dom_klassicheskiy_4_8_250g) identifies “Продукт пищевой соевый Тофу классический Сельский дом 4.8% 250г”, brand “Сельский Дом”, manufacturer “Едемский Сад”, and net mass 250 g. The page's composition field says: “Соевые бобы, вода питьевая, соль, уплотнитель — кальция хлорид, регулятор кислотности — ГДЛ. В упаковке допускается рассол”. It names soy as an ingredient.

The rendered page text does not expose a GTIN, a back-of-package image, or a precautionary trace statement. The captured SHA-256 is for the retained rendered-text excerpt only, **not** the original HTML response. This source records retailer-published composition for its article, not an inspected physical package label. Keep allergen status **UNKNOWN** for label clearance; the page explicitly names soy, and absence of a trace statement is not evidence that traces are absent.

## Nutrition reference mismatch

The retailer card displays 121 kcal, 14 g protein, 4.8 g fat and 5.3 g carbohydrate per 100 g. FoodPlan's generic USDA FDC 172448 tofu reference is 78 kcal, 9.04 g protein, 4.17 g fat and 2.85 g carbohydrate per 100 g. These records are not nutritionally interchangeable. The retailer page can support this article's product details; it does not certify the app's generic tofu nutrient reference for this SKU.

The evidence record keeps the exact retailer article, captured excerpt digest, and previously retained price-page digest in [the JSON record](evidence/m2-magnit-tofu-sku-label-screen-20261207.json). Its source boundaries and fail-closed checks are reproducible with `tools/m2_magnit_tofu_sku_label_screen.py` and the associated unittest file. The digest scope is deliberately limited to the saved rendered excerpt.

## Decision

**Partial composition evidence only; traces and allergy clearance remain UNKNOWN.** No GTIN link or physical package label was inspected, so this screen does not approve allergen safety. The observed product's nutrition values differ from the app's generic tofu reference. No recipe is promoted to independently accepted status, and overall M2 remains OPEN.
