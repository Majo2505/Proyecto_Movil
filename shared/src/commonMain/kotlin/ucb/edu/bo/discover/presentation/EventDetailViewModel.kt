package ucb.edu.bo.discover.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.core.analytics.AnalyticsEvents
import ucb.edu.bo.core.analytics.AnalyticsParams
import ucb.edu.bo.core.analytics.AnalyticsTracker
import ucb.edu.bo.discover.domain.usecase.GetEventUseCase
import ucb.edu.bo.discover.domain.usecase.ObserveFavoriteEventsUseCase
import ucb.edu.bo.discover.domain.usecase.ToggleFavoriteEventUseCase

class EventDetailViewModel(
    private val getEvent: GetEventUseCase,
    private val observeFavorites: ObserveFavoriteEventsUseCase,
    private val toggleFavorite: ToggleFavoriteEventUseCase,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _state = MutableStateFlow(EventDetailState())
    val state: StateFlow<EventDetailState> = _state.asStateFlow()

    private val _effect = Channel<EventDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var requestedId: Int? = null

    init {
        viewModelScope.launch {
            observeFavorites().collect { favorites ->
                _state.update { it.copy(isFavorite = it.event?.id in favorites) }
            }
        }
    }

    fun emitEvent(event: EventDetailEvent) {
        when (event) {
            is EventDetailEvent.OnLoad -> load(event.eventId)
            EventDetailEvent.OnRetry -> requestedId?.let(::load)
            EventDetailEvent.OnFavoriteClick -> _state.value.event?.let { toggleFavorite(it.id) }
            EventDetailEvent.OnBackClick -> viewModelScope.launch { _effect.send(EventDetailEffect.NavigateBack) }
        }
    }

    private fun load(eventId: Int) {
        requestedId = eventId
        if (_state.value.event?.id == eventId) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getEvent(eventId)
                .onSuccess { event ->
                    _state.update {
                        it.copy(event = event, isFavorite = event.id in observeFavorites().value, isLoading = false)
                    }
                    analytics.logEvent(AnalyticsEvents.EVENT_OPENED, mapOf(AnalyticsParams.EVENT_ID to event.id.toString()))
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message.orEmpty()) }
                }
        }
    }
}
