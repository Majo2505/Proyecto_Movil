package ucb.edu.bo.core.designsystem.animation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.components.BreakUCard

@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    BreakUCard(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium)
        ) {
            Box(
                Modifier.size(40.dp)
                    .clip(CircleShape)
                    .shimmer()
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small)
            ) {
                Box(
                    Modifier.fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(BreakUTheme.radius.small))
                        .shimmer()
                )
                Box(
                    Modifier.fillMaxWidth(0.6f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(BreakUTheme.radius.small))
                        .shimmer()
                )
            }
        }
    }
}

@Composable
fun SkeletonList(
    count: Int = 4,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium)
    ) {
        repeat(count.coerceAtLeast(0)) {
            SkeletonCard()
        }
    }
}