package com.stringly.app.chordfeedback

import com.stringly.app.chordfeedback.audio.ChordAudioFrame
import com.stringly.app.chordfeedback.model.ChordDefinitions
import com.stringly.app.chordfeedback.session.ChordTrainingPhase
import com.stringly.app.chordfeedback.session.ChordTrainingSessionController
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

@OptIn(ExperimentalCoroutinesApi::class)
class ChordTrainingSessionControllerTest {

    private fun synthesizeChordFrame(
        frequencies: DoubleArray,
        sampleRate: Int,
        numSamples: Int,
        startSampleIndex: Int,
        frameNumber: Long,
        amplitudePerNote: Double = 0.14
    ): ChordAudioFrame {
        val pcm = ShortArray(numSamples) { i ->
            val t = (startSampleIndex + i).toDouble() / sampleRate
            var v = 0.0
            for (f in frequencies) {
                v += amplitudePerNote * sin(2.0 * PI * f * t) +
                        (amplitudePerNote * 0.4) * sin(2.0 * PI * 2.0 * f * t)
            }
            (v * 32767.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return ChordAudioFrame(
            pcmSamples = pcm,
            sampleRate = sampleRate,
            timestampNanos = frameNumber * 20_000_000L,
            frameNumber = frameNumber
        )
    }

    @Test
    fun `silence keeps waiting for strum until timeout transitions to error and stops capture`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val flow = MutableSharedFlow<ChordAudioFrame>(extraBufferCapacity = 64)
        var startCount = 0
        var stopCount = 0

        val controller = ChordTrainingSessionController(
            targetChord = ChordDefinitions.C_MAJOR,
            scope = backgroundScope,
            audioFrameFlow = flow,
            onRequestStartCapture = { startCount++ },
            onRequestStopCapture = { stopCount++ },
            waitForStrumTimeoutMs = 3_000L,
            analysisDispatcher = dispatcher
        )

        controller.startListening()
        advanceTimeBy(100)
        assertEquals(1, startCount)
        assertEquals(ChordTrainingPhase.WAITING_FOR_STRUM, controller.uiState.value.phase)

        // Emit silence frames
        flow.tryEmit(ChordAudioFrame(ShortArray(2048), 44100, 1000L, 1L))
        advanceTimeBy(500)
        assertEquals(ChordTrainingPhase.WAITING_FOR_STRUM, controller.uiState.value.phase)

        // Advance past timeout
        advanceTimeBy(3_000L)
        advanceUntilIdle()
        assertEquals(ChordTrainingPhase.ERROR, controller.uiState.value.phase)
        assertNotNull(controller.uiState.value.errorMessage)
        assertTrue(stopCount >= 1)
    }

    @Test
    fun `strum onset accumulates 1_2s window locks in passing result and invokes onChordPassed`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val flow = MutableSharedFlow<ChordAudioFrame>(extraBufferCapacity = 128)
        var stopCount = 0
        var passedScore: Int? = null

        val controller = ChordTrainingSessionController(
            targetChord = ChordDefinitions.C_MAJOR,
            scope = backgroundScope,
            audioFrameFlow = flow,
            onRequestStartCapture = {},
            onRequestStopCapture = { stopCount++ },
            onChordPassed = { passedScore = it.score },
            waitForStrumTimeoutMs = 10_000L,
            analysisDispatcher = dispatcher
        )

        controller.startListening()
        runCurrent()
        assertEquals(ChordTrainingPhase.WAITING_FOR_STRUM, controller.uiState.value.phase)
        assertEquals("Collector must be subscribed", 1, flow.subscriptionCount.value)

        // Emit C Major chord frames (C3, E3, G3, C4, E4) across ~1.3s
        val cMajorFreqs = doubleArrayOf(130.81, 164.81, 196.00, 261.63, 329.63)
        val sampleRate = 44100
        val chunkSize = 4096
        val totalChunks = 15 // ~1.39s
        for (idx in 0 until totalChunks) {
            flow.emit(
                synthesizeChordFrame(
                    frequencies = cMajorFreqs,
                    sampleRate = sampleRate,
                    numSamples = chunkSize,
                    startSampleIndex = idx * chunkSize,
                    frameNumber = (idx + 1).toLong()
                )
            )
            runCurrent()
        }

        advanceUntilIdle()

        val state = controller.uiState.value
        assertEquals(ChordTrainingPhase.RESULT, state.phase)
        assertNotNull(state.result)
        assertTrue("Expected passing C Major score >= 80, got ${state.result?.score}", state.result!!.passed)
        assertEquals(state.result!!.score, passedScore)
        assertTrue("Expected capture to be stopped after locking result", stopCount >= 1)
    }

