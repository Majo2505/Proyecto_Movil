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
import ucb.edu.bo.discover.domain.usecase.GetEventUseCase

class EventDetailViewModel(private val getEvent: GetEventUseCase) : ViewModel() {

    private val _state = MutableStateFlow(EventDetailState())
    val state: StateFlow<EventDetailState> = _state.asStateFlow()

    private val _effect = Channel<EventDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun emitEvent(event: EventDetailEvent) {
        when (event) {
            is EventDetailEvent.OnLoad -> load(event.eventId)
            EventDetailEvent.OnBackClick -> viewModelScope.launch { _effect.send(EventDetailEffect.NavigateBack) }
        }
    }

    private fun load(eventId: Int) {
        if (_state.value.event?.id == eventId) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getEvent(eventId)
                .onSuccess { event -> _state.update { it.copy(event = event, isLoading = false) } }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "No se pudo cargar el evento") }
                }
        }
    }
}
