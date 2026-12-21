package com.privacyauditor.app.data.local.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "permissions",
    indices = [Index("packageName")]
)
data class PermissionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val packageName: String,
    val permissionName: String,
    val isGranted: Boolean,
    val protectionLevel: String?,
    val description: String?
)
