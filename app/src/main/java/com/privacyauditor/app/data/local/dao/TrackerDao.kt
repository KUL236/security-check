package com.privacyauditor.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.privacyauditor.app.data.local.database.TrackerEntity
import com.privacyauditor.app.data.local.database.TrackerMatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackerDao {

    @Query("SELECT * FROM trackers")
    fun getAllTrackers(): Flow<List<TrackerEntity>>

    @Query("SELECT * FROM trackers WHERE trackerId = :trackerId")
    suspend fun getTrackerById(trackerId: String): TrackerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracker(tracker: TrackerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrackers(trackers: List<TrackerEntity>)

    @Query("SELECT * FROM tracker_matches WHERE packageName = :packageName")
    fun getMatchesForApp(packageName: String): Flow<List<TrackerMatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrackerMatch(match: TrackerMatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrackerMatches(matches: List<TrackerMatchEntity>)

    @Query("DELETE FROM tracker_matches WHERE packageName = :packageName")
    suspend fun deleteMatchesForApp(packageName: String)

    @Query("SELECT * FROM tracker_matches WHERE trackerId = :trackerId")
    fun getAppsWithTracker(trackerId: String): Flow<List<TrackerMatchEntity>>
}
