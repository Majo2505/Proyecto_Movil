package ucb.edu.bo.core.designsystem.components

import ucb.edu.bo.core.designsystem.accent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.designsystem_duration_minutes
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.core.designsystem.BreakUTheme

/** Tarjeta blanca con sombra suave, base de las listas. */
@Composable
fun BreakUCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BreakUTheme.radius.card),
        colors = CardDefaults.cardColors(containerColor = BreakUTheme.colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, BreakUTheme.colors.cardBorder),
    ) {
        Column(modifier = Modifier.padding(BreakUTheme.spacing.medium), content = content)
    }
}

/** Duración con ícono de reloj, coloreada según la categoría. */
@Composable
fun DurationLabel(minutes: Int, category: Category, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Filled.Timer, null, tint = category.accent, modifier = Modifier.size(16.dp))
        Text(stringResource(Res.string.designsystem_duration_minutes, minutes), style = MaterialTheme.typography.labelLarge, color = category.accent)
    }
}

/** Lugar con ícono de ubicación. */
@Composable
fun PlaceLabel(place: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Filled.LocationOn, null, tint = BreakUTheme.colors.onSurfaceVariant, modifier = Modifier.size(12.dp))
        Text(place, style = MaterialTheme.typography.bodySmall, color = BreakUTheme.colors.onSurfaceVariant)
    }
}

/** Fila de actividad: ícono, título, lugar y duración. */
@Composable
fun ActivityRow(
    title: String,
    place: String,
    minutes: Int,
    category: Category,
    modifier: Modifier = Modifier,
) {
    BreakUCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium)) {
            CategoryIcon(category)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                PlaceLabel(place)
            }
            DurationLabel(minutes, category)
        }
    }
}

/** Indicador circular de progreso con porcentaje al centro (sobre fondo de marca). */
@Composable
fun CircularPercent(progress: Float, modifier: Modifier = Modifier, size: Dp = 56.dp) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { 1f },
            modifier = Modifier.size(size),
            color = BreakUTheme.colors.onPrimary.copy(alpha = 0.25f),
            strokeWidth = 4.dp,
        )
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.size(size),
            color = BreakUTheme.colors.onPrimary,
            strokeWidth = 4.dp,
        )
        Text(
            "${(progress * 100).toInt()}%",
            color = BreakUTheme.colors.onPrimary,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

/** Tarjeta de color de marca para la brecha actual. */
@Composable
fun BrandCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BreakUTheme.radius.large),
        colors = CardDefaults.cardColors(containerColor = BreakUTheme.colors.primary),
        border = BorderStroke(1.dp, BreakUTheme.colors.cardBorder),
    ) {
        Column(Modifier.padding(BreakUTheme.spacing.large), content = content)
    }
}
