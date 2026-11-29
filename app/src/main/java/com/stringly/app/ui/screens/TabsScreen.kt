
package com.stringly.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.stringly.app.musicchord.autoscroll.AutoScrollController
import com.stringly.app.musicchord.autoscroll.AutoScrollState
import com.stringly.app.musicchord.model.ChordLine
import com.stringly.app.musicchord.model.Song
import com.stringly.app.musicchord.model.TransposedSong
import com.stringly.app.musicchord.repository.SongRepositoryImpl
import com.stringly.app.musicchord.transpose.ChordTransposer
import com.stringly.app.ui.theme.AmberGold
import com.stringly.app.ui.theme.StageSuccess
import java.util.Locale
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@Composable
fun TabsScreen(
    onOpenPedalboard: () -> Unit = {}
) {
    val context = LocalContext.current

    val repository = remember(context) {
        SongRepositoryImpl(context)
    }

    val scope = rememberCoroutineScope()

    val autoScrollController = remember {
        AutoScrollController(scope)
    }

    DisposableEffect(autoScrollController) {
        onDispose {
            autoScrollController.release()
        }
    }

    // ---------------------------------------------------------
    // MAIN STATES
    // ---------------------------------------------------------

    var searchQuery by remember {
        mutableStateOf("")
    }

    var selectedDifficulty by remember {
        mutableStateOf("All")
    }

    var songs by remember {
        mutableStateOf<List<Song>>(emptyList())
    }

    var selectedSong by remember {
        mutableStateOf<Song?>(null)
    }

    // Manual transpose
    var transposeSemitones by remember {
        mutableIntStateOf(0)
    }

    // Capo selection
    var useRecommendedCapo by remember {
        mutableStateOf(true)
    }

    var capoMenuExpanded by remember {
        mutableStateOf(false)
    }

    // Chord sheet scroll state
    val previewScrollState = rememberScrollState()

    val autoScrollState by autoScrollController.uiState.collectAsState()

    // ---------------------------------------------------------
    // BACK TO SONG CATALOG
    // ---------------------------------------------------------

    val goBackToCatalog: () -> Unit = {
        autoScrollController.stop()

        selectedSong = null
        transposeSemitones = 0
        useRecommendedCapo = true
        capoMenuExpanded = false
    }

    BackHandler(
        enabled = selectedSong != null,
        onBack = goBackToCatalog
    )

    // Reset chord sheet scroll position when the selected song changes.
    LaunchedEffect(selectedSong?.id) {
        previewScrollState.scrollTo(0)
        autoScrollController.stop()
    }

    // ---------------------------------------------------------
    // LOAD SONG DATABASE
    // ---------------------------------------------------------

    LaunchedEffect(repository) {
        songs = repository.getAllSongs()
    }

    // ---------------------------------------------------------
    // AUTO-SCROLL COLLECTOR
    // ---------------------------------------------------------

    LaunchedEffect(autoScrollController) {
        autoScrollController.scrollDeltaFlow.collect { delta ->

            var consumedPixels: Float? = null

            supervisorScope {
                val scrollOperation = launch {
                    consumedPixels = previewScrollState.scrollBy(delta)
                }

                scrollOperation.join()
            }

            autoScrollController.updateScrollOffset(
                previewScrollState.value.toFloat()
            )

            val consumed = consumedPixels

            if (
                consumed != null &&
                consumed < delta - 0.01f
            ) {
                autoScrollController.stop()
            }
        }
    }

    // ---------------------------------------------------------
    // TRANSPOSE AND CAPO PROCESSING
    // ---------------------------------------------------------

    val transposedSong = remember(
        selectedSong,
        transposeSemitones,
        useRecommendedCapo
    ) {
        selectedSong?.let { song ->
            ChordTransposer.transposeSong(
                song = song,
                semitones = transposeSemitones,
                useRecommendedCapo = useRecommendedCapo
            )
        }
    }

    // ---------------------------------------------------------
    // SEARCH AND DIFFICULTY FILTER
    // ---------------------------------------------------------

    val difficulties = listOf(
        "All",
        "Easy",
        "Medium",
        "Hard"
    )

    val queryWords = searchQuery
        .trim()
        .lowercase(Locale.ROOT)
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }

    val filteredSongs = songs.filter { song ->

        val matchesDifficulty =
            selectedDifficulty == "All" ||
                    normalizeDifficulty(song.difficulty) ==
                    normalizeDifficulty(selectedDifficulty)

        val searchableText = buildString {

            append(song.title).append(" ")
            append(song.artist).append(" ")
            append(song.originalKey).append(" ")
            append(song.tuning).append(" ")
            append(song.capoLabel).append(" ")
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

        val matchesQuery = queryWords.all { word ->
            searchableText.contains(word)
        }

        matchesDifficulty && matchesQuery
    }

    // ---------------------------------------------------------
    // PAGE ROUTING
    // ---------------------------------------------------------

    if (selectedSong == null) {

        // PAGE 1: SONG CATALOG
        SongCatalogPage(
            songs = filteredSongs,
            searchQuery = searchQuery,
            onSearchQueryChange = {
                searchQuery = it
            },
            selectedDifficulty = selectedDifficulty,
            difficulties = difficulties,
            onDifficultyChange = {
                selectedDifficulty = it
            },
            onSongSelected = { song ->

                selectedSong = song
                transposeSemitones = 0
                useRecommendedCapo = true
                capoMenuExpanded = false

                autoScrollController.stop()
            }
        )

    } else {

        // PAGE 2: FULL CHORD SHEET
        transposedSong?.let { activeTransposed ->

            SongDetailPage(
                transposedSong = activeTransposed,
                useRecommendedCapo = useRecommendedCapo,
                transposeSemitones = transposeSemitones,
                capoMenuExpanded = capoMenuExpanded,
                previewScrollState = previewScrollState,
                autoScrollState = autoScrollState,

                onBack = goBackToCatalog,

                onTransposeDown = {
                    transposeSemitones =
                        decreaseTranspose(transposeSemitones)
                },

                onTransposeUp = {
                    transposeSemitones =
                        increaseTranspose(transposeSemitones)
                },

                onResetTranspose = {
                    transposeSemitones = 0
                },

                onCapoMenuChange = {
                    capoMenuExpanded = it
                },

                onSelectRecommendedCapo = {
                    useRecommendedCapo = true
                    capoMenuExpanded = false
                },

                onSelectNoCapo = {
                    useRecommendedCapo = false
                    capoMenuExpanded = false
                },

                onAutoScrollToggle = {

                    when {
                        autoScrollState.isScrolling ->
                            autoScrollController.pause()

                        autoScrollState.isPaused ->
                            autoScrollController.resume()

                        else ->
                            autoScrollController.start()
                    }
                },

                onAutoScrollStop = {
                    autoScrollController.stop()
                },

                onSpeedChange = {

                    val nextSpeed = when (
                        autoScrollState.speedMultiplier
                    ) {
                        0.5f -> 1.0f
                        1.0f -> 1.5f
                        1.5f -> 2.0f
                        else -> 0.5f
                    }

                    autoScrollController.setSpeed(nextSpeed)
                },

                onOpenPedalboard = onOpenPedalboard
            )
        }
    }
}

