package education.mahmoud.quranyapp.feature.listen.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.datalayer.local.room.AyahItem
import education.mahmoud.quranyapp.feature.home_Activity.compose.SafeInsets
import education.mahmoud.quranyapp.feature.listen.ListenPhase
import io.github.sherifshabans.mushaf.rememberMushafPagerState

@Composable
internal fun ListenMushaf(
    phase: ListenPhase.Playing,
    paper: Color,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit,
    page: @Composable (Modifier, PagerState, AyahItem) -> Unit,
) {
    val skipIcon = if (LocalLayoutDirection.current == LayoutDirection.Rtl) {
        Modifier.scale(scaleX = -1f, scaleY = 1f)
    } else {
        Modifier
    }
    val pager = rememberMushafPagerState(initialPage = phase.ayah.pageNum)
    val target = (phase.ayah.pageNum - 1).coerceIn(0, pager.pageCount - 1)
    // Repeats can revisit the same ayah. Allow browsing until the next queue step.
    LaunchedEffect(pager, phase.position, target) {
        if (pager.currentPage != target || pager.isScrollInProgress) pager.requestScrollToPage(target)
    }
    Column(Modifier.fillMaxSize().background(paper).windowInsetsPadding(SafeInsets.content)) {
        page(Modifier.weight(1f).fillMaxWidth().testTag("listen_mushaf"), pager, phase.ayah)
        ListenUiTheme {
            Surface(tonalElevation = 3.dp) {
                Column {
                    LinearProgressIndicator(
                        progress = { (phase.position + 1f) / phase.total },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            Modifier.weight(1f)
                                .clickable(onClickLabel = stringResource(R.string.listen_follow_ayah)) {
                                    pager.requestScrollToPage(target)
                                }
                                .padding(horizontal = 8.dp),
                        ) {
                            Text(
                                stringResource(R.string.listen_playing_ayah, phase.suraName, phase.ayah.ayahInSurahIndex),
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                stringResource(phase.currentReciter.nameRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = onPrevious) {
                            Icon(Icons.Filled.SkipPrevious, stringResource(R.string.listen_previous), skipIcon)
                        }
                        FilledIconButton(onClick = onTogglePlayPause) {
                            Icon(
                                if (phase.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                stringResource(if (phase.isPlaying) R.string.listen_pause else R.string.listen_play),
                            )
                        }
                        IconButton(onClick = onNext, enabled = phase.position + 1 < phase.total) {
                            Icon(Icons.Filled.SkipNext, stringResource(R.string.listen_next), skipIcon)
                        }
                        IconButton(onClick = onStop) {
                            Icon(Icons.Filled.Stop, stringResource(R.string.listen_stop))
                        }
                    }
                }
            }
        }
    }
}
