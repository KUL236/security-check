package com.privacyauditor.app.analyzer.certificates

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import java.io.ByteArrayInputStream
import java.io.File
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.util.Date
import java.util.jar.JarFile

class CertificateAnalyzer(private val context: Context) {
    private val TAG = "CertificateAnalyzer"

    fun analyze(packageName: String): CertificateInfo? {
        return try {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }

            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, flags)
            }
            analyze(packageInfo)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to analyze certificate for $packageName", e)
            null
        }
    }

    fun analyze(packageInfo: PackageInfo): CertificateInfo? {
        try {
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val signingInfo = packageInfo.signingInfo
                if (signingInfo != null) {
                    if (signingInfo.hasMultipleSigners()) {
                        signingInfo.apkContentsSigners
                    } else {
                        signingInfo.signingCertificateHistory
                    }
                } else {
                    null
                }
            } else {
                @Suppress("DEPRECATION")
                packageInfo.signatures
            }

            if (signatures.isNullOrEmpty()) return null

            val sig = signatures[0]
            val certFactory = CertificateFactory.getInstance("X.509")
            val cert = certFactory.generateCertificate(ByteArrayInputStream(sig.toByteArray())) as X509Certificate

            return extractCertInfo(cert)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse certificate from PackageInfo", e)
            return null
        }
    }

    fun analyzeApk(apkFile: File): CertificateInfo? {
        if (!apkFile.exists() || !apkFile.canRead()) return null
        try {
            // Try reading certificates via JarFile (V1 signing scheme)
            JarFile(apkFile).use { jar ->
                val entries = jar.entries()
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    val name = entry.name
                    if (name.startsWith("META-INF/") && (name.endsWith(".RSA") || name.endsWith(".DSA") || name.endsWith(".EC"))) {
                        jar.getInputStream(entry).use { input ->
                            val certFactory = CertificateFactory.getInstance("X.509")
                            val certs = certFactory.generateCertificates(input)
                            for (c in certs) {
                                if (c is X509Certificate) {
                                    return extractCertInfo(c)
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to analyze APK certificate: ${apkFile.absolutePath}", e)
        }
        return null
    }

    private fun extractCertInfo(cert: X509Certificate): CertificateInfo {
        val subjectDn = cert.subjectDN?.name ?: "Unknown"
        val issuerDn = cert.issuerDN?.name ?: "Unknown"
        val serialNumber = cert.serialNumber?.toString(16) ?: "Unknown"
        val notBefore = cert.notBefore?.time ?: 0L
        val notAfter = cert.notAfter?.time ?: 0L
        val sigAlgName = cert.sigAlgName ?: "Unknown"

        val encoded = cert.encoded
        val sha256 = hashBytes(encoded, "SHA-256")
        val sha1 = hashBytes(encoded, "SHA-1")

        val now = Date()
        val isExpired = now.before(cert.notBefore) || now.after(cert.notAfter)

        return CertificateInfo(
            signerDn = subjectDn,
            issuerDn = issuerDn,
            serialNumber = serialNumber,
            validityStart = notBefore,
            validityEnd = notAfter,
            sigAlgName = sigAlgName,
            sha256Hash = sha256,
            sha1Hash = sha1,
            isExpired = isExpired
        )
    }

    private fun hashBytes(bytes: ByteArray, algorithm: String): String {
        return try {
            val digest = MessageDigest.getInstance(algorithm)
            digest.digest(bytes).joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            ""
        }
    }
}
