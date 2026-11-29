
package com.stringly.app.chordfeedback.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.stringly.app.chordfeedback.model.ChordDefinition

class ChordReferencePlayer(
    private val context: Context,
    private val repository: ChordReferenceRepository =
        ChordReferenceRepository(context)
) {

    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false

    fun isPlayingReference(): Boolean = isPlaying

    /**
     * Plays the genuine reference recording for the selected chord.
     *
     * Returns Result.success(Unit) if playback starts,
     * or Result.failure if the recording is missing or playback fails.
     *
     * Never plays synthetic audio.
     */
    fun playReference(chord: ChordDefinition): Result<Unit> {
        stop()

        if (!repository.isAudioAvailable(chord)) {
            return Result.failure(
                IllegalStateException(
                    "Genuine reference audio recording is missing " +
                            "for ${chord.fullName} (${chord.audioAssetPath})"
                )
            )
        }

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

                player.setOnCompletionListener { completedPlayer ->
                    if (mediaPlayer === completedPlayer) {
                        mediaPlayer = null
                        isPlaying = false
                    }

                    releaseSafely(completedPlayer)
                }

                player.setOnErrorListener { failedPlayer, _, _ ->
                    if (mediaPlayer === failedPlayer) {
                        mediaPlayer = null
                        isPlaying = false
                    }

                    releaseSafely(failedPlayer)
                    true
                }

                player.prepare()
                player.start()

                isPlaying = true
            }

            Result.success(Unit)

        } catch (e: Exception) {
            if (mediaPlayer === newPlayer) {
                mediaPlayer = null
            }

            isPlaying = false
            releaseSafely(newPlayer)

            Result.failure(e)
        }
    }

    /**
     * Stops current playback and releases the MediaPlayer resource.
     */
    fun stop() {
        val player = mediaPlayer

        mediaPlayer = null
        isPlaying = false

        if (player != null) {
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Exception) {
                // Continue releasing the player.
            }

            releaseSafely(player)
        }
    }

    /**
     * Releases all playback resources.
     */
    fun release() {
        stop()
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
