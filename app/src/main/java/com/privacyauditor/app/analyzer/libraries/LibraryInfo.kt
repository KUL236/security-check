package com.privacyauditor.app.analyzer.libraries

data class LibraryInfo(
    val totalLibrariesCount: Int,
    val supportedArchitectures: Set<String>,
    val libraries: List<NativeLibraryDetails>
)

data class NativeLibraryDetails(
    val name: String,
    val path: String,
    val architecture: String,
    val sizeBytes: Long,
    val sha256: String
)
