import wave
import struct
import math
import os
import hashlib

ORIGINAL_DIR = r'D:\Stringly\tools\audio_source\chord_feedback_original'
OUTPUT_DIR = r'D:\Stringly\app\src\main\assets\audio\chord_feedback'

CHORD_FILES = [
    ("A Major", "guitar_chord_A_major.wav"),
    ("B Major", "guitar_chord_B_major.wav"),
    ("C Major", "guitar_chord_C_major.wav"),
    ("D Major", "guitar_chord_D_major.wav"),
    ("E Major", "guitar_chord_E_major.wav"),
    ("F Major", "guitar_chord_F_major.wav"),
    ("G Major", "guitar_chord_G_major.wav")
]

def analyze_and_process_wav(chord_name, filename):
    in_path = os.path.join(ORIGINAL_DIR, filename)
    out_path = os.path.join(OUTPUT_DIR, filename)

    # 1. SHA-256 of Master Original
    data_orig = open(in_path, 'rb').read()
    sha256_orig = hashlib.sha256(data_orig).hexdigest()

    # 2. Read Original Wave File
    wf = wave.open(in_path, 'rb')
    n_channels = wf.getnchannels()
    sampwidth = wf.getsampwidth()
    framerate = wf.getframerate()
    n_frames = wf.getnframes()
    raw_bytes = wf.readframes(n_frames)
    wf.close()

    total_duration = n_frames / float(framerate)

    # Convert bytes to 16-bit signed PCM samples
    fmt = f"<{n_frames * n_channels}h"
    samples = list(struct.unpack(fmt, raw_bytes))

    # Convert to mono if stereo
    if n_channels > 1:
        mono = []
        for i in range(0, len(samples), n_channels):
            mono.append(int(sum(samples[i:i+n_channels]) / float(n_channels)))
        samples = mono
        n_channels = 1

    total_samples = len(samples)

    # Calculate short-time RMS in 20ms windows
    win_size = int(framerate * 0.020)
    rms_list = []
    max_amp = max(abs(s) for s in samples)

    for i in range(0, total_samples, win_size):
        chunk = samples[i:i+win_size]
        if not chunk:
            break
        rms = math.sqrt(sum(s*s for s in chunk) / float(len(chunk)))
        rms_list.append((i, rms))

    peak_rms = max(r[1] for r in rms_list)

    # A. Detect Attack Start (Leading Silence Removal)
    # Attack threshold: 1.5% of peak RMS
    attack_threshold = peak_rms * 0.015
    attack_sample = 0
    for sample_idx, rms in rms_list:
        if rms >= attack_threshold:
            attack_sample = sample_idx
            break

    # Retain 10ms safe pre-roll before attack
    pre_roll_samples = int(framerate * 0.010)
    start_sample = max(0, attack_sample - pre_roll_samples)
    leading_trim_sec = start_sample / float(framerate)

    # B. Detect Natural Guitar Decay End (Adaptive Near-Silence Threshold)
    # Threshold: ~2.5% of peak RMS for natural decay cutoff
    decay_threshold = peak_rms * 0.025
    sustained_windows = int(framerate * 0.250 / win_size)  # 250ms sustained below threshold

    end_sample = total_samples
    below_count = 0
    for idx in range(len(rms_list) - 1, -1, -1):
        s_idx, rms = rms_list[idx]
        if rms <= decay_threshold:
            below_count += 1
            if below_count >= sustained_windows:
                end_sample = s_idx + (win_size * sustained_windows)
        else:
            if below_count >= sustained_windows:
                break
            below_count = 0

    # Ensure minimum 3.0 seconds playback to allow full natural chord ring
    min_samples = start_sample + int(framerate * 3.0)
    end_sample = min(total_samples, max(min_samples, end_sample))
    final_cutoff_sec = end_sample / float(framerate)

    # C. Apply 250ms Smooth Fade-Out
    fade_duration_sec = 0.250
    fade_samples = int(framerate * fade_duration_sec)
    fade_start_sample = max(start_sample, end_sample - fade_samples)
    fade_start_sec = fade_start_sample / float(framerate)

    processed_samples = samples[start_sample:end_sample]
    p_len = len(processed_samples)
    fade_len = min(p_len, fade_samples)

    for i in range(fade_len):
        idx = p_len - fade_len + i
        # Smooth cosine fade-out factor from 1.0 to 0.0
        factor = 0.5 * (1.0 + math.cos(math.pi * i / float(fade_len)))
        processed_samples[idx] = int(processed_samples[idx] * factor)

    final_duration_sec = len(processed_samples) / float(framerate)

    # D. Write Optimized Output WAV
    out_wf = wave.open(out_path, 'wb')
    out_wf.setnchannels(1)
    out_wf.setsampwidth(2)
    out_wf.setframerate(framerate)
    out_bytes = struct.pack(f"<{len(processed_samples)}h", *processed_samples)
    out_wf.writeframes(out_bytes)
    out_wf.close()

    # SHA-256 of Processed WAV
    data_proc = open(out_path, 'rb').read()
    sha256_proc = hashlib.sha256(data_proc).hexdigest()

    return {
        "chord_name": chord_name,
        "filename": filename,
        "sha256_orig": sha256_orig,
        "sha256_proc": sha256_proc,
        "sample_rate": framerate,
        "channels": 1,
        "bit_depth": 16,
        "original_duration": round(total_duration, 2),
        "leading_trim": round(leading_trim_sec, 2),
        "fade_start": round(fade_start_sec, 2),
        "final_cutoff": round(final_cutoff_sec, 2),
        "final_duration": round(final_duration_sec, 2),
        "peak_amplitude": max_amp,
        "peak_rms": round(peak_rms, 2)
    }

if __name__ == "__main__":
    results = []
    print("Processing WAV files individually...")
    for chord, filename in CHORD_FILES:
        res = analyze_and_process_wav(chord, filename)
        results.append(res)
        print(f"[{res['chord_name']}] Orig: {res['original_duration']}s | Trim: {res['leading_trim']}s | FadeStart: {res['fade_start']}s | Cutoff: {res['final_cutoff']}s | Final: {res['final_duration']}s")
