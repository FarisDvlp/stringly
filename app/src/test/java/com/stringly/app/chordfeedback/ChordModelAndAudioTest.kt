package com.stringly.app.chordfeedback

import com.stringly.app.chordfeedback.model.ChordDefinitions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class ChordModelAndAudioTest {

    @Test
    fun `catalog contains exactly seven major chords A through G`() {
        val chords = ChordDefinitions.SEVEN_MAJOR_CHORDS

        assertEquals(7, chords.size)

        assertEquals(
            listOf("A", "B", "C", "D", "E", "F", "G"),
            chords.map { it.rootNote }
        )
    }

    @Test
    fun `all major chords have correct triad pitch classes`() {

        val expectedTriads = mapOf(
            "A" to listOf(9, 1, 4),
            "B" to listOf(11, 3, 6),
            "C" to listOf(0, 4, 7),
            "D" to listOf(2, 6, 9),
            "E" to listOf(4, 8, 11),
            "F" to listOf(5, 9, 0),
            "G" to listOf(7, 11, 2)
        )

        ChordDefinitions.SEVEN_MAJOR_CHORDS.forEach { chord ->

            val expected = expectedTriads.getValue(chord.rootNote)

            assertEquals(
                "Triad tidak sesuai untuk ${chord.fullName}",
                expected,
                chord.triadPitchClasses
            )

            val soundingPitchClasses = chord.voicing.stringNotes
                .filterNot { it.isMuted }
                .map { it.pitchClass }
                .toSet()

            assertEquals(
                "Nada yang dibunyikan tidak sesuai untuk ${chord.fullName}",
                expected.toSet(),
                soundingPitchClasses
            )
        }
    }

    @Test
    fun `all chord voicings have correct fingering and string data`() {

        val expectedFingerings = mapOf(
            "A" to "x02220",
            "B" to "x24442",
            "C" to "x32010",
            "D" to "xx0232",
            "E" to "022100",
            "F" to "133211",
            "G" to "320003"
        )

        ChordDefinitions.SEVEN_MAJOR_CHORDS.forEach { chord ->

            val voicing = chord.voicing

            assertEquals(
                expectedFingerings.getValue(chord.rootNote),
                voicing.fingeringString
            )

            assertEquals(6, voicing.frets.size)
            assertEquals(6, voicing.stringNotes.size)

            val expectedFrets = voicing.fingeringString.map { char ->
                if (char == 'x' || char == 'X') {
                    -1
                } else {
                    char.digitToInt()
                }
            }

            assertEquals(
                "Fret tidak sesuai untuk ${chord.fullName}",
                expectedFrets,
                voicing.frets
            )

            assertEquals(
                (6 downTo 1).toList(),
                voicing.stringNotes.map { it.stringNumber }
            )

            assertEquals(
                voicing.frets.map { it == -1 },
                voicing.stringNotes.map { it.isMuted }
            )
        }
    }

    @Test
    fun `get chord by root name or full name`() {

        assertEquals(
            "A",
            ChordDefinitions.getChordByRoot("A")?.rootNote
        )

        assertEquals(
            "A",
            ChordDefinitions.getChordByRoot("A Major")?.rootNote
        )

        assertEquals(
            "C",
            ChordDefinitions.getChordByRoot("c major")?.rootNote
        )

        assertEquals(
            "G",
            ChordDefinitions.getChordByRoot("G")?.rootNote
        )
    }

    @Test
    fun `unsupported chord qualities are not included`() {

        assertNull(
            ChordDefinitions.getChordByRoot("Am")
        )

        assertNull(
            ChordDefinitions.getChordByRoot("C7")
        )

        assertFalse(
            ChordDefinitions.SEVEN_MAJOR_CHORDS.any {
                it.quality != "Major"
            }
        )
    }

    @Test
    fun `all chords have correctly assigned audio asset paths`() {

        val expectedPaths = listOf(
            "audio/chord_feedback/guitar_chord_A_major.wav",
            "audio/chord_feedback/guitar_chord_B_major.wav",
            "audio/chord_feedback/guitar_chord_C_major.wav",
            "audio/chord_feedback/guitar_chord_D_major.wav",
            "audio/chord_feedback/guitar_chord_E_major.wav",
            "audio/chord_feedback/guitar_chord_F_major.wav",
            "audio/chord_feedback/guitar_chord_G_major.wav"
        )

        val actualPaths = ChordDefinitions.SEVEN_MAJOR_CHORDS
            .map { it.audioAssetPath }

        assertEquals(expectedPaths, actualPaths)

        assertTrue(actualPaths.all { it.endsWith(".wav") })
    }

    @Test
    fun allChordNoteFrequenciesMatchTheirPitchClassesAndOctaves() {
        val chordRoots = listOf("A", "B", "C", "D", "E", "F", "G")

        chordRoots.forEach { root ->
            val chord = ChordDefinitions.getChordByRoot(root)

            assertNotNull("Chord $root should exist", chord)

            chord!!.voicing.stringNotes
                .filter { !it.isMuted }
                .forEach { note ->

                    val midiNote =
                        (note.octave + 1) * 12 + note.pitchClass

                    val expectedFrequency =
                        440.0 * 2.0.pow((midiNote - 69) / 12.0)

                    assertEquals(
                        "Frequency mismatch in ${chord.fullName}, " +
                                "string ${note.stringNumber}",
                        expectedFrequency.toFloat(),
                        note.frequency,
                        0.5f
                    )
                }
        }
    }
}
