package ucb.edu.bo.discover.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.components.CategoryTag
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.PlaceLabel
import ucb.edu.bo.core.designsystem.components.PrimaryButton
import ucb.edu.bo.discover.domain.model.UniversityEvent

@Composable
fun EventDetailScreen(
    eventId: Int,
    onNavigateBack: () -> Unit,
    viewModel: EventDetailViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(eventId) {
        viewModel.emitEvent(EventDetailEvent.OnLoad(eventId))
    }
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                EventDetailEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    EventDetailContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun EventDetailContent(state: EventDetailState, onEvent: (EventDetailEvent) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            IconButton(onClick = { onEvent(EventDetailEvent.OnBackClick) }, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text("Detalle del evento", style = MaterialTheme.typography.titleMedium, color = BreakUTheme.colors.primary)
        }

        val event = state.event
        when {
            state.isLoading -> LoadingView()
            state.error != null -> ErrorView(state.error, onRetry = { onEvent(EventDetailEvent.OnBackClick) })
            event != null -> EventDetailBody(event, onBack = { onEvent(EventDetailEvent.OnBackClick) })
        }
    }
}

@Composable
private fun EventDetailBody(event: UniversityEvent, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
    ) {
        EventImage(event, Modifier.fillMaxWidth().aspectRatio(16f / 9f), iconSize = 64.dp)
        CategoryTag(event.category)
        Text(event.title, style = MaterialTheme.typography.headlineMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Filled.Schedule, null, tint = BreakUTheme.colors.onSurfaceVariant, modifier = Modifier.size(14.dp))
            Text(event.time, style = MaterialTheme.typography.bodyMedium, color = BreakUTheme.colors.onSurfaceVariant)
        }
        PlaceLabel(event.place)
        Text("Descripción", style = MaterialTheme.typography.titleMedium)
        Text(
            event.description.ifBlank { "Pronto tendremos más detalles de este evento." },
            style = MaterialTheme.typography.bodyMedium,
        )
        PrimaryButton(
            text = "Volver a eventos",
            onClick = onBack,
            modifier = Modifier.padding(top = BreakUTheme.spacing.small, bottom = BreakUTheme.spacing.extraLarge),
        )
    }
}
