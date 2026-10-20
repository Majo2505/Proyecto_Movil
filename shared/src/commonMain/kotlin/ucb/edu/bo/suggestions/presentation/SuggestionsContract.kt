package ucb.edu.bo.suggestions.presentation

import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.suggestions.domain.model.Suggestion

/** Duraciones máximas disponibles como filtro. */
val DurationFilters = listOf(15, 25, 30)

data class SuggestionsState(
    val all: List<Suggestion> = emptyList(),
    val category: Category? = null,
    val maxMinutes: Int? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
) {
    val visible: List<Suggestion>
        get() = all.filter { s ->
            (category == null || s.category == category) && (maxMinutes == null || s.minutes <= maxMinutes)
        }
}

sealed interface SuggestionsEvent {
    /** Categoría con la que se llegó (desde Mood o Inicio). */
    data class OnInitialCategory(val category: Category?) : SuggestionsEvent

    data class OnCategoryClick(val category: Category) : SuggestionsEvent

    data class OnDurationClick(val minutes: Int) : SuggestionsEvent

    data class OnStartClick(val suggestionId: Int) : SuggestionsEvent

    data object OnSearchClick : SuggestionsEvent

    data object OnRetry : SuggestionsEvent
}

sealed interface SuggestionsEffect {
    data object NavigateToPlaces : SuggestionsEffect
}