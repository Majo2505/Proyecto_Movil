package ucb.edu.bo.suggestions.domain.usecase

import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.repository.SuggestionsRepository

class GetSuggestionsUseCase(private val repository: SuggestionsRepository) {
    suspend operator fun invoke(): Result<List<Suggestion>> = repository.getSuggestions()
}

class GetSuggestionUseCase(private val repository: SuggestionsRepository) {
    suspend operator fun invoke(id: Int): Result<Suggestion> = repository.getSuggestion(id)
}
