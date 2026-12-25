package education.mahmoud.quranyapp.feature.listen

import education.mahmoud.quranyapp.datalayer.local.room.AyahItem
import education.mahmoud.quranyapp.feature.gotoscreen.GoToInput

/**
 * Pure validation / playlist helpers for the Listen screen (no Android types, unit tested).
 */
object ListenInput {
    const val MAX_REPEAT = 20
    const val DEFAULT_CHUNK_SIZE = 10
    const val MIN_CHUNK_SIZE = 10

    /** Raw form values as typed by the user. Empty ayah fields mean "first" / "last" ayah. */
    data class Form(
        val startSura: Int = 1,
        val startAyah: String = "",
        val endSura: Int = 1,
        val endAyah: String = "",
        val repeatEach: String = "",
        val repeatAll: String = "",
        val listenMode: ListenMode = ListenMode.STANDARD,
        val memAyahRepeat: String = "",
        val memGroupRepeat: String = "",
        val memRangeRepeat: String = "",
        val sessionMode: SessionMode = SessionMode.CHUNK,
        val chunkSize: String = DEFAULT_CHUNK_SIZE.toString(),
        val selectedReciters: Set<Reciter> = setOf(Reciter.ALAFASY),
    )

    data class Range(
        val startSura: Int,
        val startAyah: Int,
        val endSura: Int,
        val endAyah: Int,
        val repeatEach: Int,
        val repeatAll: Int,
        val listenMode: ListenMode,
        val memAyahRepeat: Int,
        val memGroupRepeat: Int,
        val memRangeRepeat: Int,
        val sessionMode: SessionMode,
        val chunkSize: Int,
        val selectedReciters: List<Reciter>,
    ) {
        fun memorizationReciter(): Reciter = selectedReciters.first()
    }

    data class Errors(
        val startAyah: Boolean = false,
        val endAyah: Boolean = false,
        val order: Boolean = false,
        val repeatEach: Boolean = false,
        val repeatAll: Boolean = false,
        val memAyahRepeat: Boolean = false,
        val memGroupRepeat: Boolean = false,
        val memRangeRepeat: Boolean = false,
        val chunkSize: Boolean = false,
        val noReciters: Boolean = false,
    ) {
        val any: Boolean
            get() = startAyah || endAyah || order || repeatEach || repeatAll ||
                memAyahRepeat || memGroupRepeat || memRangeRepeat || chunkSize || noReciters
    }

    /**
     * @param ayahCount number of ayahs of a sura (1-based index)
     * @return the resolved range (null when invalid) and the per-field errors
     */
    fun validate(form: Form, ayahCount: (Int) -> Int): Pair<Range?, Errors> {
        val startMax = ayahCount(form.startSura)
        val endMax = ayahCount(form.endSura)
        val startAyah = valueOrDefault(GoToInput.parse(form.startAyah, 1, startMax), 1)
        val endAyah = valueOrDefault(GoToInput.parse(form.endAyah, 1, endMax), endMax)
        val repeatEach = valueOrDefault(GoToInput.parse(form.repeatEach, 1, MAX_REPEAT), 1)
        val repeatAll = valueOrDefault(GoToInput.parse(form.repeatAll, 1, MAX_REPEAT), 1)
        val memAyahRepeat = valueOrDefault(GoToInput.parse(form.memAyahRepeat, 1, MAX_REPEAT), 1)
        val memGroupRepeat = valueOrDefault(GoToInput.parse(form.memGroupRepeat, 1, MAX_REPEAT), 1)
        val memRangeRepeat = valueOrDefault(GoToInput.parse(form.memRangeRepeat, 1, MAX_REPEAT), 1)
        val chunkSize = valueOrDefault(GoToInput.parse(form.chunkSize, MIN_CHUNK_SIZE, 50), DEFAULT_CHUNK_SIZE)
        val orderOk = startAyah == null || endAyah == null ||
            form.startSura < form.endSura || (form.startSura == form.endSura && startAyah <= endAyah)
        val standardRepeatsOk = form.listenMode != ListenMode.STANDARD ||
            (repeatEach != null && repeatAll != null)
        val memRepeatsOk = form.listenMode != ListenMode.MEMORIZATION ||
            (memAyahRepeat != null && memGroupRepeat != null && memRangeRepeat != null)
        val errors = Errors(
            startAyah = startAyah == null,
            endAyah = endAyah == null,
            order = !orderOk,
            repeatEach = form.listenMode == ListenMode.STANDARD && repeatEach == null,
            repeatAll = form.listenMode == ListenMode.STANDARD && repeatAll == null,
            memAyahRepeat = form.listenMode == ListenMode.MEMORIZATION && memAyahRepeat == null,
            memGroupRepeat = form.listenMode == ListenMode.MEMORIZATION && memGroupRepeat == null,
            memRangeRepeat = form.listenMode == ListenMode.MEMORIZATION && memRangeRepeat == null,
            chunkSize = form.listenMode == ListenMode.STANDARD && chunkSize == null,
            noReciters = form.selectedReciters.isEmpty(),
        )
        if (errors.any || !standardRepeatsOk || !memRepeatsOk) return null to errors
        return Range(
            form.startSura,
            requireNotNull(startAyah),
            form.endSura,
            requireNotNull(endAyah),
            repeatEach ?: 1,
            repeatAll ?: 1,
            form.listenMode,
            memAyahRepeat ?: 1,
            memGroupRepeat ?: 1,
            memRangeRepeat ?: 1,
            form.sessionMode,
            chunkSize ?: DEFAULT_CHUNK_SIZE,
            form.selectedReciters.toList(),
        ) to errors
    }

