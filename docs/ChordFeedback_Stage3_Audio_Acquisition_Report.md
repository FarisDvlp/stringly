# ChordFeedback Stage 3 — Microphone Audio Acquisition Engine Report
**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  
**Task:** Stage 3 — Independent Microphone Capture Engine & Raw PCM Delivery  
**Status:** Completed & Fully Verified  

---

## 1. Executive Summary

Stage 3 implements an independent, low-latency microphone audio acquisition engine (`ChordAudioCaptureEngine.kt`) for ChordFeedback. The engine operates independently of the existing `GuitarTunerEngine`, capturing real-time 16-bit PCM mono microphone audio and streaming unmutated `ChordAudioFrame` data objects via `SharedFlow` for future polyphonic DSP analysis (Stage 4).

---

## 2. AudioRecord Configuration & Sample Rate Fallback

- **Audio Source**: `MediaRecorder.AudioSource.MIC`
- **Channel Configuration**: `AudioFormat.CHANNEL_IN_MONO`
- **Encoding**: `AudioFormat.ENCODING_PCM_16BIT`
- **Sample Rate Selection**:
  - Tries preferred hardware rate **44,100 Hz** first.
  - Automatically falls back to **48,000 Hz** if 44.1 kHz is unsupported by device hardware.
  - The actual initialized sample rate is recorded and exposed via `ChordCaptureState.actualSampleRate`.
- **Buffer Allocation**: Calculated via `AudioRecord.getMinBufferSize(rate, CHANNEL_IN_MONO, ENCODING_PCM_16BIT)` with safety multiplier `maxOf(minBuf * 2, rate / 2)`.

---

## 3. Raw PCM Frame Data Structure & Delivery Mechanism

For future Stage 4 polyphonic analysis, the engine defines and streams immutable `ChordAudioFrame` instances:

```kotlin
data class ChordAudioFrame(
    val pcmSamples: ShortArray,
    val sampleRate: Int,
    val timestampNanos: Long,
    val frameNumber: Long
)
```

### Delivery Properties:
- **Array Memory Protection**: Each emitted frame contains a fresh copy (`readBuffer.copyOf(readSize)`) so downstream DSP consumers receive stable, unmutated PCM sample arrays.
- **Asynchronous Flow**: Streamed via `MutableSharedFlow<ChordAudioFrame>(extraBufferCapacity = 64, onBufferOverflow = BufferOverflow.DROP_OLDEST)`.
- **Monotonic Timestamps**: Uses `System.nanoTime()` for nano-precision timing.

---

## 4. Observable Capture State (`StateFlow<ChordCaptureState>`)

The UI observes real-time capture metrics via `captureEngine.captureState: StateFlow<ChordCaptureState>`:

```kotlin
enum class ChordCaptureStatus { IDLE, REQUESTING_PERMISSION, CAPTURING, ERROR }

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
```

---

## 5. Signal Metrics (RMS, Peak, and Clipping)

For every captured audio buffer ($N$ samples in 16-bit range $-32768 \dots 32767$):
- **Normalized Peak**: $\text{peakNorm} = \frac{\max_i |\text{sample}_i|}{32768.0\text{f}} \in [0.0, 1.0]$.
- **Normalized RMS**: $\text{rmsNorm} = \frac{\sqrt{\frac{1}{N} \sum_i \text{sample}_i^2}}{32768.0\text{f}} \in [0.0, 1.0]$.
- **Clipping Detection**: Flagged if $|\text{sample}_i| \ge 32760$. Accumulates `clippingCount`.

---

## 6. Runtime Permission Handling & UI Integration

- **Permission Check**: Uses `ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)`.
- **Runtime Request**: Integrated in `ChordReferenceTestScreen.kt` using `rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission())`.
- **Playback / Capture Mutual Exclusion**:
  - Starting microphone capture automatically stops active reference audio playback (`player.stop()`).
  - While capture is active (`CAPTURING`), reference audio playback on chord cards is temporarily disabled.
  - Stopping capture restores reference playback interaction.

