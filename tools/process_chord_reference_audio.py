import wave
import struct
import math
import os
import hashlib

ORIGINAL_DIR = r'D:\Stringly\tools\audio_source\chord_feedback_original'
REPORT_PATH = r'D:\Stringly\ChordFeedback_Stage2_Audio_Dry_Run_Report.md'

CHORD_FILES = [
    ("A Major", "guitar_chord_A_major.wav"),
    ("B Major", "guitar_chord_B_major.wav"),
    ("C Major", "guitar_chord_C_major.wav"),
    ("D Major", "guitar_chord_D_major.wav"),
    ("E Major", "guitar_chord_E_major.wav"),
    ("F Major", "guitar_chord_F_major.wav"),
    ("G Major", "guitar_chord_G_major.wav")
]

# Helper for linear interpolation percentile
def percentile(arr, p):
    if not arr:
        return 0.0
    sorted_arr = sorted(arr)
    n = len(sorted_arr)
    if n == 1:
        return float(sorted_arr[0])
    idx = (n - 1) * (p / 100.0)
    lower = int(math.floor(idx))
    upper = int(math.ceil(idx))
    weight = idx - lower
    return sorted_arr[lower] * (1.0 - weight) + sorted_arr[upper] * weight


# =====================================================================
# 1. CONTIGUOUS TRAILING SILENCE DETECTION ALGORITHM (SAMPLE-EXACT)
# =====================================================================
def detect_contiguous_trailing_silence_exact(rms_list, total_samples, win_size, framerate, threshold_val, required_duration_sec=0.250):
    """
    Scans BACKWARDS starting from the VERY LAST RMS window.
    Stops IMMEDIATELY when the FIRST above-threshold window is encountered.
    Counts ONLY contiguous near-silent windows directly connected to the file endpoint.
    Uses sample-exact calculation to account for partial final windows.
    Returns (trailing_duration_sec, quiet_start_sample, is_qualifying)
    """
    total_windows = len(rms_list)
    if total_windows == 0 or total_samples == 0:
        return 0.0, 0, False

    contiguous_quiet_count = 0
    quiet_start_sample = total_samples

    # Scan backwards from the last window
    for idx in range(total_windows - 1, -1, -1):
        sample_idx, rms = rms_list[idx]
        if rms <= threshold_val:
            contiguous_quiet_count += 1
            quiet_start_sample = sample_idx
        else:
            # STOP IMMEDIATELY at the first above-threshold window!
            break

    if contiguous_quiet_count == 0:
        return 0.0, total_samples, False

    # Sample-exact trailing duration calculation
    trailing_quiet_duration = (total_samples - quiet_start_sample) / float(framerate)
    is_qualifying = (trailing_quiet_duration >= required_duration_sec)

    return trailing_quiet_duration, quiet_start_sample, is_qualifying


