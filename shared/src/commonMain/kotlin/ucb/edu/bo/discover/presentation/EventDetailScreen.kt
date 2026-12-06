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
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.discover_back_to_events
import proyecto.shared.generated.resources.discover_description
import proyecto.shared.generated.resources.discover_detail_title
import proyecto.shared.generated.resources.discover_error_detail
import proyecto.shared.generated.resources.discover_favorite
import proyecto.shared.generated.resources.discover_no_description
import proyecto.shared.generated.resources.common_back
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.animation.AnimatedHeart
import ucb.edu.bo.core.designsystem.animation.SkeletonList
import ucb.edu.bo.core.designsystem.components.CategoryTag
import ucb.edu.bo.core.designsystem.components.ErrorView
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
    Column(Modifier.fillMaxSize().padding(horizontal = BreakUTheme.spacing.large)) {
        Box(
            Modifier.fillMaxWidth().padding(vertical = BreakUTheme.spacing.small),
            contentAlignment = Alignment.Center,
        ) {
            IconButton(onClick = { onEvent(EventDetailEvent.OnBackClick) }, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.common_back))
            }
            Text(
                stringResource(Res.string.discover_detail_title),
                style = MaterialTheme.typography.titleMedium,
                color = BreakUTheme.colors.primary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 48.dp),
            )
        }

        val event = state.event?.localized()
        when {
            state.isLoading -> SkeletonList(count = 3)
            state.hasError -> ErrorView(
                stringResource(Res.string.discover_error_detail),
                onRetry = { onEvent(EventDetailEvent.OnRetry) },
            )
            event != null -> {
                EventDetailBody(
                    event = event,
                    isFavorite = state.isFavorite,
                    onFavoriteClick = { onEvent(EventDetailEvent.OnFavoriteClick) },
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = stringResource(Res.string.discover_back_to_events),
                    onClick = { onEvent(EventDetailEvent.OnBackClick) },
                    modifier = Modifier.padding(vertical = BreakUTheme.spacing.medium),
                )
            }
        }
    }
}

@Composable
private fun EventDetailBody(
    event: UniversityEvent,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
    ) {
        EventImage(event, Modifier.fillMaxWidth().aspectRatio(16f / 9f), iconSize = 64.dp)
        CategoryTag(event.category)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(event.title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            AnimatedHeart(
                selected = isFavorite,
                onClick = onFavoriteClick,
                contentDescription = stringResource(Res.string.discover_favorite),
            )
        }
        EventInfoRow(Icons.Filled.Schedule, event.time)
        EventInfoRow(Icons.Filled.LocationOn, event.place)
        Text(stringResource(Res.string.discover_description), style = MaterialTheme.typography.titleMedium)
        Text(
            event.description.ifBlank { stringResource(Res.string.discover_no_description) },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
fun EventInfoRow(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall),
    ) {
        Icon(icon, contentDescription = null, tint = BreakUTheme.colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = BreakUTheme.colors.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
