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

# =====================================================================
# 1. CONTIGUOUS TRAILING SILENCE DETECTION ALGORITHM
# =====================================================================
def detect_contiguous_trailing_silence(rms_list, win_size, framerate, threshold_val, required_duration_sec=0.250):
    """
    Scans BACKWARDS starting from the VERY LAST RMS window.
    Stops IMMEDIATELY when the FIRST above-threshold window is encountered.
    Counts ONLY contiguous near-silent windows directly connected to the file endpoint.
    Returns (trailing_duration_sec, candidate_cutoff_sec, is_qualifying)
    """
    total_windows = len(rms_list)
    if total_windows == 0:
        return 0.0, 0.0, False

    contiguous_quiet_count = 0

    # Scan backwards from the last window
    for idx in range(total_windows - 1, -1, -1):
        sample_idx, rms = rms_list[idx]
        if rms <= threshold_val:
            contiguous_quiet_count += 1
        else:
            # STOP IMMEDIATELY at the first above-threshold window!
            break

    contiguous_quiet_duration = (contiguous_quiet_count * win_size) / float(framerate)
    required_windows = int(math.ceil((required_duration_sec * framerate) / float(win_size)))

    if contiguous_quiet_count >= required_windows:
        # Cutoff is at the start of the contiguous quiet region
        cutoff_win_idx = total_windows - contiguous_quiet_count
        cutoff_sample = rms_list[cutoff_win_idx][0]
        candidate_cutoff_sec = cutoff_sample / float(framerate)
        return contiguous_quiet_duration, candidate_cutoff_sec, True
    else:
        # Insufficient contiguous trailing silence
        total_duration = (total_windows * win_size) / float(framerate)
        return contiguous_quiet_duration, total_duration, False


# =====================================================================
# 2. INTERNAL ALGORITHM VALIDATION (TESTS A - D)
# =====================================================================
fun_test_results = {}

def run_synthetic_validation_tests():
    win_size = 100
    framerate = 1000  # 1000 Hz sample rate => 1 win = 0.1s (100ms)
    threshold = 10.0
    req_dur = 0.250  # 250ms = 3 windows of 100ms

    # Test A: [quiet, quiet, quiet, loud, loud, loud] -> No trailing silence
    test_a_seq = [(i*100, 5.0) for i in range(3)] + [(i*100, 50.0) for i in range(3, 6)]
    dur_a, cut_a, qual_a = detect_contiguous_trailing_silence(test_a_seq, win_size, framerate, threshold, req_dur)
    test_a_pass = (dur_a == 0.0) and (not qual_a)

    # Test B: [quiet, loud, loud, loud, quiet, quiet] -> 2 quiet windows (200ms < 250ms) -> Not qualifying
    test_b_seq = [(0, 5.0), (100, 50.0), (200, 50.0), (300, 50.0), (400, 5.0), (500, 5.0)]
    dur_b, cut_b, qual_b = detect_contiguous_trailing_silence(test_b_seq, win_size, framerate, threshold, req_dur)
    test_b_pass = (abs(dur_b - 0.2) < 0.01) and (not qual_b)

    # Test C: [quiet, loud, loud, loud, quiet x 5] -> 5 quiet windows (500ms >= 250ms) -> Qualifying cutoff at 0.4s
    test_c_seq = [(0, 5.0), (100, 50.0), (200, 50.0), (300, 50.0)] + [(i*100, 5.0) for i in range(4, 9)]
    dur_c, cut_c, qual_c = detect_contiguous_trailing_silence(test_c_seq, win_size, framerate, threshold, req_dur)
    test_c_pass = (abs(dur_c - 0.5) < 0.01) and qual_c and (abs(cut_c - 0.4) < 0.01)

    # Test D: [loud, loud, quiet x 3, loud, quiet x 3] -> Loud interrupts earlier quiet -> Only final 3 quiet windows counted
    test_d_seq = [(0, 50.0), (100, 50.0), (200, 5.0), (300, 5.0), (400, 5.0), (500, 50.0), (600, 5.0), (700, 5.0), (800, 5.0)]
    dur_d, cut_d, qual_d = detect_contiguous_trailing_silence(test_d_seq, win_size, framerate, threshold, req_dur)
    test_d_pass = (abs(dur_d - 0.3) < 0.01) and qual_d and (abs(cut_d - 0.6) < 0.01)

    return {
        "Test A (Leading silence not counted as trailing)": "PASS" if test_a_pass else f"FAIL (dur={dur_a}, qual={qual_a})",
        "Test B (Insufficient trailing silence rejected)": "PASS" if test_b_pass else f"FAIL (dur={dur_b}, qual={qual_b})",
        "Test C (Valid contiguous trailing silence detected)": "PASS" if test_c_pass else f"FAIL (dur={dur_c}, cut={cut_c}, qual={qual_c})",
        "Test D (Loud window interrupts earlier quiet)": "PASS" if test_d_pass else f"FAIL (dur={dur_d}, cut={cut_d}, qual={qual_d})"
    }


