package com.stringly.app.chordfeedback

import com.stringly.app.chordfeedback.model.ChordDefinitions
import com.stringly.app.chordfeedback.model.ChordFeedbackStatus
import org.junit.Assert.*
import org.junit.Test

class ChordStage1Test {

    @Test
    fun testSevenMajorChordDefinitionsAndVoicings() {
        val chords = ChordDefinitions.SEVEN_MAJOR_CHORDS
        assertEquals(7, chords.size)

        // 1. A Major (x02220)
        val aMajor = ChordDefinitions.A_MAJOR
        assertEquals("A", aMajor.rootNote)
        assertEquals("A Major", aMajor.fullName)
        assertEquals(listOf(9, 1, 4), aMajor.triadPitchClasses) // A, C#, E
        assertEquals("x02220", aMajor.voicing.fingeringString)
        assertEquals(listOf(-1, 0, 2, 2, 2, 0), aMajor.voicing.frets)
        assertTrue(aMajor.voicing.stringNotes[0].isMuted) // 6th string muted
        assertFalse(aMajor.voicing.stringNotes[1].isMuted) // 5th string open A2

        // 2. B Major (x24442)
        val bMajor = ChordDefinitions.B_MAJOR
        assertEquals("B", bMajor.rootNote)
        assertEquals(listOf(11, 3, 6), bMajor.triadPitchClasses) // B, D#, F#
        assertEquals("x24442", bMajor.voicing.fingeringString)
        assertEquals(listOf(-1, 2, 4, 4, 4, 2), bMajor.voicing.frets)
        assertTrue(bMajor.voicing.stringNotes[0].isMuted)

        // 3. C Major (x32010)
        val cMajor = ChordDefinitions.C_MAJOR
        assertEquals("C", cMajor.rootNote)
        assertEquals(listOf(0, 4, 7), cMajor.triadPitchClasses) // C, E, G
        assertEquals("x32010", cMajor.voicing.fingeringString)
        assertEquals(listOf(-1, 3, 2, 0, 1, 0), cMajor.voicing.frets)
        assertTrue(cMajor.voicing.stringNotes[0].isMuted)

        // 4. D Major (xx0232)
        val dMajor = ChordDefinitions.D_MAJOR
        assertEquals("D", dMajor.rootNote)
        assertEquals(listOf(2, 6, 9), dMajor.triadPitchClasses) // D, F#, A
        assertEquals("xx0232", dMajor.voicing.fingeringString)
        assertEquals(listOf(-1, -1, 0, 2, 3, 2), dMajor.voicing.frets)
        assertTrue(dMajor.voicing.stringNotes[0].isMuted)
        assertTrue(dMajor.voicing.stringNotes[1].isMuted)

        // 5. E Major (022100)
        val eMajor = ChordDefinitions.E_MAJOR
        assertEquals("E", eMajor.rootNote)
        assertEquals(listOf(4, 8, 11), eMajor.triadPitchClasses) // E, G#, B
        assertEquals("022100", eMajor.voicing.fingeringString)
        assertEquals(listOf(0, 2, 2, 1, 0, 0), eMajor.voicing.frets)
        assertFalse(eMajor.voicing.stringNotes[0].isMuted)

        // 6. F Major (133211)
        val fMajor = ChordDefinitions.F_MAJOR
        assertEquals("F", fMajor.rootNote)
        assertEquals(listOf(5, 9, 0), fMajor.triadPitchClasses) // F, A, C
        assertEquals("133211", fMajor.voicing.fingeringString)
        assertEquals(listOf(1, 3, 3, 2, 1, 1), fMajor.voicing.frets)
        assertFalse(fMajor.voicing.stringNotes[0].isMuted)

        // 7. G Major (320003)
        val gMajor = ChordDefinitions.G_MAJOR
        assertEquals("G", gMajor.rootNote)
        assertEquals(listOf(7, 11, 2), gMajor.triadPitchClasses) // G, B, D
        assertEquals("320003", gMajor.voicing.fingeringString)
        assertEquals(listOf(3, 2, 0, 0, 0, 3), gMajor.voicing.frets)
        assertFalse(gMajor.voicing.stringNotes[0].isMuted)
    }

    @Test
    fun testLookupChordByName() {
        assertNotNull(ChordDefinitions.getChordByRoot("A"))
        assertNotNull(ChordDefinitions.getChordByRoot("a major"))
        assertNotNull(ChordDefinitions.getChordByRoot("G Major"))
        assertNull(ChordDefinitions.getChordByRoot("Am"))
        assertNull(ChordDefinitions.getChordByRoot("C7"))
    }

    @Test
    fun testChordFeedbackStatuses() {
        val statuses = ChordFeedbackStatus.values()
        assertTrue(statuses.contains(ChordFeedbackStatus.CORRECT))
        assertTrue(statuses.contains(ChordFeedbackStatus.INCORRECT))
        assertTrue(statuses.contains(ChordFeedbackStatus.UNCLEAR))
        assertTrue(statuses.contains(ChordFeedbackStatus.UNSUPPORTED))
    }
}
