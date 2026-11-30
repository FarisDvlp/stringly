# ChordFeedback Stage 2 — Audio Dry-Run Analysis Report
**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  
**Phase:** Stage 2 — Audio Processing Refinement (Phase 1B Dry-Run)  
**Status:** Complete Analysis — ZERO WAV Files Written or Overwritten (100% Read-Only)  

---  

## 1. Executive Summary

### Corrections & Refinements Applied:
1. **Exact Sample-Based Duration Calculation**: Fixed RMS window duration calculation to use sample-exact indexing `(total_samples - quiet_start_sample) / framerate`, accounting for partial final windows and preventing false cutoff overestimation.
2. **Strict Pre-Attack Noise Floor Reliability**: Enforced robust statistical criteria ($\ge 20$ windows and $\ge 400$ms pre-attack duration). Arbitrary numerical fallbacks were removed. Noise-derived threshold candidates are explicitly marked `UNAVAILABLE` when pre-attack duration is insufficient.
3. **Removed Arbitrary Threshold Floors**: Removed hardcoded threshold floors. Candidates 1 & 2 use pure $3\times$ and $5\times$ 95th-percentile noise, while Candidates 3 & 4 evaluate $1.0\%$ and $2.5\%$ peak RMS independently.
4. **Separated Fade-Out Analysis**: Fade-out alternatives (50, 100, 150, 250ms) are evaluated **ONLY** for qualifying trailing-silence candidates. No automatic fade is forced over natural guitar sustain.
5. **Dry-Run Mode Guarantee**: Read master original WAV files exclusively. **ZERO WAV files written, overwritten, or modified**.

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

## 3. Individual Attack & Pre-Attack Noise Floor Analysis

| Chord | Attack Time | Leading Trim Candidate | Pre-Attack Windows | Pre-Attack Duration | Noise Median RMS | Noise 95th RMS | Noise Max RMS | Peak RMS | Noise Floor Reliability |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---|
| **A Major** | 0.78s | 0.77s | 39 | 0.78s | 3.15 | 4.24 | 16.79 | 3413.89 | **RELIABLE** |
| **B Major** | 0.88s | 0.87s | 44 | 0.88s | 4.71 | 5.7 | 45.45 | 3100.14 | **RELIABLE** |
| **C Major** | 0.86s | 0.85s | 43 | 0.86s | 6.01 | 8.8 | 36.35 | 3405.6 | **RELIABLE** |
| **D Major** | 0.92s | 0.91s | 46 | 0.92s | 2.93 | 24.14 | 38.65 | 3032.25 | **RELIABLE** |
| **E Major** | 0.88s | 0.87s | 44 | 0.88s | 15.04 | 18.16 | 33.21 | 2843.0 | **RELIABLE** |
| **F Major** | 0.78s | 0.77s | 39 | 0.78s | 1.44 | 7.44 | 17.56 | 2847.99 | **RELIABLE** |
| **G Major** | 0.8s | 0.79s | 40 | 0.8s | 5.4 | 10.01 | 13.65 | 3086.04 | **RELIABLE** |

---  

## 4. All Threshold Candidate Results

### Candidate 1 (3x 95th Noise)

| Chord | Threshold RMS | % of Peak RMS | Contiguous Quiet Duration | 250ms Met? | Candidate Cutoff | Candidate Playback Duration |
|---|---:|---:|---:|---|---:|---:|
| **A Major** | 12.73 | 0.37% | 0.05s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.02s (full) |
| **B Major** | 17.1 | 0.55% | 0.05s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **C Major** | 26.4 | 0.78% | 0.11s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.94s (full) |
| **D Major** | 72.42 | 2.39% | 0.13s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.879999999999999s (full) |
| **E Major** | 54.48 | 1.92% | 0.13s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **F Major** | 22.32 | 0.78% | 0.04s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 8.870000000000001s (full) |
| **G Major** | 30.02 | 0.97% | 0.07s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.0s (full) |

### Candidate 2 (5x 95th Noise)

| Chord | Threshold RMS | % of Peak RMS | Contiguous Quiet Duration | 250ms Met? | Candidate Cutoff | Candidate Playback Duration |
|---|---:|---:|---:|---|---:|---:|
| **A Major** | 21.22 | 0.62% | 0.09s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.02s (full) |
| **B Major** | 28.5 | 0.92% | 0.07s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **C Major** | 43.99 | 1.29% | 0.23s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.94s (full) |
| **D Major** | 120.7 | 3.98% | 0.27s | YES | 11.52s | 10.61s |
| **E Major** | 90.8 | 3.19% | 0.23s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **F Major** | 37.2 | 1.31% | 0.06s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 8.870000000000001s (full) |
| **G Major** | 50.03 | 1.62% | 0.11s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.0s (full) |

