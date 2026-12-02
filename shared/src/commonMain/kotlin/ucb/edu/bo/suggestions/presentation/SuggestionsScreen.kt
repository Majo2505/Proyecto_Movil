package ucb.edu.bo.suggestions.presentation

import proyecto.shared.generated.resources.suggestions_duration_filter
import proyecto.shared.generated.resources.suggestions_empty
import proyecto.shared.generated.resources.suggestions_error_load
import proyecto.shared.generated.resources.suggestions_no_results
import proyecto.shared.generated.resources.suggestions_refresh
import proyecto.shared.generated.resources.suggestions_search_places
import proyecto.shared.generated.resources.suggestions_start
import proyecto.shared.generated.resources.suggestions_title
import proyecto.shared.generated.resources.Res
import org.jetbrains.compose.resources.stringResource

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.CategoryChip
import ucb.edu.bo.core.designsystem.components.CategoryIcon
import ucb.edu.bo.core.designsystem.components.CategoryTag
import ucb.edu.bo.core.designsystem.components.DurationLabel
import ucb.edu.bo.core.designsystem.components.EmptyView
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.OfflineBanner
import ucb.edu.bo.core.designsystem.components.PlaceLabel
import ucb.edu.bo.core.designsystem.components.ScreenTitle
import ucb.edu.bo.core.designsystem.components.SmallButton
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.suggestions.domain.model.Suggestion

@Composable
fun SuggestionsScreen(
    initialCategory: Category?,
    onNavigateToPlaces: () -> Unit,
    onNavigateToTimer: (Int) -> Unit,
    viewModel: SuggestionsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(initialCategory) {
        viewModel.emitEvent(SuggestionsEvent.OnInitialCategory(initialCategory))
    }
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SuggestionsEffect.NavigateToPlaces -> onNavigateToPlaces()
                is SuggestionsEffect.NavigateToTimer -> onNavigateToTimer(effect.suggestionId)
            }
        }
    }

    SuggestionsContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun SuggestionsContent(state: SuggestionsState, onEvent: (SuggestionsEvent) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ScreenTitle("BreakU")
            IconButton(onClick = { onEvent(SuggestionsEvent.OnSearchClick) }, modifier = Modifier.align(Alignment.CenterEnd)) {
                Icon(Icons.Filled.Search, contentDescription = stringResource(Res.string.suggestions_search_places))
            }
        }
        Text(
            stringResource(Res.string.suggestions_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )
        if (state.isOffline) OfflineBanner()

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(DurationFilters) { minutes ->
                CategoryChip(
                    category = Category.ESTUDIO,
                    selected = state.maxMinutes == minutes,
                    onClick = { onEvent(SuggestionsEvent.OnDurationClick(minutes)) },
                    label = stringResource(Res.string.suggestions_duration_filter, minutes),
                )
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            items(Category.entries) { category ->
                CategoryChip(
                    category = category,
                    selected = state.category == category,
                    onClick = { onEvent(SuggestionsEvent.OnCategoryClick(category)) },
                )
            }
        }

        val visible = state.visible.sortedBy { it.minutes }
        when {
            state.isLoading -> LoadingView()
            state.error != null -> {
                val errorMessage = when (state.error) {
                    "ERROR_LOAD_SUGGESTIONS", "No se pudieron cargar las sugerencias" -> stringResource(Res.string.suggestions_error_load)
                    else -> state.error
                }
                ErrorView(errorMessage, onRetry = { onEvent(SuggestionsEvent.OnRetry) })
            }
            state.all.isEmpty() -> EmptyView(stringResource(Res.string.suggestions_empty), actionText = stringResource(Res.string.suggestions_refresh)) {
                onEvent(SuggestionsEvent.OnRetry)
            }
            visible.isEmpty() -> EmptyView(stringResource(Res.string.suggestions_no_results))
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 24.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
                items(visible, key = { it.id }) { s ->
                    SuggestionCard(s.localized(), onStart = { onEvent(SuggestionsEvent.OnStartClick(s.id)) })
                }
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    suggestion: Suggestion,
    onStart: () -> Unit,
) {
    BreakUCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CategoryTag(suggestion.category)

                    Text(
                        text = suggestion.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                CategoryIcon(suggestion.category)
            }

            Text(
                text = suggestion.description,
                style = MaterialTheme.typography.bodyMedium,
                color = BreakUTheme.colors.onSurfaceVariant,
            )

            PlaceLabel(suggestion.place)

            HorizontalDivider(
                color = BreakUTheme.colors.cardBorder,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.weight(1f)) {
                    DurationLabel(
                        suggestion.minutes,
                        suggestion.category,
                    )
                }

                SmallButton(stringResource(Res.string.suggestions_start), onClick = onStart)
            }
        }
    }
}
