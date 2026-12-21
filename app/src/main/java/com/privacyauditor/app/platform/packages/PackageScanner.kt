package com.privacyauditor.app.platform.packages

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.Log
import java.io.File
import java.io.FileOutputStream

class PackageScanner(private val context: Context) {

    data class ScannedApp(
        val packageName: String,
        val appName: String,
        val versionName: String,
        val versionCode: Long,
        val installTime: Long,
        val updateTime: Long,
        val sourceDir: String,
        val publicSourceDir: String?,
        val splitNames: List<String>?,
        val splitSourceDirs: List<String>?,
        val isSystemApp: Boolean,
        val iconUri: String?,
        val permissions: List<ScannedPermission>
    )

    data class ScannedPermission(
        val permissionName: String,
        val isGranted: Boolean,
        val protectionLevel: String,
        val description: String?
    )

    @SuppressLint("QueryPermissionsNeeded", "ObsoleteSdkInt")
    fun scanApps(): List<ScannedApp> {
        val pm = context.packageManager
        val packageMap = mutableMapOf<String, PackageInfo>()

        // 1. Primary approach: getInstalledPackages with GET_PERMISSIONS
        try {
            val flags = PackageManager.GET_PERMISSIONS or if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.MATCH_UNINSTALLED_PACKAGES
            } else {
                0
            }
            val packages = pm.getInstalledPackages(flags)
            for (pkg in packages) {
                val pkgName = pkg.packageName
                if (pkgName != null) {
                    packageMap[pkgName] = pkg
                }
            }
        } catch (e: Exception) {
            Log.w("PackageScanner", "getInstalledPackages failed or restricted: ${e.message}")
        }

        // 2. Fallback / supplementary approach: queryIntentActivities
        try {
            val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolveInfos = pm.queryIntentActivities(launcherIntent, 0)
            val flags = PackageManager.GET_PERMISSIONS
            for (resolveInfo in resolveInfos) {
                val pkgName = resolveInfo.activityInfo?.packageName
                if (pkgName != null && !packageMap.containsKey(pkgName)) {
                    try {
                        val pkgInfo = pm.getPackageInfo(pkgName, flags)
                        packageMap[pkgName] = pkgInfo
                    } catch (_: Exception) {
                        // ignore individual package lookup failure
                    }
                }
            }
        } catch (e: Exception) {
            Log.w("PackageScanner", "queryIntentActivities fallback failed: ${e.message}")
        }

        // Also ensure current package is included
        try {
            val selfPkg = context.packageName
            if (!packageMap.containsKey(selfPkg)) {
                val pkgInfo = pm.getPackageInfo(selfPkg, PackageManager.GET_PERMISSIONS)
                packageMap[selfPkg] = pkgInfo
            }
        } catch (e: Exception) {
            // ignore
        }

        val scannedApps = mutableListOf<ScannedApp>()
        val iconDir = File(context.cacheDir, "app_icons").apply { if (!exists()) mkdirs() }

        for ((_, pkgInfo) in packageMap) {
            val appInfo = pkgInfo.applicationInfo ?: continue
            val packageName = pkgInfo.packageName ?: continue

            val appName = try {
                pm.getApplicationLabel(appInfo).toString()
            } catch (e: Exception) {
                packageName
            }

            val versionName = pkgInfo.versionName ?: ""
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }

            val installTime = pkgInfo.firstInstallTime
            val updateTime = pkgInfo.lastUpdateTime
            val sourceDir = appInfo.sourceDir ?: ""
            val publicSourceDir = appInfo.publicSourceDir

            val splitNames = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                appInfo.splitNames?.toList()
            } else {
                null
            }

            val splitSourceDirs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                appInfo.splitSourceDirs?.toList()
            } else {
                null
            }

            val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                    (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

            // Save icon
            val iconUri = saveAppIcon(pm, appInfo, packageName, iconDir)

            // Parse permissions
            val permissions = mutableListOf<ScannedPermission>()
            val reqPerms = pkgInfo.requestedPermissions
            val reqFlags = pkgInfo.requestedPermissionsFlags

            if (reqPerms != null) {
                for (i in reqPerms.indices) {
                    val permName = reqPerms[i] ?: continue
                    val isGranted = if (reqFlags != null && i < reqFlags.size) {
                        (reqFlags[i] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
                    } else {
                        false
                    }

                    var protectionLevel = "normal"
                    var description: String? = null
                    try {
                        val permInfo = pm.getPermissionInfo(permName, 0)
                        protectionLevel = getProtectionLevelString(permInfo.protectionLevel)
                        description = permInfo.loadDescription(pm)?.toString()
                    } catch (e: Exception) {
                        // Custom or unknown permission
                    }

                    permissions.add(
                        ScannedPermission(
                            permissionName = permName,
                            isGranted = isGranted,
                            protectionLevel = protectionLevel,
                            description = description
                        )
                    )
                }
            }

            scannedApps.add(
                ScannedApp(
                    packageName = packageName,
                    appName = appName,
                    versionName = versionName,
                    versionCode = versionCode,
                    installTime = installTime,
                    updateTime = updateTime,
                    sourceDir = sourceDir,
                    publicSourceDir = publicSourceDir,
                    splitNames = splitNames,
                    splitSourceDirs = splitSourceDirs,
                    isSystemApp = isSystemApp,
                    iconUri = iconUri,
                    permissions = permissions
                )
            )
        }

        return scannedApps
    }

    private fun saveAppIcon(pm: PackageManager, appInfo: ApplicationInfo, packageName: String, iconDir: File): String? {
        return try {
            val drawable = pm.getApplicationIcon(appInfo)
            val bitmap = drawableToBitmap(drawable) ?: return null
            val iconFile = File(iconDir, "$packageName.png")
            FileOutputStream(iconFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 90, fos)
            }
            iconFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap? {
        if (drawable is BitmapDrawable) {
            if (drawable.bitmap != null) {
                return drawable.bitmap
            }
        }
        val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
        val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    @Suppress("DEPRECATION")
    private fun getProtectionLevelString(level: Int): String {
        val base = level and PermissionInfo.PROTECTION_MASK_BASE
        val type = when (base) {
            PermissionInfo.PROTECTION_NORMAL -> "normal"
            PermissionInfo.PROTECTION_DANGEROUS -> "dangerous"
            PermissionInfo.PROTECTION_SIGNATURE -> "signature"
            else -> "normal"
        }
        val flags = mutableListOf<String>()
        if ((level and PermissionInfo.PROTECTION_FLAG_PRIVILEGED) != 0) flags.add("privileged")
        if ((level and PermissionInfo.PROTECTION_FLAG_SYSTEM) != 0) flags.add("system")
        return if (flags.isNotEmpty()) "$type|${flags.joinToString(",")}" else type
    }
}
