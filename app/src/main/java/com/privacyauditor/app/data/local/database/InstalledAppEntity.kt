package com.privacyauditor.app.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "installed_apps")
data class InstalledAppEntity(
    @PrimaryKey
    val packageName: String,
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val installTime: Long,
    val updateTime: Long,
    val sourceDir: String,
    val publicSourceDir: String? = null,
    val splitNames: String? = null,
    val splitSourceDirs: String? = null,
    val isSystemApp: Boolean,
    val iconUri: String?,
    val riskScore: Float,
    val lastScannedTimestamp: Long
)