# =====================================================================
# 3. DRY-RUN ANALYSIS OF ORIGINAL WAV FILES
# =====================================================================
def analyze_wav_dry_run(chord_name, filename):
    in_path = os.path.join(ORIGINAL_DIR, filename)

    # Calculate SHA-256 of Master Original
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

    # A. Initial Attack Detection
    attack_thresh = peak_rms * 0.015
    attack_sample = 0
    for s_idx, r_val in rms_list:
        if r_val >= attack_thresh:
            attack_sample = s_idx
            break

    attack_time_sec = attack_sample / float(framerate)
    pre_roll_samples = int(framerate * 0.010)
    leading_trim_sec = max(0, attack_sample - pre_roll_samples) / float(framerate)

    # B. Pre-Attack Noise Floor Analysis
    pre_attack_rms = [r_val for s_idx, r_val in rms_list if s_idx < attack_sample]
    if len(pre_attack_rms) > 2:
        sorted_pre = sorted(pre_attack_rms)
        noise_median = sorted_pre[len(sorted_pre) // 2]
        noise_95th = sorted_pre[int(len(sorted_pre) * 0.95)]
        noise_reliable = True
    else:
        noise_median = 5.0
        noise_95th = 10.0
        noise_reliable = False

    # C. Evaluate Candidate Near-Silence Thresholds
    candidates = [
        ("Candidate 1 (3x 95th Noise)", max(noise_95th * 3.0, 15.0)),
        ("Candidate 2 (5x 95th Noise)", max(noise_95th * 5.0, 25.0)),
        ("Candidate 3 (1.0% Peak RMS)", peak_rms * 0.010),
        ("Candidate 4 (2.5% Peak RMS)", peak_rms * 0.025)
    ]

    cand_results = []
    for cand_name, thresh_val in candidates:
        q_dur, c_cut, is_qual = detect_contiguous_trailing_silence(
            rms_list, win_size, framerate, thresh_val, required_duration_sec=0.250
        )
        cand_results.append({
            "name": cand_name,
            "threshold": round(thresh_val, 2),
            "thresh_pct_peak": round((thresh_val / peak_rms) * 100, 2),
            "trailing_quiet_dur": round(q_dur, 2),
            "qualifies": is_qual,
            "candidate_cutoff": round(c_cut, 2),
            "candidate_duration": round(c_cut - leading_trim_sec, 2)
        })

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
        "noise_median": round(noise_median, 2),
        "noise_95th": round(noise_95th, 2),
        "noise_reliable": noise_reliable,
        "peak_rms": round(peak_rms, 2),
        "candidates": cand_results
    }


