package com.stringly.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stringly.app.chordlibrary.model.ChordLibraryCatalog
import com.stringly.app.chordlibrary.model.ChordLibraryEntry
import com.stringly.app.chordlibrary.model.ChordLibraryVoicing
import com.stringly.app.ui.components.GuitarFretboardDiagram

@Composable
fun ChordsScreen() {
    var selectedSection by remember { mutableStateOf("C") }

    val subRoots = remember(selectedSection) {
        ChordLibraryCatalog.SUB_ROOT_MAPPING[selectedSection] ?: listOf(selectedSection)
    }

    var selectedSubRoot by remember(selectedSection) {
        mutableStateOf(subRoots.first())
    }

    val canonicalRoot = remember(selectedSubRoot) {
        val first = selectedSubRoot.substringBefore("/").trim()
        val second = if (selectedSubRoot.contains("/")) selectedSubRoot.substringAfter("/").trim() else ""
        if (ChordLibraryCatalog.getEntriesForRoot(first).isNotEmpty()) {
            first
        } else if (second.isNotEmpty() && ChordLibraryCatalog.getEntriesForRoot(second).isNotEmpty()) {
            second
        } else {
            first
        }
    }

    val currentRootEntries = remember(canonicalRoot) {
        ChordLibraryCatalog.getEntriesForRoot(canonicalRoot)
    }

    var selectedQualityId by remember(canonicalRoot) { mutableStateOf("MAJOR") }

    val activeEntry: ChordLibraryEntry = remember(canonicalRoot, selectedQualityId, currentRootEntries) {
        ChordLibraryCatalog.getEntry(canonicalRoot, selectedQualityId)
            ?: currentRootEntries.firstOrNull()
            ?: ChordLibraryCatalog.ENTRIES.first()
    }

    var selectedVoicingIndex by remember(activeEntry.id) {
        mutableIntStateOf(
            activeEntry.voicings.indexOfFirst {
                it.id == activeEntry.defaultVoicingId
            }.takeIf { it >= 0 } ?: 0
        )
    }

    val currentVoicing: ChordLibraryVoicing = remember(activeEntry, selectedVoicingIndex) {
        val voicings = activeEntry.voicings
        val safeIndex = selectedVoicingIndex.coerceIn(0, (voicings.size - 1).coerceAtLeast(0))
        voicings.getOrNull(safeIndex) ?: voicings.first()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = "Chord Library",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        // 1. Main A-G Section Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChordLibraryCatalog.MAIN_SECTIONS.forEach { section ->
                val isSelected = section == selectedSection
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(42.dp)
                        .clickable { selectedSection = section }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = section,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 2. Sub-Root Selector (Natural & Accidental)
        if (subRoots.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                subRoots.forEach { subRoot ->
                    val isSelected = subRoot == selectedSubRoot
                    val displayLabel = when (subRoot) {
                        "Bb" -> "A# / Bb"
                        "C#" -> "C# / Db"
                        "Eb" -> "D# / Eb"
                        "F#" -> "F# / Gb"
                        "Ab" -> "G# / Ab"
                        else -> subRoot
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.clickable { selectedSubRoot = subRoot }
                    ) {
                        Text(
                            text = displayLabel,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 3. Chord Type / Quality Choices Selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(currentRootEntries) { entry ->
                val isSelected = entry.qualityId == activeEntry.qualityId
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { selectedQualityId = entry.qualityId }
                ) {
                    Text(
                        text = entry.symbol,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 4. Featured Chord Card with Diagram
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = activeEntry.fullName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Formula: ${activeEntry.formula} • ${currentVoicing.label}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Interactive Fretboard Diagram
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GuitarFretboardDiagram(
                        frets = currentVoicing.frets,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        showStringLabels = true,
                        fingerNumbers = currentVoicing.fingerNumbers,
                        baseFret = currentVoicing.baseFret,
                        barres = currentVoicing.barres
                    )
                }

                // 5. Multiple Voicing Navigation Arrows
                if (activeEntry.voicings.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (selectedVoicingIndex > 0) selectedVoicingIndex--
                            },
                            enabled = selectedVoicingIndex > 0
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Previous shape",
                                tint = if (selectedVoicingIndex > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                            )
                        }

                        Text(
                            text = currentVoicing.shapeCounterLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        IconButton(
                            onClick = {
                                if (selectedVoicingIndex < activeEntry.voicings.size - 1) selectedVoicingIndex++
                            },
                            enabled = selectedVoicingIndex < activeEntry.voicings.size - 1
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Next shape",
                                tint = if (selectedVoicingIndex < activeEntry.voicings.size - 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                            )
                        }
                    }
                }
            }
        }

        // 6. Available Quality Options Breakdown List
        Text(
            text = "Variations & Qualities for ${activeEntry.root}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        currentRootEntries.forEach { entry ->
            val isCurrent = entry.qualityId == activeEntry.qualityId
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedQualityId = entry.qualityId },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = entry.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Formula: ${entry.formula} • ${entry.voicings.size} Shapes",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = "Select ${entry.fullName}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