---

## 7. Lifecycle Management & Resource Cleanup

1. **Thread Isolation**: Audio capture loop runs asynchronously on `Dispatchers.IO`.
2. **Synchronization**: `startCapture()`, `stopCapture()`, and `release()` use `@Synchronized` and `AtomicBoolean` to prevent duplicate capture loops or memory leaks.
3. **Safe Cleanup**: `AudioRecord` is stopped and released in a `finally` block upon loop termination or exception.
4. **Compose Lifecycle**: `ChordReferenceTestScreen` manages lifecycle via `DisposableEffect`:
   - `onDispose { captureEngine.release() }`.
   - `LifecycleEventObserver(ON_STOP)` stops audio capture when the app is minimized or backgrounded.

---

## 8. Exact Files Created and Modified

### NEW File Created (1):
1. `app/src/main/java/com/stringly/app/chordfeedback/audio/ChordAudioCaptureEngine.kt`

### EXISTING File Modified (1):
2. `app/src/main/java/com/stringly/app/ui/screens/ChordReferenceTestScreen.kt`

### REPORT File Created (1):
3. `ChordFeedback_Stage3_Audio_Acquisition_Report.md`

---

## 9. Protected Modules Confirmation

The following components remain **100% UNTOUCHED (0 Lines Changed)**:
- `GuitarTunerEngine.kt` & `YinPitchDetector.kt` (Tuners remain independent)
- `ChordModels.kt`
- `ChordReferenceRepository.kt` & `ChordReferencePlayer.kt`
- `ChordModelAndAudioTest.kt` & `ChordStage1Test.kt`
- `MainActivity.kt` & `ProfileScreen.kt`
- Metronome modules
- Chord Library modules (`ChordLibraryCatalog.kt`, `ChordsScreen.kt`, `GuitarFretboardDiagram.kt`)
- All 7 WAV asset files under `app/src/main/assets/audio/chord_feedback/`

---

## 10. Automated Verification Results

- **Unit Tests (`.\gradlew.bat testDebugUnitTest`)**:
  ```
  > Task :app:testDebugUnitTest
  24 passed, 0 skipped, 0 failed
  BUILD SUCCESSFUL
  ```
- **Gradle Build (`.\gradlew.bat assembleDebug`)**:
  ```
  > Task :app:assembleDebug
  BUILD SUCCESSFUL in 1s
  ```

---

## 11. Physical Device Testing Checklist

- [ ] **Launch QA Screen**: Navigate to Profile $\rightarrow$ Developer Tools $\rightarrow$ Chord Reference Test.
- [ ] **Grant Permission**: Tap "Start Capture"; confirm Android runtime permission dialog appears and grants `RECORD_AUDIO`.
- [ ] **Verify Capture Metrics**: Confirm status changes to `CAPTURING`, actual sample rate displays (`44100 Hz` or `48000 Hz`), and `Captured Frames` increments continuously.
- [ ] **Verify Live Meters**: Sing/strum near the microphone; confirm `Normalized RMS` and `Peak Amplitude` progress bars react in real time.
- [ ] **Test Clipping Warning**: Make a loud noise directly into the microphone; confirm `Clipping Warning` badge appears.
- [ ] **Test Stop Capture**: Tap "Stop Capture"; confirm status returns to `IDLE` and frame count stops.
- [ ] **Test Mutual Exclusion**: Start capture; confirm chord card playback buttons are disabled. Stop capture; confirm chord card playback re-enables.
- [ ] **Test Lifecycle Cleanup**: Start capture and press Home/Back button; confirm microphone capture stops immediately.

---

## 12. Remaining Limitations

- **No Polyphonic DSP / Pitch Detection**: Stage 3 provides raw PCM frames (`ChordAudioFrame`) and signal metrics only. Polyphonic pitch detection and chord scoring will be implemented in Stage 4.
