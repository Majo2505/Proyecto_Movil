package ucb.edu.bo.core.designsystem.components

import ucb.edu.bo.core.designsystem.main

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.core.designsystem.ColorMarca
import ucb.edu.bo.core.designsystem.NeutroMedio

/** Tarjeta blanca con sombra suave, base de las listas. */
@Composable
fun BreakUCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp), content = content)
    }
}

/** Duración con ícono de reloj, coloreada según la categoría. */
@Composable
fun DurationLabel(minutes: Int, category: Category, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Filled.Timer, null, tint = category.main, modifier = Modifier.size(14.dp))
        Text("$minutes min", style = MaterialTheme.typography.labelLarge, color = category.main)
    }
}

/** Lugar con ícono de ubicación. */
@Composable
fun PlaceLabel(place: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(Icons.Filled.LocationOn, null, tint = NeutroMedio, modifier = Modifier.size(12.dp))
        Text(place, style = MaterialTheme.typography.bodySmall, color = NeutroMedio)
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
            color = Color.White.copy(alpha = 0.25f),
            strokeWidth = 4.dp,
        )
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.size(size),
            color = Color.White,
            strokeWidth = 4.dp,
        )
        Text(
            "${(progress * 100).toInt()}%",
            color = Color.White,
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ColorMarca),
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}
