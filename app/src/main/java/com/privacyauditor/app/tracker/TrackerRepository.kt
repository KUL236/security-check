package com.privacyauditor.app.tracker

import com.privacyauditor.app.data.local.dao.TrackerDao
import com.privacyauditor.app.data.local.database.TrackerEntity
import com.privacyauditor.app.data.local.database.TrackerMatchEntity
import kotlinx.coroutines.flow.Flow

class TrackerRepository(private val trackerDao: TrackerDao) {

    fun getAllTrackers(): Flow<List<TrackerEntity>> {
        return trackerDao.getAllTrackers()
    }

    suspend fun getTrackerById(trackerId: String): TrackerEntity? {
        return trackerDao.getTrackerById(trackerId)
    }

    suspend fun insertTracker(tracker: TrackerEntity) {
        trackerDao.insertTracker(tracker)
    }

    suspend fun insertTrackers(trackers: List<TrackerEntity>) {
        trackerDao.insertTrackers(trackers)
    }

    fun getMatchesForApp(packageName: String): Flow<List<TrackerMatchEntity>> {
        return trackerDao.getMatchesForApp(packageName)
    }

    suspend fun saveMatchesForApp(packageName: String, matches: List<TrackerMatchEntity>) {
        trackerDao.deleteMatchesForApp(packageName)
        if (matches.isNotEmpty()) {
            trackerDao.insertTrackerMatches(matches)
        }
    }

    suspend fun clearMatchesForApp(packageName: String) {
        trackerDao.deleteMatchesForApp(packageName)
    }

    fun getAppsWithTracker(trackerId: String): Flow<List<TrackerMatchEntity>> {
        return trackerDao.getAppsWithTracker(trackerId)
    }
}