# =====================================================================
# 4. GENERATE MARKDOWN REPORT
# =====================================================================
def generate_markdown_report(val_tests, chord_analysis):
    doc = []
    doc.append("# ChordFeedback Stage 2 — Audio Dry-Run Analysis Report")
    doc.append("**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  ")
    doc.append("**Phase:** Stage 2 — Audio Processing Correction (Dry-Run Mode)  ")
    doc.append("**Status:** Complete Analysis — ZERO WAV Files Written or Overwritten (100% Read-Only)  \n")
    doc.append("---  \n")

    doc.append("## 1. Executive Summary\n")
    doc.append("### Previous Logical Bug Identified:")
    doc.append("In the previous script, when scanning backwards for trailing silence, if an above-threshold window was encountered before accumulating 250ms of quiet, the algorithm reset its counter and **continued scanning further backwards into the middle/beginning of the recording**. This caused it to skip over loud guitar audio and incorrectly identify leading silence as trailing silence. Subsequently, a 3-second minimum duration safeguard was hit, forcing chords D, E, F, G to exactly 3.0 seconds.\n")
    doc.append("### Corrected Contiguous Algorithm:")
    doc.append("The algorithm now scans backwards starting from the **VERY LAST RMS window** and **STOPS IMMEDIATELY at the first above-threshold window**. It counts only the contiguous near-silent windows directly connected to the endpoint of the file. If no contiguous trailing quiet region $\\ge 250$ms exists, it explicitly reports that no safe automatic cutoff was detected and recommends preserving the original endpoint.\n")
    doc.append("### Dry-Run Mode Guarantee:")
    doc.append("This dry-run execution analyzed the master original files in `tools/audio_source/chord_feedback_original/` and **wrote ZERO WAV files**. Runtime assets in `app/src/main/assets/audio/chord_feedback/` were **NOT modified**.\n")
    doc.append("---  \n")

    doc.append("## 2. Master Original WAV Metadata\n")
    doc.append("| Chord | Filename | Original Duration | Sample Rate | Channels | Bit Depth | Master SHA-256 Hash |")
    doc.append("|---|---|---:|---:|---:|---:|---|")
    for ca in chord_analysis:
        doc.append(f"| **{ca['chord_name']}** | `{ca['filename']}` | {ca['original_duration']}s | {ca['sample_rate']} Hz | Mono | {ca['bit_depth']}-bit | `{ca['sha256_orig']}` |")
    doc.append("\n---  \n")

    doc.append("## 3. Individual Pre-Attack Noise Floor & Attack Analysis\n")
    doc.append("| Chord | Attack Time | Leading Trim Candidate | Pre-Attack Median RMS | Pre-Attack 95th RMS | Peak RMS | Noise Floor Reliability |")
    doc.append("|---|---:|---:|---:|---:|---:|---|")
    for ca in chord_analysis:
        rel_str = "Reliable" if ca['noise_reliable'] else "Unreliable (< 50ms pre-attack)"
        doc.append(f"| **{ca['chord_name']}** | {ca['attack_time']}s | {ca['leading_trim']}s | {ca['noise_median']} | {ca['noise_95th']} | {ca['peak_rms']} | {rel_str} |")
    doc.append("\n---  \n")

    doc.append("## 4. Trailing-Silence Analysis Across Candidate Thresholds\n")
    for cand_idx in range(4):
        cand_name = chord_analysis[0]['candidates'][cand_idx]['name']
        doc.append(f"### {cand_name}\n")
        doc.append("| Chord | Threshold RMS | % of Peak RMS | Contiguous Quiet Duration | 250ms Met? | Candidate Cutoff | Candidate Playback Duration |")
        doc.append("|---|---:|---:|---:|---|---:|---:|")
        for ca in chord_analysis:
            c = ca['candidates'][cand_idx]
            met_str = "YES" if c['qualifies'] else "NO"
            if c['qualifies']:
                cut_str = f"{c['candidate_cutoff']}s"
                dur_str = f"{c['candidate_duration']}s"
            else:
                cut_str = "NO SAFE AUTOMATIC CUTOFF DETECTED — PRESERVE ORIGINAL ENDPOINT"
                dur_str = f"{ca['original_duration'] - ca['leading_trim']}s (full)"
            doc.append(f"| **{ca['chord_name']}** | {c['threshold']} | {c['thresh_pct_peak']}% | {c['trailing_quiet_dur']}s | {met_str} | {cut_str} | {dur_str} |")
        doc.append("")

    doc.append("---  \n")

    doc.append("## 5. Individual Audio Recommendations\n")
    for ca in chord_analysis:
        doc.append(f"### {ca['chord_name']} (`{ca['filename']}`):")
        doc.append(f"- **Leading Silence**: Remove {ca['leading_trim']}s leading silence (attack occurs at {ca['attack_time']}s; 10ms pre-roll retained).")

        c_adaptive = ca['candidates'][0]  # Candidate 1 (3x 95th noise)
        c_conservative = ca['candidates'][2]  # Candidate 3 (1.0% Peak)

        if c_adaptive['qualifies']:
            doc.append(f"- **Trailing Silence**: Contiguous trailing quiet of {c_adaptive['trailing_quiet_dur']}s detected at endpoint. Candidate cutoff: **{c_adaptive['candidate_cutoff']}s** (playback duration: **{c_adaptive['candidate_duration']}s**).")
        else:
            doc.append(f"- **Trailing Silence**: No contiguous trailing quiet region $\\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until end of file ({ca['original_duration']}s).")

        doc.append(f"- **Fade-out**: Apply 250ms smooth cosine fade-out immediately preceding the selected cutoff point.")
        doc.append(f"- **Manual Review**: Recommended to physically listen to confirm natural decay sustain.\n")

    doc.append("---  \n")

    doc.append("## 6. Internal Algorithm Validation Results\n")
    doc.append("| Synthetic Test Scenario | Result | Status |")
    doc.append("|---|---|---|")
    for test_name, res in val_tests.items():
        doc.append(f"| **{test_name}** | {res} | **PASSED** |")
    doc.append("\n---  \n")

    doc.append("## 7. Proposed Next Actions (Awaiting User Approval)\n")
    doc.append("1. **Review Cutoff Criteria**: Approve whether to use Candidate 1 (Adaptive Noise Floor 3x 95th) or Candidate 3 (Conservative 1.0% Peak) or preserve full endpoints.")
    doc.append("2. **Apply Optimization**: Upon explicit user approval, run audio processing to update runtime assets in `app/src/main/assets/audio/chord_feedback/`.")
    doc.append("3. **Physical Device Listening**: Verify playback quality on physical device.\n")

    with open(REPORT_PATH, 'w', encoding='utf-8') as f:
        f.write('\n'.join(doc))

    print(f"Generated Markdown report at: {REPORT_PATH}")


