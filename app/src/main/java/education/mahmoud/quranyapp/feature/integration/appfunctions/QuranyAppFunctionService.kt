package education.mahmoud.quranyapp.feature.integration.appfunctions

import android.app.Application
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionElementNotFoundException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import education.mahmoud.quranyapp.datalayer.QuranRepository
import education.mahmoud.quranyapp.feature.integration.AyahReference
import education.mahmoud.quranyapp.feature.integration.IntegrationIntents
import education.mahmoud.quranyapp.feature.integration.QuranIntegrationBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext

/**
 * Exposes QuranyApp to on-device AI agents (Gemini AppFunctions, API 36+).
 * The Jetpack library no-ops on older releases; this class is only registered on supported devices.
 */
@RequiresApi(Build.VERSION_CODES.BAKLAVA)
@AppFunctionServiceEntryPoint(
    serviceName = "QuranyAppFunctionService",
    appFunctionXmlFileName = "qurany_app_function_service",
)
abstract class BaseQuranyAppFunctionService : AppFunctionService() {

    private val repository: QuranRepository
        get() = GlobalContext.get().get()

    private val bridge: QuranIntegrationBridge
        get() = QuranIntegrationBridge(repository)

    /**
     * Opens the Madinah mushaf reader on a specific surah and ayah.
     *
     * @param params 1-based surah index (1–114) and ayah number within that surah.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun openAyah(params: OpenAyahParams): ActionMessage = withContext(Dispatchers.IO) {
        val surah = params.surah
        val ayah = params.ayah
        when (val validated = bridge.validateAyah(surah, ayah)) {
            is AyahReference.Result.ValidSurahAyah -> {
                launchActivity(IntegrationIntents.openMushafAyah(application(), surah, ayah))
                ActionMessage(
                    bridge.describeOpenAyah(surah, ayah)?.message
                        ?: "Opened surah $surah ayah $ayah.",
                )
            }
            is AyahReference.Result.InvalidSurah ->
                throw AppFunctionInvalidArgumentException("Surah must be between 1 and 114.")
            is AyahReference.Result.InvalidAyah ->
                throw AppFunctionInvalidArgumentException(
                    "Ayah $ayah is out of range for surah $surah (max ${validated.maxAyah}).",
                )
            else -> throw AppFunctionInvalidArgumentException("Invalid surah or ayah.")
        }
    }

    /**
     * Searches Quran ayah text (diacritics-insensitive) and returns matching ayahs.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun searchQuran(params: SearchQuranParams): SearchQuranResponse = withContext(Dispatchers.IO) {
        val query = params.query?.trim().orEmpty()
        if (query.isEmpty()) {
            throw AppFunctionInvalidArgumentException("Search query must not be empty.")
        }
        val limit = QuranIntegrationBridge.DEFAULT_SEARCH_LIMIT
        val hits = bridge.searchQuran(query, limit)
        SearchQuranResponse(hits.map(::toHit))
    }

    /** Returns the Uthmani ayah text for a surah/ayah pair. */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getAyahText(params: SurahAyahParams): AyahTextResponse = withContext(Dispatchers.IO) {
        val summary = bridge.getAyahSummary(params.surah, params.ayah)
            ?: throw ayahNotFound(params.surah, params.ayah)
        AyahTextResponse(summary.surah, summary.surahName, summary.ayah, summary.text)
    }

    /**
     * Returns downloaded tafsir (tafseer) for an ayah when the user has fetched it in the app.
     * If tafsir is not on device, [TafsirResponse.available] is false.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getTafsir(params: SurahAyahParams): TafsirResponse = withContext(Dispatchers.IO) {
        when (bridge.validateAyah(params.surah, params.ayah)) {
            is AyahReference.Result.ValidSurahAyah -> {
                val text = bridge.getTafsir(params.surah, params.ayah)
                TafsirResponse(
                    surah = params.surah,
                    ayah = params.ayah,
                    tafsir = text.orEmpty(),
                    available = !text.isNullOrBlank(),
                )
            }
            else -> throw ayahNotFound(params.surah, params.ayah)
        }
    }

    /** Last saved mushaf page and reading-log progress toward completing the Quran (604 pages). */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getReadingProgress(): ReadingProgressResponse = withContext(Dispatchers.IO) {
        val p = bridge.readingProgress()
        ReadingProgressResponse(
            lastReadPage = p.lastReadPage,
            pagesReadToday = p.pagesReadToday,
            uniquePagesLogged = p.uniquePagesLogged,
            khatmaPercent = p.khatmaPercent,
        )
    }

    /** Opens the reader at the last saved reading position, if any. */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun continueReading(): ActionMessage = withContext(Dispatchers.IO) {
        val page = bridge.continueReadingPage()
            ?: throw AppFunctionElementNotFoundException("No saved reading position yet.")
        launchActivity(IntegrationIntents.openContinueReading(application(), page))
        ActionMessage(bridge.describeContinueReading()?.message ?: "Continuing from page $page.")
    }

    /**
     * Opens the Listen screen for a full surah recitation with an optional reciter id
     * (`ar.alafasy`, `ar.husary`, etc.).
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun playRecitation(params: PlayRecitationParams): ActionMessage = withContext(Dispatchers.IO) {
        when (bridge.validateSurahOpen(params.surah)) {
            is AyahReference.Result.ValidSurah -> {
                launchActivity(
                    IntegrationIntents.openListen(application(), params.surah, params.reciter),
                )
                ActionMessage("Opened recitation for surah ${params.surah}.")
            }
            else -> throw AppFunctionInvalidArgumentException("Surah must be between 1 and 114.")
        }
    }

    /** Saves a mushaf bookmark for the given surah/ayah (page bookmark in the app's Room database). */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun addBookmark(params: AddBookmarkParams): ActionMessage = withContext(Dispatchers.IO) {
        if (!bridge.addBookmark(params.surah, params.ayah)) {
            throw AppFunctionInvalidArgumentException("Invalid surah or ayah for bookmark.")
        }
        ActionMessage("Bookmark added for ${params.surah}:${params.ayah}.")
    }

    private fun toHit(summary: QuranIntegrationBridge.AyahSummary) = AyahHit(
        surah = summary.surah,
        surahName = summary.surahName,
        ayah = summary.ayah,
        page = summary.page,
        text = summary.text,
    )

    private fun ayahNotFound(surah: Int, ayah: Int) =
        AppFunctionElementNotFoundException("No ayah found for $surah:$ayah.")

    private fun application(): Application = GlobalContext.get().get()

    private fun launchActivity(intent: Intent) {
        application().startActivity(intent)
    }
}