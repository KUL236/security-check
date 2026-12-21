package com.privacyauditor.app.data.local.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "privacy_reports",
    indices = [Index("packageName"), Index("sessionId")]
)
data class PrivacyReportEntity(
    @PrimaryKey(autoGenerate = true)
    val reportId: Long = 0L,
    val packageName: String,
    val sessionId: Long,
    val generatedAt: Long,
    val overallRiskLevel: String, // LOW, MEDIUM, HIGH, CRITICAL
    val summary: String,
    val aiAnalysisJson: String?,
    val recommendationsJson: String?
)
