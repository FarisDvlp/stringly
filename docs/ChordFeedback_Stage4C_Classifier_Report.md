# ChordFeedback Stage 4C — Seven Major Chord Classifier Report
**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  
**Task:** Stage 4C — Baseline Chroma-Template Classifier for 7 Major Chords (A–G)  
**Status:** Completed & Fully Verified  

---

## 1. Executive Summary

Stage 4C implements the baseline chord classification engine (`MajorChordClassifier.kt`) for ChordFeedback. It receives 12-dimensional pitch-class `ChromaFeatures` (from Stage 4B) and a target `ChordDefinition`, evaluates template matching against all seven supported guitar Major chords (A, B, C, D, E, F, G Major), and returns a deterministic `ChordDetectionResult` with status `CORRECT`, `INCORRECT`, `UNCLEAR`, or `UNSUPPORTED`.

---

## 2. Files Created

### Source Files (1):
1. `app/src/main/java/com/stringly/app/chordfeedback/detection/MajorChordClassifier.kt`

### Unit Test Files (1):
2. `app/src/test/java/com/stringly/app/chordfeedback/detection/MajorChordClassifierTest.kt`

### Report File (1):
3. `ChordFeedback_Stage4C_Classifier_Report.md`

---

## 3. Classification Algorithm & Scoring Formulas

The classifier evaluates each candidate chord $C \in \text{ChordDefinitions.SEVEN\_MAJOR\_CHORDS}$:

1. **Triad Pitch Classes**: Reads $T = C.\text{triadPitchClasses}$ (e.g., $[9, 1, 4]$ for A Major).
2. **Triad Completeness Score**:
   Counts triad pitch classes $p \in T$ with normalized chroma energy $E_p \ge 0.20$:
   $$\text{completeness} = \frac{\text{count}(E_p \ge 0.20)}{3.0} \in [0.0, 1.0]$$
3. **Chord Similarity Score**:
   Calculates ratio of triad pitch-class energy relative to total 12-chroma energy:
   $$\text{similarity} = \frac{\sum_{p \in T} E_p}{\sum_{i=0}^{11} E_i} \in [0.0, 1.0]$$
4. **Candidate Ranking**: Candidates are ranked by `similarity` (descending), with `completeness` breaking ties.
5. **Winner Margin**: $\text{winnerMargin} = S_1 - S_2$ (difference between best and second-best candidate similarity).

---

## 4. Default Thresholds & Status Decision Logic

### Configurable Thresholds:
- `notePresenceThreshold = 0.20`
- `minimumSimilarity = 0.65`
- `minimumCompleteness = 1.0` (Requires all 3 triad pitch classes)
- `minimumWinnerMargin = 0.08`
- `minimumTotalEnergy = 1e-6`
- `unsupportedSimilarityThreshold = 0.45`

### Decision Logic:
- **Silence / Unusable Signal** ($\text{totalEnergy} \le 10^{-6}$): Returns `status = UNCLEAR`, `detectedChordName = null`, `signalQualityScore = 0.0f`.
- **Confident Winner Detected** ($S_1 \ge 0.65$, $K_1 = 1.0$, $\text{winnerMargin} \ge 0.08$):
  - If best candidate $C_1$ matches target chord $\implies$ `status = CORRECT`, `detectedChordName = C_1.fullName`.
  - If best candidate $C_1$ differs from target chord $\implies$ `status = INCORRECT`, `detectedChordName = C_1.fullName`.
- **Ambiguous or Weak Signal** (Not confident winner):
  - If distinct notes ($\ge 0.20$) count $\ge 3$ AND best similarity $S_1 < 0.45 \implies$ `status = UNSUPPORTED`, `detectedChordName = null`.
  - Otherwise (insufficient or ambiguous evidence) $\implies$ `status = UNCLEAR`, `detectedChordName = null`.

---

## 5. Test Results for All Seven Major Chords

All seven Major chord templates (A–G) were verified using synthetic chroma data in `MajorChordClassifierTest.kt`:

