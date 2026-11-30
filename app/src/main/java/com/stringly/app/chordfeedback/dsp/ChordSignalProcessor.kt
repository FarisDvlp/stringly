package com.stringly.app.chordfeedback.dsp

import kotlin.math.PI
import kotlin.math.cos

data class ChordSpectrum(
    val sampleRate: Int,
    val fftSize: Int,
    val frequencyResolutionHz: Double,
    val magnitudes: DoubleArray
) {
    /**
     * Converts a frequency bin index [binIndex] to its corresponding physical frequency in Hz.
     */
    fun binToFrequencyHz(binIndex: Int): Double {
        require(binIndex in magnitudes.indices) {
            "Bin index $binIndex out of range 0..${magnitudes.size - 1}"
        }
        return binIndex * frequencyResolutionHz
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ChordSpectrum
        if (sampleRate != other.sampleRate) return false
        if (fftSize != other.fftSize) return false
        if (frequencyResolutionHz != other.frequencyResolutionHz) return false
        if (!magnitudes.contentEquals(other.magnitudes)) return false
        return true
    }

    override fun hashCode(): Int {
        var result = sampleRate
        result = 31 * result + fftSize
        result = 31 * result + frequencyResolutionHz.hashCode()
        result = 31 * result + magnitudes.contentHashCode()
        return result
    }
}

/**
 * Deterministic PCM-to-spectrum processing component for ChordFeedback.
 * Accepts exactly 16,384 mono PCM 16-bit audio samples and produces a normalized
 * one-sided amplitude spectrum using exact Hann window coherent gain scaling.
 */
object ChordSignalProcessor {

    const val FIXED_FFT_SIZE = 16384

    // Pre-calculated Hann window for N = 16384
    private val HANN_WINDOW: DoubleArray = DoubleArray(FIXED_FFT_SIZE) { i ->
        0.5 * (1.0 - cos(2.0 * PI * i / (FIXED_FFT_SIZE - 1)))
    }

    // Actual sum of symmetric Hann window coefficients: sum(w[n]) = (N - 1) / 2 = 8191.5 for N = 16384
    private val HANN_WINDOW_SUM: Double = HANN_WINDOW.sum()

    /**
     * Processes a 16,384-sample mono PCM 16-bit audio window into a 8,193-bin amplitude spectrum.
     *
     * @param pcmSamples ShortArray of length exactly 16,384.
     * @param sampleRate Actual sample rate in Hz (must be > 0).
     * @return [ChordSpectrum] containing normalized one-sided amplitude magnitudes.
     */
    fun processWindow(pcmSamples: ShortArray, sampleRate: Int): ChordSpectrum {
        require(pcmSamples.size == FIXED_FFT_SIZE) {
            "Required PCM window size is $FIXED_FFT_SIZE samples, but got ${pcmSamples.size}"
        }
        require(sampleRate > 0) {
            "Sample rate must be greater than 0, but got $sampleRate"
        }

        val n = FIXED_FFT_SIZE

        // 1. Normalize PCM 16-bit to approximately [-1.0, 1.0] and compute DC offset (mean)
        var sum = 0.0
        val normalized = DoubleArray(n)
        for (i in 0 until n) {
            val s = pcmSamples[i] / 32768.0
            normalized[i] = s
            sum += s
        }

        val dcOffset = sum / n

        // 2. Remove DC offset and apply Hann window
        val windowed = DoubleArray(n)
        for (i in 0 until n) {
            val zeroMeanSample = normalized[i] - dcOffset
            windowed[i] = zeroMeanSample * HANN_WINDOW[i]
        }

        // 3. Compute raw FFT magnitude spectrum (size N/2 + 1 = 8193 bins)
        val rawMagnitudes = RealFft.computeMagnitudeSpectrum(windowed)

        // 4. One-sided amplitude spectrum scaling using actual Hann window coefficient sum (HANN_WINDOW_SUM = 8191.5)
        val numBins = rawMagnitudes.size // 8193
        val scaledMagnitudes = DoubleArray(numBins)

        // DC bin (k = 0) and Nyquist bin (k = N/2) are NOT doubled
        scaledMagnitudes[0] = rawMagnitudes[0] / HANN_WINDOW_SUM
        scaledMagnitudes[numBins - 1] = rawMagnitudes[numBins - 1] / HANN_WINDOW_SUM

        // Non-DC, non-Nyquist bins are doubled for one-sided spectrum amplitude conservation
        val doubleScaleFactor = 2.0 / HANN_WINDOW_SUM
        for (k in 1 until numBins - 1) {
            scaledMagnitudes[k] = rawMagnitudes[k] * doubleScaleFactor
        }

        val frequencyResolutionHz = sampleRate.toDouble() / n.toDouble()

        return ChordSpectrum(
            sampleRate = sampleRate,
            fftSize = n,
            frequencyResolutionHz = frequencyResolutionHz,
            magnitudes = scaledMagnitudes
        )
    }
}
