package ucb.edu.bo.core.designsystem

import androidx.compose.ui.graphics.Color
import ucb.edu.bo.core.domain.Category

data class CategoryPalette(
    val container: Color,
    val onContainer: Color,
    val accent: Color,
    val onAccent: Color,
    val iconContainer: Color,
    val border: Color,
)

data class BreakUColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val navIndicator: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val cardBorder: Color,
    val error: Color,
    val onError: Color,
    val estudio: CategoryPalette,
    val relax: CategoryPalette,
    val social: CategoryPalette,
    val energia: CategoryPalette,
) {
    fun forCategory(category: Category): CategoryPalette = when (category) {
        Category.ESTUDIO -> estudio
        Category.RELAX -> relax
        Category.SOCIAL -> social
        Category.ENERGIA -> energia
    }
}

val LightBreakUColors = BreakUColors(
    primary = Color(0xFF1B3A78),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC5D2EC),
    onPrimaryContainer = Color(0xFF1B3A78),
    navIndicator = Color(0xFFE6EBF5),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF101828),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101828),
    surfaceVariant = Color(0xFFEEF1F8),
    onSurfaceVariant = Color(0xFF7A869A),
    outline = Color(0xFF7A869A),
    cardBorder = Color.Transparent,
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    estudio = CategoryPalette(
        container = Color(0xFFE6EBF5),
        onContainer = Color(0xFF1B3A78),
        accent = Color(0xFF1B3A78),
        onAccent = Color(0xFFFFFFFF),
        iconContainer = Color(0xFFC5D2EC),
        border = Color.Transparent,
    ),
    relax = CategoryPalette(
        container = Color(0xFFE3F1FB),
        onContainer = Color(0xFF3F8FD2),
        accent = Color(0xFF3F8FD2),
        onAccent = Color(0xFFFFFFFF),
        iconContainer = Color(0xFFBFDDF4),
        border = Color.Transparent,
    ),
    social = CategoryPalette(
        container = Color(0xFFFFF6D9),
        onContainer = Color(0xFFF2B705),
        accent = Color(0xFFF2B705),
        onAccent = Color(0xFF101828),
        iconContainer = Color(0xFFFDE6A0),
        border = Color.Transparent,
    ),
    energia = CategoryPalette(
        container = Color(0xFFE4F5EA),
        onContainer = Color(0xFF1E9E6A),
        accent = Color(0xFF1E9E6A),
        onAccent = Color(0xFFFFFFFF),
        iconContainer = Color(0xFFBFE8D2),
        border = Color.Transparent,
    ),
)

val DarkBreakUColors = BreakUColors(
    primary = Color(0xFF9DB6F0),
    onPrimary = Color(0xFF0B1F4D),
    primaryContainer = Color(0xFF2B3D69),
    onPrimaryContainer = Color(0xFFD6E0FA),
    navIndicator = Color(0xFF2B3D69),
    background = Color(0xFF0F1420),
    onBackground = Color(0xFFE8ECF5),
    surface = Color(0xFF1A2030),
    onSurface = Color(0xFFE8ECF5),
    surfaceVariant = Color(0xFF242C3F),
    onSurfaceVariant = Color(0xFFB4BED2),
    outline = Color(0xFF8792AA),
    cardBorder = Color(0xFF2A3248),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    estudio = CategoryPalette(
        container = Color(0xFF1C2A4A),
        onContainer = Color(0xFFC5D2EC),
        accent = Color(0xFF9DB6F0),
        onAccent = Color(0xFF0B1F4D),
        iconContainer = Color(0xFF2B3D69),
        border = Color.Transparent,
    ),
    relax = CategoryPalette(
        container = Color(0xFF14344D),
        onContainer = Color(0xFFBFDDF4),
        accent = Color(0xFF6DB8F0),
        onAccent = Color(0xFF062B45),
        iconContainer = Color(0xFF1F4A6B),
        border = Color.Transparent,
    ),
    social = CategoryPalette(
        container = Color(0xFF3D3210),
        onContainer = Color(0xFFFDE6A0),
        accent = Color(0xFFF2C94C),
        onAccent = Color(0xFF2E2400),
        iconContainer = Color(0xFF54451A),
        border = Color.Transparent,
    ),
    energia = CategoryPalette(
        container = Color(0xFF133A2A),
        onContainer = Color(0xFFBFE8D2),
        accent = Color(0xFF4CD39A),
        onAccent = Color(0xFF00301D),
        iconContainer = Color(0xFF1D5640),
        border = Color.Transparent,
    ),
)

val HighContrastBreakUColors = BreakUColors(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF1A1A1A),
    onPrimaryContainer = Color(0xFFFFFFFF),
    navIndicator = Color(0xFF333333),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFFFFFFFF),
    outline = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFFFFFFF),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF000000),
    estudio = CategoryPalette(
        container = Color(0xFF0A1633),
        onContainer = Color(0xFFB3C7FF),
        accent = Color(0xFFB3C7FF),
        onAccent = Color(0xFF000000),
        iconContainer = Color(0xFF0A1633),
        border = Color(0xFFB3C7FF),
    ),
    relax = CategoryPalette(
        container = Color(0xFF00243A),
        onContainer = Color(0xFF7DD0FF),
        accent = Color(0xFF7DD0FF),
        onAccent = Color(0xFF000000),
        iconContainer = Color(0xFF00243A),
        border = Color(0xFF7DD0FF),
    ),
    social = CategoryPalette(
        container = Color(0xFF2E2300),
        onContainer = Color(0xFFFFE066),
        accent = Color(0xFFFFE066),
        onAccent = Color(0xFF000000),
        iconContainer = Color(0xFF2E2300),
        border = Color(0xFFFFE066),
    ),
    energia = CategoryPalette(
        container = Color(0xFF00301D),
        onContainer = Color(0xFF6FF0B0),
        accent = Color(0xFF6FF0B0),
        onAccent = Color(0xFF000000),
        iconContainer = Color(0xFF00301D),
        border = Color(0xFF6FF0B0),
    ),
)
