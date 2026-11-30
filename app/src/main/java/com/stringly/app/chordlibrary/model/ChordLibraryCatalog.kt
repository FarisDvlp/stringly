package com.stringly.app.chordlibrary.model

data class ChordBarre(
    val fret: Int,
    val firstStringIndex: Int,
    val lastStringIndex: Int,
    val fingerNumber: Int
)

data class ChordLibraryVoicing(
    val id: String,
    val label: String,
    val frets: List<Int>,
    val fingerNumbers: List<Int>,
    val baseFret: Int,
    val barres: List<ChordBarre>,
    val displayOrder: Int = 1,
    val shapeCounterLabel: String = "",
    val physicalPlayTest: String = "PENDING",
    val fingerPlacementReview: String = "REVIEW_REQUIRED"
)

data class ChordLibraryEntry(
    val id: String,
    val sectionRoot: String,
    val rootId: String,
    val root: String,
    val enharmonicAliases: List<String>,
    val rootPitchClass: Int,
    val symbol: String,
    val fullName: String,
    val qualityId: String,
    val qualityName: String,
    val formula: String,
    val intervalLabels: List<String>,
    val intervalSemitones: List<Int>,
    val chordTonePitchClasses: List<Int>,
    val voicings: List<ChordLibraryVoicing>,
    val defaultVoicingId: String
)

object ChordLibraryCatalog {

    val MAIN_SECTIONS = listOf("A", "B", "C", "D", "E", "F", "G")

    val SUB_ROOT_MAPPING = mapOf(
        "A" to listOf("A", "Bb"),
        "B" to listOf("B"),
        "C" to listOf("C", "C#"),
        "D" to listOf("D", "Eb"),
        "E" to listOf("E"),
        "F" to listOf("F", "F#"),
        "G" to listOf("G", "Ab")
    )

    val OPEN_PITCH_CLASSES_LOW_TO_HIGH = listOf(4, 9, 2, 7, 11, 4)

