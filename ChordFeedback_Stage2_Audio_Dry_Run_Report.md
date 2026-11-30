# ChordFeedback Stage 2 — Audio Dry-Run Analysis Report
**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  
**Phase:** Stage 2 — Audio Processing Correction (Dry-Run Mode)  
**Status:** Complete Analysis — ZERO WAV Files Written or Overwritten (100% Read-Only)  

---  

## 1. Executive Summary

### Previous Logical Bug Identified:
In the previous script, when scanning backwards for trailing silence, if an above-threshold window was encountered before accumulating 250ms of quiet, the algorithm reset its counter and **continued scanning further backwards into the middle/beginning of the recording**. This caused it to skip over loud guitar audio and incorrectly identify leading silence as trailing silence. Subsequently, a 3-second minimum duration safeguard was hit, forcing chords D, E, F, G to exactly 3.0 seconds.

### Corrected Contiguous Algorithm:
The algorithm now scans backwards starting from the **VERY LAST RMS window** and **STOPS IMMEDIATELY at the first above-threshold window**. It counts only the contiguous near-silent windows directly connected to the endpoint of the file. If no contiguous trailing quiet region $\ge 250$ms exists, it explicitly reports that no safe automatic cutoff was detected and recommends preserving the original endpoint.

### Dry-Run Mode Guarantee:
This dry-run execution analyzed the master original files in `tools/audio_source/chord_feedback_original/` and **wrote ZERO WAV files**. Runtime assets in `app/src/main/assets/audio/chord_feedback/` were **NOT modified**.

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

## 3. Individual Pre-Attack Noise Floor & Attack Analysis

| Chord | Attack Time | Leading Trim Candidate | Pre-Attack Median RMS | Pre-Attack 95th RMS | Peak RMS | Noise Floor Reliability |
|---|---:|---:|---:|---:|---:|---|
| **A Major** | 0.78s | 0.77s | 3.15 | 4.5 | 3413.89 | Reliable |
| **B Major** | 0.88s | 0.87s | 4.76 | 5.72 | 3100.14 | Reliable |
| **C Major** | 0.86s | 0.85s | 6.01 | 8.81 | 3405.6 | Reliable |
| **D Major** | 0.92s | 0.91s | 2.95 | 25.58 | 3032.25 | Reliable |
| **E Major** | 0.88s | 0.87s | 15.11 | 18.19 | 2843.0 | Reliable |
| **F Major** | 0.78s | 0.77s | 1.44 | 10.97 | 2847.99 | Reliable |
| **G Major** | 0.8s | 0.79s | 5.48 | 10.1 | 3086.04 | Reliable |

---  

## 4. Trailing-Silence Analysis Across Candidate Thresholds

### Candidate 1 (3x 95th Noise)

| Chord | Threshold RMS | % of Peak RMS | Contiguous Quiet Duration | 250ms Met? | Candidate Cutoff | Candidate Playback Duration |
|---|---:|---:|---:|---|---:|---:|
| **A Major** | 15.0 | 0.44% | 0.08s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.02s (full) |
| **B Major** | 17.17 | 0.55% | 0.06s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **C Major** | 26.42 | 0.78% | 0.12s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.94s (full) |
| **D Major** | 76.73 | 2.53% | 0.2s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.879999999999999s (full) |
| **E Major** | 54.58 | 1.92% | 0.14s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **F Major** | 32.91 | 1.16% | 0.08s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 8.870000000000001s (full) |
| **G Major** | 30.3 | 0.98% | 0.08s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.0s (full) |

### Candidate 2 (5x 95th Noise)

| Chord | Threshold RMS | % of Peak RMS | Contiguous Quiet Duration | 250ms Met? | Candidate Cutoff | Candidate Playback Duration |
|---|---:|---:|---:|---|---:|---:|
| **A Major** | 25.0 | 0.73% | 0.12s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.02s (full) |
| **B Major** | 28.62 | 0.92% | 0.08s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **C Major** | 44.04 | 1.29% | 0.24s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.94s (full) |
| **D Major** | 127.89 | 4.22% | 0.28s | YES | 11.52s | 10.61s |
| **E Major** | 90.97 | 3.2% | 0.24s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **F Major** | 54.85 | 1.93% | 0.12s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 8.870000000000001s (full) |
| **G Major** | 50.5 | 1.64% | 0.12s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.0s (full) |

### Candidate 3 (1.0% Peak RMS)

| Chord | Threshold RMS | % of Peak RMS | Contiguous Quiet Duration | 250ms Met? | Candidate Cutoff | Candidate Playback Duration |
|---|---:|---:|---:|---|---:|---:|
| **A Major** | 34.14 | 1.0% | 0.16s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.02s (full) |
| **B Major** | 31.0 | 1.0% | 0.1s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **C Major** | 34.06 | 1.0% | 0.18s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.94s (full) |
| **D Major** | 30.32 | 1.0% | 0.06s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.879999999999999s (full) |
| **E Major** | 28.43 | 1.0% | 0.08s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **F Major** | 28.48 | 1.0% | 0.06s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 8.870000000000001s (full) |
| **G Major** | 30.86 | 1.0% | 0.08s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.0s (full) |

