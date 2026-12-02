package ucb.edu.bo.suggestions.domain.usecase

import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.suggestions.domain.model.Suggestion

class PrioritizeSuggestionsUseCase {
    operator fun invoke(suggestions: List<Suggestion>, mood: Mood?): List<Suggestion> {
        if (mood == null || suggestions.isEmpty()) {
            return suggestions
        }
        val targetCategory = mood.category
        val (matching, nonMatching) = suggestions.partition { it.category == targetCategory }
        val sortedMatching = matching.sortedBy { it.minutes }
        val sortedNonMatching = nonMatching.sortedBy { it.minutes }
        return sortedMatching + sortedNonMatching
    }
}
