package com.privacyauditor.app.data.local.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "apk_components",
    indices = [Index("packageName")]
)
data class ApkComponentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val packageName: String,
    val componentType: String, // ACTIVITY, SERVICE, RECEIVER, PROVIDER
    val componentName: String,
    val isExported: Boolean,
    val permission: String?
)
