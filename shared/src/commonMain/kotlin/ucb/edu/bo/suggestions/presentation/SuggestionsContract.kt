package ucb.edu.bo.suggestions.presentation

import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.usecase.PrioritizeSuggestionsUseCase

val DurationFilters = listOf(15, 25, 30)

data class SuggestionsState(
    val all: List<Suggestion> = emptyList(),
    val category: Category? = null,
    val maxMinutes: Int? = null,
    val currentMood: Mood? = null,
    val isLoading: Boolean = true,
    val isOffline: Boolean = false,
    val error: String? = null,
) {
    val filtered: List<Suggestion>
        get() = all.filter { s ->
            (category == null || s.category == category) && (maxMinutes == null || s.minutes <= maxMinutes)
        }

    val visible: List<Suggestion>
        get() = if (currentMood != null && category == null) {
            PrioritizeSuggestionsUseCase()(filtered, currentMood)
        } else {
            filtered.sortedBy { it.minutes }
        }
}

sealed interface SuggestionsEvent {
    data class OnInitialCategory(val category: Category?) : SuggestionsEvent

    data class OnCategoryClick(val category: Category) : SuggestionsEvent

    data class OnDurationClick(val minutes: Int) : SuggestionsEvent

    data class OnStartClick(val suggestionId: Int) : SuggestionsEvent

    data object OnSearchClick : SuggestionsEvent

    data object OnRetry : SuggestionsEvent
}

sealed interface SuggestionsEffect {
    data object NavigateToPlaces : SuggestionsEffect

    data class NavigateToTimer(val suggestionId: Int) : SuggestionsEffect
}
