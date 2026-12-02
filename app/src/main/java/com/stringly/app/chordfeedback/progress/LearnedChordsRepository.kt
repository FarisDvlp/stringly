package com.stringly.app.chordfeedback.progress

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.stringly.app.chordfeedback.dsp.ChordRecognitionEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

data class LearnedChordRecord(
    val chordId: String,
    val chordSymbol: String,
    val bestScore: Int,
    val learnedAtMillis: Long
)

interface LearnedChordsCache {
    fun load(uid: String): Map<String, LearnedChordRecord>
    fun save(uid: String, records: Map<String, LearnedChordRecord>)
}

/**
 * Pure Kotlin serialization and merge helpers for learned chords (JVM unit-testable).
 */
object LearnedChordsCodec {

    fun toJson(records: Map<String, LearnedChordRecord>): String {
        val root = JSONObject()
        records.values.forEach { record ->
            val obj = JSONObject()
            obj.put("chordId", record.chordId)
            obj.put("chordSymbol", record.chordSymbol)
            obj.put("bestScore", record.bestScore)
            obj.put("learnedAtMillis", record.learnedAtMillis)
            root.put(record.chordId, obj)
        }
        return root.toString()
    }

    fun fromJson(raw: String?): Map<String, LearnedChordRecord> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val root = JSONObject(raw)
            val result = LinkedHashMap<String, LearnedChordRecord>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val obj = root.optJSONObject(key) ?: continue
                val chordId = obj.optString("chordId", key).trim()
                val chordSymbol = obj.optString("chordSymbol", "").trim()
                val bestScore = obj.optInt("bestScore", 0)
                val learnedAtMillis = obj.optLong("learnedAtMillis", 0L)
                if (chordId.isNotEmpty() && chordSymbol.isNotEmpty() && bestScore >= ChordRecognitionEngine.PASSING_SCORE) {
                    result[chordId] = LearnedChordRecord(
                        chordId = chordId,
                        chordSymbol = chordSymbol,
                        bestScore = bestScore.coerceIn(0, 100),
                        learnedAtMillis = learnedAtMillis.coerceAtLeast(0L)
                    )
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun toFirestoreMap(records: Map<String, LearnedChordRecord>): Map<String, Any> {
        val map = LinkedHashMap<String, Any>()
        records.values.forEach { record ->
            map[record.chordId] = mapOf(
                "chordId" to record.chordId,
                "chordSymbol" to record.chordSymbol,
                "bestScore" to record.bestScore,
                "learnedAtMillis" to record.learnedAtMillis
            )
        }
        return map
    }

    fun fromFirestoreMap(rawMap: Map<*, *>?): Map<String, LearnedChordRecord> {
        if (rawMap == null) return emptyMap()
        val result = LinkedHashMap<String, LearnedChordRecord>()
        rawMap.forEach { (key, value) ->
            val keyStr = key as? String ?: return@forEach
            val entryMap = value as? Map<*, *> ?: return@forEach
            val chordId = (entryMap["chordId"] as? String)?.trim()?.ifEmpty { keyStr } ?: keyStr
            val chordSymbol = (entryMap["chordSymbol"] as? String)?.trim().orEmpty()
            val bestScore = (entryMap["bestScore"] as? Number)?.toInt() ?: 0
            val learnedAtMillis = (entryMap["learnedAtMillis"] as? Number)?.toLong() ?: 0L
            if (chordId.isNotEmpty() && chordSymbol.isNotEmpty() && bestScore >= ChordRecognitionEngine.PASSING_SCORE) {
                result[chordId] = LearnedChordRecord(
                    chordId = chordId,
                    chordSymbol = chordSymbol,
                    bestScore = bestScore.coerceIn(0, 100),
                    learnedAtMillis = learnedAtMillis.coerceAtLeast(0L)
                )
            }
        }
        return result
    }

    fun merge(
        local: Map<String, LearnedChordRecord>,
        remote: Map<String, LearnedChordRecord>
    ): Map<String, LearnedChordRecord> {
        val merged = LinkedHashMap<String, LearnedChordRecord>()
        val allKeys = (local.keys + remote.keys).distinct()
        for (key in allKeys) {
            val l = local[key]
            val r = remote[key]
            merged[key] = when {
                l != null && r != null -> when {
                    l.bestScore > r.bestScore -> l.copy(
                        chordId = key,
                        chordSymbol = l.chordSymbol.ifBlank { r.chordSymbol }
                    )
                    r.bestScore > l.bestScore -> r.copy(
                        chordId = key,
                        chordSymbol = r.chordSymbol.ifBlank { l.chordSymbol }
                    )
                    else -> LearnedChordRecord(
                        chordId = key,
                        chordSymbol = l.chordSymbol.ifBlank { r.chordSymbol },
                        bestScore = l.bestScore,
                        learnedAtMillis = maxOf(l.learnedAtMillis, r.learnedAtMillis)
                    )
                }
                l != null -> l
                else -> r!!
            }
        }
        return merged
    }

    fun applyAttempt(
        existing: Map<String, LearnedChordRecord>,
        chordId: String,
        chordSymbol: String,
        score: Int,
        timestampMillis: Long
    ): Map<String, LearnedChordRecord>? {
        if (score < ChordRecognitionEngine.PASSING_SCORE) return null
        val clampedScore = score.coerceIn(0, 100)
        val prev = existing[chordId]
        val updatedRecord = if (prev == null) {
            LearnedChordRecord(
                chordId = chordId,
                chordSymbol = chordSymbol,
                bestScore = clampedScore,
                learnedAtMillis = timestampMillis
            )
        } else {
            prev.copy(
                chordSymbol = chordSymbol.ifBlank { prev.chordSymbol },
                bestScore = maxOf(prev.bestScore, clampedScore),
                learnedAtMillis = if (clampedScore >= prev.bestScore) timestampMillis else prev.learnedAtMillis
            )
        }
        return LinkedHashMap(existing).apply {
            put(chordId, updatedRecord)
        }
    }
}

class SharedPreferencesLearnedChordsCache(
    context: Context
) : LearnedChordsCache {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun load(uid: String): Map<String, LearnedChordRecord> {
        val raw = prefs.getString(keyFor(uid), null)
        return LearnedChordsCodec.fromJson(raw)
    }

    override fun save(uid: String, records: Map<String, LearnedChordRecord>) {
        prefs.edit()
            .putString(keyFor(uid), LearnedChordsCodec.toJson(records))
            .apply()
    }

    private fun keyFor(uid: String): String {
        val safeUid = uid.trim().ifEmpty { GUEST_UID }
        return "learned_chords_$safeUid"
    }

    private companion object {
        const val PREFS_NAME = "stringly_learned_chords_cache"
        const val GUEST_UID = "guest"
    }
}

/**
 * Coordinates learned chord progress across local per-user cache and Firestore `users/{uid}`.
 */
class LearnedChordsRepository(
    private val cache: LearnedChordsCache,
    private val firestoreProvider: () -> FirebaseFirestore? = {
        try {
            FirebaseFirestore.getInstance()
        } catch (_: Exception) {
            null
        }
    }
) {
    private val lock = Any()
    private var activeUid: String = ""
    private var firestoreListener: ListenerRegistration? = null

    private val _learnedChords = MutableStateFlow<Map<String, LearnedChordRecord>>(emptyMap())
    val learnedChords: StateFlow<Map<String, LearnedChordRecord>> = _learnedChords.asStateFlow()

    fun setActiveUser(uid: String?) {
        val normalizedUid = uid?.trim().orEmpty()
        synchronized(lock) {
            if (activeUid == normalizedUid && (normalizedUid.isEmpty() || firestoreListener != null)) {
                return
            }

            firestoreListener?.remove()
            firestoreListener = null
            activeUid = normalizedUid

            if (normalizedUid.isEmpty()) {
                _learnedChords.value = emptyMap()
                return
            }

            // Load per-user local cache immediately for offline-first UI responsiveness
            val cached = cache.load(normalizedUid)
            _learnedChords.value = cached

            val db = firestoreProvider() ?: return
            firestoreListener = db.collection(USERS_COLLECTION)
                .document(normalizedUid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Firestore learnedChords listener error: ${error.message}")
                        return@addSnapshotListener
                    }

                    val remoteRaw = snapshot?.get(FIELD_LEARNED_CHORDS) as? Map<*, *>
                    val remoteRecords = LearnedChordsCodec.fromFirestoreMap(remoteRaw)

                    synchronized(lock) {
                        if (activeUid != normalizedUid) return@synchronized
                        val currentLocal = _learnedChords.value
                        val merged = LearnedChordsCodec.merge(currentLocal, remoteRecords)
                        _learnedChords.value = merged
                        cache.save(normalizedUid, merged)

                        // If local cache had records/higher scores missing remotely, push back
                        if (merged != remoteRecords && merged.isNotEmpty()) {
                            pushToFirestore(normalizedUid, merged)
                        }
                    }
                }
        }
    }

