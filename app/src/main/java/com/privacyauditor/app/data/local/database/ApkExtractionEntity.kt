package com.privacyauditor.app.data.local.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "apk_extractions",
    indices = [Index("packageName")]
)
data class ApkExtractionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val packageName: String,
    val apkPath: String,
    val extractedAt: Long,
    val fileSize: Long,
    val md5Checksum: String?,
    val sha256Checksum: String?
)
