package com.privacyauditor.app.extractor

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import com.squareup.moshi.Moshi
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ApkExtractorEngine(private val context: Context) {
    private val TAG = "ApkExtractorEngine"
    private val componentResolver = ApkComponentResolver()
    private val moshi = Moshi.Builder().build()
    private val manifestAdapter = moshi.adapter(ExtractionManifest::class.java)

    data class ExtractionResult(
        val success: Boolean,
        val zipFile: File?,
        val manifest: ExtractionManifest?,
        val errorMessage: String?
    )

    fun extractPackage(packageName: String, outputDir: File): ExtractionResult {
        try {
            val pm = context.packageManager
            val packageInfo = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(packageName, 0)
                }
            } catch (e: Exception) {
                return ExtractionResult(false, null, null, "Package not found: $packageName (${e.message})")
            }

            val appName = try {
                pm.getApplicationLabel(packageInfo.applicationInfo!!).toString()
            } catch (_: Exception) {
                packageName
            }

            val versionName = packageInfo.versionName ?: "1.0"
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                packageInfo.versionCode.toLong()
            }

            val components = componentResolver.resolveComponents(packageInfo)
            if (components.isEmpty()) {
                return ExtractionResult(false, null, null, "No APK components found for $packageName")
            }

            if (!outputDir.exists()) {
                outputDir.mkdirs()
            }

            val sessionSubDir = File(outputDir, packageName).apply {
                if (exists()) deleteRecursively()
                mkdirs()
            }

            val manifestEntries = mutableListOf<ExtractionManifest.ManifestComponentEntry>()
            var totalSize = 0L

            // Copy each component APK into sessionSubDir
            for (comp in components) {
                val srcFile = File(comp.filePath)
                if (!srcFile.exists()) {
                    Log.w(TAG, "Component file does not exist: ${comp.filePath}")
                    continue
                }
                val destFileName = "${comp.name}.apk"
                val destFile = File(sessionSubDir, destFileName)
                srcFile.copyTo(destFile, overwrite = true)

                val fileSize = destFile.length()
                totalSize += fileSize
                val sha256 = comp.sha256Checksum ?: Sha256Calculator.calculateSha256(destFile)

                manifestEntries.add(
                    ExtractionManifest.ManifestComponentEntry(
                        name = comp.name,
                        type = comp.type.name,
                        fileName = destFileName,
                        sizeBytes = fileSize,
                        sha256Checksum = sha256
                    )
                )
            }

            val manifest = ExtractionManifest(
                packageName = packageName,
                appName = appName,
                versionName = versionName,
                versionCode = versionCode,
                extractedAt = System.currentTimeMillis(),
                components = manifestEntries,
                totalSizeBytes = totalSize,
                analysisStatus = if (manifestEntries.isNotEmpty()) "SUCCESS" else "FAILED",
                errorDetails = if (manifestEntries.isEmpty()) "Failed to copy any APK components" else null
            )

            // Write manifest.json
            val manifestFile = File(sessionSubDir, "manifest.json")
            val manifestJson = manifestAdapter.toJson(manifest)
            manifestFile.writeText(manifestJson)

            // Create ZIP archive containing all apks + manifest.json
            val zipFile = File(outputDir, "${packageName}_extracted.zip")
            if (zipFile.exists()) zipFile.delete()

            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                sessionSubDir.listFiles()?.forEach { file ->
                    if (file.isFile) {
                        zos.putNextEntry(ZipEntry(file.name))
                        FileInputStream(file).use { fis ->
                            fis.copyTo(zos)
                        }
                        zos.closeEntry()
                    }
                }
            }

            // Cleanup raw session sub dir to leave only the zip
            sessionSubDir.deleteRecursively()

            return ExtractionResult(
                success = true,
                zipFile = zipFile,
                manifest = manifest,
                errorMessage = null
            )
        } catch (e: Exception) {
            Log.e(TAG, "Exception during package extraction for $packageName", e)
            return ExtractionResult(false, null, null, e.message ?: "Unknown extraction error")
        }
    }
}
