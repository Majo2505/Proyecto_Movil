package ucb.edu.bo.discover.presentation

import ucb.edu.bo.discover.domain.model.UniversityEvent

data class EventDetailState(
    val event: UniversityEvent? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
)

sealed interface EventDetailEvent {
    data class OnLoad(val eventId: Int) : EventDetailEvent

    data object OnBackClick : EventDetailEvent
}

sealed interface EventDetailEffect {
    data object NavigateBack : EventDetailEffect
}
