package com.foodplan.domain

import org.junit.Assert.*
import org.junit.Test

class AllergenLabelEvidenceTest {
    private val page="https://magnit.ru/product/example-sku"
    private val productSku="TEST-SKU-ONLY"
    private fun synthetic(
        url:String=page,
        sku:String=productSku,
        components:Set<DeclaredComponent> = emptySet(),
        traces:Set<DeclaredComponent> = emptySet(),
        timestamp:Long=100000L,
        inspected:Boolean=true
    ) = ProductLabelEvidence(
        productUrl=url,sku=sku,
        labelImageSource="https://example.org/test-label.jpg",
        labelSha256="a".repeat(64),reviewedBy="synthetic-test-reviewer",
        capturedAtEpochMs=timestamp,declaredComponents=components,
        possibleTraces=traces,compositionAndTracesInspected=inspected
    )

    @Test fun regulatedComponentListHasAll15CategoriesIncludingSpecialCases() {
        assertEquals(15,DeclaredComponent.entries.size)
        assertTrue(DeclaredComponent.ASPARTAME_PHENYLALANINE in DeclaredComponent.entries)
        assertTrue(DeclaredComponent.SULPHITES_OVER_THRESHOLD in DeclaredComponent.entries)
        assertTrue(DeclaredComponent.LUPIN in DeclaredComponent.entries)
        assertTrue(DeclaredComponent.MOLLUSCS in DeclaredComponent.entries)
    }

    @Test fun declaredIngredientAlwaysOverridesAnyPriceOrReviewScore() {
        val result=AllergenLabelEvidence.assess(page,productSku,setOf(DeclaredComponent.MILK),
            synthetic(components=setOf(DeclaredComponent.MILK)),110000L)
        assertEquals(LabelDisclosureStatus.DECLARED_IN_INGREDIENTS,result.status)
        assertEquals(setOf(DeclaredComponent.MILK),result.matched)
        assertFalse(result.medicallyCertifiedSafe)
    }

    @Test fun crossContactIsNotMistakenForNoAllergen() {
        val result=AllergenLabelEvidence.assess(page,productSku,setOf(DeclaredComponent.PEANUT),
            synthetic(traces=setOf(DeclaredComponent.PEANUT)),110000L)
        assertEquals(LabelDisclosureStatus.POSSIBLE_CROSS_CONTACT,result.status)
    }

    @Test fun missingOrWrongProductEvidenceNeverClearsARestriction() {
        val requested=setOf(DeclaredComponent.SESAME)
        val missing=AllergenLabelEvidence.assess(page,productSku,requested,null,110000L)
        val unrelated=AllergenLabelEvidence.assess(page,productSku,requested,
            synthetic(url="https://magnit.ru/product/another-sku"),110000L)
        val notInspected=AllergenLabelEvidence.assess(page,productSku,requested,
            synthetic(inspected=false),110000L)
        assertEquals(LabelDisclosureStatus.MISSING_OR_UNVERIFIED_LABEL,missing.status)
        assertEquals(missing.status,unrelated.status)
        assertEquals(missing.status,notInspected.status)
        val wrongSku=AllergenLabelEvidence.assess(page,productSku,requested,
            synthetic(sku="OTHER-ARTICLE"),110000L)
        val blankRequestedSku=AllergenLabelEvidence.assess(page,"",requested,
            synthetic(),110000L)
        assertEquals(missing.status,wrongSku.status)
        assertEquals(missing.status,blankRequestedSku.status)
    }

    @Test fun staleAndFutureEvidenceFailsClosed() {
        val now=AllergenLabelEvidence.MAX_LABEL_AGE_MS + 300000L
        assertEquals(LabelDisclosureStatus.MISSING_OR_UNVERIFIED_LABEL,
            AllergenLabelEvidence.assess(page,productSku,setOf(DeclaredComponent.EGGS),
                synthetic(timestamp=100000L),now).status)
        assertEquals(LabelDisclosureStatus.MISSING_OR_UNVERIFIED_LABEL,
            AllergenLabelEvidence.assess(page,productSku,setOf(DeclaredComponent.EGGS),
                synthetic(timestamp=now+1),now).status)
    }

