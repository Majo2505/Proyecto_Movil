package ucb.edu.bo.discover.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.iconContainer
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.PlaceLabel
import ucb.edu.bo.core.designsystem.components.ScreenTitle
import ucb.edu.bo.core.designsystem.components.SmallButton
import ucb.edu.bo.core.designsystem.components.icon
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent

@Composable
fun DiscoverScreen(viewModel: DiscoverViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DiscoverContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun DiscoverContent(state: DiscoverState, onEvent: (DiscoverEvent) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenTitle("BreakU")
        Text(
            "Eventos en la Universidad",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )
        PrimaryTabRow(
            selectedTabIndex = state.selectedTab.ordinal,
            containerColor = BreakUTheme.colors.background,
            contentColor = BreakUTheme.colors.primary,
        ) {
            EventTab.entries.forEach { tab ->
                Tab(
                    selected = tab == state.selectedTab,
                    onClick = { onEvent(DiscoverEvent.OnTabSelected(tab)) },
                    text = { Text(tab.label, style = MaterialTheme.typography.labelLarge) },
                    unselectedContentColor = BreakUTheme.colors.onSurfaceVariant,
                )
            }
        }
        when {
            state.isLoading -> LoadingView()
            state.error != null -> ErrorView(state.error, onRetry = { onEvent(DiscoverEvent.OnRetry) })
            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(vertical = 12.dp),
            ) {
                items(state.events, key = { it.id }) { e ->
                    EventCard(e, onDetails = { onEvent(DiscoverEvent.OnDetailsClick(e.id)) })
                }
            }
        }
    }
}

@Composable
private fun EventCard(event: UniversityEvent, onDetails: () -> Unit) {
    BreakUCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(event.title, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.Schedule, null, tint = BreakUTheme.colors.onSurfaceVariant, modifier = Modifier.size(12.dp))
                    Text(event.time, style = MaterialTheme.typography.bodySmall, color = BreakUTheme.colors.onSurfaceVariant)
                }
                PlaceLabel(event.place)
                SmallButton("Ver detalles", onClick = onDetails, modifier = Modifier.padding(top = 4.dp))
            }
            // Placeholder de la foto del evento
            Box(
                Modifier.size(96.dp).clip(RoundedCornerShape(12.dp)).background(event.category.iconContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(event.category.icon, contentDescription = null, tint = event.category.accent, modifier = Modifier.size(40.dp))
            }
        }
    }
}