package com.privacyauditor.app.extractor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.io.File

class ExtractorTest {

    @Test
    fun testSha256CalculatorWithDummyFile() {
        val tempFile = File.createTempFile("test_apk", ".apk")
        tempFile.writeText("test apk content")
        val sha256 = Sha256Calculator.calculateSha256(tempFile)
        assertNotNull(sha256)
        assertEquals(64, sha256?.length)
        tempFile.delete()
    }

    @Test
    fun testExtractionManifestSerialization() {
        val entry = ExtractionManifest.ManifestComponentEntry(
            name = "base",
            type = "BASE",
            fileName = "base.apk",
            sizeBytes = 1024L,
            sha256Checksum = "abcdef123456"
        )
        val manifest = ExtractionManifest(
            packageName = "com.test.app",
            appName = "Test App",
            versionName = "1.0",
            versionCode = 1L,
            extractedAt = System.currentTimeMillis(),
            components = listOf(entry),
            totalSizeBytes = 1024L,
            analysisStatus = "SUCCESS"
        )
        assertEquals("com.test.app", manifest.packageName)
        assertEquals(1, manifest.components.size)
        assertEquals("BASE", manifest.components[0].type)
    }
}
