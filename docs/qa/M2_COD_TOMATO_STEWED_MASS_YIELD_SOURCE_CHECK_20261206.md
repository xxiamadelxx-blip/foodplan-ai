# M2 source check · stewed cod component yield · 6 December 2026

## Published source row

Antal Bognár, *Tables on Weight Yield of Food and Retention Factors of Food Constituents for the Calculation of Nutrient Composition of Cooked Foods (Dishes)*, Federal Research Centre for Nutrition (2002), Table 13, PDF p. 24. The report is [hosted by FAO](https://www.fao.org/uploads/media/bognar_bfe-r-02-03.pdf). Downloaded PDF SHA-256: `0d7b7fbc2326b74ac67122f00abc949a1a594a17dbd7e0ec588f45f5f709e491`.

The row “Cod fillet, with sauce, stewed” (`FR m.Z`, method `c`) reports an edible-part yield factor of **1.60 ± 0.03** for the dish, with `n=2`. Its component rows separate this into **0.67 ± 0.03** for fish and **0.93 ± 0.02** for sauce. The code uses only the published fish-part factor 0.67; it does not transfer the total-dish factor.

Captured fact: “Bognár (2002), Table 13, PDF p. 24: Cod fillet, with sauce, stewed; raw state FR m.Z; cooking code c; edible-part yield of total dish 1.60 ± 0.03, n=2; fish component 0.67 ± 0.03; sauce component 0.93 ± 0.02. Legend: FR=fresh/raw; m.Z=prepared with ingredients from a common German recipe; c=stew, pressure stew or microwave stew.” Its SHA-256 is `dff991cd145b268a7e5ade9666c1ad016c6905bf9206f661f6a942f781f07f0d`. The digest protects this captured text, not the authenticity of the remote page or scientific validity of transferring a factor.

## FoodPlan applicability and scope

`cur_cod_tomato_pan` uses **210 g** raw edible Atlantic cod (USDA FDC 2684444). The recipe first stews zucchini, fresh tomatoes and onion, then places cod over that mixture and cooks it covered. Its fish type and covered-steaming/stewing sequence are close to Bognár's cod fillet with sauce, but the source's common German sauce is not FoodPlan's tomato-zucchini mixture. The study has only two observations and does not identify the same cod species, stock or cut. This supports a **limited approximate fish-component analogue**, not an exact batch prediction.

The component estimate is **210 g × 0.67 = 140.7 g** of stewed cod. The source's reported `±0.03` and `n=2` remain source-category statistics; they are not presented as a guaranteed interval for this recipe or a particular retail fillet. The factor is attached only to the cod component at authored step 4.

The factor does not estimate vegetables/sauce, whole-recipe finished mass, cooked kcal/protein/fat/carbohydrate, nutrient retention, physical cooking results, retail fish composition, or allergen labels/traces. `cookedYieldGrams`, recipe-level finished yield and cooked nutrition remain **UNKNOWN**. The existing raw-input macro arithmetic is unchanged; this does not add another recipe to the 150-method count or close overall M2.

## Regression coverage

`M2CodStewedMassYieldSource20261206Test` pins the source fact and hash, source locator, raw ingredient reference, recipe step, method scope and 140.7 g calculation. It confirms that the unrelated ingredients and full dish have no estimated cooked mass or cooked nutrition, and that physical-trial and SKU-label evidence remain absent.


## Exact verification

On source/test SHA `fa2141077b5f267d353c34d78e4d8d1b3f9caf38`, local Kotlin/domain passed **400/400** tests and Python unittest passed **148/148**. Android CI [#47705432851](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47705432851) passed static/JVM/APK and emulator jobs; the M2 documentary-method artifact [#16010713514](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47705432851/artifacts/16010713514) reports **150/150**, 0 pending and 0 invalid. Android UI instrumentation passed **83/83**; M5 force-stop/cold relaunch passed **8/8 on an emulator only** [#16011631558](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47705432851/artifacts/16011631558). These checks validate the implementation and report consistency; they do not expand the component-only source scope above or close overall M2.
