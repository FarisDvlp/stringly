# ChordFeedback Stage 2 — Audio Dry-Run Analysis Report
**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  
**Phase:** Stage 2 — Final Audio Dry-Run Refinement  
**Status:** Complete Analysis — ZERO WAV Files Written or Overwritten (100% Read-Only)  

---  

## 1. Executive Summary

### Simplified Strategy Applied:
1. **Single Adaptive Threshold**: Simplified to $\text{threshold} = \max(\text{noise\_95th} \times 5.0, \text{peak\_rms} \times 0.025)$, combining measured background noise floor with a $2.5\%$ peak-relative threshold.
2. **In-Quiet-Region 100ms Cosine Fade**: For qualifying recordings (trailing quiet $\ge 250$ms), a 100ms cosine fade starts at `quiet_start_sample` (inside the quiet region) and ends 100ms later, preserving earlier audible guitar sustain.
3. **Original Endpoint Preservation**: For recordings where trailing quiet is $< 250$ms, no automatic trailing trimming or fade is applied; full original recording endpoint is preserved for manual listening review.
4. **Dry-Run Mode Guarantee**: Read master original WAV files exclusively. **ZERO WAV files written, overwritten, or modified**.

---  

## 2. Master Original WAV Metadata

| Chord | Filename | Original Duration | Sample Rate | Channels | Bit Depth | Master SHA-256 Hash |
|---|---|---:|---:|---:|---:|---|
| **A Major** | `guitar_chord_A_major.wav` | 11.79s | 44100 Hz | Mono | 16-bit | `1b789e8afcf3397092feef1f3b9c34a71c10aea2b6f3a6293a9838a82fbf9821` |
| **B Major** | `guitar_chord_B_major.wav` | 11.79s | 44100 Hz | Mono | 16-bit | `e1441e07dae52128bd7d444117ad5e3f46e17946abd37575af4c53d61211a5d5` |
| **C Major** | `guitar_chord_C_major.wav` | 11.79s | 44100 Hz | Mono | 16-bit | `eaa63bbb042b6deded14c2e5b8683818fb219efe056161be6ba924508a3e48b6` |
| **D Major** | `guitar_chord_D_major.wav` | 11.79s | 44100 Hz | Mono | 16-bit | `0c3471adb101c6269c2039a4f337317b6a048e3af3099c10eecce70c5a88c1f4` |
| **E Major** | `guitar_chord_E_major.wav` | 11.79s | 44100 Hz | Mono | 16-bit | `f8eaa53fd9d4f13d225df831b10a1139e1a06b2ab557caefdf679d4f7dbe217d` |
| **F Major** | `guitar_chord_F_major.wav` | 9.64s | 44100 Hz | Mono | 16-bit | `c1956c2745d4c16bda4ef31245b0ead3c64932a488428fe33701b55f57b2771a` |
| **G Major** | `guitar_chord_G_major.wav` | 11.79s | 44100 Hz | Mono | 16-bit | `bee9f50c71cc82e6720aee6913827ca629d75f19b311e84d08b6526484114e06` |

---  

## 3. Simplified Audio Dry-Run Results Table

| Chord | Original Duration | Leading Trim | Trailing Quiet | Fade Duration | Final Cutoff | Final Playback Duration | Action & Status |
|---|---:|---:|---:|---:|---:|---:|---|
| **A Major** | 11.79s | **0.77s** | 0.37s | 100 ms | **11.52s** | **10.75s** | TRIMMED (Qualifying trailing quiet detected) |
| **B Major** | 11.79s | **0.87s** | 0.23s | None | **11.79s** | **10.92s** | PRESERVED FULL (Trailing quiet < 250ms; Manual review needed) |
| **C Major** | 11.79s | **0.85s** | 0.37s | 100 ms | **11.52s** | **10.67s** | TRIMMED (Qualifying trailing quiet detected) |
| **D Major** | 11.79s | **0.91s** | 0.27s | 100 ms | **11.62s** | **10.71s** | TRIMMED (Qualifying trailing quiet detected) |
| **E Major** | 11.79s | **0.87s** | 0.23s | None | **11.79s** | **10.92s** | PRESERVED FULL (Trailing quiet < 250ms; Manual review needed) |
| **F Major** | 9.64s | **0.77s** | 0.12s | None | **9.64s** | **8.87s** | PRESERVED FULL (Trailing quiet < 250ms; Manual review needed) |
| **G Major** | 11.79s | **0.79s** | 0.15s | None | **11.79s** | **11.0s** | PRESERVED FULL (Trailing quiet < 250ms; Manual review needed) |

---  

## 4. Individual Chord Rationale & Classification Summary

