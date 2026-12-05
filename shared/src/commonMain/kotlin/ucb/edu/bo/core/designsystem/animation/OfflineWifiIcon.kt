package ucb.edu.bo.core.designsystem.animation

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.BreakUTheme

@Composable
fun OfflineWifiIcon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition()
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        )
    )

    val color = BreakUTheme.colors.onSurfaceVariant

    Canvas(modifier.size(24.dp)) {
        val stroke = Stroke(
            width = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        for (index in 1..3) {
            val diameter = size.width * index / 3f
            drawArc(
                color = color.copy(alpha = alpha),
                startAngle = 220f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(
                    (size.width - diameter) / 2f,
                    size.height * 0.72f - diameter / 2f
                ),
                size = Size(diameter, diameter),
                style = stroke
            )
        }

        drawCircle(
            color = color,
            radius = 1.5.dp.toPx(),
            center = Offset(size.width / 2f, size.height * 0.72f)
        )
    }
}