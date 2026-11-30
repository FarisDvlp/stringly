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
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

enum class ChordCaptureStatus {
    IDLE,
    REQUESTING_PERMISSION,
    CAPTURING,
    ERROR
}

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
        if (!pcmSamples.contentEquals(other.pcmSamples)) return false
        if (sampleRate != other.sampleRate) return false
        if (timestampNanos != other.timestampNanos) return false
        if (frameNumber != other.frameNumber) return false
        return true
    }

    override fun hashCode(): Int {
        var result = pcmSamples.contentHashCode()
        result = 31 * result + sampleRate
        result = 31 * result + timestampNanos.hashCode()
        result = 31 * result + frameNumber.hashCode()
        return result
    }
}

data class ChordCaptureState(
    val status: ChordCaptureStatus = ChordCaptureStatus.IDLE,
    val hasPermission: Boolean = false,
    val actualSampleRate: Int = 44100,
    val rmsNormalized: Float = 0f,
    val peakNormalized: Float = 0f,
    val framesCaptured: Long = 0L,
    val clippingDetected: Boolean = false,
    val clippingCount: Long = 0L,
    val errorMessage: String? = null
)

class ChordAudioCaptureEngine {

    private val captureScope = CoroutineScope(Dispatchers.IO)
    private var captureJob: Job? = null

    private var audioRecord: AudioRecord? = null
    private val isCapturing = AtomicBoolean(false)

    private val _captureState = MutableStateFlow(ChordCaptureState())
    val captureState: StateFlow<ChordCaptureState> = _captureState.asStateFlow()

