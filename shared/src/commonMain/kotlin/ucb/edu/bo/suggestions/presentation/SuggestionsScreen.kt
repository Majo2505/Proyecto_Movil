package ucb.edu.bo.suggestions.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.mood_energetic
import proyecto.shared.generated.resources.mood_focused
import proyecto.shared.generated.resources.mood_social
import proyecto.shared.generated.resources.mood_tired
import proyecto.shared.generated.resources.designsystem_duration_minutes
import proyecto.shared.generated.resources.suggestions_category_label
import proyecto.shared.generated.resources.suggestions_time_label
import proyecto.shared.generated.resources.suggestions_empty
import proyecto.shared.generated.resources.suggestions_error_load
import proyecto.shared.generated.resources.suggestions_mood_card_title
import proyecto.shared.generated.resources.suggestions_no_results
import proyecto.shared.generated.resources.suggestions_other_section
import proyecto.shared.generated.resources.suggestions_recommended_badge
import proyecto.shared.generated.resources.suggestions_recommended_section
import proyecto.shared.generated.resources.suggestions_refresh
import proyecto.shared.generated.resources.suggestions_search_places
import proyecto.shared.generated.resources.suggestions_start
import proyecto.shared.generated.resources.suggestions_title
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.BreakUFilterChip
import ucb.edu.bo.core.designsystem.components.icon
import ucb.edu.bo.core.designsystem.components.label
import ucb.edu.bo.core.designsystem.components.CategoryIcon
import ucb.edu.bo.core.designsystem.components.CategoryTag
import ucb.edu.bo.core.designsystem.components.DurationLabel
import ucb.edu.bo.core.designsystem.components.EmptyView
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.OfflineBanner
import ucb.edu.bo.core.designsystem.components.PlaceLabel
import ucb.edu.bo.core.designsystem.components.BrandHeader
import ucb.edu.bo.core.designsystem.components.SectionHeader
import ucb.edu.bo.core.designsystem.components.SmallButton
import ucb.edu.bo.core.designsystem.iconContainer
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.suggestions.domain.model.Suggestion

private val Mood.icon: ImageVector
    get() = when (this) {
        Mood.CANSADO -> Icons.Filled.Bedtime
        Mood.ENFOCADO -> Icons.AutoMirrored.Filled.MenuBook
        Mood.ENERGETICO -> Icons.Filled.Bolt
        Mood.SOCIAL -> Icons.Filled.Groups
    }

