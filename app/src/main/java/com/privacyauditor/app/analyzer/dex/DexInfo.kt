package com.privacyauditor.app.analyzer.dex

data class DexInfo(
    val dexFilesCount: Int,
    val totalDexSizeBytes: Long,
    val dexFileEntries: List<DexFileEntry>,
    val packageNamespaces: Set<String>,
    val classSignaturesCount: Int
)

data class DexFileEntry(
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String?
)
