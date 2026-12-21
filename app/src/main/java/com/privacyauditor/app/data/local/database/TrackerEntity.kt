package com.privacyauditor.app.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trackers")
data class TrackerEntity(
    @PrimaryKey
    val trackerId: String,
    val trackerName: String,
    val category: String, // Analytics, Advertising, Crash Reporting, etc.
    val company: String?,
    val description: String?,
    val website: String?,
    val codeSignatures: String?, // comma-separated code signatures / package namespaces
    val networkSignatures: String?, // comma-separated network domains
    val sourceUrl: String?,
    val datasetVersion: String?,
    val licenseAttribution: String?
)
