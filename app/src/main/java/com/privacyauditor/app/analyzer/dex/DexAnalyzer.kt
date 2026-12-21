package com.privacyauditor.app.analyzer.dex

import android.util.Log
import com.privacyauditor.app.extractor.Sha256Calculator
import java.io.File
import java.util.zip.ZipFile

class DexAnalyzer {
    private val TAG = "DexAnalyzer"

    fun analyzeApk(apkFile: File): DexInfo {
        val dexEntries = mutableListOf<DexFileEntry>()
        val packageNamespaces = mutableSetOf<String>()
        val classSignatures = mutableSetOf<String>()
        var totalSize = 0L

        if (!apkFile.exists() || !apkFile.canRead()) {
            Log.w(TAG, "APK file does not exist or cannot be read: ${apkFile.absolutePath}")
            return DexInfo(0, 0L, emptyList(), emptySet(), 0)
        }

        try {
            ZipFile(apkFile).use { zip ->
                val entries = zip.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    if (name.startsWith("classes") && name.endsWith(".dex")) {
                        val size = entry.size
                        totalSize += if (size >= 0) size else 0L

                        // Extract dex bytes temporarily to compute SHA-256 and scan namespaces
                        val tempDex = File.createTempFile("dex_inspect_", ".dex")
                        try {
                            zip.getInputStream(entry).use { input ->
                                tempDex.outputStream().use { output ->
                                    input.copyTo(output)
                                }
                            }
                            val sha256 = Sha256Calculator.calculateSha256(tempDex)
                            dexEntries.add(
                                DexFileEntry(
                                    fileName = name,
                                    sizeBytes = if (size >= 0) size else tempDex.length(),
                                    sha256 = sha256
                                )
                            )

                            // Scan dex bytes for class descriptors and namespaces
                            scanDexContent(tempDex, packageNamespaces, classSignatures)
                        } finally {
                            tempDex.delete()
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error analyzing dex in APK: ${apkFile.absolutePath}", e)
        }

        return DexInfo(
            dexFilesCount = dexEntries.size,
            totalDexSizeBytes = totalSize,
            dexFileEntries = dexEntries,
            packageNamespaces = packageNamespaces,
            classSignaturesCount = classSignatures.size
        )
    }

    fun analyzeDirectory(dir: File): DexInfo {
        val allDexEntries = mutableListOf<DexFileEntry>()
        val packageNamespaces = mutableSetOf<String>()
        val classSignatures = mutableSetOf<String>()
        var totalSize = 0L

        if (dir.exists() && dir.isDirectory) {
            dir.walkTopDown().forEach { file ->
                if (file.isFile) {
                    if (file.name.endsWith(".apk")) {
                        val apkDexInfo = analyzeApk(file)
                        allDexEntries.addAll(apkDexInfo.dexFileEntries)
                        packageNamespaces.addAll(apkDexInfo.packageNamespaces)
                        classSignatures.addAll(apkDexInfo.dexFileEntries.map { it.fileName }) // placeholder or combine
                        totalSize += apkDexInfo.totalDexSizeBytes
                    } else if (file.name.startsWith("classes") && file.name.endsWith(".dex")) {
                        val sha256 = Sha256Calculator.calculateSha256(file)
                        val size = file.length()
                        totalSize += size
                        allDexEntries.add(
                            DexFileEntry(
                                fileName = file.name,
                                sizeBytes = size,
                                sha256 = sha256
                            )
                        )
                        scanDexContent(file, packageNamespaces, classSignatures)
                    }
                }
            }
        }

        return DexInfo(
            dexFilesCount = allDexEntries.size,
            totalDexSizeBytes = totalSize,
            dexFileEntries = allDexEntries,
            packageNamespaces = packageNamespaces,
            classSignaturesCount = classSignatures.size
        )
    }

    private fun scanDexContent(dexFile: File, namespaces: MutableSet<String>, classes: MutableSet<String>) {
        try {
            val bytes = dexFile.readBytes()
            // Simple heuristic scanner for class descriptors like Lcom/example/foo/Bar;
            // and package prefixes in dex binary strings
            val text = String(bytes, Charsets.ISO_8859_1)

            // Regex for class descriptor: L[a-zA-Z0-9_/]+;
            val classRegex = Regex("L([a-zA-Z0-9_]+(/[a-zA-Z0-9_]+)+);")
            classRegex.findAll(text).forEach { match ->
                val descriptor = match.value
                classes.add(descriptor)
                // Extract package namespace
                val pathPart = match.groupValues[1]
                val ns = pathPart.replace('/', '.')
                val lastDot = ns.lastIndexOf('.')
                if (lastDot > 0) {
                    namespaces.add(ns.substring(0, lastDot))
                } else {
                    namespaces.add(ns)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to scan dex content: ${dexFile.absolutePath}", e)
        }
    }
}
