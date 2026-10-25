package ucb.edu.bo.suggestions.domain.repository

import ucb.edu.bo.suggestions.domain.model.Suggestion

interface SuggestionsRepository {
    suspend fun getSuggestions(): Result<List<Suggestion>>

    suspend fun getSuggestion(id: Int): Result<Suggestion>

    suspend fun sync(): Result<Unit>
}
