package ucb.edu.bo.home.presentation

import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.home.domain.model.Gap
import ucb.edu.bo.home.domain.model.HomeSuggestion

data class HomeState(
    val gap: Gap? = null,
    val suggestions: List<HomeSuggestion> = emptyList(),
    val appConfig: AppConfig = AppConfig.DEFAULT,
    val isLoading: Boolean = true,
    val error: String? = null,
)

sealed interface HomeEvent {
    data class OnCategoryClick(val category: Category) : HomeEvent

    data object OnMoodClick : HomeEvent

    data object OnSeeAllClick : HomeEvent

    data object OnCalendarClick : HomeEvent

    data object OnRetry : HomeEvent
}

sealed interface HomeEffect {
    data class NavigateToSuggestions(val category: Category?) : HomeEffect

    data object NavigateToMood : HomeEffect
}