package education.mahmoud.quranyapp.feature.showSuraAyas.mushaftext

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.datalayer.local.room.AyahItem
import education.mahmoud.quranyapp.feature.listening_activity.AyahsListen
import education.mahmoud.quranyapp.feature.listening_activity.ListenServie
import education.mahmoud.quranyapp.feature.showSuraAyas.AyahsViewModel
import education.mahmoud.quranyapp.utils.Constants
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * Reader that draws the Madinah mushaf as text with
 * [mushaf-text](https://github.com/sherifshabans/mushaf-text): exact 15-line pages in the
 * KFGQPC Hafs font, turning right to left. Ayah ids in mushaf-text (1..6236, mushaf order)
 * are the same numbers as [AyahItem.ayahIndex], so long-press actions and highlights map
 * straight onto the app's data.
 */
class MushafTextActivity : AppCompatActivity() {

    private val model: AyahsViewModel by viewModel()
    private var currentPage = 1
    private var toast: Toast? = null
    private var listenIntent: Intent? = null
    private val readLog by lazy { ReadLogRecorder(model) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentPage = resolveStartPage()
        val reader = MushafReader(this, model, ::playAyah)
        setContent {
            val startPage = remember { currentPage }
            reader.Content(
                startPage = startPage,
                modifier = Modifier.fillMaxSize().background(reader.colors.paper)
                    .statusBarsPadding().navigationBarsPadding(),
                onPageChanged = { page ->
                    currentPage = page
                    readLog.onPageShown(page)
                },
            )
        }
    }

    /** Same entry extras as the old ShowAyahsActivity: surah, page, juz, last-read, go-to ayah. */
    private fun resolveStartPage(): Int {
        val page = when {
            intent.hasExtra(Constants.SURAH_GO_INDEX) -> {
                val surah = intent.getIntExtra(Constants.SURAH_GO_INDEX, 1)
                val ayah = intent.getIntExtra(Constants.AYAH_GO_INDEX, 1)
                model.getPageFromSurahAndAyah(surah, ayah)
            }
            intent.hasExtra(Constants.LAST_INDEX) -> {
                val latest = model.getLatestRead()
                if (latest in 1..LAST_PAGE) latest else 1
            }
            intent.hasExtra(Constants.PAGE_INDEX) -> intent.getIntExtra(Constants.PAGE_INDEX, 1)
            intent.hasExtra(Constants.JUZ_INDEX) ->
                model.getPageFromJuz(intent.getIntExtra(Constants.JUZ_INDEX, 1))
            intent.hasExtra(Constants.SURAH_INDEX) ->
                model.getSuraStartpage(intent.getIntExtra(Constants.SURAH_INDEX, 1))
            else -> 1
        }
        return page.coerceIn(1, LAST_PAGE)
    }

    private fun playAyah(ayah: AyahItem) {
        if (ayah.audioPath == null) {
            showMessage(getString(R.string.not_downlod_audio))
            return
        }
        listenIntent?.let { stopService(it) }
        val listen = AyahsListen()
        listen.ayahItemList = listOf(ayah)
        listenIntent = ListenServie.createService(applicationContext, listen)
    }

    override fun onResume() {
        super.onResume()
        readLog.load()
        readLog.onPageShown(currentPage)
    }

    override fun onStop() {
        super.onStop()
        model.addLatestread(currentPage)
        readLog.save()
    }

    private fun showMessage(message: String) {
        toast?.cancel()
        toast = Toast.makeText(this, message, Toast.LENGTH_SHORT).also { it.show() }
    }

    companion object {
        private const val LAST_PAGE = 604

        fun intent(context: Context, page: Int): Intent =
            Intent(context, MushafTextActivity::class.java).putExtra(Constants.PAGE_INDEX, page)
    }
}
