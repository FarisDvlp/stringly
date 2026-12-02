package com.stringly.app.chordfeedback.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.sqrt

enum class ChordCaptureStatus {
    IDLE,
    REQUESTING_PERMISSION,
    INITIALIZING,
    CAPTURING,
    STOPPING,
    ERROR
}

/**
 * One block of raw microphone PCM data.
 *
 * [timestampNanos] is an estimated monotonic timestamp for the first sample in this block.
 * It is calculated from the time AudioRecord.read() returns and the block duration; it is
 * not a hardware-provided timestamp.
 *
 * [frameNumber] is a one-based block sequence number that resets for every capture session.
 * A gap in received frame numbers can therefore reveal blocks that were not delivered.
 */
data class ChordAudioFrame(
    val pcmSamples: ShortArray,
    val sampleRate: Int,
    val timestampNanos: Long,
    val frameNumber: Long
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ChordAudioFrame
        return pcmSamples.contentEquals(other.pcmSamples) &&
                sampleRate == other.sampleRate &&
                timestampNanos == other.timestampNanos &&
                frameNumber == other.frameNumber
    }

    override fun hashCode(): Int {
        var result = pcmSamples.contentHashCode()
        result = 31 * result + sampleRate
        result = 31 * result + timestampNanos.hashCode()
        result = 31 * result + frameNumber.hashCode()
        return result
    }
}

/**
 * Snapshot of capture status and signal metrics.
 *
 * [framesCaptured] counts positive AudioRecord read blocks, not individual PCM samples.
 * [framesDropped] counts blocks rejected because the bounded frame buffer was full.
 * [framesWithoutSubscriber] counts blocks read while there was no active frame collector.
 * [clippingCount] counts blocks containing at least one clipped PCM sample, not the number
 * of individual clipped samples.
 *
 * [actualSampleRate] is zero until AudioRecord has been initialized and started successfully.
 */
data class ChordCaptureState(
    val status: ChordCaptureStatus = ChordCaptureStatus.IDLE,
    val hasPermission: Boolean = false,
    val actualSampleRate: Int = 0,
    val rmsNormalized: Float = 0f,
    val peakNormalized: Float = 0f,
    val framesCaptured: Long = 0L,
    val clippingDetected: Boolean = false,
    val clippingCount: Long = 0L,
    val framesDropped: Long = 0L,
    val framesWithoutSubscriber: Long = 0L,
    val errorMessage: String? = null
)

class ChordAudioCaptureEngine {

    private val engineLock = Any()
    private val captureScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val captureRequested = AtomicBoolean(false)
    private val isReleased = AtomicBoolean(false)

    /** Accessed only while [engineLock] is held. */
    private var captureJob: Job? = null

    /** Accessed only while [engineLock] is held. The capture worker owns release(). */
    private var audioRecord: AudioRecord? = null

    /** Incremented for each new capture session; used to ignore stale worker updates. */
    private var activeSessionId = 0L

    private val _captureState = MutableStateFlow(ChordCaptureState())
    val captureState: StateFlow<ChordCaptureState> = _captureState.asStateFlow()

    /**
     * A bounded, non-blocking delivery flow. The capture thread uses tryEmit(), never emit(),
     * so a slow DSP consumer cannot block microphone reads. A full buffer rejects the new block
     * and increments [ChordCaptureState.framesDropped].
     *
     * Consumers should begin collecting before startCapture(). Blocks captured with no active
     * collector are not retained by SharedFlow (replay is zero) and are counted separately.
     */
    private val _audioFrameFlow = MutableSharedFlow<ChordAudioFrame>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val audioFrameFlow: SharedFlow<ChordAudioFrame> = _audioFrameFlow.asSharedFlow()

    /** Checks whether RECORD_AUDIO permission is currently granted. */
    fun checkPermission(context: Context): Boolean {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        synchronized(engineLock) {
            _captureState.value = _captureState.value.copy(hasPermission = granted)
        }
        return granted
    }

