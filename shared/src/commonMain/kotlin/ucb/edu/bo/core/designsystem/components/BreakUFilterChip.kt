package ucb.edu.bo.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.HighContrastBreakUColors
import ucb.edu.bo.core.designsystem.palette
import ucb.edu.bo.core.domain.Category

private val ChipHeight = 36.dp
private val ChipIconSize = 16.dp

private data class ChipColors(
    val container: Color,
    val content: Color,
    val border: Color,
)

@Composable
private fun chipColors(category: Category?, selected: Boolean): ChipColors {
    val colors = BreakUTheme.colors
    return when {
        colors == HighContrastBreakUColors -> ChipColors(
            container = if (selected) colors.onBackground else colors.background,
            content = if (selected) colors.background else colors.onBackground,
            border = colors.outline,
        )
        category != null -> {
            val palette = category.palette
            ChipColors(
                container = if (selected) palette.accent else palette.container,
                content = if (selected) palette.onAccent else palette.onContainer,
                border = Color.Transparent,
            )
        }
        else -> ChipColors(
            container = if (selected) colors.primary else Color.Transparent,
            content = if (selected) colors.onPrimary else colors.onSurface,
            border = if (selected) Color.Transparent else colors.outline,
        )
    }
}

@Composable
fun BreakUFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    category: Category? = null,
) {
    val colors = chipColors(category, selected)
    val shape = RoundedCornerShape(BreakUTheme.radius.pill)
    val leadingIcon = if (selected) Icons.Filled.Check else icon

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = ChipHeight)
            .clip(shape)
            .background(colors.container)
            .border(1.dp, colors.border, shape)
            .selectable(selected = selected, onClick = onClick)
            .padding(horizontal = BreakUTheme.spacing.large, vertical = BreakUTheme.spacing.small),
        horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = colors.content, modifier = Modifier.size(ChipIconSize))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = colors.content, maxLines = 1)
    }
}
