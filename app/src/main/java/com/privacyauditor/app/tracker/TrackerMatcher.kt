package com.privacyauditor.app.tracker

import com.privacyauditor.app.analyzer.report.CompletenessStatus

data class TrackerMatchResult(
    val trackerId: String,
    val trackerName: String,
    val category: String,
    val company: String?,
    val detectedIn: String, // e.g. "classes.dex (Namespace: ...), Native Library: ..."
    val confidence: Float, // 0.0 to 1.0
    val explanation: String,
    val completenessStatus: CompletenessStatus
)

class TrackerMatcher(private val trackers: List<TrackerMetadata>) {

    fun match(
        namespaces: Set<String>,
        classes: Set<String>,
        libraries: Set<String>,
        manifestComponents: Set<String> = emptySet(),
        completenessStatus: CompletenessStatus = CompletenessStatus.COMPLETE
    ): List<TrackerMatchResult> {
        val resultsMap = mutableMapOf<String, TrackerMatchResult>()

        for (tracker in trackers) {
            val matchedLocations = mutableSetOf<String>()
            var highestConfidence = 0f
            val explanations = mutableListOf<String>()

            // 1. Check code signatures (package namespaces & class patterns)
            for (sig in tracker.codeSignatures) {
                val normalizedSig = sig.replace('.', '/')

                // Check namespaces
                for (ns in namespaces) {
                    val normalizedNs = ns.replace('.', '/')
                    if (normalizedNs.startsWith(normalizedSig) || normalizedNs.contains("/$normalizedSig") || normalizedSig.contains(normalizedNs)) {
                        matchedLocations.add("classes.dex (Namespace: $ns)")
                        highestConfidence = maxOf(highestConfidence, 0.90f)
                        explanations.add("Matched namespace '$ns' with signature '$sig'")
                    }
                }

                // Check classes
                for (cls in classes) {
                    if (cls.contains(normalizedSig, ignoreCase = true) || cls.contains(sig, ignoreCase = true)) {
                        matchedLocations.add("classes.dex (Class Pattern: $sig)")
                        highestConfidence = maxOf(highestConfidence, 0.85f)
                        explanations.add("Matched class pattern '$sig'")
                    }
                }
            }

            // 2. Check native libraries
            for (lib in libraries) {
                for (sig in tracker.codeSignatures) {
                    val simpleLibName = sig.substringAfterLast('.').lowercase()
                    if (lib.lowercase().contains(simpleLibName) || lib.lowercase().contains(tracker.trackerId.lowercase())) {
                        matchedLocations.add("Native Library: $lib")
                        highestConfidence = maxOf(highestConfidence, 0.95f)
                        explanations.add("Matched native library '$lib'")
                    }
                }
            }

            // 3. Check manifest components
            for (comp in manifestComponents) {
                for (sig in tracker.codeSignatures) {
                    if (comp.contains(sig, ignoreCase = true)) {
                        matchedLocations.add("AndroidManifest.xml: $comp")
                        highestConfidence = maxOf(highestConfidence, 0.80f)
                        explanations.add("Matched component '$comp' with signature '$sig'")
                    }
                }
            }

            if (matchedLocations.isNotEmpty()) {
                val detectedInStr = matchedLocations.joinToString(", ")
                val explanationStr = explanations.distinct().joinToString("; ")

                resultsMap[tracker.trackerId] = TrackerMatchResult(
                    trackerId = tracker.trackerId,
                    trackerName = tracker.name,
                    category = tracker.category,
                    company = tracker.company,
                    detectedIn = detectedInStr,
                    confidence = highestConfidence,
                    explanation = explanationStr,
                    completenessStatus = completenessStatus
                )
            }
        }

        return resultsMap.values.sortedByDescending { it.confidence }
    }
}
