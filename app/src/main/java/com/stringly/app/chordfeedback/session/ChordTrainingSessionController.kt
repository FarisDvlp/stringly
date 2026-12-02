package com.stringly.app.chordfeedback.session

import com.stringly.app.chordfeedback.audio.ChordAudioFrame
import com.stringly.app.chordfeedback.dsp.ChordEvaluationResult
import com.stringly.app.chordfeedback.dsp.ChordRecognitionEngine
import com.stringly.app.chordfeedback.model.ChordDefinition
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sqrt

enum class ChordTrainingPhase {
    IDLE,
    WAITING_FOR_STRUM,
    ANALYZING,
    RESULT,
    ERROR
}

data class ChordTrainingUiState(
    val targetChord: ChordDefinition,
    val phase: ChordTrainingPhase = ChordTrainingPhase.IDLE,
    val analysisProgress: Float = 0f,
    val liveRmsNormalized: Float = 0f,
    val clippingDetected: Boolean = false,
    val result: ChordEvaluationResult? = null,
    val errorMessage: String? = null
)

/**
 * Guided strum-window session controller for chord training.
 *
 * Flow:
 * 1. User taps "Start Listening" -> transitions to [ChordTrainingPhase.WAITING_FOR_STRUM].
 * 2. Engine monitors incoming [ChordAudioFrame] RMS for strum onset (>= [onsetRmsThreshold]).
 * 3. On onset, transitions to [ChordTrainingPhase.ANALYZING] and collects ~1.2s of sustained PCM.
 * 4. Automatically stops capture, runs [ChordRecognitionEngine.evaluatePcmWindow], locks in a
 *    0-100 score in [ChordTrainingPhase.RESULT], and triggers [onChordPassed] if score >= 80.
 */
