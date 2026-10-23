package ucb.edu.bo.suggestions.data.repository

import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.suggestions.data.datasource.SuggestionsDataSource
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.repository.SuggestionsRepository

class SuggestionsRepositoryImpl(private val dataSource: SuggestionsDataSource) : SuggestionsRepository {
    override suspend fun getSuggestions(): Result<List<Suggestion>> =
        safeCall { dataSource.getSuggestions() }
}