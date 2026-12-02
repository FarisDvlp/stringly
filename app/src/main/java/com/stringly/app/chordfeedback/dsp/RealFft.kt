package com.stringly.app.chordfeedback.dsp

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure Kotlin Radix-2 Cooley-Tukey FFT implementation.
 * Calculates the one-sided magnitude spectrum for real-valued signals.
 */
object RealFft {

    /**
     * Checks if [n] is a power of two and at least 2.
     */
    fun isPowerOfTwo(n: Int): Boolean {
        return (n >= 2) && ((n and (n - 1)) == 0)
    }

    /**
     * Computes the one-sided magnitude spectrum for a real-valued input array [samples].
     *
     * [samples] length must be a power of two and at least 2.
     * The input array remains unmodified.
     * Returns a DoubleArray of size N/2 + 1 containing raw unscaled magnitudes
     * sqrt(real^2 + imag^2) for bins 0 through N/2.
     */
    fun computeMagnitudeSpectrum(samples: DoubleArray): DoubleArray {
        val n = samples.size
        require(isPowerOfTwo(n)) {
            "Input length must be a power of two and at least 2, but was $n"
        }

        // Copy real inputs into working arrays for complex FFT computation
        val real = samples.copyOf()
        val imag = DoubleArray(n)

        // Bit-reversal permutation
        var j = 0
        for (i in 0 until n - 1) {
            if (i < j) {
                val tempR = real[i]
                real[i] = real[j]
                real[j] = tempR

                val tempI = imag[i]
                imag[i] = imag[j]
                imag[j] = tempI
            }
            var k = n shr 1
            while (k <= j) {
                j -= k
                k = k shr 1
            }
            j += k
        }

        // Cooley-Tukey Radix-2 FFT computation
        var len = 2
        while (len <= n) {
            val halfLen = len shr 1
            val angle = -2.0 * Math.PI / len
            val wStepR = cos(angle)
            val wStepI = sin(angle)

            var i = 0
            while (i < n) {
                var wR = 1.0
                var wI = 0.0
                for (m in 0 until halfLen) {
                    val pos = i + m
                    val match = pos + halfLen

                    val tR = wR * real[match] - wI * imag[match]
                    val tI = wR * imag[match] + wI * real[match]

                    real[match] = real[pos] - tR
                    imag[match] = imag[pos] - tI

                    real[pos] = real[pos] + tR
                    imag[pos] = imag[pos] + tI

                    val nextWR = wR * wStepR - wI * wStepI
                    val nextWI = wR * wStepI + wI * wStepR
                    wR = nextWR
                    wI = nextWI
                }
                i += len
            }
            len = len shl 1
        }

        // One-sided magnitude spectrum (bins 0 through N/2)
        val numBins = (n shr 1) + 1
        val magnitudes = DoubleArray(numBins)

        for (k in 0 until numBins) {
            val r = real[k]
            val im = imag[k]
            magnitudes[k] = sqrt(r * r + im * im)
        }

        return magnitudes
    }
}
