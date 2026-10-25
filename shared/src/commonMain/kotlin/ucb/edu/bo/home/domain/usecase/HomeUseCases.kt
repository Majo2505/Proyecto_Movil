package ucb.edu.bo.home.domain.usecase

import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.repository.SuggestionsRepository

class GetHomeSuggestionsUseCase(private val repository: SuggestionsRepository) {
    suspend operator fun invoke(maxMinutes: Int?): Result<List<Suggestion>> =
        repository.getSuggestions().map { list ->
            list.filter { maxMinutes == null || it.minutes <= maxMinutes }.take(MAX_SUGGESTIONS)
        }

    private companion object {
        const val MAX_SUGGESTIONS = 3
    }
}
