package ucb.edu.bo.places.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.designsystem_duration_minutes
import proyecto.shared.generated.resources.places_clear_filters
import proyecto.shared.generated.resources.places_empty
import proyecto.shared.generated.resources.places_error_load
import proyecto.shared.generated.resources.places_search_placeholder
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.animation.SkeletonList
import ucb.edu.bo.core.designsystem.animation.StaggeredItem
import ucb.edu.bo.core.designsystem.border
import ucb.edu.bo.core.designsystem.components.BreakUSearchBar
import ucb.edu.bo.core.designsystem.components.CategoryChip
import ucb.edu.bo.core.designsystem.components.CategoryIcon
import ucb.edu.bo.core.designsystem.components.EmptyView
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.OfflineBanner
import ucb.edu.bo.core.designsystem.container
import ucb.edu.bo.core.designsystem.onContainer
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.places.domain.model.CampusPlace

@Composable
fun PlacesScreen(viewModel: PlacesViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PlacesContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun PlacesContent(state: PlacesState, onEvent: (PlacesEvent) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = BreakUTheme.spacing.large)) {
        BreakUSearchBar(
            value = state.query,
            onValueChange = { onEvent(PlacesEvent.OnQueryChange(it)) },
            placeholder = stringResource(Res.string.places_search_placeholder),
            modifier = Modifier.padding(top = BreakUTheme.spacing.medium),
        )
        if (state.isOffline) OfflineBanner(Modifier.padding(top = BreakUTheme.spacing.small))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
            modifier = Modifier.padding(vertical = BreakUTheme.spacing.medium),
        ) {
            items(Category.entries) { category ->
                CategoryChip(
                    category = category,
                    selected = state.category == category,
                    onClick = { onEvent(PlacesEvent.OnCategoryClick(category)) },
                )
            }
        }

        val visible = state.copy(all = state.all.map { it.localized() }).visible
        when {
            state.isLoading -> SkeletonList(count = 4)
            state.hasError -> ErrorView(
                stringResource(Res.string.places_error_load),
                onRetry = { onEvent(PlacesEvent.OnRetry) },
            )
            visible.isEmpty() -> EmptyView(
                stringResource(Res.string.places_empty),
                actionText = stringResource(Res.string.places_clear_filters),
                onAction = { onEvent(PlacesEvent.OnClearFilters) },
            )
            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
                contentPadding = PaddingValues(bottom = BreakUTheme.spacing.large),
            ) {
                itemsIndexed(visible, key = { _, place -> place.id }) { index, place ->
                    StaggeredItem(index) { PlaceCard(place) }
                }
            }
        }
    }
}

@Composable
private fun PlaceCard(place: CampusPlace) {
    val category = place.category
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(BreakUTheme.radius.card),
        colors = CardDefaults.cardColors(containerColor = category.container, contentColor = category.onContainer),
        border = BorderStroke(1.dp, category.border),
    ) {
        Row(
            Modifier.padding(BreakUTheme.spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
        ) {
            CategoryIcon(category)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
                Text(place.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                PlaceDetail(Icons.Filled.LocationOn, place.place)
                PlaceDetail(Icons.Filled.Timer, stringResource(Res.string.designsystem_duration_minutes, place.minutes))
            }
        }
    }
}

@Composable
private fun PlaceDetail(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