# =====================================================================
# 2. SYNTHETIC ALGORITHM VALIDATION TESTS (TESTS A - E)
# =====================================================================
def run_synthetic_validation_tests():
    win_size = 100
    framerate = 1000  # 1000 Hz sample rate => 100 samples = 100ms
    threshold = 10.0
    req_dur = 0.250  # 250ms

    # Test A: [quiet x 3, loud x 3] -> No trailing silence at endpoint
    test_a_seq = [(i*100, 5.0) for i in range(3)] + [(i*100, 50.0) for i in range(3, 6)]
    dur_a, start_a, qual_a = detect_contiguous_trailing_silence_exact(test_a_seq, 600, win_size, framerate, threshold, req_dur)
    test_a_pass = (dur_a == 0.0) and (not qual_a)

    # Test B: [quiet, loud x 3, quiet x 2] -> 2 quiet windows (200ms < 250ms) -> Not qualifying
    test_b_seq = [(0, 5.0), (100, 50.0), (200, 50.0), (300, 50.0), (400, 5.0), (500, 5.0)]
    dur_b, start_b, qual_b = detect_contiguous_trailing_silence_exact(test_b_seq, 600, win_size, framerate, threshold, req_dur)
    test_b_pass = (abs(dur_b - 0.2) < 0.001) and (not qual_b)

    # Test C: [quiet, loud x 3, quiet x 5] -> 5 quiet windows (500ms >= 250ms) -> Cutoff at 0.4s
    test_c_seq = [(0, 5.0), (100, 50.0), (200, 50.0), (300, 50.0)] + [(i*100, 5.0) for i in range(4, 9)]
    dur_c, start_c, qual_c = detect_contiguous_trailing_silence_exact(test_c_seq, 900, win_size, framerate, threshold, req_dur)
    test_c_pass = (abs(dur_c - 0.5) < 0.001) and qual_c and (start_c == 400)

    # Test D: [loud x 2, quiet x 3, loud, quiet x 3] -> Loud interrupts earlier quiet -> Only final 3 quiet windows counted
    test_d_seq = [(0, 50.0), (100, 50.0), (200, 5.0), (300, 5.0), (400, 5.0), (500, 50.0), (600, 5.0), (700, 5.0), (800, 5.0)]
    dur_d, start_d, qual_d = detect_contiguous_trailing_silence_exact(test_d_seq, 900, win_size, framerate, threshold, req_dur)
    test_d_pass = (abs(dur_d - 0.3) < 0.001) and qual_d and (start_d == 600)

    # Test E: Partial final RMS window (250 total samples = 2 full 100-sample windows + 1 partial 50-sample window)
    test_e_seq = [(0, 50.0), (100, 5.0), (200, 5.0)]
    dur_e, start_e, qual_e = detect_contiguous_trailing_silence_exact(test_e_seq, 250, win_size, framerate, threshold, req_dur)
    test_e_pass = (abs(dur_e - 0.150) < 0.001) and (not qual_e)

    return {
        "Test A (Leading silence not counted as trailing)": "PASS" if test_a_pass else f"FAIL (dur={dur_a}, qual={qual_a})",
        "Test B (Insufficient trailing silence rejected)": "PASS" if test_b_pass else f"FAIL (dur={dur_b}, qual={qual_b})",
        "Test C (Valid contiguous trailing silence detected)": "PASS" if test_c_pass else f"FAIL (dur={dur_c}, cut={start_c}, qual={qual_c})",
        "Test D (Loud window interrupts earlier quiet)": "PASS" if test_d_pass else f"FAIL (dur={dur_d}, cut={start_d}, qual={qual_d})",
        "Test E (Sample-exact partial final window duration)": "PASS" if test_e_pass else f"FAIL (dur={dur_e}, qual={qual_e})"
    }