### Candidate 3 (1.0% Peak RMS)

| Chord | Threshold RMS | % of Peak RMS | Contiguous Quiet Duration | 250ms Met? | Candidate Cutoff | Candidate Playback Duration |
|---|---:|---:|---:|---|---:|---:|
| **A Major** | 34.14 | 1.0% | 0.15s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.02s (full) |
| **B Major** | 31.0 | 1.0% | 0.09s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **C Major** | 34.06 | 1.0% | 0.17s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.94s (full) |
| **D Major** | 30.32 | 1.0% | 0.05s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.879999999999999s (full) |
| **E Major** | 28.43 | 1.0% | 0.07s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **F Major** | 28.48 | 1.0% | 0.04s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 8.870000000000001s (full) |
| **G Major** | 30.86 | 1.0% | 0.07s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.0s (full) |

### Candidate 4 (2.5% Peak RMS)

| Chord | Threshold RMS | % of Peak RMS | Contiguous Quiet Duration | 250ms Met? | Candidate Cutoff | Candidate Playback Duration |
|---|---:|---:|---:|---|---:|---:|
| **A Major** | 85.35 | 2.5% | 0.37s | YES | 11.42s | 10.65s |
| **B Major** | 77.5 | 2.5% | 0.23s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **C Major** | 85.14 | 2.5% | 0.37s | YES | 11.42s | 10.57s |
| **D Major** | 75.81 | 2.5% | 0.13s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.879999999999999s (full) |
| **E Major** | 71.08 | 2.5% | 0.17s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 10.92s (full) |
| **F Major** | 71.2 | 2.5% | 0.12s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 8.870000000000001s (full) |
| **G Major** | 77.15 | 2.5% | 0.15s | NO | NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT | 11.0s (full) |

---  

## 5. Fade-Out Candidate Analysis (For Qualifying Cutoff Candidates)

| Chord | Qualifying Candidate | Fade Duration | Fade Start Time | Proposed Cutoff | Fade Start RMS | Fade Start % Peak | Overlaps Above-Threshold Signal? |
|---|---|---:|---:|---:|---:|---:|---|
| **A Major** | Candidate 4 (2.5% Peak RMS) | 50ms | 11.37s | 11.42s | 93.6 | 2.74% | YES (Fade starts while signal > thresh) |
| **A Major** | Candidate 4 (2.5% Peak RMS) | 100ms | 11.32s | 11.42s | 102.47 | 3.0% | YES (Fade starts while signal > thresh) |
| **A Major** | Candidate 4 (2.5% Peak RMS) | 150ms | 11.27s | 11.42s | 102.08 | 2.99% | YES (Fade starts while signal > thresh) |
| **A Major** | Candidate 4 (2.5% Peak RMS) | 250ms | 11.17s | 11.42s | 103.02 | 3.02% | YES (Fade starts while signal > thresh) |
| **C Major** | Candidate 4 (2.5% Peak RMS) | 50ms | 11.37s | 11.42s | 85.77 | 2.52% | YES (Fade starts while signal > thresh) |
| **C Major** | Candidate 4 (2.5% Peak RMS) | 100ms | 11.32s | 11.42s | 99.98 | 2.94% | YES (Fade starts while signal > thresh) |
| **C Major** | Candidate 4 (2.5% Peak RMS) | 150ms | 11.27s | 11.42s | 107.82 | 3.17% | YES (Fade starts while signal > thresh) |
| **C Major** | Candidate 4 (2.5% Peak RMS) | 250ms | 11.17s | 11.42s | 111.21 | 3.27% | YES (Fade starts while signal > thresh) |
| **D Major** | Candidate 2 (5x 95th Noise) | 50ms | 11.47s | 11.52s | 130.06 | 4.29% | YES (Fade starts while signal > thresh) |
| **D Major** | Candidate 2 (5x 95th Noise) | 100ms | 11.42s | 11.52s | 198.25 | 6.54% | YES (Fade starts while signal > thresh) |
| **D Major** | Candidate 2 (5x 95th Noise) | 150ms | 11.37s | 11.52s | 192.12 | 6.34% | YES (Fade starts while signal > thresh) |
| **D Major** | Candidate 2 (5x 95th Noise) | 250ms | 11.27s | 11.52s | 208.33 | 6.87% | YES (Fade starts while signal > thresh) |

---  

## 6. Individual Chord Recommendations

### A Major (`guitar_chord_A_major.wav`):
- **Leading Trim**: Suitable to remove 0.77s leading silence (attack occurs at 0.78s; 10ms pre-roll retained).
- **Noise Floor Estimate**: Reliable (95th noise RMS = 4.24).
- **Trailing Silence**: Contiguous trailing quiet of 0.37s detected under Candidate 4 (2.5% Peak RMS) (85.35 RMS). Candidate cutoff: **11.42s** (playback duration: **10.65s**).
- **Fade Options**: Evaluate 100ms or 150ms fade-out ending at 11.42s.
- **Manual Review**: Recommended to physically listen on device to confirm natural decay sustain.

