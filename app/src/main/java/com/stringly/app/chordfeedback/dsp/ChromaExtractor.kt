package com.stringly.app.chordfeedback.dsp

import kotlin.math.abs
import kotlin.math.log2
import kotlin.math.roundToInt

data class ChromaFeatures(
    val energiesByPitchClass: DoubleArray,      // 12 raw power values for C=0..B=11
    val normalizedByPitchClass: DoubleArray,    // 12 normalized values [0.0, 1.0] for C=0..B=11
    val totalEnergy: Double                     // Sum of all 12 raw pitch-class energies
) {
    /**
     * Retrieves normalized energy for pitch class [pitchClassIndex] (0=C, 1=C#, ..., 11=B).
     */
    fun getNormalizedEnergy(pitchClassIndex: Int): Double {
        require(pitchClassIndex in 0..11) {
            "Pitch class index $pitchClassIndex must be in range 0..11"
        }
        return normalizedByPitchClass[pitchClassIndex]
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ChromaFeatures
        if (!energiesByPitchClass.contentEquals(other.energiesByPitchClass)) return false
        if (!normalizedByPitchClass.contentEquals(other.normalizedByPitchClass)) return false
        if (totalEnergy != other.totalEnergy) return false
        return true
    }

    override fun hashCode(): Int {
        var result = energiesByPitchClass.contentHashCode()
        result = 31 * result + normalizedByPitchClass.contentHashCode()
        result = 31 * result + totalEnergy.hashCode()
        return result
    }
}

/**
 * Pure Kotlin Chroma Extractor component for ChordFeedback.
 * Converts a one-sided FFT [ChordSpectrum] into a 12-dimensional pitch-class energy vector.
 *
 * Pitch classes in stable C-to-B order:
 * C=0, C#=1, D=2, D#=3, E=4, F=5, F#=6, G=7, G#=8, A=9, A#=10, B=11.
 */
object ChromaExtractor {

    val PITCH_CLASS_NAMES: List<String> = listOf(
        "C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"
    )

    const val DEFAULT_MIN_FREQ_HZ = 70.0
    const val DEFAULT_MAX_FREQ_HZ = 1400.0

    // Minimum spectral energy threshold to prevent normalizing background leakage / noise
    const val MIN_ENERGY_THRESHOLD = 1e-6

    /**
     * Extracts 12-dimensional chroma features from a [ChordSpectrum].
     *
     * @param spectrum [ChordSpectrum] produced by [ChordSignalProcessor].
     * @param minFreqHz Lower frequency boundary for fundamental guitar analysis (default 70 Hz).
     * @param maxFreqHz Upper frequency boundary for fundamental guitar analysis (default 1400 Hz).
     * @return [ChromaFeatures] containing raw and normalized pitch-class energies.
     */
    fun extract(
        spectrum: ChordSpectrum,
        minFreqHz: Double = DEFAULT_MIN_FREQ_HZ,
        maxFreqHz: Double = DEFAULT_MAX_FREQ_HZ
    ): ChromaFeatures {
        // 1. Validate minFreqHz and maxFreqHz
        require(minFreqHz.isFinite() && maxFreqHz.isFinite()) {
            "minFreqHz and maxFreqHz must be finite, but were minFreqHz=$minFreqHz, maxFreqHz=$maxFreqHz"
        }
        require(minFreqHz > 0.0) {
            "minFreqHz must be greater than 0, but was $minFreqHz"
        }
        require(maxFreqHz > minFreqHz) {
            "maxFreqHz ($maxFreqHz) must be greater than minFreqHz ($minFreqHz)"
        }

        // 2. Validate spectrum.fftSize
        require(RealFft.isPowerOfTwo(spectrum.fftSize)) {
            "spectrum.fftSize must be a power of two and >= 2, but was ${spectrum.fftSize}"
        }

        // 3. Validate spectrum.magnitudes size consistency
        val expectedNumBins = (spectrum.fftSize / 2) + 1
        require(spectrum.magnitudes.size == expectedNumBins) {
            "spectrum.magnitudes.size (${spectrum.magnitudes.size}) must equal fftSize / 2 + 1 ($expectedNumBins)"
        }

        // 4. Validate spectrum.sampleRate
        require(spectrum.sampleRate > 0) {
            "spectrum.sampleRate must be > 0, but was ${spectrum.sampleRate}"
        }

        // 5. Validate spectrum.frequencyResolutionHz
        require(spectrum.frequencyResolutionHz.isFinite() && spectrum.frequencyResolutionHz > 0.0) {
            "spectrum.frequencyResolutionHz must be finite and > 0, but was ${spectrum.frequencyResolutionHz}"
        }
        val expectedResolution = spectrum.sampleRate.toDouble() / spectrum.fftSize.toDouble()
        require(abs(spectrum.frequencyResolutionHz - expectedResolution) < 1e-6) {
            "spectrum.frequencyResolutionHz (${spectrum.frequencyResolutionHz}) is inconsistent with sampleRate / fftSize ($expectedResolution)"
        }

        // 6. Validate magnitude values
        require(spectrum.magnitudes.all { it.isFinite() && it >= 0.0 }) {
            "All magnitude values in spectrum.magnitudes must be finite and non-negative"
        }

        val rawEnergies = DoubleArray(12)
        val magnitudes = spectrum.magnitudes
        val numBins = magnitudes.size

        // Loop over FFT bins (ignoring DC bin k=0)
        for (k in 1 until numBins) {
            val freqHz = spectrum.binToFrequencyHz(k)

            // Filter within fundamental guitar analysis range [minFreqHz, maxFreqHz]
            if (freqHz in minFreqHz..maxFreqHz) {
                val magnitude = magnitudes[k]
                if (magnitude > 0.0) {
                    // Equal-tempered MIDI note formula: midi = 69 + 12 * log2(freq / 440.0)
                    val midi = (69.0 + 12.0 * log2(freqHz / 440.0)).roundToInt()

                    // Floor-modulo 12 to resolve pitch class index (0=C .. 11=B)
                    val pitchClass = ((midi % 12) + 12) % 12

                    // Spectral power P = magnitude^2
                    val power = magnitude * magnitude
                    rawEnergies[pitchClass] += power
                }
            }
        }

        val totalEnergy = rawEnergies.sum()
        val maxEnergy = rawEnergies.maxOrNull() ?: 0.0

        val normalizedEnergies = DoubleArray(12)
        if (maxEnergy > MIN_ENERGY_THRESHOLD && totalEnergy > MIN_ENERGY_THRESHOLD) {
            for (i in 0 until 12) {
                normalizedEnergies[i] = (rawEnergies[i] / maxEnergy).coerceIn(0.0, 1.0)
            }
        }

        return ChromaFeatures(
            energiesByPitchClass = rawEnergies,
            normalizedByPitchClass = normalizedEnergies,
            totalEnergy = totalEnergy
        )
    }
}
