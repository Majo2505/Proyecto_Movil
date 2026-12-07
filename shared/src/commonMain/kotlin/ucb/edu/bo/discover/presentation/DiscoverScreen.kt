package ucb.edu.bo.discover.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.common_retry
import proyecto.shared.generated.resources.discover_empty
import proyecto.shared.generated.resources.discover_error_load
import proyecto.shared.generated.resources.discover_tab_clubs
import proyecto.shared.generated.resources.discover_tab_today
import proyecto.shared.generated.resources.discover_tab_week
import proyecto.shared.generated.resources.discover_title
import proyecto.shared.generated.resources.discover_view_details
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.animation.SkeletonList
import ucb.edu.bo.core.designsystem.animation.StaggeredItem
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.EmptyView
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.OfflineBanner
import ucb.edu.bo.core.designsystem.components.BrandHeader
import ucb.edu.bo.core.designsystem.components.SmallButton
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent

@Composable
fun DiscoverScreen(
    onNavigateToDetail: (Int) -> Unit,
    viewModel: DiscoverViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is DiscoverEffect.NavigateToDetail -> onNavigateToDetail(effect.eventId)
            }
        }
    }

    DiscoverContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun DiscoverContent(state: DiscoverState, onEvent: (DiscoverEvent) -> Unit) {
    val isEnglish = Locale.current.language == "en"
    LaunchedEffect(isEnglish) { onEvent(DiscoverEvent.OnLanguageShown(isEnglish)) }

    Column(Modifier.fillMaxSize().padding(horizontal = BreakUTheme.spacing.large)) {
        BrandHeader()
        Text(
            stringResource(Res.string.discover_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(bottom = BreakUTheme.spacing.medium),
        )
        if (state.isOffline) OfflineBanner()
        PrimaryTabRow(
            selectedTabIndex = state.selectedTab.ordinal,
            containerColor = BreakUTheme.colors.background,
            contentColor = BreakUTheme.colors.primary,
        ) {
            EventTab.entries.forEach { tab ->
                Tab(
                    selected = tab == state.selectedTab,
                    onClick = { onEvent(DiscoverEvent.OnTabSelected(tab)) },
                    text = {
                        Text(
                            stringResource(tab.labelResource),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    unselectedContentColor = BreakUTheme.colors.onSurfaceVariant,
                )
            }
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            contentPadding = PaddingValues(bottom = BreakUTheme.spacing.large),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "quote") {
                DailyQuoteSection(state.quoteDay, state.remoteQuote.takeIf { isEnglish })
            }
            when {
                state.isLoading -> item(key = "loading") { SkeletonList(count = 3) }
                state.hasError -> item(key = "error") {
                    ErrorView(
                        stringResource(Res.string.discover_error_load),
                        onRetry = { onEvent(DiscoverEvent.OnRetry) },
                    )
                }
                state.events.isEmpty() -> item(key = "empty") {
                    EmptyView(
                        stringResource(Res.string.discover_empty),
                        actionText = stringResource(Res.string.common_retry),
                        onAction = { onEvent(DiscoverEvent.OnRetry) },
                    )
                }
                else -> itemsIndexed(state.events, key = { _, event -> event.id }) { index, event ->
                    StaggeredItem(index) {
                        EventCard(event.localized(), onDetails = { onEvent(DiscoverEvent.OnDetailsClick(event.id)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun EventCard(event: UniversityEvent, onDetails: () -> Unit) {
    BreakUCard {
        Column(verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small)) {
            EventImage(event, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
            Text(
                event.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            EventInfoRow(Icons.Filled.Schedule, event.time)
            EventInfoRow(Icons.Filled.LocationOn, event.place)
            SmallButton(stringResource(Res.string.discover_view_details), onClick = onDetails)
        }
    }
}

private val EventTab.labelResource: StringResource
    get() = when (this) {
        EventTab.HOY -> Res.string.discover_tab_today
        EventTab.ESTA_SEMANA -> Res.string.discover_tab_week
        EventTab.CLUBS -> Res.string.discover_tab_clubs
    }
