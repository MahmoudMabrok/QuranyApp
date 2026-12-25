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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import education.mahmoud.quranyapp.datalayer.local.room.SuraItem
import education.mahmoud.quranyapp.feature.home_Activity.compose.QuranyTheme
import education.mahmoud.quranyapp.feature.listen.compose.ListenSelectionForm
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Robolectric PNG shots of the Listen form (memorization UI). No emulator.
 *
 *     ./gradlew :app:testDebugUnitTest --tests '*ListenAppearanceShots*'
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "w411dp-h2200dp-420dpi")
class ListenAppearanceShots {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun memorizationModeForm() {
        show {
            ListenFormPreview(
                form = ListenInput.Form(
                    listenMode = ListenMode.MEMORIZATION,
                    memAyahRepeat = "5",
                    memGroupRepeat = "2",
                    memRangeRepeat = "2",
                    startSura = 1,
                    startAyah = "1",
                    endSura = 1,
                    endAyah = "3",
                ),
                presets = listOf(
                    ListenMemorizationPreset(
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
                    ),
                ),
            )
        }
        save("listen-memorization-form.png")
    }

    @Test
    fun standardModeForm() {
        show {
            ListenFormPreview(
                form = ListenInput.Form(
                    listenMode = ListenMode.STANDARD,
                    repeatEach = "2",
                    repeatAll = "1",
                ),
                presets = emptyList(),
            )
        }
        save("listen-standard-form.png")
    }

    private fun show(content: @Composable () -> Unit) {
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
            onFormChange = {},
            onToggleReciter = {},
            onApplyPreset = {},
            onRemovePreset = {},
            enabled = true,
        )
    }
}