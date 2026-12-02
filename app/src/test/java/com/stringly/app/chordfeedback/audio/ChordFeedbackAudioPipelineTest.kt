package com.stringly.app.chordfeedback.audio

import com.stringly.app.chordfeedback.model.ChordDefinitions
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalCoroutinesApi::class)
class ChordFeedbackAudioPipelineTest {

    private fun createSyntheticFrame(
        frameNumber: Long,
        sampleRate: Int = 44100,
        samplesCount: Int = 2048,
        freqHz: Double = 440.0,
        startSampleIndex: Long = (frameNumber - 1) * samplesCount
    ): ChordAudioFrame {
        val pcm = ShortArray(samplesCount) { i ->
            val globalIndex = startSampleIndex + i
            (32767.0 * sin(2.0 * PI * freqHz * globalIndex / sampleRate)).roundToInt().toShort()
        }
        return ChordAudioFrame(
            pcmSamples = pcm,
            sampleRate = sampleRate,
            timestampNanos = System.nanoTime(),
            frameNumber = frameNumber
        )
    }

    @Test
    fun testCollectorSubscribesBeforeCaptureFramesAreEmitted() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()
        assertTrue(pipeline.pipelineState.value.isCollecting)

        // Emit 8 frames of 2048 samples = 16,384 samples
        for (f in 1L..8L) {
            frameFlow.emit(createSyntheticFrame(f))
        }

