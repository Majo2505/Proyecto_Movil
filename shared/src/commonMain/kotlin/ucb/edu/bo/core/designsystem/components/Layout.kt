package ucb.edu.bo.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.BreakUTheme

/** Título centrado de pantalla (ej. "BreakU"). */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = BreakUTheme.colors.primary,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth().padding(vertical = BreakUTheme.spacing.medium),
    )
}

/** Encabezado de sección con acción opcional a la derecha ("See All"). */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: () -> Unit = {},
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        if (actionText != null) {
            Text(actionText, style = MaterialTheme.typography.bodySmall, color = BreakUTheme.colors.primary, modifier = Modifier.clickable(onClick = onAction))
        }
    }
}

/** Barra de búsqueda gris claro. */
@Composable
fun BreakUSearchBar(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = {
            Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = BreakUTheme.colors.onSurfaceVariant)
        },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = BreakUTheme.colors.onSurfaceVariant) },
        shape = RoundedCornerShape(BreakUTheme.radius.medium),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = BreakUTheme.colors.surfaceVariant,
            unfocusedContainerColor = BreakUTheme.colors.surfaceVariant,
            focusedTextColor = BreakUTheme.colors.onSurface,
            unfocusedTextColor = BreakUTheme.colors.onSurface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}
