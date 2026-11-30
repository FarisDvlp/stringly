package com.stringly.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.stringly.app.chordfeedback.audio.ChordAudioCaptureEngine
import com.stringly.app.chordfeedback.audio.ChordCaptureStatus
import com.stringly.app.chordfeedback.audio.ChordReferencePlayer
import com.stringly.app.chordfeedback.audio.ChordReferenceRepository
import com.stringly.app.chordfeedback.audio.ReferencePlaybackStatus
import com.stringly.app.chordfeedback.model.ChordDefinitions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChordReferenceTestScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val player = remember(context) { ChordReferencePlayer(context) }
    val repository = remember(context) { ChordReferenceRepository(context) }
    val captureEngine = remember { ChordAudioCaptureEngine() }

    val playbackState by player.playbackState.collectAsState()
    val captureState by captureEngine.captureState.collectAsState()

    var permissionGranted by remember {
        mutableStateOf(captureEngine.checkPermission(context))
    }

    // Audio asset availability is static for this screen; do not reopen all WAV assets
    // on every capture-metric StateFlow update.
    val audioAvailability = remember(repository) {
        ChordDefinitions.SEVEN_MAJOR_CHORDS.map { chord ->
            repository.isAudioAvailable(chord)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionGranted = isGranted
        if (isGranted) {
            player.stop()
            captureEngine.startCapture(context)
        }
    }

    // Release both audio components when this QA screen leaves composition.
    DisposableEffect(player, captureEngine) {
        onDispose {
            player.release()
            captureEngine.release()
        }
    }

    // Stop audio when the app goes to the background and refresh permission on resume.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context, captureEngine, player) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    player.stop()
                    captureEngine.stopCapture()
                }
                Lifecycle.Event.ON_RESUME -> {
                    permissionGranted = captureEngine.checkPermission(context)
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // REQUESTING_PERMISSION is not an active recorder session; keep Start enabled so
    // the user can retry the runtime permission request when needed.
    val captureBusy = captureState.status == ChordCaptureStatus.INITIALIZING ||
            captureState.status == ChordCaptureStatus.CAPTURING ||
            captureState.status == ChordCaptureStatus.STOPPING
    val canStopCapture = captureState.status == ChordCaptureStatus.INITIALIZING ||
            captureState.status == ChordCaptureStatus.CAPTURING

    val captureStatusLabel = when (captureState.status) {
        ChordCaptureStatus.IDLE -> "IDLE"
        ChordCaptureStatus.REQUESTING_PERMISSION -> "REQUESTING PERMISSION"
        ChordCaptureStatus.INITIALIZING -> "INITIALIZING"
        ChordCaptureStatus.CAPTURING -> "CAPTURING"
        ChordCaptureStatus.STOPPING -> "STOPPING"
        ChordCaptureStatus.ERROR -> "ERROR"
    }
    val captureStatusColor = when (captureState.status) {
        ChordCaptureStatus.CAPTURING -> MaterialTheme.colorScheme.primary
        ChordCaptureStatus.ERROR,
        ChordCaptureStatus.REQUESTING_PERMISSION -> MaterialTheme.colorScheme.error
        ChordCaptureStatus.INITIALIZING,
        ChordCaptureStatus.STOPPING -> MaterialTheme.colorScheme.secondary
        ChordCaptureStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val referencePlaybackBusy = playbackState.status == ReferencePlaybackStatus.PLAYING ||
            playbackState.status == ReferencePlaybackStatus.PREPARING

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Chord Reference QA",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Stage 3 Microphone Audio Acquisition",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // =================================================================
            // SECTION 1: MICROPHONE INPUT TEST (STAGE 3 ENGINE)
            // =================================================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Microphone Input Test",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Stage 3 Raw PCM Capture Engine",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (permissionGranted) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            } else {
                                MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                            }
                        ) {
                            Text(
                                text = if (permissionGranted) {
                                    "RECORD_AUDIO Granted"
                                } else {
                                    "Permission Required"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (permissionGranted) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Capture Status: $captureStatusLabel",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = captureStatusColor
                        )
                        Text(
                            text = if (captureState.actualSampleRate > 0) {
                                "Sample Rate: ${captureState.actualSampleRate} Hz"
                            } else {
                                "Sample Rate: —"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Live normalized RMS meter.
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Normalized RMS Level",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "%.2f".format(captureState.rmsNormalized),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { captureState.rmsNormalized.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface
                        )
                    }

                    // Live normalized peak meter.
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Peak Amplitude",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "%.2f".format(captureState.peakNormalized),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { captureState.peakNormalized.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surface
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Captured Blocks: ${captureState.framesCaptured}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Dropped Blocks: ${captureState.framesDropped}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (captureState.framesDropped > 0) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Text(
                            text = "Blocks Without Collector: ${captureState.framesWithoutSubscriber}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (captureState.framesWithoutSubscriber > 0) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        if (captureState.framesWithoutSubscriber > 0L) {
                            Text(
                                text = "Expected in this QA screen: no downstream audio-frame collector is attached yet.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (captureState.clippingCount > 0L) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Clipping detected in ${captureState.clippingCount} block(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    if (captureState.status == ChordCaptureStatus.ERROR &&
                        captureState.errorMessage != null
                    ) {
                        Text(
                            text = "Error: ${captureState.errorMessage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (!permissionGranted) {
                        Text(
                            text = "Microphone permission is required to capture raw audio.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val hasPermissionNow = captureEngine.checkPermission(context)
                                permissionGranted = hasPermissionNow
                                if (hasPermissionNow) {
                                    player.stop()
                                    captureEngine.startCapture(context)
                                } else {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            enabled = !captureBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Capture")
                        }

                        OutlinedButton(
                            onClick = { captureEngine.stopCapture() },
                            enabled = canStopCapture,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MicOff,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Stop Capture")
                        }
                    }
                }
            }

            // =================================================================
            // SECTION 2: REFERENCE AUDIO PLAYBACK TEST (STAGE 2 ENGINE)
            // =================================================================
            if (playbackState.status == ReferencePlaybackStatus.ERROR &&
                playbackState.errorMessage != null
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = playbackState.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else if (playbackState.chord != null && referencePlaybackBusy) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (playbackState.status == ReferencePlaybackStatus.PREPARING) {
                                    "PREPARING: ${playbackState.chord?.fullName.orEmpty()}"
                                } else {
                                    "NOW PLAYING: ${playbackState.chord?.fullName.orEmpty()}"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Tap this chord again to stop, or select another chord to switch",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (playbackState.status == ReferencePlaybackStatus.PREPARING) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = if (captureBusy) {
                    "Wait until microphone capture has stopped before testing reference playback"
                } else {
                    "Tap any chord card to play reference WAV (A–G Major)"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ChordDefinitions.SEVEN_MAJOR_CHORDS.forEachIndexed { index, chord ->
                val available = audioAvailability[index]
                val isThisChordActive = playbackState.chord?.rootNote == chord.rootNote &&
                        referencePlaybackBusy
                val isThisChordPreparing = isThisChordActive &&
                        playbackState.status == ReferencePlaybackStatus.PREPARING
                val isThisChordPlaying = isThisChordActive &&
                        playbackState.status == ReferencePlaybackStatus.PLAYING

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = available && !captureBusy) {
                            if (isThisChordActive) {
                                player.stop()
                            } else {
                                captureEngine.stopCapture()
                                player.playReference(chord)
                            }
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isThisChordActive) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = chord.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                val cardStatusLabel = when {
                                    isThisChordPreparing -> "PREPARING"
                                    isThisChordPlaying -> "PLAYING"
                                    available -> "Ready"
                                    else -> "Missing"
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (available) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    } else {
                                        MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                    }
                                ) {
                                    Text(
                                        text = cardStatusLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (available) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = "Fingering: ${chord.voicing.fingeringString} • ${chord.audioAssetPath}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Decorative icon only. The full card is the single click target.
                        Box(
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isThisChordActive) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isThisChordActive) {
                                    Icons.Default.Stop
                                } else {
                                    Icons.Default.PlayArrow
                                },
                                contentDescription = null,
                                tint = if (isThisChordActive) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}