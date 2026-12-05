package ucb.edu.bo.discover.presentation

import ucb.edu.bo.core.domain.AppError
import ucb.edu.bo.discover.domain.model.DailyQuote
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent

data class DiscoverState(
    val selectedTab: EventTab = EventTab.HOY,
    val events: List<UniversityEvent> = emptyList(),
    val isLoading: Boolean = true,
    val isOffline: Boolean = false,
    val hasError: Boolean = false,
    val quote: DailyQuote? = null,
    val isQuoteLoading: Boolean = true,
    val quoteError: AppError? = null,
)

sealed interface DiscoverEvent {
    data class OnTabSelected(val tab: EventTab) : DiscoverEvent

    data class OnDetailsClick(val eventId: Int) : DiscoverEvent

    data object OnRetry : DiscoverEvent

    data object OnRetryQuote : DiscoverEvent
}

sealed interface DiscoverEffect {
    data class NavigateToDetail(val eventId: Int) : DiscoverEffect
}
