# M2 source check · buckwheat component mass yield · 6 December 2026

## Primary source and measurement

Korzeniowska-Ginter, Renata; Kropidłowska, Justyna; Tkacz, Katarzyna. “Racjonalne przygotowanie żywności wymagającej obróbki termicznej” / “Rational Food Preparation That Needs Thermal Treatment.” *Roczniki Naukowe Stowarzyszenia Ekonomistów Rolnictwa i Agrobiznesu*, vol. XVIII, no. 6 (2016), pp. 94–98. [Full text PDF at AgEcon Search](https://ageconsearch.umn.edu/record/257642/files/18-6-Korzeniowska.pdf).

The paper’s loose-groat sample (`KL`) was whole roasted buckwheat of domestic origin. Methods (pp. 95–96) say 100 g of groats were added to 200 mL water after it boiled, gently boiled for 7–10 minutes, then rested off heat for 20 minutes until all water was absorbed. No salt was added. The experiment was repeated three times and results are means. Table 2 (p. 96) reports a mean cooked mass of **264.52 g** from 100 g dry groats and a mass yield of **2.65×**. The alternative perforated-sachet result (310.8 g / 3.11×) is a different method and is not used.

The downloaded PDF was checked on 2026-12-06; its local SHA-256 was `e53de011d0a43f73d44a67aeea922b03ab822491320ff341033291e75ea91215`. This checksum identifies the retrieved file bytes; it does not authenticate the publisher or the study.

## FoodPlan application and limits

`cur_pork_buckwheat` uses 80 g of dry roasted buckwheat (FDC 170685). Its documentary home method uses a separate 1½:1 water-to-groat **volume** ratio, a covered low simmer for 13–15 minutes, and a 10-minute covered rest. The study instead measures 200 mL water per 100 g groats, gently boils for 7–10 minutes, and rests for 20 minutes. These processes are not equivalent; no conversion between their volume and mass ratios is assumed. The published sample is a whole-roasted-groat category match, but its cultivar and retail lot are unspecified.

The code stores the paper’s rounded published mass-yield factor as an **approximate buckwheat-component estimate only**: 80 g × 2.65 = **212.0 g estimated cooked buckwheat**. It is not a measurement of the FoodPlan batch, FDC cultivar equivalence, or any retailer product.

Do not apply the factor to pork, mushrooms, or the rest of the dish. It does not establish finished recipe mass, cooked K/P/F/C, nutrient retention, or SKU equivalence. The recipe’s measured `cookedYieldGrams`, cooked-nutrition fields, and full-dish finished yield remain UNKNOWN. The earlier [Hęś et al. source check](M2_BUCKWHEAT_YIELD_SOURCE_CHECK_20261206.md) remains valid for that separate 2014 composition study, which did not report paired cooked mass; this 2016 paper is a distinct source with direct mass measurements.

## Regression coverage

- The factor is attached only to `buckwheat`, authored step 1, and the original published-method review for `cur_pork_buckwheat`.
- The calculator returns 212.0 g for the approximate grain component and no estimate for pork or for the complete dish.
- The audit leaves cooked nutrition, physical-trial evidence, SKU clearance, and the full-dish yield unknown.
- `M2BuckwheatMassYieldSource20261206Test` checks the captured fact hash, table locator, method mismatch, numeric factor, and component-only scope.

## Exact-source implementation check

The component-only factor is present on exact source/test SHA `cef835c5a71d9b07b848d5379cd0b8be28d22ad1`. Android CI [#47634374357](https://github.com/xxiamadelxx-blip/foodplan-ai/actions/runs/47634374357) passed the JVM suite, debug APK build, and Android instrumentation (81/81). The source regression and artifact are detailed in the [exact-SHA Gauntlet report](GAUNTLET_20261206_CEF835C.md). This implementation does not close full M2.
