package ucb.edu.bo.suggestions.presentation

import ucb.edu.bo.suggestions.domain.model.Suggestion

data class TimerState(
    val suggestion: Suggestion? = null,
    val totalSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
) {
    val progress: Float
        get() = if (totalSeconds == 0) 0f else 1f - remainingSeconds.toFloat() / totalSeconds

    val remainingText: String
        get() {
            val minutes = (remainingSeconds / 60).toString().padStart(2, '0')
            val seconds = (remainingSeconds % 60).toString().padStart(2, '0')
            return "$minutes:$seconds"
        }
}

sealed interface TimerEvent {
    data class OnLoad(val suggestionId: Int) : TimerEvent

    data object OnPauseResumeClick : TimerEvent

    data object OnRestartClick : TimerEvent

    data object OnFinishClick : TimerEvent

    data object OnBackClick : TimerEvent
}

sealed interface TimerEffect {
    data object NavigateBack : TimerEffect
}
