package ucb.edu.bo.core.designsystem

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class BreakUSpacing(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val extraLarge: Dp = 24.dp,
)

data class BreakURadius(
    val small: Dp = 6.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 20.dp,
    val card: Dp = 16.dp,
    val pill: Dp = 100.dp,
)
