
package com.stringly.app.musicchord.model

data class ChordPlacement(
    val chord: String,
    val position: Int
)

data class ChordLine(
    val chords: List<ChordPlacement>,
    val lyric: String,
    val repeatCount: Int = 1
)

data class ChordSection(
    val name: String,
    val lines: List<ChordLine>
)

data class ChordSheet(
    val sections: List<ChordSection>
)

data class Song(
    val id: String,
    val title: String,
    val artist: String,

    // Actual key of the original recording
    val originalKey: String,

    // Guitar tuning, from 6th string to 1st string
    val tuning: String,

    // Recommended capo position.
    // null means the reference arrangement uses no capo.
    val capoFret: Int?,

    // Difficulty using the recommended capo arrangement.
    // If capoFret is null, this represents the no-capo difficulty.
    val difficulty: String,

    val bpm: Int? = null,

    val chordSheet: ChordSheet,

    val guitarTab: String? = null,

    // Difficulty when the recommended capo is removed.
    // Only applicable when capoFret is not null.
    val noCapoDifficulty: String? = null
) {
    val capoLabel: String
        get() = if (capoFret == null || capoFret <= 0) {
            "No Capo"
        } else {
            "Capo $capoFret"
        }

    // Indicates whether the song has a capo alternative.
    val hasCapoOption: Boolean
        get() = capoFret != null && capoFret > 0

    // Returns the difficulty according to the selected capo mode.
    fun getDifficulty(useRecommendedCapo: Boolean): String {
        if (!hasCapoOption) return difficulty

        return if (useRecommendedCapo) {
            difficulty
        } else {
            noCapoDifficulty ?: difficulty
        }
    }
}

data class TransposedSong(
    val song: Song,
    val semitones: Int,
    val transposedKey: String,
    val originalKey: String = song.originalKey,
    val capoLabel: String = song.capoLabel,
    val tuning: String = song.tuning,
    val transposedChordSheet: ChordSheet
)