    @Test fun noFlagInReviewedLabelIsNotAClaimOfMedicalSafety() {
        val result=AllergenLabelEvidence.assess(page,productSku,setOf(DeclaredComponent.SOY),
            synthetic(),110000L)
        assertEquals(LabelDisclosureStatus.NO_MATCHING_DECLARATION_ON_REVIEWED_LABEL,result.status)
        assertFalse(result.medicallyCertifiedSafe)
    }

    @Test fun exactMagnitTvorogListingFrontPhotoDoesNotClearAnUnreviewedPackageLabel() {
        // The live Magnit listing identifies SKU 1000091079 and its image is an exact
        // front-of-pack product photo. The manufacturer's matching 5% / 180 g page
        // declares milk in the ingredients, but neither source supplies the reverse
        // package panel or a trace statement. Keep the allergy assessment fail-closed.
        val productUrl =
            "https://magnit.ru/product/1000091079-korovka_iz_korenovki_tvorog_5_180g_fl_p_kmkk_12"
        val evidence = ProductLabelEvidence(
            productUrl = productUrl,
            sku = "1000091079",
            labelImageSource = "https://images-foodtech.magnit.ru/NfUAvOryR3zdLdrd6V_cMosSS45zmFg0jgD_MTlwz3Y/rs:fit:1600:1600/plain/s3://img-dostavka/catalog/uf/28d/28d97858d6cce72be6a61625d53ff01a/eb936135c9b33278b311f959af9bdee3.jpeg@webp",
            labelSha256 = "cd0a68956749330525c450d3675df799de7277dcf9811493fb7dee86905406a3",
            reviewedBy = "Codex exact-source review; not an independent human label audit",
            capturedAtEpochMs = 1796601600000L,
            declaredComponents = setOf(DeclaredComponent.MILK),
            possibleTraces = emptySet(),
            compositionAndTracesInspected = false
        )
        val result = AllergenLabelEvidence.assess(
            productUrl,
            "1000091079",
            setOf(DeclaredComponent.MILK, DeclaredComponent.SOY),
            evidence,
            1796601600000L
        )

        assertEquals(LabelDisclosureStatus.MISSING_OR_UNVERIFIED_LABEL, result.status)
        assertTrue(result.matched.isEmpty())
        assertFalse(result.medicallyCertifiedSafe)
    }

    @Test fun spoofedOrInsecureLabelUrlsNeverPassReview() {
        val badProductUrls=listOf(
            "https://magnit.ru@evil.test/product/example-sku",
            "https://magnit.ru/product/example-sku#old",
            "http://magnit.ru/product/example-sku",
            "https://magnit.ru:443/product/example-sku",
            "https://magnit.ru",
            " https://magnit.ru/product/example-sku"
        )
        for (url in badProductUrls) {
            val evidence=synthetic(url=url)
            val result=AllergenLabelEvidence.assess(url,productSku,
                setOf(DeclaredComponent.MILK),evidence,110000L)
            assertEquals(url,LabelDisclosureStatus.MISSING_OR_UNVERIFIED_LABEL,
                result.status)
        }
        val badImageUrls=listOf(
            "https://trusted.ru@evil.test/label.jpg",
            "https://example.org/label.jpg#replaced",
            "http://example.org/label.jpg",
            "https://example.org",
            "https://example.org:443/label.jpg"
        )
        for (url in badImageUrls) {
            val evidence=synthetic().copy(labelImageSource=url)
            val result=AllergenLabelEvidence.assess(page,productSku,
                setOf(DeclaredComponent.MILK),evidence,110000L)
            assertEquals(url,LabelDisclosureStatus.MISSING_OR_UNVERIFIED_LABEL,
                result.status)
        }
    }

}
