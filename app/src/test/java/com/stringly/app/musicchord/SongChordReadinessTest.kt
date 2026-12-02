package com.stringly.app.musicchord

import com.stringly.app.musicchord.model.ChordLine
import com.stringly.app.musicchord.model.ChordPlacement
import com.stringly.app.musicchord.model.ChordSection
import com.stringly.app.musicchord.model.ChordSheet
import com.stringly.app.musicchord.model.Song
import com.stringly.app.musicchord.readiness.SongChordReadiness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SongChordReadinessTest {

    private fun makeSong(id: String, title: String, chords: List<String>): Song {
        val placements = chords.mapIndexed { idx, c -> ChordPlacement(chord = c, position = idx * 4) }
        return Song(
            id = id,
            title = title,
            artist = "Test Artist",
            originalKey = "C",
            tuning = "E A D G B E",
            capoFret = null,
            difficulty = "Easy",
            chordSheet = ChordSheet(
                sections = listOf(
                    ChordSection(
                        name = "Verse",
                        lines = listOf(ChordLine(chords = placements, lyric = "Test lyric"))
                    )
                )
            )
        )
    }

    @Test
    fun `normalizeSongChordSymbol strips trailing asterisk but preserves minor and slash chords`() {
        assertEquals("A", SongChordReadiness.normalizeSongChordSymbol("A*"))
        assertEquals("A", SongChordReadiness.normalizeSongChordSymbol(" A** "))
        assertEquals("Am", SongChordReadiness.normalizeSongChordSymbol("Am"))
        assertEquals("D/F#", SongChordReadiness.normalizeSongChordSymbol("D/F#"))
    }

    @Test
    fun `evaluateReadiness computes learned count missing chords and badge label accurately`() {
        // Wonderwall-like chords: A, C, D, Em, G
        val song = makeSong("song_w", "Wonderwall", listOf("Em", "G", "D", "A", "C", "G"))
        val readiness = SongChordReadiness.evaluateReadiness(song, setOf("A", "C", "D", "G"))

        assertEquals(5, readiness.totalChords)
        assertEquals(4, readiness.learnedCount)
        assertEquals(listOf("Em"), readiness.missingChords)
        assertFalse(readiness.canPlay)
        assertTrue(readiness.isAlmostReady)
        assertEquals("4/5 chords learned", readiness.badgeLabel)
    }

    @Test
    fun `canPlay is true when all unique song chords are learned`() {
        val song = makeSong("song_maj", "Major Jam", listOf("G", "C", "D", "G", "D*"))
        val readiness = SongChordReadiness.evaluateReadiness(song, setOf("G", "C", "D"))

        assertEquals(3, readiness.totalChords)
        assertEquals(3, readiness.learnedCount)
        assertTrue(readiness.canPlay)
        assertFalse(readiness.isAlmostReady)
        assertTrue(readiness.missingChords.isEmpty())
        assertEquals("3/3 chords learned", readiness.badgeLabel)
    }

    @Test
    fun `sortAlmostReady ranks highest readiness ratio and fewest missing chords first`() {
        val songAlmost = makeSong("1", "Wonderwall", listOf("A", "C", "D", "G", "Em")) // 4/5 = 0.80
        val songMid = makeSong("2", "Akad", listOf("A", "C", "D", "E", "G", "Am", "Bm", "Dm", "Em")) // 5/9 = 0.55
        val songLow = makeSong("3", "Minor Heavy", listOf("Am", "Bm", "Em", "G")) // 1/4 = 0.25

        val learned = setOf("A", "B", "C", "D", "E", "F", "G")
        val unsorted = listOf(songLow, songMid, songAlmost).map {
            it to SongChordReadiness.evaluateReadiness(it, learned)
        }

        val sorted = SongChordReadiness.sortAlmostReady(unsorted)
        assertEquals(listOf("Wonderwall", "Akad", "Minor Heavy"), sorted.map { it.first.title })
    }

    @Test
    fun `song with zero chords is not marked canPlay`() {
        val emptySong = makeSong("empty", "Instrumental", emptyList())
        val readiness = SongChordReadiness.evaluateReadiness(emptySong, setOf("A", "C"))
        assertEquals(0, readiness.totalChords)
        assertFalse(readiness.canPlay)
        assertEquals("0/0 chords learned", readiness.badgeLabel)
    }
}