        assertEquals(1L, pipeline.pipelineState.value.processedWindowCount)
        assertNotNull(pipeline.pipelineState.value.latestResult)
    }

    @Test
    fun testMultipleSmallerPcmFramesCombineIntoOneComplete16384SampleWindow() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()

        // Emit 8 frames of 2048 samples each (total 16,384)
        for (f in 1L..8L) {
            frameFlow.emit(createSyntheticFrame(f, samplesCount = 2048))
        }

        assertEquals(1L, pipeline.pipelineState.value.processedWindowCount)
    }

    @Test
    fun testNoResultIsProducedForAnIncompleteWindow() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()

        // Emit only 4 frames of 2048 samples (total 8,192 < 16,384)
        for (f in 1L..4L) {
            frameFlow.emit(createSyntheticFrame(f, samplesCount = 2048))
        }

        assertEquals(0L, pipeline.pipelineState.value.processedWindowCount)
        assertNull(pipeline.pipelineState.value.latestResult)
    }

    @Test
    fun testSecondWindowIsProducedAfterAnother8192Samples() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()

        // Emit 8 frames of 2048 = 16,384 -> 1st window
        for (f in 1L..8L) {
            frameFlow.emit(createSyntheticFrame(f, samplesCount = 2048))
        }
        assertEquals(1L, pipeline.pipelineState.value.processedWindowCount)

        // Emit another 4 frames of 2048 = +8,192 -> 2nd window (50% overlap)
        for (f in 9L..12L) {
            frameFlow.emit(createSyntheticFrame(f, samplesCount = 2048))
        }
        assertEquals(2L, pipeline.pipelineState.value.processedWindowCount)
    }

    @Test
    fun testMissingFrameNumberResetsIncompleteAccumulation() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()

        // Emit frame 1 (2048 samples)
        frameFlow.emit(createSyntheticFrame(1L, samplesCount = 2048))

        // Emit frame 5 (gap detected!)
        frameFlow.emit(createSyntheticFrame(5L, samplesCount = 2048))

        assertEquals(1L, pipeline.pipelineState.value.discontinuityCount)
        assertEquals(0L, pipeline.pipelineState.value.processedWindowCount)
    }

    @Test
    fun testSampleRateChangeResetsIncompleteAccumulation() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()

        // Emit frame 1 at 44100 Hz
        frameFlow.emit(createSyntheticFrame(1L, sampleRate = 44100, samplesCount = 2048))

        // Emit frame 2 at 48000 Hz (sample rate changed!)
        frameFlow.emit(createSyntheticFrame(2L, sampleRate = 48000, samplesCount = 2048))

        assertEquals(1L, pipeline.pipelineState.value.discontinuityCount)
        assertEquals(0L, pipeline.pipelineState.value.processedWindowCount)
    }

    @Test
    fun testProcessingPipelineProducesNonNullClassificationResultForCompleteSyntheticAudioWindow() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)
        pipeline.setTargetChord(ChordDefinitions.C_MAJOR)
        pipeline.startCollecting()

        // Emit 8 frames of 2048 = 16,384 samples
        for (f in 1L..8L) {
            frameFlow.emit(createSyntheticFrame(f, sampleRate = 44100, samplesCount = 2048, freqHz = 261.63))
        }

        val result = pipeline.pipelineState.value.latestResult
        assertNotNull(result)
        assertEquals("C Major", result!!.targetChord.fullName)
    }

    @Test
    fun testSelectedTargetChordIsPassedIntoClassifier() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)
        pipeline.setTargetChord(ChordDefinitions.G_MAJOR)
        pipeline.startCollecting()

        for (f in 1L..8L) {
            frameFlow.emit(createSyntheticFrame(f, sampleRate = 44100, samplesCount = 2048, freqHz = 392.0))
        }

        val result = pipeline.pipelineState.value.latestResult
        assertNotNull(result)
        assertEquals("G Major", result!!.targetChord.fullName)
    }

    @Test
    fun testSetTargetChordClearsStaleLatestResult() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)
        pipeline.setTargetChord(ChordDefinitions.A_MAJOR)
        pipeline.startCollecting()

        for (f in 1L..8L) {
            frameFlow.emit(createSyntheticFrame(f, samplesCount = 2048))
        }

        assertNotNull(pipeline.pipelineState.value.latestResult)

        // Change target chord -> latestResult must be cleared to null!
        pipeline.setTargetChord(ChordDefinitions.C_MAJOR)
        assertNull(pipeline.pipelineState.value.latestResult)
        assertEquals("C Major", pipeline.getTargetChord().fullName)
    }

    @Test
    fun testTargetSelectionDuringInProgressDspOperationCannotPublishStaleResult() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)
        pipeline.setTargetChord(ChordDefinitions.A_MAJOR)

        // Test seam: when window classification is about to run, switch target to C Major!
        pipeline.onBeforeWindowClassifyTestSeam = {
            pipeline.setTargetChord(ChordDefinitions.C_MAJOR)
        }

        pipeline.startCollecting()

        // Emit 8 frames (16,384 samples) for target A Major
        for (f in 1L..8L) {
            frameFlow.emit(createSyntheticFrame(f, samplesCount = 2048, freqHz = 440.0))
        }

        // Because target changed to C Major while processing window 1 (originally captured for A Major),
        // the stale result was discarded and latestResult remains null!
        assertNull(pipeline.pipelineState.value.latestResult)
        assertEquals("C Major", pipeline.getTargetChord().fullName)

        // Clear test seam for next window
        pipeline.onBeforeWindowClassifyTestSeam = null

        // Emit next 4 frames (8,192 samples -> 2nd window)
        for (f in 9L..12L) {
            frameFlow.emit(createSyntheticFrame(f, samplesCount = 2048, freqHz = 261.63))
        }

        // Second window is classified for C Major and published cleanly!
        val result = pipeline.pipelineState.value.latestResult
        assertNotNull(result)
        assertEquals("C Major", result!!.targetChord.fullName)
    }

    @Test
    fun testNormalStopCollectingDoesNotSetProcessingError() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()
        assertTrue(pipeline.pipelineState.value.isCollecting)

        pipeline.stopCollecting()
        assertFalse(pipeline.pipelineState.value.isCollecting)
        assertNull(pipeline.pipelineState.value.processingError)
    }

    @Test
    fun testStopAndRestartCollectionProcessesFramesCorrectly() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()
        assertTrue(pipeline.pipelineState.value.isCollecting)

        for (f in 1L..8L) {
            frameFlow.emit(createSyntheticFrame(f, samplesCount = 2048))
        }
        assertEquals(1L, pipeline.pipelineState.value.processedWindowCount)

        pipeline.stopCollecting()
        assertFalse(pipeline.pipelineState.value.isCollecting)

        pipeline.startCollecting()
        assertTrue(pipeline.pipelineState.value.isCollecting)

        for (f in 9L..16L) {
            frameFlow.emit(createSyntheticFrame(f, samplesCount = 2048))
        }
        assertEquals(2L, pipeline.pipelineState.value.processedWindowCount)
    }

    @Test
    fun testProcessedWindowCountAndDiscontinuityCountPersistAcrossCollectorRestarts() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()
        frameFlow.emit(createSyntheticFrame(1L, samplesCount = 2048))
        frameFlow.emit(createSyntheticFrame(5L, samplesCount = 2048)) // Gap!
        assertEquals(1L, pipeline.pipelineState.value.discontinuityCount)

        pipeline.stopCollecting()
        pipeline.startCollecting()

        // Counter must persist!
        assertEquals(1L, pipeline.pipelineState.value.discontinuityCount)
    }

    @Test
    fun testStartCollectingDoesNotCreateDuplicateCollectorsWhenCalledRepeatedly() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()
        pipeline.startCollecting()
        pipeline.startCollecting()

        assertTrue(pipeline.pipelineState.value.isCollecting)

        for (f in 1L..8L) {
            frameFlow.emit(createSyntheticFrame(f, samplesCount = 2048))
        }

        assertEquals(1L, pipeline.pipelineState.value.processedWindowCount)
    }

    @Test
    fun testReleasingPipelineCancelsCollectionCleanly() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        val testScope = TestScope(testDispatcher)

        val frameFlow = MutableSharedFlow<ChordAudioFrame>(
            extraBufferCapacity = 64,
            onBufferOverflow = BufferOverflow.DROP_OLDEST
        )
        val pipeline = ChordFeedbackAudioPipeline(frameFlow, testScope)

        pipeline.startCollecting()
        assertTrue(pipeline.pipelineState.value.isCollecting)

        pipeline.release()
        assertFalse(pipeline.pipelineState.value.isCollecting)
    }
}
