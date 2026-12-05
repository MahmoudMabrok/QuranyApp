package education.mahmoud.quranyapp.feature.integration.appfunctions

import androidx.appfunctions.AppFunctionSerializable

@AppFunctionSerializable(isDescribedByKDoc = true)
data class OpenAyahParams(val surah: Int, val ayah: Int)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class SurahAyahParams(val surah: Int, val ayah: Int)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class SearchQuranParams(val query: String)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class PlayRecitationParams(
    val surah: Int,
    /** Reciter id from alquran.cloud (for example `ar.alafasy`). Null uses the in-app default. */
    val reciter: String? = null,
)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class AddBookmarkParams(val surah: Int, val ayah: Int)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class ActionMessage(val message: String)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class AyahHit(
    val surah: Int,
    val surahName: String,
    val ayah: Int,
    val page: Int,
    val text: String,
)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class SearchQuranResponse(val results: List<AyahHit>)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class AyahTextResponse(val surah: Int, val surahName: String, val ayah: Int, val text: String)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class TafsirResponse(
    val surah: Int,
    val ayah: Int,
    val tafsir: String,
    val available: Boolean,
)

@AppFunctionSerializable(isDescribedByKDoc = true)
data class ReadingProgressResponse(
    val lastReadPage: Int?,
    val pagesReadToday: Int,
    val uniquePagesLogged: Int,
    /** Approximate Quran completion from unique pages ever logged in the reading log (out of 604). */
    val khatmaPercent: Int,
)