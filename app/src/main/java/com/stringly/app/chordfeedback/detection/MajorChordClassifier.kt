package com.stringly.app.chordfeedback.detection

import com.stringly.app.chordfeedback.dsp.ChromaFeatures
import com.stringly.app.chordfeedback.model.ChordDefinition
import com.stringly.app.chordfeedback.model.ChordDefinitions
import com.stringly.app.chordfeedback.model.ChordDetectionResult
import com.stringly.app.chordfeedback.model.ChordFeedbackStatus

/**
 * Pure Kotlin baseline chroma-template classifier for ChordFeedback.
 * Classifies [ChromaFeatures] against the seven supported guitar Major chords:
 * A Major, B Major, C Major, D Major, E Major, F Major, and G Major.
 */
object MajorChordClassifier {

    const val DEFAULT_NOTE_PRESENCE_THRESHOLD = 0.20
    const val DEFAULT_MINIMUM_SIMILARITY = 0.65
    const val DEFAULT_MINIMUM_COMPLETENESS = 1.0 // Requires all 3 triad pitch classes to have energy >= 0.20
    const val DEFAULT_MINIMUM_WINNER_MARGIN = 0.08
    const val DEFAULT_MINIMUM_TOTAL_ENERGY = 1e-6
    const val DEFAULT_UNSUPPORTED_SIMILARITY_THRESHOLD = 0.45

