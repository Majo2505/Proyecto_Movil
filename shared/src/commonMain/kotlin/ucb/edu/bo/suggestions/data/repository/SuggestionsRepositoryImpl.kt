package ucb.edu.bo.suggestions.data.repository

import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.core.sync.SyncEngine
import ucb.edu.bo.suggestions.data.entity.SuggestionEntity
import ucb.edu.bo.suggestions.data.mapper.toModel
import ucb.edu.bo.suggestions.data.seed.SuggestionsSeed
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.repository.SuggestionsRepository

class SuggestionsRepositoryImpl(
    local: LocalStore<SuggestionEntity>,
    remote: RemoteStore<SuggestionEntity>,
) : SuggestionsRepository {

    private val engine = SyncEngine(local, remote, SuggestionsSeed.entities)

    override suspend fun getSuggestions(): Result<List<Suggestion>> =
        safeCall { engine.readAll().map { it.toModel() } }

    override suspend fun getSuggestion(id: Int): Result<Suggestion> = safeCall {
        engine.readAll().firstOrNull { it.id == id }?.toModel() ?: error("No se encontró la sugerencia")
    }

    override suspend fun sync(): Result<Unit> = engine.sync()
}