    @Test
    fun `wrong chord locks in failing result and does not invoke onChordPassed`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val flow = MutableSharedFlow<ChordAudioFrame>(extraBufferCapacity = 128)
        var passedCalled = false

        val controller = ChordTrainingSessionController(
            targetChord = ChordDefinitions.C_MAJOR,
            scope = backgroundScope,
            audioFrameFlow = flow,
            onRequestStartCapture = {},
            onRequestStopCapture = {},
            onChordPassed = { passedCalled = true },
            waitForStrumTimeoutMs = 10_000L,
            analysisDispatcher = dispatcher
        )

        controller.startListening()
        runCurrent()

        // Play A Major when asked for C Major
        val aMajorFreqs = doubleArrayOf(110.00, 164.81, 220.00, 277.18, 329.63)
        val sampleRate = 44100
        val chunkSize = 4096
        for (idx in 0 until 15) {
            flow.emit(
                synthesizeChordFrame(
                    frequencies = aMajorFreqs,
                    sampleRate = sampleRate,
                    numSamples = chunkSize,
                    startSampleIndex = idx * chunkSize,
                    frameNumber = (idx + 1).toLong()
                )
            )
            runCurrent()
        }

        advanceUntilIdle()

        val state = controller.uiState.value
        assertEquals(ChordTrainingPhase.RESULT, state.phase)
        assertNotNull(state.result)
        assertTrue("Wrong chord should fail (<80), got ${state.result?.score}", !state.result!!.passed)
        assertTrue("onChordPassed must not fire on failing score", !passedCalled)
    }

    @Test
    fun `cancelListening resets to IDLE and clears state`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val flow = MutableSharedFlow<ChordAudioFrame>(extraBufferCapacity = 64)
        var stopCount = 0

        val controller = ChordTrainingSessionController(
            targetChord = ChordDefinitions.G_MAJOR,
            scope = backgroundScope,
            audioFrameFlow = flow,
            onRequestStartCapture = {},
            onRequestStopCapture = { stopCount++ },
            analysisDispatcher = dispatcher
        )

        controller.startListening()
        advanceTimeBy(50)
        assertEquals(ChordTrainingPhase.WAITING_FOR_STRUM, controller.uiState.value.phase)

        controller.cancelListening()
        advanceUntilIdle()

        assertEquals(ChordTrainingPhase.IDLE, controller.uiState.value.phase)
        assertNull(controller.uiState.value.result)
        assertTrue(stopCount >= 1)
    }

    @Test
    fun `reportPermissionError transitions to ERROR even from IDLE phase`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val flow = MutableSharedFlow<ChordAudioFrame>(extraBufferCapacity = 64)

        val controller = ChordTrainingSessionController(
            targetChord = ChordDefinitions.C_MAJOR,
            scope = backgroundScope,
            audioFrameFlow = flow,
            onRequestStartCapture = {},
            onRequestStopCapture = {},
            analysisDispatcher = dispatcher
        )

        assertEquals(ChordTrainingPhase.IDLE, controller.uiState.value.phase)
        controller.reportPermissionError("Microphone permission is required to listen to your guitar.")

        assertEquals(ChordTrainingPhase.ERROR, controller.uiState.value.phase)
        assertEquals(
            "Microphone permission is required to listen to your guitar.",
            controller.uiState.value.errorMessage
        )
    }

    @Test
    fun `reportCaptureError does not overwrite an already-locked RESULT`() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val flow = MutableSharedFlow<ChordAudioFrame>(extraBufferCapacity = 128)

        val controller = ChordTrainingSessionController(
            targetChord = ChordDefinitions.C_MAJOR,
            scope = backgroundScope,
            audioFrameFlow = flow,
            onRequestStartCapture = {},
            onRequestStopCapture = {},
            analysisDispatcher = dispatcher
        )

        controller.startListening()
        runCurrent()

        val cMajorFreqs = doubleArrayOf(130.81, 164.81, 196.00, 261.63, 329.63)
        for (idx in 0 until 15) {
            flow.emit(
                synthesizeChordFrame(
                    frequencies = cMajorFreqs,
                    sampleRate = 44100,
                    numSamples = 4096,
                    startSampleIndex = idx * 4096,
                    frameNumber = (idx + 1).toLong()
                )
            )
            runCurrent()
        }
        advanceUntilIdle()
        assertEquals(ChordTrainingPhase.RESULT, controller.uiState.value.phase)

        // Late/stale capture engine error after result is locked must be ignored
        controller.reportCaptureError("Late AudioRecord error")
        assertEquals(ChordTrainingPhase.RESULT, controller.uiState.value.phase)
        assertNotNull(controller.uiState.value.result)
    }
}