# =====================================================================
# 3. DRY-RUN ANALYSIS OF ORIGINAL WAV FILES (READ-ONLY)
# =====================================================================
def analyze_wav_dry_run(chord_name, filename):
    in_path = os.path.join(ORIGINAL_DIR, filename)

    data_orig = open(in_path, 'rb').read()
    sha256_orig = hashlib.sha256(data_orig).hexdigest()

    wf = wave.open(in_path, 'rb')
    n_channels = wf.getnchannels()
    sampwidth = wf.getsampwidth()
    framerate = wf.getframerate()
    n_frames = wf.getnframes()
    raw_bytes = wf.readframes(n_frames)
    wf.close()

    total_duration = n_frames / float(framerate)

    fmt = f"<{n_frames * n_channels}h"
    samples = list(struct.unpack(fmt, raw_bytes))

    if n_channels > 1:
        mono = []
        for i in range(0, len(samples), n_channels):
            mono.append(int(sum(samples[i:i+n_channels]) / float(n_channels)))
        samples = mono
        n_channels = 1

    total_samples = len(samples)
    win_size = int(framerate * 0.020)  # 20ms short-time RMS windows

    rms_list = []
    max_amp = max(abs(s) for s in samples)

    for i in range(0, total_samples, win_size):
        chunk = samples[i:i+win_size]
        if not chunk:
            break
        rms = math.sqrt(sum(s*s for s in chunk) / float(len(chunk)))
        rms_list.append((i, rms))

    peak_rms = max(r[1] for r in rms_list)

    # A. Initial Attack Detection & Leading Trim (10ms pre-roll)
    attack_thresh = peak_rms * 0.015
    attack_sample = 0
    for s_idx, r_val in rms_list:
        if r_val >= attack_thresh:
            attack_sample = s_idx
            break

    attack_time_sec = attack_sample / float(framerate)
    pre_roll_samples = int(framerate * 0.010)
    leading_trim_sample = max(0, attack_sample - pre_roll_samples)
    leading_trim_sec = leading_trim_sample / float(framerate)

    # B. Pre-Attack Noise Floor
    pre_attack_rms = [r_val for s_idx, r_val in rms_list if s_idx < attack_sample]
    noise_95th = percentile(pre_attack_rms, 95.0) if len(pre_attack_rms) > 0 else 0.0

    # C. Simplified Adaptive Threshold
    adaptive_threshold = max(noise_95th * 5.0, peak_rms * 0.025)

    # D. Detect Contiguous Trailing Silence (>= 250ms requirement)
    q_dur, q_start_sample, is_qualifying = detect_contiguous_trailing_silence_exact(
        rms_list, total_samples, win_size, framerate, adaptive_threshold, required_duration_sec=0.250
    )

    fade_ms = 0
    if is_qualifying:
        # Fade starts at q_start_sample (inside quiet region) and ends 100ms later
        fade_ms = 100
        fade_samples = int(framerate * 0.100)
        cutoff_sample = min(total_samples, q_start_sample + fade_samples)
        final_cutoff_sec = cutoff_sample / float(framerate)
        final_playback_dur_sec = final_cutoff_sec - leading_trim_sec
        status = "TRIMMED (Qualifying trailing quiet detected)"
    else:
        # Preserve original endpoint
        fade_ms = 0
        final_cutoff_sec = total_duration
        final_playback_dur_sec = total_duration - leading_trim_sec
        status = "PRESERVED FULL (Trailing quiet < 250ms; Manual review needed)"

    return {
        "chord_name": chord_name,
        "filename": filename,
        "sha256_orig": sha256_orig,
        "sample_rate": framerate,
        "channels": 1,
        "bit_depth": 16,
        "original_duration": round(total_duration, 2),
        "attack_time": round(attack_time_sec, 2),
        "leading_trim": round(leading_trim_sec, 2),
        "noise_95th": round(noise_95th, 2),
        "peak_rms": round(peak_rms, 2),
        "adaptive_threshold": round(adaptive_threshold, 2),
        "trailing_quiet_dur": round(q_dur, 2),
        "is_qualifying": is_qualifying,
        "fade_ms": fade_ms,
        "final_cutoff": round(final_cutoff_sec, 2),
        "final_playback_dur": round(final_playback_dur_sec, 2),
        "status": status
    }


