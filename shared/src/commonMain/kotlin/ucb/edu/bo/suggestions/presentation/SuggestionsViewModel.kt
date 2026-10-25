package ucb.edu.bo.suggestions.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.core.domain.ObserveConnectivityUseCase
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.suggestions.domain.usecase.GetSuggestionsUseCase

class SuggestionsViewModel(
    private val getSuggestions: GetSuggestionsUseCase,
    private val syncAll: SyncAllUseCase,
    private val observeConnectivity: ObserveConnectivityUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SuggestionsState())
    val state: StateFlow<SuggestionsState> = _state.asStateFlow()

    private val _effect = Channel<SuggestionsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        load()
        observeNetwork()
    }

    fun emitEvent(event: SuggestionsEvent) {
        when (event) {
            is SuggestionsEvent.OnInitialCategory -> _state.update { it.copy(category = event.category) }
            is SuggestionsEvent.OnCategoryClick -> _state.update {
                it.copy(category = if (it.category == event.category) null else event.category)
            }
            is SuggestionsEvent.OnDurationClick -> _state.update {
                it.copy(maxMinutes = if (it.maxMinutes == event.minutes) null else event.minutes)
            }
            is SuggestionsEvent.OnStartClick -> send(SuggestionsEffect.NavigateToTimer(event.suggestionId))
            SuggestionsEvent.OnSearchClick -> send(SuggestionsEffect.NavigateToPlaces)
            SuggestionsEvent.OnRetry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getSuggestions()
                .onSuccess { list ->
                    _state.update { it.copy(all = list, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "No se pudieron cargar las sugerencias")
                    }
                }
            syncAll()
            getSuggestions().onSuccess { list -> _state.update { it.copy(all = list) } }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            observeConnectivity().collect { online ->
                val wasOffline = _state.value.isOffline
                _state.update { it.copy(isOffline = !online) }
                if (online && wasOffline) load()
            }
        }
    }

    private fun send(effect: SuggestionsEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
