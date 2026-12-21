package com.privacyauditor.app.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_sessions")
data class ScanSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val sessionId: Long = 0L,
    val startTime: Long,
    val endTime: Long,
    val totalAppsScanned: Int,
    val totalRisksFound: Int,
    val status: String // COMPLETED, FAILED, IN_PROGRESS
)
