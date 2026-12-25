package education.mahmoud.quranyapp.feature.listen

/**
 * One saved listen session (memorization or standard), kept in the combined session log.
 */
data class ListenSessionRecord(
    val id: String,
    val listenMode: ListenMode,
    val startSura: Int,
    val startAyah: Int,
    val endSura: Int,
    val endAyah: Int,
    val reciterIds: List<String>,
    val createdAt: Long,
    val repeatEach: Int = 1,
    val repeatAll: Int = 1,
    val sessionMode: SessionMode = SessionMode.CHUNK,
    val chunkSize: Int = ListenInput.DEFAULT_CHUNK_SIZE,
    val memAyahRepeat: Int = 1,
    val memGroupRepeat: Int = 1,
    val memRangeRepeat: Int = 1,
) {
    fun fingerprint(): String = buildString {
        append(listenMode.name)
        append('|')
        append(listOf(startSura, startAyah, endSura, endAyah, reciterIds.joinToString(",")))
        append('|')
        if (listenMode == ListenMode.MEMORIZATION) {
            append(listOf(memAyahRepeat, memGroupRepeat, memRangeRepeat).joinToString(","))
        } else {
            append(listOf(repeatEach, repeatAll, sessionMode.name, chunkSize).joinToString(","))
        }
    }

    fun toForm(): ListenInput.Form {
        val reciters = reciterIds.map { Reciter.fromId(it) }.toSet().ifEmpty { setOf(Reciter.ALAFASY) }
        val base = ListenInput.Form(
            startSura = startSura,
            startAyah = if (startAyah == 1) "" else startAyah.toString(),
            endSura = endSura,
            endAyah = endAyah.toString(),
            listenMode = listenMode,
            selectedReciters = if (listenMode == ListenMode.MEMORIZATION) {
                setOf(reciters.first())
            } else {
                reciters
            },
        )
        return when (listenMode) {
            ListenMode.MEMORIZATION -> base.copy(
                memAyahRepeat = memAyahRepeat.toString(),
                memGroupRepeat = memGroupRepeat.toString(),
                memRangeRepeat = memRangeRepeat.toString(),
            )
            ListenMode.STANDARD -> base.copy(
                repeatEach = repeatEach.toString(),
                repeatAll = repeatAll.toString(),
                sessionMode = sessionMode,
                chunkSize = chunkSize.toString(),
            )
        }.let { ListenInput.coerceMemorizationReciter(it) }
    }

    companion object {
        const val MAX_HISTORY = 20

        fun fromRange(range: ListenInput.Range, createdAt: Long = System.currentTimeMillis()): ListenSessionRecord {
            val reciterIds = when (range.listenMode) {
                ListenMode.MEMORIZATION -> listOf(range.memorizationReciter().id)
                ListenMode.STANDARD -> range.selectedReciters.map { it.id }
            }
            return ListenSessionRecord(
                id = createdAt.toString(),
                listenMode = range.listenMode,
                startSura = range.startSura,
                startAyah = range.startAyah,
                endSura = range.endSura,
                endAyah = range.endAyah,
                reciterIds = reciterIds,
                createdAt = createdAt,
                repeatEach = range.repeatEach,
                repeatAll = range.repeatAll,
                sessionMode = range.sessionMode,
                chunkSize = range.chunkSize,
                memAyahRepeat = range.memAyahRepeat,
                memGroupRepeat = range.memGroupRepeat,
                memRangeRepeat = range.memRangeRepeat,
            )
        }

        fun fromMemorizationPreset(preset: ListenMemorizationPreset): ListenSessionRecord = ListenSessionRecord(
            id = preset.id,
            listenMode = ListenMode.MEMORIZATION,
            startSura = preset.startSura,
            startAyah = preset.startAyah,
            endSura = preset.endSura,
            endAyah = preset.endAyah,
            reciterIds = listOf(preset.reciterId),
            createdAt = preset.createdAt,
            memAyahRepeat = preset.ayahRepeat,
            memGroupRepeat = preset.groupRepeat,
            memRangeRepeat = preset.rangeRepeat,
        )
    }
}