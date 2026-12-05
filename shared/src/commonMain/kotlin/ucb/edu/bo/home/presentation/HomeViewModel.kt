package ucb.edu.bo.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.core.analytics.AnalyticsScreens
import ucb.edu.bo.core.analytics.AnalyticsTracker
import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.config.domain.usecase.GetAppConfigUseCase
import ucb.edu.bo.core.config.domain.usecase.ObserveAppConfigUseCase
import ucb.edu.bo.core.domain.ObserveConnectivityUseCase
import ucb.edu.bo.home.domain.usecase.GetHomeSuggestionsUseCase
import ucb.edu.bo.mood.domain.usecase.GetLastMoodUseCase
import ucb.edu.bo.schedule.domain.model.ClassSession
import ucb.edu.bo.schedule.domain.model.ScheduleStatus
import ucb.edu.bo.schedule.domain.usecase.GetScheduleStatusUseCase
import ucb.edu.bo.schedule.domain.usecase.ObserveScheduleUseCase
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.usecase.PrioritizeSuggestionsUseCase

class HomeViewModel(
    private val observeSchedule: ObserveScheduleUseCase,
    private val getScheduleStatus: GetScheduleStatusUseCase,
    private val getSuggestions: GetHomeSuggestionsUseCase,
    private val prioritizeSuggestions: PrioritizeSuggestionsUseCase,
    private val getLastMood: GetLastMoodUseCase,
    private val observeConnectivity: ObserveConnectivityUseCase,
    private val getAppConfig: GetAppConfigUseCase,
    private val observeAppConfig: ObserveAppConfigUseCase,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var classes: List<ClassSession> = emptyList()
    private var rawSuggestions: List<Suggestion> = emptyList()
    private var scheduleJob: Job? = null

    init {
        analytics.logScreen(AnalyticsScreens.HOME)
        observeClasses()
        observeLastMood()
        tickEveryMinute()
        observeNetwork()
        loadConfig()
    }

    fun emitEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.OnCategoryClick -> send(HomeEffect.NavigateToSuggestions(event.category))
            HomeEvent.OnMoodClick -> send(HomeEffect.NavigateToMood)
            HomeEvent.OnSeeAllClick -> send(HomeEffect.NavigateToSuggestions(null))
            HomeEvent.OnCalendarClick -> send(HomeEffect.NavigateToSchedule)
            HomeEvent.OnRetry -> observeClasses()
        }
    }

    private fun observeClasses() {
        scheduleJob?.cancel()
        scheduleJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            observeSchedule()
                .catch { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "No se pudo cargar tu horario") }
                }
                .collect { list ->
                    classes = list
                    refresh()
                }
        }
    }

    private fun observeLastMood() {
        viewModelScope.launch {
            getLastMood().collect { mood ->
                _state.update {
                    it.copy(
                        currentMood = mood,
                        suggestions = prioritizeSuggestions(rawSuggestions, mood),
                    )
                }
            }
        }
    }

    private fun tickEveryMinute() {
        viewModelScope.launch {
            while (true) {
                delay(TICK_MS)
                val current = _state.value
                if (!current.isLoading && current.error == null) refresh()
            }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            observeConnectivity().collect { online -> _state.update { it.copy(isOffline = !online) } }
        }
    }

    private fun loadConfig() {
        viewModelScope.launch {
            val config = getAppConfig().getOrDefault(AppConfig.DEFAULT)
            _state.update { it.copy(appConfig = config) }
            observeAppConfig().collect { newConfig -> _state.update { it.copy(appConfig = newConfig) } }
        }
    }

    private suspend fun refresh() {
        val status = getScheduleStatus(classes)
        val maxMinutes = (status as? ScheduleStatus.Gap)?.freeMinutes
        getSuggestions(maxMinutes)
            .onSuccess { list ->
                rawSuggestions = list
                val mood = _state.value.currentMood
                val prioritized = prioritizeSuggestions(list, mood)
                _state.update { it.copy(status = status, suggestions = prioritized, isLoading = false, error = null) }
            }
            .onFailure { e ->
                _state.update {
                    it.copy(status = status, isLoading = false, error = e.message ?: "No se pudo cargar la información")
                }
            }
    }

    private fun send(effect: HomeEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }

    private companion object {
        const val TICK_MS = 30_000L
    }
}
