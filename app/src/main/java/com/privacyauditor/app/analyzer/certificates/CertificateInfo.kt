package com.privacyauditor.app.analyzer.certificates

data class CertificateInfo(
    val signerDn: String,
    val issuerDn: String,
    val serialNumber: String,
    val validityStart: Long,
    val validityEnd: Long,
    val sigAlgName: String,
    val sha256Hash: String,
    val sha1Hash: String?,
    val isExpired: Boolean
)
