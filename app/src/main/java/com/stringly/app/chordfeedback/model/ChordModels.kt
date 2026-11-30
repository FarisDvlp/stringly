package com.stringly.app.chordfeedback.model

enum class ChordFeedbackStatus {
    CORRECT,
    INCORRECT,
    UNCLEAR,
    UNSUPPORTED
}

data class GuitarStringNote(
    val stringNumber: Int, // 6 (low E2) to 1 (high E4)
    val noteName: String,  // e.g., "A", "C#", "E"
    val octave: Int,        // e.g., 2, 3, 4
    val pitchClass: Int,    // 0=C, 1=C#, 2=D, 3=D#, 4=E, 5=F, 6=F#, 7=G, 8=G#, 9=A, 10=A#, 11=B
    val frequency: Float,   // Frequency in Hz
    val isMuted: Boolean = false
)

data class ChordVoicing(
    val fingeringString: String,      // e.g., "x02220"
    val frets: List<Int>,             // 6 elements for 6th to 1st string (-1 = muted, 0 = open)
    val stringNotes: List<GuitarStringNote> // 6 elements for 6th to 1st string
)

data class ChordDefinition(
    val rootNote: String,             // e.g., "A", "B", "C", "D", "E", "F", "G"
    val quality: String = "Major",
    val fullName: String,             // e.g., "A Major"
    val triadPitchClasses: List<Int>, // e.g., listOf(9, 1, 4) for A Major (A - C# - E)
    val voicing: ChordVoicing,
    val audioAssetPath: String        // e.g., "audio/chord_feedback/guitar_chord_A_major.wav"
)

data class ChordReferenceMetadata(
    val chordName: String,
    val fullName: String,
    val assetPath: String,
    val isAudioAvailable: Boolean
)

data class ChordDetectionResult(
    val targetChord: ChordDefinition,
    val detectedChordName: String? = null,
    val triadCompletenessScore: Float = 0f,
    val chordSimilarityScore: Float = 0f,
    val signalQualityScore: Float = 0f,
    val status: ChordFeedbackStatus = ChordFeedbackStatus.UNCLEAR
)

object ChordDefinitions {

    // Pitch Classes: 0=C, 1=C#, 2=D, 3=D#, 4=E, 5=F, 6=F#, 7=G, 8=G#, 9=A, 10=A#, 11=B

    val A_MAJOR = ChordDefinition(
        rootNote = "A",
        fullName = "A Major",
        triadPitchClasses = listOf(9, 1, 4), // A - C# - E
        audioAssetPath = "audio/chord_feedback/guitar_chord_A_major.wav",
        voicing = ChordVoicing(
            fingeringString = "x02220",
            frets = listOf(-1, 0, 2, 2, 2, 0),
            stringNotes = listOf(
                GuitarStringNote(6, "E", 2, 4, 82.41f, isMuted = true),
                GuitarStringNote(5, "A", 2, 9, 110.00f),
                GuitarStringNote(4, "E", 3, 4, 164.81f),
                GuitarStringNote(3, "A", 3, 9, 220.00f),
                GuitarStringNote(2, "C#", 4, 1, 277.18f),
                GuitarStringNote(1, "E", 4, 4, 329.63f)
            )
        )
    )

    val B_MAJOR = ChordDefinition(
        rootNote = "B",
        fullName = "B Major",
        triadPitchClasses = listOf(11, 3, 6), // B - D# - F#
        audioAssetPath = "audio/chord_feedback/guitar_chord_B_major.wav",
        voicing = ChordVoicing(
            fingeringString = "x24442",
            frets = listOf(-1, 2, 4, 4, 4, 2),
            stringNotes = listOf(
                GuitarStringNote(6, "E", 2, 4, 82.41f, isMuted = true),
                GuitarStringNote(5, "B", 2, 11, 123.47f),
                GuitarStringNote(4, "F#", 3, 6, 185.00f),
                GuitarStringNote(3, "B", 3, 11, 246.94f),
                GuitarStringNote(2, "D#", 4, 3, 311.13f),
                GuitarStringNote(1, "F#", 4, 6, 369.99f)
            )
        )
    )

