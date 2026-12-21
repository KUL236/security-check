package com.privacyauditor.app.analyzer.signatures

data class SdkDefinition(
    val name: String,
    val category: String,
    val packageNames: List<String>,
    val libraryNames: List<String> = emptyList(),
    val classPatterns: List<String> = emptyList()
)

data class SdkMatch(
    val sdkName: String,
    val category: String,
    val matchedBy: String
)
