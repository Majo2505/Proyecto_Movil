package ucb.edu.bo.places.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.core.domain.ObserveConnectivityUseCase
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.places.domain.usecase.GetPlacesUseCase

class PlacesViewModel(
    private val getPlaces: GetPlacesUseCase,
    private val syncAll: SyncAllUseCase,
    private val observeConnectivity: ObserveConnectivityUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PlacesState())
    val state: StateFlow<PlacesState> = _state.asStateFlow()

    init {
        load()
        observeNetwork()
    }

    fun emitEvent(event: PlacesEvent) {
        when (event) {
            is PlacesEvent.OnQueryChange -> _state.update { it.copy(query = event.query) }
            is PlacesEvent.OnCategoryClick -> _state.update {
                it.copy(category = if (it.category == event.category) null else event.category)
            }
            PlacesEvent.OnClearFilters -> _state.update { it.copy(query = "", category = null) }
            PlacesEvent.OnRetry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getPlaces()
                .onSuccess { list ->
                    _state.update { it.copy(all = list, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message.orEmpty())
                    }
                }
            syncAll()
            getPlaces().onSuccess { list -> _state.update { it.copy(all = list) } }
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
}
