package com.stringly.app.chordfeedback.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.stringly.app.chordfeedback.model.ChordDefinition
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ReferencePlaybackStatus {
    IDLE,
    PREPARING,
    PLAYING,
    COMPLETED,
    STOPPED,
    ERROR
}

data class ReferencePlaybackState(
    val status: ReferencePlaybackStatus = ReferencePlaybackStatus.IDLE,
    val chord: ChordDefinition? = null,
    val errorMessage: String? = null
)

class ChordReferencePlayer(
    private val context: Context,
    private val repository: ChordReferenceRepository = ChordReferenceRepository(context)
) {

    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false

    private val _playbackState = MutableStateFlow(ReferencePlaybackState())
    val playbackState: StateFlow<ReferencePlaybackState> = _playbackState.asStateFlow()

    fun isPlayingReference(): Boolean = isPlaying

    /**
     * Initiates asynchronous playback of the genuine reference recording for the selected chord.
     *
     * Returns Result.success(Unit) if asynchronous preparation is initiated successfully,
     * or Result.failure if the recording is missing or data source setup fails.
     *
     * Observe [playbackState] via StateFlow for reactive UI updates (IDLE, PREPARING, PLAYING, COMPLETED, STOPPED, ERROR).
     */
    fun playReference(chord: ChordDefinition): Result<Unit> {
        stop()

        if (!repository.isAudioAvailable(chord)) {
            val errorMsg = "Genuine reference audio recording is missing for ${chord.fullName} (${chord.audioAssetPath})"
            _playbackState.value = ReferencePlaybackState(
                status = ReferencePlaybackStatus.ERROR,
                chord = chord,
                errorMessage = errorMsg
            )
            return Result.failure(IllegalStateException(errorMsg))
        }

        _playbackState.value = ReferencePlaybackState(
            status = ReferencePlaybackStatus.PREPARING,
            chord = chord
        )

        var newPlayer: MediaPlayer? = null

        return try {
            val afd = context.assets.openFd(chord.audioAssetPath)

            afd.use { asset ->
                val player = MediaPlayer()
                newPlayer = player
                mediaPlayer = player

                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )

                player.setDataSource(
                    asset.fileDescriptor,
                    asset.startOffset,
                    asset.length
                )

                player.setOnPreparedListener { preparedPlayer ->
                    if (mediaPlayer === preparedPlayer) {
                        try {
                            preparedPlayer.start()
                            isPlaying = true
                            _playbackState.value = ReferencePlaybackState(
                                status = ReferencePlaybackStatus.PLAYING,
                                chord = chord
                            )
                        } catch (e: Exception) {
                            isPlaying = false
                            mediaPlayer = null
                            _playbackState.value = ReferencePlaybackState(
                                status = ReferencePlaybackStatus.ERROR,
                                chord = chord,
                                errorMessage = e.localizedMessage ?: "Failed to start playback"
                            )
                            releaseSafely(preparedPlayer)
                        }
                    } else {
                        releaseSafely(preparedPlayer)
                    }
                }

                player.setOnCompletionListener { completedPlayer ->
                    if (mediaPlayer === completedPlayer) {
                        mediaPlayer = null
                        isPlaying = false
                        _playbackState.value = ReferencePlaybackState(
                            status = ReferencePlaybackStatus.COMPLETED,
                            chord = chord
                        )
                    }
                    releaseSafely(completedPlayer)
                }

                player.setOnErrorListener { failedPlayer, what, extra ->
                    if (mediaPlayer === failedPlayer) {
                        mediaPlayer = null
                        isPlaying = false
                        _playbackState.value = ReferencePlaybackState(
                            status = ReferencePlaybackStatus.ERROR,
                            chord = chord,
                            errorMessage = "Playback error occurred (code: $what, extra: $extra)"
                        )
                    }
                    releaseSafely(failedPlayer)
                    true
                }

                player.prepareAsync()
            }

            Result.success(Unit)

        } catch (e: Exception) {
            if (mediaPlayer === newPlayer) {
                mediaPlayer = null
            }
            isPlaying = false
            releaseSafely(newPlayer)

            _playbackState.value = ReferencePlaybackState(
                status = ReferencePlaybackStatus.ERROR,
                chord = chord,
                errorMessage = e.localizedMessage ?: "Failed to prepare reference audio"
            )

            Result.failure(e)
        }
    }

    /**
     * Stops current playback and releases the MediaPlayer resource.
     */
    fun stop() {
        val player = mediaPlayer
        val currentChord = _playbackState.value.chord

        mediaPlayer = null
        isPlaying = false

        if (player != null) {
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Exception) {
                // Continue releasing player safely
            }
            releaseSafely(player)
        }

        _playbackState.value = ReferencePlaybackState(
            status = ReferencePlaybackStatus.STOPPED,
            chord = currentChord
        )
    }

    /**
     * Releases all playback resources.
     */
    fun release() {
        stop()
        _playbackState.value = ReferencePlaybackState(status = ReferencePlaybackStatus.IDLE)
    }

    /**
     * Safely releases a MediaPlayer instance.
     */
    private fun releaseSafely(player: MediaPlayer?) {
        if (player == null) return
        try {
            player.release()
        } catch (_: Exception) {
            // Resource may already have been released.
        }
    }
}