    /** Global (1..6236) ayah number from a sura index and the ayah number inside it. */
    fun globalIndex(ayahCount: (Int) -> Int, sura: Int, ayah: Int): Int =
        (1 until sura).sumOf(ayahCount) + ayah

    /** Each item repeated [repeatEach] times, then the whole list repeated [repeatAll] times. */
    fun <T> playlist(items: List<T>, repeatEach: Int, repeatAll: Int): List<T> {
        val once = items.flatMap { item -> List(repeatEach) { item } }
        return List(repeatAll) { once }.flatten()
    }

    /**
     * Memorization order: for each ayah in order, play it [ayahRepeat] times; from the second ayah
     * onward, also play the cumulative group from the first ayah through the current one
     * [groupRepeat] times. The full built sequence is then repeated [rangeRepeat] times.
     */
    fun <T> memorizationPlaylist(
        ayahs: List<T>,
        ayahRepeat: Int,
        groupRepeat: Int,
        rangeRepeat: Int,
    ): List<T> {
        if (ayahs.isEmpty() || rangeRepeat <= 0) return emptyList()

        fun oneCycle(): List<T> {
            val result = mutableListOf<T>()
            for (i in ayahs.indices) {
                repeat(ayahRepeat) { result.add(ayahs[i]) }
                if (i > 0) {
                    repeat(groupRepeat) {
                        for (j in 0..i) {
                            result.add(ayahs[j])
                        }
                    }
                }
            }
            return result
        }

        val cycle = oneCycle()
        return List(rangeRepeat) { cycle }.flatten()
    }

    /**
     * Builds a playlist of (ayah, reciter) pairs according to the session mode.
     */
    fun sessionPlaylist(
        ayahs: List<AyahItem>,
        reciters: List<Reciter>,
        mode: SessionMode,
        chunkSize: Int,
    ): List<Pair<AyahItem, Reciter>> {
        if (ayahs.isEmpty() || reciters.isEmpty()) return emptyList()
        return when (mode) {
            SessionMode.FULL -> {
                reciters.flatMap { reciter -> ayahs.map { it to reciter } }
            }
            SessionMode.CHUNK -> {
                val result = mutableListOf<Pair<AyahItem, Reciter>>()
                var reciterIndex = 0
                ayahs.chunked(chunkSize).forEach { chunk ->
                    val reciter = reciters[reciterIndex % reciters.size]
                    chunk.forEach { ayah -> result.add(ayah to reciter) }
                    reciterIndex++
                }
                result
            }
            SessionMode.PER_AYAH -> {
                ayahs.flatMap { ayah -> reciters.map { ayah to it } }
            }
        }
    }

    fun buildPlaybackQueue(
        ayahs: List<AyahItem>,
        range: Range,
    ): List<Pair<AyahItem, Reciter>> = when (range.listenMode) {
        ListenMode.STANDARD -> {
            val sessionQueue = sessionPlaylist(
                ayahs,
                range.selectedReciters,
                range.sessionMode,
                range.chunkSize,
            )
            playlist(sessionQueue, range.repeatEach, range.repeatAll)
        }
        ListenMode.MEMORIZATION -> {
            val reciter = range.memorizationReciter()
            val base = ayahs.map { it to reciter }
            memorizationPlaylist(
                base,
                range.memAyahRepeat,
                range.memGroupRepeat,
                range.memRangeRepeat,
            )
        }
    }

    /** Reciters whose audio must be present before playback starts. */
    fun recitersForDownload(range: Range): List<Reciter> = when (range.listenMode) {
        ListenMode.STANDARD -> range.selectedReciters
        ListenMode.MEMORIZATION -> listOf(range.memorizationReciter())
    }

    /**
     * Memorization allows exactly one reciter. When switching modes or picking a new chip,
     * keep the first previously selected reciter, or [Reciter.ALAFASY] if none.
     */
    fun coerceMemorizationReciter(form: Form): Form {
        if (form.listenMode != ListenMode.MEMORIZATION) return form
        val only = form.selectedReciters.toList().firstOrNull() ?: Reciter.ALAFASY
        return if (form.selectedReciters == setOf(only)) form else form.copy(selectedReciters = setOf(only))
    }

    private fun valueOrDefault(result: GoToInput.Result, default: Int): Int? = when (result) {
        GoToInput.Result.Empty -> default
        is GoToInput.Result.Valid -> result.value
        is GoToInput.Result.OutOfRange -> null
    }
}