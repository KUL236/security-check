package com.privacyauditor.app.extractor

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class SplitApkManager(private val context: Context) {
    private val TAG = "SplitApkManager"
    private val extractorEngine = ApkExtractorEngine(context)
    private val tempManager = TemporaryFileManager(context)

    sealed class ExtractionState {
        object Idle : ExtractionState()
        data class Extracting(
            val currentAppName: String,
            val progress: Float,
            val currentAppIndex: Int,
            val totalApps: Int
        ) : ExtractionState()
        data class Success(
            val extractedZips: List<File>,
            val message: String
        ) : ExtractionState()
        data class Error(
            val message: String
        ) : ExtractionState()
        object Cancelled : ExtractionState()
    }

    private val _extractionState = MutableStateFlow<ExtractionState>(ExtractionState.Idle)
    val extractionState: StateFlow<ExtractionState> = _extractionState.asStateFlow()

    private var extractionJob: Job? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    fun startExtraction(packageNames: List<String>) {
        if (packageNames.isEmpty()) {
            _extractionState.value = ExtractionState.Error("No apps selected for extraction.")
            return
        }

        extractionJob?.cancel()
        extractionJob = coroutineScope.launch {
            _extractionState.value = ExtractionState.Extracting(
                currentAppName = "Initializing...",
                progress = 0f,
                currentAppIndex = 0,
                totalApps = packageNames.size
            )

            val stagingDir = tempManager.getStagingDir()
            val extractedZips = mutableListOf<File>()
            val total = packageNames.size

            for ((index, pkgName) in packageNames.withIndex()) {
                if (!isActive) {
                    _extractionState.value = ExtractionState.Cancelled
                    return@launch
                }

                val progress = index.toFloat() / total.toFloat()
                _extractionState.value = ExtractionState.Extracting(
                    currentAppName = pkgName,
                    progress = progress,
                    currentAppIndex = index + 1,
                    totalApps = total
                )

                val result = extractorEngine.extractPackage(pkgName, stagingDir)
                if (result.success && result.zipFile != null) {
                    extractedZips.add(result.zipFile)
                } else {
                    Log.w(TAG, "Failed to extract $pkgName: ${result.errorMessage}")
                }
            }

            if (!isActive) {
                _extractionState.value = ExtractionState.Cancelled
                return@launch
            }

            if (extractedZips.isNotEmpty()) {
                _extractionState.value = ExtractionState.Success(
                    extractedZips = extractedZips,
                    message = "Successfully extracted ${extractedZips.size} of $total apps."
                )
            } else {
                _extractionState.value = ExtractionState.Error("Failed to extract any of the selected apps.")
            }
        }
    }

    fun cancelExtraction() {
        extractionJob?.cancel()
        _extractionState.value = ExtractionState.Cancelled
    }

    fun clearCache() {
        tempManager.clearAll()
        _extractionState.value = ExtractionState.Idle
    }
}
