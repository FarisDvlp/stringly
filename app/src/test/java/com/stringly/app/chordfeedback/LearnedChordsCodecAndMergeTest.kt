package com.stringly.app.chordfeedback

import com.stringly.app.chordfeedback.progress.LearnedChordRecord
import com.stringly.app.chordfeedback.progress.LearnedChordsCache
import com.stringly.app.chordfeedback.progress.LearnedChordsCodec
import com.stringly.app.chordfeedback.progress.LearnedChordsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearnedChordsCodecAndMergeTest {

    private class InMemoryCache : LearnedChordsCache {
        private val store = mutableMapOf<String, Map<String, LearnedChordRecord>>()
        override fun load(uid: String): Map<String, LearnedChordRecord> = store[uid].orEmpty()
        override fun save(uid: String, records: Map<String, LearnedChordRecord>) {
            store[uid] = LinkedHashMap(records)
        }
    }

    @Test
    fun `applyAttempt ignores scores below passing grade 80`() {
        val initial = emptyMap<String, LearnedChordRecord>()
        assertNull(LearnedChordsCodec.applyAttempt(initial, "C_MAJOR", "C", 79, 1000L))
        assertNull(LearnedChordsCodec.applyAttempt(initial, "C_MAJOR", "C", 0, 1000L))
    }

    @Test
    fun `applyAttempt stores passing score and keeps max bestScore on subsequent attempts`() {
        val afterPass = LearnedChordsCodec.applyAttempt(emptyMap(), "C_MAJOR", "C", 82, 1000L)!!
        assertEquals(82, afterPass["C_MAJOR"]?.bestScore)
        assertEquals(1000L, afterPass["C_MAJOR"]?.learnedAtMillis)

        // Higher score updates bestScore and timestamp
        val afterHigher = LearnedChordsCodec.applyAttempt(afterPass, "C_MAJOR", "C", 95, 2000L)!!
        assertEquals(95, afterHigher["C_MAJOR"]?.bestScore)
        assertEquals(2000L, afterHigher["C_MAJOR"]?.learnedAtMillis)

        // Lower passing score preserves previous bestScore
        val afterLowerPass = LearnedChordsCodec.applyAttempt(afterHigher, "C_MAJOR", "C", 84, 3000L)!!
        assertEquals(95, afterLowerPass["C_MAJOR"]?.bestScore)
        assertEquals(2000L, afterLowerPass["C_MAJOR"]?.learnedAtMillis)
    }

    @Test
    fun `firestore map round-trip preserves records and filters invalid entries`() {
        val input = mapOf(
            "A_MAJOR" to LearnedChordRecord("A_MAJOR", "A", 91, 1700000001000L),
            "G_MAJOR" to LearnedChordRecord("G_MAJOR", "G", 85, 1700000002000L)
        )
        val firestoreMap = LearnedChordsCodec.toFirestoreMap(input)
        val decoded = LearnedChordsCodec.fromFirestoreMap(firestoreMap)
        assertEquals(input, decoded)

        // Below-80 entry in malformed remote data should be ignored
        val malformed = mapOf(
            "D_MAJOR" to mapOf("chordId" to "D_MAJOR", "chordSymbol" to "D", "bestScore" to 60, "learnedAtMillis" to 100L)
        )
        assertTrue(LearnedChordsCodec.fromFirestoreMap(malformed).isEmpty())
    }

    @Test
    fun `merge takes union of chords and keeps highest bestScore`() {
        val local = mapOf(
            "A_MAJOR" to LearnedChordRecord("A_MAJOR", "A", 92, 2000L),
            "C_MAJOR" to LearnedChordRecord("C_MAJOR", "C", 84, 1500L)
        )
        val remote = mapOf(
            "A_MAJOR" to LearnedChordRecord("A_MAJOR", "A", 86, 1000L),
            "G_MAJOR" to LearnedChordRecord("G_MAJOR", "G", 90, 2500L)
        )
        val merged = LearnedChordsCodec.merge(local, remote)
        assertEquals(setOf("A_MAJOR", "C_MAJOR", "G_MAJOR"), merged.keys)
        assertEquals(92, merged["A_MAJOR"]?.bestScore)
        assertEquals(2000L, merged["A_MAJOR"]?.learnedAtMillis)
        assertEquals(84, merged["C_MAJOR"]?.bestScore)
        assertEquals(90, merged["G_MAJOR"]?.bestScore)

        // When remote has a newer timestamp but lower score, keep the higher score's timestamp
        val localHigh = mapOf("D_MAJOR" to LearnedChordRecord("D_MAJOR", "D", 95, 2000L))
        val remoteLowNewer = mapOf("D_MAJOR" to LearnedChordRecord("D_MAJOR", "D", 85, 5000L))
        val mergedTimestamp = LearnedChordsCodec.merge(localHigh, remoteLowNewer)
        assertEquals(95, mergedTimestamp["D_MAJOR"]?.bestScore)
        assertEquals(2000L, mergedTimestamp["D_MAJOR"]?.learnedAtMillis)
    }

    @Test
    fun `repository isolates per-user local caches across account switches`() {
        val cache = InMemoryCache()
        val repo = LearnedChordsRepository(cache = cache, firestoreProvider = { null })

        repo.setActiveUser("user_a")
        assertTrue(repo.recordChordAttempt("A_MAJOR", "A", 88, 1000L))
        assertFalse(repo.recordChordAttempt("B_MAJOR", "B", 72, 1000L))
        assertTrue(repo.isChordLearned("A_MAJOR"))
        assertFalse(repo.isChordLearned("B_MAJOR"))

        // Switch to user_b -> should not see user_a's chords
        repo.setActiveUser("user_b")
        assertFalse(repo.isChordLearned("A_MAJOR"))
        assertTrue(repo.recordChordAttempt("G_MAJOR", "G", 94, 2000L))
        assertTrue(repo.isChordLearned("G_MAJOR"))

        // Switch back to user_a -> restores user_a's cached chords
        repo.setActiveUser("user_a")
        assertTrue(repo.isChordLearned("A_MAJOR"))
        assertFalse(repo.isChordLearned("G_MAJOR"))
        assertEquals(88, repo.getBestScore("A_MAJOR"))

        // Sign out -> clears active in-memory state
        repo.setActiveUser(null)
        assertTrue(repo.learnedChords.value.isEmpty())
    }
}
