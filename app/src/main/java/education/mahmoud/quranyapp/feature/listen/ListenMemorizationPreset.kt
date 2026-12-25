package education.mahmoud.quranyapp.feature.listen

/**
 * A saved memorization listen configuration (range, reciter, repeat counts).
 * [id] is stable for removal; [createdAt] orders recent history.
 */
data class ListenMemorizationPreset(
    val id: String,
    val startSura: Int,
    val startAyah: Int,
    val endSura: Int,
    val endAyah: Int,
    val reciterId: String,
    val ayahRepeat: Int,
    val groupRepeat: Int,
    val rangeRepeat: Int,
    val createdAt: Long,
) {
    fun fingerprint(): String = listOf(
        startSura,
        startAyah,
        endSura,
        endAyah,
        reciterId,
        ayahRepeat,
        groupRepeat,
        rangeRepeat,
    ).joinToString("|")

    fun toForm(): ListenInput.Form = ListenInput.Form(
        startSura = startSura,
        startAyah = if (startAyah == 1) "" else startAyah.toString(),
        endSura = endSura,
        endAyah = endAyah.toString(),
        listenMode = ListenMode.MEMORIZATION,
        memAyahRepeat = ayahRepeat.toString(),
        memGroupRepeat = groupRepeat.toString(),
        memRangeRepeat = rangeRepeat.toString(),
        selectedReciters = setOf(Reciter.fromId(reciterId)),
    )

    companion object {
        const val MAX_HISTORY = 20

        fun fromRange(range: ListenInput.Range, createdAt: Long = System.currentTimeMillis()): ListenMemorizationPreset {
            val reciter = range.memorizationReciter()
            return ListenMemorizationPreset(
                id = createdAt.toString(),
                startSura = range.startSura,
                startAyah = range.startAyah,
                endSura = range.endSura,
                endAyah = range.endAyah,
                reciterId = reciter.id,
                ayahRepeat = range.memAyahRepeat,
                groupRepeat = range.memGroupRepeat,
                rangeRepeat = range.memRangeRepeat,
                createdAt = createdAt,
            )
        }
    }
}