    /**
     * Records a chord training attempt. Only persists when [score] >= 80 (passing grade).
     * Returns true if the chord passed and was saved/updated.
     */
    fun recordChordAttempt(
        chordId: String,
        chordSymbol: String,
        score: Int,
        timestampMillis: Long = System.currentTimeMillis()
    ): Boolean {
        synchronized(lock) {
            val updated = LearnedChordsCodec.applyAttempt(
                existing = _learnedChords.value,
                chordId = chordId,
                chordSymbol = chordSymbol,
                score = score,
                timestampMillis = timestampMillis
            ) ?: return false

            _learnedChords.value = updated
            if (activeUid.isNotEmpty()) {
                cache.save(activeUid, updated)
                pushToFirestore(activeUid, updated)
            }
            return true
        }
    }

    fun isChordLearned(chordId: String): Boolean = _learnedChords.value.containsKey(chordId)

    fun getBestScore(chordId: String): Int? = _learnedChords.value[chordId]?.bestScore

    private fun pushToFirestore(uid: String, records: Map<String, LearnedChordRecord>) {
        val db = firestoreProvider() ?: return
        val payload = mapOf(
            FIELD_LEARNED_CHORDS to LearnedChordsCodec.toFirestoreMap(records),
            FIELD_LEARNED_CHORDS_COUNT to records.size
        )
        db.collection(USERS_COLLECTION)
            .document(uid)
            .set(payload, SetOptions.merge())
            .addOnFailureListener { e ->
                Log.w(TAG, "Failed to sync learned chords to Firestore: ${e.message}")
            }
    }

