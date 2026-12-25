package education.mahmoud.quranyapp.feature.listen.compose

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import education.mahmoud.quranyapp.feature.home_Activity.compose.QuranFont

/** Quran ayah typography shared across the Listen flow. */
@Composable
internal fun ListenAyahText(
    text: String,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f),
    ) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            style = ListenAyahTextStyle,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

internal val ListenAyahTextStyle = TextStyle(
    fontFamily = QuranFont,
    fontSize = 28.sp,
    lineHeight = 52.sp,
    textAlign = TextAlign.Center,
)