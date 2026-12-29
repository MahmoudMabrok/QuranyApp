package education.mahmoud.quranyapp.feature.listen.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.feature.listen.ListenMode
import education.mahmoud.quranyapp.feature.listen.ListenSessionRecord
import education.mahmoud.quranyapp.feature.listen.Reciter
import education.mahmoud.quranyapp.feature.setting.compose.SettingsCard

@Composable
internal fun ListenSessionLogSection(
    sessions: List<ListenSessionRecord>,
    suraName: (Int) -> String,
    enabled: Boolean,
    onUse: (ListenSessionRecord) -> Unit,
    onDelete: (String) -> Unit,
) {
    ListenSectionHeader(R.string.listen_session_log_title)
    if (sessions.isNotEmpty()) {
        Text(
            stringResource(R.string.listen_session_log_tap_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = FontFamily.Default,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 6.dp),
            textAlign = TextAlign.Start,
        )
    }
    SettingsCard {
        Column(
            Modifier
                .testTag("listen_session_log")
                .padding(vertical = 4.dp),
        ) {
            if (sessions.isEmpty()) {
                Text(
                    stringResource(R.string.listen_session_log_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    fontFamily = FontFamily.Default,
                )
            } else {
                sessions.forEachIndexed { index, session ->
                    if (index > 0) {
                        Divider(Modifier.padding(horizontal = 16.dp))
                    }
                    ListenSessionLogRow(
                        session = session,
                        suraName = suraName,
                        enabled = enabled,
                        onUse = { onUse(session) },
                        onDelete = { onDelete(session.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ListenSessionLogRow(
    session: ListenSessionRecord,
    suraName: (Int) -> String,
    enabled: Boolean,
    onUse: () -> Unit,
    onDelete: () -> Unit,
) {
    val kindLabel = when (session.listenMode) {
        ListenMode.MEMORIZATION -> R.string.listen_session_kind_memorization
        ListenMode.STANDARD -> R.string.listen_session_kind_standard
    }
    val reciterLine = session.reciterIds
        .map { stringResource(Reciter.fromId(it).nameRes) }
        .joinToString(" · ")
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onUse)
            .padding(start = 16.dp, end = 4.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(kindLabel),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    fontFamily = FontFamily.Default,
                )
            }
            Text(
                stringResource(
                    R.string.listen_mem_preset_range,
                    suraName(session.startSura).ifEmpty { session.startSura.toString() },
                    session.startAyah,
                    suraName(session.endSura).ifEmpty { session.endSura.toString() },
                    session.endAyah,
                ),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = FontFamily.Default,
            )
            Text(
                when (session.listenMode) {
                    ListenMode.MEMORIZATION -> stringResource(
                        R.string.listen_mem_preset_repeats,
                        session.memAyahRepeat,
                        session.memGroupRepeat,
                        session.memRangeRepeat,
                    )
                    ListenMode.STANDARD -> stringResource(
                        R.string.listen_session_standard_repeats,
                        session.repeatEach,
                        session.repeatAll,
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = FontFamily.Default,
            )
            Text(
                reciterLine,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Default,
            )
        }
        IconButton(onClick = onDelete, enabled = enabled) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = stringResource(R.string.downloads_delete),
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}