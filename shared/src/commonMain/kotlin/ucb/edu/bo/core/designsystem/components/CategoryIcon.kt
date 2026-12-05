package ucb.edu.bo.core.designsystem.components

import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.iconContainer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.domain.Category


val Category.icon: ImageVector
    get() = when (this) {
        Category.ESTUDIO -> Icons.AutoMirrored.Filled.MenuBook
        Category.RELAX -> Icons.Filled.Bedtime
        Category.SOCIAL -> Icons.Filled.Groups
        Category.ENERGIA -> Icons.Filled.Bolt
    }

/** Círculo con el ícono de la categoría sobre su color tinte. */
@Composable
fun CategoryIcon(category: Category, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    Box(
        modifier = modifier.size(size).clip(CircleShape).background(category.iconContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(category.icon, contentDescription = category.label, tint = category.accent, modifier = Modifier.size(size / 2))
    }
}
