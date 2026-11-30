package com.stringly.app.chordfeedback.dsp

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

class ChordSignalProcessorTest {

    @Test
    fun testSpectrumSizeIs8193Bins() {
        val silentPcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE)
        val spectrum = ChordSignalProcessor.processWindow(silentPcm, 44100)

        assertEquals(8193, spectrum.magnitudes.size)
        assertEquals(16384, spectrum.fftSize)
        assertEquals(44100, spectrum.sampleRate)
    }

    @Test
    fun testFrequencyResolutionAt44100HzAnd48000Hz() {
        val silentPcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE)

        val spectrum44100 = ChordSignalProcessor.processWindow(silentPcm, 44100)
        val expectedRes44100 = 44100.0 / 16384.0
        assertEquals(expectedRes44100, spectrum44100.frequencyResolutionHz, 0.00001)

        val spectrum48000 = ChordSignalProcessor.processWindow(silentPcm, 48000)
        val expectedRes48000 = 48000.0 / 16384.0
        assertEquals(expectedRes48000, spectrum48000.frequencyResolutionHz, 0.00001)
    }

    @Test
    fun testDominantFrequencyFor440HzSineWave() {
        val sampleRate = 44100
        val targetFreq = 440.0 // A4
        val pcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE) { i ->
            (32767.0 * sin(2.0 * PI * targetFreq * i / sampleRate)).roundToInt().toShort()
        }

        val spectrum = ChordSignalProcessor.processWindow(pcm, sampleRate)

        var maxBin = 0
        var maxMag = 0.0
        for (k in spectrum.magnitudes.indices) {
            if (spectrum.magnitudes[k] > maxMag) {
                maxMag = spectrum.magnitudes[k]
                maxBin = k
            }
        }

        val detectedFreq = spectrum.binToFrequencyHz(maxBin)
        assertEquals("Detected frequency must be close to 440 Hz", targetFreq, detectedFreq, 3.0)
    }

    @Test
    fun testAmplitudeCorrectnessForBinCenteredSineWave() {
        val sampleRate = 44100
        val targetBin = 256
        val targetFreq = targetBin * (sampleRate.toDouble() / 16384.0) // Bin-centered 689.0625 Hz
        val pcmAmplitude = 32767.0
        val expectedNormalizedAmplitude = pcmAmplitude / 32768.0 // 0.999969482421875

        val pcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE) { i ->
            (pcmAmplitude * sin(2.0 * PI * targetFreq * i / sampleRate)).roundToInt().toShort()
        }

        val spectrum = ChordSignalProcessor.processWindow(pcm, sampleRate)
        val peakMag = spectrum.magnitudes[targetBin]

        // Strict tolerance (0.0002) verifies exact normalization with actual Hann window coefficient sum (8191.5)
        assertEquals(
            "Peak amplitude for unit PCM sine wave must match expected normalized amplitude",
            expectedNormalizedAmplitude,
            peakMag,
            0.0002
        )
    }

    @Test
    fun testAmplitudeNormalizationUsesActualHannWindowSum() {
        val sampleRate = 44100
        val fftSize = 16384
        val targetBin = 256
        val targetFreq = targetBin * (sampleRate.toDouble() / fftSize.toDouble())
        val pcmAmplitude = 32767.0

        val pcm = ShortArray(fftSize) { i ->
            (pcmAmplitude * sin(2.0 * PI * targetFreq * i / sampleRate)).roundToInt().toShort()
        }

        // 1. Process window using production processor
        val spectrum = ChordSignalProcessor.processWindow(pcm, sampleRate)
        val processorMagnitude = spectrum.magnitudes[targetBin]

        // 2. Independent DFT calculation inside the test
        val independentHannWindow = DoubleArray(fftSize) { i ->
            0.5 * (1.0 - cos(2.0 * PI * i / (fftSize - 1)))
        }
        val independentWindowSum = independentHannWindow.sum() // Exact sum: 8191.5

        // Normalize PCM samples & subtract DC offset
        val normalizedSamples = DoubleArray(fftSize) { i -> pcm[i] / 32768.0 }
        val dcMean = normalizedSamples.average()
        val windowedSamples = DoubleArray(fftSize) { i ->
            (normalizedSamples[i] - dcMean) * independentHannWindow[i]
        }

        // Direct DFT real and imaginary components at targetBin (k = 256)
        var realSum = 0.0
        var imagSum = 0.0
        val angleStep = 2.0 * PI * targetBin / fftSize.toDouble()
        for (i in 0 until fftSize) {
            val angle = angleStep * i
            realSum += windowedSamples[i] * cos(angle)
            imagSum -= windowedSamples[i] * sin(angle)
        }

        val rawDftMagnitude = sqrt(realSum * realSum + imagSum * imagSum)
        val expectedMagnitude = 2.0 * rawDftMagnitude / independentWindowSum

        // Strict floating-point tolerance (1e-8) ensures normalization uses actual window sum (8191.5)
        // If 8192.0 was used instead of 8191.5, discrepancy would be ~0.000061 (6.1e-5), failing 1e-8!
        assertEquals(
            "Processor magnitude at bin $targetBin must match independent DFT calculation with exact Hann window sum",
            expectedMagnitude,
            processorMagnitude,
            1e-8
        )
    }

    @Test
    fun testSilenceProducesZeroMagnitudes() {
        val silentPcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE)
        val spectrum = ChordSignalProcessor.processWindow(silentPcm, 44100)

        for (mag in spectrum.magnitudes) {
            assertEquals(0.0, mag, 0.000001)
        }
    }

    @Test
    fun testDcOffsetRemoval() {
        val sampleRate = 44100
        val dcOffset = 15000 // Large DC bias
        val targetFreq = 440.0

        val pcmWithDc = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE) { i ->
            (dcOffset + (10000.0 * sin(2.0 * PI * targetFreq * i / sampleRate))).roundToInt().toShort()
        }

        val spectrum = ChordSignalProcessor.processWindow(pcmWithDc, sampleRate)

        // DC bin (k = 0) magnitude must be near 0 due to DC offset removal
        assertEquals("DC magnitude after DC removal must be approximately 0.0", 0.0, spectrum.magnitudes[0], 0.01)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectInvalidPcmWindowLength() {
        val invalidPcm = ShortArray(1000)
        ChordSignalProcessor.processWindow(invalidPcm, 44100)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectInvalidSampleRateZero() {
        val validPcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE)
        ChordSignalProcessor.processWindow(validPcm, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectInvalidSampleRateNegative() {
        val validPcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE)
        ChordSignalProcessor.processWindow(validPcm, -44100)
    }
}
