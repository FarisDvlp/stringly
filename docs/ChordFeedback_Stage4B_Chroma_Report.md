# ChordFeedback Stage 4B — Chroma Extraction Report
**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  
**Task:** Stage 4B — Pitch-Class Spectral Energy Mapping & Chroma Feature Extractor  
**Status:** Completed & Fully Verified  

---

## 1. Executive Summary

Stage 4B implements the pitch-class chroma extraction layer (`ChromaExtractor.kt`) for ChordFeedback. It converts the one-sided amplitude spectrum (`ChordSpectrum`) produced in Stage 4A into a 12-dimensional pitch-class energy vector representing chromatic pitch classes ($C=0 \dots B=11$).

---

## 2. Files Created

### Source Files (1):
1. `app/src/main/java/com/stringly/app/chordfeedback/dsp/ChromaExtractor.kt`

### Unit Test Files (1):
2. `app/src/test/java/com/stringly/app/chordfeedback/dsp/ChromaExtractorTest.kt`

### Report File (1):
3. `ChordFeedback_Stage4B_Chroma_Report.md`

---

## 3. Chroma Extraction Method (`ChromaExtractor.kt`)

- **Pitch Class Ordering**: Stable C-to-B order:
  - $C=0, C\#=1, D=2, D\#=3, E=4, F=5, F\#=6, G=7, G\#=8, A=9, A\#=10, B=11$.
- **Fundamental Guitar Analysis Range**: Default $70.0\text{ Hz}$ to $1400.0\text{ Hz}$ (covering fundamental frequencies and lower harmonics for standard guitar notes $E2 \dots E6$).
- **Spectral Power Aggregation**:
  - For each bin $k$ with frequency $f \in [70, 1400]\text{ Hz}$, computes power $P = \text{magnitude}[k]^2$.
  - Converts bin frequency to equal-tempered MIDI note:
    $$\text{midi} = \text{round}\left(69.0 + 12.0 \times \log_2\left(\frac{f}{440.0}\right)\right)$$
  - Resolves pitch class index via floor-modulo 12: $\text{pc} = ((\text{midi} \pmod{12}) + 12) \pmod{12}$.
  - Accumulates power $P$ into $\text{rawEnergies}[\text{pc}]$.

---

## 4. Energy Aggregation & Normalization

- **Raw Energy**: $\text{energiesByPitchClass}[\text{pc}] = \sum P_k$.
- **Normalization Strategy**:
  - Scaled relative to the maximum pitch-class energy $\text{maxEnergy} = \max(\text{rawEnergies})$, ensuring the dominant pitch class equals $1.0$ and all values stay in $[0.0, 1.0]$.
  - **Noise Floor Threshold**: Uses `MIN_ENERGY_THRESHOLD = 1e-6` to prevent normalizing low-level background leakage/noise into false $1.0$ peaks when input is silent or out-of-range.
  - If $\text{maxEnergy} \le 10^{-6}$ or $\text{totalEnergy} \le 10^{-6}$, all 12 normalized pitch-class energies return $0.0$ without division-by-zero or NaN.

---

## 5. Automated Unit Test Results (`.\gradlew.bat testDebugUnitTest`)

```
> Task :app:testDebugUnitTest
51 passed, 0 skipped, 0 failed

BUILD SUCCESSFUL: 51 passed, 0 skipped, 0 failed
```

### Test Suite Highlights (`ChromaExtractorTest.kt` - 10 Tests):
- `testOutputContainsExactly12PitchClasses`: Verifies array length is exactly 12.
- `testA4440HzMapsToPitchClassA`: Confirms 440 Hz (A4) maps to pitch class index 9 (A).
- `testOctaveVariantsMapToSamePitchClassA`: Confirms A3 (220 Hz), A4 (440 Hz), and A5 (880 Hz) all map to pitch class 9 (A).
- `testDifferentOctavesOfSamePitchClassAccumulateIntoOneChromaIndex`: Confirms A3 + A4 accumulate energy into pitch class 9.
- `testSyntheticAMajorSignalProducesEnergyInPitchClasses9_1_4`: Synthetic triad A4 (440 Hz) + C#4 (277.18 Hz) + E4 (329.63 Hz) produces energy in pitch classes 9 (A), 1 (C#), and 4 (E).
- `testFrequencyFilteringExcludesBelow70HzAndAbove1400Hz`: Frequencies at 50 Hz and 2000 Hz are excluded by default range [70, 1400] Hz.
- `testSilentSpectrumReturnsTwelveZeros`: Silent input returns twelve $0.0$ values without NaN.
- `testNormalizedValuesStayWithinZeroToOne`: Confirms normalized energy values stay in $[0.0, 1.0]$.
- `testRejectInvalidMinFreqHzZero` & `testRejectInvalidMaxFreqHzLessThanMin`: Throws `IllegalArgumentException` on invalid frequency bounds.

---

## 6. Build Verification Results (`.\gradlew.bat assembleDebug`)

```
> Task :app:assembleDebug
BUILD SUCCESSFUL in 1s
```

---

## 7. Protected Modules Confirmation

The following components were **NOT MODIFIED (0 Lines Changed)**:
- `RealFft.kt` & `ChordSignalProcessor.kt`
- `ChordAudioCaptureEngine.kt`
- `ChordReferenceTestScreen.kt`
- `ChordModels.kt`
- `ChordReferenceRepository.kt` & `ChordReferencePlayer.kt`
- `GuitarTunerEngine.kt` & `YinPitchDetector.kt`
- Metronome modules
- Chord Library modules (`ChordLibraryCatalog.kt`, `ChordsScreen.kt`, `GuitarFretboardDiagram.kt`)
- All 7 WAV asset files under `app/src/main/assets/audio/chord_feedback/`
- Gradle files / dependencies (`build.gradle.kts` untouched)
- No destructive Git commands were executed.

---

## 8. Known Limitations & Next Steps

- **Stage 4B Scope Complete**: Stage 4B provides pitch-class chroma energy vectors (`ChromaFeatures`).
- **Stage 4C Preparation**: Stage 4C will combine `ChromaFeatures` with chord template matching algorithms for the 7 Major chords (A–G), harmonic roll-off suppression, and status evaluation logic (`CORRECT`, `INCORRECT`, `UNCLEAR`).
