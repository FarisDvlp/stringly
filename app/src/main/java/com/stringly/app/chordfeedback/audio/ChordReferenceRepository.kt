package com.stringly.app.chordfeedback.audio

import android.content.Context
import com.stringly.app.chordfeedback.model.ChordDefinition
import com.stringly.app.chordfeedback.model.ChordDefinitions
import com.stringly.app.chordfeedback.model.ChordReferenceMetadata

class ChordReferenceRepository(private val context: Context) {

    /**
     * Checks if a genuine recording audio asset exists in assets.
     */
    fun isAudioAvailable(chord: ChordDefinition): Boolean {
        return try {
            val afd = context.assets.openFd(chord.audioAssetPath)
            afd.close()
            true
        } catch (_: Exception) {
            try {
                val stream = context.assets.open(chord.audioAssetPath)
                stream.close()
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    /**
     * Returns metadata list for all 7 Major chords, flagging audio availability.
     */
    fun getAvailableAudioMetadata(): List<ChordReferenceMetadata> {
        return ChordDefinitions.SEVEN_MAJOR_CHORDS.map { chord ->
            ChordReferenceMetadata(
                chordName = chord.rootNote,
                fullName = chord.fullName,
                assetPath = chord.audioAssetPath,
                isAudioAvailable = isAudioAvailable(chord)
            )
        }
    }

    /**
     * Returns the list of missing reference audio asset paths.
     */
    fun getMissingAssets(): List<String> {
        return ChordDefinitions.SEVEN_MAJOR_CHORDS
            .filter { !isAudioAvailable(it) }
            .map { it.audioAssetPath }
    }
}
