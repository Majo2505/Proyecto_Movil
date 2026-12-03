package ucb.edu.bo.core.designsystem.animation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.designsystem_favorite
import ucb.edu.bo.core.designsystem.BreakUTheme

@Composable
fun AnimatedHeart(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(Res.string.designsystem_favorite)
) {
    val scale = remember { Animatable(1f) }

    val color by animateColorAsState(
        targetValue = if (selected)
            BreakUTheme.colors.error
        else
            BreakUTheme.colors.onSurfaceVariant
    )

    LaunchedEffect(selected) {
        if (selected) {
            scale.snapTo(1.25f)
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy
                )
            )
        } else {
            scale.snapTo(1f)
        }
    }

    IconToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        modifier = modifier
    ) {
        Icon(
            imageVector = if (selected)
                Icons.Filled.Favorite
            else
                Icons.Filled.FavoriteBorder,
            contentDescription = contentDescription,
            tint = color,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
        )
    }
}