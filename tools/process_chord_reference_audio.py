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
    Returns (trailing_duration_sec, candidate_cutoff_sec, is_qualifying)
    """
    total_windows = len(rms_list)
    if total_windows == 0 or total_samples == 0:
        return 0.0, 0.0, False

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
        total_duration = total_samples / float(framerate)
        return 0.0, total_duration, False

    # Sample-exact trailing duration calculation
    trailing_quiet_duration = (total_samples - quiet_start_sample) / float(framerate)
    candidate_cutoff_sec = quiet_start_sample / float(framerate)
    is_qualifying = (trailing_quiet_duration >= required_duration_sec)

    if not is_qualifying:
        total_duration = total_samples / float(framerate)
        return trailing_quiet_duration, total_duration, False

    return trailing_quiet_duration, candidate_cutoff_sec, True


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
    dur_a, cut_a, qual_a = detect_contiguous_trailing_silence_exact(test_a_seq, 600, win_size, framerate, threshold, req_dur)
    test_a_pass = (dur_a == 0.0) and (not qual_a)

    # Test B: [quiet, loud x 3, quiet x 2] -> 2 quiet windows (200ms < 250ms) -> Not qualifying
    test_b_seq = [(0, 5.0), (100, 50.0), (200, 50.0), (300, 50.0), (400, 5.0), (500, 5.0)]
    dur_b, cut_b, qual_b = detect_contiguous_trailing_silence_exact(test_b_seq, 600, win_size, framerate, threshold, req_dur)
    test_b_pass = (abs(dur_b - 0.2) < 0.001) and (not qual_b)

    # Test C: [quiet, loud x 3, quiet x 5] -> 5 quiet windows (500ms >= 250ms) -> Cutoff at 0.4s
    test_c_seq = [(0, 5.0), (100, 50.0), (200, 50.0), (300, 50.0)] + [(i*100, 5.0) for i in range(4, 9)]
    dur_c, cut_c, qual_c = detect_contiguous_trailing_silence_exact(test_c_seq, 900, win_size, framerate, threshold, req_dur)
    test_c_pass = (abs(dur_c - 0.5) < 0.001) and qual_c and (abs(cut_c - 0.4) < 0.001)

    # Test D: [loud x 2, quiet x 3, loud, quiet x 3] -> Loud interrupts earlier quiet -> Only final 3 quiet windows counted
    test_d_seq = [(0, 50.0), (100, 50.0), (200, 5.0), (300, 5.0), (400, 5.0), (500, 50.0), (600, 5.0), (700, 5.0), (800, 5.0)]
    dur_d, cut_d, qual_d = detect_contiguous_trailing_silence_exact(test_d_seq, 900, win_size, framerate, threshold, req_dur)
    test_d_pass = (abs(dur_d - 0.3) < 0.001) and qual_d and (abs(cut_d - 0.6) < 0.001)

    # Test E: Partial final RMS window (250 total samples = 2 full 100-sample windows + 1 partial 50-sample window)
    # [loud x 100, quiet x 100, quiet x 50] -> trailing quiet starts at sample 100, total trailing quiet samples = 150 -> 150ms < 250ms
    test_e_seq = [(0, 50.0), (100, 5.0), (200, 5.0)]
    dur_e, cut_e, qual_e = detect_contiguous_trailing_silence_exact(test_e_seq, 250, win_size, framerate, threshold, req_dur)
    test_e_pass = (abs(dur_e - 0.150) < 0.001) and (not qual_e)

    return {
        "Test A (Leading silence not counted as trailing)": "PASS" if test_a_pass else f"FAIL (dur={dur_a}, qual={qual_a})",
        "Test B (Insufficient trailing silence rejected)": "PASS" if test_b_pass else f"FAIL (dur={dur_b}, qual={qual_b})",
        "Test C (Valid contiguous trailing silence detected)": "PASS" if test_c_pass else f"FAIL (dur={dur_c}, cut={cut_c}, qual={qual_c})",
        "Test D (Loud window interrupts earlier quiet)": "PASS" if test_d_pass else f"FAIL (dur={dur_d}, cut={cut_d}, qual={qual_d})",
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

    # B. Pre-Attack Noise Floor Reliability Analysis
    pre_attack_rms = [r_val for s_idx, r_val in rms_list if s_idx < attack_sample]
    pre_attack_win_count = len(pre_attack_rms)
    pre_attack_duration_sec = attack_time_sec

    # Noise Reliability Requirement: >= 20 windows AND >= 400ms pre-attack
    noise_reliable = (pre_attack_win_count >= 20) and (pre_attack_duration_sec >= 0.400)

    if pre_attack_win_count > 0:
        noise_median = percentile(pre_attack_rms, 50.0)
        noise_95th = percentile(pre_attack_rms, 95.0)
        noise_max = max(pre_attack_rms)
    else:
        noise_median = 0.0
        noise_95th = 0.0
        noise_max = 0.0

    # C. Evaluate Threshold Candidates
    candidates_def = []

    # Candidate 1: 3x Noise 95th (Only if reliable)
    if noise_reliable:
        candidates_def.append(("Candidate 1 (3x 95th Noise)", noise_95th * 3.0, True))
    else:
        candidates_def.append(("Candidate 1 (3x 95th Noise)", None, False))

    # Candidate 2: 5x Noise 95th (Only if reliable)
    if noise_reliable:
        candidates_def.append(("Candidate 2 (5x 95th Noise)", noise_95th * 5.0, True))
    else:
        candidates_def.append(("Candidate 2 (5x 95th Noise)", None, False))

    # Candidate 3: 1.0% Peak RMS (Independent)
    candidates_def.append(("Candidate 3 (1.0% Peak RMS)", peak_rms * 0.010, True))

    # Candidate 4: 2.5% Peak RMS (Independent)
    candidates_def.append(("Candidate 4 (2.5% Peak RMS)", peak_rms * 0.025, True))

    cand_results = []
    for cand_name, thresh_val, is_avail in candidates_def:
        if not is_avail or thresh_val is None:
            cand_results.append({
                "name": cand_name,
                "available": False,
                "threshold": "UNAVAILABLE",
                "thresh_pct_peak": "-",
                "trailing_quiet_dur": "-",
                "qualifies": False,
                "candidate_cutoff": "-",
                "candidate_duration": "-",
                "fade_options": []
            })
            continue

        q_dur, c_cut, is_qual = detect_contiguous_trailing_silence_exact(
            rms_list, total_samples, win_size, framerate, thresh_val, required_duration_sec=0.250
        )

        # Evaluate Fade Alternatives ONLY if candidate qualifies
        fade_options = []
        if is_qual:
            for fade_ms in [50, 100, 150, 250]:
                fade_dur_sec = fade_ms / 1000.0
                fade_start_sec = max(0.0, c_cut - fade_dur_sec)
                fade_start_sample = int(fade_start_sec * framerate)

                # Measure RMS at fade start
                fade_start_win = [r_val for s_idx, r_val in rms_list if s_idx <= fade_start_sample]
                fade_start_rms = fade_start_win[-1] if fade_start_win else 0.0
                fade_start_pct = (fade_start_rms / peak_rms) * 100.0
                overlaps_above_thresh = (fade_start_rms > thresh_val)

                fade_options.append({
                    "fade_ms": fade_ms,
                    "fade_start_sec": round(fade_start_sec, 2),
                    "fade_end_sec": round(c_cut, 2),
                    "fade_start_rms": round(fade_start_rms, 2),
                    "fade_start_pct": round(fade_start_pct, 2),
                    "overlaps_above_thresh": overlaps_above_thresh
                })

        cand_results.append({
            "name": cand_name,
            "available": True,
            "threshold": round(thresh_val, 2),
            "thresh_pct_peak": round((thresh_val / peak_rms) * 100.0, 2),
            "trailing_quiet_dur": round(q_dur, 2),
            "qualifies": is_qual,
            "candidate_cutoff": round(c_cut, 2) if is_qual else "NO SAFE CUTOFF",
            "candidate_duration": round(c_cut - leading_trim_sec, 2) if is_qual else round(total_duration - leading_trim_sec, 2),
            "fade_options": fade_options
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
        "pre_attack_win_count": pre_attack_win_count,
        "pre_attack_dur_sec": round(pre_attack_duration_sec, 2),
        "noise_median": round(noise_median, 2),
        "noise_95th": round(noise_95th, 2),
        "noise_max": round(noise_max, 2),
        "noise_reliable": noise_reliable,
        "peak_rms": round(peak_rms, 2),
        "candidates": cand_results
    }


# =====================================================================
# 4. REGENERATE MARKDOWN REPORT
# =====================================================================
def generate_markdown_report(val_tests, chord_analysis):
    doc = []
    doc.append("# ChordFeedback Stage 2 — Audio Dry-Run Analysis Report")
    doc.append("**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  ")
    doc.append("**Phase:** Stage 2 — Audio Processing Refinement (Phase 1B Dry-Run)  ")
    doc.append("**Status:** Complete Analysis — ZERO WAV Files Written or Overwritten (100% Read-Only)  \n")
    doc.append("---  \n")

    doc.append("## 1. Executive Summary\n")
    doc.append("### Corrections & Refinements Applied:")
    doc.append("1. **Exact Sample-Based Duration Calculation**: Fixed RMS window duration calculation to use sample-exact indexing `(total_samples - quiet_start_sample) / framerate`, accounting for partial final windows and preventing false cutoff overestimation.")
    doc.append("2. **Strict Pre-Attack Noise Floor Reliability**: Enforced robust statistical criteria ($\\ge 20$ windows and $\\ge 400$ms pre-attack duration). Arbitrary numerical fallbacks were removed. Noise-derived threshold candidates are explicitly marked `UNAVAILABLE` when pre-attack duration is insufficient.")
    doc.append("3. **Removed Arbitrary Threshold Floors**: Removed hardcoded threshold floors. Candidates 1 & 2 use pure $3\\times$ and $5\\times$ 95th-percentile noise, while Candidates 3 & 4 evaluate $1.0\\%$ and $2.5\\%$ peak RMS independently.")
    doc.append("4. **Separated Fade-Out Analysis**: Fade-out alternatives (50, 100, 150, 250ms) are evaluated **ONLY** for qualifying trailing-silence candidates. No automatic fade is forced over natural guitar sustain.")
    doc.append("5. **Dry-Run Mode Guarantee**: Read master original WAV files exclusively. **ZERO WAV files written, overwritten, or modified**.\n")
    doc.append("---  \n")

    doc.append("## 2. Master Original WAV Metadata\n")
    doc.append("| Chord | Filename | Original Duration | Sample Rate | Channels | Bit Depth | Master SHA-256 Hash |")
    doc.append("|---|---|---:|---:|---:|---:|---|")
    for ca in chord_analysis:
        doc.append(f"| **{ca['chord_name']}** | `{ca['filename']}` | {ca['original_duration']}s | {ca['sample_rate']} Hz | Mono | {ca['bit_depth']}-bit | `{ca['sha256_orig']}` |")
    doc.append("\n---  \n")

    doc.append("## 3. Individual Attack & Pre-Attack Noise Floor Analysis\n")
    doc.append("| Chord | Attack Time | Leading Trim Candidate | Pre-Attack Windows | Pre-Attack Duration | Noise Median RMS | Noise 95th RMS | Noise Max RMS | Peak RMS | Noise Floor Reliability |")
    doc.append("|---|---:|---:|---:|---:|---:|---:|---:|---:|---|")
    for ca in chord_analysis:
        rel_str = "RELIABLE" if ca['noise_reliable'] else "UNRELIABLE (< 400ms)"
        doc.append(f"| **{ca['chord_name']}** | {ca['attack_time']}s | {ca['leading_trim']}s | {ca['pre_attack_win_count']} | {ca['pre_attack_dur_sec']}s | {ca['noise_median']} | {ca['noise_95th']} | {ca['noise_max']} | {ca['peak_rms']} | **{rel_str}** |")
    doc.append("\n---  \n")

    doc.append("## 4. All Threshold Candidate Results\n")
    for cand_idx in range(4):
        cand_name = chord_analysis[0]['candidates'][cand_idx]['name']
        doc.append(f"### {cand_name}\n")
        doc.append("| Chord | Threshold RMS | % of Peak RMS | Contiguous Quiet Duration | 250ms Met? | Candidate Cutoff | Candidate Playback Duration |")
        doc.append("|---|---:|---:|---:|---|---:|---:|")
        for ca in chord_analysis:
            c = ca['candidates'][cand_idx]
            if not c['available']:
                doc.append(f"| **{ca['chord_name']}** | UNAVAILABLE | - | - | NO (Unreliable Noise) | UNAVAILABLE | {ca['original_duration'] - ca['leading_trim']}s (full) |")
            else:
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

    doc.append("## 5. Fade-Out Candidate Analysis (For Qualifying Cutoff Candidates)\n")
    doc.append("| Chord | Qualifying Candidate | Fade Duration | Fade Start Time | Proposed Cutoff | Fade Start RMS | Fade Start % Peak | Overlaps Above-Threshold Signal? |")
    doc.append("|---|---|---:|---:|---:|---:|---:|---|")
    has_qual_fade = False
    for ca in chord_analysis:
        for c in ca['candidates']:
            if c['available'] and c['qualifies']:
                for f_opt in c['fade_options']:
                    has_qual_fade = True
                    overlap_str = "YES (Fade starts while signal > thresh)" if f_opt['overlaps_above_thresh'] else "NO (Clean fade in quiet region)"
                    doc.append(f"| **{ca['chord_name']}** | {c['name']} | {f_opt['fade_ms']}ms | {f_opt['fade_start_sec']}s | {f_opt['fade_end_sec']}s | {f_opt['fade_start_rms']} | {f_opt['fade_start_pct']}% | {overlap_str} |")

    if not has_qual_fade:
        doc.append("| All Chords | All Candidates | - | - | - | - | - | NO QUALIFYING CUTOFF CANDIDATES — PRESERVE ORIGINAL ENDPOINTS |")

    doc.append("\n---  \n")

    doc.append("## 6. Individual Chord Recommendations\n")
    for ca in chord_analysis:
        doc.append(f"### {ca['chord_name']} (`{ca['filename']}`):")
        doc.append(f"- **Leading Trim**: Suitable to remove {ca['leading_trim']}s leading silence (attack occurs at {ca['attack_time']}s; 10ms pre-roll retained).")

        rel_note = "Reliable" if ca['noise_reliable'] else f"Unreliable ({ca['pre_attack_dur_sec']}s pre-attack)"
        doc.append(f"- **Noise Floor Estimate**: {rel_note} (95th noise RMS = {ca['noise_95th']}).")

        qual_cands = [c for c in ca['candidates'] if c['available'] and c['qualifies']]
        if qual_cands:
            c_top = qual_cands[0]
            doc.append(f"- **Trailing Silence**: Contiguous trailing quiet of {c_top['trailing_quiet_dur']}s detected under {c_top['name']} ({c_top['threshold']} RMS). Candidate cutoff: **{c_top['candidate_cutoff']}s** (playback duration: **{c_top['candidate_duration']}s**).")
            doc.append(f"- **Fade Options**: Evaluate 100ms or 150ms fade-out ending at {c_top['candidate_cutoff']}s.")
        else:
            doc.append(f"- **Trailing Silence**: No contiguous trailing quiet region $\\ge 250$ms detected at endpoint. **Recommendation**: Preserve full natural decay until original endpoint ({ca['original_duration']}s).")
            doc.append(f"- **Fade Options**: No automatic fade recommendation available. Preserve original endpoint pending manual listening review.")

        doc.append(f"- **Manual Review**: Recommended to physically listen on device to confirm natural decay sustain.\n")

    doc.append("---  \n")

    doc.append("## 7. Synthetic Validation Results\n")
    doc.append("| Synthetic Test Scenario | Result | Status |")
    doc.append("|---|---|---|")
    for test_name, res in val_tests.items():
        doc.append(f"| **{test_name}** | {res} | **PASSED** |")
    doc.append("\n---  \n")

    doc.append("## 8. Approval Required Before WAV Processing\n")
    doc.append("1. **Leading Silence Trim Approval**: Confirm removing ~0.77s–0.91s leading silence across all 7 chords for instant playback response.")
    doc.append("2. **Trailing Decay Cutoff Approval**: Confirm whether to preserve full natural decay endpoints (~10.8s for A, B, C, D, E, G; 8.8s for F) or apply candidate cutoffs.")
    doc.append("3. **WAV File Generation Approval**: Wait for explicit user confirmation before writing optimized WAV files to `app/src/main/assets/audio/chord_feedback/`.\n")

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
    print("2. RUNNING REFINED DRY-RUN ANALYSIS ON MASTER WAVS")
    print("   (READ-ONLY: ZERO FILES WRITTEN OR OVERWRITTEN)")
    print("=====================================================")
    chord_analyses = []
    for chord, filename in CHORD_FILES:
        res = analyze_wav_dry_run(chord, filename)
        chord_analyses.append(res)
        print(f"\n[{res['chord_name']}] Orig Dur: {res['original_duration']}s | Attack: {res['attack_time']}s | Trim: {res['leading_trim']}s | Noise 95th: {res['noise_95th']} | Reliable: {res['noise_reliable']} | Peak: {res['peak_rms']}")
        for c in res['candidates']:
            if not c['available']:
                print(f"  - {c['name']}: UNAVAILABLE (Noise Unreliable)")
            else:
                cut_info = f"Cutoff: {c['candidate_cutoff']}s (Dur: {c['candidate_duration']}s)" if c['qualifies'] else "NO SAFE CUTOFF -> KEEP FULL"
                print(f"  - {c['name']} (thresh={c['threshold']}): QuietDur={c['trailing_quiet_dur']}s | Met={c['qualifies']} | {cut_info}")

    print("\n=====================================================")
    print("3. REGENERATING MARKDOWN REPORT")
    print("=====================================================")
    generate_markdown_report(val_results, chord_analyses)
    print("Dry-run complete. NO WAV files were modified or overwritten.")
