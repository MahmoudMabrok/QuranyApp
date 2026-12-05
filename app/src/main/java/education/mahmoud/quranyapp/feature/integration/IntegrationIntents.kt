package education.mahmoud.quranyapp.feature.integration

import android.content.Context
import android.content.Intent
import android.net.Uri
import education.mahmoud.quranyapp.feature.home_Activity.HomeActivity
import education.mahmoud.quranyapp.feature.listen.ListenActivity
import education.mahmoud.quranyapp.feature.showSuraAyas.mushaftext.MushafTextActivity
import education.mahmoud.quranyapp.utils.Constants

/** Documented intent actions and helpers for third-party apps (no signature permission). */
object IntegrationIntents {

    const val ACTION_OPEN_AYAH = "education.mahmoud.quranyapp.action.OPEN_AYAH"
    const val ACTION_OPEN_SURAH = "education.mahmoud.quranyapp.action.OPEN_SURAH"
    const val ACTION_SEARCH_QURAN = "education.mahmoud.quranyapp.action.SEARCH_QURAN"
    const val ACTION_CONTINUE_READING = "education.mahmoud.quranyapp.action.CONTINUE_READING"
    const val ACTION_PLAY_RECITATION = "education.mahmoud.quranyapp.action.PLAY_RECITATION"

    const val EXTRA_SURAH = "surah"
    const val EXTRA_AYAH = "ayah"
    const val EXTRA_QUERY = "query"
    const val EXTRA_RECITER = "reciter"

    fun ayahDeepLink(surah: Int, ayah: Int): Uri =
        Uri.parse("qurany://${DeepLinkParser.HOST_AYAH}/$surah/$ayah")

    fun surahDeepLink(surah: Int): Uri =
        Uri.parse("qurany://${DeepLinkParser.HOST_SURAH}/$surah")

    fun searchDeepLink(query: String): Uri =
        Uri.parse("qurany://${DeepLinkParser.HOST_SEARCH}?${DeepLinkParser.QUERY_SEARCH}=${Uri.encode(query)}")

    fun continueReadingDeepLink(): Uri =
        Uri.parse("qurany://${DeepLinkParser.HOST_CONTINUE}")

    fun listenDeepLink(surah: Int, reciterId: String? = null): Uri {
        val base = "qurany://${DeepLinkParser.HOST_LISTEN}/$surah"
        return if (reciterId.isNullOrBlank()) {
            Uri.parse(base)
        } else {
            Uri.parse("$base?${DeepLinkParser.QUERY_RECITER}=${Uri.encode(reciterId)}")
        }
    }

    fun openMushafAyah(context: Context, surah: Int, ayah: Int): Intent =
        Intent(context, MushafTextActivity::class.java).apply {
            putExtra(Constants.SURAH_GO_INDEX, surah)
            putExtra(Constants.AYAH_GO_INDEX, ayah)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openMushafSurah(context: Context, surah: Int): Intent =
        Intent(context, MushafTextActivity::class.java).apply {
            putExtra(Constants.SURAH_INDEX, surah)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openContinueReading(context: Context, lastPage: Int): Intent =
        Intent(context, MushafTextActivity::class.java).apply {
            putExtra(Constants.LAST_INDEX, lastPage)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openSearch(context: Context, query: String): Intent =
        Intent(context, HomeActivity::class.java).apply {
            putExtra(IntegrationRouterActivity.EXTRA_INTEGRATION_SEARCH_QUERY, query)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

    fun openListen(context: Context, surah: Int, reciterId: String?): Intent =
        Intent(context, ListenActivity::class.java).apply {
            putExtra(ListenActivity.EXTRA_START_SURAH, surah)
            reciterId?.let { putExtra(ListenActivity.EXTRA_RECITER_ID, it) }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
}