
package com.stringly.app.musicchord.transpose

import com.stringly.app.musicchord.model.*
import java.util.Locale

object ChordTransposer {

    private val sharpScale = arrayOf(
        "C", "C#", "D", "D#", "E", "F",
        "F#", "G", "G#", "A", "A#", "B"
    )

    private val flatScale = arrayOf(
        "C", "Db", "D", "Eb", "E", "F",
        "Gb", "G", "Ab", "A", "Bb", "B"
    )

    private val noteToSemitone = mapOf(
        "C" to 0,
        "C#" to 1, "DB" to 1,
        "D" to 2,
        "D#" to 3, "EB" to 3,
        "E" to 4,
        "F" to 5,
        "F#" to 6, "GB" to 6,
        "G" to 7,
        "G#" to 8, "AB" to 8,
        "A" to 9,
        "A#" to 10, "BB" to 10,
        "B" to 11
    )

    // Transpose a single note or root note while preserving its suffix.
    fun transposeSingleNote(
        noteStr: String,
        semitones: Int,
        preferFlats: Boolean? = null
    ): String {

        if (noteStr.isEmpty() || semitones == 0) return noteStr

        val (rootNote, suffix) = parseNoteAndSuffix(noteStr)
            ?: return noteStr

        val currentSemitone =
            noteToSemitone[rootNote.uppercase(Locale.US)]
                ?: return noteStr

        val newSemitone =
            ((currentSemitone + semitones) % 12 + 12) % 12

        val isFlatNote =
            rootNote.length > 1 &&
                    (rootNote[1] == 'b' || rootNote[1] == 'B')

        val useFlats = preferFlats ?: isFlatNote
        val scale = if (useFlats) flatScale else sharpScale

        return "${scale[newSemitone]}$suffix"
    }

    // Transpose chord root and bass note for slash chords.
    fun transposeChord(
        chord: String,
        semitones: Int,
        preferFlats: Boolean? = null
    ): String {

        if (chord.isBlank() || semitones == 0) return chord

        if (chord.contains("/")) {
            val parts = chord.split("/")

            if (parts.size == 2) {
                val transposedRoot = transposeSingleNote(
                    parts[0],
                    semitones,
                    preferFlats
                )

                val transposedBass = transposeSingleNote(
                    parts[1],
                    semitones,
                    preferFlats
                )

                return "$transposedRoot/$transposedBass"
            }
        }

        return transposeSingleNote(
            chord,
            semitones,
            preferFlats
        )
    }

    // Transpose all chords in a chord sheet.
    fun transposeChordSheet(
        chordSheet: ChordSheet,
        semitones: Int,
        preferFlats: Boolean? = null
    ): ChordSheet {

        if (semitones == 0) return chordSheet

        val newSections = chordSheet.sections.map { section ->

            val newLines = section.lines.map { line ->

                val newPlacements = line.chords.map { placement ->
                    placement.copy(
                        chord = transposeChord(
                            placement.chord,
                            semitones,
                            preferFlats
                        )
                    )
                }

                line.copy(chords = newPlacements)
            }

            section.copy(lines = newLines)
        }

        return ChordSheet(newSections)
    }

    // Create a transposed song with capo selection support.
    //
    // useRecommendedCapo = true:
    // Keep the chord shapes stored in the database.
    //
    // useRecommendedCapo = false:
    // Remove the reference capo and shift chord shapes upward
    // by the reference capo fret.
    //
    // Manual transpose affects both the chord sheet and actual key.
    fun transposeSong(
        song: Song,
        semitones: Int,
        preferFlats: Boolean? = null,
        useRecommendedCapo: Boolean = true
    ): TransposedSong {

        val referenceCapo = song.capoFret ?: 0

        val capoAdjustment = if (
            !useRecommendedCapo && referenceCapo > 0
        ) {
            referenceCapo
        } else {
            0
        }

        // Total adjustment applied to displayed chord shapes.
        val effectiveChordShift = semitones + capoAdjustment

        // Actual musical key changes only with manual transpose.
        val transposedKey = transposeSingleNote(
            song.originalKey,
            semitones,
            preferFlats
        )

        val transposedSheet = transposeChordSheet(
            song.chordSheet,
            effectiveChordShift,
            preferFlats
        )

        val activeCapoLabel =
            if (referenceCapo > 0 && useRecommendedCapo) {
                "Capo $referenceCapo"
            } else {
                "No Capo"
            }

        return TransposedSong(
            song = song,
            semitones = semitones,
            transposedKey = transposedKey,
            originalKey = song.originalKey,
            capoLabel = activeCapoLabel,
            tuning = song.tuning,
            transposedChordSheet = transposedSheet
        )
    }

    private fun parseNoteAndSuffix(
        chord: String
    ): Pair<String, String>? {

        if (chord.isEmpty()) return null

        // Check two-character roots first (C#, Db, F#, etc.).
        if (chord.length >= 2) {
            val candidate2 = chord.substring(0, 2)

            if (
                noteToSemitone.containsKey(
                    candidate2.uppercase(Locale.US)
                )
            ) {
                return Pair(candidate2, chord.substring(2))
            }
        }

        // Check one-character roots (C, D, E, etc.).
        val candidate1 = chord.substring(0, 1)

        if (
            noteToSemitone.containsKey(
                candidate1.uppercase(Locale.US)
            )
        ) {
            return Pair(candidate1, chord.substring(1))
        }

        return null
    }
}