| Target Chord | Triad Pitch Classes | Detected Status | Detected Chord Name | Triad Completeness | Chord Similarity |
|---|---|---|---|---:|---:|
| **A Major** | A (9), C# (1), E (4) | `CORRECT` | "A Major" | 1.0 | $> 0.90$ |
| **B Major** | B (11), D# (3), F# (6) | `CORRECT` | "B Major" | 1.0 | $> 0.90$ |
| **C Major** | C (0), E (4), G (7) | `CORRECT` | "C Major" | 1.0 | $> 0.90$ |
| **D Major** | D (2), F# (6), A (9) | `CORRECT` | "D Major" | 1.0 | $> 0.90$ |
| **E Major** | E (4), G# (8), B (11) | `CORRECT` | "E Major" | 1.0 | $> 0.90$ |
| **F Major** | F (5), A (9), C (0) | `CORRECT` | "F Major" | 1.0 | $> 0.90$ |
| **G Major** | G (7), B (11), D (2) | `CORRECT` | "G Major" | 1.0 | $> 0.90$ |

---

## 6. Automated Verification Results (`.\gradlew.bat testDebugUnitTest`)

```
> Task :app:testDebugUnitTest
76 passed, 0 skipped, 0 failed

BUILD SUCCESSFUL: 76 passed, 0 skipped, 0 failed
```

### Test Suite Highlights (`MajorChordClassifierTest.kt` - 17 Tests):
- `testCorrectlyIdentifiesAMajor` through `testCorrectlyIdentifiesGMajor`: All 7 Major chords identified cleanly.
- `testReturnsCorrectWhenDetectedChordMatchesTarget`: Target C Major + Played C Major $\rightarrow$ `CORRECT`.
- `testReturnsIncorrectWhenDifferentSupportedMajorChordIsDetected`: Target C Major + Played G Major $\rightarrow$ `INCORRECT` (`detectedChordName = "G Major"`).
- `testReturnsUnclearForSilence`: Silent chroma $\rightarrow$ `UNCLEAR`, `signalQualityScore = 0.0f`.
- `testReturnsUnclearForSingleDetectedPitchClass`: Single note $\rightarrow$ `UNCLEAR`.
- `testReturnsUnclearForIncompleteOrAmbiguousChordEvidence`: Two notes only (e.g., A + E without C#) $\rightarrow$ `UNCLEAR`.
- `testReturnsUnsupportedForThreeOrMorePitchClassesMatchingNoSupportedTemplate`: Non-Major 3-note pattern $\rightarrow$ `UNSUPPORTED`.
- `testRejectsInvalidChromaArrayDimensions`, `testRejectsNanInfiniteOrNegativeInputEnergies`, `testRejectsInvalidNormalizedEnergyValues`, `testRejectsTargetChordOutsideSupportedSevenMajorChords`: Validates input contracts and throws `IllegalArgumentException`.

---

## 7. Build Verification Results (`.\gradlew.bat assembleDebug`)

```
> Task :app:assembleDebug
BUILD SUCCESSFUL in 1s
```

---

## 8. Protected Modules Confirmation

The following components were **NOT MODIFIED (0 Lines Changed)**:
- `ChordModels.kt`
- `ChromaExtractor.kt`, `ChordSignalProcessor.kt`, `RealFft.kt`
- `ChordAudioCaptureEngine.kt`
- `ChordReferenceTestScreen.kt`
- `ChordReferenceRepository.kt` & `ChordReferencePlayer.kt`
- `GuitarTunerEngine.kt` & `YinPitchDetector.kt`
- Metronome modules
- Chord Library modules (`ChordLibraryCatalog.kt`, `ChordsScreen.kt`, `GuitarFretboardDiagram.kt`)
- All 7 WAV asset files under `app/src/main/assets/audio/chord_feedback/`
- Gradle files / dependencies (`build.gradle.kts` untouched)
- No destructive Git commands were executed.

---

## 9. Known Limitations & Next Steps

- **Stage 4C Scope Complete**: Stage 4C establishes pure baseline chroma-template chord classification.
- **Stage 4D Preparation**: Stage 4D will integrate `ChordAudioCaptureEngine`, audio buffer accumulation, windowing pipeline, and `MajorChordClassifier` into an end-to-end real-time evaluation pipeline with QA screen display.
