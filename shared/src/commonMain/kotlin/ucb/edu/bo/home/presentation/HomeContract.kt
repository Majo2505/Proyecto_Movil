package ucb.edu.bo.home.presentation

import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.schedule.domain.model.ScheduleStatus
import ucb.edu.bo.suggestions.domain.model.Suggestion

data class HomeState(
    val status: ScheduleStatus? = null,
    val suggestions: List<Suggestion> = emptyList(),
    val currentMood: Mood? = null,
    val appConfig: AppConfig = AppConfig.DEFAULT,
    val isLoading: Boolean = true,
    val isOffline: Boolean = false,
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

    data object NavigateToSchedule : HomeEffect
}
