package education.mahmoud.quranyapp.feature.listen.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.feature.listen.ListenMemorizationPreset
import education.mahmoud.quranyapp.feature.listen.Reciter
import education.mahmoud.quranyapp.feature.setting.compose.SettingsCard

@Composable
internal fun MemorizationHistorySection(
    presets: List<ListenMemorizationPreset>,
    suraName: (Int) -> String,
    enabled: Boolean,
    onUse: (ListenMemorizationPreset) -> Unit,
    onDelete: (String) -> Unit,
    onHelp: (() -> Unit)?,
) {
    ListenSectionHeader(R.string.listen_mem_presets, onHelp = onHelp)
    SettingsCard {
        Column(
            Modifier
                .testTag("listen_mem_presets")
                .padding(vertical = 4.dp),
        ) {
            if (presets.isEmpty()) {
                Text(
                    stringResource(R.string.listen_mem_history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                )
            } else {
                presets.forEachIndexed { index, preset ->
                    if (index > 0) {
                        Divider(Modifier.padding(horizontal = 16.dp))
                    }
                    MemorizationPresetRow(
                        preset = preset,
                        suraName = suraName,
                        enabled = enabled,
                        onUse = { onUse(preset) },
                        onDelete = { onDelete(preset.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MemorizationPresetRow(
    preset: ListenMemorizationPreset,
    suraName: (Int) -> String,
    enabled: Boolean,
    onUse: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onUse)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            stringResource(
                R.string.listen_mem_preset_range,
                suraName(preset.startSura).ifEmpty { preset.startSura.toString() },
                preset.startAyah,
                suraName(preset.endSura).ifEmpty { preset.endSura.toString() },
                preset.endAyah,
            ),
            style = MaterialTheme.typography.titleSmall,
            fontFamily = FontFamily.Default,
        )
        Text(
            stringResource(
                R.string.listen_mem_preset_repeats,
                preset.ayahRepeat,
                preset.groupRepeat,
                preset.rangeRepeat,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = FontFamily.Default,
        )
        Text(
            stringResource(Reciter.fromId(preset.reciterId).nameRes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onUse, enabled = enabled) {
                Text(stringResource(R.string.listen_mem_preset_use))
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
}