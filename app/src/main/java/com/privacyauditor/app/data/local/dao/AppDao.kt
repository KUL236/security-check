package com.privacyauditor.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.privacyauditor.app.data.local.database.ApkComponentEntity
import com.privacyauditor.app.data.local.database.ApkExtractionEntity
import com.privacyauditor.app.data.local.database.InstalledAppEntity
import com.privacyauditor.app.data.local.database.PermissionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    @Query("SELECT * FROM installed_apps")
    fun getAllApps(): Flow<List<InstalledAppEntity>>

    @Query("SELECT * FROM installed_apps WHERE packageName = :packageName")
    suspend fun getAppByPackageName(packageName: String): InstalledAppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: InstalledAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<InstalledAppEntity>)

    @Update
    suspend fun updateApp(app: InstalledAppEntity)

    @Delete
    suspend fun deleteApp(app: InstalledAppEntity)

    @Query("DELETE FROM installed_apps WHERE packageName = :packageName")
    suspend fun deleteAppByPackageName(packageName: String)

    @Query("SELECT * FROM permissions WHERE packageName = :packageName")
    fun getPermissionsForApp(packageName: String): Flow<List<PermissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPermissions(permissions: List<PermissionEntity>)

    @Query("DELETE FROM permissions WHERE packageName = :packageName")
    suspend fun deletePermissionsForApp(packageName: String)

    @Query("SELECT * FROM apk_components WHERE packageName = :packageName")
    fun getComponentsForApp(packageName: String): Flow<List<ApkComponentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComponents(components: List<ApkComponentEntity>)

    @Query("DELETE FROM apk_components WHERE packageName = :packageName")
    suspend fun deleteComponentsForApp(packageName: String)

    @Query("SELECT * FROM apk_extractions WHERE packageName = :packageName")
    fun getExtractionsForApp(packageName: String): Flow<List<ApkExtractionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtraction(extraction: ApkExtractionEntity)
}
