package com.stringly.app.chordfeedback.dsp

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class RealFftTest {

    @Test
    fun testIsPowerOfTwo() {
        assertTrue(RealFft.isPowerOfTwo(2))
        assertTrue(RealFft.isPowerOfTwo(4))
        assertTrue(RealFft.isPowerOfTwo(1024))
        assertTrue(RealFft.isPowerOfTwo(16384))

        assertFalse(RealFft.isPowerOfTwo(0))
        assertFalse(RealFft.isPowerOfTwo(1))
        assertFalse(RealFft.isPowerOfTwo(3))
        assertFalse(RealFft.isPowerOfTwo(100))
        assertFalse(RealFft.isPowerOfTwo(1000))
        assertFalse(RealFft.isPowerOfTwo(-1024))
    }

    @Test
    fun testOutputSpectrumSize() {
        val sizes = listOf(2, 4, 16, 128, 1024, 16384)
        for (n in sizes) {
            val samples = DoubleArray(n)
            val mags = RealFft.computeMagnitudeSpectrum(samples)
            assertEquals("Spectrum size for N=$n must be N/2 + 1", (n / 2) + 1, mags.size)
        }
    }

    @Test
    fun testBinCenteredSyntheticSineWaveDominantBin() {
        val n = 1024
        val targetBin = 32
        val samples = DoubleArray(n) { i ->
            sin(2.0 * PI * targetBin * i / n)
        }

        val mags = RealFft.computeMagnitudeSpectrum(samples)
        assertEquals(513, mags.size)

        var maxBin = 0
        var maxVal = 0.0
        for (k in mags.indices) {
            if (mags[k] > maxVal) {
                maxVal = mags[k]
                maxBin = k
            }
        }

        assertEquals("Dominant bin for targetBin=$targetBin must be $targetBin", targetBin, maxBin)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectNonPowerOfTwoInput() {
        val invalidSamples = DoubleArray(1000)
        RealFft.computeMagnitudeSpectrum(invalidSamples)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectInvalidInputLengthZero() {
        val invalidSamples = DoubleArray(0)
        RealFft.computeMagnitudeSpectrum(invalidSamples)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectInvalidInputLengthOne() {
        val invalidSamples = DoubleArray(1)
        RealFft.computeMagnitudeSpectrum(invalidSamples)
    }

    @Test
    fun testOriginalInputArrayUnchanged() {
        val n = 256
        val original = DoubleArray(n) { i -> i * 0.01 }
        val copy = original.copyOf()

        RealFft.computeMagnitudeSpectrum(original)

        assertArrayEquals("Original input array must not be modified", copy, original, 0.0)
    }
}
