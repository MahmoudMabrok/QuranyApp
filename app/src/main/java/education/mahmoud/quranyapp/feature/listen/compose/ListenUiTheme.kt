package education.mahmoud.quranyapp.feature.listen.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

/**
 * Listen UI uses the system default font. [education.mahmoud.quranyapp.feature.home_Activity.compose.QuranyTheme]
 * applies the Quran typeface to body/title styles for reading screens; only ayah text on the player uses it.
 */
private val ListenUiTypography: Typography
    @Composable get() {
        val base = Typography()
        fun TextStyle.ui() = copy(fontFamily = FontFamily.Default)
        return Typography(
            displayLarge = base.displayLarge.ui(),
            displayMedium = base.displayMedium.ui(),
            displaySmall = base.displaySmall.ui(),
            headlineLarge = base.headlineLarge.ui(),
            headlineMedium = base.headlineMedium.ui(),
            headlineSmall = base.headlineSmall.ui(),
            titleLarge = base.titleLarge.ui(),
            titleMedium = base.titleMedium.ui(),
            titleSmall = base.titleSmall.ui(),
            bodyLarge = base.bodyLarge.ui(),
            bodyMedium = base.bodyMedium.ui(),
            bodySmall = base.bodySmall.ui(),
            labelLarge = base.labelLarge.ui(),
            labelMedium = base.labelMedium.ui(),
            labelSmall = base.labelSmall.ui(),
        )
    }

@Composable
internal fun ListenUiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = ListenUiTypography,
        content = content,
    )
}