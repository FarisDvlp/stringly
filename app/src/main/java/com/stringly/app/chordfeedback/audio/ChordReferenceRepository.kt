
package com.stringly.app.chordfeedback.audio

import android.content.Context
import com.stringly.app.chordfeedback.model.ChordDefinition
import com.stringly.app.chordfeedback.model.ChordDefinitions
import com.stringly.app.chordfeedback.model.ChordReferenceMetadata

class ChordReferenceRepository(private val context: Context) {

    /**
     * Checks whether a genuine reference audio asset exists.
     *
     * WAV assets are expected to be uncompressed so they can be
     * accessed consistently through AssetManager.openFd().
     */
    fun isAudioAvailable(chord: ChordDefinition): Boolean {
        return try {
            context.assets.openFd(chord.audioAssetPath).use {
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Returns metadata for all seven Major chords,
     * including their audio availability.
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
