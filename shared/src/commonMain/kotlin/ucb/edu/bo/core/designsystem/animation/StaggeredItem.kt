package ucb.edu.bo.core.designsystem.animation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay

@Composable
fun StaggeredItem(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember(index) { mutableStateOf(index >= 10) }

    LaunchedEffect(index) {
        if (index < 10) {
            delay(index.coerceAtLeast(0) * 60L)
            visible = true
        }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { it / 4 }
    ) {
        content()
    }
}