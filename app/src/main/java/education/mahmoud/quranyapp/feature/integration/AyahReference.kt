package education.mahmoud.quranyapp.feature.integration

import education.mahmoud.quranyapp.feature.gotoscreen.GoToInput

/**
 * Surah / ayah / page bounds for third-party entry points (deep links, AppFunctions).
 * Ayah maxima come from the caller so unit tests stay offline.
 */
object AyahReference {

    const val SURAH_COUNT = GoToInput.SURA_COUNT
    const val PAGE_COUNT = GoToInput.PAGE_COUNT

    sealed class Result {
        data class ValidSurahAyah(val surah: Int, val ayah: Int) : Result()
        data class ValidPage(val page: Int) : Result()
        data class ValidSurah(val surah: Int) : Result()
        data class InvalidSurah(val surah: Int) : Result()
        data class InvalidAyah(val surah: Int, val ayah: Int, val maxAyah: Int) : Result()
        data object InvalidPage : Result()
    }

    fun validateSurah(surah: Int): Result = when {
        surah in 1..SURAH_COUNT -> Result.ValidSurah(surah)
        else -> Result.InvalidSurah(surah)
    }

    fun validatePage(page: Int): Result = when {
        page in 1..PAGE_COUNT -> Result.ValidPage(page)
        else -> Result.InvalidPage
    }

  /**
     * @param maxAyahInSurah number of ayahs in [surah] (1-based surah index); use 0 when unknown.
     */
    fun validateSurahAyah(surah: Int, ayah: Int, maxAyahInSurah: Int): Result {
        val surahResult = validateSurah(surah)
        if (surahResult !is Result.ValidSurah) return surahResult
        if (ayah < 1) return Result.InvalidAyah(surah, ayah, maxAyahInSurah)
        if (maxAyahInSurah > 0 && ayah > maxAyahInSurah) {
            return Result.InvalidAyah(surah, ayah, maxAyahInSurah)
        }
        return Result.ValidSurahAyah(surah, ayah)
    }
}