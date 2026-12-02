package com.stringly.app.chordfeedback

import com.stringly.app.chordfeedback.dsp.ChordRecognitionEngine
import com.stringly.app.chordfeedback.model.ChordDefinitions
import com.stringly.app.chordfeedback.model.ChordFeedbackStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class ChordRecognitionEngineTest {

    private data class WavAudio(
        val samples: ShortArray,
        val sampleRate: Int
    )

    private fun loadReferenceWav(assetPath: String): WavAudio {
        // Gradle unit tests run with working directory = app/ (or workspace root)
        val candidates = listOf(
            File("src/main/assets/$assetPath"),
            File("app/src/main/assets/$assetPath")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate WAV asset $assetPath from ${File(".").absolutePath}")

        val bytes = file.readBytes()
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val sampleRate = buf.getInt(24)

        // Locate "data" chunk dynamically in case of extra metadata chunks
        var offset = 12
        var dataStart = 44
        var dataSize = bytes.size - 44
        while (offset + 8 <= bytes.size) {
            val chunkId = String(bytes, offset, 4, Charsets.US_ASCII)
            val chunkSize = buf.getInt(offset + 4)
            if (chunkId == "data") {
                dataStart = offset + 8
                dataSize = chunkSize.coerceAtMost(bytes.size - dataStart)
                break
            }
            offset += 8 + chunkSize + (chunkSize % 2)
        }

        val numSamples = dataSize / 2
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            samples[i] = buf.getShort(dataStart + i * 2)
        }
        return WavAudio(samples = samples, sampleRate = sampleRate)
    }

    /**
     * Simulates the guided 1.2s strum window starting at the first onset in the WAV file.
     */
    private fun extractStrumWindow(audio: WavAudio, windowSeconds: Double = 1.2): ShortArray {
        val frameSize = 1024
        var onsetIdx = 0
        var i = 0
        while (i + frameSize <= audio.samples.size) {
            var sumSq = 0.0
            for (j in 0 until frameSize) {
                val norm = audio.samples[i + j] / 32768.0
                sumSq += norm * norm
            }
            val rms = kotlin.math.sqrt(sumSq / frameSize)
            if (rms >= 0.025) {
                onsetIdx = i
                break
            }
            i += frameSize
        }
        val windowSamples = (audio.sampleRate * windowSeconds).toInt()
        val endIdx = (onsetIdx + windowSamples).coerceAtMost(audio.samples.size)
        return audio.samples.copyOfRange(onsetIdx, endIdx)
    }

    @Test
    fun `all 7 genuine reference WAV recordings pass their own target chord with score at least 80`() {
        ChordDefinitions.SEVEN_MAJOR_CHORDS.forEach { chord ->
            val wav = loadReferenceWav(chord.audioAssetPath)
            val strumWindow = extractStrumWindow(wav)
            val result = ChordRecognitionEngine.evaluatePcmWindow(
                samples = strumWindow,
                sampleRate = wav.sampleRate,
                targetChord = chord
            )

            assertTrue(
                "Expected ${chord.fullName} genuine WAV to pass (>=80), got score=${result.score}, " +
                        "sim=${result.chordSimilarityScore}, triad=${result.triadCompletenessScore}, " +
                        "sig=${result.signalQualityScore}, detected=${result.detectedChordName}, " +
                        "feedback=${result.feedbackMessage}",
                result.passed && result.score >= ChordRecognitionEngine.PASSING_SCORE
            )
            assertEquals(ChordFeedbackStatus.CORRECT, result.status)
        }
    }

    @Test
    fun `cross-chord evaluation rejects wrong chords across all 42 non-matching pairs`() {
        val loadedWindows = ChordDefinitions.SEVEN_MAJOR_CHORDS.associateWith { chord ->
            val wav = loadReferenceWav(chord.audioAssetPath)
            wav.sampleRate to extractStrumWindow(wav)
        }

        ChordDefinitions.SEVEN_MAJOR_CHORDS.forEach { playedChord ->
            val (sampleRate, window) = loadedWindows.getValue(playedChord)
            ChordDefinitions.SEVEN_MAJOR_CHORDS.forEach { targetChord ->
                if (playedChord != targetChord) {
                    val result = ChordRecognitionEngine.evaluatePcmWindow(
                        samples = window,
                        sampleRate = sampleRate,
                        targetChord = targetChord
                    )
                    assertFalse(
                        "Playing ${playedChord.fullName} should NOT pass for ${targetChord.fullName}, " +
                                "got score=${result.score}, detected=${result.detectedChordName}",
                        result.passed
                    )
                    assertTrue(
                        "Cross-chord score should be < 80 for played=${playedChord.rootNote} target=${targetChord.rootNote}, got ${result.score}",
                        result.score < ChordRecognitionEngine.PASSING_SCORE
                    )
                }
            }
        }
    }

    @Test
    fun `silence returns unclear status and score 0`() {
        val silence = ShortArray(44100)
        val result = ChordRecognitionEngine.evaluatePcmWindow(
            samples = silence,
            sampleRate = 44100,
            targetChord = ChordDefinitions.C_MAJOR
        )
        assertEquals(0, result.score)
        assertFalse(result.passed)
        assertEquals(ChordFeedbackStatus.UNCLEAR, result.status)
    }

    @Test
    fun `empty and very short buffers fail gracefully without throwing`() {
        val empty = ShortArray(0)
        val resultEmpty = ChordRecognitionEngine.evaluatePcmWindow(empty, 44100, ChordDefinitions.G_MAJOR)
        assertEquals(0, resultEmpty.score)
        assertEquals(ChordFeedbackStatus.UNCLEAR, resultEmpty.status)

        val tiny = ShortArray(500) { 1000 }
        val resultTiny = ChordRecognitionEngine.evaluatePcmWindow(tiny, 44100, ChordDefinitions.G_MAJOR)
        assertEquals(0, resultTiny.score)
        assertEquals(ChordFeedbackStatus.UNCLEAR, resultTiny.status)
    }

    @Test
    fun `white noise is rejected as unclear and below passing grade`() {
        val rng = Random(42)
        val noise = ShortArray(52920) { (rng.nextDouble(-1.0, 1.0) * 6000).toInt().toShort() }
        val result = ChordRecognitionEngine.evaluatePcmWindow(
            samples = noise,
            sampleRate = 44100,
            targetChord = ChordDefinitions.E_MAJOR
        )
        assertFalse("White noise should not pass", result.passed)
        assertTrue("White noise should score low, got ${result.score}", result.score < 30)
        assertEquals(ChordFeedbackStatus.UNCLEAR, result.status)
    }

    @Test
    fun `single root note fails triad completeness and does not pass`() {
        val sampleRate = 44100
        val length = (sampleRate * 1.2).toInt()
        val singleNote = ShortArray(length) { i ->
            val t = i.toDouble() / sampleRate
            // Pure A2 + A3 (no C# or E)
            val s = 0.35 * sin(2.0 * PI * 110.0 * t) + 0.25 * sin(2.0 * PI * 220.0 * t)
            (s * 32767.0).toInt().coerceIn(-32767, 32767).toShort()
        }

        val result = ChordRecognitionEngine.evaluatePcmWindow(
            samples = singleNote,
            sampleRate = sampleRate,
            targetChord = ChordDefinitions.A_MAJOR
        )
        assertFalse("Single root note must not pass A Major, got score=${result.score}", result.passed)
    }

    @Test
    fun `synthetic minor chord does not pass major target chord`() {
        val sampleRate = 44100
        val length = (sampleRate * 1.2).toInt()
        // A Minor: A2 (110), E3 (164.81), A3 (220), C4 (261.63), E4 (329.63)
        val freqs = doubleArrayOf(110.0, 164.81, 220.0, 261.63, 329.63)
        val aMinor = ShortArray(length) { i ->
            val t = i.toDouble() / sampleRate
            var v = 0.0
            for (f in freqs) {
                v += 0.14 * sin(2.0 * PI * f * t) + 0.06 * sin(2.0 * PI * 2.0 * f * t)
            }
            (v * 32767.0).toInt().coerceIn(-32767, 32767).toShort()
        }

        val result = ChordRecognitionEngine.evaluatePcmWindow(
            samples = aMinor,
            sampleRate = sampleRate,
            targetChord = ChordDefinitions.A_MAJOR
        )
        assertFalse("A Minor should not pass A Major, got score=${result.score}, detected=${result.detectedChordName}", result.passed)
        assertEquals("A Minor", result.detectedChordName)
    }

    @Test
    fun `quiet attenuated genuine WAVs still pass with realistic phone mic levels`() {
        ChordDefinitions.SEVEN_MAJOR_CHORDS.forEach { chord ->
            val wav = loadReferenceWav(chord.audioAssetPath)
            val strumWindow = extractStrumWindow(wav)
            // Attenuate to 0.25x amplitude (typical acoustic guitar at ~0.7m from phone mic)
            val quietWindow = ShortArray(strumWindow.size) { i ->
                (strumWindow[i] * 0.25f).toInt().toShort()
            }
            val result = ChordRecognitionEngine.evaluatePcmWindow(
                samples = quietWindow,
                sampleRate = wav.sampleRate,
                targetChord = chord
            )
            assertTrue(
                "Quiet ${chord.fullName} (0.25x) should still pass (>=80), got score=${result.score}, " +
                        "sim=${result.chordSimilarityScore}, triad=${result.triadCompletenessScore}, sig=${result.signalQualityScore}",
                result.passed
            )
        }
    }

    @Test
    fun `48kHz sample rate chord evaluates accurately and passes`() {
        val sampleRate = 48000
        val length = (sampleRate * 1.2).toInt()
        // G Major: G2 (98.00), B2 (123.47), D3 (146.83), G3 (196.00), B3 (246.94), G4 (392.00)
        val freqs = doubleArrayOf(98.00, 123.47, 146.83, 196.00, 246.94, 392.00)
        val gMajor48k = ShortArray(length) { i ->
            val t = i.toDouble() / sampleRate
            var v = 0.0
            for (f in freqs) {
                v += 0.12 * sin(2.0 * PI * f * t) + 0.05 * sin(2.0 * PI * 2.0 * f * t)
            }
            (v * 32767.0).toInt().coerceIn(-32767, 32767).toShort()
        }

        val result = ChordRecognitionEngine.evaluatePcmWindow(
            samples = gMajor48k,
            sampleRate = sampleRate,
            targetChord = ChordDefinitions.G_MAJOR
        )
        assertTrue("48kHz G Major should pass (>=80), got score=${result.score}", result.passed)
        assertEquals(ChordFeedbackStatus.CORRECT, result.status)
    }

    @Test
    fun `power chord missing major third fails triad completeness`() {
        val sampleRate = 44100
        val length = (sampleRate * 1.2).toInt()
        // A5 power chord: A2 (110), E3 (164.81), A3 (220), E4 (329.63) — no C#
        val freqs = doubleArrayOf(110.0, 164.81, 220.0, 329.63)
        val a5 = ShortArray(length) { i ->
            val t = i.toDouble() / sampleRate
            var v = 0.0
            for (f in freqs) {
                v += 0.15 * sin(2.0 * PI * f * t) + 0.06 * sin(2.0 * PI * 2.0 * f * t)
            }
            (v * 32767.0).toInt().coerceIn(-32767, 32767).toShort()
        }

        val result = ChordRecognitionEngine.evaluatePcmWindow(
            samples = a5,
            sampleRate = sampleRate,
            targetChord = ChordDefinitions.A_MAJOR
        )
        assertFalse("A5 power chord (missing C#) must not pass A Major, got score=${result.score}", result.passed)
    }

    @Test
    fun `genuine WAV with moderate background room noise still passes`() {
        val rng = Random(123)
        val wav = loadReferenceWav(ChordDefinitions.C_MAJOR.audioAssetPath)
        val strumWindow = extractStrumWindow(wav)
        val noisy = ShortArray(strumWindow.size) { i ->
            val noise = (rng.nextDouble(-1.0, 1.0) * 900.0).toInt()
            (strumWindow[i].toInt() + noise).coerceIn(-32767, 32767).toShort()
        }
        val result = ChordRecognitionEngine.evaluatePcmWindow(
            samples = noisy,
            sampleRate = wav.sampleRate,
            targetChord = ChordDefinitions.C_MAJOR
        )
        assertTrue("C Major WAV with light room noise should still pass, got score=${result.score}", result.passed)
    }

    @Test
    fun `custom non-template ChordDefinition does not throw NoSuchElementException`() {
        val customChord = ChordDefinitions.C_MAJOR.copy(fullName = "C Custom")
        val wav = loadReferenceWav(ChordDefinitions.C_MAJOR.audioAssetPath)
        val strumWindow = extractStrumWindow(wav)
        val result = ChordRecognitionEngine.evaluatePcmWindow(
            samples = strumWindow,
            sampleRate = wav.sampleRate,
            targetChord = customChord
        )
        assertTrue("Custom chord with C Major triad should evaluate gracefully without throwing, got score=${result.score}", result.score in 0..100)
    }
}
