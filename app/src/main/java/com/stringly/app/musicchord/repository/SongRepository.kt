
package com.stringly.app.musicchord.repository

import android.content.Context
import android.util.Log
import com.stringly.app.musicchord.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

interface SongRepository {
    suspend fun getAllSongs(): List<Song>
    suspend fun searchSongs(query: String): List<Song>
    suspend fun getSongById(id: String): Song?
}

class SongRepositoryImpl(
    private val context: Context,
    private val jsonFileName: String = "songs.json"
) : SongRepository {

    private var cachedSongs: List<Song>? = null

    override suspend fun getAllSongs(): List<Song> = withContext(Dispatchers.IO) {
        cachedSongs ?: loadSongsFromAssets().also {
            cachedSongs = it
        }
    }

    override suspend fun searchSongs(query: String): List<Song> =
        withContext(Dispatchers.IO) {

            val allSongs = getAllSongs()

            val queryWords = query
                .trim()
                .lowercase(Locale.ROOT)
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }

            if (queryWords.isEmpty()) {
                return@withContext allSongs
            }

            allSongs.filter { song ->
                val searchableText = buildSearchText(song)

                queryWords.all { word ->
                    searchableText.contains(word)
                }
            }
        }

    override suspend fun getSongById(id: String): Song? =
        withContext(Dispatchers.IO) {
            getAllSongs().firstOrNull { it.id == id }
        }

    private fun buildSearchText(song: Song): String {
        return buildString {
            append(song.title).append(" ")
            append(song.artist).append(" ")
            append(song.originalKey).append(" ")
            append(song.tuning).append(" ")
            append(song.difficulty).append(" ")
            append(song.noCapoDifficulty.orEmpty()).append(" ")

            song.chordSheet.sections.forEach { section ->
                append(section.name).append(" ")

                section.lines.forEach { line ->
                    append(line.lyric).append(" ")

                    line.chords.forEach { placement ->
                        append(placement.chord).append(" ")
                    }
                }
            }
        }.lowercase(Locale.ROOT)
    }

    private fun loadSongsFromAssets(): List<Song> {

        val jsonString = try {
            context.assets
                .open(jsonFileName)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }

        } catch (e: Exception) {
            Log.e(TAG, "Failed to read assets/$jsonFileName", e)
            return emptyList()
        }

        return try {
            val jsonArray = JSONArray(jsonString)
            val songsList = mutableListOf<Song>()

            for (i in 0 until jsonArray.length()) {
                val songObj = jsonArray.getJSONObject(i)

                try {
                    songsList.add(parseSong(songObj))
                } catch (e: Exception) {
                    val songId = songObj.optString("id", "unknown")

                    throw IllegalArgumentException(
                        "Failed to parse song '$songId' at index $i: ${e.message}",
                        e
                    )
                }
            }

            songsList

        } catch (e: Exception) {
            Log.e(
                TAG,
                "Failed to parse $jsonFileName. No songs loaded.",
                e
            )
            emptyList()
        }
    }

    private fun parseSong(json: JSONObject): Song {

        val id = json.getString("id")
        val title = json.getString("title")
        val artist = json.getString("artist")
        val originalKey = json.getString("originalKey")
        val tuning = json.getString("tuning")

        val capoFret = if (
            !json.has("capoFret") || json.isNull("capoFret")
        ) {
            null
        } else {
            json.getInt("capoFret")
        }

        if (capoFret != null && capoFret !in 1..12) {
            throw IllegalArgumentException(
                "Invalid capoFret: $capoFret. Expected null or 1..12."
            )
        }

        val difficulty = json.getString("difficulty")

        val noCapoDifficulty = getNullableString(
            json,
            "noCapoDifficulty"
        )

        if (capoFret == null && noCapoDifficulty != null) {
            throw IllegalArgumentException(
                "noCapoDifficulty must be null when capoFret is null."
            )
        }

        val guitarTab = getNullableString(json, "guitarTab")

        val chordSheetObj = json.getJSONObject("chordSheet")
        val sectionsArray = chordSheetObj.getJSONArray("sections")

        val sections = mutableListOf<ChordSection>()

        for (i in 0 until sectionsArray.length()) {

            val sectionObj = sectionsArray.getJSONObject(i)
            val sectionName = sectionObj.getString("name")
            val linesArray = sectionObj.getJSONArray("lines")

            val lines = mutableListOf<ChordLine>()

            for (j in 0 until linesArray.length()) {

                val lineObj = linesArray.getJSONObject(j)

                val lyric = if (
                    !lineObj.has("lyric") || lineObj.isNull("lyric")
                ) {
                    ""
                } else {
                    lineObj.getString("lyric")
                }
                val repeatCount = if (
                    !lineObj.has("repeatCount") || lineObj.isNull("repeatCount")
                ) {
                    1
                } else {
                    lineObj.getInt("repeatCount")
                }

                require(repeatCount >= 1) {
                    "repeatCount must be at least 1"
                }

                val chordsArray = lineObj.getJSONArray("chords")
                val placements = mutableListOf<ChordPlacement>()

                for (k in 0 until chordsArray.length()) {

                    val chordObj = chordsArray.getJSONObject(k)

                    val chord = chordObj.getString("chord")
                    val position = chordObj.getInt("position")

                    if (position < 0) {
                        throw IllegalArgumentException(
                            "Negative chord position in section '$sectionName', " +
                                    "line ${j + 1}: $position"
                        )
                    }

                    placements.add(
                        ChordPlacement(
                            chord = chord,
                            position = position
                        )
                    )
                }

                lines.add(
                    ChordLine(
                        chords = placements,
                        lyric = lyric,
                        repeatCount = repeatCount
                    )
                )
            }

            sections.add(
                ChordSection(
                    name = sectionName,
                    lines = lines
                )
            )
        }

        return Song(
            id = id,
            title = title,
            artist = artist,
            originalKey = originalKey,
            tuning = tuning,
            capoFret = capoFret,
            difficulty = difficulty,
            chordSheet = ChordSheet(sections),
            guitarTab = guitarTab,
            noCapoDifficulty = noCapoDifficulty
        )
    }

    private fun getNullableString(
        json: JSONObject,
        key: String
    ): String? {

        if (!json.has(key) || json.isNull(key)) {
            return null
        }

        return json.getString(key).takeIf { it.isNotBlank() }
    }

    private companion object {
        const val TAG = "SongRepository"
    }
}