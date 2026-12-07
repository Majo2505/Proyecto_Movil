package ucb.edu.bo.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.open_sans_extrabold
import ucb.edu.bo.core.designsystem.BreakUColors
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.DarkBreakUColors
import ucb.edu.bo.core.designsystem.HighContrastBreakUColors

private const val BrandName = "BreakU"
private const val WordmarkRatio = 0.66f
private const val GapRatio = 0.28f

private const val TilePath =
    "M22.5,0 H77.5 C89.9,0 100,10.1 100,22.5 V77.5 C100,89.9 89.9,100 77.5,100 " +
        "H22.5 C10.1,100 0,89.9 0,77.5 V22.5 C0,10.1 10.1,0 22.5,0 Z"

private const val LetterPath =
    "M30.6,26 H54.5 C62,26 66.5,31.5 66.5,38 C66.5,44.5 62,50 54.5,50 H30.6 Z " +
        "M42.6,34.5 H52.5 C55,34.5 56.5,36 56.5,38.4 C56.5,40.8 55,42.4 52.5,42.4 H42.6 Z " +
        "M30.6,54 H57 C65,54 70,59 70,64.2 C70,69.5 65,74.4 57,74.4 H30.6 Z " +
        "M42.6,59 H55 C58,59 60,61 60,64.1 C60,67.2 58,69.2 55,69.2 H42.6 Z"

private data class LogoColors(
    val tile: Color,
    val letter: Color,
    val wordmark: Color,
    val highlight: Color,
)

private fun logoColors(colors: BreakUColors): LogoColors = when (colors) {
    HighContrastBreakUColors -> LogoColors(
        tile = colors.onBackground,
        letter = colors.background,
        wordmark = colors.onBackground,
        highlight = colors.onBackground,
    )
    DarkBreakUColors -> LogoColors(
        tile = colors.social.accent,
        letter = colors.onPrimary,
        wordmark = colors.onBackground,
        highlight = colors.social.accent,
    )
    else -> LogoColors(
        tile = colors.primary,
        letter = colors.social.accent,
        wordmark = colors.primary,
        highlight = colors.social.accent,
    )
}

private fun breakUMark(tile: Color, letter: Color): ImageVector =
    ImageVector.Builder(
        name = BrandName,
        defaultWidth = 100.dp,
        defaultHeight = 100.dp,
        viewportWidth = 100f,
        viewportHeight = 100f,
    )
        .addPath(pathData = addPathNodes(TilePath), fill = SolidColor(tile))
        .addPath(pathData = addPathNodes(LetterPath), pathFillType = PathFillType.EvenOdd, fill = SolidColor(letter))
        .build()

@Composable
fun BreakULogo(
    modifier: Modifier = Modifier,
    markSize: Dp = 48.dp,
    showWordmark: Boolean = true,
) {
    val colors = logoColors(BreakUTheme.colors)
    val mark = remember(colors) { breakUMark(colors.tile, colors.letter) }
    val fontSize = (markSize.value * WordmarkRatio).sp
    val scaledMarkSize = with(LocalDensity.current) { markSize * (fontSize.toDp().value / fontSize.value) }

    FlowRow(
        modifier = modifier.clearAndSetSemantics { contentDescription = BrandName },
        horizontalArrangement = Arrangement.spacedBy(scaledMarkSize * GapRatio, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(scaledMarkSize * GapRatio),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Image(imageVector = mark, contentDescription = null, modifier = Modifier.size(scaledMarkSize))
        if (showWordmark) {
            Text(
                text = buildAnnotatedString {
                    append(BrandName.dropLast(1))
                    withStyle(SpanStyle(color = colors.highlight)) { append(BrandName.takeLast(1)) }
                },
                style = TextStyle(
                    color = colors.wordmark,
                    fontSize = fontSize,
                    fontFamily = FontFamily(Font(Res.font.open_sans_extrabold, FontWeight.ExtraBold)),
                    fontWeight = FontWeight.ExtraBold,
                ),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
