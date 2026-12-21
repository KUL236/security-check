package com.privacyauditor.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.privacyauditor.app.data.local.database.PrivacyReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {

    @Query("SELECT * FROM privacy_reports")
    fun getAllReports(): Flow<List<PrivacyReportEntity>>

    @Query("SELECT * FROM privacy_reports WHERE reportId = :reportId")
    suspend fun getReportById(reportId: Long): PrivacyReportEntity?

    @Query("SELECT * FROM privacy_reports WHERE packageName = :packageName")
    fun getReportsForApp(packageName: String): Flow<List<PrivacyReportEntity>>

    @Query("SELECT * FROM privacy_reports WHERE sessionId = :sessionId")
    fun getReportsForSession(sessionId: Long): Flow<List<PrivacyReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: PrivacyReportEntity): Long

    @Update
    suspend fun updateReport(report: PrivacyReportEntity)

    @Delete
    suspend fun deleteReport(report: PrivacyReportEntity)
}
