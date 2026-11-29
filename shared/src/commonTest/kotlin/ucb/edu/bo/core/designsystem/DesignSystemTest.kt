package ucb.edu.bo.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.testing.FakeThemeStorage
import ucb.edu.bo.testing.FailingThemeStorage

private fun contrastRatio(foreground: Color, background: Color): Double {
    val first = foreground.luminance().toDouble()
    val second = background.luminance().toDouble()
    return (maxOf(first, second) + 0.05) / (minOf(first, second) + 0.05)
}

private fun CategoryPalette.all() = listOf(container, onContainer, accent, onAccent, iconContainer, border)

private fun BreakUColors.all() = listOf(
    primary, onPrimary, primaryContainer, onPrimaryContainer, navIndicator, background, onBackground,
    surface, onSurface, surfaceVariant, onSurfaceVariant, outline, cardBorder, error, onError,
) + estudio.all() + relax.all() + social.all() + energia.all()

private fun BreakUColors.textPairs(): List<Pair<String, Pair<Color, Color>>> = buildList {
    add("onBackground/background" to (onBackground to background))
    add("onSurface/surface" to (onSurface to surface))
    add("onSurfaceVariant/surface" to (onSurfaceVariant to surface))
    add("onSurfaceVariant/background" to (onSurfaceVariant to background))
    add("onSurfaceVariant/surfaceVariant" to (onSurfaceVariant to surfaceVariant))
    add("onPrimary/primary" to (onPrimary to primary))
    add("primary/background" to (primary to background))
    add("onPrimaryContainer/primaryContainer" to (onPrimaryContainer to primaryContainer))
    add("error/background" to (error to background))
    add("onError/error" to (onError to error))
    Category.entries.forEach { category ->
        val palette = forCategory(category)
        add("${category.name} onContainer/container" to (palette.onContainer to palette.container))
        add("${category.name} accent/background" to (palette.accent to background))
        add("${category.name} accent/surface" to (palette.accent to surface))
        add("${category.name} accent/iconContainer" to (palette.accent to palette.iconContainer))
        add("${category.name} onAccent/accent" to (palette.onAccent to palette.accent))
    }
}

class DesignSystemTest {

    @Test
    fun cadaPaletaDefineTodosLosTokens() {
        listOf(LightBreakUColors, DarkBreakUColors, HighContrastBreakUColors).forEach { palette ->
            assertEquals(15 + Category.entries.size * 6, palette.all().size)
            assertTrue(palette.all().none { it == Color.Unspecified })
        }
    }

    @Test
    fun colorsForDevuelveLaPaletaDeCadaModo() {
        assertEquals(LightBreakUColors, colorsFor(DsThemeMode.LIGHT))
        assertEquals(DarkBreakUColors, colorsFor(DsThemeMode.DARK))
        assertEquals(HighContrastBreakUColors, colorsFor(DsThemeMode.HIGH_CONTRAST))
    }

    @Test
    fun lasPaletasSonDistintas() {
        assertNotEquals(LightBreakUColors, DarkBreakUColors)
        assertNotEquals(LightBreakUColors, HighContrastBreakUColors)
        assertNotEquals(DarkBreakUColors, HighContrastBreakUColors)
    }

    @Test
    fun laPaletaClaraConservaLosColoresDeLaMarcaYLasCategorias() {
        assertEquals(Color(0xFF1B3A78), LightBreakUColors.primary)
        assertEquals(Color(0xFF1B3A78), LightBreakUColors.estudio.accent)
        assertEquals(Color(0xFF1F6FB0), LightBreakUColors.relax.accent)
        assertEquals(Color(0xFFF2B705), LightBreakUColors.social.accent)
        assertEquals(Color(0xFF147A52), LightBreakUColors.energia.accent)
    }

    @Test
    fun altoContrastoCumpleSieteAUnoEnLosParesPrincipales() {
        val failures = HighContrastBreakUColors.textPairs()
            .filter { (_, pair) -> contrastRatio(pair.first, pair.second) < 7.0 }
            .map { it.first }

        assertTrue(failures.isEmpty(), "Pares bajo 7:1: $failures")
    }

    @Test
    fun altoContrastoUsaBlancoYNegroPuros() {
        assertEquals(Color(0xFF000000), HighContrastBreakUColors.background)
        assertEquals(Color(0xFFFFFFFF), HighContrastBreakUColors.onBackground)
        assertEquals(Color(0xFFFFFFFF), HighContrastBreakUColors.outline)
        assertEquals(Color(0xFFFFFFFF), HighContrastBreakUColors.cardBorder)
    }

