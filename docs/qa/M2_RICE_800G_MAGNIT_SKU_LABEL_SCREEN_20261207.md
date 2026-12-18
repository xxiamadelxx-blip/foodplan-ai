# M2 source screen · Magnit long-grain rice 800 g · 7 December 2026

## Retailer item found

The official Magnit card identifies article 3152910005, the title “Рис длиннозерный 800г” and an 800 g pack. The current-week price capture is retained at [rice.json](evidence/m4-public-chain-20261207-661cd832/rice.json). That capture explicitly sets allergens_verified to false.

The card's visible characteristics say “Бренд: Различные бренды”. Its description is marketing text and does not provide a composition panel, GTIN, or a back-of-package image with trace warnings. The retailer article therefore does not identify a stable physical manufacturer SKU.

## Manufacturer cross-check

The official Magnit brand site previously indexed a 0.8 kg item titled “Рис длиннозерный 2 сорт”, but the exact page [currently returns HTTP 404](https://madebytander.com/catalog/krupy-i-sakhar/ris-dlinnozernyy-2-sort/). The accessible [1st grade 800 g page](https://madebytander.com/catalog/krupy-i-sakhar/magnit-ris-shlifovannyy-dlinnozernyy-1-sort-800g/) is a different grade and cannot be used to identify the 2nd grade retailer item.

The captured fields, excluded comparator, and evidence status are recorded in [the source-screen JSON](evidence/m2-magnit-rice-label-screen-20261207.json). No GTIN or package label was found for this retailer article.

## Decision

**BLOCKED: exact SKU package label unavailable.** Keep composition, trace disclosure, and allergen clearance UNKNOWN. Do not infer safety from the word “rice”, the retailer title, a variable-brand listing, or a different-grade product page. This is a price observation only; it does not add a label approval to M2. Overall M2 remains OPEN.
