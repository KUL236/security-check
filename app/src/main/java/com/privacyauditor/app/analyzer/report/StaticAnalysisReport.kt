package com.privacyauditor.app.analyzer.report

import com.privacyauditor.app.analyzer.certificates.CertificateInfo
import com.privacyauditor.app.analyzer.dex.DexInfo
import com.privacyauditor.app.analyzer.libraries.LibraryInfo
import com.privacyauditor.app.analyzer.manifest.ManifestInfo
import com.privacyauditor.app.analyzer.signatures.SdkMatch

data class StaticAnalysisReport(
    val packageName: String,
    val appName: String?,
    val versionName: String?,
    val versionCode: Long?,
    val completenessStatus: CompletenessStatus,
    val manifestInfo: ManifestInfo?,
    val dexInfo: DexInfo?,
    val libraryInfo: LibraryInfo?,
    val certificateInfo: CertificateInfo?,
    val detectedSdks: List<SdkMatch> = emptyList(),
    val analysisTimestamp: Long = System.currentTimeMillis(),
    val errors: List<String> = emptyList()
)
