package ucb.edu.bo.mood.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.mood.domain.usecase.GetMoodsUseCase

class MoodViewModel(private val getMoods: GetMoodsUseCase) : ViewModel() {

    private val _state = MutableStateFlow(MoodState())
    val state: StateFlow<MoodState> = _state.asStateFlow()

    private val _effect = Channel<MoodEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        load()
    }

    fun emitEvent(event: MoodEvent) {
        when (event) {
            is MoodEvent.OnMoodSelected -> _state.update { it.copy(selected = event.mood) }
            MoodEvent.OnSeeSuggestionsClick -> _state.value.selected?.let { mood ->
                send(MoodEffect.NavigateToSuggestions(mood.category))
            }
            MoodEvent.OnBackClick -> send(MoodEffect.NavigateBack)
            MoodEvent.OnRetry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getMoods()
                .onSuccess { moods ->
                    _state.update { it.copy(moods = moods, isLoading = false) }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, error = e.message ?: "No se pudieron cargar los estados de ánimo")
                    }
                }
        }
    }

    private fun send(effect: MoodEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}