package com.stringly.app.chordfeedback.audio

import com.stringly.app.chordfeedback.detection.MajorChordClassifier
import com.stringly.app.chordfeedback.dsp.ChordSignalProcessor
import com.stringly.app.chordfeedback.dsp.ChromaExtractor
import com.stringly.app.chordfeedback.model.ChordDefinition
import com.stringly.app.chordfeedback.model.ChordDefinitions
import com.stringly.app.chordfeedback.model.ChordDetectionResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.coroutineContext

data class TargetSnapshot(
    val chord: ChordDefinition,
    val version: Long
)

data class PipelineStatusState(
    val isCollecting: Boolean = false,
    val processedWindowCount: Long = 0L,
    val latestResult: ChordDetectionResult? = null,
    val lastProcessedSampleRate: Int = -1,
    val discontinuityCount: Long = 0L,
    val processingError: String? = null
)

/**
 * End-to-end real-time audio pipeline for ChordFeedback.
 * Consumes [ChordAudioFrame] PCM audio streams from [ChordAudioCaptureEngine],
 * accumulates 16,384-sample overlapping windows (8,192 hop size, 50% overlap),
 * handles frame discontinuities, and runs DSP processing (SignalProcessor -> ChromaExtractor -> MajorChordClassifier).
 */
class ChordFeedbackAudioPipeline(
    private val audioFrameFlow: Flow<ChordAudioFrame>,
    private val processingScope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) {

    companion object {
        const val WINDOW_SIZE = 16384
        const val HOP_SIZE = 8192
    }

    @Volatile
    private var collectionJob: Job? = null
    private val isCollectingFlag = AtomicBoolean(false)

    private val targetLock = Any()
    private var currentTargetSnapshot = TargetSnapshot(ChordDefinitions.A_MAJOR, 1L)

    private val _pipelineState = MutableStateFlow(PipelineStatusState())
    val pipelineState: StateFlow<PipelineStatusState> = _pipelineState.asStateFlow()

    @Volatile
    internal var onBeforeWindowClassifyTestSeam: (() -> Unit)? = null

    /**
     * Updates the current target [ChordDefinition] for live classification atomically.
     * Increments [TargetSnapshot.version] and clears stale [ChordDetectionResult] so UI immediately
     * displays AWAITING AUDIO until a new window is evaluated against the new target.
     */
    fun setTargetChord(target: ChordDefinition) {
        require(ChordDefinitions.SEVEN_MAJOR_CHORDS.any { it.rootNote.equals(target.rootNote, ignoreCase = true) }) {
            "Target chord '${target.fullName}' is not among the seven supported Major chords (A-G)"
        }
        synchronized(targetLock) {
            if (!target.rootNote.equals(currentTargetSnapshot.chord.rootNote, ignoreCase = true)) {
                currentTargetSnapshot = TargetSnapshot(target, currentTargetSnapshot.version + 1L)
                _pipelineState.update { current ->
                    current.copy(
                        latestResult = null,
                        processingError = null
                    )
                }
            }
        }
    }

    fun getTargetChord(): ChordDefinition {
        synchronized(targetLock) {
            return currentTargetSnapshot.chord
        }
    }

    fun getTargetSnapshot(): TargetSnapshot {
        synchronized(targetLock) {
            return currentTargetSnapshot
        }
    }

    /**
     * Idempotent method to start collecting audio frames asynchronously.
     * Uses UNDISPATCHED start to ensure flow subscription occurs before method returns.
     */
    @Synchronized
    fun startCollecting() {
        if (isCollectingFlag.get()) {
            return // Already collecting
        }

        stopCollecting() // Clean up any previous job

        isCollectingFlag.set(true)
        _pipelineState.update { current ->
            current.copy(
                isCollecting = true,
                processingError = null
            )
        }

        collectionJob = processingScope.launch(start = CoroutineStart.UNDISPATCHED) {
            val myJob = coroutineContext[Job]!!
            runPipelineLoop(myJob)
        }
    }

    private suspend fun runPipelineLoop(myJob: Job) {
        val pcmAccumulator = ArrayList<Short>(WINDOW_SIZE * 2)
        var lastFrameNumber = -1L
        var lastSampleRate = -1
        var processedCount = _pipelineState.value.processedWindowCount
        var discontinuityCount = _pipelineState.value.discontinuityCount

        try {
            audioFrameFlow.collect { frame ->
                if (!isCollectingFlag.get() || collectionJob !== myJob) return@collect

                val pcmSamples = frame.pcmSamples
                val sampleRate = frame.sampleRate
                val frameNum = frame.frameNumber

                // 1. Discontinuity Check: frame gap or sample rate change
                val isFrameGap = (lastFrameNumber != -1L && frameNum != lastFrameNumber + 1L)
                val isSampleRateChanged = (lastSampleRate != -1 && sampleRate != lastSampleRate)

                if (isFrameGap || isSampleRateChanged) {
                    pcmAccumulator.clear()
                    discontinuityCount++
                    _pipelineState.update { current ->
                        current.copy(
                            discontinuityCount = discontinuityCount
                        )
                    }
                }

                lastFrameNumber = frameNum
                lastSampleRate = sampleRate

                // 2. Accumulate incoming PCM samples
                for (s in pcmSamples) {
                    pcmAccumulator.add(s)
                }

                // 3. Process complete 16,384-sample windows with 8,192-sample hop (50% overlap)
                while (pcmAccumulator.size >= WINDOW_SIZE && isCollectingFlag.get() && collectionJob === myJob) {
                    val window = ShortArray(WINDOW_SIZE)
                    for (i in 0 until WINDOW_SIZE) {
                        window[i] = pcmAccumulator[i]
                    }

                    // Atomically capture current target snapshot before DSP
                    val snapshot = getTargetSnapshot()

                    // Optional test seam for deterministic target-switch testing during in-progress DSP
                    onBeforeWindowClassifyTestSeam?.invoke()

                    // DSP Pipeline: SignalProcessor -> ChromaExtractor -> MajorChordClassifier
                    try {
                        val spectrum = ChordSignalProcessor.processWindow(window, sampleRate)
                        val chroma = ChromaExtractor.extract(spectrum)
                        val result = MajorChordClassifier.classify(chroma, snapshot.chord)

                        synchronized(targetLock) {
                            if (collectionJob === myJob && currentTargetSnapshot.version == snapshot.version) {
                                processedCount++
                                _pipelineState.update { current ->
                                    current.copy(
                                        processedWindowCount = processedCount,
                                        latestResult = result,
                                        lastProcessedSampleRate = sampleRate,
                                        processingError = null
                                    )
                                }
                            }
                        }
                    } catch (e: CancellationException) {
                        throw e // Rethrow CancellationException so coroutine cancels cleanly
                    } catch (e: Exception) {
                        synchronized(targetLock) {
                            if (collectionJob === myJob && currentTargetSnapshot.version == snapshot.version) {
                                _pipelineState.update { current ->
                                    current.copy(
                                        processingError = e.localizedMessage ?: "DSP pipeline processing error"
                                    )
                                }
                            }
                        }
                    }

                    // Advance buffer by HOP_SIZE (8,192 samples), keeping the last 8,192 for 50% overlap
                    if (pcmAccumulator.size >= HOP_SIZE) {
                        pcmAccumulator.subList(0, HOP_SIZE).clear()
                    } else {
                        pcmAccumulator.clear()
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e // Rethrow CancellationException so coroutine cancels cleanly without setting processingError
        } catch (e: Exception) {
            synchronized(targetLock) {
                if (collectionJob === myJob) {
                    _pipelineState.update { current ->
                        current.copy(
                            processingError = e.localizedMessage ?: "Audio pipeline collection exception"
                        )
                    }
                }
            }
        } finally {
            synchronized(targetLock) {
                if (collectionJob === myJob) {
                    isCollectingFlag.set(false)
                    _pipelineState.update { current ->
                        current.copy(isCollecting = false)
                    }
                }
            }
        }
    }

    /**
     * Stops frame collection and resets active job.
     */
    @Synchronized
    fun stopCollecting() {
        isCollectingFlag.set(false)
        collectionJob?.cancel()
        collectionJob = null
        _pipelineState.update { current ->
            current.copy(isCollecting = false)
        }
    }

    /**
     * Releases pipeline resources.
     */
    fun release() {
        stopCollecting()
    }
}
