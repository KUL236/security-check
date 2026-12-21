package com.privacyauditor.app.extractor

import android.content.Context
import android.util.Log
import java.io.File

class TemporaryFileManager(private val context: Context) {
    private val TAG = "TemporaryFileManager"

    private val extractionRootDir: File
        get() = File(context.cacheDir, "extracted_apks").apply {
            if (!exists()) {
                mkdirs()
            }
        }

    fun createSessionDir(sessionId: String): File {
        val sessionDir = File(extractionRootDir, sessionId)
        if (sessionDir.exists()) {
            sessionDir.deleteRecursively()
        }
        sessionDir.mkdirs()
        return sessionDir
    }

    fun getStagingDir(): File {
        return extractionRootDir
    }

    fun getTempFile(fileName: String): File {
        return File(extractionRootDir, fileName)
    }

    fun cleanupSession(sessionId: String) {
        try {
            val sessionDir = File(extractionRootDir, sessionId)
            if (sessionDir.exists()) {
                sessionDir.deleteRecursively()
                Log.d(TAG, "Cleaned up session directory: $sessionId")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to cleanup session: $sessionId", e)
        }
    }

    fun cleanupOldTempFiles(maxAgeMillis: Long = 24 * 60 * 60 * 1000L) {
        try {
            val root = extractionRootDir
            if (!root.exists()) return
            val now = System.currentTimeMillis()
            root.listFiles()?.forEach { file ->
                if (now - file.lastModified() > maxAgeMillis) {
                    file.deleteRecursively()
                    Log.d(TAG, "Deleted old temp file/dir: ${file.name}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to cleanup old temp files", e)
        }
    }

    fun clearAll() {
        try {
            val root = extractionRootDir
            if (root.exists()) {
                root.deleteRecursively()
                root.mkdirs()
                Log.d(TAG, "Cleared all temporary extraction files.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to clear all temporary files", e)
        }
    }
}
