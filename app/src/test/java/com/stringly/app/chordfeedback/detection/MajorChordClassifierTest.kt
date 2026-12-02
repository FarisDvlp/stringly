package com.stringly.app.chordfeedback.detection

import com.stringly.app.chordfeedback.dsp.ChromaFeatures
import com.stringly.app.chordfeedback.model.ChordDefinition
import com.stringly.app.chordfeedback.model.ChordDefinitions
import com.stringly.app.chordfeedback.model.ChordFeedbackStatus
import com.stringly.app.chordfeedback.model.ChordVoicing
import org.junit.Assert.*
import org.junit.Test

class MajorChordClassifierTest {

    private fun createSyntheticChroma(
        vararg activePitchClasses: Int,
        activeEnergy: Double = 1.0,
        backgroundNoise: Double = 0.01
    ): ChromaFeatures {
        val raw = DoubleArray(12) { backgroundNoise }
        for (pc in activePitchClasses) {
            raw[pc] = activeEnergy
        }
        val total = raw.sum()
        val maxE = raw.maxOrNull() ?: 0.0
        val norm = DoubleArray(12)
        if (maxE > 1e-12 && total > 1e-12) {
            for (i in 0 until 12) {
                norm[i] = (raw[i] / maxE).coerceIn(0.0, 1.0)
            }
        }
        return ChromaFeatures(
            energiesByPitchClass = raw,
            normalizedByPitchClass = norm,
            totalEnergy = total
        )
    }

    @Test
    fun testCorrectlyIdentifiesAMajor() {
        // A Major triad: A=9, C#=1, E=4
        val chroma = createSyntheticChroma(9, 1, 4)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.A_MAJOR)

