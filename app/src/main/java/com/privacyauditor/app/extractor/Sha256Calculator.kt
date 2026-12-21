package com.privacyauditor.app.extractor

import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

object Sha256Calculator {
    private const val TAG = "Sha256Calculator"

    /**
     * Computes the SHA-256 checksum of the given file.
     * @param file The file to hash.
     * @return Lowercase hex string of the SHA-256 hash, or null if an error occurs.
     */
    fun calculateSha256(file: File): String? {
        if (!file.exists() || !file.canRead()) {
            Log.w(TAG, "File does not exist or cannot be read: ${file.absolutePath}")
            return null
        }
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            FileInputStream(file).use { fis ->
                val buffer = ByteArray(8192)
                var bytesRead: Int
                while (fis.read(buffer).also { bytesRead = it } != -1) {
                    digest.update(buffer, 0, bytesRead)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to compute SHA-256 for ${file.absolutePath}", e)
            null
        }
    }
}
