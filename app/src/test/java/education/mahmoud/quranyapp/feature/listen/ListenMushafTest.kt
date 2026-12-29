package education.mahmoud.quranyapp.feature.listen

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.datalayer.local.room.AyahItem
import education.mahmoud.quranyapp.feature.listen.compose.ListenMushaf
import education.mahmoud.quranyapp.feature.showSuraAyas.mushaftext.MushafPageTurn
import education.mahmoud.quranyapp.feature.showSuraAyas.mushaftext.MushafReaderSettings
import education.mahmoud.quranyapp.feature.showSuraAyas.mushaftext.MushafView
import io.github.sherifshabans.mushaf.MushafColors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class, qualifiers = "ar-rEG-w360dp-h800dp")
class ListenMushafTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun followsRepeatsAcrossPagesAndReturnsAfterBrowsing() = exerciseReader(MushafPageTurn.SLIDE)

    @Test
    fun followsRepeatsWithCustomPageTurning() = exerciseReader(MushafPageTurn.FLIP)

    private fun exerciseReader(turn: MushafPageTurn) {
        val last = AyahItem(ayahIndex = 1907, surahIndex = 16, ayahInSurahIndex = 6, pageNum = 267, text = "")
        val next = last.copy(ayahIndex = 1908, ayahInSurahIndex = 7, pageNum = 268)
        val queue = ListenInput.memorizationPlaylist(listOf(last, next), 2, 1, 2)
        val position = mutableStateOf(0)
        val playing = mutableStateOf(true)
        var stopped = false
        var highlight: Int? = null
        lateinit var pager: PagerState
        rule.setContent {
            val phase = ListenPhase.Playing(
                position.value, queue.size, queue[position.value], "النحل", Reciter.SUDAIS, playing.value,
            )
            ListenMushaf(
                phase, MushafColors.Light.paper,
                onPrevious = { position.value-- },
                onTogglePlayPause = { playing.value = !playing.value },
                onNext = { position.value++ },
                onStop = { stopped = true },
            ) { modifier, state, ayah ->
                SideEffect {
                    pager = state
                    highlight = ayah.ayahIndex
                }
                MushafView(
                    startPage = ayah.pageNum,
                    modifier = modifier,
                    settings = MushafReaderSettings(pageTurn = turn),
                    pagerState = state,
                    playingAyahId = ayah.ayahIndex,
                )
            }
        }
        fun control(id: Int) = rule.onNodeWithContentDescription(rule.activity.getString(id))
        fun checkCurrent(ayah: AyahItem) = rule.runOnIdle {
            assertEquals(ayah.pageNum, pager.currentPage + 1)
            assertEquals(ayah.ayahIndex, highlight)
        }
        checkCurrent(last)
        rule.runOnIdle { pager.requestScrollToPage(270) }
        control(R.string.listen_pause).performClick()
        rule.runOnIdle { assertEquals(270, pager.currentPage) }
        rule.onNodeWithText(rule.activity.getString(R.string.listen_playing_ayah, "النحل", 6)).performClick()
        checkCurrent(last)
        control(R.string.listen_play).performClick()
        rule.runOnIdle { pager.requestScrollToPage(270) }
        control(R.string.listen_next).performClick()
        checkCurrent(last)
        control(R.string.listen_next).performClick()
        checkCurrent(next)
        control(R.string.listen_previous).performClick()
        checkCurrent(last)
        // Media transitions can also come from the service without a button press.
        for (index in 2..queue.lastIndex) {
            rule.runOnIdle { position.value = index }
            checkCurrent(queue[index])
        }
        control(R.string.listen_next).assertIsNotEnabled()
        control(R.string.listen_stop).performClick()
        rule.runOnIdle { assertEquals(true, stopped) }
    }
}