    /**
     * Starts microphone capture on Dispatchers.IO.
     * 44,100 Hz is preferred; 48,000 Hz is tried if initialization or startRecording fails.
     * The state remains INITIALIZING until AudioRecord is actually recording.
     */
    fun startCapture(context: Context) {
        val granted = checkPermission(context)

        synchronized(engineLock) {
            if (isReleased.get()) {
                _captureState.value = _captureState.value.copy(
                    status = ChordCaptureStatus.ERROR,
                    errorMessage = "Capture engine has already been released"
                )
                return
            }

            if (!granted) {
                _captureState.value = _captureState.value.copy(
                    status = ChordCaptureStatus.REQUESTING_PERMISSION,
                    errorMessage = "Microphone permission RECORD_AUDIO is required"
                )
                return
            }

            if (captureRequested.get()) {
                return
            }

            val previousJob = captureJob
            activeSessionId += 1L
            val sessionId = activeSessionId
            captureRequested.set(true)
            _captureState.value = ChordCaptureState(
                status = ChordCaptureStatus.INITIALIZING,
                hasPermission = true
            )

            captureJob = captureScope.launch {
                if (previousJob != null && previousJob.isActive) {
                    previousJob.join()
                }
                if (isSessionActive(sessionId)) {
                    runCaptureLoop(sessionId)
                } else {
                    finishSession(sessionId)
                }
            }
        }
    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    private fun runCaptureLoop(sessionId: Long) {
        var recorderConfig: RecorderConfig? = null

        try {
            val initialization = initializeAndStartRecorder(sessionId)
            recorderConfig = initialization.config

            if (recorderConfig == null) {
                val message = initialization.errorMessage
                if (message != null) {
                    setCaptureError(sessionId, message)
                }
                return
            }

            val recorder = recorderConfig.audioRecord
            val selectedRate = recorderConfig.sampleRate
            val readChunkSize = maxOf(1024, recorderConfig.bufferSizeBytes / 4)
            val readBuffer = ShortArray(readChunkSize)

            synchronized(engineLock) {
                if (isSessionActiveLocked(sessionId)) {
                    _captureState.value = _captureState.value.copy(
                        status = ChordCaptureStatus.CAPTURING,
                        hasPermission = true,
                        actualSampleRate = selectedRate,
                        errorMessage = null
                    )
                }
            }

            var frameCounter = 0L
            var totalClippingBlockCount = 0L
            var totalDroppedBlocks = 0L
            var totalBlocksWithoutSubscriber = 0L

            while (isSessionActive(sessionId)) {
                val readSize = recorder.read(readBuffer, 0, readChunkSize)

                if (readSize > 0) {
                    frameCounter++
                    val readCompletedNanos = System.nanoTime()
                    val blockDurationNanos =
                        (readSize.toLong() * NANOS_PER_SECOND) / selectedRate
                    val estimatedFirstSampleNanos = readCompletedNanos - blockDurationNanos
                    val frameSamples = readBuffer.copyOf(readSize)

                    val hasSubscriber = _audioFrameFlow.subscriptionCount.value > 0
                    if (!hasSubscriber) {
                        totalBlocksWithoutSubscriber++
                    } else {
                        val emitted = _audioFrameFlow.tryEmit(
                            ChordAudioFrame(
                                pcmSamples = frameSamples,
                                sampleRate = selectedRate,
                                timestampNanos = estimatedFirstSampleNanos,
                                frameNumber = frameCounter
                            )
                        )
                        if (!emitted) {
                            totalDroppedBlocks++
                        }
                    }

                    var sumSquare = 0.0
                    var maxAbs = 0
                    var blockHasClipping = false

                    for (sampleValue in frameSamples) {
                        val sample = sampleValue.toInt()
                        val absoluteValue = abs(sample)
                        if (absoluteValue > maxAbs) {
                            maxAbs = absoluteValue
                        }
                        if (absoluteValue >= CLIPPING_THRESHOLD) {
                            blockHasClipping = true
                        }
                        sumSquare += sample.toDouble() * sample.toDouble()
                    }

                    if (blockHasClipping) {
                        totalClippingBlockCount++
                    }

                    val rms = sqrt(sumSquare / readSize).toFloat()
                    val rmsNormalized = (rms / PCM_FULL_SCALE).coerceIn(0f, 1f)
                    val peakNormalized = (maxAbs / PCM_FULL_SCALE).coerceIn(0f, 1f)

                    synchronized(engineLock) {
                        if (isSessionActiveLocked(sessionId)) {
                            _captureState.value = _captureState.value.copy(
                                status = ChordCaptureStatus.CAPTURING,
                                actualSampleRate = selectedRate,
                                rmsNormalized = rmsNormalized,
                                peakNormalized = peakNormalized,
                                framesCaptured = frameCounter,
                                clippingDetected = blockHasClipping,
                                clippingCount = totalClippingBlockCount,
                                framesDropped = totalDroppedBlocks,
                                framesWithoutSubscriber = totalBlocksWithoutSubscriber,
                                errorMessage = null
                            )
                        }
                    }
                } else if (readSize < 0) {
                    // AudioRecord.stop() may cause a read error while an intentional stop is in
                    // progress. Only report a read failure while this session is still active.
                    if (isSessionActive(sessionId)) {
                        val errorDetail = when (readSize) {
                            AudioRecord.ERROR_INVALID_OPERATION -> "ERROR_INVALID_OPERATION"
                            AudioRecord.ERROR_BAD_VALUE -> "ERROR_BAD_VALUE"
                            AudioRecord.ERROR_DEAD_OBJECT -> "ERROR_DEAD_OBJECT"
                            else -> "Read error code $readSize"
                        }
                        setCaptureError(
                            sessionId,
                            "AudioRecord read failed: $errorDetail"
                        )
                    }
                    break
                }
            }
        } catch (securityException: SecurityException) {
            setCaptureError(
                sessionId,
                securityException.localizedMessage
                    ?: "Microphone permission was revoked during capture"
            )
        } catch (exception: Exception) {
            setCaptureError(
                sessionId,
                exception.localizedMessage ?: "Exception during audio capture loop"
            )
        } finally {
            // The worker is the only code path that releases an initialized recorder. stopCapture()
            // may call AudioRecord.stop() to unblock read(), but it never calls release().
            val recorderToRelease = recorderConfig?.audioRecord
            if (recorderToRelease != null) {
                synchronized(engineLock) {
                    if (audioRecord === recorderToRelease) {
                        audioRecord = null
                    }
                }
                releaseAudioRecordSafely(recorderToRelease)
            }

            finishSession(sessionId)
        }
    }

    private fun initializeAndStartRecorder(sessionId: Long): InitializationResult {
        val preferredSampleRates = intArrayOf(44100, 48000)
        var lastError: String? = null

        for (rate in preferredSampleRates) {
            if (!isSessionActive(sessionId)) {
                return InitializationResult(config = null, errorMessage = null)
            }

            val minBufferBytes = try {
                AudioRecord.getMinBufferSize(
                    rate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
            } catch (securityException: SecurityException) {
                return InitializationResult(
                    config = null,
                    errorMessage = securityException.localizedMessage
                        ?: "Microphone permission was revoked during initialization"
                )
            } catch (exception: Exception) {
                lastError = exception.localizedMessage
                    ?: "Could not query the minimum buffer size at $rate Hz"
                continue
            }

            if (minBufferBytes <= 0) {
                lastError = "AudioRecord returned an invalid minimum buffer size at $rate Hz"
                continue
            }

            val bufferSizeBytes = maxOf(minBufferBytes * 2, rate / 2)
            val candidate = try {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    rate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSizeBytes
                )
            } catch (securityException: SecurityException) {
                return InitializationResult(
                    config = null,
                    errorMessage = securityException.localizedMessage
                        ?: "Microphone permission was revoked during initialization"
                )
            } catch (exception: Exception) {
                lastError = exception.localizedMessage
                    ?: "AudioRecord creation failed at $rate Hz"
                continue
            }

            if (candidate.state != AudioRecord.STATE_INITIALIZED) {
                releaseAudioRecordSafely(candidate)
                lastError = "AudioRecord was not initialized at $rate Hz"
                continue
            }

            var started = false
            var startError: String? = null

            synchronized(engineLock) {
                if (isSessionActiveLocked(sessionId)) {
                    audioRecord = candidate
                    try {
                        candidate.startRecording()
                        started = candidate.recordingState == AudioRecord.RECORDSTATE_RECORDING
                        if (!started) {
                            startError = "AudioRecord did not enter recording state at $rate Hz"
                        }
                    } catch (securityException: SecurityException) {
                        startError = securityException.localizedMessage
                            ?: "Microphone permission was revoked while starting AudioRecord"
                    } catch (exception: Exception) {
                        startError = exception.localizedMessage
                            ?: "AudioRecord startRecording failed at $rate Hz"
                    }
                }
            }

            if (started) {
                return InitializationResult(
                    config = RecorderConfig(
                        audioRecord = candidate,
                        sampleRate = rate,
                        bufferSizeBytes = bufferSizeBytes
                    ),
                    errorMessage = null
                )
            }

            synchronized(engineLock) {
                if (audioRecord === candidate) {
                    audioRecord = null
                }
            }
            releaseAudioRecordSafely(candidate)

            if (!isSessionActive(sessionId)) {
                return InitializationResult(config = null, errorMessage = null)
            }

            if (startError != null) {
                lastError = startError
            }
        }

        return InitializationResult(
            config = null,
            errorMessage = lastError
                ?: "Failed to initialize and start AudioRecord at 44.1 kHz or 48 kHz"
        )
    }

    /**
     * Requests the current capture session to stop. This method does not release AudioRecord;
     * it only calls stop() to unblock a pending read. The worker releases the recorder once
     * the read loop exits, avoiding concurrent/double release.
     */
    fun stopCapture() {
        val recorderToStop: AudioRecord?

        synchronized(engineLock) {
            val jobIsActive = captureJob?.isActive == true
            if (!captureRequested.get() && !jobIsActive) {
                val current = _captureState.value
                if (current.status != ChordCaptureStatus.ERROR &&
                    current.status != ChordCaptureStatus.REQUESTING_PERMISSION
                ) {
                    _captureState.value = current.copy(
                        status = ChordCaptureStatus.IDLE,
                        rmsNormalized = 0f,
                        peakNormalized = 0f,
                        clippingDetected = false
                    )
                }
                return
            }

            captureRequested.set(false)
            recorderToStop = audioRecord
            _captureState.value = _captureState.value.copy(
                status = ChordCaptureStatus.STOPPING,
                rmsNormalized = 0f,
                peakNormalized = 0f,
                clippingDetected = false
            )
        }

        if (recorderToStop != null) {
            try {
                if (recorderToStop.state == AudioRecord.STATE_INITIALIZED &&
                    recorderToStop.recordingState == AudioRecord.RECORDSTATE_RECORDING
                ) {
                    recorderToStop.stop()
                }
            } catch (_: Exception) {
                // The worker still owns release(); a stop race is handled during its cleanup.
            }
        }
    }

    /** Stops capture and closes the engine permanently. */
    fun release() {
        if (!isReleased.compareAndSet(false, true)) return
        stopCapture()
        captureScope.cancel()
    }

    private fun isSessionActive(sessionId: Long): Boolean {
        synchronized(engineLock) {
            return isSessionActiveLocked(sessionId)
        }
    }

    private fun isSessionActiveLocked(sessionId: Long): Boolean {
        return activeSessionId == sessionId && captureRequested.get() && !isReleased.get()
    }

    private fun setCaptureError(sessionId: Long, message: String) {
        synchronized(engineLock) {
            if (activeSessionId == sessionId && captureRequested.get()) {
                captureRequested.set(false)
                _captureState.value = _captureState.value.copy(
                    status = ChordCaptureStatus.ERROR,
                    errorMessage = message
                )
            }
        }
    }

    private fun finishSession(sessionId: Long) {
        synchronized(engineLock) {
            if (activeSessionId != sessionId) return

            captureRequested.set(false)
            val current = _captureState.value
            val finalStatus = if (current.status == ChordCaptureStatus.ERROR) {
                ChordCaptureStatus.ERROR
            } else {
                ChordCaptureStatus.IDLE
            }

            _captureState.value = current.copy(
                status = finalStatus,
                rmsNormalized = 0f,
                peakNormalized = 0f,
                clippingDetected = false
            )
            captureJob = null
            audioRecord = null
        }
    }

    private fun releaseAudioRecordSafely(recorder: AudioRecord) {
        try {
            if (recorder.state == AudioRecord.STATE_INITIALIZED) {
                try {
                    if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                        recorder.stop()
                    }
                } catch (_: Exception) {
                    // Continue to release even if stop() fails.
                }
            }
        } catch (_: Exception) {
            // Continue to release even if state inspection fails.
        }

        try {
            recorder.release()
        } catch (_: Exception) {
            // AudioRecord may already have been invalidated by the platform.
        }
    }

    private data class RecorderConfig(
        val audioRecord: AudioRecord,
        val sampleRate: Int,
        val bufferSizeBytes: Int
    )

    private data class InitializationResult(
        val config: RecorderConfig?,
        val errorMessage: String?
    )

    private companion object {
        const val NANOS_PER_SECOND = 1_000_000_000L
        const val PCM_FULL_SCALE = 32768.0f
        const val CLIPPING_THRESHOLD = 32760
    }
}