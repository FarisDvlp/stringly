# ChordFeedback Stage 2 — Architecture Inspection Report
**Project:** Stringly Android Application (Kotlin & Jetpack Compose)  
**Phase:** Stage 2 — ChordFeedback Reference Audio Playback Verification  
**Status:** Read-Only Architecture Inspection (0 source files modified)

---

## 1. Inspection Objective and Current Context

This inspection evaluates the Stringly codebase to establish the safest and cleanest architectural strategy for **Stage 2: ChordFeedback Reference Audio Playback Verification**.

### Current Context:
- **Models**: `ChordModels.kt` contains definitions for seven natural Major chords (`A_MAJOR` through `G_MAJOR`) with triad pitch classes, voicings, and frequencies.
- **Audio Assets**: Seven genuine guitar WAV recordings exist under `app/src/main/assets/audio/chord_feedback/`:
  - `guitar_chord_A_major.wav`
  - `guitar_chord_B_major.wav`
  - `guitar_chord_C_major.wav`
  - `guitar_chord_D_major.wav`
  - `guitar_chord_E_major.wav`
  - `guitar_chord_F_major.wav`
  - `guitar_chord_G_major.wav`
- **Gradle Packaging**: `app/build.gradle.kts` explicitly configures `androidResources { noCompress += "wav" }`, ensuring `AssetManager.openFd()` operates natively without compression errors.
- **Repository & Player**: `ChordReferenceRepository.kt` and `ChordReferencePlayer.kt` are implemented under `com.stringly.app.chordfeedback.audio`.
- **Current Limitation**: `ChordReferencePlayer.playReference(chord)` currently has **no UI caller** in the application.

---

## 2. Current Navigation and Screen Architecture

The application UI is built with Jetpack Compose using Material 3 and Navigation Compose.

### Key Architecture Components:
- **`MainActivity.kt`**: Main entry activity hosting `NavHost(navController, startDestination = initialRoute)`.
- **Screen Routes (`Screen` sealed class)**:
  - Top-Level Navigation Bar Routes: `Home` (`"home"`), `Tuner` (`"tuner"`), `Chords` (`"chords"`), `Tabs` (`"tabs"`), `JamSpot` (`"jam-spot"`).
  - Secondary Routes: `Metronome` (`"metronome"`), `Pedalboard` (`"pedalboard"`), `Profile` (`"profile"`), `Login` (`"login"`), `SignUp` (`"signup"`).
- **Theming**: `StringlyTheme` (dark theme preference) using Material 3 `Scaffold`, `NavigationBar`, `Card`, `Surface`, `Button`, and `IconButton`.
- **`AndroidManifest.xml`**: Single activity (`MainActivity`) exported with `android.intent.action.MAIN` / `android.intent.category.LAUNCHER`. Permission `RECORD_AUDIO` is declared.

---

## 3. Recommended Safest Way to Access the Playback Test Screen

To test reference audio playback on a physical Android device without disrupting existing navigation flows:

### Recommended Approach (Option A — Isolated Route & Internal Entry Button):
1. Register a new route `Screen.ChordReferenceTest` (`"chord-reference-test"`) in `MainActivity.kt`.
2. Place a developer/testing entry button inside an existing secondary screen (such as `JamSpotScreen` or `ProfileScreen` or `HomeScreen`).
3. Tapping the button navigates to `ChordReferenceTestScreen`.

**Rationale**: This approach maintains full compatibility with the existing Compose `NavHost`, requires zero modifications to top-level navigation bars, and avoids adding duplicate Android `Activity` declarations in `AndroidManifest.xml`.

---

## 4. Existing Android Test and Instrumented Test Capabilities

- **JVM Unit Tests**: Configured under `app/src/test/java/com/stringly/app/` using JUnit 4 (`junit:4.13.2`) and Kotlin Coroutines Test (`kotlinx-coroutines-test:1.9.0`).
- **Current Test Coverage**: `ChordModelAndAudioTest.kt` and `ChordStage1Test.kt` validate model definitions, triad pitch classes, and asset path strings.
- **Instrumented Test Status**: Currently no instrumented Android UI tests (`androidTest`) exist in the project repository.
- **Verification Requirement**: Physical device execution (deploying `app:assembleDebug` to a physical Android phone/tablet) is required to physically listen to `MediaPlayer` audio playback through speakers/headphones.

---

## 5. Review of Current `ChordReferencePlayer` API

