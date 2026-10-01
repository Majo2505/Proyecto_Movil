package ucb.edu.bo.mood.presentation

import ucb.edu.bo.core.designsystem.Category
import ucb.edu.bo.mood.domain.model.Mood

data class MoodState(
    val moods: List<Mood> = emptyList(),
    val selected: Mood? = null,
)

sealed interface MoodEvent {
    data class OnMoodSelected(val mood: Mood) : MoodEvent

    data object OnSeeSuggestionsClick : MoodEvent

    data object OnBackClick : MoodEvent
}

sealed interface MoodEffect {
    data object NavigateBack : MoodEffect

    data class NavigateToSuggestions(val category: Category) : MoodEffect
}
