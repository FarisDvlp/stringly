package com.stringly.app.musicchord.readiness

import com.stringly.app.musicchord.model.Song

data class SongReadiness(
    val totalChords: Int,
    val learnedCount: Int,
    val learnedChords: List<String>,
    val missingChords: List<String>
) {
    val canPlay: Boolean
        get() = totalChords > 0 && learnedCount == totalChords

    val isAlmostReady: Boolean
        get() = !canPlay && learnedCount > 0

    val readinessRatio: Float
        get() = if (totalChords == 0) 0f else learnedCount.toFloat() / totalChords.toFloat()

    val badgeLabel: String
        get() = "$learnedCount/$totalChords chords learned"
}

object SongChordReadiness {

    /**
     * Normalizes raw chord symbols from songs.json (e.g., strips trailing '*' rhythm markers
     * like "A*" -> "A") while preserving chord quality and slash bass notes ("Am", "D/F#").
     */
    fun normalizeSongChordSymbol(rawChord: String): String {
        return rawChord.trim().trimEnd('*').trim()
    }

    fun extractUniqueSongChords(song: Song): List<String> {
        val seen = LinkedHashSet<String>()
        song.chordSheet.sections.forEach { section ->
            section.lines.forEach { line ->
                line.chords.forEach { placement ->
                    val normalized = normalizeSongChordSymbol(placement.chord)
                    if (normalized.isNotEmpty()) {
                        seen.add(normalized)
                    }
                }
            }
        }
        return seen.toList()
    }

    fun evaluateReadiness(
        song: Song,
        learnedChordSymbols: Set<String>
    ): SongReadiness {
        val normalizedLearned = learnedChordSymbols
            .map { normalizeSongChordSymbol(it) }
            .filter { it.isNotEmpty() }
            .toSet()

        val uniqueChords = extractUniqueSongChords(song)
        val learned = uniqueChords.filter { it in normalizedLearned }
        val missing = uniqueChords.filter { it !in normalizedLearned }

        return SongReadiness(
            totalChords = uniqueChords.size,
            learnedCount = learned.size,
            learnedChords = learned,
            missingChords = missing
        )
    }

    /**
     * Sorts songs for the "Almost Ready" view: highest chord readiness ratio first,
     * then fewest missing chords, then most learned chords, then alphabetical title.
     */
    fun sortAlmostReady(
        items: List<Pair<Song, SongReadiness>>
    ): List<Pair<Song, SongReadiness>> {
        return items.sortedWith(
            compareByDescending<Pair<Song, SongReadiness>> { it.second.readinessRatio }
                .thenBy { it.second.missingChords.size }
                .thenByDescending { it.second.learnedCount }
                .thenBy { it.first.title.lowercase() }
        )
    }
}