class ChordTrainingSessionController(
    targetChord: ChordDefinition,
    private val scope: CoroutineScope,
    private val audioFrameFlow: Flow<ChordAudioFrame>,
    private val onRequestStartCapture: () -> Unit,
    private val onRequestStopCapture: () -> Unit,
    private val onChordPassed: (ChordEvaluationResult) -> Unit = {},
    private val onsetRmsThreshold: Float = DEFAULT_ONSET_RMS_THRESHOLD,
    private val sustainWindowSeconds: Double = DEFAULT_SUSTAIN_WINDOW_SECONDS,
    private val waitForStrumTimeoutMs: Long = DEFAULT_STRUM_TIMEOUT_MS,
    private val analysisDispatcher: CoroutineDispatcher = Dispatchers.Default
) {

    private val _uiState = MutableStateFlow(ChordTrainingUiState(targetChord = targetChord))
    val uiState: StateFlow<ChordTrainingUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null
    private var timeoutJob: Job? = null
    private var sessionToken: Long = 0L

    fun startListening() {
        stopInternalJobs()
        sessionToken += 1L
        val currentToken = sessionToken
        val targetChord = _uiState.value.targetChord

        _uiState.value = ChordTrainingUiState(
            targetChord = targetChord,
            phase = ChordTrainingPhase.WAITING_FOR_STRUM,
            analysisProgress = 0f,
            liveRmsNormalized = 0f,
            clippingDetected = false,
            result = null,
            errorMessage = null
        )

        // Start collecting BEFORE requesting microphone capture so no onset frames are lost.
        activeJob = scope.launch {
            var onsetDetected = false
            var capturedSampleRate = 44100
            var targetSampleCount = (capturedSampleRate * sustainWindowSeconds).toInt()
            var accumulatedBuffer = ShortArray(0)
            var accumulatedLength = 0

            audioFrameFlow.collect { frame ->
                if (currentToken != sessionToken) return@collect
                if (frame.pcmSamples.isEmpty() || frame.sampleRate <= 0) return@collect

                val (rms, clipped) = measureFrameMetrics(frame.pcmSamples)

                if (!onsetDetected) {
                    _uiState.value = _uiState.value.copy(
                        liveRmsNormalized = rms,
                        clippingDetected = clipped
                    )

                    if (rms >= onsetRmsThreshold) {
                        onsetDetected = true
                        timeoutJob?.cancel()
                        timeoutJob = null

                        capturedSampleRate = frame.sampleRate
                        targetSampleCount = (capturedSampleRate * sustainWindowSeconds)
                            .toInt()
                            .coerceAtLeast(ChordRecognitionEngine.FFT_SIZE)
                        accumulatedBuffer = ShortArray(targetSampleCount)
                        accumulatedLength = 0

                        val copied = minOf(frame.pcmSamples.size, targetSampleCount)
                        frame.pcmSamples.copyInto(accumulatedBuffer, destinationOffset = 0, startIndex = 0, endIndex = copied)
                        accumulatedLength = copied

                        val progress = (accumulatedLength.toFloat() / targetSampleCount.toFloat())
                            .coerceIn(0f, 1f)
                        _uiState.value = _uiState.value.copy(
                            phase = ChordTrainingPhase.ANALYZING,
                            analysisProgress = progress,
                            liveRmsNormalized = rms,
                            clippingDetected = clipped
                        )

                        if (accumulatedLength >= targetSampleCount) {
                            finalizeWindow(
                                token = currentToken,
                                targetChord = targetChord,
                                samples = accumulatedBuffer.copyOf(accumulatedLength),
                                sampleRate = capturedSampleRate
                            )
                        }
                    }
                } else {
                    val remaining = targetSampleCount - accumulatedLength
                    if (remaining > 0) {
                        val toCopy = minOf(frame.pcmSamples.size, remaining)
                        frame.pcmSamples.copyInto(
                            destination = accumulatedBuffer,
                            destinationOffset = accumulatedLength,
                            startIndex = 0,
                            endIndex = toCopy
                        )
                        accumulatedLength += toCopy
                    }

                    val progress = (accumulatedLength.toFloat() / targetSampleCount.toFloat())
                        .coerceIn(0f, 1f)
                    _uiState.value = _uiState.value.copy(
                        phase = ChordTrainingPhase.ANALYZING,
                        analysisProgress = progress,
                        liveRmsNormalized = rms,
                        clippingDetected = clipped
                    )

                    if (accumulatedLength >= targetSampleCount) {
                        finalizeWindow(
                            token = currentToken,
                            targetChord = targetChord,
                            samples = accumulatedBuffer.copyOf(accumulatedLength),
                            sampleRate = capturedSampleRate
                        )
                    }
                }
            }
        }

        if (waitForStrumTimeoutMs > 0L) {
            timeoutJob = scope.launch {
                delay(waitForStrumTimeoutMs)
                if (currentToken == sessionToken &&
                    _uiState.value.phase == ChordTrainingPhase.WAITING_FOR_STRUM
                ) {
                    stopInternalJobs()
                    onRequestStopCapture()
                    _uiState.value = _uiState.value.copy(
                        phase = ChordTrainingPhase.ERROR,
                        liveRmsNormalized = 0f,
                        clippingDetected = false,
                        errorMessage = "No strum detected. Tap Try Again and strum ${targetChord.fullName} clearly."
                    )
                }
            }
        }

        onRequestStartCapture()
    }

    private suspend fun finalizeWindow(
        token: Long,
        targetChord: ChordDefinition,
        samples: ShortArray,
        sampleRate: Int
    ) {
        if (token != sessionToken) return

        // Stop mic capture and cancel collection immediately so no further frames are processed.
        timeoutJob?.cancel()
        timeoutJob = null
        onRequestStopCapture()

        val evaluation = withContext(analysisDispatcher) {
            ChordRecognitionEngine.evaluatePcmWindow(
                samples = samples,
                sampleRate = sampleRate,
                targetChord = targetChord
            )
        }

        if (token != sessionToken) return

        _uiState.value = _uiState.value.copy(
            phase = ChordTrainingPhase.RESULT,
            analysisProgress = 1f,
            liveRmsNormalized = 0f,
            clippingDetected = false,
            result = evaluation,
            errorMessage = null
        )

        if (evaluation.passed) {
            onChordPassed(evaluation)
        }

        activeJob?.cancel()
        activeJob = null
    }

    fun cancelListening() {
        sessionToken += 1L
        stopInternalJobs()
        onRequestStopCapture()
        _uiState.value = ChordTrainingUiState(
            targetChord = _uiState.value.targetChord,
            phase = ChordTrainingPhase.IDLE
        )
    }

    fun reportCaptureError(message: String) {
        val currentPhase = _uiState.value.phase
        if (currentPhase == ChordTrainingPhase.WAITING_FOR_STRUM ||
            currentPhase == ChordTrainingPhase.ANALYZING
        ) {
            sessionToken += 1L
            stopInternalJobs()
            onRequestStopCapture()
            _uiState.value = _uiState.value.copy(
                phase = ChordTrainingPhase.ERROR,
                liveRmsNormalized = 0f,
                clippingDetected = false,
                errorMessage = message
            )
        }
    }

    /**
     * Reports a pre-capture error (such as RECORD_AUDIO permission denial) regardless of the
     * current phase so the user always sees actionable feedback.
     */
    fun reportPermissionError(message: String) {
        sessionToken += 1L
        stopInternalJobs()
        onRequestStopCapture()
        _uiState.value = _uiState.value.copy(
            phase = ChordTrainingPhase.ERROR,
            analysisProgress = 0f,
            liveRmsNormalized = 0f,
            clippingDetected = false,
            errorMessage = message
        )
    }

    fun release() {
        sessionToken += 1L
        stopInternalJobs()
        onRequestStopCapture()
    }

    private fun stopInternalJobs() {
        activeJob?.cancel()
        activeJob = null
        timeoutJob?.cancel()
        timeoutJob = null
    }

    private fun measureFrameMetrics(samples: ShortArray): Pair<Float, Boolean> {
        var sumSq = 0.0
        var clipped = false
        for (sample in samples) {
            val raw = sample.toInt()
            if (abs(raw) >= CLIPPING_THRESHOLD) {
                clipped = true
            }
            val norm = raw / PCM_FULL_SCALE
            sumSq += norm * norm
        }
        val rms = sqrt(sumSq / samples.size).toFloat().coerceIn(0f, 1f)
        return rms to clipped
    }

    companion object {
        const val DEFAULT_ONSET_RMS_THRESHOLD = 0.022f
        const val DEFAULT_SUSTAIN_WINDOW_SECONDS = 1.2
        const val DEFAULT_STRUM_TIMEOUT_MS = 10_000L
        private const val PCM_FULL_SCALE = 32768.0
        private const val CLIPPING_THRESHOLD = 32760
    }
}
