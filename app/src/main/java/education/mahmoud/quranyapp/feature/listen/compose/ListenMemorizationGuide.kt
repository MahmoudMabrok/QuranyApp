package education.mahmoud.quranyapp.feature.listen.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import education.mahmoud.quranyapp.R

@Composable
internal fun ListenMemorizationGuideDialog(
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(R.string.listen_mem_guide_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag("listen_mem_guide_title"),
            )
        },
        text = {
            ListenMemorizationGuideContent(Modifier.testTag("listen_mem_guide_dialog"))
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.listen_mem_guide_got_it))
            }
        },
    )
}

@Composable
internal fun ListenMemorizationGuideContent(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            stringResource(R.string.listen_mem_guide_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GuideSection(R.string.listen_mem_guide_playback_title, R.string.listen_mem_guide_playback_body)
        GuideSection(R.string.listen_mem_guide_mode_title, R.string.listen_mem_guide_mode_body)
        GuideSection(R.string.listen_mem_guide_reciter_title, R.string.listen_mem_guide_reciter_body)
        GuideSection(R.string.listen_mem_guide_range_start_title, R.string.listen_mem_guide_range_start_body)
        GuideSection(R.string.listen_mem_guide_range_end_title, R.string.listen_mem_guide_range_end_body)
        GuideSection(R.string.listen_mem_guide_ayah_repeat_title, R.string.listen_mem_guide_ayah_repeat_body)
        GuideSection(R.string.listen_mem_guide_group_repeat_title, R.string.listen_mem_guide_group_repeat_body)
        GuideSection(R.string.listen_mem_guide_range_repeat_title, R.string.listen_mem_guide_range_repeat_body)
        GuideSection(R.string.listen_mem_guide_presets_title, R.string.listen_mem_guide_presets_body)
    }
}

@Composable
private fun GuideSection(@StringRes title: Int, @StringRes body: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(title),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            fontFamily = FontFamily.Default,
        )
        Text(
            stringResource(body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = FontFamily.Default,
        )
    }
}