### A Major (`guitar_chord_A_major.wav`):
- **Leading Trim**: Remove 0.77s leading silence (attack occurs at 0.78s; 10ms pre-roll retained).
- **Adaptive Threshold**: 85.35 RMS (Peak RMS = 3413.89, Noise 95th = 4.24).
- **Trailing Silence**: Qualifying contiguous quiet of 0.37s detected. 100ms fade starts at quiet start sample. Final cutoff: **11.52s** (playback duration: **10.75s**).
- **Manual Review**: Recommended for physical on-device listening test.

### B Major (`guitar_chord_B_major.wav`):
- **Leading Trim**: Remove 0.87s leading silence (attack occurs at 0.88s; 10ms pre-roll retained).
- **Adaptive Threshold**: 77.5 RMS (Peak RMS = 3100.14, Noise 95th = 5.7).
- **Trailing Silence**: Contiguous quiet is only 0.23s ($< 250\text{ms}$). **Preserve original endpoint** (11.79s) to protect natural guitar decay.
- **Manual Review**: Recommended for physical on-device listening test.

### C Major (`guitar_chord_C_major.wav`):
- **Leading Trim**: Remove 0.85s leading silence (attack occurs at 0.86s; 10ms pre-roll retained).
- **Adaptive Threshold**: 85.14 RMS (Peak RMS = 3405.6, Noise 95th = 8.8).
- **Trailing Silence**: Qualifying contiguous quiet of 0.37s detected. 100ms fade starts at quiet start sample. Final cutoff: **11.52s** (playback duration: **10.67s**).
- **Manual Review**: Recommended for physical on-device listening test.

### D Major (`guitar_chord_D_major.wav`):
- **Leading Trim**: Remove 0.91s leading silence (attack occurs at 0.92s; 10ms pre-roll retained).
- **Adaptive Threshold**: 120.7 RMS (Peak RMS = 3032.25, Noise 95th = 24.14).
- **Trailing Silence**: Qualifying contiguous quiet of 0.27s detected. 100ms fade starts at quiet start sample. Final cutoff: **11.62s** (playback duration: **10.71s**).
- **Manual Review**: Recommended for physical on-device listening test.

### E Major (`guitar_chord_E_major.wav`):
- **Leading Trim**: Remove 0.87s leading silence (attack occurs at 0.88s; 10ms pre-roll retained).
- **Adaptive Threshold**: 90.8 RMS (Peak RMS = 2843.0, Noise 95th = 18.16).
- **Trailing Silence**: Contiguous quiet is only 0.23s ($< 250\text{ms}$). **Preserve original endpoint** (11.79s) to protect natural guitar decay.
- **Manual Review**: Recommended for physical on-device listening test.

### F Major (`guitar_chord_F_major.wav`):
- **Leading Trim**: Remove 0.77s leading silence (attack occurs at 0.78s; 10ms pre-roll retained).
- **Adaptive Threshold**: 71.2 RMS (Peak RMS = 2847.99, Noise 95th = 7.44).
- **Trailing Silence**: Contiguous quiet is only 0.12s ($< 250\text{ms}$). **Preserve original endpoint** (9.64s) to protect natural guitar decay.
- **Manual Review**: Recommended for physical on-device listening test.

### G Major (`guitar_chord_G_major.wav`):
- **Leading Trim**: Remove 0.79s leading silence (attack occurs at 0.8s; 10ms pre-roll retained).
- **Adaptive Threshold**: 77.15 RMS (Peak RMS = 3086.04, Noise 95th = 10.01).
- **Trailing Silence**: Contiguous quiet is only 0.15s ($< 250\text{ms}$). **Preserve original endpoint** (11.79s) to protect natural guitar decay.
- **Manual Review**: Recommended for physical on-device listening test.

---  

## 5. Synthetic Validation Results (Tests A - E)

| Synthetic Test Scenario | Result | Status |
|---|---|---|
| **Test A (Leading silence not counted as trailing)** | PASS | **PASSED** |
| **Test B (Insufficient trailing silence rejected)** | PASS | **PASSED** |
| **Test C (Valid contiguous trailing silence detected)** | PASS | **PASSED** |
| **Test D (Loud window interrupts earlier quiet)** | PASS | **PASSED** |
| **Test E (Sample-exact partial final window duration)** | PASS | **PASSED** |

---  

## 6. Approval Required Before WAV Processing

1. **Confirm Classification Results**: Confirm the dry-run classifications (A, C, D Major trimmed; B, E, F, G Major full endpoints preserved).
2. **WAV File Processing**: Upon explicit user confirmation, run audio processing to update runtime assets in `app/src/main/assets/audio/chord_feedback/`.
