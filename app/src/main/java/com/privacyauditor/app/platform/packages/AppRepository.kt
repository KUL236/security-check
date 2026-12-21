package com.privacyauditor.app.platform.packages

import android.content.Context
import com.privacyauditor.app.data.local.dao.AppDao
import com.privacyauditor.app.data.local.database.AppDatabase
import com.privacyauditor.app.data.local.database.InstalledAppEntity
import com.privacyauditor.app.data.local.database.PermissionEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AppRepository(
    private val appDao: AppDao,
    private val packageScanner: PackageScanner,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    constructor(context: Context) : this(
        appDao = AppDatabase.getDatabase(context).appDao(),
        packageScanner = PackageScanner(context)
    )

    val allStoredApps: Flow<List<InstalledAppEntity>> = appDao.getAllApps()

    suspend fun scanAndCacheApps(): Result<List<PackageScanner.ScannedApp>> = withContext(ioDispatcher) {
        try {
            val scannedList = packageScanner.scanApps()
            val timestamp = System.currentTimeMillis()

            val appEntities = mutableListOf<InstalledAppEntity>()
            val permissionEntities = mutableListOf<PermissionEntity>()

            for (scanned in scannedList) {
                val dangerousCount = scanned.permissions.count { it.isGranted && it.protectionLevel.contains("dangerous") }
                val riskScore = (dangerousCount * 5.0f).coerceIn(0.0f, 100.0f)

                appEntities.add(
                    InstalledAppEntity(
                        packageName = scanned.packageName,
                        appName = scanned.appName,
                        versionName = scanned.versionName,
                        versionCode = scanned.versionCode,
                        installTime = scanned.installTime,
                        updateTime = scanned.updateTime,
                        sourceDir = scanned.sourceDir,
                        publicSourceDir = scanned.publicSourceDir,
                        splitNames = scanned.splitNames?.joinToString(","),
                        splitSourceDirs = scanned.splitSourceDirs?.joinToString(","),
                        isSystemApp = scanned.isSystemApp,
                        iconUri = scanned.iconUri,
                        riskScore = riskScore,
                        lastScannedTimestamp = timestamp
                    )
                )

                for (perm in scanned.permissions) {
                    permissionEntities.add(
                        PermissionEntity(
                            packageName = scanned.packageName,
                            permissionName = perm.permissionName,
                            isGranted = perm.isGranted,
                            protectionLevel = perm.protectionLevel,
                            description = perm.description
                        )
                    )
                }
            }

            appDao.insertApps(appEntities)
            for (app in appEntities) {
                appDao.deletePermissionsForApp(app.packageName)
            }
            appDao.insertPermissions(permissionEntities)

            Result.success(scannedList)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAppByPackageName(packageName: String): InstalledAppEntity? = withContext(ioDispatcher) {
        appDao.getAppByPackageName(packageName)
    }

    fun getPermissionsForApp(packageName: String): Flow<List<PermissionEntity>> {
        return appDao.getPermissionsForApp(packageName)
    }
}
