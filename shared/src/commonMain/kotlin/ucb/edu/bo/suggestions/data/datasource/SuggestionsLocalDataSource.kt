package ucb.edu.bo.suggestions.data.datasource

import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.suggestions.data.dao.SuggestionDao
import ucb.edu.bo.suggestions.data.entity.SuggestionEntity

class SuggestionsLocalDataSource(private val dao: SuggestionDao) : LocalStore<SuggestionEntity> {
    override suspend fun getAll(): List<SuggestionEntity> = dao.getAll()

    override suspend fun upsert(items: List<SuggestionEntity>) = dao.upsertAll(items)
}