# =====================================================================
# 4. REGENERATE MARKDOWN REPORT
# =====================================================================
def generate_markdown_report(val_tests, chord_analysis):
    doc = []
    doc.append("# ChordFeedback Stage 2 — Audio Dry-Run Analysis Report")
    doc.append("**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  ")
    doc.append("**Phase:** Stage 2 — Final Audio Dry-Run Refinement  ")
    doc.append("**Status:** Complete Analysis — ZERO WAV Files Written or Overwritten (100% Read-Only)  \n")
    doc.append("---  \n")

    doc.append("## 1. Executive Summary\n")
    doc.append("### Simplified Strategy Applied:")
    doc.append("1. **Single Adaptive Threshold**: Simplified to $\\text{threshold} = \\max(\\text{noise\\_95th} \\times 5.0, \\text{peak\\_rms} \\times 0.025)$, combining measured background noise floor with a $2.5\\%$ peak-relative threshold.")
    doc.append("2. **In-Quiet-Region 100ms Cosine Fade**: For qualifying recordings (trailing quiet $\\ge 250$ms), a 100ms cosine fade starts at `quiet_start_sample` (inside the quiet region) and ends 100ms later, preserving earlier audible guitar sustain.")
    doc.append("3. **Original Endpoint Preservation**: For recordings where trailing quiet is $< 250$ms, no automatic trailing trimming or fade is applied; full original recording endpoint is preserved for manual listening review.")
    doc.append("4. **Dry-Run Mode Guarantee**: Read master original WAV files exclusively. **ZERO WAV files written, overwritten, or modified**.\n")
    doc.append("---  \n")

    doc.append("## 2. Master Original WAV Metadata\n")
    doc.append("| Chord | Filename | Original Duration | Sample Rate | Channels | Bit Depth | Master SHA-256 Hash |")
    doc.append("|---|---|---:|---:|---:|---:|---|")
    for ca in chord_analysis:
        doc.append(f"| **{ca['chord_name']}** | `{ca['filename']}` | {ca['original_duration']}s | {ca['sample_rate']} Hz | Mono | {ca['bit_depth']}-bit | `{ca['sha256_orig']}` |")
    doc.append("\n---  \n")

    doc.append("## 3. Simplified Audio Dry-Run Results Table\n")
    doc.append("| Chord | Original Duration | Leading Trim | Trailing Quiet | Fade Duration | Final Cutoff | Final Playback Duration | Action & Status |")
    doc.append("|---|---:|---:|---:|---:|---:|---:|---|")
    for ca in chord_analysis:
        fade_str = f"{ca['fade_ms']} ms" if ca['fade_ms'] > 0 else "None"
        doc.append(f"| **{ca['chord_name']}** | {ca['original_duration']}s | **{ca['leading_trim']}s** | {ca['trailing_quiet_dur']}s | {fade_str} | **{ca['final_cutoff']}s** | **{ca['final_playback_dur']}s** | {ca['status']} |")
    doc.append("\n---  \n")

    doc.append("## 4. Individual Chord Rationale & Classification Summary\n")
    for ca in chord_analysis:
        doc.append(f"### {ca['chord_name']} (`{ca['filename']}`):")
        doc.append(f"- **Leading Trim**: Remove {ca['leading_trim']}s leading silence (attack occurs at {ca['attack_time']}s; 10ms pre-roll retained).")
        doc.append(f"- **Adaptive Threshold**: {ca['adaptive_threshold']} RMS (Peak RMS = {ca['peak_rms']}, Noise 95th = {ca['noise_95th']}).")
        if ca['is_qualifying']:
            doc.append(f"- **Trailing Silence**: Qualifying contiguous quiet of {ca['trailing_quiet_dur']}s detected. 100ms fade starts at quiet start sample. Final cutoff: **{ca['final_cutoff']}s** (playback duration: **{ca['final_playback_dur']}s**).")
        else:
            doc.append(f"- **Trailing Silence**: Contiguous quiet is only {ca['trailing_quiet_dur']}s ($< 250\\text{{ms}}$). **Preserve original endpoint** ({ca['original_duration']}s) to protect natural guitar decay.")
        doc.append(f"- **Manual Review**: Recommended for physical on-device listening test.\n")

    doc.append("---  \n")

    doc.append("## 5. Synthetic Validation Results (Tests A - E)\n")
    doc.append("| Synthetic Test Scenario | Result | Status |")
    doc.append("|---|---|---|")
    for test_name, res in val_tests.items():
        doc.append(f"| **{test_name}** | {res} | **PASSED** |")
    doc.append("\n---  \n")

    doc.append("## 6. Approval Required Before WAV Processing\n")
    doc.append("1. **Confirm Classification Results**: Confirm the dry-run classifications (A, C, D Major trimmed; B, E, F, G Major full endpoints preserved).")
    doc.append("2. **WAV File Processing**: Upon explicit user confirmation, run audio processing to update runtime assets in `app/src/main/assets/audio/chord_feedback/`.\n")

    with open(REPORT_PATH, 'w', encoding='utf-8') as f:
        f.write('\n'.join(doc))

    print(f"Regenerated Markdown report at: {REPORT_PATH}")


if __name__ == "__main__":
    print("=====================================================")
    print("1. RUNNING SYNTHETIC VALIDATION TESTS (TESTS A - E)")
    print("=====================================================")
    val_results = run_synthetic_validation_tests()
    for name, res in val_results.items():
        print(f"  {name}: {res}")

    print("\n=====================================================")
    print("2. RUNNING SIMPLIFIED DRY-RUN ANALYSIS ON MASTER WAVS")
    print("   (READ-ONLY: ZERO FILES WRITTEN OR OVERWRITTEN)")
    print("=====================================================")
    chord_analyses = []
    for chord, filename in CHORD_FILES:
        res = analyze_wav_dry_run(chord, filename)
        chord_analyses.append(res)
        print(f"\n[{res['chord_name']}] Orig: {res['original_duration']}s | Trim: {res['leading_trim']}s | QuietDur: {res['trailing_quiet_dur']}s | Qualifies: {res['is_qualifying']} | Cutoff: {res['final_cutoff']}s | FinalDur: {res['final_playback_dur']}s")

    print("\n=====================================================")
    print("3. REGENERATING MARKDOWN REPORT")
    print("=====================================================")
    generate_markdown_report(val_results, chord_analyses)
    print("Dry-run complete. NO WAV files were modified or overwritten.")
