package education.mahmoud.quranyapp.feature.listen

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import education.mahmoud.quranyapp.feature.home_Activity.compose.QuranyTheme
import education.mahmoud.quranyapp.feature.listen.compose.ListenMushaf
import education.mahmoud.quranyapp.feature.listen.compose.ListenScreen
import education.mahmoud.quranyapp.feature.showSuraAyas.AyahsViewModel
import education.mahmoud.quranyapp.feature.showSuraAyas.mushaftext.MushafReader
import education.mahmoud.quranyapp.utils.EdgeToEdge
import org.koin.androidx.viewmodel.ext.android.viewModel as koinViewModel

/** Listen to a range of ayahs with a chosen reciter (Compose, follows [QuranyTheme]). */
class ListenActivity : AppCompatActivity() {

    private val viewModel: ListenViewModel by viewModels()
    private val ayahs: AyahsViewModel by koinViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EdgeToEdge.enable(this)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                val playing = viewModel.phase as? ListenPhase.Playing
                if (playing == null) {
                    QuranyTheme { ListenScreen(viewModel = viewModel, onBack = ::finish) }
                } else {
                    val reader = remember { MushafReader(this@ListenActivity, ayahs) }
                    QuranyTheme(darkTheme = ayahs.nightModeState) {
                        // The status bar sits on the paper, unlike the setup form's teal app bar.
                        SideEffect { EdgeToEdge.setStatusBarIconsDark(this@ListenActivity, !ayahs.nightModeState) }
                        ListenMushaf(
                            phase = playing,
                            paper = reader.colors.paper,
                            onPrevious = viewModel::previous,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onNext = viewModel::next,
                            onStop = viewModel::stop,
                        ) { modifier, pager, ayah ->
                            reader.Content(
                                startPage = ayah.pageNum,
                                modifier = modifier,
                                pagerState = pager,
                                playingAyahId = ayah.ayahIndex,
                            )
                        }
                    }
                }
            }
        }
    }
}
