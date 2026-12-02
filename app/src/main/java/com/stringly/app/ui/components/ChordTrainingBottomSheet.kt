package com.stringly.app.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.stringly.app.chordfeedback.audio.ChordAudioCaptureEngine
import com.stringly.app.chordfeedback.audio.ChordCaptureStatus
import com.stringly.app.chordfeedback.audio.ChordReferencePlayer
import com.stringly.app.chordfeedback.audio.ReferencePlaybackStatus
import com.stringly.app.chordfeedback.dsp.ChordRecognitionEngine
import com.stringly.app.chordfeedback.model.ChordDefinition
import com.stringly.app.chordfeedback.progress.LearnedChordRecord
import com.stringly.app.chordfeedback.session.ChordTrainingPhase
import com.stringly.app.chordfeedback.session.ChordTrainingSessionController
import com.stringly.app.chordlibrary.model.ChordLibraryEntry
import com.stringly.app.chordlibrary.model.ChordLibraryVoicing
import com.stringly.app.ui.theme.AmberGold
import com.stringly.app.ui.theme.StageSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChordTrainingBottomSheet(
    chordDefinition: ChordDefinition,
    libraryEntry: ChordLibraryEntry,
    voicing: ChordLibraryVoicing,
    existingLearnedRecord: LearnedChordRecord?,
    onChordPassed: (score: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()

    val captureEngine = remember { ChordAudioCaptureEngine() }
    val referencePlayer = remember(context) { ChordReferencePlayer(context) }

    val captureState by captureEngine.captureState.collectAsState()
    val playbackState by referencePlayer.playbackState.collectAsState()

    val latestOnChordPassed by rememberUpdatedState(onChordPassed)

    val sessionController = remember(chordDefinition.rootNote, captureEngine) {
        ChordTrainingSessionController(
            targetChord = chordDefinition,
            scope = scope,
            audioFrameFlow = captureEngine.audioFrameFlow,
            onRequestStartCapture = {
                referencePlayer.stop()
                captureEngine.startCapture(context)
            },
            onRequestStopCapture = {
                captureEngine.stopCapture()
            },
            onChordPassed = { evaluation ->
                latestOnChordPassed(evaluation.score)
            }
        )
    }

    val uiState by sessionController.uiState.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            sessionController.startListening()
        } else {
            sessionController.reportPermissionError(
                "Microphone permission is required to listen to your guitar."
            )
        }
    }

    // Forward capture engine errors to the training controller
    LaunchedEffect(captureState.status, captureState.errorMessage) {
        if (captureState.status == ChordCaptureStatus.ERROR) {
            sessionController.reportCaptureError(
                captureState.errorMessage ?: "Microphone capture error. Please try again."
            )
        }
    }

    // Stop audio if the app moves to background
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, sessionController, referencePlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                referencePlayer.stop()
                sessionController.cancelListening()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Release audio resources when the bottom sheet leaves composition
    DisposableEffect(captureEngine, referencePlayer, sessionController) {
        onDispose {
            sessionController.release()
            captureEngine.release()
            referencePlayer.release()
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val startOrRequestPermission: () -> Unit = {
        if (captureEngine.checkPermission(context)) {
            sessionController.startListening()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val isReferencePlaying = playbackState.status == ReferencePlaybackStatus.PLAYING ||
            playbackState.status == ReferencePlaybackStatus.PREPARING
    val isListeningActive = uiState.phase == ChordTrainingPhase.WAITING_FOR_STRUM ||
            uiState.phase == ChordTrainingPhase.ANALYZING

    ModalBottomSheet(
        onDismissRequest = {
            sessionController.cancelListening()
            referencePlayer.stop()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Train ${chordDefinition.fullName}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (existingLearnedRecord != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = StageSuccess.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = StageSuccess,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Best ${existingLearnedRecord.bestScore}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = StageSuccess
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "${voicing.label} • Pass grade: ${ChordRecognitionEngine.PASSING_SCORE}/100",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        sessionController.cancelListening()
                        referencePlayer.stop()
                        onDismiss()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close training"
                    )
                }
            }

            // Compact Fretboard Diagram
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                GuitarFretboardDiagram(
                    frets = voicing.frets,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    showStringLabels = true,
                    fingerNumbers = voicing.fingerNumbers,
                    baseFret = voicing.baseFret,
                    barres = voicing.barres
                )
            }

            // Score Ring + Guided Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TrainingScoreRing(
                    phase = uiState.phase,
                    score = uiState.result?.score ?: 0,
                    analysisProgress = uiState.analysisProgress,
                    modifier = Modifier.size(112.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statusHeadline = when (uiState.phase) {
                        ChordTrainingPhase.IDLE -> "Ready to listen"
                        ChordTrainingPhase.WAITING_FOR_STRUM -> "Listening for strum..."
                        ChordTrainingPhase.ANALYZING -> "Hold the chord..."
                        ChordTrainingPhase.RESULT -> {
                            if (uiState.result?.passed == true) "Chord Learned!" else "Almost There"
                        }
                        ChordTrainingPhase.ERROR -> "Try Again"
                    }

                    val statusColor = when (uiState.phase) {
                        ChordTrainingPhase.RESULT -> {
                            if (uiState.result?.passed == true) StageSuccess else AmberGold
                        }
                        ChordTrainingPhase.ERROR -> MaterialTheme.colorScheme.error
                        ChordTrainingPhase.ANALYZING -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Text(
                        text = statusHeadline,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )

                    val bodyText = when (uiState.phase) {
                        ChordTrainingPhase.IDLE ->
                            "Tap Start Listening, then strum ${chordDefinition.fullName} cleanly and let it ring."
                        ChordTrainingPhase.WAITING_FOR_STRUM ->
                            "Strum ${chordDefinition.fullName} clearly near your microphone."
                        ChordTrainingPhase.ANALYZING ->
                            "Analyzing sustained notes (~1.2s)..."
                        ChordTrainingPhase.RESULT ->
                            uiState.result?.feedbackMessage ?: ""
                        ChordTrainingPhase.ERROR ->
                            uiState.errorMessage ?: "Something went wrong. Tap Try Again."
                    }

                    Text(
                        text = bodyText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Show breakdown pill on RESULT
                    val res = uiState.result
                    if (uiState.phase == ChordTrainingPhase.RESULT && res != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (res.detectedChordName != null) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "Heard: ${res.detectedChordName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (res.passed) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = StageSuccess.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "Saved to account",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = StageSuccess,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Mic Level Meter
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            tint = if (isListeningActive) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isListeningActive) "Live Mic Level" else "Microphone Idle",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (uiState.clippingDetected) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "CLIPPING",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                val visualLevel by animateFloatAsState(
                    targetValue = if (isListeningActive) {
                        (uiState.liveRmsNormalized * 4.5f).coerceIn(0f, 1f)
                    } else 0f,
                    animationSpec = tween(durationMillis = 80),
                    label = "mic_meter"
                )

                LinearProgressIndicator(
                    progress = { visualLevel },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = when {
                        uiState.clippingDetected -> MaterialTheme.colorScheme.error
                        uiState.phase == ChordTrainingPhase.ANALYZING -> StageSuccess
                        else -> MaterialTheme.colorScheme.primary
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (isReferencePlaying) {
                            referencePlayer.stop()
                        } else {
                            if (isListeningActive) {
                                sessionController.cancelListening()
                            }
                            referencePlayer.playReference(chordDefinition)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isReferencePlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isReferencePlaying) "Stop Ref" else "Reference",
                        maxLines = 1
                    )
                }

                Button(
                    onClick = {
                        when (uiState.phase) {
                            ChordTrainingPhase.WAITING_FOR_STRUM,
                            ChordTrainingPhase.ANALYZING -> sessionController.cancelListening()
                            else -> startOrRequestPermission()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isListeningActive) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.weight(1.35f)
                ) {
                    val (icon, label) = when (uiState.phase) {
                        ChordTrainingPhase.IDLE -> Icons.Default.Mic to "Start Listening"
                        ChordTrainingPhase.WAITING_FOR_STRUM,
                        ChordTrainingPhase.ANALYZING -> Icons.Default.Stop to "Cancel"
                        ChordTrainingPhase.RESULT,
                        ChordTrainingPhase.ERROR -> Icons.Default.Refresh to "Try Again"
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = label, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun TrainingScoreRing(
    phase: ChordTrainingPhase,
    score: Int,
    analysisProgress: Float,
    modifier: Modifier = Modifier
) {
    val targetSweep = when (phase) {
        ChordTrainingPhase.IDLE -> 0f
        ChordTrainingPhase.WAITING_FOR_STRUM -> 0.15f
        ChordTrainingPhase.ANALYZING -> analysisProgress.coerceIn(0.05f, 1f)
        ChordTrainingPhase.RESULT -> (score / 100f).coerceIn(0f, 1f)
        ChordTrainingPhase.ERROR -> 0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = if (phase == ChordTrainingPhase.RESULT) 450 else 120),
        label = "score_ring"
    )

    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = when (phase) {
        ChordTrainingPhase.RESULT -> when {
            score >= ChordRecognitionEngine.PASSING_SCORE -> StageSuccess
            score >= 50 -> AmberGold
            else -> MaterialTheme.colorScheme.error
        }
        ChordTrainingPhase.ANALYZING -> MaterialTheme.colorScheme.primary
        ChordTrainingPhase.WAITING_FOR_STRUM -> MaterialTheme.colorScheme.secondary
        ChordTrainingPhase.ERROR -> MaterialTheme.colorScheme.error
        ChordTrainingPhase.IDLE -> trackColor
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val strokeWidth = 10.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            when (phase) {
                ChordTrainingPhase.RESULT -> {
                    Text(
                        text = "$score",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = activeColor
                    )
                    Text(
                        text = "/ 100",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ChordTrainingPhase.ANALYZING -> {
                    Text(
                        text = "${(analysisProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Analyzing",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ChordTrainingPhase.WAITING_FOR_STRUM -> {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Strum",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ChordTrainingPhase.ERROR -> {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(28.dp)
                    )
                }
                ChordTrainingPhase.IDLE -> {
                    Text(
                        text = "--",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Pass ${ChordRecognitionEngine.PASSING_SCORE}+",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
