package ucb.edu.bo.core.designsystem.animation

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import ucb.edu.bo.core.designsystem.BreakUTheme

@Composable
fun rememberShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition()
    val offset by transition.animateFloat(
        initialValue = -300f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing)
        )
    )

    return Brush.linearGradient(
        colors = listOf(
            BreakUTheme.colors.surfaceVariant,
            BreakUTheme.colors.surface,
            BreakUTheme.colors.surfaceVariant
        ),
        start = Offset(offset, 0f),
        end = Offset(offset + 250f, 250f)
    )
}

fun Modifier.shimmer(): Modifier = composed {
    background(rememberShimmerBrush())
}