    val C_MAJOR = ChordDefinition(
        rootNote = "C",
        fullName = "C Major",
        triadPitchClasses = listOf(0, 4, 7), // C - E - G
        audioAssetPath = "audio/chord_feedback/guitar_chord_C_major.wav",
        voicing = ChordVoicing(
            fingeringString = "x32010",
            frets = listOf(-1, 3, 2, 0, 1, 0),
            stringNotes = listOf(
                GuitarStringNote(6, "E", 2, 4, 82.41f, isMuted = true),
                GuitarStringNote(5, "C", 3, 0, 130.81f),
                GuitarStringNote(4, "E", 3, 4, 164.81f),
                GuitarStringNote(3, "G", 3, 7, 196.00f),
                GuitarStringNote(2, "C", 4, 0, 261.63f),
                GuitarStringNote(1, "E", 4, 4, 329.63f)
            )
        )
    )

    val D_MAJOR = ChordDefinition(
        rootNote = "D",
        fullName = "D Major",
        triadPitchClasses = listOf(2, 6, 9), // D - F# - A
        audioAssetPath = "audio/chord_feedback/guitar_chord_D_major.wav",
        voicing = ChordVoicing(
            fingeringString = "xx0232",
            frets = listOf(-1, -1, 0, 2, 3, 2),
            stringNotes = listOf(
                GuitarStringNote(6, "E", 2, 4, 82.41f, isMuted = true),
                GuitarStringNote(5, "A", 2, 9, 110.00f, isMuted = true),
                GuitarStringNote(4, "D", 3, 2, 146.83f),
                GuitarStringNote(3, "A", 3, 9, 220.00f),
                GuitarStringNote(2, "D", 4, 2, 293.66f),
                GuitarStringNote(1, "F#", 4, 6, 369.99f)
            )
        )
    )

    val E_MAJOR = ChordDefinition(
        rootNote = "E",
        fullName = "E Major",
        triadPitchClasses = listOf(4, 8, 11), // E - G# - B
        audioAssetPath = "audio/chord_feedback/guitar_chord_E_major.wav",
        voicing = ChordVoicing(
            fingeringString = "022100",
            frets = listOf(0, 2, 2, 1, 0, 0),
            stringNotes = listOf(
                GuitarStringNote(6, "E", 2, 4, 82.41f),
                GuitarStringNote(5, "B", 2, 11, 123.47f),
                GuitarStringNote(4, "E", 3, 4, 164.81f),
                GuitarStringNote(3, "G#", 3, 8, 207.65f),
                GuitarStringNote(2, "B", 3, 11, 246.94f),
                GuitarStringNote(1, "E", 4, 4, 329.63f)
            )
        )
    )

    val F_MAJOR = ChordDefinition(
        rootNote = "F",
        fullName = "F Major",
        triadPitchClasses = listOf(5, 9, 0), // F - A - C
        audioAssetPath = "audio/chord_feedback/guitar_chord_F_major.wav",
        voicing = ChordVoicing(
            fingeringString = "133211",
            frets = listOf(1, 3, 3, 2, 1, 1),
            stringNotes = listOf(
                GuitarStringNote(6, "F", 2, 5, 87.31f),
                GuitarStringNote(5, "C", 3, 0, 130.81f),
                GuitarStringNote(4, "F", 3, 5, 174.61f),
                GuitarStringNote(3, "A", 3, 9, 220.00f),
                GuitarStringNote(2, "C", 4, 0, 261.63f),
                GuitarStringNote(1, "F", 4, 5, 349.23f)
            )
        )
    )

    val G_MAJOR = ChordDefinition(
        rootNote = "G",
        fullName = "G Major",
        triadPitchClasses = listOf(7, 11, 2), // G - B - D
        audioAssetPath = "audio/chord_feedback/guitar_chord_G_major.wav",
        voicing = ChordVoicing(
            fingeringString = "320003",
            frets = listOf(3, 2, 0, 0, 0, 3),
            stringNotes = listOf(
                GuitarStringNote(6, "G", 2, 7, 98.00f),
                GuitarStringNote(5, "B", 2, 11, 123.47f),
                GuitarStringNote(4, "D", 3, 2, 146.83f),
                GuitarStringNote(3, "G", 3, 7, 196.00f),
                GuitarStringNote(2, "B", 3, 11, 246.94f),
                GuitarStringNote(1, "G", 4, 7, 392.00f)
            )
        )
    )

    val SEVEN_MAJOR_CHORDS = listOf(
        A_MAJOR,
        B_MAJOR,
        C_MAJOR,
        D_MAJOR,
        E_MAJOR,
        F_MAJOR,
        G_MAJOR
    )

    fun getChordByRoot(rootNote: String): ChordDefinition? {
        val clean = rootNote.trim().uppercase()
        return SEVEN_MAJOR_CHORDS.firstOrNull { it.rootNote.uppercase() == clean || it.fullName.uppercase() == clean }
    }
}
