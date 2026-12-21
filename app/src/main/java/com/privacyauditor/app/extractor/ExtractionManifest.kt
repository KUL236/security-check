package com.privacyauditor.app.extractor

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ExtractionManifest(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val extractedAt: Long,
    val components: List<ManifestComponentEntry>,
    val totalSizeBytes: Long,
    val analysisStatus: String, // "SUCCESS", "PARTIAL", "FAILED"
    val errorDetails: String? = null
) {
    @JsonClass(generateAdapter = true)
    data class ManifestComponentEntry(
        val name: String,
        val type: String,
        val fileName: String,
        val sizeBytes: Long,
        val sha256Checksum: String?
    )
}
