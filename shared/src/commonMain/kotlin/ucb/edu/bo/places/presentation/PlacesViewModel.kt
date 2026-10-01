package ucb.edu.bo.places.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.places.domain.usecase.GetPlacesUseCase

class PlacesViewModel(private val getPlaces: GetPlacesUseCase) : ViewModel() {

    private val _state = MutableStateFlow(PlacesState())
    val state: StateFlow<PlacesState> = _state.asStateFlow()

    init {
        viewModelScope.launch { _state.update { it.copy(all = getPlaces()) } }
    }

    fun emitEvent(event: PlacesEvent) {
        when (event) {
            is PlacesEvent.OnQueryChange -> _state.update { it.copy(query = event.query) }
            // Tocar el filtro activo lo desactiva
            is PlacesEvent.OnCategoryClick -> _state.update {
                it.copy(category = if (it.category == event.category) null else event.category)
            }
        }
    }
}
