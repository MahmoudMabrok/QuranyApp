package education.mahmoud.quranyapp.feature.listen

/** How the Listen screen builds its playback queue. */
enum class ListenMode {
    /** Existing repeat-each / repeat-all and multi-reciter session modes. */
    STANDARD,

    /** Memorization (حفظ): per-ayah repeats, cumulative group repeats, then whole-sequence repeats. */
    MEMORIZATION,
}