# ChordFeedback Stage 4A — FFT & Signal Processing Foundation Report
**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  
**Task:** Stage 4A — Core DSP Windowing, Radix-2 Cooley-Tukey FFT & Magnitude Spectrum  
**Status:** Completed & Fully Verified  

---

## 1. Executive Summary

Stage 4A implements the core digital signal processing (DSP) foundation for ChordFeedback. It provides a pure Kotlin Radix-2 Cooley-Tukey FFT algorithm (`RealFft.kt`) and a deterministic PCM-to-spectrum processor (`ChordSignalProcessor.kt`) that transforms 16,384-sample mono PCM 16-bit audio windows into 8,193-bin amplitude-conserving one-sided spectra.

---

## 2. Files Created

### Source Files (2):
1. `app/src/main/java/com/stringly/app/chordfeedback/dsp/RealFft.kt`
2. `app/src/main/java/com/stringly/app/chordfeedback/dsp/ChordSignalProcessor.kt`

### Unit Test Files (2):
3. `app/src/test/java/com/stringly/app/chordfeedback/dsp/RealFftTest.kt`
4. `app/src/test/java/com/stringly/app/chordfeedback/dsp/ChordSignalProcessorTest.kt`

### Report File (1):
5. `ChordFeedback_Stage4A_DSP_Foundation_Report.md`

---

## 3. FFT Implementation Approach (`RealFft.kt`)

- **Algorithm**: Pure Kotlin Radix-2 Cooley-Tukey Fast Fourier Transform (in-place complex computation with bit-reversal permutation and trigonometric twiddle factors $\mathrm{e}^{-j 2\pi k / m}$).
- **Input Validation**: Accepts a `DoubleArray` of real-valued samples. Requires `samples.size >= 2` and `samples.size` to be a power of two ($2^k$).
- **Immutability Guarantee**: Operates on an internal copy of the input array. The caller's original array is **never modified**.
- **Output Spectrum**: Computes raw one-sided complex magnitudes $X_k = \sqrt{\text{Re}_k^2 + \text{Im}_k^2}$ for bins $k \in 0 \dots N/2$ (yielding $N/2 + 1$ bins).

---

## 4. PCM Normalization, DC Removal & Hann Windowing (`ChordSignalProcessor.kt`)

For a fixed window size $N = 16,384$ samples:

1. **PCM Normalization**: Maps Short 16-bit PCM values into floating-point range $[-1.0, 1.0]$: $s_i = \text{pcmSamples}[i] / 32768.0$.
2. **DC Offset Removal**: Computes mean DC bias $M = \frac{1}{N} \sum s_i$ and subtracts it: $x_i = s_i - M$.
3. **Hann Windowing**: Pre-computed 16,384-element Hann window:
   $$w_i = 0.5 \times \left(1.0 - \cos\left(\frac{2\pi i}{N - 1}\right)\right)$$
   $y_i = x_i \times w_i$.

---

## 5. One-Sided Magnitude Spectrum Scaling Convention

To conserve physical peak amplitude $A$ for a bin-centered real sinusoid $A \sin(2\pi f t)$:

- **Coherent Gain of Hann Window**: $G = 0.5$.
- **Normalization Denominator**: $N \times G = 16384 \times 0.5 = 8192.0$.
- **DC ($k = 0$) & Nyquist ($k = 8192$) Bins**:
  $$\text{magnitude}[k] = \frac{X_k}{N \times G} = \frac{X_k}{8192.0}$$
- **Non-DC, Non-Nyquist Bins ($k \in 1 \dots 8191$)**: Doubled for one-sided energy conservation:
  $$\text{magnitude}[k] = \frac{2 \times X_k}{N \times G} = \frac{X_k}{4096.0}$$

### Frequency Resolution:
$$\text{frequencyResolutionHz} = \frac{\text{sampleRate}}{16384.0}$$
- At **44,100 Hz**: $\approx 2.69165$ Hz/bin.
- At **48,000 Hz**: $\approx 2.92969$ Hz/bin.

---

## 6. Automated Unit Test Results (`.\gradlew.bat testDebugUnitTest`)

```
> Task :app:testDebugUnitTest
40 passed, 0 skipped, 0 failed

BUILD SUCCESSFUL
```

### Test Suite Highlights:
- **`RealFftTest`**:
  - `testIsPowerOfTwo`: Rejects invalid powers of two.
  - `testOutputSpectrumSize`: Confirms spectrum size $N/2 + 1$.
  - `testBinCenteredSyntheticSineWaveDominantBin`: Peak bin correctly matches target bin 32.
  - `testRejectNonPowerOfTwoInput` & `testRejectInvalidInputLength`: Correctly throws `IllegalArgumentException`.
  - `testOriginalInputArrayUnchanged`: Confirms 0 input array mutation.
- **`ChordSignalProcessorTest`**:
  - `testSpectrumSizeIs8193Bins`: Confirms exactly 8,193 bins for $N = 16,384$.
  - `testFrequencyResolutionAt44100HzAnd48000Hz`: Validates $2.69165$ Hz/bin and $2.92969$ Hz/bin.
  - `testDominantFrequencyFor440HzSineWave`: Accurately detects 440 Hz (A4) peak bin 163.
  - `testAmplitudeCorrectnessForBinCenteredSineWave`: Unit sine wave ($A = 1.0$) yields peak magnitude $\approx 1.0$.
  - `testSilenceProducesZeroMagnitudes`: Zero PCM produces all-zero spectrum.
  - `testDcOffsetRemoval`: Large constant DC offset bias (15,000 PCM units) is removed cleanly, leaving DC bin $\approx 0.0$.
  - `testRejectInvalidPcmWindowLength` & `testRejectInvalidSampleRate`: Rejects invalid inputs.

---

## 7. Build Verification Results (`.\gradlew.bat assembleDebug`)

```
> Task :app:assembleDebug
BUILD SUCCESSFUL in 1s
```

---

## 8. Protected Modules Confirmation

The following components were **NOT MODIFIED (0 Lines Changed)**:
- `ChordAudioCaptureEngine.kt`
- `ChordReferenceTestScreen.kt`
- `ChordModels.kt`
- `ChordReferenceRepository.kt` & `ChordReferencePlayer.kt`
- `GuitarTunerEngine.kt` & `YinPitchDetector.kt`
- Metronome modules
- Chord Library modules (`ChordLibraryCatalog.kt`, `ChordsScreen.kt`, `GuitarFretboardDiagram.kt`)
- All 7 WAV asset files under `app/src/main/assets/audio/chord_feedback/`
- Gradle files / dependencies (`build.gradle.kts` untouched)

---

## 9. Known Limitations & Next Steps

- **Stage 4A Scope Complete**: Stage 4A establishes pure windowing, FFT computation, and amplitude-scaling only.
- **Stage 4B Preparation**: Stage 4B will build upon `ChordSpectrum` to implement polyphonic pitch candidate peak extraction, log-frequency/chroma binning (12 chromatic pitch classes $C \dots B$), and polyphonic chord template matching for the 7 Major chords (A–G).