    /**
     * Classifies [features] against [targetChord] and all supported Major chords in [ChordDefinitions.SEVEN_MAJOR_CHORDS].
     *
     * @param features [ChromaFeatures] 12-dimensional pitch-class energy vector from Stage 4B.
     * @param targetChord Target [ChordDefinition] expected by the user.
     * @return [ChordDetectionResult] containing similarity score, completeness score, detected chord name, and status.
     */
    fun classify(
        features: ChromaFeatures,
        targetChord: ChordDefinition,
        notePresenceThreshold: Double = DEFAULT_NOTE_PRESENCE_THRESHOLD,
        minimumSimilarity: Double = DEFAULT_MINIMUM_SIMILARITY,
        minimumCompleteness: Double = DEFAULT_MINIMUM_COMPLETENESS,
        minimumWinnerMargin: Double = DEFAULT_MINIMUM_WINNER_MARGIN,
        minimumTotalEnergy: Double = DEFAULT_MINIMUM_TOTAL_ENERGY,
        unsupportedSimilarityThreshold: Double = DEFAULT_UNSUPPORTED_SIMILARITY_THRESHOLD
    ): ChordDetectionResult {

        // 1. Validate Target Chord
        val isSupportedTarget = ChordDefinitions.SEVEN_MAJOR_CHORDS.any {
            it.rootNote.equals(targetChord.rootNote, ignoreCase = true)
        }
        require(isSupportedTarget) {
            "Target chord '${targetChord.fullName}' (${targetChord.rootNote}) is not among the seven supported Major chords (A-G)"
        }

        // 2. Validate ChromaFeatures Input
        val energies = features.energiesByPitchClass
        val normalized = features.normalizedByPitchClass

        require(energies.size == 12 && normalized.size == 12) {
            "ChromaFeatures energy arrays must contain exactly 12 elements, got energies=${energies.size}, normalized=${normalized.size}"
        }

        require(energies.all { it.isFinite() && it >= 0.0 }) {
            "All elements in energiesByPitchClass must be finite and non-negative"
        }

        require(normalized.all { it.isFinite() && it in 0.0..1.0 }) {
            "All elements in normalizedByPitchClass must be finite and in range [0.0, 1.0]"
        }

        require(features.totalEnergy.isFinite() && features.totalEnergy >= 0.0) {
            "totalEnergy must be finite and non-negative, got ${features.totalEnergy}"
        }

        // 3. Validate Supported Triad Templates
        for (supported in ChordDefinitions.SEVEN_MAJOR_CHORDS) {
            val triads = supported.triadPitchClasses
            require(triads.size == 3 && triads.distinct().size == 3 && triads.all { it in 0..11 }) {
                "Supported chord ${supported.fullName} must have exactly 3 unique pitch classes in 0..11, got $triads"
            }
        }

        // 4. Signal Availability Check (Silence or unusable audio)
        val totalNormSum = normalized.sum()
        if (features.totalEnergy <= minimumTotalEnergy || totalNormSum <= 1e-12) {
            return ChordDetectionResult(
                targetChord = targetChord,
                detectedChordName = null,
                triadCompletenessScore = 0f,
                chordSimilarityScore = 0f,
                signalQualityScore = 0f, // Provisional signal-presence indicator
                status = ChordFeedbackStatus.UNCLEAR
            )
        }

        // 5. Template Matching & Scoring
        data class CandidateScore(
            val chord: ChordDefinition,
            val completeness: Double,
            val similarity: Double
        )

        val candidateScores = ChordDefinitions.SEVEN_MAJOR_CHORDS.map { chord ->
            val triads = chord.triadPitchClasses

            // A. Triad Completeness: count of triad pitch classes with normalized energy >= notePresenceThreshold
            val presentCount = triads.count { pc -> normalized[pc] >= notePresenceThreshold }
            val completeness = (presentCount / 3.0).coerceIn(0.0, 1.0)

            // B. Chord Similarity: sum(normalized energies of expected triad notes) / sum(all 12 chroma energies)
            val triadEnergySum = triads.sumOf { pc -> normalized[pc] }
            val similarity = if (totalNormSum > 1e-12) (triadEnergySum / totalNormSum).coerceIn(0.0, 1.0) else 0.0

            CandidateScore(chord, completeness, similarity)
        }

        // Rank candidates primarily by similarity, secondarily by completeness
        val sortedCandidates = candidateScores.sortedWith(
            compareByDescending<CandidateScore> { it.similarity }
                .thenByDescending { it.completeness }
        )

        val best = sortedCandidates[0]
        val secondBest = sortedCandidates.getOrNull(1)

        val winnerMargin = if (secondBest != null) best.similarity - secondBest.similarity else best.similarity

        // 6. Decision Rules
        val isConfidentWinner = best.similarity >= minimumSimilarity &&
                best.completeness >= minimumCompleteness &&
                winnerMargin >= minimumWinnerMargin

        val distinctNotesPresent = normalized.count { it >= notePresenceThreshold }

        val signalQualityIndicator = if (features.totalEnergy > minimumTotalEnergy) 1.0f else 0.0f

        if (isConfidentWinner) {
            val isMatchTarget = best.chord.rootNote.equals(targetChord.rootNote, ignoreCase = true)
            val finalStatus = if (isMatchTarget) ChordFeedbackStatus.CORRECT else ChordFeedbackStatus.INCORRECT

            return ChordDetectionResult(
                targetChord = targetChord,
                detectedChordName = best.chord.fullName,
                triadCompletenessScore = best.completeness.toFloat(),
                chordSimilarityScore = best.similarity.toFloat(),
                signalQualityScore = signalQualityIndicator,
                status = finalStatus
            )
        } else {
            // Check if signal has >= 3 clear pitch classes but poorly matches all supported Major templates
            val isUnsupportedPattern = distinctNotesPresent >= 3 &&
                    best.similarity < unsupportedSimilarityThreshold

            val finalStatus = if (isUnsupportedPattern) ChordFeedbackStatus.UNSUPPORTED else ChordFeedbackStatus.UNCLEAR

            return ChordDetectionResult(
                targetChord = targetChord,
                detectedChordName = null,
                triadCompletenessScore = best.completeness.toFloat(),
                chordSimilarityScore = best.similarity.toFloat(),
                signalQualityScore = signalQualityIndicator,
                status = finalStatus
            )
        }
    }
}