// =============================================================
// PAGE 1: SONG CATALOG
// =============================================================

@Composable
private fun SongCatalogPage(
    songs: List<Song>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedDifficulty: String,
    difficulties: List<String>,
    onDifficultyChange: (String) -> Unit,
    onSongSelected: (Song) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // Header
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {

            Text(
                text = "Songs",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Search chords, lyrics, and songs",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = "Search song, artist, chord, or lyric...",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            onSearchQueryChange("")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Difficulty filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            difficulties.forEach { difficulty ->

                FilterChip(
                    selected = selectedDifficulty == difficulty,
                    onClick = {
                        onDifficultyChange(difficulty)
                    },
                    label = {
                        Text(
                            difficulty,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }
        }

        Text(
            text = "Song Catalog",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (songs.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "No matching songs found",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Try searching another song, artist, chord, or tuning.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = {
                            onSearchQueryChange("")
                            onDifficultyChange("All")
                        }
                    ) {
                        Text("Reset filters")
                    }
                }
            }

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {

                items(
                    items = songs,
                    key = { it.id }
                ) { song ->

                    val difficulty =
                        normalizeDifficulty(song.difficulty)

                    val difficultyColor = when (difficulty) {
                        "EASY" -> StageSuccess
                        "MED" -> AmberGold
                        else -> MaterialTheme.colorScheme.primary
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSongSelected(song)
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.surfaceVariant
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 0.dp
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {

                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = "${song.artist} • " +
                                            "${song.tuning} • " +
                                            "Key: ${song.originalKey} • " +
                                            song.capoLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(
                                modifier = Modifier.width(8.dp)
                            )

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = difficultyColor.copy(alpha = 0.15f)
                            ) {

                                Text(
                                    text = song.difficulty.uppercase(Locale.ROOT),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = difficultyColor,
                                    modifier = Modifier.padding(
                                        horizontal = 8.dp,
                                        vertical = 4.dp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =============================================================
// PAGE 2: FULL CHORD SHEET
// =============================================================

@Composable
private fun SongDetailPage(
    transposedSong: TransposedSong,
    useRecommendedCapo: Boolean,
    transposeSemitones: Int,
    capoMenuExpanded: Boolean,
    previewScrollState: androidx.compose.foundation.ScrollState,
    autoScrollState: AutoScrollState,

    onBack: () -> Unit,
    onTransposeDown: () -> Unit,
    onTransposeUp: () -> Unit,
    onResetTranspose: () -> Unit,
    onCapoMenuChange: (Boolean) -> Unit,
    onSelectRecommendedCapo: () -> Unit,
    onSelectNoCapo: () -> Unit,
    onAutoScrollToggle: () -> Unit,
    onAutoScrollStop: () -> Unit,
    onSpeedChange: () -> Unit,
    onOpenPedalboard: () -> Unit
) {

    val activeSong = transposedSong.song

    val activeDifficulty = activeSong.getDifficulty(
        useRecommendedCapo
    )

    val difficultyColor = when (
        normalizeDifficulty(activeDifficulty)
    ) {
        "EASY" -> StageSuccess
        "MED" -> AmberGold
        else -> MaterialTheme.colorScheme.primary
    }

    val activeChords = transposedSong.transposedChordSheet.sections
        .flatMap { it.lines }
        .flatMap { it.chords }
        .map { it.chord }
        .distinct()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        // -----------------------------------------------------
        // DETAIL HEADER
        // -----------------------------------------------------

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBack
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to song catalog",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {

                Text(
                    text = activeSong.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = activeSong.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = difficultyColor.copy(alpha = 0.15f)
            ) {

                Text(
                    text = activeDifficulty.uppercase(Locale.ROOT),
                    style = MaterialTheme.typography.labelSmall,
                    color = difficultyColor,
                    modifier = Modifier.padding(
                        horizontal = 8.dp,
                        vertical = 5.dp
                    )
                )
            }
        }

        // Song metadata
        Text(
            text = "${activeSong.tuning} • " +
                    "Key: ${transposedSong.transposedKey} • " +
                    transposedSong.capoLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // -----------------------------------------------------
        // TRANSPOSE, CAPO AND AUTO-SCROLL CONTROLS
        // -----------------------------------------------------

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Transpose down
            FilledTonalIconButton(
                onClick = onTransposeDown,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.Remove,
                    contentDescription = "Transpose down",
                    modifier = Modifier.size(18.dp)
                )
            }

            // Transpose value
            Text(
                text = if (transposeSemitones == 0) {
                    "Transpose: 0"
                } else {
                    "Transpose: " +
                            if (transposeSemitones > 0) {
                                "+$transposeSemitones"
                            } else {
                                "$transposeSemitones"
                            }
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Transpose up
            FilledTonalIconButton(
                onClick = onTransposeUp,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Transpose up",
                    modifier = Modifier.size(18.dp)
                )
            }

            // Reset transpose
            if (transposeSemitones != 0) {

                TextButton(
                    onClick = onResetTranspose
                ) {
                    Text(
                        "Reset",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            // Capo dropdown
            if (activeSong.hasCapoOption) {

                Box {

                    OutlinedButton(
                        onClick = {
                            onCapoMenuChange(true)
                        },
                        contentPadding = PaddingValues(
                            horizontal = 10.dp,
                            vertical = 4.dp
                        ),
                        modifier = Modifier.height(36.dp)
                    ) {

                        Text(
                            text = transposedSong.capoLabel,
                            style = MaterialTheme.typography.labelSmall
                        )

                        Spacer(
                            modifier = Modifier.width(4.dp)
                        )

                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Select capo",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = capoMenuExpanded,
                        onDismissRequest = {
                            onCapoMenuChange(false)
                        }
                    ) {

                        DropdownMenuItem(
                            text = {
                                Text("Capo ${activeSong.capoFret}")
                            },
                            onClick = onSelectRecommendedCapo,
                            trailingIcon = {
                                if (useRecommendedCapo) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Selected"
                                    )
                                }
                            }
                        )

                        DropdownMenuItem(
                            text = {
                                Text("No Capo")
                            },
                            onClick = onSelectNoCapo,
                            trailingIcon = {
                                if (!useRecommendedCapo) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Selected"
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // Auto-scroll toggle
            FilledTonalButton(
                onClick = onAutoScrollToggle,
                contentPadding = PaddingValues(
                    horizontal = 10.dp,
                    vertical = 4.dp
                ),
                modifier = Modifier.height(36.dp)
            ) {

                Icon(
                    imageVector = if (autoScrollState.isScrolling) {
                        Icons.Default.Pause
                    } else {
                        Icons.Default.PlayArrow
                    },
                    contentDescription = "Auto-scroll",
                    modifier = Modifier.size(16.dp)
                )

                Spacer(
                    modifier = Modifier.width(4.dp)
                )

                Text(
                    text = if (autoScrollState.isScrolling) {
                        "Pause"
                    } else {
                        "Auto-Scroll"
                    },
                    style = MaterialTheme.typography.labelSmall
                )
            }

            // Stop auto-scroll
            if (
                autoScrollState.isScrolling ||
                autoScrollState.isPaused
            ) {

                FilledTonalIconButton(
                    onClick = onAutoScrollStop,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Stop,
                        contentDescription = "Stop auto-scroll",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Auto-scroll speed
            AssistChip(
                onClick = onSpeedChange,
                label = {
                    Text(
                        "${autoScrollState.speedMultiplier}x",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            )
        }

        // -----------------------------------------------------
        // ACTIVE CHORDS
        // -----------------------------------------------------

        if (activeChords.isNotEmpty()) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                activeChords.forEach { chord ->

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {

                        Text(
                            text = chord,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 5.dp
                            )
                        )
                    }
                }
            }
        }


// -----------------------------------------------------
// FULL CHORD SHEET
// -----------------------------------------------------

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(previewScrollState)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                transposedSong.transposedChordSheet.sections
                    .forEachIndexed { index, section ->

                        // Add spacing between song sections.
                        if (index > 0) {
                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )
                        }

                        Text(
                            text = "[${section.name}]",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Monospace
                        )

                        // Show guitar tablature for Intro when available.
                        val showIntroTab =
                            section.name.equals("Intro", ignoreCase = true) &&
                                    !activeSong.guitarTab.isNullOrBlank() &&
                                    transposeSemitones == 0 &&
                                    useRecommendedCapo

                        if (showIntroTab) {

                            Column(
                                modifier = Modifier.horizontalScroll(
                                    rememberScrollState()
                                )
                            ) {
                                Text(
                                    text = activeSong.guitarTab,
                                        style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    softWrap = false
                                )
                            }

                        } else {

                            section.lines.forEach { line ->

                                Column(
                                    modifier = Modifier.horizontalScroll(
                                        rememberScrollState()
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {

                                    val chordLineStr = formatChordLine(line)

                                    if (chordLineStr.isNotEmpty()) {
                                        Text(
                                            text = chordLineStr,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.primary,
                                            softWrap = false
                                        )
                                    }

                                    if (line.lyric.isNotEmpty()) {
                                        Text(
                                            text = line.lyric,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
            }
        }


        // -----------------------------------------------------
        // COMMUNITY PEDALBOARD
        // -----------------------------------------------------

        OutlinedButton(
            onClick = onOpenPedalboard,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            Icon(
                imageVector = Icons.Default.Speaker,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Text("View Community Pedalboard Setups")
        }
    }
}

// =============================================================
// DIFFICULTY NORMALIZATION
// =============================================================

private fun normalizeDifficulty(value: String): String {

    return when (value.trim().lowercase(Locale.ROOT)) {

        "easy" -> "EASY"
        "medium", "med" -> "MED"
        "hard" -> "HARD"

        else -> value.trim().uppercase(Locale.ROOT)
    }
}

// =============================================================
// CHORD LINE FORMATTER
// =============================================================

private fun formatChordLine(line: ChordLine): String {

    if (line.chords.isEmpty()) return ""

    val sb = StringBuilder()

    for ((chord, position) in line.chords.sortedBy { it.position }) {

        val targetPos = position.coerceAtLeast(0)

        while (sb.length < targetPos) {
            sb.append(' ')
        }

        sb.append(chord)
    }

    if (line.repeatCount > 1) {
        sb.append(" (${line.repeatCount}x)")
    }

    return sb.toString()
}

// =============================================================
// TRANSPOSE LIMITS
// =============================================================

private fun increaseTranspose(current: Int): Int {
    return if (current >= 11) 0 else current + 1
}

private fun decreaseTranspose(current: Int): Int {
    return if (current <= -11) 0 else current - 1
}
