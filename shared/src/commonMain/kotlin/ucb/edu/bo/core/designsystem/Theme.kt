package ucb.edu.bo.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BreakUColorScheme = lightColorScheme(
    primary = ColorMarca,
    onPrimary = Color.White,
    primaryContainer = EstudioTinte,
    onPrimaryContainer = ColorMarca,
    secondary = RelaxPrincipal,
    onSecondary = Color.White,
    tertiary = SocialPrincipal,
    onTertiary = NeutroOscuro,
    background = Color.White,
    onBackground = NeutroOscuro,
    surface = Color.White,
    onSurface = NeutroOscuro,
    surfaceVariant = NeutroClaro,
    onSurfaceVariant = NeutroMedio,
    outline = NeutroMedio,
)

@Composable
fun BreakUTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BreakUColorScheme,
        typography = BreakUTypography,
        content = content,
    )
}