private val Mood.labelResource: StringResource
    get() = when (this) {
        Mood.CANSADO -> Res.string.mood_tired
        Mood.ENFOCADO -> Res.string.mood_focused
        Mood.ENERGETICO -> Res.string.mood_energetic
        Mood.SOCIAL -> Res.string.mood_social
    }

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
    val visible = state.visible
    val hasMoodPersonalization = state.currentMood != null && state.category == null
    val targetCategory = state.currentMood?.category
    val recommended = if (hasMoodPersonalization && targetCategory != null) {
        visible.filter { it.category == targetCategory }
    } else {
        emptyList()
    }
    val others = if (hasMoodPersonalization && targetCategory != null) {
        visible.filter { it.category != targetCategory }
    } else {
        visible
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.large),
        contentPadding = PaddingValues(
            start = BreakUTheme.spacing.large,
            end = BreakUTheme.spacing.large,
            bottom = BreakUTheme.spacing.extraLarge,
        ),
    ) {
        item(key = "header") {
            SuggestionsHeader(state, onEvent)
        }
        when {
            state.isLoading -> item { LoadingView() }
            state.error != null -> item {
                val errorMessage = when (state.error) {
                    "ERROR_LOAD_SUGGESTIONS", "No se pudieron cargar las sugerencias" -> stringResource(Res.string.suggestions_error_load)
                    else -> state.error
                }
                ErrorView(errorMessage, onRetry = { onEvent(SuggestionsEvent.OnRetry) })
            }
            state.all.isEmpty() -> item {
                EmptyView(stringResource(Res.string.suggestions_empty), actionText = stringResource(Res.string.suggestions_refresh)) {
                    onEvent(SuggestionsEvent.OnRetry)
                }
            }
            visible.isEmpty() -> item { EmptyView(stringResource(Res.string.suggestions_no_results)) }
            else -> {
                if (recommended.isNotEmpty()) {
                    item {
                        SectionHeader(stringResource(Res.string.suggestions_recommended_section))
                    }
                    items(recommended, key = { "rec_${it.id}" }) { s ->
                        SuggestionCard(s.localized(), isRecommended = true, onStart = { onEvent(SuggestionsEvent.OnStartClick(s.id)) })
                    }
                }

                if (others.isNotEmpty()) {
                    if (recommended.isNotEmpty()) {
                        item {
                            SectionHeader(stringResource(Res.string.suggestions_other_section))
                        }
                    }
                    items(others, key = { "other_${it.id}" }) { s ->
                        val isRec = state.currentMood != null && s.category == targetCategory
                        SuggestionCard(s.localized(), isRecommended = isRec, onStart = { onEvent(SuggestionsEvent.OnStartClick(s.id)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionsHeader(state: SuggestionsState, onEvent: (SuggestionsEvent) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            BrandHeader()
            IconButton(onClick = { onEvent(SuggestionsEvent.OnSearchClick) }, modifier = Modifier.align(Alignment.CenterEnd)) {
                Icon(Icons.Filled.Search, contentDescription = stringResource(Res.string.suggestions_search_places))
            }
        }
        Text(
            stringResource(Res.string.suggestions_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = BreakUTheme.spacing.medium),
        )
        if (state.isOffline) OfflineBanner()

        if (state.currentMood != null) {
            SuggestionsMoodCard(mood = state.currentMood)
            Spacer(Modifier.height(BreakUTheme.spacing.small))
        }

        FilterLabel(stringResource(Res.string.suggestions_time_label))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small)) {
            items(DurationFilters) { minutes ->
                BreakUFilterChip(
                    label = stringResource(Res.string.designsystem_duration_minutes, minutes),
                    selected = state.maxMinutes == minutes,
                    onClick = { onEvent(SuggestionsEvent.OnDurationClick(minutes)) },
                )
            }
        }
        FilterLabel(stringResource(Res.string.suggestions_category_label))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small)) {
            items(Category.entries) { category ->
                BreakUFilterChip(
                    label = category.label,
                    selected = state.category == category,
                    onClick = { onEvent(SuggestionsEvent.OnCategoryClick(category)) },
                    icon = category.icon,
                    category = category,
                )
            }
        }
    }
}

@Composable
private fun FilterLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(top = BreakUTheme.spacing.small, bottom = BreakUTheme.spacing.extraSmall),
    )
}

@Composable
private fun SuggestionsMoodCard(mood: Mood) {
    val category = mood.category
    val moodName = stringResource(mood.labelResource)
    BreakUCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(category.iconContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = mood.icon,
                    contentDescription = null,
                    tint = category.accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
                Text(
                    text = moodName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BreakUTheme.colors.onSurface,
                )
                Text(
                    text = stringResource(Res.string.suggestions_mood_card_title, moodName),
                    style = MaterialTheme.typography.bodySmall,
                    color = BreakUTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SuggestionCard(
    suggestion: Suggestion,
    isRecommended: Boolean = false,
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
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
                        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
                    ) {
                        CategoryTag(suggestion.category)
                        if (isRecommended) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(BreakUTheme.radius.small))
                                    .background(BreakUTheme.colors.primaryContainer)
                                    .padding(horizontal = BreakUTheme.spacing.small, vertical = BreakUTheme.spacing.extraSmall),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = BreakUTheme.colors.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(Res.string.suggestions_recommended_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BreakUTheme.colors.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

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