### Candidate 4 (2.5% Peak RMS)

| Chord | Threshold RMS | % of Peak RMS | Contiguous Quiet Duration | 250ms Met? | Candidate Cutoff | Candidate Playback Duration |
|---|---:|---:|---:|---|---:|---:|
| **A Major** | 85.35 | 2.5% | 0.38s | YES | 11.42s | 10.65s |
| **B Major** | 77.5 | 2.5% | 0.24s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **C Major** | 85.14 | 2.5% | 0.38s | YES | 11.42s | 10.57s |
| **D Major** | 75.81 | 2.5% | 0.14s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.879999999999999s (full) |
| **E Major** | 71.08 | 2.5% | 0.18s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **F Major** | 71.2 | 2.5% | 0.14s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 8.870000000000001s (full) |
| **G Major** | 77.15 | 2.5% | 0.16s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.0s (full) |

---  

## 5. Individual Audio Recommendations

### A Major (`guitar_chord_A_major.wav`):
- **Leading Silence**: Remove 0.77s leading silence (attack occurs at 0.78s; 10ms pre-roll retained).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until end of file (11.79s).
- **Fade-out**: Apply 250ms smooth cosine fade-out immediately preceding the selected cutoff point.
- **Manual Review**: Recommended to physically listen to confirm natural decay sustain.

### B Major (`guitar_chord_B_major.wav`):
- **Leading Silence**: Remove 0.87s leading silence (attack occurs at 0.88s; 10ms pre-roll retained).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until end of file (11.79s).
- **Fade-out**: Apply 250ms smooth cosine fade-out immediately preceding the selected cutoff point.
- **Manual Review**: Recommended to physically listen to confirm natural decay sustain.

### C Major (`guitar_chord_C_major.wav`):
- **Leading Silence**: Remove 0.85s leading silence (attack occurs at 0.86s; 10ms pre-roll retained).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until end of file (11.79s).
- **Fade-out**: Apply 250ms smooth cosine fade-out immediately preceding the selected cutoff point.
- **Manual Review**: Recommended to physically listen to confirm natural decay sustain.

### D Major (`guitar_chord_D_major.wav`):
- **Leading Silence**: Remove 0.91s leading silence (attack occurs at 0.92s; 10ms pre-roll retained).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until end of file (11.79s).
- **Fade-out**: Apply 250ms smooth cosine fade-out immediately preceding the selected cutoff point.
- **Manual Review**: Recommended to physically listen to confirm natural decay sustain.

### E Major (`guitar_chord_E_major.wav`):
- **Leading Silence**: Remove 0.87s leading silence (attack occurs at 0.88s; 10ms pre-roll retained).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until end of file (11.79s).
- **Fade-out**: Apply 250ms smooth cosine fade-out immediately preceding the selected cutoff point.
- **Manual Review**: Recommended to physically listen to confirm natural decay sustain.

### F Major (`guitar_chord_F_major.wav`):
- **Leading Silence**: Remove 0.77s leading silence (attack occurs at 0.78s; 10ms pre-roll retained).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until end of file (9.64s).
- **Fade-out**: Apply 250ms smooth cosine fade-out immediately preceding the selected cutoff point.
- **Manual Review**: Recommended to physically listen to confirm natural decay sustain.

### G Major (`guitar_chord_G_major.wav`):
- **Leading Silence**: Remove 0.79s leading silence (attack occurs at 0.8s; 10ms pre-roll retained).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until end of file (11.79s).
- **Fade-out**: Apply 250ms smooth cosine fade-out immediately preceding the selected cutoff point.
- **Manual Review**: Recommended to physically listen to confirm natural decay sustain.

---  

## 6. Internal Algorithm Validation Results

| Synthetic Test Scenario | Result | Status |
|---|---|---|
| **Test A (Leading silence not counted as trailing)** | PASS | **PASSED** |
| **Test B (Insufficient trailing silence rejected)** | PASS | **PASSED** |
| **Test C (Valid contiguous trailing silence detected)** | PASS | **PASSED** |
| **Test D (Loud window interrupts earlier quiet)** | PASS | **PASSED** |

---  

## 7. Proposed Next Actions (Awaiting User Approval)

1. **Review Cutoff Criteria**: Approve whether to use Candidate 1 (Adaptive Noise Floor 3x 95th) or Candidate 3 (Conservative 1.0% Peak) or preserve full endpoints.
2. **Apply Optimization**: Upon explicit user approval, run audio processing to update runtime assets in `app/src/main/assets/audio/chord_feedback/`.
3. **Physical Device Listening**: Verify playback quality on physical device.
