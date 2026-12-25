# M2 current retailer card recheck · 13 December 2026

**Code/test SHA:** [`a08adb99af0fc53d4f98c7abbe29ff9660eaca6c`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/a08adb99af0fc53d4f98c7abbe29ff9660eaca6c)

## Source route and limits

The manual public-page workflow [#49101461850](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49101461850) passed its offline identity and fail-closed tests, then received `HTTPError` for all three exact rice URLs and all three supplier-card URLs. A local read-only rerun also received `HTTPError` for all six pages. These failures are not product evidence.

An alternate Exa clean-page extraction read the three official VkusVill pages on 13 December 2026. Text snapshots and SHA-256 values are retained under [`evidence/m2-vkusvill-exa-20261213/`](evidence/m2-vkusvill-exa-20261213/). They preserve provider-transformed page text, not raw HTML, package photography, or the physical producer selected for a shopper.

## Observed public-card data

| Product card | Current public-page observation | Remaining uncertainty |
|---|---|---|
| [Oats #1248](https://vkusvill.ru/goods/gerkules-ovsyanye-khlopya-1248/) | Three producers publish different nutrient values. The listed facilities all use gluten-containing cereals; the Endaksi variant also lists nuts. | The store card does not identify which supplier is in the actual package. Package label and exact-lot trace status remain unknown. |
| [Eggs #15544](https://vkusvill.ru/goods/yaytso-kurinoe-s1-15544/) | The card lists seven poultry suppliers, a 10-piece pack and 55–64.9 g gross shell-in weight per egg. Six suppliers list 157.1 kcal/100 g (P 12.7/F 11.5/C 0.7); Sinyavinskaya lists 135.7 kcal (P 11.2/F 9.3/C 1.8). The composition section names egg for all seven suppliers. | The allergen panel lists eggs for six suppliers and omits Sinyavinskaya; it gives no complete cross-contact evidence. The actual supplier and edible grams per egg are unknown. No piece-to-recipe conversion is approved. |
| [Buckwheat #17699](https://vkusvill.ru/goods/krupa-grechnevaya-yadritsa-17699/) | Four suppliers publish two nutrient profiles (335.4 and 346.5 kcal/100 g). All four list facilities using gluten-containing cereals. | The store card does not identify the supplier in the actual package. This does not certify the physical package or establish trace-free status. |

The publicly shown page price was not imported into the week's cost evidence: it is not an address-specific quote or proof of local stock. These listings do not clear any exact-SKU allergy claim. For a strict allergy profile, the product/package state remains **UNKNOWN** and the existing fail-closed behavior stays in place.

## Code and verification

- The manifest now records all seven current egg suppliers, the current buckwheat trace disclosures, source capture paths and SHA-256 checksums. Egg ingredients are kept separate from undisclosed facility traces.
- The verifier checks the saved source snapshots against the exact manifest, validates each supplier's published nutrition and trace row, and requires egg composition for every listed poultry supplier. It handles VkusVill text where the trace section has no visible heading and the composition writes “яйца” rather than “яйцо”.
- The Android risk registry now reflects the 13 December public-card observation. It continues to block generic nutrition from these multi-supplier offers.
- Local checks: Python **250/250**, `audit_m0.py` PASS, `audit_no_runtime_ai.py` PASS, source-snapshot verifier PASS, `git diff --check` PASS.
- Exact-SHA Android CI [#49103353438](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49103353438) completed successfully: static/JVM, debug APK, **135/135 Android UI tests**, and **31/31 M5 emulator force-stop/cold-relaunch steps**. M5 evidence [#16671888968](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49103353438/artifacts/16671888968), ZIP SHA-256 `50c777678d2d0834c88d50f9712da59e1b7d0fc284e6c2c63703cbc2de2e2828`; UI screenshots [#16671879049](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49103353438/artifacts/16671879049), ZIP SHA-256 `0462f4b9cac8e157ebc773797c2befdd183fd8ec0e679a41f25c0a6dee752e95`. These are emulator results, not physical-device evidence. M4 PR gate [#49103353397](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49103353397) passed offline checks; current public reads were skipped by its PR guard. M6 update/profile-restore [#49103353387](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49103353387) passed on an emulator; artifact [#16672037029](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/49103353387/artifacts/16672037029) is unsigned and non-installable.

## Decision and next step

This source update corrects the current public listing and makes the evidence checker reproduce those observations. It does **not** close M2. No exact package photo/label or selected physical producer was available, and no new whole-dish yield or nutrition data was established. Keep recipe expansion paused and the allergy/trace gate open. The next product work continues the integrated shopping flow; user-entered chickpea-can pricing must label the purchased can count and the separately declared drained mass clearly, without treating it as retailer evidence or approving other gram conversions.
