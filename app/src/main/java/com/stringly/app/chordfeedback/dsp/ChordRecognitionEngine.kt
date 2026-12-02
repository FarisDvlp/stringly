package com.stringly.app.chordfeedback.dsp

import com.stringly.app.chordfeedback.model.ChordDefinition
import com.stringly.app.chordfeedback.model.ChordDefinitions
import com.stringly.app.chordfeedback.model.ChordDetectionResult
import com.stringly.app.chordfeedback.model.ChordFeedbackStatus
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class ChordEvaluationResult(
    val targetChord: ChordDefinition,
    val score: Int,
    val passed: Boolean,
    val status: ChordFeedbackStatus,
    val detectedChordName: String?,
    val triadCompletenessScore: Float,
    val chordSimilarityScore: Float,
    val signalQualityScore: Float,
    val feedbackMessage: String,
    val chromaProfile: FloatArray = FloatArray(12)
) {
    fun toDetectionResult(): ChordDetectionResult {
        return ChordDetectionResult(
            targetChord = targetChord,
            detectedChordName = detectedChordName,
            triadCompletenessScore = triadCompletenessScore,
            chordSimilarityScore = chordSimilarityScore,
            signalQualityScore = signalQualityScore,
            status = status
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ChordEvaluationResult
        return targetChord == other.targetChord &&
                score == other.score &&
                passed == other.passed &&
                status == other.status &&
                detectedChordName == other.detectedChordName &&
                triadCompletenessScore == other.triadCompletenessScore &&
                chordSimilarityScore == other.chordSimilarityScore &&
                signalQualityScore == other.signalQualityScore &&
                feedbackMessage == other.feedbackMessage &&
                chromaProfile.contentEquals(other.chromaProfile)
    }

    override fun hashCode(): Int {
        var result = targetChord.hashCode()
        result = 31 * result + score
        result = 31 * result + passed.hashCode()
        result = 31 * result + status.hashCode()
        result = 31 * result + (detectedChordName?.hashCode() ?: 0)
        result = 31 * result + triadCompletenessScore.hashCode()
        result = 31 * result + chordSimilarityScore.hashCode()
        result = 31 * result + signalQualityScore.hashCode()
        result = 31 * result + feedbackMessage.hashCode()
        result = 31 * result + chromaProfile.contentHashCode()
        return result
    }
}

/**
 * Pure-Kotlin on-device FFT + 12-bin Chromagram chord recognition and 0-100 scoring engine.
 *
 * Currently scoped to A-G Major chords ([ChordDefinitions.SEVEN_MAJOR_CHORDS]), while
 * comparing against all 12 Major and 12 Minor harmonic templates so incorrect chords
 * (including minor chords like Am vs A Major) are accurately penalized and identified.
 */
object ChordRecognitionEngine {

    const val PASSING_SCORE = 80
    const val FFT_SIZE = 8192
    const val HOP_SIZE = 4096

    private const val MIN_FREQ_HZ = 75.0
    private const val MAX_FREQ_HZ = 2200.0
    private const val PCM_FULL_SCALE = 32768.0f
    private const val CLIPPING_THRESHOLD = 32760
    private const val MIN_SIGNAL_RMS = 0.010f
    private const val OPTIMAL_SIGNAL_RMS = 0.040f
    private const val ATTACK_SKIP_SECONDS = 0.08

    private val PITCH_CLASS_NAMES = arrayOf(
        "C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"
    )

    private data class ChordTemplate(
        val name: String,
        val rootPitchClass: Int,
        val isMajor: Boolean,
        val triadPitchClasses: List<Int>,
        val vector: FloatArray
    )

    private val hannWindow: FloatArray = FloatArray(FFT_SIZE) { i ->
        (0.5 * (1.0 - cos(2.0 * PI * i / (FFT_SIZE - 1)))).toFloat()
    }

    private val allTemplates: List<ChordTemplate> = buildChordTemplates()

    /**
     * Evaluates a captured PCM audio window (~1.2s of sustained strum) against [targetChord].
     */
    fun evaluatePcmWindow(
        samples: ShortArray,
        sampleRate: Int,
        targetChord: ChordDefinition
    ): ChordEvaluationResult {
        if (samples.size < FFT_SIZE / 2 || sampleRate <= 0) {
            return ChordEvaluationResult(
                targetChord = targetChord,
                score = 0,
                passed = false,
                status = ChordFeedbackStatus.UNCLEAR,
                detectedChordName = null,
                triadCompletenessScore = 0f,
                chordSimilarityScore = 0f,
                signalQualityScore = 0f,
                feedbackMessage = "Audio window was too short. Strum ${targetChord.fullName} and let it ring."
            )
        }

        // Skip brief pick-attack transient when the window has enough sustain
        val attackSkipSamples = (sampleRate * ATTACK_SKIP_SECONDS).toInt()
        val startIdx = if (samples.size > attackSkipSamples + FFT_SIZE) attackSkipSamples else 0
        val usableLength = samples.size - startIdx

        // Measure overall RMS, DC offset, and clipping ratio on the analyzed segment
        var meanSum = 0.0
        for (i in startIdx until samples.size) {
            meanSum += samples[i].toDouble()
        }
        val dcOffset = meanSum / usableLength

        var sumSq = 0.0
        var clippedCount = 0
        for (i in startIdx until samples.size) {
            val raw = samples[i].toInt()
            if (abs(raw) >= CLIPPING_THRESHOLD) {
                clippedCount++
            }
            val centered = (raw - dcOffset) / PCM_FULL_SCALE
            sumSq += centered * centered
        }

        val rms = sqrt(sumSq / usableLength).toFloat()
        val clipRatio = clippedCount.toFloat() / usableLength.toFloat()

        if (rms < MIN_SIGNAL_RMS) {
            return ChordEvaluationResult(
                targetChord = targetChord,
                score = 0,
                passed = false,
                status = ChordFeedbackStatus.UNCLEAR,
                detectedChordName = null,
                triadCompletenessScore = 0f,
                chordSimilarityScore = 0f,
                signalQualityScore = (rms / MIN_SIGNAL_RMS).coerceIn(0f, 0.3f),
                feedbackMessage = "Signal too quiet — strum ${targetChord.fullName} a little louder near the mic."
            )
        }

        val chroma = extractChromagram(samples, startIdx, sampleRate, dcOffset)
        val chromaL1 = chroma.sum()
        if (chromaL1 <= 1e-6f) {
            return ChordEvaluationResult(
                targetChord = targetChord,
                score = 0,
                passed = false,
                status = ChordFeedbackStatus.UNCLEAR,
                detectedChordName = null,
                triadCompletenessScore = 0f,
                chordSimilarityScore = 0f,
                signalQualityScore = 0f,
                feedbackMessage = "Could not detect clear guitar notes. Try strumming again cleanly."
            )
        }

        val chromaL2Norm = l2Normalize(chroma)
        val chromaL1Norm = FloatArray(12) { chroma[it] / chromaL1 }

        // Spectral/chroma concentration check to reject white noise / flat broadband hum
        // Uniform 12-bin chroma has max ~0.0833 and L2-norm of L1-vector = 1/sqrt(12) = 0.2887.
        // A real guitar chord concentrates energy into ~3-5 bins (L2 of L1 >= ~0.42).
        var l1SqSum = 0f
        for (v in chromaL1Norm) l1SqSum += v * v
        val chromaConcentration = sqrt(l1SqSum) // 0.289 (flat noise) .. 1.0 (single pitch)
        val tonalityFactor = ((chromaConcentration - 0.32f) / 0.16f).coerceIn(0f, 1f)

        val rmsQuality = ((rms - MIN_SIGNAL_RMS) / (OPTIMAL_SIGNAL_RMS - MIN_SIGNAL_RMS))
            .coerceIn(0.45f, 1.0f)
        val clipPenalty = (1f - (clipRatio * 6f)).coerceIn(0.55f, 1f)
        val signalQualityScore = (rmsQuality * clipPenalty * (0.35f + 0.65f * tonalityFactor))
            .coerceIn(0f, 1f)

        if (tonalityFactor < 0.20f) {
            return ChordEvaluationResult(
                targetChord = targetChord,
                score = (tonalityFactor * 60f).roundToInt().coerceIn(0, 25),
                passed = false,
                status = ChordFeedbackStatus.UNCLEAR,
                detectedChordName = null,
                triadCompletenessScore = 0f,
                chordSimilarityScore = 0f,
                signalQualityScore = signalQualityScore,
                feedbackMessage = "Too much background noise — strum ${targetChord.fullName} cleanly and let it ring.",
                chromaProfile = chromaL1Norm
            )
        }

        // Compare against target template and all distractor templates
        if (targetChord.triadPitchClasses.size < 3) {
            return ChordEvaluationResult(
                targetChord = targetChord,
                score = 0,
                passed = false,
                status = ChordFeedbackStatus.UNCLEAR,
                detectedChordName = null,
                triadCompletenessScore = 0f,
                chordSimilarityScore = 0f,
                signalQualityScore = signalQualityScore,
                feedbackMessage = "Unsupported chord definition for ${targetChord.fullName}.",
                chromaProfile = chromaL1Norm
            )
        }

        val targetTemplate = allTemplates.firstOrNull { it.isMajor && it.name == targetChord.fullName }
            ?: buildCustomTemplate(targetChord)
        val targetSimilarity = cosineSimilarity(chromaL2Norm, targetTemplate.vector).coerceIn(0f, 1f)

        var bestOverallTemplate = targetTemplate
        var bestOverallSim = targetSimilarity
        var bestOtherTemplate: ChordTemplate? = null
        var bestOtherSim = -1f

        for (template in allTemplates) {
            val sim = cosineSimilarity(chromaL2Norm, template.vector).coerceIn(0f, 1f)
            if (sim > bestOverallSim) {
                bestOverallSim = sim
                bestOverallTemplate = template
            }
            if (template !== targetTemplate &&
                template.triadPitchClasses != targetTemplate.triadPitchClasses &&
                sim > bestOtherSim
            ) {
                bestOtherSim = sim
                bestOtherTemplate = template
            }
        }

        // Triad completeness: every one of the 3 triad pitch classes (root, 3rd, 5th) must be present
        val triad = targetChord.triadPitchClasses
        val rootEnergy = chromaL1Norm[triad[0]]
        val thirdEnergy = chromaL1Norm[triad[1]]
        val fifthEnergy = chromaL1Norm[triad[2]]
        val triadEnergySum = rootEnergy + thirdEnergy + fifthEnergy

        // Each note should carry a healthy share relative to ideal balanced triad (~0.25+ each,
        // allowing natural guitar voicing imbalance where some strings are doubled).
        val rootPresence = (rootEnergy / 0.14f).coerceIn(0f, 1f)
        val thirdPresence = (thirdEnergy / 0.10f).coerceIn(0f, 1f)
        val fifthPresence = (fifthEnergy / 0.12f).coerceIn(0f, 1f)
        val noteBalance = (rootPresence * thirdPresence * fifthPresence).toDouble().pow(1.0 / 3.0).toFloat()
        val inTriadConcentration = (triadEnergySum / 0.72f).coerceIn(0f, 1f)
        val triadCompletenessScore = (0.60f * noteBalance + 0.40f * inTriadConcentration).coerceIn(0f, 1f)

        // Discrimination factor: if another chord fits better than the target, penalize sharply
        val margin = targetSimilarity - bestOtherSim
        val discriminationFactor = when {
            margin >= 0.08f -> 1.0f
            margin >= 0.0f -> 0.88f + (margin / 0.08f) * 0.12f
            else -> (1.0f + margin * 3.8f).coerceIn(0.15f, 0.85f)
        }

        // Combined weighted score (0..100)
        // Target similarity (50%) + triad completeness (35%) + signal quality (15%), scaled by discrimination
        val rawCombined = (
            0.50f * targetSimilarity +
            0.35f * triadCompletenessScore +
            0.15f * signalQualityScore
        ) * discriminationFactor

        // Gentle calibration curve so a clean genuine strum lands reliably in 84..98,
        // while missing triad tones or wrong chords remain strictly below 80.
        val calibratedScore = (rawCombined * 112f).roundToInt().coerceIn(0, 100)
        val passed = calibratedScore >= PASSING_SCORE

        val status = when {
            passed -> ChordFeedbackStatus.CORRECT
            signalQualityScore < 0.35f -> ChordFeedbackStatus.UNCLEAR
            else -> ChordFeedbackStatus.INCORRECT
        }

        val detectedName = if (bestOverallSim >= 0.55f) bestOverallTemplate.name else null

        val feedbackMessage = buildFeedbackMessage(
            targetChord = targetChord,
            score = calibratedScore,
            passed = passed,
            detectedName = detectedName,
            bestOtherTemplate = bestOtherTemplate,
            margin = margin,
            rootPresence = rootPresence,
            thirdPresence = thirdPresence,
            fifthPresence = fifthPresence,
            clipRatio = clipRatio
        )

        return ChordEvaluationResult(
            targetChord = targetChord,
            score = calibratedScore,
            passed = passed,
            status = status,
            detectedChordName = detectedName,
            triadCompletenessScore = triadCompletenessScore,
            chordSimilarityScore = targetSimilarity,
            signalQualityScore = signalQualityScore,
            feedbackMessage = feedbackMessage,
            chromaProfile = chromaL1Norm
        )
    }

    private fun buildFeedbackMessage(
        targetChord: ChordDefinition,
        score: Int,
        passed: Boolean,
        detectedName: String?,
        bestOtherTemplate: ChordTemplate?,
        margin: Float,
        rootPresence: Float,
        thirdPresence: Float,
        fifthPresence: Float,
        clipRatio: Float
    ): String {
        if (passed) {
            return when {
                score >= 93 -> "Spot on! Clean, resonant ${targetChord.fullName}."
                else -> "Passed! Solid ${targetChord.fullName} — added to your learned chords."
            }
        }

        if (clipRatio > 0.05f) {
            return "Audio clipped slightly — step back a little from the mic and strum again."
        }

        if (margin < -0.04f && detectedName != null && detectedName != targetChord.fullName) {
            return "Sounds closer to $detectedName. Check your fingers for ${targetChord.fullName}."
        }

        val triad = targetChord.triadPitchClasses
        val weakestNote = when {
            thirdPresence <= rootPresence && thirdPresence <= fifthPresence && thirdPresence < 0.65f ->
                PITCH_CLASS_NAMES[triad[1]]
            rootPresence <= thirdPresence && rootPresence <= fifthPresence && rootPresence < 0.65f ->
                PITCH_CLASS_NAMES[triad[0]]
            fifthPresence < 0.65f ->
                PITCH_CLASS_NAMES[triad[2]]
            else -> null
        }

        if (weakestNote != null) {
            return "Almost there! Make sure the $weakestNote string rings clearly without muting."
        }

        if (bestOtherTemplate != null && margin < 0.02f) {
            return "Close! Keep muted strings quiet so ${targetChord.fullName} stands out cleanly."
        }

        return "Keep going — press firmly behind the frets and let ${targetChord.fullName} ring out."
    }

    internal fun extractChromagram(
        samples: ShortArray,
        startIdx: Int,
        sampleRate: Int,
        dcOffset: Double
    ): FloatArray {
        val chroma = FloatArray(12)
        val real = DoubleArray(FFT_SIZE)
        val imag = DoubleArray(FFT_SIZE)
        val magnitudes = DoubleArray(FFT_SIZE / 2)

        val minBin = ((MIN_FREQ_HZ * FFT_SIZE) / sampleRate).toInt().coerceAtLeast(1)
        val maxBin = ((MAX_FREQ_HZ * FFT_SIZE) / sampleRate).toInt().coerceAtMost(FFT_SIZE / 2 - 2)

        var frameStart = startIdx
        var frameCount = 0

        while (frameStart < samples.size) {
            val remaining = samples.size - frameStart
            if (frameCount > 0 && remaining < FFT_SIZE / 2) {
                break
            }

            var frameSq = 0.0
            for (i in 0 until FFT_SIZE) {
                val sample = if (frameStart + i < samples.size) {
                    (samples[frameStart + i].toDouble() - dcOffset) / PCM_FULL_SCALE
                } else {
                    0.0
                }
                frameSq += sample * sample
                real[i] = sample * hannWindow[i]
                imag[i] = 0.0
            }

            val frameRms = sqrt(frameSq / FFT_SIZE)
            if (frameRms >= MIN_SIGNAL_RMS * 0.5) {
                fftRadix2(real, imag)

                for (bin in (minBin - 1).coerceAtLeast(0)..(maxBin + 1)) {
                    magnitudes[bin] = sqrt(real[bin] * real[bin] + imag[bin] * imag[bin])
                }

                for (bin in minBin..maxBin) {
                    val mag = magnitudes[bin]
                    if (mag <= 1e-6) continue
                    // Local spectral peak picking suppresses broadband noise and spectral leakage skirts
                    if (mag < magnitudes[bin - 1] || mag < magnitudes[bin + 1]) continue

                    // Parabolic interpolation for sub-bin frequency accuracy
                    val left = magnitudes[bin - 1]
                    val right = magnitudes[bin + 1]
                    val denom = left - 2.0 * mag + right
                    val delta = if (abs(denom) > 1e-12) {
                        (0.5 * (left - right) / denom).coerceIn(-0.5, 0.5)
                    } else {
                        0.0
                    }

                    val freq = (bin + delta) * sampleRate / FFT_SIZE
                    if (freq < MIN_FREQ_HZ || freq > MAX_FREQ_HZ) continue

                    val midi = 69.0 + 12.0 * (ln(freq / 440.0) / ln(2.0))
                    val nearestMidi = midi.roundToInt()
                    val diff = midi - nearestMidi // -0.5 .. 0.5 semitones

                    // Gaussian tuning tolerance (~28 cents sigma)
                    val tuningWeight = exp(-0.5 * (diff / 0.28) * (diff / 0.28))
                    // Slight taper above 1000 Hz so fundamentals and low harmonics dominate
                    val freqWeight = if (freq <= 1000.0) 1.0 else (1000.0 / freq).pow(0.6)
                    val pitchClass = ((nearestMidi % 12) + 12) % 12

                    chroma[pitchClass] += (mag.pow(1.5) * tuningWeight * freqWeight).toFloat()
                }
                frameCount++
            }

            frameStart += HOP_SIZE
        }

        return chroma
    }

    /**
     * In-place iterative radix-2 Cooley-Tukey FFT. [real] and [imag] must have power-of-2 length.
     */
    internal fun fftRadix2(real: DoubleArray, imag: DoubleArray) {
        val n = real.size
        require(n > 0 && (n and (n - 1)) == 0) { "FFT size must be a power of 2, got $n" }

        // Bit-reversal permutation
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tmpR = real[i]
                real[i] = real[j]
                real[j] = tmpR
                val tmpI = imag[i]
                imag[i] = imag[j]
                imag[j] = tmpI
            }
        }

        // Butterfly stages
        var len = 2
        while (len <= n) {
            val halfLen = len shr 1
            val angleStep = -2.0 * PI / len
            val wStepR = cos(angleStep)
            val wStepI = sin(angleStep)

            var i = 0
            while (i < n) {
                var wR = 1.0
                var wI = 0.0
                for (k in 0 until halfLen) {
                    val uR = real[i + k]
                    val uI = imag[i + k]
                    val vR = real[i + k + halfLen] * wR - imag[i + k + halfLen] * wI
                    val vI = real[i + k + halfLen] * wI + imag[i + k + halfLen] * wR

                    real[i + k] = uR + vR
                    imag[i + k] = uI + vI
                    real[i + k + halfLen] = uR - vR
                    imag[i + k + halfLen] = uI - vI

                    val nextWR = wR * wStepR - wI * wStepI
                    wI = wR * wStepI + wI * wStepR
                    wR = nextWR
                }
                i += len
            }
            len = len shl 1
        }
    }

    private fun buildChordTemplates(): List<ChordTemplate> {
        val templates = mutableListOf<ChordTemplate>()

        for (root in 0 until 12) {
            val rootName = PITCH_CLASS_NAMES[root]

            // Major chord: (root, root+4, root+7) + subtle guitar 3rd-harmonic profile
            val majThird = (root + 4) % 12
            val fifth = (root + 7) % 12
            val majVec = FloatArray(12)
            majVec[root] += 1.00f
            majVec[majThird] += 0.82f
            majVec[fifth] += 0.90f
            // 3rd harmonic (+7 semitones) of each triad tone
            majVec[(root + 7) % 12] += 0.18f
            majVec[(majThird + 7) % 12] += 0.10f
            majVec[(fifth + 7) % 12] += 0.14f

            templates.add(
                ChordTemplate(
                    name = "$rootName Major",
                    rootPitchClass = root,
                    isMajor = true,
                    triadPitchClasses = listOf(root, majThird, fifth),
                    vector = l2Normalize(majVec)
                )
            )

            // Minor chord: (root, root+3, root+7) + subtle guitar 3rd-harmonic profile
            val minThird = (root + 3) % 12
            val minVec = FloatArray(12)
            minVec[root] += 1.00f
            minVec[minThird] += 0.82f
            minVec[fifth] += 0.90f
            minVec[(root + 7) % 12] += 0.18f
            minVec[(minThird + 7) % 12] += 0.10f
            minVec[(fifth + 7) % 12] += 0.14f

            templates.add(
                ChordTemplate(
                    name = "$rootName Minor",
                    rootPitchClass = root,
                    isMajor = false,
                    triadPitchClasses = listOf(root, minThird, fifth),
                    vector = l2Normalize(minVec)
                )
            )
        }

        return templates
    }

    private fun buildCustomTemplate(chord: ChordDefinition): ChordTemplate {
        val triad = chord.triadPitchClasses.map { ((it % 12) + 12) % 12 }
        val root = triad[0]
        val third = triad[1]
        val fifth = triad[2]
        val vec = FloatArray(12)
        vec[root] += 1.00f
        vec[third] += 0.82f
        vec[fifth] += 0.90f
        vec[(root + 7) % 12] += 0.18f
        vec[(third + 7) % 12] += 0.10f
        vec[(fifth + 7) % 12] += 0.14f
        return ChordTemplate(
            name = chord.fullName,
            rootPitchClass = root,
            isMajor = ((third - root + 12) % 12) == 4,
            triadPitchClasses = listOf(root, third, fifth),
            vector = l2Normalize(vec)
        )
    }

    private fun l2Normalize(vec: FloatArray): FloatArray {
        var sq = 0f
        for (v in vec) sq += v * v
        val norm = sqrt(sq)
        if (norm <= 1e-8f) return FloatArray(vec.size)
        return FloatArray(vec.size) { vec[it] / norm }
    }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        var dot = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
        }
        return dot
    }
}
