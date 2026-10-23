package ucb.edu.bo.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

enum class DsThemeMode { SYSTEM, LIGHT, DARK, HIGH_CONTRAST }

fun resolveThemeMode(mode: DsThemeMode, systemInDarkTheme: Boolean): DsThemeMode = when (mode) {
    DsThemeMode.SYSTEM -> if (systemInDarkTheme) DsThemeMode.DARK else DsThemeMode.LIGHT
    else -> mode
}

fun colorsFor(mode: DsThemeMode): BreakUColors = when (mode) {
    DsThemeMode.SYSTEM, DsThemeMode.LIGHT -> LightBreakUColors
    DsThemeMode.DARK -> DarkBreakUColors
    DsThemeMode.HIGH_CONTRAST -> HighContrastBreakUColors
}

val LocalBreakUColors = staticCompositionLocalOf { LightBreakUColors }
val LocalSpacing = staticCompositionLocalOf { BreakUSpacing() }
val LocalRadius = staticCompositionLocalOf { BreakURadius() }
val LocalBreakUTypography = staticCompositionLocalOf { BreakUTypography }

object BreakUTheme {
    val colors: BreakUColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBreakUColors.current

    val spacing: BreakUSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSpacing.current

    val radius: BreakURadius
        @Composable
        @ReadOnlyComposable
        get() = LocalRadius.current

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = LocalBreakUTypography.current
}

private fun BreakUColors.toMaterialColorScheme(dark: Boolean): ColorScheme =
    if (dark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = relax.accent,
            onSecondary = relax.onAccent,
            tertiary = social.accent,
            onTertiary = social.onAccent,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            error = error,
            onError = onError,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = relax.accent,
            onSecondary = relax.onAccent,
            tertiary = social.accent,
            onTertiary = social.onAccent,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            error = error,
            onError = onError,
        )
    }

@Composable
fun BreakUTheme(
    mode: DsThemeMode = DsThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val resolved = resolveThemeMode(mode, isSystemInDarkTheme())
    val colors = colorsFor(resolved)
    CompositionLocalProvider(
        LocalBreakUColors provides colors,
        LocalSpacing provides BreakUSpacing(),
        LocalRadius provides BreakURadius(),
        LocalBreakUTypography provides BreakUTypography,
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(dark = resolved != DsThemeMode.LIGHT),
            typography = BreakUTypography,
            content = content,
        )
    }
}
