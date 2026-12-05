package ucb.edu.bo.discover.presentation

import ucb.edu.bo.discover.domain.model.UniversityEvent

data class EventDetailState(
    val event: UniversityEvent? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
)

sealed interface EventDetailEvent {
    data class OnLoad(val eventId: Int) : EventDetailEvent

    data object OnRetry : EventDetailEvent

    data object OnFavoriteClick : EventDetailEvent

    data object OnBackClick : EventDetailEvent
}

sealed interface EventDetailEffect {
    data object NavigateBack : EventDetailEffect
}
