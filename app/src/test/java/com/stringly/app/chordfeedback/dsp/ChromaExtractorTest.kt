package com.stringly.app.chordfeedback.dsp

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

class ChromaExtractorTest {

    @Test
    fun testOutputContainsExactly12PitchClasses() {
        val silentPcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE)
        val spectrum = ChordSignalProcessor.processWindow(silentPcm, 44100)
        val chroma = ChromaExtractor.extract(spectrum)

        assertEquals(12, chroma.energiesByPitchClass.size)
        assertEquals(12, chroma.normalizedByPitchClass.size)
        assertEquals(0.0, chroma.totalEnergy, 0.000001)
    }

    @Test
    fun testA4440HzMapsToPitchClassA() {
        val sampleRate = 44100
        val freqA4 = 440.0 // A4 -> Pitch Class 9 (A)
        val pcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE) { i ->
            (32767.0 * sin(2.0 * PI * freqA4 * i / sampleRate)).roundToInt().toShort()
        }

        val spectrum = ChordSignalProcessor.processWindow(pcm, sampleRate)
        val chroma = ChromaExtractor.extract(spectrum)

        // Find pitch class with maximum normalized energy
        var peakPc = -1
        var maxEnergy = 0.0
        for (pc in 0 until 12) {
            val e = chroma.getNormalizedEnergy(pc)
            if (e > maxEnergy) {
                maxEnergy = e
                peakPc = pc
            }
        }

        assertEquals("440 Hz (A4) must map to pitch class 9 (A)", 9, peakPc)
        assertEquals(1.0, chroma.getNormalizedEnergy(9), 0.0001)
    }

    @Test
    fun testOctaveVariantsMapToSamePitchClassA() {
        val sampleRate = 44100
        val octaves = listOf(220.0, 440.0, 880.0) // A3, A4, A5

        for (freq in octaves) {
            val pcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE) { i ->
                (32767.0 * sin(2.0 * PI * freq * i / sampleRate)).roundToInt().toShort()
            }
            val spectrum = ChordSignalProcessor.processWindow(pcm, sampleRate)
            val chroma = ChromaExtractor.extract(spectrum)

            var peakPc = -1
            var maxEnergy = 0.0
            for (pc in 0 until 12) {
                val e = chroma.getNormalizedEnergy(pc)
                if (e > maxEnergy) {
                    maxEnergy = e
                    peakPc = pc
                }
            }

            assertEquals("Frequency $freq Hz must map to pitch class 9 (A)", 9, peakPc)
        }
    }

    @Test
    fun testDifferentOctavesOfSamePitchClassAccumulateIntoOneChromaIndex() {
        val sampleRate = 44100
        val freqA3 = 220.0
        val freqA4 = 440.0

        // Combined A3 and A4 signal
        val pcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE) { i ->
            val s1 = 16000.0 * sin(2.0 * PI * freqA3 * i / sampleRate)
            val s2 = 16000.0 * sin(2.0 * PI * freqA4 * i / sampleRate)
            (s1 + s2).roundToInt().toShort()
        }

        val spectrum = ChordSignalProcessor.processWindow(pcm, sampleRate)
        val chroma = ChromaExtractor.extract(spectrum)

        var peakPc = -1
        var maxEnergy = 0.0
        for (pc in 0 until 12) {
            val e = chroma.getNormalizedEnergy(pc)
            if (e > maxEnergy) {
                maxEnergy = e
                peakPc = pc
            }
        }

        assertEquals("Combined A3 + A4 must accumulate into pitch class 9 (A)", 9, peakPc)
        assertTrue("Pitch class 9 must contain dominant total energy", chroma.energiesByPitchClass[9] > 0.1)
    }

    @Test
    fun testSyntheticAMajorSignalProducesEnergyInPitchClasses9_1_4() {
        val sampleRate = 44100
        val freqA4 = 440.0   // A4 -> PC 9 (A)
        val freqCSharp4 = 277.18 // C#4 -> PC 1 (C#)
        val freqE4 = 329.63  // E4 -> PC 4 (E)

        val pcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE) { i ->
            val s1 = 10000.0 * sin(2.0 * PI * freqA4 * i / sampleRate)
            val s2 = 10000.0 * sin(2.0 * PI * freqCSharp4 * i / sampleRate)
            val s3 = 10000.0 * sin(2.0 * PI * freqE4 * i / sampleRate)
            (s1 + s2 + s3).roundToInt().toShort()
        }

        val spectrum = ChordSignalProcessor.processWindow(pcm, sampleRate)
        val chroma = ChromaExtractor.extract(spectrum)

        val energyA = chroma.getNormalizedEnergy(9)  // A
        val energyCSharp = chroma.getNormalizedEnergy(1) // C#
        val energyE = chroma.getNormalizedEnergy(4)  // E

        assertTrue("A Major triad component A (PC 9) must have significant energy", energyA > 0.5)
        assertTrue("A Major triad component C# (PC 1) must have significant energy", energyCSharp > 0.5)
        assertTrue("A Major triad component E (PC 4) must have significant energy", energyE > 0.5)

        // Non-triad pitch class (e.g. D = PC 2) should be near 0
        val energyD = chroma.getNormalizedEnergy(2)
        assertTrue("Non-triad pitch class D (PC 2) must have low energy", energyD < 0.1)
    }

    @Test
    fun testFrequencyFilteringExcludesBelow70HzAndAbove1400Hz() {
        val sampleRate = 44100
        val subFreq = 50.0   // 50 Hz < 70 Hz (excluded)
        val highFreq = 2000.0 // 2000 Hz > 1400 Hz (excluded)

        val pcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE) { i ->
            val s1 = 15000.0 * sin(2.0 * PI * subFreq * i / sampleRate)
            val s2 = 15000.0 * sin(2.0 * PI * highFreq * i / sampleRate)
            (s1 + s2).roundToInt().toShort()
        }

        val spectrum = ChordSignalProcessor.processWindow(pcm, sampleRate)
        val chroma = ChromaExtractor.extract(spectrum, minFreqHz = 70.0, maxFreqHz = 1400.0)

        // All 12 pitch class energies should be zero because 50Hz and 2000Hz are excluded
        assertEquals(0.0, chroma.totalEnergy, 0.000001)
        for (pc in 0 until 12) {
            assertEquals(0.0, chroma.getNormalizedEnergy(pc), 0.000001)
        }
    }

    @Test
    fun testSilentSpectrumReturnsTwelveZeros() {
        val silentPcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE)
        val spectrum = ChordSignalProcessor.processWindow(silentPcm, 44100)
        val chroma = ChromaExtractor.extract(spectrum)

        assertEquals(0.0, chroma.totalEnergy, 0.000001)
        for (pc in 0 until 12) {
            assertEquals(0.0, chroma.energiesByPitchClass[pc], 0.000001)
            assertEquals(0.0, chroma.normalizedByPitchClass[pc], 0.000001)
        }
    }

    @Test
    fun testNormalizedValuesStayWithinZeroToOne() {
        val sampleRate = 44100
        val freqA4 = 440.0
        val pcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE) { i ->
            (32767.0 * sin(2.0 * PI * freqA4 * i / sampleRate)).roundToInt().toShort()
        }

        val spectrum = ChordSignalProcessor.processWindow(pcm, sampleRate)
        val chroma = ChromaExtractor.extract(spectrum)

        for (pc in 0 until 12) {
            val norm = chroma.getNormalizedEnergy(pc)
            assertTrue("Normalized energy must be in [0.0, 1.0]", norm in 0.0..1.0)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectInvalidMinFreqHzZero() {
        val silentPcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE)
        val spectrum = ChordSignalProcessor.processWindow(silentPcm, 44100)
        ChromaExtractor.extract(spectrum, minFreqHz = 0.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectInvalidMaxFreqHzLessThanMin() {
        val silentPcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE)
        val spectrum = ChordSignalProcessor.processWindow(silentPcm, 44100)
        ChromaExtractor.extract(spectrum, minFreqHz = 500.0, maxFreqHz = 400.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectInvalidFftSizeNonPowerOfTwo() {
        val invalidSpectrum = ChordSpectrum(
            sampleRate = 44100,
            fftSize = 1000,
            frequencyResolutionHz = 44100.0 / 1000.0,
            magnitudes = DoubleArray(501)
        )
        ChromaExtractor.extract(invalidSpectrum)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectMagnitudeArraySizeInconsistentWithFftSize() {
        val invalidSpectrum = ChordSpectrum(
            sampleRate = 44100,
            fftSize = 16384,
            frequencyResolutionHz = 44100.0 / 16384.0,
            magnitudes = DoubleArray(100) // Expects 8193
        )
        ChromaExtractor.extract(invalidSpectrum)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectInvalidSampleRateZeroOrNegative() {
        val invalidSpectrum = ChordSpectrum(
            sampleRate = 0,
            fftSize = 16384,
            frequencyResolutionHz = 44100.0 / 16384.0,
            magnitudes = DoubleArray(8193)
        )
        ChromaExtractor.extract(invalidSpectrum)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectZeroOrNonFiniteFrequencyResolution() {
        val invalidSpectrum = ChordSpectrum(
            sampleRate = 44100,
            fftSize = 16384,
            frequencyResolutionHz = Double.NaN,
            magnitudes = DoubleArray(8193)
        )
        ChromaExtractor.extract(invalidSpectrum)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectFrequencyResolutionInconsistentWithSampleRateAndFftSize() {
        val invalidSpectrum = ChordSpectrum(
            sampleRate = 44100,
            fftSize = 16384,
            frequencyResolutionHz = 100.0, // Should be 44100 / 16384 = 2.69165...
            magnitudes = DoubleArray(8193)
        )
        ChromaExtractor.extract(invalidSpectrum)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectNegativeMagnitude() {
        val magnitudesWithNegative = DoubleArray(8193) { if (it == 10) -1.0 else 0.0 }
        val invalidSpectrum = ChordSpectrum(
            sampleRate = 44100,
            fftSize = 16384,
            frequencyResolutionHz = 44100.0 / 16384.0,
            magnitudes = magnitudesWithNegative
        )
        ChromaExtractor.extract(invalidSpectrum)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectNanOrInfiniteMagnitude() {
        val magnitudesWithNan = DoubleArray(8193) { if (it == 10) Double.NaN else 0.0 }
        val invalidSpectrum = ChordSpectrum(
            sampleRate = 44100,
            fftSize = 16384,
            frequencyResolutionHz = 44100.0 / 16384.0,
            magnitudes = magnitudesWithNan
        )
        ChromaExtractor.extract(invalidSpectrum)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testRejectNanOrInfiniteFrequencyBoundaries() {
        val silentPcm = ShortArray(ChordSignalProcessor.FIXED_FFT_SIZE)
        val validSpectrum = ChordSignalProcessor.processWindow(silentPcm, 44100)
        ChromaExtractor.extract(validSpectrum, minFreqHz = Double.NaN)
    }
}
