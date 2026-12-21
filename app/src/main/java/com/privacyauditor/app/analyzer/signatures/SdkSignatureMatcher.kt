package com.privacyauditor.app.analyzer.signatures

object SdkSignatureMatcher {
    val knownSdks = listOf(
        SdkDefinition(
            name = "Google Mobile Ads (AdMob)",
            category = "Advertising",
            packageNames = listOf("com.google.android.gms.ads", "com.google.ads"),
            classPatterns = listOf("Lcom/google/android/gms/ads/")
        ),
        SdkDefinition(
            name = "Firebase Analytics",
            category = "Analytics",
            packageNames = listOf("com.google.firebase.analytics", "com.google.android.gms.measurement"),
            classPatterns = listOf("Lcom/google/firebase/analytics/", "Lcom/google/android/gms/measurement/")
        ),
        SdkDefinition(
            name = "Firebase Crashlytics",
            category = "Crash Reporting",
            packageNames = listOf("com.google.firebase.crashlytics"),
            libraryNames = listOf("libcrashlytics.so"),
            classPatterns = listOf("Lcom/google/firebase/crashlytics/")
        ),
        SdkDefinition(
            name = "Facebook SDK / Meta",
            category = "Social / Analytics",
            packageNames = listOf("com.facebook.sdk", "com.facebook.ads", "com.facebook.login", "com.facebook.appevents"),
            libraryNames = listOf("libfacebook.so", "libfbgloginit.so", "libfolly_json.so"),
            classPatterns = listOf("Lcom/facebook/")
        ),
        SdkDefinition(
            name = "AppsFlyer",
            category = "Attribution / Analytics",
            packageNames = listOf("com.appsflyer"),
            classPatterns = listOf("Lcom/appsflyer/")
        ),
        SdkDefinition(
            name = "Adjust",
            category = "Attribution / Analytics",
            packageNames = listOf("com.adjust.sdk"),
            classPatterns = listOf("Lcom/adjust/sdk/")
        ),
        SdkDefinition(
            name = "Amplitude",
            category = "Analytics",
            packageNames = listOf("com.amplitude"),
            classPatterns = listOf("Lcom/amplitude/")
        ),
        SdkDefinition(
            name = "Mixpanel",
            category = "Analytics",
            packageNames = listOf("com.mixpanel.android"),
            classPatterns = listOf("Lcom/mixpanel/android/")
        ),
        SdkDefinition(
            name = "Stripe",
            category = "Payment",
            packageNames = listOf("com.stripe.android"),
            classPatterns = listOf("Lcom/stripe/android/")
        ),
        SdkDefinition(
            name = "Unity Ads",
            category = "Advertising",
            packageNames = listOf("com.unity3d.services", "com.unity3d.ads"),
            libraryNames = listOf("libunity.so"),
            classPatterns = listOf("Lcom/unity3d/ads/", "Lcom/unity3d/services/")
        ),
        SdkDefinition(
            name = "AppLovin",
            category = "Advertising",
            packageNames = listOf("com.applovin"),
            classPatterns = listOf("Lcom/applovin/")
        ),
        SdkDefinition(
            name = "Sentry",
            category = "Crash Reporting",
            packageNames = listOf("io.sentry"),
            classPatterns = listOf("Lio/sentry/")
        ),
        SdkDefinition(
            name = "Branch Metrics",
            category = "Attribution",
            packageNames = listOf("io.branch.referral"),
            classPatterns = listOf("Lio/branch/referral/")
        )
    )

    fun matchSdks(
        namespaces: Set<String>,
        classes: Set<String>,
        libraries: Set<String>
    ): List<SdkMatch> {
        val matches = mutableMapOf<String, SdkMatch>()

        for (sdk in knownSdks) {
            // Check package namespaces
            for (ns in namespaces) {
                val normalizedNs = ns.replace('.', '/')
                for (pkg in sdk.packageNames) {
                    val normalizedPkg = pkg.replace('.', '/')
                    if (normalizedNs.startsWith(normalizedPkg) || normalizedNs.contains("/$normalizedPkg")) {
                        matches[sdk.name] = SdkMatch(sdk.name, sdk.category, "Package Namespace: $ns")
                        break
                    }
                }
                if (matches.containsKey(sdk.name)) break
            }

            // Check classes
            if (!matches.containsKey(sdk.name)) {
                for (cls in classes) {
                    for (pattern in sdk.classPatterns) {
                        if (cls.contains(pattern)) {
                            matches[sdk.name] = SdkMatch(sdk.name, sdk.category, "Class Pattern: $pattern")
                            break
                        }
                    }
                    if (matches.containsKey(sdk.name)) break
                }
            }

            // Check libraries
            if (!matches.containsKey(sdk.name)) {
                for (lib in libraries) {
                    for (targetLib in sdk.libraryNames) {
                        if (lib.equals(targetLib, ignoreCase = true) || lib.contains(targetLib, ignoreCase = true)) {
                            matches[sdk.name] = SdkMatch(sdk.name, sdk.category, "Native Library: $lib")
                            break
                        }
                    }
                    if (matches.containsKey(sdk.name)) break
                }
            }
        }

        return matches.values.toList()
    }
}
