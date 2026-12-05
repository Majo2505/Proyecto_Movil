package ucb.edu.bo.core.designsystem.animation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ucb.edu.bo.core.designsystem.BreakUTheme

@Composable
fun AnimatedCounter(
    count: Int,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = count,
        modifier = modifier,
        transitionSpec = {
            if (targetState > initialState) {
                slideInVertically { it } togetherWith
                    slideOutVertically { -it }
            } else {
                slideInVertically { -it } togetherWith
                    slideOutVertically { it }
            }
        },
        label = "counter"
    ) { value ->
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = BreakUTheme.colors.primary
        )
    }
}