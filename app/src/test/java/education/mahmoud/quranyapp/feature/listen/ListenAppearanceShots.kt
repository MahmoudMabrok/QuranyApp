package education.mahmoud.quranyapp.feature.listen

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.datalayer.local.room.AyahItem
import education.mahmoud.quranyapp.datalayer.local.room.SuraItem
import education.mahmoud.quranyapp.feature.listen.compose.ListenMemorizationGuideContent
import education.mahmoud.quranyapp.feature.listen.compose.ListenPlayerCard
import education.mahmoud.quranyapp.feature.listen.compose.ListenSelectionForm
import education.mahmoud.quranyapp.feature.listen.compose.ListenSessionLogSection
import education.mahmoud.quranyapp.feature.listen.compose.ListenUiTheme
import education.mahmoud.quranyapp.feature.setting.compose.SettingsCard
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class ListenAppearanceShots {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val suras = listOf(
        SuraItem(1, 1, 7, "الفاتحة"),
        SuraItem(2, 8, 286, "البقرة"),
    )

    private val suraName: (Int) -> String = { i ->
        when (i) {
            1 -> "الفاتحة"
            2 -> "البقرة"
            else -> ""
        }
    }

    private val memSession = ListenSessionRecord(
        id = "m",
        listenMode = ListenMode.MEMORIZATION,
        startSura = 1,
        startAyah = 1,
        endSura = 1,
        endAyah = 3,
        reciterIds = listOf(Reciter.ALAFASY.id),
        createdAt = 2,
        memAyahRepeat = 5,
        memGroupRepeat = 2,
        memRangeRepeat = 2,
    )

    private val standardSession = ListenSessionRecord(
        id = "s",
        listenMode = ListenMode.STANDARD,
        startSura = 2,
        startAyah = 1,
        endSura = 2,
        endAyah = 5,
        reciterIds = listOf(Reciter.ALAFASY.id, Reciter.HUSARY.id),
        createdAt = 3,
        repeatEach = 2,
        repeatAll = 1,
        sessionMode = SessionMode.CHUNK,
        chunkSize = 10,
    )

    @Config(qualifiers = "ar-rEG-w411dp-h900dp-420dpi")
    @Test
    fun sessionLogEmptyArabic() {
        showListenUi {
            ListenSessionLogSection(
                sessions = emptyList(),
                suraName = suraName,
                enabled = true,
                onUse = {},
                onDelete = {},
            )
        }
        save("listen-session-log-empty-ar.png")
    }

    @Config(qualifiers = "ar-rEG-w411dp-h1400dp-420dpi")
    @Test
    fun sessionLogBothKindsArabic() {
        showListenUi {
            ListenSessionLogSection(
                sessions = listOf(standardSession, memSession),
                suraName = suraName,
                enabled = true,
                onUse = {},
                onDelete = {},
            )
        }
        save("listen-session-log-both-ar.png")
    }

    @Config(qualifiers = "en-rUS-w411dp-h1400dp-420dpi")
    @Test
    fun sessionLogBothKindsEnglishDeviceLocale() {
        showListenUi {
            ListenSessionLogSection(
                sessions = listOf(standardSession, memSession),
                suraName = suraName,
                enabled = true,
                onUse = {},
                onDelete = {},
            )
        }
        save("listen-session-log-both-en-locale.png")
    }

    @Config(qualifiers = "ar-rEG-w411dp-h700dp-420dpi")
    @Test
    fun memorizationSingleReciterArabic() {
        showListenUi {
            Column(Modifier.padding(16.dp)) {
                ListenSelectionForm(
                    suras = suras,
                    form = ListenInput.Form(
                        listenMode = ListenMode.MEMORIZATION,
                        selectedReciters = setOf(Reciter.ALAFASY),
                        memAyahRepeat = "5",
                        memGroupRepeat = "2",
                        memRangeRepeat = "2",
                    ),
                    errors = ListenInput.Errors(),
                    ayahCount = { if (it == 1) 7 else 286 },
                    onFormChange = {},
                    onReciterClicked = {},
                    onOpenMemorizationGuide = {},
                    enabled = true,
                )
            }
        }
        save("listen-mem-single-reciter-ar.png")
    }

    @Config(qualifiers = "en-rUS-w411dp-h2200dp-420dpi")
    @Test
    fun memorizationLayoutEnglishDeviceLocale() {
        showListenUi {
            listenSelectionScreenPreview(
                form = ListenInput.Form(
                    listenMode = ListenMode.MEMORIZATION,
                    selectedReciters = setOf(Reciter.ALAFASY),
                    memAyahRepeat = "5",
                    memGroupRepeat = "2",
                    memRangeRepeat = "2",
                ),
                sessions = listOf(memSession, standardSession),
            )
        }
        save("listen-mem-layout-en-locale.png")
    }

    @Config(qualifiers = "en-rUS-w411dp-h2000dp-420dpi")
    @Test
    fun standardLayoutEnglishDeviceLocale() {
        showListenUi {
            listenSelectionScreenPreview(
                form = ListenInput.Form(
                    listenMode = ListenMode.STANDARD,
                    selectedReciters = setOf(Reciter.ALAFASY, Reciter.HUSARY),
                    repeatEach = "2",
                    repeatAll = "1",
                    sessionMode = SessionMode.CHUNK,
                    chunkSize = "10",
                ),
                sessions = listOf(standardSession),
            )
        }
        save("listen-standard-layout-en-locale.png")
    }

    @Config(qualifiers = "ar-rEG-w411dp-h1200dp-420dpi")
    @Test
    fun memorizationGuideArabic() {
        val title = rule.activity.getString(R.string.listen_mem_guide_title)
        val dismiss = rule.activity.getString(R.string.listen_mem_guide_got_it)
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ListenUiTheme {
                    SettingsCard {
                        Column(Modifier.padding(16.dp)) {
                            Text(title, style = MaterialTheme.typography.titleLarge)
                            ListenMemorizationGuideContent(
                                Modifier
                                    .padding(top = 12.dp)
                                    .testTag("listen_mem_guide_dialog"),
                            )
                            TextButton(onClick = {}) { Text(dismiss) }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        save("listen-memorization-guide-ar.png")
    }

    @Config(qualifiers = "en-rUS-w411dp-h1200dp-420dpi")
    @Test
    fun memorizationGuideEnglishDeviceLocale() {
        val title = rule.activity.getString(R.string.listen_mem_guide_title)
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ListenUiTheme {
                    SettingsCard {
                        Column(Modifier.padding(16.dp)) {
                            Text(title, style = MaterialTheme.typography.titleLarge)
                            ListenMemorizationGuideContent(Modifier.padding(top = 12.dp))
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        save("listen-memorization-guide-en-locale.png")
    }

    @Config(qualifiers = "ar-rEG-w411dp-h1000dp-420dpi")
    @Test
    fun playerCardArabic() {
        showListenUi {
            ListenPlayerCard(
                phase = ListenPhase.Playing(
                    position = 0,
                    total = 10,
                    ayah = AyahItem(
                        ayahIndex = 1,
                        surahIndex = 1,
                        ayahInSurahIndex = 1,
                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    ),
                    suraName = "الفاتحة",
                    currentReciter = Reciter.ALAFASY,
                    isPlaying = true,
                    progressMs = 0,
                    durationMs = 5000,
                ),
                onPrevious = {},
                onTogglePlayPause = {},
                onNext = {},
                onStop = {},
            )
        }
        save("listen-player-card-ar.png")
    }

    @Composable
    private fun listenSelectionScreenPreview(
        form: ListenInput.Form,
        sessions: List<ListenSessionRecord>,
    ) {
        Column(
            Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            ListenSelectionForm(
                suras = suras,
                form = form,
                errors = ListenInput.Errors(),
                ayahCount = { if (it == 1) 7 else 286 },
                onFormChange = {},
                onReciterClicked = {},
                onOpenMemorizationGuide = {},
                enabled = true,
            )
            Spacer(Modifier.height(20.dp))
            Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(52.dp).testTag("listen_play_button")) {
                Text(stringResource(R.string.listen_play))
            }
            Spacer(Modifier.height(16.dp))
            ListenSessionLogSection(
                sessions = sessions,
                suraName = suraName,
                enabled = true,
                onUse = {},
                onDelete = {},
            )
        }
    }

    private fun showListenUi(content: @Composable () -> Unit) {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ListenUiTheme { content() }
            }
        }
        rule.waitForIdle()
    }

    private fun save(name: String) {
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(
            view.width.coerceAtLeast(1),
            view.height.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888,
        )
        rule.runOnUiThread { view.draw(Canvas(bitmap)) }
        writePng(name, bitmap)
    }

    private fun writePng(name: String, bitmap: Bitmap) {
        val dir = File("build/appearance-shots").apply { mkdirs() }
        val file = File(dir, name)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("[appearance] ${file.absolutePath} ${bitmap.width}x${bitmap.height}")
    }
}