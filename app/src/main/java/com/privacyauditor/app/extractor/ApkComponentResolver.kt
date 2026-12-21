package com.privacyauditor.app.extractor

import android.content.pm.PackageInfo
import android.os.Build
import java.io.File

class ApkComponentResolver {

    enum class ComponentType {
        BASE,
        SPLIT_ABI,
        SPLIT_DENSITY,
        SPLIT_LANGUAGE,
        SPLIT_CONFIG,
        DYNAMIC_FEATURE
    }

    data class ApkComponent(
        val name: String,
        val type: ComponentType,
        val filePath: String,
        val fileSize: Long,
        val sha256Checksum: String?
    )

    fun resolveComponents(packageInfo: PackageInfo): List<ApkComponent> {
        val components = mutableListOf<ApkComponent>()
        val appInfo = packageInfo.applicationInfo ?: return components

        val sourceDir = appInfo.sourceDir
        if (!sourceDir.isNullOrEmpty()) {
            val baseFile = File(sourceDir)
            if (baseFile.exists()) {
                val sha256 = Sha256Calculator.calculateSha256(baseFile)
                components.add(
                    ApkComponent(
                        name = "base",
                        type = ComponentType.BASE,
                        filePath = sourceDir,
                        fileSize = baseFile.length(),
                        sha256Checksum = sha256
                    )
                )
            }
        }

        val splitSourceDirs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appInfo.splitSourceDirs
        } else {
            null
        }

        val splitNames = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appInfo.splitNames
        } else {
            null
        }

        if (splitSourceDirs != null) {
            for (i in splitSourceDirs.indices) {
                val splitPath = splitSourceDirs[i] ?: continue
                val splitFile = File(splitPath)
                if (!splitFile.exists()) continue

                val splitName = if (splitNames != null && i < splitNames.size) {
                    splitNames[i] ?: splitFile.nameWithoutExtension
                } else {
                    splitFile.nameWithoutExtension
                }

                val componentType = classifySplit(splitName)
                val sha256 = Sha256Calculator.calculateSha256(splitFile)

                components.add(
                    ApkComponent(
                        name = splitName,
                        type = componentType,
                        filePath = splitPath,
                        fileSize = splitFile.length(),
                        sha256Checksum = sha256
                    )
                )
            }
        }

        return components
    }

    private fun classifySplit(splitName: String): ComponentType {
        val lower = splitName.lowercase()
        return when {
            lower.contains("abi") || lower.contains("arm") || lower.contains("x86") || lower.contains("mips") -> ComponentType.SPLIT_ABI
            lower.contains("density") || lower.contains("dpi") -> ComponentType.SPLIT_DENSITY
            lower.contains("lang") || lower.contains("locale") || lower.length == 2 || lower.length == 3 -> ComponentType.SPLIT_LANGUAGE
            lower.contains("config") -> ComponentType.SPLIT_CONFIG
            else -> ComponentType.DYNAMIC_FEATURE
        }
    }
}
