package com.privacyauditor.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.privacyauditor.app.analyzer.ApkStaticAnalyzer
import com.privacyauditor.app.analyzer.report.StaticAnalysisReport
import com.privacyauditor.app.data.local.database.AppDatabase
import com.privacyauditor.app.data.local.database.InstalledAppEntity
import com.privacyauditor.app.data.local.database.PermissionEntity
import com.privacyauditor.app.data.local.database.TrackerEntity
import com.privacyauditor.app.platform.packages.AppRepository
import com.privacyauditor.app.platform.packages.PackageScanner
import com.privacyauditor.app.tracker.TrackerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PrivacyAuditorViewModel(application: Application) : AndroidViewModel(application) {
    private val appDatabase = AppDatabase.getDatabase(application)
    private val appRepository = AppRepository(appDatabase.appDao(), PackageScanner(application))
    private val trackerRepository = TrackerRepository(appDatabase.trackerDao())
    private val staticAnalyzer = ApkStaticAnalyzer(application)

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedAppReport = MutableStateFlow<StaticAnalysisReport?>(null)
    val selectedAppReport: StateFlow<StaticAnalysisReport?> = _selectedAppReport.asStateFlow()

    private val _selectedAppPermissions = MutableStateFlow<List<PermissionEntity>>(emptyList())
    val selectedAppPermissions: StateFlow<List<PermissionEntity>> = _selectedAppPermissions.asStateFlow()

    val allApps: StateFlow<List<InstalledAppEntity>> = appRepository.allStoredApps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredApps = combine(allApps, searchQuery) { apps, query ->
        if (query.isBlank()) apps
        else apps.filter { it.appName.contains(query, true) || it.packageName.contains(query, true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTrackers: StateFlow<List<TrackerEntity>> = trackerRepository.getAllTrackers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            if (allApps.value.isEmpty()) {
                scanApps()
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun scanApps() {
        viewModelScope.launch {
            _isScanning.value = true
            try {
                appRepository.scanAndCacheApps()
            } catch (_: Exception) {
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun loadAppReport(packageName: String) {
        viewModelScope.launch {
            _selectedAppReport.value = null
            try {
                val report = staticAnalyzer.analyzeInstalledPackage(packageName)
                _selectedAppReport.value = report
            } catch (_: Exception) {
            }
        }
    }
}
