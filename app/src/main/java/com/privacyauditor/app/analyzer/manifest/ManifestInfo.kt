package com.privacyauditor.app.analyzer.manifest

data class ManifestInfo(
    val packageName: String,
    val versionName: String?,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val compileSdk: Int?,
    val permissions: List<String>,
    val activities: List<ComponentDetails>,
    val services: List<ComponentDetails>,
    val receivers: List<ComponentDetails>,
    val providers: List<ComponentDetails>,
    val exportedComponentsCount: Int
)

data class ComponentDetails(
    val name: String,
    val exported: Boolean,
    val permission: String?,
    val intentFilters: List<IntentFilterDetails>
)

data class IntentFilterDetails(
    val actions: List<String>,
    val categories: List<String>,
    val dataSchemes: List<String>
)
