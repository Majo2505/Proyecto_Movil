package ucb.edu.bo.core.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.DsThemeMode

@Composable
private fun LogoPreview(mode: DsThemeMode) {
    BreakUTheme(mode) {
        Surface(color = BreakUTheme.colors.background) {
            BreakULogo(modifier = Modifier.padding(BreakUTheme.spacing.extraLarge), markSize = 64.dp)
        }
    }
}

@Preview
@Composable
fun BreakULogoPreviewLight() {
    LogoPreview(DsThemeMode.LIGHT)
}

@Preview
@Composable
fun BreakULogoPreviewDark() {
    LogoPreview(DsThemeMode.DARK)
}

@Preview
@Composable
fun BreakULogoPreviewHighContrast() {
    LogoPreview(DsThemeMode.HIGH_CONTRAST)
}
