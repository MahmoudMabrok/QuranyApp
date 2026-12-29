package education.mahmoud.quranyapp.feature.listen

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.LayoutDirection
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.datalayer.local.room.SuraItem
import education.mahmoud.quranyapp.feature.listen.compose.DownloadsSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "ar-rEG-w360dp-h800dp")
class DownloadsSectionTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun expandAndDeleteOnlySelectedAyahs() {
        val reciter = Reciter.ALAFASY
        val downloads = listOf(ReciterDownloads(reciter, listOf(8, 9, 12), 300))
        val suras = listOf(SuraItem(1, 1, 7, "الفاتحة"), SuraItem(2, 2, 286, "البقرة"))
        var deleted: DownloadDeletion? = null
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column { DownloadsSection(downloads, suras, enabled = true) { deleted = it } }
            }
        }

        rule.onNodeWithText("البقرة").assertDoesNotExist()
        rule.onNodeWithText(rule.activity.getString(reciter.nameRes)).performClick()
        rule.onNodeWithText("البقرة").assertExists()
        rule.onNodeWithText("الفاتحة").assertDoesNotExist()
        rule.onNodeWithText(rule.activity.getString(R.string.downloads_delete_range)).performClick()
        val fields = rule.onAllNodes(hasSetTextAction())
        val confirm = rule.onNodeWithText(rule.activity.getString(R.string.downloads_delete))
        fields[0].performTextReplacement("٣")
        fields[1].performTextReplacement("٤")
        confirm.assertIsNotEnabled()
        fields[0].performTextReplacement("٢")
        confirm.assertIsEnabled()
        assertNull(deleted)
        confirm.performClick()
        rule.runOnIdle {
            val target = deleted as DownloadDeletion.Ayahs
            assertEquals(reciter, target.reciter)
            assertEquals(listOf(2), target.selected)
        }
    }
}
