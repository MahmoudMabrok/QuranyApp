package education.mahmoud.quranyapp.feature.showSuraAyas.mushaftext

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.datalayer.local.room.AyahItem
import education.mahmoud.quranyapp.feature.ayah_actions.AyahActionsSheet
import education.mahmoud.quranyapp.feature.ayah_actions.TafseerSheet
import education.mahmoud.quranyapp.feature.showSuraAyas.AyahsViewModel
import io.github.sherifshabans.mushaf.Ayah
import io.github.sherifshabans.mushaf.MushafColors
import io.github.sherifshabans.mushaf.TajweedHit
import io.github.sherifshabans.mushaf.rememberMushafPagerState

/** Both reading and guided playback use the same pages, saved marks, tafseer and tajweed tools. */
internal class MushafReader(
    private val activity: Activity,
    private val model: AyahsViewModel,
    private val playAyah: ((AyahItem) -> Unit)? = null,
) {
    val colors = if (model.nightModeState) MushafColors.Dark else MushafColors.Light
    private val highlightColor = if (model.nightModeState) Color(0x66B8860B) else Color(0x66FFC107)
    private var highlights by mutableStateOf(model.highlightedAyahs)
    private var toast: Toast? = null

    @Composable
    fun Content(
        startPage: Int,
        modifier: Modifier,
        pagerState: PagerState = rememberMushafPagerState(initialPage = startPage),
        playingAyahId: Int? = null,
        onPageChanged: (Int) -> Unit = {},
    ) {
        var tajweedHit by remember { mutableStateOf<TajweedHit?>(null) }
        // Temporarily give playback priority over any saved mark on the same ayah.
        val saved = remember(highlights, playingAyahId) {
            highlights.filterNot { it == playingAyahId }.associateWith { highlightColor }
        }
        MushafView(
            startPage = startPage,
            modifier = modifier,
            pagerState = pagerState,
            colors = colors,
            settings = model.mushafReaderSettings,
            highlightedAyahs = saved,
            playingAyahId = playingAyahId,
            onAyahLongClick = ::onAyahLongPressed,
            onTajweedClick = { tajweedHit = it },
            onPageChanged = onPageChanged,
        )
        tajweedHit?.let { hit -> TajweedRuleDialog(hit) { tajweedHit = null } }
    }

    @Composable
    private fun TajweedRuleDialog(hit: TajweedHit, onDismiss: () -> Unit) {
        val details = listOf(hit.rule.definition, hit.rule.amount, hit.rule.evidence)
            .filter { it.isNotBlank() }
            .joinToString("\n")
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(hit.rule.label) },
            text = {
                Text(stringResource(R.string.mushaf_tajweed_word, hit.word) + "\n" + details)
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.mushaf_tajweed_ok))
                }
            },
        )
    }

    private fun onAyahLongPressed(ayah: Ayah) {
        val item = model.getAyah(ayah.id) ?: run {
            showMessage(activity.getString(R.string.mushaf_text_ayah_not_loaded))
            return
        }
        AyahActionsSheet.show(
            activity,
            item,
            highlighted = item.ayahIndex in highlights,
            night = model.nightModeState,
            allowPlayback = playAyah != null,
            listener = object : AyahActionsSheet.Listener {
                override fun onShowTafseer(ayah: AyahItem) {
                    TafseerSheet.show(activity, ayah, model.nightModeState)
                }

                override fun onToggleHighlight(ayah: AyahItem, highlight: Boolean) {
                    model.setAyahHighlighted(ayah.ayahIndex, highlight)
                    highlights = model.highlightedAyahs
                    val message = if (highlight) R.string.ayah_highlighted else R.string.ayah_highlight_removed
                    showMessage(activity.getString(message))
                }

                override fun onPlay(ayah: AyahItem) {
                    playAyah?.invoke(ayah)
                }
            },
        )
    }

    private fun showMessage(message: String) {
        toast?.cancel()
        toast = Toast.makeText(activity, message, Toast.LENGTH_SHORT).also { it.show() }
    }
}
