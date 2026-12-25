# M2 source screen · grilled zucchini component yield · 7 December 2026

## Candidate source

Lisciani et al., “Effects of Household Cooking on Mineral Composition and Retention in Widespread Italian Vegetables,” *Nutrients* 2025;17(3):423, [doi:10.3390/nu17030423](https://doi.org/10.3390/nu17030423), [full text at PubMed Central](https://pmc.ncbi.nlm.nih.gov/articles/PMC11820475/). Table 1 reports the post-cooking/pre-cooking weight ratio for two separately tested zucchini varieties:

| Variety | Preparation | Cooking method | Mean time | Mean cooked/raw ratio |
|---|---|---|---:|---:|
| Romanesche zucchini | Unpeeled longitudinal slices | Grilled in a non-stick stone-base pan | 16 ± 5.7 min | 0.4 ± 0.05 |
| Dark green zucchini | Longitudinal slices (the methods say zucchini was not peeled) | Grilled in a non-stick stone-base pan | 20 ± 0.7 min | 0.5 ± 0.09 |

The paper says the table values are means ± standard deviations. The samples were weighed after cooling to room temperature. Those deviations describe the study samples; they are not FoodPlan batch ranges.

The captured Table 1 fact and source metadata are pinned in [the evidence JSON](evidence/m2-grilled-zucchini-yield-candidate-20261207.json). The retrieved PMC XML was 288,713 bytes with SHA-256 `2e9ca2eb2678a6b6f2c03802b827036b433a731713504bc086cb916f30b1fdc4`. The normalized fact excerpt SHA-256 is `76dec80d19999f2ee0f75ce9fd0dc5dd35a5c0e394ac127c3d2c1d67daf3188a`.

## Applicability decision

`cur_beef_zucchini_rice` has 210 g of raw skin-on zucchini, FoodData Central 169291. The authored method cuts the zucchini into approximately 1 cm longitudinal slices and cooks it on a medium-heat electric grill for about 2–3 minutes per side (about 4–6 minutes total), until soft with grill marks.

The source is relevant as a grilled-zucchini candidate, but it does not support transferring either ratio to this recipe:

- Its measured mean times are 16 and 20 minutes, versus FoodPlan's roughly 4–6 minutes.
- It uses a non-stick pan with a stone base, while FoodPlan uses an electric grill.
- FoodData Central 169291 does not identify a zucchini variety; the source has distinct ratios for Romanesche and dark green zucchini. There is no evidence to choose or average them for FoodPlan.

**Decision: no numeric yield factor applied.** The cooked zucchini-component mass stays **UNKNOWN**. The recipe's raw K/P/F/C basis is unchanged. Whole-dish finished yield, cooked K/P/F/C and nutrient retention also remain UNKNOWN. No physical trial or product-label clearance is claimed; overall M2 remains OPEN.

## Regression

`m2_grilled_zucchini_yield_source_check.py` checks the pinned source facts and fails if a factor or cooked mass is transferred despite the method and variety mismatches. Its unit tests cover changed observations, unsupported factor transfer, and removal of the applicability caveats. The Kotlin regression also keeps the recipe's zucchini estimate and full-dish yield UNKNOWN.
