package com.privacyauditor.app.data.local.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tracker_matches",
    indices = [Index("packageName"), Index("trackerId")]
)
data class TrackerMatchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val packageName: String,
    val trackerId: String,
    val detectedIn: String, // e.g. "classes.dex", "lib/armeabi-v7a/libtracker.so"
    val confidence: Float
)
