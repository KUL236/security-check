# Project Plan

AI Privacy Auditor - Complete Android application that scans visible installed applications, inspects APK files (including split APKs), analyzes permissions, detects known trackers using Exodus Privacy metadata, runs a privacy risk rules engine, provides AI explanations via OpenRouter, stores data locally with Room, and supports optional Supabase cloud backup. Light mint green + white Material 3 UI theme.

## Project Brief

# Project Brief: AI Privacy Auditor (MVP)

## Features

1. **Installed Apps & APK Scanner**
   - Scans visible installed applications and inspects APK files (including split APKs) to extract package manifests, permissions, and components.

2. **Tracker & Permission Inspector**
   - Identifies known analytics, advertising, and tracking libraries using Exodus Privacy metadata and evaluates dangerous permission usage.

3. **AI Privacy Risk & Explainer Engine**
   - Runs a comprehensive privacy risk scoring rules engine and integrates with OpenRouter to generate clear, actionable AI explanations for each app's privacy profile.

4. **Local Storage & Optional Cloud Backup**
   - Persists audit history, scan results, and app profiles locally using Room database, with optional secure sync via Supabase.

## High-Level Technical Stack

- **Core Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3 (Light mint green + white theme)
- **Navigation & Layout Strategy**: 
  - **Jetpack Navigation 3** (State-driven navigation)
  - **Compose Material Adaptive** library (Adaptive multi-pane and responsive layouts)
- **Concurrency & State Management**: Kotlin Coroutines & Flow, AndroidViewModel
- **Local Database**: Room Database
- **Cloud Backend (Optional)**: Supabase SDK
- **Integration & AI**: OpenRouter API (AI explanations), Exodus Privacy metadata (Tracker detection)

## Implementation Steps
**Total Duration:** 7h 20m 26s

### 1: Configure Gradle, Application Namespace & Dependencies (com.privacyauditor.app, libs.versions.toml, Room, Supabase, Compose Material 3)
- **Status:** COMPLETED
- **Updates:** Configured Gradle, libs.versions.toml, app build.gradle.kts with namespace com.privacyauditor.app, Room, Supabase, Compose Material 3, and AndroidManifest.xml with QUERY_ALL_PACKAGES and INTERNET permissions. Verified build.
- **Acceptance Criteria:**
  - App builds successfully
  - Namespace is com.privacyauditor.app

### 2: Implement Room Database & Entities (InstalledAppEntity, PermissionEntity, ApkComponentEntity, ApkExtractionEntity, TrackerEntity, TrackerMatchEntity, ScanSessionEntity, PrivacyReportEntity, DAOs, AppDatabase)
- **Status:** COMPLETED
- **Updates:** Implemented all Room entities, DAOs, AppDatabase, and Converters in com.privacyauditor.app.data.local.database and data.local.dao. Verified build.
- **Acceptance Criteria:**
  - Database compiles successfully
  - All entities and DAOs are defined

### 3: Implement Installed Apps & Package Scanner (PackageScanner, system/user app discovery, QUERY_ALL_PACKAGES and fallback)
- **Status:** COMPLETED
- **Updates:** Implemented PackageScanner and AppRepository with support for system/user apps, QUERY_ALL_PACKAGES and fallback, split APK paths, and Room caching. Verified build and tests.
- **Acceptance Criteria:**
  - Successfully lists installed apps on device/emulator

### 4: Implement Integrated APK Extractor & Split APK Manager (ApkExtractorEngine, ApkComponentResolver, SplitApkManager, ExtractionManifest, Sha256Calculator, TemporaryFileManager, ZIP export)
- **Status:** COMPLETED
- **Updates:** Implemented Sha256Calculator, TemporaryFileManager, ApkComponentResolver, ExtractionManifest, SplitApkManager, and ApkExtractorEngine with zip packaging for split APKs, manifest.json generation, progress tracking, and error handling. Verified build and tests.
- **Acceptance Criteria:**
  - Extracts base and split APKs, calculates SHA-256 hashes, generates manifest.json

### 5: Implement APK Static Analyzer (Manifest, DEX, native libraries, certificates, static strings)
- **Status:** COMPLETED
- **Updates:** Implemented ManifestAnalyzer, DexAnalyzer, LibraryAnalyzer, CertificateAnalyzer, SdkSignatureMatcher, and StaticAnalysisReport with APK completeness tracking. Verified build and tests.
- **Acceptance Criteria:**
  - Analyzes APK components and extracts package/manifest metadata

### 6: Implement Exodus Tracker Intelligence Engine (ExodusDataSource, TrackerRepository, TrackerMatcher, local tracker signatures)
- **Status:** COMPLETED
- **Updates:** Implemented ExodusDataSource, TrackerDatasetManager, TrackerRepository, and TrackerMatcher with verified tracker metadata and deduplicated matching against DEX components. Verified build and tests.
- **Acceptance Criteria:**
  - Matches known tracker signatures against DEX components

### 7: Implement Permission Intelligence & Privacy Risk Rules Engine (PermissionAnalyzer, RiskRules, PrivacyExposureEngine for Low/Review/High exposure)
- **Status:** COMPLETED
- **Updates:** Implemented Permission Intelligence & Privacy Risk Rules Engine with deterministic risk scoring (Low, Review Recommended, High Exposure). Verified tests and build.
- **Acceptance Criteria:**
  - Calculates deterministic privacy risk exposure levels
- **Duration:** 12h 50m 25s

### 8: Implement OpenRouter AI Explanation Engine & Supabase Cloud Backup (OpenRouterProvider, AiFallbackEngine, SupabaseBackupRepository)
- **Status:** COMPLETED
- **Updates:** Implemented OpenRouter AI explanation engine with fallback templates and optional Supabase backup repository. Verified build and tests.
- **Acceptance Criteria:**
  - Provides AI explanations and optional Supabase backup integration

### 9: Implement Jetpack Compose UI Screens & Navigation (Light Mint Green theme, Splash, Onboarding, Home Dashboard, Installed Apps, App Details with 5 tabs, Deep Scan, Privacy Report, Scan History, Settings, Bottom Navigation)
- **Status:** COMPLETED
- **Updates:** Implemented all 10 Jetpack Compose UI screens with Material 3 Light Mint Green theme, bottom navigation, custom logo with white background, and full interactivity. Verified build and tests.
- **Acceptance Criteria:**
  - All 10 UI screens are fully interactive with Material 3 light mint green + white theme

### 10: Write Unit & Instrumentation Tests & Generate Debug APK (app/build/outputs/apk/debug/app-debug.apk)
- **Status:** COMPLETED
- **Updates:** Wrote unit tests, verified build and test suite, and generated debug APK at app/build/outputs/apk/debug/app-debug.apk.
- **Acceptance Criteria:**
  - Tests pass and debug APK is generated successfully
- **Duration:** N/A

