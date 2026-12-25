package education.mahmoud.quranyapp.feature.listen

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import education.mahmoud.quranyapp.datalayer.local.room.AyahItem
import education.mahmoud.quranyapp.datalayer.local.room.SuraItem
import education.mahmoud.quranyapp.feature.home_Activity.compose.QuranyTheme
import education.mahmoud.quranyapp.feature.listen.compose.ListenMemorizationGuideDialog
import education.mahmoud.quranyapp.feature.listen.compose.ListenPlayerCard
import education.mahmoud.quranyapp.feature.listen.compose.ListenSelectionForm
import education.mahmoud.quranyapp.feature.listen.compose.MemorizationHistorySection
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Robolectric PNG shots for Listen UI. No emulator.
 *
 *     ./gradlew :app:testDebugUnitTest --tests '*ListenAppearanceShots*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class ListenAppearanceShots {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val demoSuras = listOf(
        SuraItem(1, 1, 7, "الفاتحة"),
        SuraItem(2, 8, 286, "البقرة"),
    )

    private val demoPreset = ListenMemorizationPreset(
        id = "1",
        startSura = 1,
        startAyah = 1,
        endSura = 1,
        endAyah = 3,
        reciterId = Reciter.ALAFASY.id,
        ayahRepeat = 5,
        groupRepeat = 2,
        rangeRepeat = 2,
        createdAt = 1,
    )

    @Config(qualifiers = "ar-rEG-w411dp-h2400dp-420dpi")
    @Test
    fun memorizationFormArabic() {
        showRtl {
            ListenFormPreview(
                form = memorizationForm(),
                presets = listOf(demoPreset),
            )
        }
        save("listen-memorization-form-ar.png")
    }

    @Config(qualifiers = "ar-rEG-w411dp-h900dp-420dpi")
    @Test
    fun memorizationHistoryEmptyArabic() {
        showRtl {
            MemorizationHistorySection(
                presets = emptyList(),
                suraName = { i -> demoSuras.firstOrNull { it.index == i }?.name.orEmpty() },
                enabled = true,
                onUse = {},
                onDelete = {},
                onHelp = null,
            )
        }
        save("listen-history-empty-ar.png")
    }

    @Config(qualifiers = "ar-rEG-w411dp-h1100dp-420dpi")
    @Test
    fun memorizationHistoryWithEntryArabic() {
        showRtl {
            MemorizationHistorySection(
                presets = listOf(demoPreset),
                suraName = { i -> demoSuras.firstOrNull { it.index == i }?.name.orEmpty() },
                enabled = true,
                onUse = {},
                onDelete = {},
                onHelp = null,
            )
        }
        save("listen-history-with-entry-ar.png")
    }

    @Config(qualifiers = "ar-rEG-w411dp-h1200dp-420dpi")
    @Test
    fun memorizationGuideArabic() {
        showRtl {
            ListenMemorizationGuideDialog(onDismiss = {})
        }
        save("listen-memorization-guide-ar.png")
    }

    @Config(qualifiers = "ar-rEG-w411dp-h1000dp-420dpi")
    @Test
    fun playerCardArabic() {
        showRtl {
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

    @Config(qualifiers = "en-rUS-w411dp-h2200dp-420dpi")
    @Test
    fun memorizationFormEnglish() {
        showRtl {
            ListenFormPreview(
                form = memorizationForm(),
                presets = listOf(demoPreset),
            )
        }
        rule.onNodeWithTag("listen_mem_presets").performScrollTo()
        rule.waitForIdle()
        save("listen-memorization-form-en.png")
    }

    @Config(qualifiers = "en-rUS-w411dp-h2200dp-420dpi")
    @Test
    fun standardFormEnglish() {
        showRtl {
            ListenFormPreview(
                form = ListenInput.Form(
                    listenMode = ListenMode.STANDARD,
                    repeatEach = "2",
                    repeatAll = "1",
                ),
                presets = emptyList(),
            )
        }
        save("listen-standard-form-en.png")
    }

    private fun memorizationForm() = ListenInput.Form(
        listenMode = ListenMode.MEMORIZATION,
        memAyahRepeat = "5",
        memGroupRepeat = "2",
        memRangeRepeat = "2",
        startSura = 1,
        startAyah = "1",
        endSura = 1,
        endAyah = "3",
    )

    private fun showRtl(content: @Composable () -> Unit) {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranyTheme { content() }
            }
        }
        rule.waitForIdle()
    }

    private fun save(name: String) {
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val width = view.width.coerceAtLeast(1)
        val height = view.height.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        rule.runOnUiThread { view.draw(Canvas(bitmap)) }
        val dir = File("build/appearance-shots").apply { mkdirs() }
        val file = File(dir, name)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("[appearance] ${file.absolutePath} ${bitmap.width}x${bitmap.height}")
    }
}

@Composable
private fun ListenFormPreview(
    form: ListenInput.Form,
    presets: List<ListenMemorizationPreset>,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ListenSelectionForm(
            suras = listOf(
                SuraItem(1, 1, 7, "الفاتحة"),
                SuraItem(2, 8, 286, "البقرة"),
            ),
            form = form,
            errors = ListenInput.Errors(),
            memorizationPresets = presets,
            ayahCount = { sura -> if (sura == 1) 7 else 286 },
            suraName = { i ->
                when (i) {
                    1 -> "الفاتحة"
                    2 -> "البقرة"
                    else -> ""
                }
            },
            onFormChange = {},
            onToggleReciter = {},
            onApplyPreset = {},
            onRemovePreset = {},
            onOpenMemorizationGuide = {},
            enabled = true,
        )
    }
}