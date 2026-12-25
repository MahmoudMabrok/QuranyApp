package education.mahmoud.quranyapp.feature.listen

/**
 * Human-readable preset lines (no Android types), for UI and tests.
 */
object ListenMemorizationPresetLabels {
    fun rangeLine(
        preset: ListenMemorizationPreset,
        suraName: (Int) -> String,
    ): String {
        val start = suraName(preset.startSura).ifEmpty { preset.startSura.toString() }
        val end = suraName(preset.endSura).ifEmpty { preset.endSura.toString() }
        return "$start (${preset.startAyah}) — $end (${preset.endAyah})"
    }

    fun repeatsLine(preset: ListenMemorizationPreset): String =
        "${preset.ayahRepeat} / ${preset.groupRepeat} / ${preset.rangeRepeat}"
}