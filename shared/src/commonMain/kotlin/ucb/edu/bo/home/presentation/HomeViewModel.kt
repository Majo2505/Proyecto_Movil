package ucb.edu.bo.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.config.domain.usecase.GetAppConfigUseCase
import ucb.edu.bo.core.config.domain.usecase.ObserveAppConfigUseCase
import ucb.edu.bo.home.domain.usecase.GetCurrentGapUseCase
import ucb.edu.bo.home.domain.usecase.GetHomeSuggestionsUseCase

class HomeViewModel(
    private val getCurrentGap: GetCurrentGapUseCase,
    private val getSuggestions: GetHomeSuggestionsUseCase,
    private val getAppConfig: GetAppConfigUseCase,
    private val observeAppConfig: ObserveAppConfigUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        load()
        observeConfigUpdates()
    }

    private fun observeConfigUpdates() {
        viewModelScope.launch {
            observeAppConfig().collect { newConfig ->
                println("HomeViewModel: [Dev Log] Estado actualizado con nueva configuracion -> $newConfig (enum: ${newConfig.categoryDestacadaEnum})")
                _state.update { it.copy(appConfig = newConfig) }
            }
        }
    }

    fun emitEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.OnCategoryClick -> send(HomeEffect.NavigateToSuggestions(event.category))
            HomeEvent.OnMoodClick -> send(HomeEffect.NavigateToMood)
            HomeEvent.OnSeeAllClick -> send(HomeEffect.NavigateToSuggestions(null))
            HomeEvent.OnCalendarClick -> Unit // Placeholder: aun no hay calendario
            HomeEvent.OnRetry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val gapResult = getCurrentGap()
            val suggestionsResult = getSuggestions()
            val configResult = getAppConfig()
            val config = configResult.getOrDefault(AppConfig.DEFAULT)
            val failure = gapResult.exceptionOrNull() ?: suggestionsResult.exceptionOrNull()
            _state.update {
                it.copy(
                    gap = gapResult.getOrNull(),
                    suggestions = suggestionsResult.getOrDefault(emptyList()),
                    appConfig = config,
                    isLoading = false,
                    error = failure?.let { e -> e.message ?: "No se pudo cargar la información" },
                )
            }
        }
    }

    private fun send(effect: HomeEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}