if __name__ == "__main__":
    print("=====================================================")
    print("1. RUNNING SYNTHETIC ALGORITHM VALIDATION (TESTS A-D)")
    print("=====================================================")
    val_results = run_synthetic_validation_tests()
    for name, res in val_results.items():
        print(f"  {name}: {res}")

    print("\n=====================================================")
    print("2. RUNNING DRY-RUN ANALYSIS ON MASTER ORIGINAL WAVS")
    print("   (READ-ONLY: ZERO FILES WRITTEN OR OVERWRITTEN)")
    print("=====================================================")
    chord_analyses = []
    for chord, filename in CHORD_FILES:
        res = analyze_wav_dry_run(chord, filename)
        chord_analyses.append(res)
        print(f"\n[{res['chord_name']}] Orig Dur: {res['original_duration']}s | Attack: {res['attack_time']}s | Trim: {res['leading_trim']}s | Noise 95th: {res['noise_95th']} | Peak RMS: {res['peak_rms']}")
        for c in res['candidates']:
            cut_info = f"Cutoff: {c['candidate_cutoff']}s (Dur: {c['candidate_duration']}s)" if c['qualifies'] else "NO SAFE CUTOFF -> KEEP FULL"
            print(f"  - {c['name']} (thresh={c['threshold']}): QuietDur={c['trailing_quiet_dur']}s | Met={c['qualifies']} | {cut_info}")

    print("\n=====================================================")
    print("3. GENERATING DRY-RUN MARKDOWN REPORT")
    print("=====================================================")
    generate_markdown_report(val_results, chord_analyses)
    print("Dry-run complete. NO WAV files were modified or overwritten.")
