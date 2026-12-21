package com.privacyauditor.app.analyzer.libraries

import android.util.Log
import com.privacyauditor.app.extractor.Sha256Calculator
import java.io.File
import java.util.zip.ZipFile

class LibraryAnalyzer {
    private val TAG = "LibraryAnalyzer"

    fun analyzeApk(apkFile: File): LibraryInfo {
        val libraries = mutableListOf<NativeLibraryDetails>()
        val architectures = mutableSetOf<String>()

        if (!apkFile.exists() || !apkFile.canRead()) {
            Log.w(TAG, "APK file does not exist or cannot be read: ${apkFile.absolutePath}")
            return LibraryInfo(0, emptySet(), emptyList())
        }

        try {
            ZipFile(apkFile).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    if (name.startsWith("lib/") && name.endsWith(".so")) {
                        val pathParts = name.split("/")
                        val arch = if (pathParts.size >= 2) pathParts[1] else "unknown"
                        architectures.add(arch)

                        val libName = File(name).name
                        val tempSo = File.createTempFile("so_inspect_", ".so")
                        try {
                            zip.getInputStream(entry).use { input ->
                                tempSo.outputStream().use { output ->
                                    input.copyTo(output)
                                }
                            }
                            val sha256 = Sha256Calculator.calculateSha256(tempSo) ?: ""
                            val size = entry.size.let { if (it >= 0) it else tempSo.length() }

                            libraries.add(
                                NativeLibraryDetails(
                                    name = libName,
                                    path = name,
                                    architecture = arch,
                                    sizeBytes = size,
                                    sha256 = sha256
                                )
                            )
                        } finally {
                            tempSo.delete()
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error analyzing native libraries in APK: ${apkFile.absolutePath}", e)
        }

        return LibraryInfo(
            totalLibrariesCount = libraries.size,
            supportedArchitectures = architectures,
            libraries = libraries
        )
    }

    fun analyzeDirectory(dir: File): LibraryInfo {
        val allLibraries = mutableListOf<NativeLibraryDetails>()
        val architectures = mutableSetOf<String>()

        if (dir.exists() && dir.isDirectory) {
            dir.walkTopDown().forEach { file ->
                if (file.isFile) {
                    if (file.name.endsWith(".apk")) {
                        val apkLibInfo = analyzeApk(file)
                        allLibraries.addAll(apkLibInfo.libraries)
                        architectures.addAll(apkLibInfo.supportedArchitectures)
                    } else if (file.name.endsWith(".so")) {
                        val arch = determineArchFromPath(file.absolutePath)
                        architectures.add(arch)
                        val sha256 = Sha256Calculator.calculateSha256(file) ?: ""
                        allLibraries.add(
                            NativeLibraryDetails(
                                name = file.name,
                                path = file.absolutePath,
                                architecture = arch,
                                sizeBytes = file.length(),
                                sha256 = sha256
                            )
                        )
                    }
                }
            }
        }

        return LibraryInfo(
            totalLibrariesCount = allLibraries.size,
            supportedArchitectures = architectures,
            libraries = allLibraries
        )
    }

    private fun determineArchFromPath(path: String): String {
        val lower = path.lowercase()
        return when {
            lower.contains("arm64-v8a") -> "arm64-v8a"
            lower.contains("armeabi-v7a") -> "armeabi-v7a"
            lower.contains("armeabi") -> "armeabi"
            lower.contains("x86_64") -> "x86_64"
            lower.contains("x86") -> "x86"
            else -> "unknown"
        }
    }
}
