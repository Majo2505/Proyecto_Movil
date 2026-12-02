package ucb.edu.bo.suggestions.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ucb.edu.bo.core.analytics.AnalyticsEvents
import ucb.edu.bo.core.analytics.AnalyticsParams
import ucb.edu.bo.core.analytics.AnalyticsScreens
import ucb.edu.bo.core.analytics.AnalyticsTracker
import ucb.edu.bo.core.sync.currentTimeMillis
import ucb.edu.bo.suggestions.domain.usecase.GetSuggestionUseCase

class TimerViewModel(
    private val getSuggestion: GetSuggestionUseCase,
    private val analytics: AnalyticsTracker,
) : ViewModel() {

    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private val _effect = Channel<TimerEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var tickJob: Job? = null

    init {
        analytics.logScreen(AnalyticsScreens.TIMER)
    }

    fun emitEvent(event: TimerEvent) {
        when (event) {
            is TimerEvent.OnLoad -> load(event.suggestionId)
            TimerEvent.OnPauseResumeClick -> if (_state.value.isRunning) pause() else start()
            TimerEvent.OnRestartClick -> restart()
            TimerEvent.OnFinishClick -> finish()
            TimerEvent.OnBackClick -> {
                pause()
                viewModelScope.launch { _effect.send(TimerEffect.NavigateBack) }
            }
        }
    }

    private fun load(suggestionId: Int) {
        if (_state.value.suggestion?.id == suggestionId) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            getSuggestion(suggestionId)
                .onSuccess { suggestion ->
                    val total = suggestion.minutes * SECONDS_PER_MINUTE
                    _state.update {
                        it.copy(
                            suggestion = suggestion,
                            totalSeconds = total,
                            remainingSeconds = total,
                            isFinished = false,
                            isLoading = false,
                        )
                    }
                    start()
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "No se pudo iniciar la actividad") }
                }
        }
    }

    private fun start() {
        val current = _state.value
        if (current.suggestion == null || current.isFinished || current.remainingSeconds == 0) return
        tickJob?.cancel()
        val endAt = currentTimeMillis() + current.remainingSeconds * MILLIS_PER_SECOND
        _state.update { it.copy(isRunning = true) }
        tickJob = viewModelScope.launch {
            while (true) {
                val remaining = ((endAt - currentTimeMillis() + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND)
                    .toInt()
                    .coerceAtLeast(0)
                _state.update { it.copy(remainingSeconds = remaining) }
                if (remaining == 0) {
                    _state.update { it.copy(isRunning = false, isFinished = true) }
                    logTimerCompleted()
                    break
                }
                delay(TICK_MS)
            }
        }
    }

    private fun pause() {
        tickJob?.cancel()
        tickJob = null
        _state.update { it.copy(isRunning = false) }
    }

    private fun restart() {
        pause()
        _state.update { it.copy(remainingSeconds = it.totalSeconds, isFinished = false) }
        start()
    }

    private fun finish() {
        val alreadyFinished = _state.value.isFinished
        pause()
        _state.update { it.copy(remainingSeconds = 0, isFinished = true) }
        if (!alreadyFinished) logTimerCompleted()
    }

    private fun logTimerCompleted() {
        val category = _state.value.suggestion?.category ?: return
        analytics.logEvent(AnalyticsEvents.TIMER_COMPLETED, mapOf(AnalyticsParams.CATEGORY to category.name))
    }

    private companion object {
        const val SECONDS_PER_MINUTE = 60
        const val MILLIS_PER_SECOND = 1_000L
        const val TICK_MS = 250L
    }
}
