package com.privacyauditor.app.analyzer

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import com.privacyauditor.app.analyzer.certificates.CertificateAnalyzer
import com.privacyauditor.app.analyzer.certificates.CertificateInfo
import com.privacyauditor.app.analyzer.dex.DexAnalyzer
import com.privacyauditor.app.analyzer.dex.DexInfo
import com.privacyauditor.app.analyzer.libraries.LibraryAnalyzer
import com.privacyauditor.app.analyzer.libraries.LibraryInfo
import com.privacyauditor.app.analyzer.manifest.ManifestAnalyzer
import com.privacyauditor.app.analyzer.manifest.ManifestInfo
import com.privacyauditor.app.analyzer.report.CompletenessStatus
import com.privacyauditor.app.analyzer.report.StaticAnalysisReport
import com.privacyauditor.app.analyzer.signatures.SdkMatch
import com.privacyauditor.app.analyzer.signatures.SdkSignatureMatcher
import java.io.File

class ApkStaticAnalyzer(private val context: Context) {
    private val TAG = "ApkStaticAnalyzer"
    private val manifestAnalyzer = ManifestAnalyzer(context)
    private val dexAnalyzer = DexAnalyzer()
    private val libraryAnalyzer = LibraryAnalyzer()
    private val certificateAnalyzer = CertificateAnalyzer(context)

    fun analyzeInstalledPackage(packageName: String): StaticAnalysisReport {
        val errors = mutableListOf<String>()

        val manifestInfo = try {
            manifestAnalyzer.analyze(packageName)
        } catch (e: Exception) {
            errors.add("Manifest analysis error: ${e.message}")
            null
        }

        val certificateInfo = try {
            certificateAnalyzer.analyze(packageName)
        } catch (e: Exception) {
            errors.add("Certificate analysis error: ${e.message}")
            null
        }

        // To analyze dex and libraries for installed package, we can get sourceDir from PackageManager
        var dexInfo: DexInfo? = null
        var libraryInfo: LibraryInfo? = null

        try {
            val pm = context.packageManager
            val packageInfo = pm.getPackageInfo(packageName, 0)
            val sourceDir = packageInfo.applicationInfo?.sourceDir
            if (!sourceDir.isNullOrEmpty()) {
                val apkFile = File(sourceDir)
                dexInfo = dexAnalyzer.analyzeApk(apkFile)
                libraryInfo = libraryAnalyzer.analyzeApk(apkFile)
            } else {
                errors.add("Source directory not found for package: $packageName")
            }
        } catch (e: Exception) {
            errors.add("Dex/Library analysis error: ${e.message}")
        }

        val appName = try {
            val pm = context.packageManager
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            null
        }

        val versionName = manifestInfo?.versionName
        val versionCode = manifestInfo?.versionCode

        // Match SDKs
        val namespaces = dexInfo?.packageNamespaces ?: emptySet()
        val dexFileNames = dexInfo?.dexFileEntries?.map { it.fileName }?.toSet() ?: emptySet()
        val libNames = libraryInfo?.libraries?.map { it.name }?.toSet() ?: emptySet()
        val detectedSdks = SdkSignatureMatcher.matchSdks(namespaces, dexFileNames, libNames)

        val completeness = determineCompleteness(manifestInfo != null, dexInfo != null, libraryInfo != null, certificateInfo != null, errors)

        return StaticAnalysisReport(
            packageName = packageName,
            appName = appName,
            versionName = versionName,
            versionCode = versionCode,
            completenessStatus = completeness,
            manifestInfo = manifestInfo,
            dexInfo = dexInfo,
            libraryInfo = libraryInfo,
            certificateInfo = certificateInfo,
            detectedSdks = detectedSdks,
            analysisTimestamp = System.currentTimeMillis(),
            errors = errors
        )
    }

    fun analyzeApkFile(apkFile: File): StaticAnalysisReport {
        val errors = mutableListOf<String>()
        var packageName = apkFile.nameWithoutExtension
        var appName: String? = null
        var versionName: String? = null
        var versionCode: Long? = null

        val certificateInfo = try {
            certificateAnalyzer.analyzeApk(apkFile)
        } catch (e: Exception) {
            errors.add("Certificate analysis error: ${e.message}")
            null
        }

        val dexInfo = try {
            dexAnalyzer.analyzeApk(apkFile)
        } catch (e: Exception) {
            errors.add("Dex analysis error: ${e.message}")
            null
        }

        val libraryInfo = try {
            libraryAnalyzer.analyzeApk(apkFile)
        } catch (e: Exception) {
            errors.add("Library analysis error: ${e.message}")
            null
        }

        // Try parsing package info via PackageArchiveInfo if PackageManager is available
        var manifestInfo: ManifestInfo? = null
        try {
            val pm = context.packageManager
            val packageInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, PackageManager.GET_PERMISSIONS or PackageManager.GET_ACTIVITIES)
            if (packageInfo != null) {
                packageInfo.applicationInfo?.sourceDir = apkFile.absolutePath
                packageInfo.applicationInfo?.publicSourceDir = apkFile.absolutePath
                packageName = packageInfo.packageName ?: packageName
                versionName = packageInfo.versionName
                versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    packageInfo.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    packageInfo.versionCode.toLong()
                }
                appName = try {
                    pm.getApplicationLabel(packageInfo.applicationInfo!!).toString()
                } catch (_: Exception) {
                    null
                }
                manifestInfo = manifestAnalyzer.analyze(packageInfo)
            } else {
                errors.add("getPackageArchiveInfo returned null for ${apkFile.absolutePath}")
            }
        } catch (e: Exception) {
            errors.add("Manifest archive analysis error: ${e.message}")
        }

        val namespaces = dexInfo?.packageNamespaces ?: emptySet()
        val dexFileNames = dexInfo?.dexFileEntries?.map { it.fileName }?.toSet() ?: emptySet()
        val libNames = libraryInfo?.libraries?.map { it.name }?.toSet() ?: emptySet()
        val detectedSdks = SdkSignatureMatcher.matchSdks(namespaces, dexFileNames, libNames)

        val completeness = determineCompleteness(manifestInfo != null, dexInfo != null, libraryInfo != null, certificateInfo != null, errors)

        return StaticAnalysisReport(
            packageName = packageName,
            appName = appName,
            versionName = versionName,
            versionCode = versionCode,
            completenessStatus = completeness,
            manifestInfo = manifestInfo,
            dexInfo = dexInfo,
            libraryInfo = libraryInfo,
            certificateInfo = certificateInfo,
            detectedSdks = detectedSdks,
            analysisTimestamp = System.currentTimeMillis(),
            errors = errors
        )
    }

    private fun determineCompleteness(hasManifest: Boolean, hasDex: Boolean, hasLib: Boolean, hasCert: Boolean, errors: List<String>): CompletenessStatus {
        val total = (if (hasManifest) 1 else 0) + (if (hasDex) 1 else 0) + (if (hasLib) 1 else 0) + (if (hasCert) 1 else 0)
        return when {
            total == 4 && errors.isEmpty() -> CompletenessStatus.COMPLETE
            total > 0 -> CompletenessStatus.PARTIAL
            else -> CompletenessStatus.UNAVAILABLE
        }
    }
}