        assertEquals(ChordFeedbackStatus.CORRECT, result.status)
        assertEquals("A Major", result.detectedChordName)
        assertEquals(1.0f, result.triadCompletenessScore, 0.001f)
        assertTrue(result.chordSimilarityScore > 0.9f)
    }

    @Test
    fun testCorrectlyIdentifiesBMajor() {
        // B Major triad: B=11, D#=3, F#=6
        val chroma = createSyntheticChroma(11, 3, 6)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.B_MAJOR)

        assertEquals(ChordFeedbackStatus.CORRECT, result.status)
        assertEquals("B Major", result.detectedChordName)
        assertEquals(1.0f, result.triadCompletenessScore, 0.001f)
        assertTrue(result.chordSimilarityScore > 0.9f)
    }

    @Test
    fun testCorrectlyIdentifiesCMajor() {
        // C Major triad: C=0, E=4, G=7
        val chroma = createSyntheticChroma(0, 4, 7)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.C_MAJOR)

        assertEquals(ChordFeedbackStatus.CORRECT, result.status)
        assertEquals("C Major", result.detectedChordName)
        assertEquals(1.0f, result.triadCompletenessScore, 0.001f)
        assertTrue(result.chordSimilarityScore > 0.9f)
    }

    @Test
    fun testCorrectlyIdentifiesDMajor() {
        // D Major triad: D=2, F#=6, A=9
        val chroma = createSyntheticChroma(2, 6, 9)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.D_MAJOR)

        assertEquals(ChordFeedbackStatus.CORRECT, result.status)
        assertEquals("D Major", result.detectedChordName)
        assertEquals(1.0f, result.triadCompletenessScore, 0.001f)
        assertTrue(result.chordSimilarityScore > 0.9f)
    }

    @Test
    fun testCorrectlyIdentifiesEMajor() {
        // E Major triad: E=4, G#=8, B=11
        val chroma = createSyntheticChroma(4, 8, 11)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.E_MAJOR)

        assertEquals(ChordFeedbackStatus.CORRECT, result.status)
        assertEquals("E Major", result.detectedChordName)
        assertEquals(1.0f, result.triadCompletenessScore, 0.001f)
        assertTrue(result.chordSimilarityScore > 0.9f)
    }

    @Test
    fun testCorrectlyIdentifiesFMajor() {
        // F Major triad: F=5, A=9, C=0
        val chroma = createSyntheticChroma(5, 9, 0)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.F_MAJOR)

        assertEquals(ChordFeedbackStatus.CORRECT, result.status)
        assertEquals("F Major", result.detectedChordName)
        assertEquals(1.0f, result.triadCompletenessScore, 0.001f)
        assertTrue(result.chordSimilarityScore > 0.9f)
    }

    @Test
    fun testCorrectlyIdentifiesGMajor() {
        // G Major triad: G=7, B=11, D=2
        val chroma = createSyntheticChroma(7, 11, 2)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.G_MAJOR)

        assertEquals(ChordFeedbackStatus.CORRECT, result.status)
        assertEquals("G Major", result.detectedChordName)
        assertEquals(1.0f, result.triadCompletenessScore, 0.001f)
        assertTrue(result.chordSimilarityScore > 0.9f)
    }

    @Test
    fun testReturnsCorrectWhenDetectedChordMatchesTarget() {
        // Played C Major (0, 4, 7), Target C Major
        val chroma = createSyntheticChroma(0, 4, 7)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.C_MAJOR)

        assertEquals(ChordFeedbackStatus.CORRECT, result.status)
        assertEquals("C Major", result.detectedChordName)
        assertEquals("C Major", result.targetChord.fullName)
    }

    @Test
    fun testReturnsIncorrectWhenDifferentSupportedMajorChordIsDetected() {
        // Played G Major (7, 11, 2), Target C Major
        val chroma = createSyntheticChroma(7, 11, 2)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.C_MAJOR)

        assertEquals(ChordFeedbackStatus.INCORRECT, result.status)
        assertEquals("G Major", result.detectedChordName)
        assertEquals("C Major", result.targetChord.fullName)
    }

    @Test
    fun testReturnsUnclearForSilence() {
        val silentChroma = ChromaFeatures(
            energiesByPitchClass = DoubleArray(12) { 0.0 },
            normalizedByPitchClass = DoubleArray(12) { 0.0 },
            totalEnergy = 0.0
        )
        val result = MajorChordClassifier.classify(silentChroma, ChordDefinitions.C_MAJOR)

        assertEquals(ChordFeedbackStatus.UNCLEAR, result.status)
        assertNull(result.detectedChordName)
        assertEquals(0.0f, result.signalQualityScore, 0.0001f)
    }

    @Test
    fun testReturnsUnclearForSingleDetectedPitchClass() {
        // Single note A (PC 9)
        val chroma = createSyntheticChroma(9)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.A_MAJOR)

        assertEquals(ChordFeedbackStatus.UNCLEAR, result.status)
        assertNull(result.detectedChordName)
    }

    @Test
    fun testReturnsUnclearForIncompleteOrAmbiguousChordEvidence() {
        // Incomplete dyad: A=9 and E=4 without C#=1
        val chroma = createSyntheticChroma(9, 4)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.A_MAJOR)

        assertEquals(ChordFeedbackStatus.UNCLEAR, result.status)
        assertNull(result.detectedChordName)
    }

    @Test
    fun testReturnsUnsupportedForThreeOrMorePitchClassesMatchingNoSupportedTemplate() {
        // Synthetic non-Major pitch classes: D#=3, G#=8, A#=10 (3 distinct notes, max similarity < 0.45)
        val chroma = createSyntheticChroma(3, 8, 10, backgroundNoise = 0.0)
        val result = MajorChordClassifier.classify(chroma, ChordDefinitions.C_MAJOR)

        assertEquals(ChordFeedbackStatus.UNSUPPORTED, result.status)
        assertNull(result.detectedChordName)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectsInvalidChromaArrayDimensions() {
        val invalidChroma = ChromaFeatures(
            energiesByPitchClass = DoubleArray(10) { 1.0 },
            normalizedByPitchClass = DoubleArray(12) { 0.1 },
            totalEnergy = 10.0
        )
        MajorChordClassifier.classify(invalidChroma, ChordDefinitions.C_MAJOR)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectsNanInfiniteOrNegativeInputEnergies() {
        val invalidEnergies = DoubleArray(12) { 1.0 }
        invalidEnergies[0] = Double.NaN
        val invalidChroma = ChromaFeatures(
            energiesByPitchClass = invalidEnergies,
            normalizedByPitchClass = DoubleArray(12) { 0.1 },
            totalEnergy = 10.0
        )
        MajorChordClassifier.classify(invalidChroma, ChordDefinitions.C_MAJOR)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectsInvalidNormalizedEnergyValues() {
        val invalidNorm = DoubleArray(12) { 0.1 }
        invalidNorm[0] = 1.5 // Out of [0.0, 1.0]
        val invalidChroma = ChromaFeatures(
            energiesByPitchClass = DoubleArray(12) { 1.0 },
            normalizedByPitchClass = invalidNorm,
            totalEnergy = 10.0
        )
        MajorChordClassifier.classify(invalidChroma, ChordDefinitions.C_MAJOR)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectsTargetChordOutsideSupportedSevenMajorChords() {
        val unsupportedTarget = ChordDefinition(
            rootNote = "Am",
            quality = "Minor",
            fullName = "A Minor",
            triadPitchClasses = listOf(9, 0, 4),
            voicing = ChordVoicing("x02210", listOf(-1, 0, 2, 2, 1, 0), emptyList()),
            audioAssetPath = "audio/chord_feedback/a_minor.wav"
        )
        val validChroma = createSyntheticChroma(0, 4, 7)
        MajorChordClassifier.classify(validChroma, unsupportedTarget)
    }
}
