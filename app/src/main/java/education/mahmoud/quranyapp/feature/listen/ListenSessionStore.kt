package education.mahmoud.quranyapp.feature.listen

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/** Combined log of memorization and standard listen sessions. */
class ListenSessionStore(
    private val preferences: SharedPreferences,
    private val gson: Gson = Gson(),
) {
    fun load(): List<ListenSessionRecord> {
        loadFromKey(KEY)?.takeIf { it.isNotEmpty() }?.let { return it }
        val legacy = loadLegacyMemorizationPresets()
        if (legacy.isEmpty()) return emptyList()
        val migrated = legacy.map { ListenSessionRecord.fromMemorizationPreset(it) }
        saveAll(migrated)
        preferences.edit().remove(LEGACY_KEY).apply()
        return migrated
    }

    fun saveAll(sessions: List<ListenSessionRecord>) {
        val trimmed = sessions
            .sortedByDescending { it.createdAt }
            .take(ListenSessionRecord.MAX_HISTORY)
        preferences.edit().putString(KEY, gson.toJson(trimmed)).apply()
    }

    fun remember(session: ListenSessionRecord): List<ListenSessionRecord> {
        val withoutDupes = load().filter {
            it.fingerprint() != session.fingerprint() && it.id != session.id
        }
        val updated = listOf(session) + withoutDupes
        saveAll(updated)
        return updated.take(ListenSessionRecord.MAX_HISTORY)
    }

    fun remove(id: String): List<ListenSessionRecord> {
        val updated = load().filter { it.id != id }
        saveAll(updated)
        return updated
    }

    private fun loadFromKey(key: String): List<ListenSessionRecord>? {
        val json = preferences.getString(key, null) ?: return null
        val type = object : TypeToken<List<ListenSessionRecord>>() {}.type
        return runCatching { gson.fromJson<List<ListenSessionRecord>>(json, type) }.getOrElse { emptyList() }
            .sortedByDescending { it.createdAt }
    }

    private fun loadLegacyMemorizationPresets(): List<ListenMemorizationPreset> {
        val json = preferences.getString(LEGACY_KEY, null) ?: return emptyList()
        val type = object : TypeToken<List<ListenMemorizationPreset>>() {}.type
        return runCatching { gson.fromJson<List<ListenMemorizationPreset>>(json, type) }.getOrElse { emptyList() }
    }

    companion object {
        const val KEY = "listen_session_log"
        const val LEGACY_KEY = "listen_memorization_presets"
    }
}