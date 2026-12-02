package com.stringly.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stringly.app.chordlibrary.model.ChordBarre

/**
 * Draws a horizontal left-to-right guitar fretboard mirroring a player's POV while playing:
 * - Nut or base-fret boundary on the left, frets progressing left to right
 * - Strings stacked top-to-bottom: E (low, 6th) -> A -> D -> G -> B -> e (high, 1st)
 * [frets] is in standard 6th-to-1st string order: -1 = muted (X), 0 = open (O), 1..24 = absolute fret.
 * [fingerNumbers] optional 6-element list: 0 = open/muted, 1..4 = index, middle, ring, pinky.
 * [baseFret] starting fret number for diagram (1 for open chords).
 * [barres] list of barre chord segments.
 */
@Composable
fun GuitarFretboardDiagram(
    frets: List<Int>,
    modifier: Modifier = Modifier,
    showStringLabels: Boolean = true,
    fingerNumbers: List<Int>? = null,
    baseFret: Int = 1,
    barres: List<ChordBarre> = emptyList()
) {
    val lineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val nutColor = MaterialTheme.colorScheme.onSurface
    val dotColor = MaterialTheme.colorScheme.primary
    val innerDotColor = MaterialTheme.colorScheme.onPrimary
    val textMeasurer = rememberTextMeasurer()

    // Convert absolute frets to diagram-relative positions
    val safeBaseFret = maxOf(1, baseFret)
    val relativeFrets = frets.take(6).map { f ->
        if (f > 0) f - safeBaseFret + 1 else f
    }
    val relativeBarreFrets = barres.map { b -> b.fret - safeBaseFret + 1 }

    val maxRelFret = (relativeFrets.filter { it > 0 } + relativeBarreFrets).maxOrNull() ?: 4
    val fretCount = maxOf(4, maxRelFret).coerceAtMost(5)

    val displayStrings = listOf("E", "A", "D", "G", "B", "e")

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showStringLabels) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(end = 6.dp, top = 8.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    displayStrings.forEach { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                val nutX = 28.dp.toPx()
                val rightPadding = 8.dp.toPx()
                val topPadding = 20.dp.toPx() // Increased topPadding for ample headroom above the fretboard
                val bottomPadding = 10.dp.toPx()

                val boardWidth = size.width - nutX - rightPadding
                val boardHeight = size.height - topPadding - bottomPadding
                val stringSpacing = boardHeight / 5f
                val fretSpacing = boardWidth / fretCount

                // Left boundary: Thick nut if baseFret == 1, or thin line if baseFret > 1
                if (safeBaseFret == 1) {
                    drawLine(
                        color = nutColor,
                        start = Offset(nutX, topPadding),
                        end = Offset(nutX, topPadding + boardHeight),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                } else {
                    drawLine(
                        color = lineColor,
                        start = Offset(nutX, topPadding),
                        end = Offset(nutX, topPadding + boardHeight),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    // Draw Base Fret Indicator (e.g., "4fr") ABOVE the top fretboard line, to the RIGHT of X/O column
                    val baseFretText = "${safeBaseFret}fr"
                    val measuredBaseFret = textMeasurer.measure(
                        text = baseFretText,
                        style = TextStyle(
                            color = dotColor,
                            fontSize = 12.5.sp, // Enlarged font size for maximum clarity
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    // Placed in dedicated top margin space above the top string line, slightly right of nutX
                    drawText(
                        textLayoutResult = measuredBaseFret,
                        topLeft = Offset(
                            nutX + 4.dp.toPx(),
                            topPadding - measuredBaseFret.size.height - 3.dp.toPx()
                        )
                    )
                }

                // Vertical fret bars
                for (f in 1..fretCount) {
                    val x = nutX + f * fretSpacing
                    drawLine(
                        color = lineColor,
                        start = Offset(x, topPadding),
                        end = Offset(x, topPadding + boardHeight),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }

                // 6 horizontal string lines
                for (row in 0 until 6) {
                    val y = topPadding + row * stringSpacing
                    val strokeW = (2.3f - row * 0.24f).dp.toPx()
                    drawLine(
                        color = lineColor,
                        start = Offset(nutX, y),
                        end = Offset(nutX + boardWidth, y),
                        strokeWidth = strokeW
                    )
                }

                // 1. Draw Barres
                for (barre in barres) {
                    val relBarreFret = barre.fret - safeBaseFret + 1
                    if (relBarreFret in 1..fretCount) {
                        val barreX = nutX + (relBarreFret - 0.5f) * fretSpacing
                        val s1 = minOf(barre.firstStringIndex, barre.lastStringIndex).coerceIn(0, 5)
                        val s2 = maxOf(barre.firstStringIndex, barre.lastStringIndex).coerceIn(0, 5)
                        val topY = topPadding + s1 * stringSpacing
                        val bottomY = topPadding + s2 * stringSpacing

                        val capsuleRadius = 9.dp.toPx()
                        val capsuleWidth = capsuleRadius * 2f
                        val capsuleHeight = (bottomY - topY) + capsuleWidth

                        drawRoundRect(
                            color = dotColor,
                            topLeft = Offset(barreX - capsuleRadius, topY - capsuleRadius),
                            size = Size(capsuleWidth, capsuleHeight),
                            cornerRadius = CornerRadius(capsuleRadius, capsuleRadius)
                        )

                        // Draw barre finger number centered on capsule
                        if (barre.fingerNumber in 1..4) {
                            val fingerText = "${barre.fingerNumber}"
                            val measuredFinger = textMeasurer.measure(
                                text = fingerText,
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            val centerY = (topY + bottomY) / 2f
                            drawText(
                                textLayoutResult = measuredFinger,
                                topLeft = Offset(
                                    barreX - measuredFinger.size.width / 2f,
                                    centerY - measuredFinger.size.height / 2f
                                )
                            )
                        }
                    }
                }

                // 2. Draw Open (O), Muted (X), and Fretted Finger Dots
                // NOTE: X/O markers stay EXACTLY in their original positions to the left of the nut line
                frets.take(6).forEachIndexed { s, absFret ->
                    val y = topPadding + s * stringSpacing
                    val finger = fingerNumbers?.getOrNull(s) ?: 0
                    val relFret = relativeFrets.getOrElse(s) { -1 }

                    when {
                        absFret < 0 -> {
                            val markerX = nutX - 11.dp.toPx()
                            val r = 3.5.dp.toPx()
                            drawLine(
                                color = nutColor.copy(alpha = 0.75f),
                                start = Offset(markerX - r, y - r),
                                end = Offset(markerX + r, y + r),
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = nutColor.copy(alpha = 0.75f),
                                start = Offset(markerX + r, y - r),
                                end = Offset(markerX - r, y + r),
                                strokeWidth = 1.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        absFret == 0 -> {
                            val markerX = nutX - 11.dp.toPx()
                            drawCircle(
                                color = nutColor.copy(alpha = 0.75f),
                                radius = 4.dp.toPx(),
                                center = Offset(markerX, y),
                                style = Stroke(width = 1.8.dp.toPx())
                            )
                        }
                        relFret in 1..fretCount -> {
                            // Skip individual dot if string is part of a barre at the EXACT same fret and finger
                            val coveredByBarre = barres.any { b ->
                                absFret == b.fret &&
                                        finger == b.fingerNumber &&
                                        s in minOf(b.firstStringIndex, b.lastStringIndex)..maxOf(b.firstStringIndex, b.lastStringIndex)
                            }

                            if (!coveredByBarre) {
                                val dotX = nutX + (relFret - 0.5f) * fretSpacing
                                val dotRadius = 9.dp.toPx()

                                drawCircle(
                                    color = dotColor,
                                    radius = dotRadius,
                                    center = Offset(dotX, y)
                                )

                                if (fingerNumbers != null && finger in 1..4) {
                                    val fingerText = "$finger"
                                    val measuredFinger = textMeasurer.measure(
                                        text = fingerText,
                                        style = TextStyle(
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                    drawText(
                                        textLayoutResult = measuredFinger,
                                        topLeft = Offset(
                                            dotX - measuredFinger.size.width / 2f,
                                            y - measuredFinger.size.height / 2f
                                        )
                                    )
                                } else if (fingerNumbers == null) {
                                    // Retain plain-dot appearance when fingerNumbers is null
                                    drawCircle(
                                        color = innerDotColor,
                                        radius = 2.5.dp.toPx(),
                                        center = Offset(dotX, y)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fret numbers along the bottom (actual absolute fret numbers)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (showStringLabels) 44.dp else 28.dp, end = 8.dp, top = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            for (f in 1..fretCount) {
                val actualFretNumber = safeBaseFret + f - 1
                Text(
                    text = "$actualFretNumber",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
