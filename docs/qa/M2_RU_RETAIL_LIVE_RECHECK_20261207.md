# M2 · live Russian retailer page recheck · 7 December 2026

Exact source/test commit: [`bc7d39a8bc96aa10982a478531a47b721e6a4375`](https://github.com/xxiamadelxx-blip/foodplan-ai/commit/bc7d39a8bc96aa10982a478531a47b721e6a4375).

The manual public-page workflow [#47801006553](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47801006553) completed with a fail-closed result. Offline identity and negative-safety tests passed. The public page itself did not satisfy the evidence contract:

- The rice workflow verified **1/3** retailer cards. Rice SKU `54096` matched its declared product page, but the run verified no exact package label, allergen-trace label, local price, stock, or equivalence to the USDA reference. Rice SKU `56104` failed its declared composition check; SKU `56070` returned a transport/request error.
- The independent supplier-variant workflow verified **2/3** public pages. Oats SKU `1248` and buckwheat SKU `17699` confirmed that multiple suppliers may appear without identifying the physical supplier selected for a purchase. Egg SKU `15544` did not expose the expected supplier `Роскар` in its public nutrition section. No package label or recipe yield was verified.
- The two evidence artifacts are [retailer public pages #16052010752](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47801006553/artifacts/16052010752) and [supplier variants #16051088503](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47801006553/artifacts/16051088503). The checked copies are retained in [`evidence/m2-live-retail-20261207-bc7d39a8/`](evidence/m2-live-retail-20261207-bc7d39a8/) and [`evidence/m2-live-supplier-variants-20261207-bc7d39a8/`](evidence/m2-live-supplier-variants-20261207-bc7d39a8/).

This observation does not establish that any product is unsafe; it establishes that the public page did not provide the exact physical-package evidence needed to clear the label gate. Keep M2 open. Do not treat `UNKNOWN` as allergen approval, and do not repeat unchanged live requests absent a relevant source or code change.