    @Test
    fun modoClaroCumpleCuatroYMedioEnLosTextosPrincipales() {
        val pairs = listOf(
            "onBackground/background" to (LightBreakUColors.onBackground to LightBreakUColors.background),
            "onSurface/surface" to (LightBreakUColors.onSurface to LightBreakUColors.surface),
            "onSurfaceVariant/surface" to (LightBreakUColors.onSurfaceVariant to LightBreakUColors.surface),
            "onSurfaceVariant/surfaceVariant" to (LightBreakUColors.onSurfaceVariant to LightBreakUColors.surfaceVariant),
            "onPrimary/primary" to (LightBreakUColors.onPrimary to LightBreakUColors.primary),
            "primary/background" to (LightBreakUColors.primary to LightBreakUColors.background),
            "error/background" to (LightBreakUColors.error to LightBreakUColors.background),
        ) + Category.entries.flatMap {
            val palette = LightBreakUColors.forCategory(it)
            listOf(
                "${it.name} onContainer/container" to (palette.onContainer to palette.container),
                "${it.name} onAccent/accent" to (palette.onAccent to palette.accent),
            )
        }

        val failures = pairs.filter { (_, pair) -> contrastRatio(pair.first, pair.second) < 4.5 }.map { it.first }

        assertTrue(failures.isEmpty(), "Pares bajo 4.5:1: $failures")
    }

    @Test
    fun modoOscuroCumpleCuatroYMedioEnLosTextosPrincipales() {
        val pairs = listOf(
            "onBackground/background" to (DarkBreakUColors.onBackground to DarkBreakUColors.background),
            "onSurface/surface" to (DarkBreakUColors.onSurface to DarkBreakUColors.surface),
            "onSurfaceVariant/surface" to (DarkBreakUColors.onSurfaceVariant to DarkBreakUColors.surface),
            "onPrimary/primary" to (DarkBreakUColors.onPrimary to DarkBreakUColors.primary),
            "primary/background" to (DarkBreakUColors.primary to DarkBreakUColors.background),
        ) + Category.entries.map {
            val palette = DarkBreakUColors.forCategory(it)
            "${it.name} onContainer/container" to (palette.onContainer to palette.container)
        }

        val failures = pairs.filter { (_, pair) -> contrastRatio(pair.first, pair.second) < 4.5 }.map { it.first }

        assertTrue(failures.isEmpty(), "Pares bajo 4.5:1: $failures")
    }

    @Test
    fun systemResuelveClaroUOscuroSegunElFlag() {
        assertEquals(DsThemeMode.LIGHT, resolveThemeMode(DsThemeMode.SYSTEM, systemInDarkTheme = false))
        assertEquals(DsThemeMode.DARK, resolveThemeMode(DsThemeMode.SYSTEM, systemInDarkTheme = true))
    }

    @Test
    fun losModosExplicitosIgnoranElFlagDelSistema() {
        DsThemeMode.entries.filter { it != DsThemeMode.SYSTEM }.forEach { mode ->
            assertEquals(mode, resolveThemeMode(mode, systemInDarkTheme = true))
            assertEquals(mode, resolveThemeMode(mode, systemInDarkTheme = false))
        }
    }

    @Test
    fun elControladorIniciaEnSystemYCambiaDeModo() {
        val controller = ThemeController(FakeThemeStorage())
        assertEquals(DsThemeMode.SYSTEM, controller.mode.value)

        controller.setMode(DsThemeMode.DARK)
        assertEquals(DsThemeMode.DARK, controller.mode.value)

        controller.setMode(DsThemeMode.HIGH_CONTRAST)
        assertEquals(DsThemeMode.HIGH_CONTRAST, controller.mode.value)
    }

    @Test
    fun elControladorPersisteYRecuperaElModo() {
        val storage = FakeThemeStorage()
        ThemeController(storage).setMode(DsThemeMode.DARK)

        assertEquals(DsThemeMode.DARK, ThemeController(storage).mode.value)
    }

    @Test
    fun unValorGuardadoInvalidoVuelveASystem() {
        val controller = ThemeController(FakeThemeStorage("NO_EXISTE"))

        assertEquals(DsThemeMode.SYSTEM, controller.mode.value)
    }

    @Test
    fun siElAlmacenamientoFallaElControladorSigueFuncionando() {
        val controller = ThemeController(FailingThemeStorage())
        assertEquals(DsThemeMode.SYSTEM, controller.mode.value)

        controller.setMode(DsThemeMode.LIGHT)

        assertEquals(DsThemeMode.LIGHT, controller.mode.value)
    }
}
