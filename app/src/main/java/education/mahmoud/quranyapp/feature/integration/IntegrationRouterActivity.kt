package education.mahmoud.quranyapp.feature.integration

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.feature.ayahs_search.SearchText
import education.mahmoud.quranyapp.datalayer.QuranRepository
import org.koin.android.ext.android.inject

/**
 * Trampoline for `qurany://` deep links and documented [IntegrationIntents] actions.
 * Validates input, shows a short error when invalid, and forwards to the real screen.
 */
class IntegrationRouterActivity : AppCompatActivity() {

    private val repository: QuranRepository by inject()
    private val bridge by lazy { QuranIntegrationBridge(repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        when (val route = routeFrom(intent)) {
            is Route.OpenAyah -> launchAyah(route.surah, route.ayah)
            is Route.OpenSurah -> launchSurah(route.surah)
            is Route.Search -> launchSearch(route.query)
            Route.ContinueReading -> launchContinue()
            is Route.PlayRecitation -> launchListen(route.surah, route.reciterId)
            Route.Invalid -> {
                Toast.makeText(this, R.string.integration_invalid_link, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private sealed class Route {
        data class OpenAyah(val surah: Int, val ayah: Int) : Route()
        data class OpenSurah(val surah: Int) : Route()
        data class Search(val query: String) : Route()
        data object ContinueReading : Route()
        data class PlayRecitation(val surah: Int, val reciterId: String?) : Route()
        data object Invalid : Route()
    }

    private fun routeFrom(intent: Intent?): Route {
        if (intent == null) return Route.Invalid
        intent.data?.toString()?.let { uri ->
            return when (val dest = DeepLinkParser.parse(uri)) {
                is DeepLinkParser.Destination.OpenAyah -> Route.OpenAyah(dest.surah, dest.ayah)
                is DeepLinkParser.Destination.OpenSurah -> Route.OpenSurah(dest.surah)
                is DeepLinkParser.Destination.Search -> Route.Search(dest.query)
                DeepLinkParser.Destination.ContinueReading -> Route.ContinueReading
                is DeepLinkParser.Destination.PlayRecitation ->
                    Route.PlayRecitation(dest.surah, dest.reciterId)
                DeepLinkParser.Destination.Unrecognized -> Route.Invalid
            }
        }
        return when (intent.action) {
            IntegrationIntents.ACTION_OPEN_AYAH -> {
                val surah = intent.getIntExtra(IntegrationIntents.EXTRA_SURAH, -1)
                val ayah = intent.getIntExtra(IntegrationIntents.EXTRA_AYAH, -1)
                Route.OpenAyah(surah, ayah)
            }
            IntegrationIntents.ACTION_OPEN_SURAH ->
                Route.OpenSurah(intent.getIntExtra(IntegrationIntents.EXTRA_SURAH, -1))
            IntegrationIntents.ACTION_SEARCH_QURAN -> {
                val q = intent.getStringExtra(IntegrationIntents.EXTRA_QUERY).orEmpty()
                Route.Search(q)
            }
            IntegrationIntents.ACTION_CONTINUE_READING -> Route.ContinueReading
            IntegrationIntents.ACTION_PLAY_RECITATION -> Route.PlayRecitation(
                intent.getIntExtra(IntegrationIntents.EXTRA_SURAH, -1),
                intent.getStringExtra(IntegrationIntents.EXTRA_RECITER),
            )
            else -> Route.Invalid
        }
    }

    private fun launchAyah(surah: Int, ayah: Int) {
        if (bridge.validateAyah(surah, ayah) !is AyahReference.Result.ValidSurahAyah) {
            invalid()
            return
        }
        startActivity(IntegrationIntents.openMushafAyah(this, surah, ayah))
        finish()
    }

    private fun launchSurah(surah: Int) {
        if (bridge.validateSurahOpen(surah) !is AyahReference.Result.ValidSurah) {
            invalid()
            return
        }
        startActivity(IntegrationIntents.openMushafSurah(this, surah))
        finish()
    }

    private fun launchSearch(query: String) {
        if (SearchText.normalizeQuery(query).isEmpty()) {
            invalid()
            return
        }
        startActivity(IntegrationIntents.openSearch(this, query))
        finish()
    }

    private fun launchContinue() {
        val page = bridge.continueReadingPage()
        if (page == null) {
            Toast.makeText(this, R.string.integration_no_last_read, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        startActivity(IntegrationIntents.openContinueReading(this, page))
        finish()
    }

    private fun launchListen(surah: Int, reciterId: String?) {
        if (bridge.validateSurahOpen(surah) !is AyahReference.Result.ValidSurah) {
            invalid()
            return
        }
        startActivity(IntegrationIntents.openListen(this, surah, reciterId))
        finish()
    }

    private fun invalid() {
        Toast.makeText(this, R.string.integration_invalid_link, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        const val EXTRA_INTEGRATION_SEARCH_QUERY = "integration_search_query"
    }
}