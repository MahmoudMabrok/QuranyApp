package education.mahmoud.quranyapp.feature.listen

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/** Persists recent memorization presets across app restarts. */
class ListenPresetStore(
    private val preferences: SharedPreferences,
    private val gson: Gson = Gson(),
) {
    fun load(): List<ListenMemorizationPreset> {
        val json = preferences.getString(KEY, null) ?: return emptyList()
        val type = object : TypeToken<List<ListenMemorizationPreset>>() {}.type
        return runCatching { gson.fromJson<List<ListenMemorizationPreset>>(json, type) }.getOrElse { emptyList() }
            .sortedByDescending { it.createdAt }
    }

    fun saveAll(presets: List<ListenMemorizationPreset>) {
        val trimmed = presets
            .sortedByDescending { it.createdAt }
            .take(ListenMemorizationPreset.MAX_HISTORY)
        preferences.edit().putString(KEY, gson.toJson(trimmed)).apply()
    }

    /** Prepends [preset], drops exact duplicates (same fingerprint), caps history size. */
    fun remember(preset: ListenMemorizationPreset): List<ListenMemorizationPreset> {
        val withoutDupes = load().filter { it.fingerprint() != preset.fingerprint() && it.id != preset.id }
        val updated = listOf(preset) + withoutDupes
        saveAll(updated)
        return updated.take(ListenMemorizationPreset.MAX_HISTORY)
    }

    fun remove(id: String): List<ListenMemorizationPreset> {
        val updated = load().filter { it.id != id }
        saveAll(updated)
        return updated
    }

    private companion object {
        const val KEY = "listen_memorization_presets"
    }
}