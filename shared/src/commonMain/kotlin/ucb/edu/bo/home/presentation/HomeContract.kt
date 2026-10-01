package ucb.edu.bo.home.presentation

import ucb.edu.bo.core.designsystem.Category
import ucb.edu.bo.home.domain.model.Gap
import ucb.edu.bo.home.domain.model.HomeSuggestion

data class HomeState(
    val gap: Gap? = null,
    val suggestions: List<HomeSuggestion> = emptyList(),
)

sealed interface HomeEvent {
    data class OnCategoryClick(val category: Category) : HomeEvent

    data object OnMoodClick : HomeEvent

    data object OnSeeAllClick : HomeEvent

    data object OnCalendarClick : HomeEvent
}

sealed interface HomeEffect {
    data class NavigateToSuggestions(val category: Category?) : HomeEffect

    data object NavigateToMood : HomeEffect
}
