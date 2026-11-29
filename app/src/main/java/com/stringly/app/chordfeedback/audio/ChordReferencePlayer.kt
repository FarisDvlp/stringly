package com.stringly.app.chordfeedback.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.stringly.app.chordfeedback.model.ChordDefinition

class ChordReferencePlayer(
    private val context: Context,
    private val repository: ChordReferenceRepository = ChordReferenceRepository(context)
) {

    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false

    fun isPlayingReference(): Boolean = isPlaying

    /**
     * Plays the genuine reference recording for the selected chord.
     * Returns Result.success(Unit) if playback started, or Result.failure if the genuine recording is missing.
     * NEVER plays synthetic sine waves or fake audio.
     */
    fun playReference(chord: ChordDefinition): Result<Unit> {
        stop()

        if (!repository.isAudioAvailable(chord)) {
            return Result.failure(
                IllegalStateException("Genuine reference audio recording is missing for ${chord.fullName} (${chord.audioAssetPath})")
            )
        }

        return try {
            val afd = context.assets.openFd(chord.audioAssetPath)
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener {
                    this@ChordReferencePlayer.isPlaying = false
                }
                setOnErrorListener { _, _, _ ->
                    this@ChordReferencePlayer.isPlaying = false
                    true
                }
                prepare()
                start()
            }
            isPlaying = true
            Result.success(Unit)
        } catch (e: Exception) {
            isPlaying = false
            Result.failure(e)
        }
    }

    fun stop() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.stop()
            }
            mediaPlayer?.release()
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            isPlaying = false
        }
    }

    fun release() {
        stop()
    }
}
