package com.privacyauditor.app.analyzer.manifest

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log

class ManifestAnalyzer(private val context: Context) {
    private val TAG = "ManifestAnalyzer"

    fun analyze(packageName: String): ManifestInfo? {
        return try {
            val pm = context.packageManager
            val flags = PackageManager.GET_PERMISSIONS or
                    PackageManager.GET_ACTIVITIES or
                    PackageManager.GET_SERVICES or
                    PackageManager.GET_RECEIVERS or
                    PackageManager.GET_PROVIDERS

            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, flags)
            }
            analyze(packageInfo)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to analyze manifest for $packageName", e)
            null
        }
    }

    fun analyze(packageInfo: PackageInfo): ManifestInfo {
        val packageName = packageInfo.packageName ?: ""
        val versionName = packageInfo.versionName
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }

        val appInfo = packageInfo.applicationInfo
        val minSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && appInfo != null) {
            appInfo.minSdkVersion
        } else {
            1
        }
        val targetSdk = if (appInfo != null) {
            appInfo.targetSdkVersion
        } else {
            1
        }
        val compileSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && appInfo != null) {
            // Note: compileSdkVersion is not always directly exposed on ApplicationInfo across all API levels, but let's check
            null
        } else {
            null
        }

        val permissions = packageInfo.requestedPermissions?.toList() ?: emptyList()

        val activities = mutableListOf<ComponentDetails>()
        packageInfo.activities?.forEach { act ->
            val exported = act.exported
            val permission = act.permission
            activities.add(
                ComponentDetails(
                    name = act.name ?: "",
                    exported = exported,
                    permission = permission,
                    intentFilters = emptyList() // PackageInfo doesn't expose intent filters directly without XML parsing, but component details are captured
                )
            )
        }

        val services = mutableListOf<ComponentDetails>()
        packageInfo.services?.forEach { srv ->
            val exported = srv.exported
            val permission = srv.permission
            services.add(
                ComponentDetails(
                    name = srv.name ?: "",
                    exported = exported,
                    permission = permission,
                    intentFilters = emptyList()
                )
            )
        }

        val receivers = mutableListOf<ComponentDetails>()
        packageInfo.receivers?.forEach { rcv ->
            val exported = rcv.exported
            val permission = rcv.permission
            receivers.add(
                ComponentDetails(
                    name = rcv.name ?: "",
                    exported = exported,
                    permission = permission,
                    intentFilters = emptyList()
                )
            )
        }

        val providers = mutableListOf<ComponentDetails>()
        packageInfo.providers?.forEach { prv ->
            val exported = prv.exported
            val permission = prv.readPermission ?: prv.writePermission
            providers.add(
                ComponentDetails(
                    name = prv.name ?: "",
                    exported = exported,
                    permission = permission,
                    intentFilters = emptyList()
                )
            )
        }

        val allComponents = activities + services + receivers + providers
        val exportedCount = allComponents.count { it.exported }

        return ManifestInfo(
            packageName = packageName,
            versionName = versionName,
            versionCode = versionCode,
            minSdk = minSdk,
            targetSdk = targetSdk,
            compileSdk = compileSdk,
            permissions = permissions,
            activities = activities,
            services = services,
            receivers = receivers,
            providers = providers,
            exportedComponentsCount = exportedCount
        )
    }
}
