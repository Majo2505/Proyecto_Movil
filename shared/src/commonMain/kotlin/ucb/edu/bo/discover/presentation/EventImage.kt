package ucb.edu.bo.discover.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.animation.shimmer
import ucb.edu.bo.core.designsystem.components.icon
import ucb.edu.bo.core.designsystem.iconContainer
import ucb.edu.bo.discover.domain.model.UniversityEvent

@Composable
fun EventImage(event: UniversityEvent, modifier: Modifier = Modifier, iconSize: Dp = 40.dp) {
    var isLoading by remember(event.imageUrl) { mutableStateOf(event.imageUrl.isNotBlank()) }

    Box(
        modifier.clip(RoundedCornerShape(BreakUTheme.radius.medium)).background(event.category.iconContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) Box(Modifier.matchParentSize().shimmer())
        Icon(event.category.icon, contentDescription = null, tint = event.category.accent, modifier = Modifier.size(iconSize))
        if (event.imageUrl.isNotBlank()) {
            AsyncImage(
                model = event.imageUrl,
                contentDescription = event.title,
                contentScale = ContentScale.Crop,
                onSuccess = { isLoading = false },
                onError = { isLoading = false },
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}
