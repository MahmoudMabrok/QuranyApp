package education.mahmoud.quranyapp.feature.integration

import education.mahmoud.quranyapp.datalayer.QuranRepository
import education.mahmoud.quranyapp.datalayer.local.room.BookmarkItem
import education.mahmoud.quranyapp.feature.ayahs_search.SearchText
import education.mahmoud.quranyapp.feature.listen.Reciter
import education.mahmoud.quranyapp.utils.Data
import education.mahmoud.quranyapp.utils.DateOperation

/**
 * App-agnostic Quran operations shared by AppFunctions, deep links, and tests.
 */
class QuranIntegrationBridge(private val repository: QuranRepository) {

    data class AyahSummary(
        val surah: Int,
        val surahName: String,
        val ayah: Int,
        val page: Int,
        val text: String,
    )

    data class ReadingProgress(
        val lastReadPage: Int?,
        val pagesReadToday: Int,
        val uniquePagesLogged: Int,
        val khatmaPercent: Int,
    )

    data class OpenResult(val message: String)

    private fun surahName(surah: Int): String = Data.SURA_NAMES.getOrNull(surah - 1).orEmpty()

    private fun maxAyah(surah: Int): Int =
        repository.suras.firstOrNull { it.index == surah }?.numOfAyahs ?: 0

    fun validateAyah(surah: Int, ayah: Int): AyahReference.Result =
        AyahReference.validateSurahAyah(surah, ayah, maxAyah(surah))

    fun getAyahSummary(surah: Int, ayah: Int): AyahSummary? {
        when (val valid = validateAyah(surah, ayah)) {
            is AyahReference.Result.ValidSurahAyah -> {
                val item = runCatching {
                    repository.getAyahByInSurahIndex(valid.surah, valid.ayah)
                }.getOrNull() ?: return null
                return AyahSummary(
                    surah = item.surahIndex,
                    surahName = surahName(item.surahIndex),
                    ayah = item.ayahInSurahIndex,
                    page = item.pageNum,
                    text = item.text,
                )
            }
            else -> return null
        }
    }

    fun getAyahText(surah: Int, ayah: Int): String? = getAyahSummary(surah, ayah)?.text

    fun getTafsir(surah: Int, ayah: Int): String? {
        when (validateAyah(surah, ayah)) {
            is AyahReference.Result.ValidSurahAyah -> {
                val item = runCatching {
                    repository.getAyahByInSurahIndex(surah, ayah)
                }.getOrNull() ?: return null
                return item.tafseer.trim().ifEmpty { null }
            }
            else -> return null
        }
    }

    fun searchQuran(query: String, limit: Int = DEFAULT_SEARCH_LIMIT): List<AyahSummary> {
        val normalized = SearchText.normalizeQuery(query)
        if (normalized.isEmpty()) return emptyList()
        return repository.getAyahByAyahText(normalized)
            .take(limit.coerceIn(1, MAX_SEARCH_LIMIT))
            .map { item ->
                AyahSummary(
                    surah = item.surahIndex,
                    surahName = surahName(item.surahIndex),
                    ayah = item.ayahInSurahIndex,
                    page = item.pageNum,
                    text = item.text,
                )
            }
    }

    fun readingProgress(): ReadingProgress {
        val last = repository.latestRead
        val lastPage = if (last in 1..AyahReference.PAGE_COUNT) last else null
        val allPages = repository.readLog
            .flatMap { it.pages.orEmpty() }
            .filter { it in 1..AyahReference.PAGE_COUNT }
            .toSet()
        val todayStr = DateOperation.getCurrentDateAsString()
        val todayPages = repository.getLReadLogByDate(todayStr)?.pages?.size ?: 0
        val unique = allPages.size
        val percent = if (unique <= 0) 0 else ((unique * 100.0) / AyahReference.PAGE_COUNT).toInt()
        return ReadingProgress(
            lastReadPage = lastPage,
            pagesReadToday = todayPages,
            uniquePagesLogged = unique,
            khatmaPercent = percent.coerceIn(0, 100),
        )
    }

    fun continueReadingPage(): Int? = readingProgress().lastReadPage

    fun addBookmark(surah: Int, ayah: Int): Boolean {
        when (val valid = validateAyah(surah, ayah)) {
            is AyahReference.Result.ValidSurahAyah -> {
                val item = repository.getAyahByInSurahIndex(valid.surah, valid.ayah)
                val bookmark = BookmarkItem(
                    System.currentTimeMillis(),
                    item.ayahIndex,
                    item.pageNum,
                    surahName(valid.surah),
                )
                bookmark.setAyahNum(valid.ayah)
                repository.addBookmark(bookmark)
                return true
            }
            else -> return false
        }
    }

    fun resolveReciter(reciterId: String?): Reciter = Reciter.fromId(reciterId)

    fun describeOpenAyah(surah: Int, ayah: Int): OpenResult? {
        val summary = getAyahSummary(surah, ayah) ?: return null
        return OpenResult("Opened ${summary.surahName} $surah:${summary.ayah} (page ${summary.page}).")
    }

    fun describeContinueReading(): OpenResult? {
        val page = continueReadingPage() ?: return null
        return OpenResult("Continuing from mushaf page $page.")
    }

    fun validateSurahOpen(surah: Int): AyahReference.Result = AyahReference.validateSurah(surah)

    fun validatePage(page: Int): AyahReference.Result = AyahReference.validatePage(page)

    companion object {
        const val DEFAULT_SEARCH_LIMIT = 25
        const val MAX_SEARCH_LIMIT = 50
    }
}