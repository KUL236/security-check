package com.privacyauditor.app.tracker

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TrackerDatasetManager(private val repository: TrackerRepository) {

    suspend fun initializeDataset() {
        val entities = ExodusDataSource.trackers.map { it.toEntity() }
        repository.insertTrackers(entities)
    }

    fun getAllTrackers(): Flow<List<TrackerMetadata>> {
        return repository.getAllTrackers().map { entities ->
            entities.map { it.toMetadata() }
        }
    }

    suspend fun getTracker(trackerId: String): TrackerMetadata? {
        return repository.getTrackerById(trackerId)?.toMetadata()
    }

    val datasetVersion: String
        get() = ExodusDataSource.datasetVersion

    val licenseAttribution: String
        get() = ExodusDataSource.licenseAttribution

    val sourceUrl: String
        get() = ExodusDataSource.sourceUrl
}