    private companion object {
        const val TAG = "LearnedChordsRepo"
        const val USERS_COLLECTION = "users"
        const val FIELD_LEARNED_CHORDS = "learnedChords"
        const val FIELD_LEARNED_CHORDS_COUNT = "learnedChordsCount"
    }
}

/**
 * Process-wide singleton so ChordsScreen, TabsScreen, and ProfileScreen stay reactively synced
 * and automatically follow FirebaseAuth sign-in / sign-out transitions.
 */
object LearnedChordsManager {

    @Volatile
    private var instance: LearnedChordsRepository? = null

    private var authListenerRegistered = false

    fun getInstance(context: Context): LearnedChordsRepository {
        val existing = instance
        if (existing != null) return existing

        return synchronized(this) {
            val doubleChecked = instance
            if (doubleChecked != null) return doubleChecked

            val repo = LearnedChordsRepository(
                cache = SharedPreferencesLearnedChordsCache(context.applicationContext)
            )
            instance = repo

            if (!authListenerRegistered) {
                authListenerRegistered = true
                try {
                    val auth = FirebaseAuth.getInstance()
                    repo.setActiveUser(auth.currentUser?.uid)
                    auth.addAuthStateListener { firebaseAuth ->
                        repo.setActiveUser(firebaseAuth.currentUser?.uid)
                    }
                } catch (_: Exception) {
                    // Firebase may not be initialized in isolated test environments.
                }
            }

            repo
        }
    }
}
