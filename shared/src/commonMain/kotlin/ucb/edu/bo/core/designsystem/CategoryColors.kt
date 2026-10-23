package ucb.edu.bo.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import ucb.edu.bo.core.domain.Category

val Category.palette: CategoryPalette
    @Composable
    @ReadOnlyComposable
    get() = BreakUTheme.colors.forCategory(this)

val Category.container: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.container

val Category.onContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.onContainer

val Category.accent: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.accent

val Category.onAccent: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.onAccent

val Category.iconContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.iconContainer

val Category.border: Color
    @Composable
    @ReadOnlyComposable
    get() = palette.border
