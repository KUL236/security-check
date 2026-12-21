package com.privacyauditor.app.tracker

import com.privacyauditor.app.data.local.database.TrackerEntity

data class TrackerMetadata(
    val trackerId: String,
    val name: String,
    val category: String,
    val company: String? = null,
    val description: String? = null,
    val website: String? = null,
    val codeSignatures: List<String> = emptyList(),
    val networkSignatures: List<String> = emptyList(),
    val sourceUrl: String? = "https://exodus-privacy.eu.org",
    val datasetVersion: String = "2025.1",
    val licenseAttribution: String = "Exodus Privacy Dataset (CC-BY-SA 4.0)"
)

fun TrackerMetadata.toEntity(): TrackerEntity {
    return TrackerEntity(
        trackerId = trackerId,
        trackerName = name,
        category = category,
        company = company,
        description = description,
        website = website,
        codeSignatures = codeSignatures.joinToString(","),
        networkSignatures = networkSignatures.joinToString(","),
        sourceUrl = sourceUrl,
        datasetVersion = datasetVersion,
        licenseAttribution = licenseAttribution
    )
}

fun TrackerEntity.toMetadata(): TrackerMetadata {
    return TrackerMetadata(
        trackerId = trackerId,
        name = trackerName,
        category = category,
        company = company,
        description = description,
        website = website,
        codeSignatures = codeSignatures?.split(",")?.filter { it.isNotBlank() } ?: emptyList(),
        networkSignatures = networkSignatures?.split(",")?.filter { it.isNotBlank() } ?: emptyList(),
        sourceUrl = sourceUrl,
        datasetVersion = datasetVersion ?: "2025.1",
        licenseAttribution = licenseAttribution ?: "Exodus Privacy Dataset (CC-BY-SA 4.0)"
    )
}
