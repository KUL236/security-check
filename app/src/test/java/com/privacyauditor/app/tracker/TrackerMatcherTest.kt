package com.privacyauditor.app.tracker

import com.privacyauditor.app.analyzer.report.CompletenessStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackerMatcherTest {

    @Test
    fun testTrackerMatcherMatchesNamespaceAndClass() {
        val matcher = TrackerMatcher(ExodusDataSource.trackers)

        val namespaces = setOf("com.google.android.gms.ads", "com.google.firebase.analytics")
        val classes = setOf("Lcom/google/android/gms/ads/AdView;")
        val libraries = emptySet<String>()

        val matches = matcher.match(namespaces, classes, libraries)

        assertTrue(matches.any { it.trackerId == "google_admob" })
        assertTrue(matches.any { it.trackerId == "firebase_analytics" })

        val admobMatch = matches.first { it.trackerId == "google_admob" }
        assertEquals("Advertising", admobMatch.category)
        assertEquals(CompletenessStatus.COMPLETE, admobMatch.completenessStatus)
        assertTrue(admobMatch.confidence >= 0.85f)
    }

    @Test
    fun testExodusDataSourceMetadata() {
        val trackers = ExodusDataSource.trackers
        assertTrue(trackers.isNotEmpty())
        val admob = trackers.first { it.trackerId == "google_admob" }
        assertEquals("Google Mobile Ads (AdMob)", admob.name)
        assertEquals("Advertising", admob.category)
        assertEquals("2025.1", ExodusDataSource.datasetVersion)
    }
}
