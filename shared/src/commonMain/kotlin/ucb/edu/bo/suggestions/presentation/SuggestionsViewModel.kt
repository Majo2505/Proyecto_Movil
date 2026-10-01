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
import ucb.edu.bo.suggestions.domain.usecase.GetSuggestionsUseCase

class SuggestionsViewModel(private val getSuggestions: GetSuggestionsUseCase) : ViewModel() {

    private val _state = MutableStateFlow(SuggestionsState())
    val state: StateFlow<SuggestionsState> = _state.asStateFlow()

    private val _effect = Channel<SuggestionsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch { _state.update { it.copy(all = getSuggestions()) } }
    }

    fun emitEvent(event: SuggestionsEvent) {
        when (event) {
            is SuggestionsEvent.OnInitialCategory -> _state.update { it.copy(category = event.category) }
            // Tocar el filtro activo lo desactiva
            is SuggestionsEvent.OnCategoryClick -> _state.update {
                it.copy(category = if (it.category == event.category) null else event.category)
            }
            is SuggestionsEvent.OnDurationClick -> _state.update {
                it.copy(maxMinutes = if (it.maxMinutes == event.minutes) null else event.minutes)
            }
            is SuggestionsEvent.OnStartClick -> Unit // Placeholder: aún no hay temporizador
            SuggestionsEvent.OnSearchClick -> viewModelScope.launch { _effect.send(SuggestionsEffect.NavigateToPlaces) }
        }
    }
}