### B Major (`guitar_chord_B_major.wav`):
- **Leading Trim**: Suitable to remove 0.87s leading silence (attack occurs at 0.88s; 10ms pre-roll retained).
- **Noise Floor Estimate**: Reliable (95th noise RMS = 5.7).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until original endpoint (11.79s).
- **Fade Options**: No automatic fade recommendation available. Preserve original endpoint pending manual listening review.
- **Manual Review**: Recommended to physically listen on device to confirm natural decay sustain.

### C Major (`guitar_chord_C_major.wav`):
- **Leading Trim**: Suitable to remove 0.85s leading silence (attack occurs at 0.86s; 10ms pre-roll retained).
- **Noise Floor Estimate**: Reliable (95th noise RMS = 8.8).
- **Trailing Silence**: Contiguous trailing quiet of 0.37s detected under Candidate 4 (2.5% Peak RMS) (85.14 RMS). Candidate cutoff: **11.42s** (playback duration: **10.57s**).
- **Fade Options**: Evaluate 100ms or 150ms fade-out ending at 11.42s.
- **Manual Review**: Recommended to physically listen on device to confirm natural decay sustain.

### D Major (`guitar_chord_D_major.wav`):
- **Leading Trim**: Suitable to remove 0.91s leading silence (attack occurs at 0.92s; 10ms pre-roll retained).
- **Noise Floor Estimate**: Reliable (95th noise RMS = 24.14).
- **Trailing Silence**: Contiguous trailing quiet of 0.27s detected under Candidate 2 (5x 95th Noise) (120.7 RMS). Candidate cutoff: **11.52s** (playback duration: **10.61s**).
- **Fade Options**: Evaluate 100ms or 150ms fade-out ending at 11.52s.
- **Manual Review**: Recommended to physically listen on device to confirm natural decay sustain.

### E Major (`guitar_chord_E_major.wav`):
- **Leading Trim**: Suitable to remove 0.87s leading silence (attack occurs at 0.88s; 10ms pre-roll retained).
- **Noise Floor Estimate**: Reliable (95th noise RMS = 18.16).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until original endpoint (11.79s).
- **Fade Options**: No automatic fade recommendation available. Preserve original endpoint pending manual listening review.
- **Manual Review**: Recommended to physically listen on device to confirm natural decay sustain.

### F Major (`guitar_chord_F_major.wav`):
- **Leading Trim**: Suitable to remove 0.77s leading silence (attack occurs at 0.78s; 10ms pre-roll retained).
- **Noise Floor Estimate**: Reliable (95th noise RMS = 7.44).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until original endpoint (9.64s).
- **Fade Options**: No automatic fade recommendation available. Preserve original endpoint pending manual listening review.
- **Manual Review**: Recommended to physically listen on device to confirm natural decay sustain.

### G Major (`guitar_chord_G_major.wav`):
- **Leading Trim**: Suitable to remove 0.79s leading silence (attack occurs at 0.8s; 10ms pre-roll retained).
- **Noise Floor Estimate**: Reliable (95th noise RMS = 10.01).
- **Trailing Silence**: No contiguous trailing quiet region $\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until original endpoint (11.79s).
- **Fade Options**: No automatic fade recommendation available. Preserve original endpoint pending manual listening review.
- **Manual Review**: Recommended to physically listen on device to confirm natural decay sustain.

---  

## 7. Synthetic Validation Results

| Synthetic Test Scenario | Result | Status |
|---|---|---|
| **Test A (Leading silence not counted as trailing)** | PASS | **PASSED** |
| **Test B (Insufficient trailing silence rejected)** | PASS | **PASSED** |
| **Test C (Valid contiguous trailing silence detected)** | PASS | **PASSED** |
| **Test D (Loud window interrupts earlier quiet)** | PASS | **PASSED** |
| **Test E (Sample-exact partial final window duration)** | PASS | **PASSED** |

---  

## 8. Approval Required Before WAV Processing

1. **Leading Silence Trim Approval**: Confirm removing ~0.77s–0.91s leading silence across all 7 chords for instant playback response.
2. **Trailing Decay Cutoff Approval**: Confirm whether to preserve full natural decay endpoints (~10.8s for A, B, C, D, E, G; 8.8s for F) or apply candidate cutoffs.
3. **WAV File Generation Approval**: Wait for explicit user confirmation before writing optimized WAV files to `app/src/main/assets/audio/chord_feedback/`.