`ChordReferencePlayer.kt` provides the following public interface:
- `playReference(chord: ChordDefinition): Result<Unit>`: Stops active playback, verifies asset availability via `ChordReferenceRepository`, opens `AssetManager.openFd()`, configures `MediaPlayer` attributes (`USAGE_MEDIA`, `CONTENT_TYPE_MUSIC`), prepares, and starts playback.
- `stop()`: Immediately stops and safely releases the active `MediaPlayer` instance.
- `release()`: Calls `stop()` to release all resources.
- `isPlayingReference(): Boolean`: Returns internal boolean state.

### Evaluation:
The existing API is fully functional for simple playback, but lacks reactive state callbacks (e.g. `StateFlow<PlayerStatus>` or `onCompletion` listener), meaning Compose UI components must poll or reset state manually when audio completion occurs naturally.

---

## 6. Identified Playback Lifecycle Risks and Limitations

1. **Lifecycle Leak Risk**: If `ChordReferencePlayer.release()` is not invoked when navigating away from `ChordReferenceTestScreen`, the underlying `MediaPlayer` instance can remain allocated in memory.
   - *Mitigation*: Wrap player initialization in Compose `DisposableEffect` to ensure `player.release()` is called on screen disposal.
2. **Background Playback Risk**: If the app is minimized while audio is playing, `MediaPlayer` will continue playing unless stopped.
   - *Mitigation*: Register lifecycle observer or handle disposal when the screen leaves active composition.
3. **Rapid Tapping Exception Risk**: Rapidly tapping play buttons across different chords can trigger `IllegalStateException` if `MediaPlayer` state transitions are interrupted during `prepare()`.
   - *Mitigation*: Ensure `playReference()` synchronously invokes `stop()` and catches preparation errors safely.

---

## 7. Exact List of Files Required for Stage 2 Implementation

When approved for implementation, Stage 2 will require creating exactly **one new file** and modifying **two existing files**:

### NEW File:
1. `app/src/main/java/com/stringly/app/ui/screens/ChordReferenceTestScreen.kt`
   *(Isolated Compose verification screen displaying A–G Major chord cards, asset status, play/stop controls, and status feedback).*

### MODIFIED Files:
1. `app/src/main/java/com/stringly/app/MainActivity.kt`
   *(Registers `Screen.ChordReferenceTest` in `Screen` sealed class and `NavHost`).*
2. `app/src/main/java/com/stringly/app/ui/screens/JamSpotScreen.kt` *(or `ProfileScreen.kt` / `HomeScreen.kt`)*
   *(Adds an entry button to launch `ChordReferenceTestScreen`).*

---

## 8. Recommended Implementation Approach and Rationale

1. **UI Layout**: Build `ChordReferenceTestScreen.kt` using Material 3 `Card` items for each of the 7 Major chords (`A_MAJOR` .. `G_MAJOR`).
2. **Asset Badge**: Show a status badge for each chord:
   - Green `"Ready"` if `repository.isAudioAvailable(chord)` returns `true`.
   - Red `"Missing"` if asset is unavailable.
3. **Control Buttons**: Provide a "Play Reference" button and a global "Stop" button.
4. **Lifecycle Safety**: Instantiates `ChordReferencePlayer(context)` within `remember` and uses `DisposableEffect` to call `player.release()` when leaving the screen.

---

## 9. Explicit Boundaries (Stage 2 Scope)

### INCLUDED in Stage 2:
- Isolated UI verification screen (`ChordReferenceTestScreen`).
- Asset availability status checks for A Major through G Major.
- Manual audio playback execution and stop controls using genuine WAV recordings.
- Physical playback testing on connected Android device.

### EXCLUDED from Stage 2:
- Microphone audio recording (`AudioRecord`).
- Real-time pitch detection (`YinPitchDetector`).
- Real-time chord similarity / completeness scoring.
- Synthetic audio generation or fallback.
- Modifying `ChordModels.kt`, `GuitarTunerEngine.kt`, or `MetronomeEngine.kt`.

---

## 10. Open Questions for Approval

Before proceeding to Stage 2 implementation, please approve or clarify:

1. **Entry Point Selection**: Which existing screen should host the entry button to launch `ChordReferenceTestScreen`? (Recommended: `JamSpotScreen` or `ProfileScreen`).
2. **Player Callback Enhancement**: Should we add an optional `onCompletion` callback to `ChordReferencePlayer` so the UI button automatically resets from "Playing" back to "Idle" when a 2-second chord WAV finishes playing naturally?