    val ENTRIES: List<ChordLibraryEntry> = listOf(
        ChordLibraryEntry(
            id = "A_MAJOR",
            sectionRoot = "A",
            rootId = "A",
            root = "A",
            enharmonicAliases = listOf(),
            rootPitchClass = 9,
            symbol = "A",
            fullName = "A Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(1, 4, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "A_MAJOR_FIRST_POSITION",
                    label = "Open A",
                    frets = listOf(-1, 0, 2, 2, 2, 0),
                    fingerNumbers = listOf(0, 0, 1, 2, 3, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "A_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(5, 7, 7, 6, 5, 5),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "A_MAJOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "A_MINOR",
            sectionRoot = "A",
            rootId = "A",
            root = "A",
            enharmonicAliases = listOf(),
            rootPitchClass = 9,
            symbol = "Am",
            fullName = "A Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(0, 4, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "A_MINOR_FIRST_POSITION",
                    label = "Open Am",
                    frets = listOf(-1, 0, 2, 2, 1, 0),
                    fingerNumbers = listOf(0, 0, 2, 3, 1, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "A_MINOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(5, 7, 7, 5, 5, 5),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "A_MINOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "A_DOMINANT_7",
            sectionRoot = "A",
            rootId = "A",
            root = "A",
            enharmonicAliases = listOf(),
            rootPitchClass = 9,
            symbol = "A7",
            fullName = "A Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(1, 4, 7, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "A_DOMINANT_7_FIRST_POSITION",
                    label = "Open A7",
                    frets = listOf(-1, 0, 2, 0, 2, 0),
                    fingerNumbers = listOf(0, 0, 2, 0, 3, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "A_DOMINANT_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(5, 7, 5, 6, 5, 5),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "A_DOMINANT_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "A_MAJOR_7",
            sectionRoot = "A",
            rootId = "A",
            root = "A",
            enharmonicAliases = listOf(),
            rootPitchClass = 9,
            symbol = "Amaj7",
            fullName = "A Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(1, 4, 8, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "A_MAJOR_7_FIRST_POSITION",
                    label = "Open Amaj7",
                    frets = listOf(-1, 0, 2, 1, 2, 0),
                    fingerNumbers = listOf(0, 0, 2, 1, 3, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "A_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(5, 7, 6, 6, 5, 5),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "A_MAJOR_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "A_ADD9",
            sectionRoot = "A",
            rootId = "A",
            root = "A",
            enharmonicAliases = listOf(),
            rootPitchClass = 9,
            symbol = "Aadd9",
            fullName = "A Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(1, 4, 9, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "A_ADD9_FIRST_POSITION",
                    label = "Open Aadd9",
                    frets = listOf(-1, 0, 2, 4, 2, 0),
                    fingerNumbers = listOf(0, 0, 1, 4, 2, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "A_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(5, 7, 9, 6, 5, 5),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "A_ADD9_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "A_SUS2",
            sectionRoot = "A",
            rootId = "A",
            root = "A",
            enharmonicAliases = listOf(),
            rootPitchClass = 9,
            symbol = "Asus2",
            fullName = "A Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(4, 9, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "A_SUS2_FIRST_POSITION",
                    label = "Open Asus2",
                    frets = listOf(-1, 0, 2, 2, 0, 0),
                    fingerNumbers = listOf(0, 0, 1, 2, 0, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "A_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(5, 7, 9, 9, 5, 5),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "A_SUS2_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "A_SUS4",
            sectionRoot = "A",
            rootId = "A",
            root = "A",
            enharmonicAliases = listOf(),
            rootPitchClass = 9,
            symbol = "Asus4",
            fullName = "A Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(2, 4, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "A_SUS4_FIRST_POSITION",
                    label = "Open Asus4",
                    frets = listOf(-1, 0, 2, 2, 3, 0),
                    fingerNumbers = listOf(0, 0, 1, 2, 3, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "A_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(5, 7, 7, 7, 5, 5),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "A_SUS4_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "BB_MAJOR",
            sectionRoot = "A",
            rootId = "BB",
            root = "Bb",
            enharmonicAliases = listOf("A#"),
            rootPitchClass = 10,
            symbol = "Bb",
            fullName = "Bb Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(2, 5, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "BB_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 1, 3, 3, 3, 1),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "BB_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(6, 8, 8, 7, 6, 6),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "BB_MAJOR_A_FORM"
        ),
        ChordLibraryEntry(
            id = "BB_MINOR",
            sectionRoot = "A",
            rootId = "BB",
            root = "Bb",
            enharmonicAliases = listOf("A#"),
            rootPitchClass = 10,
            symbol = "Bbm",
            fullName = "Bb Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(1, 5, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "BB_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 1, 3, 3, 2, 1),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "BB_MINOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(6, 8, 8, 6, 6, 6),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "BB_MINOR_A_FORM"
        ),
        ChordLibraryEntry(
            id = "BB_DOMINANT_7",
            sectionRoot = "A",
            rootId = "BB",
            root = "Bb",
            enharmonicAliases = listOf("A#"),
            rootPitchClass = 10,
            symbol = "Bb7",
            fullName = "Bb Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(2, 5, 8, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "BB_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 1, 3, 1, 3, 1),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "BB_DOMINANT_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(6, 8, 6, 7, 6, 6),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "BB_DOMINANT_7_A_FORM"
        ),
        ChordLibraryEntry(
            id = "BB_MAJOR_7",
            sectionRoot = "A",
            rootId = "BB",
            root = "Bb",
            enharmonicAliases = listOf("A#"),
            rootPitchClass = 10,
            symbol = "Bbmaj7",
            fullName = "Bb Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(2, 5, 9, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "BB_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 1, 3, 2, 3, 1),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "BB_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(6, 8, 7, 7, 6, 6),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "BB_MAJOR_7_A_FORM"
        ),
        ChordLibraryEntry(
            id = "BB_ADD9",
            sectionRoot = "A",
            rootId = "BB",
            root = "Bb",
            enharmonicAliases = listOf("A#"),
            rootPitchClass = 10,
            symbol = "Bbadd9",
            fullName = "Bb Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(0, 2, 5, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "BB_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 1, 3, 5, 3, 1),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "BB_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(6, 8, 10, 7, 6, 6),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "BB_ADD9_A_FORM"
        ),
        ChordLibraryEntry(
            id = "BB_SUS2",
            sectionRoot = "A",
            rootId = "BB",
            root = "Bb",
            enharmonicAliases = listOf("A#"),
            rootPitchClass = 10,
            symbol = "Bbsus2",
            fullName = "Bb Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(0, 5, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "BB_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 1, 3, 3, 1, 1),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "BB_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(6, 8, 10, 10, 6, 6),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "BB_SUS2_A_FORM"
        ),
        ChordLibraryEntry(
            id = "BB_SUS4",
            sectionRoot = "A",
            rootId = "BB",
            root = "Bb",
            enharmonicAliases = listOf("A#"),
            rootPitchClass = 10,
            symbol = "Bbsus4",
            fullName = "Bb Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(3, 5, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "BB_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 1, 3, 3, 4, 1),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "BB_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(6, 8, 8, 8, 6, 6),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "BB_SUS4_A_FORM"
        ),
        ChordLibraryEntry(
            id = "B_MAJOR",
            sectionRoot = "B",
            rootId = "B",
            root = "B",
            enharmonicAliases = listOf(),
            rootPitchClass = 11,
            symbol = "B",
            fullName = "B Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(3, 6, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "B_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 2, 4, 4, 4, 2),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "B_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(7, 9, 9, 8, 7, 7),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "B_MAJOR_A_FORM"
        ),
        ChordLibraryEntry(
            id = "B_MINOR",
            sectionRoot = "B",
            rootId = "B",
            root = "B",
            enharmonicAliases = listOf(),
            rootPitchClass = 11,
            symbol = "Bm",
            fullName = "B Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(2, 6, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "B_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 2, 4, 4, 3, 2),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "B_MINOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(7, 9, 9, 7, 7, 7),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "B_MINOR_A_FORM"
        ),
        ChordLibraryEntry(
            id = "B_DOMINANT_7",
            sectionRoot = "B",
            rootId = "B",
            root = "B",
            enharmonicAliases = listOf(),
            rootPitchClass = 11,
            symbol = "B7",
            fullName = "B Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(3, 6, 9, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "B_DOMINANT_7_FIRST_POSITION",
                    label = "Open B7",
                    frets = listOf(-1, 2, 1, 2, 0, 2),
                    fingerNumbers = listOf(0, 2, 1, 3, 0, 4),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "B_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 2, 4, 2, 4, 2),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "B_DOMINANT_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(7, 9, 7, 8, 7, 7),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "B_DOMINANT_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "B_MAJOR_7",
            sectionRoot = "B",
            rootId = "B",
            root = "B",
            enharmonicAliases = listOf(),
            rootPitchClass = 11,
            symbol = "Bmaj7",
            fullName = "B Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(3, 6, 10, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "B_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 2, 4, 3, 4, 2),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "B_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(7, 9, 8, 8, 7, 7),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "B_MAJOR_7_A_FORM"
        ),
        ChordLibraryEntry(
            id = "B_ADD9",
            sectionRoot = "B",
            rootId = "B",
            root = "B",
            enharmonicAliases = listOf(),
            rootPitchClass = 11,
            symbol = "Badd9",
            fullName = "B Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(1, 3, 6, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "B_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 2, 4, 6, 4, 2),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "B_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(7, 9, 11, 8, 7, 7),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "B_ADD9_A_FORM"
        ),
        ChordLibraryEntry(
            id = "B_SUS2",
            sectionRoot = "B",
            rootId = "B",
            root = "B",
            enharmonicAliases = listOf(),
            rootPitchClass = 11,
            symbol = "Bsus2",
            fullName = "B Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(1, 6, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "B_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 2, 4, 4, 2, 2),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "B_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(7, 9, 11, 11, 7, 7),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "B_SUS2_A_FORM"
        ),
        ChordLibraryEntry(
            id = "B_SUS4",
            sectionRoot = "B",
            rootId = "B",
            root = "B",
            enharmonicAliases = listOf(),
            rootPitchClass = 11,
            symbol = "Bsus4",
            fullName = "B Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(4, 6, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "B_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 2, 4, 4, 5, 2),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "B_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(7, 9, 9, 9, 7, 7),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "B_SUS4_A_FORM"
        ),
        ChordLibraryEntry(
            id = "C_MAJOR",
            sectionRoot = "C",
            rootId = "C",
            root = "C",
            enharmonicAliases = listOf(),
            rootPitchClass = 0,
            symbol = "C",
            fullName = "C Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(0, 4, 7),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "C_MAJOR_FIRST_POSITION",
                    label = "Open C",
                    frets = listOf(-1, 3, 2, 0, 1, 0),
                    fingerNumbers = listOf(0, 3, 2, 0, 1, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 3, 5, 5, 5, 3),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(8, 10, 10, 9, 8, 8),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "C_MAJOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "C_MINOR",
            sectionRoot = "C",
            rootId = "C",
            root = "C",
            enharmonicAliases = listOf(),
            rootPitchClass = 0,
            symbol = "Cm",
            fullName = "C Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(0, 3, 7),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "C_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 3, 5, 5, 4, 3),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_MINOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(8, 10, 10, 8, 8, 8),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "C_MINOR_A_FORM"
        ),
        ChordLibraryEntry(
            id = "C_DOMINANT_7",
            sectionRoot = "C",
            rootId = "C",
            root = "C",
            enharmonicAliases = listOf(),
            rootPitchClass = 0,
            symbol = "C7",
            fullName = "C Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(0, 4, 7, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "C_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 3, 5, 3, 5, 3),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_DOMINANT_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(8, 10, 8, 9, 8, 8),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "C_DOMINANT_7_A_FORM"
        ),
        ChordLibraryEntry(
            id = "C_MAJOR_7",
            sectionRoot = "C",
            rootId = "C",
            root = "C",
            enharmonicAliases = listOf(),
            rootPitchClass = 0,
            symbol = "Cmaj7",
            fullName = "C Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(0, 4, 7, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "C_MAJOR_7_FIRST_POSITION",
                    label = "Open Cmaj7",
                    frets = listOf(-1, 3, 2, 0, 0, 0),
                    fingerNumbers = listOf(0, 3, 2, 0, 0, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 3, 5, 4, 5, 3),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(8, 10, 9, 9, 8, 8),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "C_MAJOR_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "C_ADD9",
            sectionRoot = "C",
            rootId = "C",
            root = "C",
            enharmonicAliases = listOf(),
            rootPitchClass = 0,
            symbol = "Cadd9",
            fullName = "C Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(0, 2, 4, 7),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "C_ADD9_FIRST_POSITION",
                    label = "Open Cadd9",
                    frets = listOf(-1, 3, 2, 0, 3, 3),
                    fingerNumbers = listOf(0, 3, 2, 0, 4, 4),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 4, lastStringIndex = 5, fingerNumber = 4),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 3, 5, 7, 5, 3),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(8, 10, 12, 9, 8, 8),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "C_ADD9_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "C_SUS2",
            sectionRoot = "C",
            rootId = "C",
            root = "C",
            enharmonicAliases = listOf(),
            rootPitchClass = 0,
            symbol = "Csus2",
            fullName = "C Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(0, 2, 7),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "C_SUS2_FIRST_POSITION",
                    label = "Open Csus2",
                    frets = listOf(-1, 3, 0, 0, 1, 3),
                    fingerNumbers = listOf(0, 3, 0, 0, 1, 4),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 3, 5, 5, 3, 3),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(8, 10, 12, 12, 8, 8),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "C_SUS2_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "C_SUS4",
            sectionRoot = "C",
            rootId = "C",
            root = "C",
            enharmonicAliases = listOf(),
            rootPitchClass = 0,
            symbol = "Csus4",
            fullName = "C Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(0, 5, 7),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "C_SUS4_FIRST_POSITION",
                    label = "Open Csus4",
                    frets = listOf(-1, 3, 3, 0, 1, 1),
                    fingerNumbers = listOf(0, 3, 4, 0, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 4, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 3, 5, 5, 6, 3),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "C_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(8, 10, 10, 10, 8, 8),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "C_SUS4_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "CS_MAJOR",
            sectionRoot = "C",
            rootId = "CS",
            root = "C#",
            enharmonicAliases = listOf("Db"),
            rootPitchClass = 1,
            symbol = "C#",
            fullName = "C# Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(1, 5, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "CS_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 4, 6, 6, 6, 4),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "CS_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(9, 11, 11, 10, 9, 9),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "CS_MAJOR_A_FORM"
        ),
        ChordLibraryEntry(
            id = "CS_MINOR",
            sectionRoot = "C",
            rootId = "CS",
            root = "C#",
            enharmonicAliases = listOf("Db"),
            rootPitchClass = 1,
            symbol = "C#m",
            fullName = "C# Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(1, 4, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "CS_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 4, 6, 6, 5, 4),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "CS_MINOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(9, 11, 11, 9, 9, 9),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "CS_MINOR_A_FORM"
        ),
        ChordLibraryEntry(
            id = "CS_DOMINANT_7",
            sectionRoot = "C",
            rootId = "CS",
            root = "C#",
            enharmonicAliases = listOf("Db"),
            rootPitchClass = 1,
            symbol = "C#7",
            fullName = "C# Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(1, 5, 8, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "CS_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 4, 6, 4, 6, 4),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "CS_DOMINANT_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(9, 11, 9, 10, 9, 9),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "CS_DOMINANT_7_A_FORM"
        ),
        ChordLibraryEntry(
            id = "CS_MAJOR_7",
            sectionRoot = "C",
            rootId = "CS",
            root = "C#",
            enharmonicAliases = listOf("Db"),
            rootPitchClass = 1,
            symbol = "C#maj7",
            fullName = "C# Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(0, 1, 5, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "CS_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 4, 6, 5, 6, 4),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "CS_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(9, 11, 10, 10, 9, 9),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "CS_MAJOR_7_A_FORM"
        ),
        ChordLibraryEntry(
            id = "CS_ADD9",
            sectionRoot = "C",
            rootId = "CS",
            root = "C#",
            enharmonicAliases = listOf("Db"),
            rootPitchClass = 1,
            symbol = "C#add9",
            fullName = "C# Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(1, 3, 5, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "CS_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 4, 6, 8, 6, 4),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "CS_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(9, 11, 13, 10, 9, 9),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "CS_ADD9_A_FORM"
        ),
        ChordLibraryEntry(
            id = "CS_SUS2",
            sectionRoot = "C",
            rootId = "CS",
            root = "C#",
            enharmonicAliases = listOf("Db"),
            rootPitchClass = 1,
            symbol = "C#sus2",
            fullName = "C# Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(1, 3, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "CS_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 4, 6, 6, 4, 4),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "CS_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(9, 11, 13, 13, 9, 9),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "CS_SUS2_A_FORM"
        ),
        ChordLibraryEntry(
            id = "CS_SUS4",
            sectionRoot = "C",
            rootId = "CS",
            root = "C#",
            enharmonicAliases = listOf("Db"),
            rootPitchClass = 1,
            symbol = "C#sus4",
            fullName = "C# Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(1, 6, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "CS_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 4, 6, 6, 7, 4),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "CS_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(9, 11, 11, 11, 9, 9),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "CS_SUS4_A_FORM"
        ),
        ChordLibraryEntry(
            id = "D_MAJOR",
            sectionRoot = "D",
            rootId = "D",
            root = "D",
            enharmonicAliases = listOf(),
            rootPitchClass = 2,
            symbol = "D",
            fullName = "D Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(2, 6, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "D_MAJOR_FIRST_POSITION",
                    label = "Open D",
                    frets = listOf(-1, -1, 0, 2, 3, 2),
                    fingerNumbers = listOf(0, 0, 0, 1, 3, 2),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 5, 7, 7, 7, 5),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(10, 12, 12, 11, 10, 10),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "D_MAJOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "D_MINOR",
            sectionRoot = "D",
            rootId = "D",
            root = "D",
            enharmonicAliases = listOf(),
            rootPitchClass = 2,
            symbol = "Dm",
            fullName = "D Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(2, 5, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "D_MINOR_FIRST_POSITION",
                    label = "Open Dm",
                    frets = listOf(-1, -1, 0, 2, 3, 1),
                    fingerNumbers = listOf(0, 0, 0, 2, 3, 1),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 5, 7, 7, 6, 5),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_MINOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(10, 12, 12, 10, 10, 10),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "D_MINOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "D_DOMINANT_7",
            sectionRoot = "D",
            rootId = "D",
            root = "D",
            enharmonicAliases = listOf(),
            rootPitchClass = 2,
            symbol = "D7",
            fullName = "D Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(0, 2, 6, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "D_DOMINANT_7_FIRST_POSITION",
                    label = "Open D7",
                    frets = listOf(-1, -1, 0, 2, 1, 2),
                    fingerNumbers = listOf(0, 0, 0, 2, 1, 3),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 5, 7, 5, 7, 5),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_DOMINANT_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(10, 12, 10, 11, 10, 10),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "D_DOMINANT_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "D_MAJOR_7",
            sectionRoot = "D",
            rootId = "D",
            root = "D",
            enharmonicAliases = listOf(),
            rootPitchClass = 2,
            symbol = "Dmaj7",
            fullName = "D Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(1, 2, 6, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "D_MAJOR_7_FIRST_POSITION",
                    label = "Open Dmaj7 (partial barre)",
                    frets = listOf(-1, -1, 0, 2, 2, 2),
                    fingerNumbers = listOf(0, 0, 0, 1, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 3, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 5, 7, 6, 7, 5),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(10, 12, 11, 11, 10, 10),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "D_MAJOR_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "D_ADD9",
            sectionRoot = "D",
            rootId = "D",
            root = "D",
            enharmonicAliases = listOf(),
            rootPitchClass = 2,
            symbol = "Dadd9",
            fullName = "D Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(2, 4, 6, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "D_ADD9_FIRST_POSITION",
                    label = "Open Dadd9",
                    frets = listOf(-1, -1, 4, 2, 3, 0),
                    fingerNumbers = listOf(0, 0, 3, 1, 2, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 5, 7, 9, 7, 5),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(10, 12, 14, 11, 10, 10),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "D_ADD9_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "D_SUS2",
            sectionRoot = "D",
            rootId = "D",
            root = "D",
            enharmonicAliases = listOf(),
            rootPitchClass = 2,
            symbol = "Dsus2",
            fullName = "D Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(2, 4, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "D_SUS2_FIRST_POSITION",
                    label = "Open Dsus2",
                    frets = listOf(-1, -1, 0, 2, 3, 0),
                    fingerNumbers = listOf(0, 0, 0, 1, 3, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 5, 7, 7, 5, 5),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(10, 12, 14, 14, 10, 10),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "D_SUS2_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "D_SUS4",
            sectionRoot = "D",
            rootId = "D",
            root = "D",
            enharmonicAliases = listOf(),
            rootPitchClass = 2,
            symbol = "Dsus4",
            fullName = "D Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(2, 7, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "D_SUS4_FIRST_POSITION",
                    label = "Open Dsus4",
                    frets = listOf(-1, -1, 0, 2, 3, 3),
                    fingerNumbers = listOf(0, 0, 0, 1, 2, 3),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 5, 7, 7, 8, 5),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 5,
                    barres = listOf(
                        ChordBarre(fret = 5, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "D_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(10, 12, 12, 12, 10, 10),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "D_SUS4_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "EB_MAJOR",
            sectionRoot = "D",
            rootId = "EB",
            root = "Eb",
            enharmonicAliases = listOf("D#"),
            rootPitchClass = 3,
            symbol = "Eb",
            fullName = "Eb Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(3, 7, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "EB_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 6, 8, 8, 8, 6),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "EB_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(11, 13, 13, 12, 11, 11),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "EB_MAJOR_A_FORM"
        ),
        ChordLibraryEntry(
            id = "EB_MINOR",
            sectionRoot = "D",
            rootId = "EB",
            root = "Eb",
            enharmonicAliases = listOf("D#"),
            rootPitchClass = 3,
            symbol = "Ebm",
            fullName = "Eb Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(3, 6, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "EB_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 6, 8, 8, 7, 6),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "EB_MINOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(11, 13, 13, 11, 11, 11),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "EB_MINOR_A_FORM"
        ),
        ChordLibraryEntry(
            id = "EB_DOMINANT_7",
            sectionRoot = "D",
            rootId = "EB",
            root = "Eb",
            enharmonicAliases = listOf("D#"),
            rootPitchClass = 3,
            symbol = "Eb7",
            fullName = "Eb Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(1, 3, 7, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "EB_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 6, 8, 6, 8, 6),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "EB_DOMINANT_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(11, 13, 11, 12, 11, 11),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "EB_DOMINANT_7_A_FORM"
        ),
        ChordLibraryEntry(
            id = "EB_MAJOR_7",
            sectionRoot = "D",
            rootId = "EB",
            root = "Eb",
            enharmonicAliases = listOf("D#"),
            rootPitchClass = 3,
            symbol = "Ebmaj7",
            fullName = "Eb Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(2, 3, 7, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "EB_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 6, 8, 7, 8, 6),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "EB_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(11, 13, 12, 12, 11, 11),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "EB_MAJOR_7_A_FORM"
        ),
        ChordLibraryEntry(
            id = "EB_ADD9",
            sectionRoot = "D",
            rootId = "EB",
            root = "Eb",
            enharmonicAliases = listOf("D#"),
            rootPitchClass = 3,
            symbol = "Ebadd9",
            fullName = "Eb Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(3, 5, 7, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "EB_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 6, 8, 10, 8, 6),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "EB_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(11, 13, 15, 12, 11, 11),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "EB_ADD9_A_FORM"
        ),
        ChordLibraryEntry(
            id = "EB_SUS2",
            sectionRoot = "D",
            rootId = "EB",
            root = "Eb",
            enharmonicAliases = listOf("D#"),
            rootPitchClass = 3,
            symbol = "Ebsus2",
            fullName = "Eb Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(3, 5, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "EB_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 6, 8, 8, 6, 6),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "EB_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(11, 13, 15, 15, 11, 11),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "EB_SUS2_A_FORM"
        ),
        ChordLibraryEntry(
            id = "EB_SUS4",
            sectionRoot = "D",
            rootId = "EB",
            root = "Eb",
            enharmonicAliases = listOf("D#"),
            rootPitchClass = 3,
            symbol = "Ebsus4",
            fullName = "Eb Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(3, 8, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "EB_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 6, 8, 8, 9, 6),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 6,
                    barres = listOf(
                        ChordBarre(fret = 6, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "EB_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(11, 13, 13, 13, 11, 11),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "EB_SUS4_A_FORM"
        ),
        ChordLibraryEntry(
            id = "E_MAJOR",
            sectionRoot = "E",
            rootId = "E",
            root = "E",
            enharmonicAliases = listOf(),
            rootPitchClass = 4,
            symbol = "E",
            fullName = "E Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(4, 8, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "E_MAJOR_FIRST_POSITION",
                    label = "Open E",
                    frets = listOf(0, 2, 2, 1, 0, 0),
                    fingerNumbers = listOf(0, 2, 3, 1, 0, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "E_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 7, 9, 9, 9, 7),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "E_MAJOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "E_MINOR",
            sectionRoot = "E",
            rootId = "E",
            root = "E",
            enharmonicAliases = listOf(),
            rootPitchClass = 4,
            symbol = "Em",
            fullName = "E Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(4, 7, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "E_MINOR_FIRST_POSITION",
                    label = "Open Em",
                    frets = listOf(0, 2, 2, 0, 0, 0),
                    fingerNumbers = listOf(0, 2, 3, 0, 0, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "E_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 7, 9, 9, 8, 7),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "E_MINOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "E_DOMINANT_7",
            sectionRoot = "E",
            rootId = "E",
            root = "E",
            enharmonicAliases = listOf(),
            rootPitchClass = 4,
            symbol = "E7",
            fullName = "E Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(2, 4, 8, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "E_DOMINANT_7_FIRST_POSITION",
                    label = "Open E7",
                    frets = listOf(0, 2, 0, 1, 0, 0),
                    fingerNumbers = listOf(0, 2, 0, 1, 0, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "E_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 7, 9, 7, 9, 7),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "E_DOMINANT_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "E_MAJOR_7",
            sectionRoot = "E",
            rootId = "E",
            root = "E",
            enharmonicAliases = listOf(),
            rootPitchClass = 4,
            symbol = "Emaj7",
            fullName = "E Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(3, 4, 8, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "E_MAJOR_7_FIRST_POSITION",
                    label = "Open Emaj7",
                    frets = listOf(0, 2, 1, 1, 0, 0),
                    fingerNumbers = listOf(0, 3, 1, 2, 0, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "E_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 7, 9, 8, 9, 7),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "E_MAJOR_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "E_ADD9",
            sectionRoot = "E",
            rootId = "E",
            root = "E",
            enharmonicAliases = listOf(),
            rootPitchClass = 4,
            symbol = "Eadd9",
            fullName = "E Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(4, 6, 8, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "E_ADD9_FIRST_POSITION",
                    label = "Open Eadd9",
                    frets = listOf(0, 2, 4, 1, 0, 0),
                    fingerNumbers = listOf(0, 1, 4, 2, 0, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "E_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 7, 9, 11, 9, 7),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "E_ADD9_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "E_SUS2",
            sectionRoot = "E",
            rootId = "E",
            root = "E",
            enharmonicAliases = listOf(),
            rootPitchClass = 4,
            symbol = "Esus2",
            fullName = "E Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(4, 6, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "E_SUS2_FIRST_POSITION",
                    label = "Open Esus2",
                    frets = listOf(0, 2, 4, 4, 0, 0),
                    fingerNumbers = listOf(0, 1, 3, 4, 0, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "E_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 7, 9, 9, 7, 7),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "E_SUS2_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "E_SUS4",
            sectionRoot = "E",
            rootId = "E",
            root = "E",
            enharmonicAliases = listOf(),
            rootPitchClass = 4,
            symbol = "Esus4",
            fullName = "E Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(4, 9, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "E_SUS4_FIRST_POSITION",
                    label = "Open Esus4",
                    frets = listOf(0, 2, 2, 2, 0, 0),
                    fingerNumbers = listOf(0, 1, 2, 3, 0, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "E_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 7, 9, 9, 10, 7),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 7,
                    barres = listOf(
                        ChordBarre(fret = 7, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "E_SUS4_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "F_MAJOR",
            sectionRoot = "F",
            rootId = "F",
            root = "F",
            enharmonicAliases = listOf(),
            rootPitchClass = 5,
            symbol = "F",
            fullName = "F Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(0, 5, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "F_MAJOR_FIRST_POSITION",
                    label = "Small F (partial barre)",
                    frets = listOf(-1, -1, 3, 2, 1, 1),
                    fingerNumbers = listOf(0, 0, 3, 2, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 4, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(1, 3, 3, 2, 1, 1),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 8, 10, 10, 10, 8),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "F_MAJOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "F_MINOR",
            sectionRoot = "F",
            rootId = "F",
            root = "F",
            enharmonicAliases = listOf(),
            rootPitchClass = 5,
            symbol = "Fm",
            fullName = "F Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(0, 5, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "F_MINOR_FIRST_POSITION",
                    label = "F minor E-form barre",
                    frets = listOf(1, 3, 3, 1, 1, 1),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 8, 10, 10, 9, 8),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "F_MINOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "F_DOMINANT_7",
            sectionRoot = "F",
            rootId = "F",
            root = "F",
            enharmonicAliases = listOf(),
            rootPitchClass = 5,
            symbol = "F7",
            fullName = "F Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(0, 3, 5, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "F_DOMINANT_7_FIRST_POSITION",
                    label = "F7 E-form barre",
                    frets = listOf(1, 3, 1, 2, 1, 1),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 8, 10, 8, 10, 8),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "F_DOMINANT_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "F_MAJOR_7",
            sectionRoot = "F",
            rootId = "F",
            root = "F",
            enharmonicAliases = listOf(),
            rootPitchClass = 5,
            symbol = "Fmaj7",
            fullName = "F Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(0, 4, 5, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "F_MAJOR_7_FIRST_POSITION",
                    label = "Open Fmaj7",
                    frets = listOf(-1, -1, 3, 2, 1, 0),
                    fingerNumbers = listOf(0, 0, 3, 2, 1, 0),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(1, 3, 2, 2, 1, 1),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 8, 10, 9, 10, 8),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "F_MAJOR_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "F_ADD9",
            sectionRoot = "F",
            rootId = "F",
            root = "F",
            enharmonicAliases = listOf(),
            rootPitchClass = 5,
            symbol = "Fadd9",
            fullName = "F Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(0, 5, 7, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "F_ADD9_FIRST_POSITION",
                    label = "Open Fadd9",
                    frets = listOf(-1, -1, 3, 2, 1, 3),
                    fingerNumbers = listOf(0, 0, 3, 2, 1, 4),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(1, 3, 5, 2, 1, 1),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 8, 10, 12, 10, 8),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "F_ADD9_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "F_SUS2",
            sectionRoot = "F",
            rootId = "F",
            root = "F",
            enharmonicAliases = listOf(),
            rootPitchClass = 5,
            symbol = "Fsus2",
            fullName = "F Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(0, 5, 7),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "F_SUS2_FIRST_POSITION",
                    label = "Open Fsus2",
                    frets = listOf(-1, -1, 3, 0, 1, 1),
                    fingerNumbers = listOf(0, 0, 3, 0, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 4, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(1, 3, 5, 5, 1, 1),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 8, 10, 10, 8, 8),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "F_SUS2_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "F_SUS4",
            sectionRoot = "F",
            rootId = "F",
            root = "F",
            enharmonicAliases = listOf(),
            rootPitchClass = 5,
            symbol = "Fsus4",
            fullName = "F Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(0, 5, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "F_SUS4_FIRST_POSITION",
                    label = "Open Fsus4",
                    frets = listOf(-1, -1, 3, 3, 1, 1),
                    fingerNumbers = listOf(0, 0, 3, 4, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 4, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(1, 3, 3, 3, 1, 1),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 1,
                    barres = listOf(
                        ChordBarre(fret = 1, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "F_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 8, 10, 10, 11, 8),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 8,
                    barres = listOf(
                        ChordBarre(fret = 8, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "F_SUS4_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "FS_MAJOR",
            sectionRoot = "F",
            rootId = "FS",
            root = "F#",
            enharmonicAliases = listOf("Gb"),
            rootPitchClass = 6,
            symbol = "F#",
            fullName = "F# Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(1, 6, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "FS_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(2, 4, 4, 3, 2, 2),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "FS_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 9, 11, 11, 11, 9),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "FS_MAJOR_E_FORM"
        ),
        ChordLibraryEntry(
            id = "FS_MINOR",
            sectionRoot = "F",
            rootId = "FS",
            root = "F#",
            enharmonicAliases = listOf("Gb"),
            rootPitchClass = 6,
            symbol = "F#m",
            fullName = "F# Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(1, 6, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "FS_MINOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(2, 4, 4, 2, 2, 2),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "FS_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 9, 11, 11, 10, 9),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "FS_MINOR_E_FORM"
        ),
        ChordLibraryEntry(
            id = "FS_DOMINANT_7",
            sectionRoot = "F",
            rootId = "FS",
            root = "F#",
            enharmonicAliases = listOf("Gb"),
            rootPitchClass = 6,
            symbol = "F#7",
            fullName = "F# Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(1, 4, 6, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "FS_DOMINANT_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(2, 4, 2, 3, 2, 2),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "FS_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 9, 11, 9, 11, 9),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "FS_DOMINANT_7_E_FORM"
        ),
        ChordLibraryEntry(
            id = "FS_MAJOR_7",
            sectionRoot = "F",
            rootId = "FS",
            root = "F#",
            enharmonicAliases = listOf("Gb"),
            rootPitchClass = 6,
            symbol = "F#maj7",
            fullName = "F# Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(1, 5, 6, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "FS_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(2, 4, 3, 3, 2, 2),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "FS_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 9, 11, 10, 11, 9),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "FS_MAJOR_7_E_FORM"
        ),
        ChordLibraryEntry(
            id = "FS_ADD9",
            sectionRoot = "F",
            rootId = "FS",
            root = "F#",
            enharmonicAliases = listOf("Gb"),
            rootPitchClass = 6,
            symbol = "F#add9",
            fullName = "F# Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(1, 6, 8, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "FS_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(2, 4, 6, 3, 2, 2),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "FS_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 9, 11, 13, 11, 9),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "FS_ADD9_E_FORM"
        ),
        ChordLibraryEntry(
            id = "FS_SUS2",
            sectionRoot = "F",
            rootId = "FS",
            root = "F#",
            enharmonicAliases = listOf("Gb"),
            rootPitchClass = 6,
            symbol = "F#sus2",
            fullName = "F# Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(1, 6, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "FS_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(2, 4, 6, 6, 2, 2),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "FS_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 9, 11, 11, 9, 9),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "FS_SUS2_E_FORM"
        ),
        ChordLibraryEntry(
            id = "FS_SUS4",
            sectionRoot = "F",
            rootId = "FS",
            root = "F#",
            enharmonicAliases = listOf("Gb"),
            rootPitchClass = 6,
            symbol = "F#sus4",
            fullName = "F# Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(1, 6, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "FS_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(2, 4, 4, 4, 2, 2),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 2,
                    barres = listOf(
                        ChordBarre(fret = 2, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "FS_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 9, 11, 11, 12, 9),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 9,
                    barres = listOf(
                        ChordBarre(fret = 9, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "FS_SUS4_E_FORM"
        ),
        ChordLibraryEntry(
            id = "G_MAJOR",
            sectionRoot = "G",
            rootId = "G",
            root = "G",
            enharmonicAliases = listOf(),
            rootPitchClass = 7,
            symbol = "G",
            fullName = "G Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(2, 7, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "G_MAJOR_FIRST_POSITION",
                    label = "Open G",
                    frets = listOf(3, 2, 0, 0, 0, 3),
                    fingerNumbers = listOf(2, 1, 0, 0, 0, 3),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(3, 5, 5, 4, 3, 3),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 10, 12, 12, 12, 10),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "G_MAJOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "G_MINOR",
            sectionRoot = "G",
            rootId = "G",
            root = "G",
            enharmonicAliases = listOf(),
            rootPitchClass = 7,
            symbol = "Gm",
            fullName = "G Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(2, 7, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "G_MINOR_FIRST_POSITION",
                    label = "G minor E-form barre",
                    frets = listOf(3, 5, 5, 3, 3, 3),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 10, 12, 12, 11, 10),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "G_MINOR_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "G_DOMINANT_7",
            sectionRoot = "G",
            rootId = "G",
            root = "G",
            enharmonicAliases = listOf(),
            rootPitchClass = 7,
            symbol = "G7",
            fullName = "G Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(2, 5, 7, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "G_DOMINANT_7_FIRST_POSITION",
                    label = "Open G7",
                    frets = listOf(3, 2, 0, 0, 0, 1),
                    fingerNumbers = listOf(3, 2, 0, 0, 0, 1),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_DOMINANT_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(3, 5, 3, 4, 3, 3),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 10, 12, 10, 12, 10),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "G_DOMINANT_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "G_MAJOR_7",
            sectionRoot = "G",
            rootId = "G",
            root = "G",
            enharmonicAliases = listOf(),
            rootPitchClass = 7,
            symbol = "Gmaj7",
            fullName = "G Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(2, 6, 7, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "G_MAJOR_7_FIRST_POSITION",
                    label = "Open Gmaj7",
                    frets = listOf(3, 2, 0, 0, 0, 2),
                    fingerNumbers = listOf(3, 2, 0, 0, 0, 1),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(3, 5, 4, 4, 3, 3),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 10, 12, 11, 12, 10),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "G_MAJOR_7_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "G_ADD9",
            sectionRoot = "G",
            rootId = "G",
            root = "G",
            enharmonicAliases = listOf(),
            rootPitchClass = 7,
            symbol = "Gadd9",
            fullName = "G Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(2, 7, 9, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "G_ADD9_FIRST_POSITION",
                    label = "Open Gadd9",
                    frets = listOf(3, 0, 0, 2, 0, 3),
                    fingerNumbers = listOf(2, 0, 0, 1, 0, 3),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(3, 5, 7, 4, 3, 3),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 10, 12, 14, 12, 10),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "G_ADD9_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "G_SUS2",
            sectionRoot = "G",
            rootId = "G",
            root = "G",
            enharmonicAliases = listOf(),
            rootPitchClass = 7,
            symbol = "Gsus2",
            fullName = "G Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(2, 7, 9),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "G_SUS2_FIRST_POSITION",
                    label = "Open Gsus2",
                    frets = listOf(3, 0, 0, 0, 3, 3),
                    fingerNumbers = listOf(2, 0, 0, 0, 3, 4),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(3, 5, 7, 7, 3, 3),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 10, 12, 12, 10, 10),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "G_SUS2_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "G_SUS4",
            sectionRoot = "G",
            rootId = "G",
            root = "G",
            enharmonicAliases = listOf(),
            rootPitchClass = 7,
            symbol = "Gsus4",
            fullName = "G Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(0, 2, 7),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "G_SUS4_FIRST_POSITION",
                    label = "Open Gsus4",
                    frets = listOf(3, 3, 0, 0, 1, 3),
                    fingerNumbers = listOf(2, 3, 0, 0, 1, 4),
                    baseFret = 1,
                    barres = listOf(
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(3, 5, 5, 5, 3, 3),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 3,
                    barres = listOf(
                        ChordBarre(fret = 3, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "G_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 10, 12, 12, 13, 10),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 10,
                    barres = listOf(
                        ChordBarre(fret = 10, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 3,
                    shapeCounterLabel = "Bentuk 3 dari 3",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "G_SUS4_FIRST_POSITION"
        ),
        ChordLibraryEntry(
            id = "AB_MAJOR",
            sectionRoot = "G",
            rootId = "AB",
            root = "Ab",
            enharmonicAliases = listOf("G#"),
            rootPitchClass = 8,
            symbol = "Ab",
            fullName = "Ab Major",
            qualityId = "MAJOR",
            qualityName = "Major",
            formula = "1–3–5",
            intervalLabels = listOf("1", "3", "5"),
            intervalSemitones = listOf(0, 4, 7),
            chordTonePitchClasses = listOf(0, 3, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "AB_MAJOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(4, 6, 6, 5, 4, 4),
                    fingerNumbers = listOf(1, 3, 4, 2, 1, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "AB_MAJOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 11, 13, 13, 13, 11),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "AB_MAJOR_E_FORM"
        ),
        ChordLibraryEntry(
            id = "AB_MINOR",
            sectionRoot = "G",
            rootId = "AB",
            root = "Ab",
            enharmonicAliases = listOf("G#"),
            rootPitchClass = 8,
            symbol = "Abm",
            fullName = "Ab Minor",
            qualityId = "MINOR",
            qualityName = "Minor",
            formula = "1–♭3–5",
            intervalLabels = listOf("1", "\u266d3", "5"),
            intervalSemitones = listOf(0, 3, 7),
            chordTonePitchClasses = listOf(3, 8, 11),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "AB_MINOR_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(4, 6, 6, 4, 4, 4),
                    fingerNumbers = listOf(1, 3, 4, 1, 1, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "AB_MINOR_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 11, 13, 13, 12, 11),
                    fingerNumbers = listOf(0, 1, 3, 4, 2, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "AB_MINOR_E_FORM"
        ),
        ChordLibraryEntry(
            id = "AB_DOMINANT_7",
            sectionRoot = "G",
            rootId = "AB",
            root = "Ab",
            enharmonicAliases = listOf("G#"),
            rootPitchClass = 8,
            symbol = "Ab7",
            fullName = "Ab Dominant 7",
            qualityId = "DOMINANT_7",
            qualityName = "Dominant 7",
            formula = "1–3–5–♭7",
            intervalLabels = listOf("1", "3", "5", "\u266d7"),
            intervalSemitones = listOf(0, 4, 7, 10),
            chordTonePitchClasses = listOf(0, 3, 6, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "AB_DOMINANT_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(4, 6, 4, 5, 4, 4),
                    fingerNumbers = listOf(1, 3, 1, 2, 1, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "AB_DOMINANT_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 11, 13, 11, 13, 11),
                    fingerNumbers = listOf(0, 1, 3, 1, 4, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "AB_DOMINANT_7_E_FORM"
        ),
        ChordLibraryEntry(
            id = "AB_MAJOR_7",
            sectionRoot = "G",
            rootId = "AB",
            root = "Ab",
            enharmonicAliases = listOf("G#"),
            rootPitchClass = 8,
            symbol = "Abmaj7",
            fullName = "Ab Major 7",
            qualityId = "MAJOR_7",
            qualityName = "Major 7",
            formula = "1–3–5–7",
            intervalLabels = listOf("1", "3", "5", "7"),
            intervalSemitones = listOf(0, 4, 7, 11),
            chordTonePitchClasses = listOf(0, 3, 7, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "AB_MAJOR_7_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(4, 6, 5, 5, 4, 4),
                    fingerNumbers = listOf(1, 3, 2, 4, 1, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "AB_MAJOR_7_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 11, 13, 12, 13, 11),
                    fingerNumbers = listOf(0, 1, 3, 2, 4, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "AB_MAJOR_7_E_FORM"
        ),
        ChordLibraryEntry(
            id = "AB_ADD9",
            sectionRoot = "G",
            rootId = "AB",
            root = "Ab",
            enharmonicAliases = listOf("G#"),
            rootPitchClass = 8,
            symbol = "Abadd9",
            fullName = "Ab Add9",
            qualityId = "ADD9",
            qualityName = "Add9",
            formula = "1–3–5–9",
            intervalLabels = listOf("1", "3", "5", "9"),
            intervalSemitones = listOf(0, 4, 7, 14),
            chordTonePitchClasses = listOf(0, 3, 8, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "AB_ADD9_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(4, 6, 8, 5, 4, 4),
                    fingerNumbers = listOf(1, 2, 4, 3, 1, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "AB_ADD9_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 11, 13, 15, 13, 11),
                    fingerNumbers = listOf(0, 1, 2, 4, 3, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "AB_ADD9_E_FORM"
        ),
        ChordLibraryEntry(
            id = "AB_SUS2",
            sectionRoot = "G",
            rootId = "AB",
            root = "Ab",
            enharmonicAliases = listOf("G#"),
            rootPitchClass = 8,
            symbol = "Absus2",
            fullName = "Ab Sus2",
            qualityId = "SUS2",
            qualityName = "Sus2",
            formula = "1–2–5",
            intervalLabels = listOf("1", "2", "5"),
            intervalSemitones = listOf(0, 2, 7),
            chordTonePitchClasses = listOf(3, 8, 10),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "AB_SUS2_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(4, 6, 8, 8, 4, 4),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "AB_SUS2_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 11, 13, 13, 11, 11),
                    fingerNumbers = listOf(0, 1, 3, 4, 1, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "AB_SUS2_E_FORM"
        ),
        ChordLibraryEntry(
            id = "AB_SUS4",
            sectionRoot = "G",
            rootId = "AB",
            root = "Ab",
            enharmonicAliases = listOf("G#"),
            rootPitchClass = 8,
            symbol = "Absus4",
            fullName = "Ab Sus4",
            qualityId = "SUS4",
            qualityName = "Sus4",
            formula = "1–4–5",
            intervalLabels = listOf("1", "4", "5"),
            intervalSemitones = listOf(0, 5, 7),
            chordTonePitchClasses = listOf(1, 3, 8),
            voicings = listOf(
                ChordLibraryVoicing(
                    id = "AB_SUS4_E_FORM",
                    label = "E-string root shape",
                    frets = listOf(4, 6, 6, 6, 4, 4),
                    fingerNumbers = listOf(1, 2, 3, 4, 1, 1),
                    baseFret = 4,
                    barres = listOf(
                        ChordBarre(fret = 4, firstStringIndex = 0, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 1,
                    shapeCounterLabel = "Bentuk 1 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
                ChordLibraryVoicing(
                    id = "AB_SUS4_A_FORM",
                    label = "A-string root shape",
                    frets = listOf(-1, 11, 13, 13, 14, 11),
                    fingerNumbers = listOf(0, 1, 2, 3, 4, 1),
                    baseFret = 11,
                    barres = listOf(
                        ChordBarre(fret = 11, firstStringIndex = 1, lastStringIndex = 5, fingerNumber = 1),
                    ),
                    displayOrder = 2,
                    shapeCounterLabel = "Bentuk 2 dari 2",
                    physicalPlayTest = "PENDING",
                    fingerPlacementReview = "REVIEW_REQUIRED"
                ),
            ),
            defaultVoicingId = "AB_SUS4_E_FORM"
        ),
    )

    fun getEntriesForSection(sectionRoot: String): List<ChordLibraryEntry> {
        return ENTRIES.filter { it.sectionRoot.equals(sectionRoot, ignoreCase = true) }
    }

    fun getEntriesForRoot(root: String): List<ChordLibraryEntry> {
        return ENTRIES.filter { entry ->
            entry.root.equals(root, ignoreCase = true) ||
                    entry.enharmonicAliases.any { alias -> alias.equals(root, ignoreCase = true) }
        }
    }

    fun getEntry(root: String, qualityId: String): ChordLibraryEntry? {
        return ENTRIES.firstOrNull { entry ->
            (entry.root.equals(root, ignoreCase = true) || entry.enharmonicAliases.any { alias -> alias.equals(root, ignoreCase = true) }) &&
                    entry.qualityId.equals(qualityId, ignoreCase = true)
        }
    }
}