    private val _audioFrameFlow = MutableSharedFlow<ChordAudioFrame>(
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val audioFrameFlow: SharedFlow<ChordAudioFrame> = _audioFrameFlow.asSharedFlow()

    /**
     * Checks if RECORD_AUDIO permission is currently granted.
     */
    fun checkPermission(context: Context): Boolean {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        _captureState.value = _captureState.value.copy(hasPermission = granted)
        return granted
    }

    /**
     * Starts real-time microphone capture on Dispatchers.IO.
     * Tries 44,100 Hz first, falling back to 48,000 Hz if required by the device hardware.
     */
    @Synchronized
    fun startCapture(context: Context) {
        if (!checkPermission(context)) {
            _captureState.value = _captureState.value.copy(
                status = ChordCaptureStatus.REQUESTING_PERMISSION,
                errorMessage = "Microphone permission RECORD_AUDIO is required"
            )
            return
        }

        if (isCapturing.get()) {
            return // Already capturing
        }

        stopCapture() // Clean up any previous job

        isCapturing.set(true)
        _captureState.value = _captureState.value.copy(
            status = ChordCaptureStatus.CAPTURING,
            hasPermission = true,
            errorMessage = null
        )

        captureJob = captureScope.launch {
            runCaptureLoop()
        }
    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    private fun runCaptureLoop() {
        val preferredSampleRates = intArrayOf(44100, 48000)
        var selectedRate = 44100
        var recordInstance: AudioRecord? = null
        var minBufferSize = 0

        for (rate in preferredSampleRates) {
            try {
                val minBuf = AudioRecord.getMinBufferSize(
                    rate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )

                if (minBuf > 0) {
                    val bufSize = maxOf(minBuf * 2, rate / 2)
                    val rec = AudioRecord(
                        MediaRecorder.AudioSource.MIC,
                        rate,
                        AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufSize
                    )

                    if (rec.state == AudioRecord.STATE_INITIALIZED) {
                        recordInstance = rec
                        selectedRate = rate
                        minBufferSize = bufSize
                        break
                    } else {
                        rec.release()
                    }
                }
            } catch (_: SecurityException) {
                // Security exception if permission revoked
                break
            } catch (_: Exception) {
                // Try next sample rate fallback
            }
        }

        if (recordInstance == null) {
            isCapturing.set(false)
            _captureState.value = _captureState.value.copy(
                status = ChordCaptureStatus.ERROR,
                errorMessage = "Failed to initialize AudioRecord on 44.1kHz / 48kHz"
            )
            return
        }

        audioRecord = recordInstance

        try {
            recordInstance.startRecording()
        } catch (e: Exception) {
            isCapturing.set(false)
            releaseAudioRecordSafely(recordInstance)
            _captureState.value = _captureState.value.copy(
                status = ChordCaptureStatus.ERROR,
                errorMessage = e.localizedMessage ?: "AudioRecord startRecording failed"
            )
            return
        }

        val readChunkSize = maxOf(1024, minBufferSize / 4)
        val readBuffer = ShortArray(readChunkSize)
        var frameCounter = 0L
        var totalClippingCount = 0L

        try {
            while (isCapturing.get()) {
                val readSize = recordInstance.read(readBuffer, 0, readChunkSize)

                if (readSize > 0) {
                    val timestampNanos = System.nanoTime()
                    frameCounter++

                    // Fresh copy of PCM samples for DSP consumers
                    val frameSamples = readBuffer.copyOf(readSize)
                    val audioFrame = ChordAudioFrame(
                        pcmSamples = frameSamples,
                        sampleRate = selectedRate,
                        timestampNanos = timestampNanos,
                        frameNumber = frameCounter
                    )
                    _audioFrameFlow.tryEmit(audioFrame)

                    // Calculate PCM Signal Metrics
                    var sumSquare = 0.0
                    var maxAbs = 0
                    var bufferClipping = false

                    for (i in 0 until readSize) {
                        val sample = frameSamples[i].toInt()
                        val absVal = kotlin.math.abs(sample)
                        if (absVal > maxAbs) {
                            maxAbs = absVal
                        }
                        if (absVal >= 32760) {
                            bufferClipping = true
                        }
                        sumSquare += sample.toDouble() * sample.toDouble()
                    }

                    if (bufferClipping) {
                        totalClippingCount++
                    }

                    val meanSquare = sumSquare / readSize
                    val rms = sqrt(meanSquare).toFloat()
                    val rmsNorm = (rms / 32768.0f).coerceIn(0f, 1f)
                    val peakNorm = (maxAbs / 32768.0f).coerceIn(0f, 1f)

                    // Update UI state metrics
                    _captureState.value = ChordCaptureState(
                        status = ChordCaptureStatus.CAPTURING,
                        hasPermission = true,
                        actualSampleRate = selectedRate,
                        rmsNormalized = rmsNorm,
                        peakNormalized = peakNorm,
                        framesCaptured = frameCounter,
                        clippingDetected = bufferClipping,
                        clippingCount = totalClippingCount,
                        errorMessage = null
                    )

                } else if (readSize < 0) {
                    val errorDetail = when (readSize) {
                        AudioRecord.ERROR_INVALID_OPERATION -> "ERROR_INVALID_OPERATION"
                        AudioRecord.ERROR_BAD_VALUE -> "ERROR_BAD_VALUE"
                        AudioRecord.ERROR_DEAD_OBJECT -> "ERROR_DEAD_OBJECT"
                        else -> "Read error code $readSize"
                    }
                    _captureState.value = _captureState.value.copy(
                        status = ChordCaptureStatus.ERROR,
                        errorMessage = "AudioRecord read failed: $errorDetail"
                    )
                    break
                }
            }
        } catch (e: Exception) {
            _captureState.value = _captureState.value.copy(
                status = ChordCaptureStatus.ERROR,
                errorMessage = e.localizedMessage ?: "Exception during audio capture loop"
            )
        } finally {
            isCapturing.set(false)
            releaseAudioRecordSafely(recordInstance)
            if (_captureState.value.status == ChordCaptureStatus.CAPTURING) {
                _captureState.value = _captureState.value.copy(status = ChordCaptureStatus.IDLE)
            }
        }
    }

    /**
     * Stops audio capture and safely releases AudioRecord resources.
     */
    @Synchronized
    fun stopCapture() {
        isCapturing.set(false)
        captureJob?.cancel()
        captureJob = null

        val rec = audioRecord
        audioRecord = null
        releaseAudioRecordSafely(rec)

        val currentState = _captureState.value
        _captureState.value = currentState.copy(
            status = ChordCaptureStatus.IDLE,
            rmsNormalized = 0f,
            peakNormalized = 0f
        )
    }

    /**
     * Fully releases all resources.
     */
    fun release() {
        stopCapture()
    }

    private fun releaseAudioRecordSafely(rec: AudioRecord?) {
        if (rec == null) return
        try {
            if (rec.state == AudioRecord.STATE_INITIALIZED) {
                try {
                    rec.stop()
                } catch (_: Exception) {
                }
            }
            rec.release()
        } catch (_: Exception) {
        }
    }
}
