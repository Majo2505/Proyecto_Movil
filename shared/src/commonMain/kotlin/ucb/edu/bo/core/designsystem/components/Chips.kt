package ucb.edu.bo.core.designsystem.components

import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.border
import ucb.edu.bo.core.designsystem.container
import ucb.edu.bo.core.designsystem.onContainer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.domain.Category

/** Chip de filtro por categoría; seleccionado = borde en el color principal. */
@Composable
fun CategoryChip(
    category: Category,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = category.label,
) {
    val shape = RoundedCornerShape(BreakUTheme.radius.pill)
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = category.onContainer,
        modifier = modifier
            .clip(shape)
            .background(category.container)
            .border(if (selected) BorderStroke(1.5.dp, category.accent) else BorderStroke(1.dp, category.border), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

/** Etiqueta pequeña no interactiva con la categoría. */
@Composable
fun CategoryTag(category: Category, modifier: Modifier = Modifier) {
    Text(
        text = category.label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = category.onContainer,
        modifier = modifier
            .clip(RoundedCornerShape(BreakUTheme.radius.small))
            .background(category.container)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
