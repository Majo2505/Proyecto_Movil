package ucb.edu.bo.places.presentation

import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.places.domain.model.CampusPlace

data class PlacesState(
    val all: List<CampusPlace> = emptyList(),
    val query: String = "",
    val category: Category? = null,
    val isLoading: Boolean = true,
    val isOffline: Boolean = false,
    val hasError: Boolean = false,
) {
    val visible: List<CampusPlace>
        get() = all.filter { p ->
            (category == null || p.category == category) &&
                (query.isBlank() || p.name.contains(query, ignoreCase = true) || p.place.contains(query, ignoreCase = true))
        }
}

sealed interface PlacesEvent {
    data class OnQueryChange(val query: String) : PlacesEvent

    data class OnCategoryClick(val category: Category) : PlacesEvent

    data object OnClearFilters : PlacesEvent

    data object OnRetry : PlacesEvent
}