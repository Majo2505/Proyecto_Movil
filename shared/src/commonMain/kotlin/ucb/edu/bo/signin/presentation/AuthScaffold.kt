package ucb.edu.bo.signin.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.BreakUColors
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.DarkBreakUColors
import ucb.edu.bo.core.designsystem.DsThemeMode
import ucb.edu.bo.core.designsystem.HighContrastBreakUColors
import ucb.edu.bo.core.designsystem.LightBreakUColors
import ucb.edu.bo.core.designsystem.components.BreakULogo

internal data class AuthStyle(
    val band: Color,
    val bandMode: DsThemeMode,
    val decoration: Color?,
    val border: Color?,
    val sheetElevation: Dp,
    val buttonElevation: Dp,
)

private fun authStyle(colors: BreakUColors): AuthStyle = when (colors) {
    HighContrastBreakUColors -> AuthStyle(
        band = colors.background,
        bandMode = DsThemeMode.HIGH_CONTRAST,
        decoration = null,
        border = colors.outline,
        sheetElevation = 0.dp,
        buttonElevation = 0.dp,
    )
    DarkBreakUColors -> AuthStyle(
        band = colors.onPrimary,
        bandMode = DsThemeMode.DARK,
        decoration = colors.social.accent,
        border = null,
        sheetElevation = 0.dp,
        buttonElevation = 0.dp,
    )
    else -> AuthStyle(
        band = colors.primary,
        bandMode = DsThemeMode.DARK,
        decoration = colors.social.accent,
        border = null,
        sheetElevation = 12.dp,
        buttonElevation = 6.dp,
    )
}

@Composable
internal fun AuthScaffold(
    tagline: String,
    sheetContent: @Composable ColumnScope.(AuthStyle) -> Unit,
) {
    val style = authStyle(BreakUTheme.colors)

    val statusBarHeight = WindowInsets.statusBars.getTop(LocalDensity.current)

    val scrollState = rememberScrollState()

    LightStatusBarIcons(darkIconsOnExit = BreakUTheme.colors == LightBreakUColors)

    BoxWithConstraints(
        modifier = Modifier
            .extendUpwards(statusBarHeight)
            .fillMaxSize()
            .drawWithContent {
                drawContent()
                if (scrollState.value > 0) {
                    drawRect(style.band, size = Size(size.width, statusBarHeight.toFloat()))
                }
            }
            .consumeWindowInsets(WindowInsets.navigationBars)
            .imePadding(),
    ) {
        val bandHeight = maxHeight * BandFraction
        val sheetHeight = maxHeight - bandHeight + SheetOverlap

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(-SheetOverlap),
        ) {
            BrandBand(style = style, tagline = tagline, minHeight = bandHeight)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = sheetHeight)
                    .shadow(style.sheetElevation, SheetShape)
                    .background(BreakUTheme.colors.surface, SheetShape)
                    .outline(style.border, SheetShape)
                    .padding(BreakUTheme.spacing.extraLarge),
                verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                sheetContent(style)
            }
        }
    }
}

private fun Modifier.extendUpwards(height: Int): Modifier = layout { measurable, constraints ->
    val extended = constraints.maxHeight + height
    val placeable = measurable.measure(constraints.copy(minHeight = extended, maxHeight = extended))
    layout(placeable.width, constraints.maxHeight) {
        placeable.place(0, -height)
    }
}

private fun Modifier.outline(color: Color?, shape: Shape): Modifier =
    if (color == null) this else border(1.dp, color, shape)

private fun Modifier.decorationCircles(color: Color?): Modifier =
    if (color == null) {
        this
    } else {
        clipToBounds().drawBehind {
            val soft = color.copy(alpha = DecorationAlpha)
            drawCircle(soft, radius = 72.dp.toPx(), center = Offset(size.width, 0f))
            drawCircle(soft, radius = 56.dp.toPx(), center = Offset(0f, size.height - SheetOverlap.toPx()))
        }
    }

@Composable
private fun BrandBand(style: AuthStyle, tagline: String, minHeight: Dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .background(style.band)
            .decorationCircles(style.decoration)
            .outline(style.border, RectangleShape),
        contentAlignment = Alignment.Center,
    ) {
        BreakUTheme(style.bandMode) {
            Box(Modifier.statusBarsPadding()) {
                AuthHeader(tagline)
            }
        }
    }
}

@Composable
private fun AuthHeader(tagline: String) {
    val visibility = remember { MutableTransitionState(false).apply { targetState = true } }

    AnimatedVisibility(
        visibleState = visibility,
        enter = fadeIn(tween(HeaderEnterMillis)) +
            slideInVertically(tween(HeaderEnterMillis)) { it / 4 },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(BreakUTheme.spacing.extraLarge)
                .padding(bottom = SheetOverlap),
            verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BreakULogo(modifier = Modifier.fillMaxWidth(), markSize = HeaderMarkSize)

            Text(
                tagline,
                style = MaterialTheme.typography.bodyLarge,
                color = BreakUTheme.colors.onBackground,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private const val HeaderEnterMillis = 450

private const val BandFraction = 0.37f

private const val DecorationAlpha = 0.25f

private val HeaderMarkSize = 64.dp

private val SheetOverlap = 26.dp

private val SheetShape = RoundedCornerShape(topStart = SheetOverlap, topEnd = SheetOverlap)
