package ucb.edu.bo.places.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ucb.edu.bo.core.designsystem.components.ActivityRow
import ucb.edu.bo.core.designsystem.components.BreakUSearchBar
import ucb.edu.bo.core.designsystem.components.CategoryChip
import ucb.edu.bo.core.designsystem.components.EmptyView
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.OfflineBanner
import ucb.edu.bo.core.domain.Category

@Composable
fun PlacesScreen(viewModel: PlacesViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PlacesContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun PlacesContent(state: PlacesState, onEvent: (PlacesEvent) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        BreakUSearchBar(
            value = state.query,
            onValueChange = { onEvent(PlacesEvent.OnQueryChange(it)) },
            placeholder = "Buscar lugares en el campus",
            modifier = Modifier.padding(top = 12.dp),
        )
        if (state.isOffline) OfflineBanner(Modifier.padding(top = 8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 12.dp)) {
            items(Category.entries) { category ->
                CategoryChip(
                    category = category,
                    selected = state.category == category,
                    onClick = { onEvent(PlacesEvent.OnCategoryClick(category)) },
                )
            }
        }

        val visible = state.visible
        when {
            state.isLoading -> LoadingView()
            state.error != null -> ErrorView(state.error, onRetry = { onEvent(PlacesEvent.OnRetry) })
            visible.isEmpty() -> EmptyView("No se encontraron lugares")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                items(visible, key = { it.id }) { p ->
                    ActivityRow(title = p.name, place = p.place, minutes = p.minutes, category = p.category)
                }
            }
        }
    }
}