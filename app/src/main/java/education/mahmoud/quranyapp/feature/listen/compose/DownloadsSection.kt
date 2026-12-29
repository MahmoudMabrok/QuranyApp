package education.mahmoud.quranyapp.feature.listen.compose

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import education.mahmoud.quranyapp.R
import education.mahmoud.quranyapp.datalayer.local.room.SuraItem
import education.mahmoud.quranyapp.feature.listen.DownloadDeletion
import education.mahmoud.quranyapp.feature.listen.DownloadedSura
import education.mahmoud.quranyapp.feature.listen.Reciter
import education.mahmoud.quranyapp.feature.listen.ReciterDownloads
import education.mahmoud.quranyapp.feature.listen.ayahRanges
import education.mahmoud.quranyapp.feature.setting.compose.SettingsCard

@Composable
internal fun DownloadsSection(
    downloads: List<ReciterDownloads>,
    suras: List<SuraItem>,
    enabled: Boolean,
    onDelete: (DownloadDeletion) -> Unit,
) {
    val context = LocalContext.current
    var expanded by rememberSaveable { mutableStateOf<Reciter?>(null) }
    var pending by remember(downloads, enabled) { mutableStateOf<DownloadDeletion?>(null) }
    fun size(bytes: Long) = Formatter.formatShortFileSize(context, bytes)

    ListenSectionHeader(R.string.downloads_title)
    SettingsCard {
        Column(Modifier.padding(vertical = 8.dp)) {
            if (downloads.isEmpty()) {
                Text(
                    stringResource(R.string.downloads_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            downloads.forEachIndexed { index, item ->
                if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                val open = expanded == item.reciter
                val name = stringResource(item.reciter.nameRes)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(end = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                            .clickable { expanded = if (open) null else item.reciter }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = stringResource(
                                if (open) R.string.downloads_collapse else R.string.downloads_expand,
                            ),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Column(Modifier.padding(start = 8.dp)) {
                            Text(name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(R.string.downloads_summary, item.files, size(item.bytes)),
                                style = numberStyle(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = { pending = DownloadDeletion.ByReciter(item.reciter) }, enabled = enabled) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.downloads_delete_reciter, name),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                if (open) {
                    val chapters = remember(item, suras) { item.bySura(suras) }
                    chapters.forEach { chapter ->
                        SuraRow(chapter, enabled) {
                            pending = DownloadDeletion.Ayahs(
                                item.reciter, chapter, chapter.ayahs.first(), chapter.ayahs.last(),
                            )
                        }
                    }
                }
            }
            if (downloads.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 4.dp),
                ) {
                    Text(
                        stringResource(R.string.downloads_total, size(downloads.sumOf { it.bytes })),
                        style = numberStyle(),
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { pending = DownloadDeletion.All }, enabled = enabled) {
                        Text(stringResource(R.string.downloads_delete_all), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    pending?.let { target ->
        DeleteDialog(target, onDismiss = { pending = null }) {
            pending = null
            onDelete(it)
        }
    }
}

@Composable
private fun SuraRow(sura: DownloadedSura, enabled: Boolean, onSelect: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(start = 24.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(sura.name, style = MaterialTheme.typography.titleSmall)
            Text(
                if (sura.complete) stringResource(R.string.downloads_complete, sura.count)
                else ayahLabel(sura.ayahs),
                style = numberStyle(),
                color = if (sura.complete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = onSelect, enabled = enabled) {
            Text(
                stringResource(if (sura.ayahs.size == 1) R.string.downloads_delete else R.string.downloads_delete_range),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun DeleteDialog(target: DownloadDeletion, onDismiss: () -> Unit, onConfirm: (DownloadDeletion) -> Unit) {
    val range = target as? DownloadDeletion.Ayahs
    var from by remember(target) { mutableStateOf(range?.from?.toString().orEmpty()) }
    var to by remember(target) { mutableStateOf(range?.to?.toString().orEmpty()) }
    val choice = range?.copy(from = from.toIntOrNull() ?: 0, to = to.toIntOrNull() ?: 0)
    AlertDialog(
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.padding(horizontal = 20.dp).widthIn(max = 560.dp).fillMaxWidth(),
        onDismissRequest = onDismiss,
        text = {
            when (target) {
                DownloadDeletion.All -> Text(stringResource(R.string.downloads_delete_all_confirm))
                is DownloadDeletion.ByReciter -> Text(
                    stringResource(R.string.downloads_delete_confirm, stringResource(target.reciter.nameRes)),
                )
                is DownloadDeletion.Ayahs -> Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(stringResource(target.reciter.nameRes), style = MaterialTheme.typography.titleMedium)
                    Text(target.sura.name, color = MaterialTheme.colorScheme.primary)
                    if (target.sura.ayahs.size > 1) {
                        Text(ayahLabel(target.sura.ayahs), style = numberStyle())
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            val hint = "\u20661–${target.sura.count}\u2069"
                            NumberInput(
                                from, { from = it }, stringResource(R.string.listen_from), hint,
                                target.sura.invalid(from), true, Modifier.weight(1f),
                            )
                            NumberInput(
                                to, { to = it }, stringResource(R.string.listen_to), hint,
                                target.sura.invalid(to), true, Modifier.weight(1f),
                            )
                        }
                    }
                    val selection = choice?.selected.orEmpty()
                    if (selection.isEmpty()) {
                        Text(stringResource(R.string.downloads_invalid_range), color = MaterialTheme.colorScheme.error)
                    } else {
                        Text(stringResource(R.string.downloads_range_confirm, ayahLabel(selection)), style = numberStyle())
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = choice == null || choice.selected.isNotEmpty(),
                onClick = { onConfirm(choice ?: target) },
            ) { Text(stringResource(R.string.downloads_delete)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel_action)) }
        },
    )
}

private fun DownloadedSura.invalid(input: String) = (input.toIntOrNull() ?: 0) !in 1..count

@Composable
private fun ayahLabel(ayahs: List<Int>): String =
    if (ayahs.size == 1) stringResource(R.string.listen_ayah_n, ayahs.first())
    else stringResource(R.string.downloads_ayahs, ayahRanges(ayahs))

@Composable
private fun numberStyle() = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Default)
