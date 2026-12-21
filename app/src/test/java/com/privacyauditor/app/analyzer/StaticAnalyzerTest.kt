package com.privacyauditor.app.analyzer

import com.privacyauditor.app.analyzer.report.CompletenessStatus
import com.privacyauditor.app.analyzer.signatures.SdkSignatureMatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StaticAnalyzerTest {

    @Test
    fun testSdkSignatureMatching() {
        val namespaces = setOf("com.google.android.gms.ads.identifier", "com.google.firebase.analytics")
        val classes = emptySet<String>()
        val libraries = setOf("libcrashlytics.so")

        val matches = SdkSignatureMatcher.matchSdks(namespaces, classes, libraries)
        assertTrue(matches.any { it.sdkName.contains("AdMob") || it.sdkName.contains("Google Mobile Ads") })
        assertTrue(matches.any { it.sdkName.contains("Firebase Analytics") })
        assertTrue(matches.any { it.sdkName.contains("Crashlytics") })
    }

    @Test
    fun testCompletenessStatusEnum() {
        assertEquals(4, CompletenessStatus.entries.size)
        assertNotNull(CompletenessStatus.COMPLETE)
        assertNotNull(CompletenessStatus.PARTIAL)
        assertNotNull(CompletenessStatus.UNAVAILABLE)
        assertNotNull(CompletenessStatus.NOT_CHECKED)
    }
}
