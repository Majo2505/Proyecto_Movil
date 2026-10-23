package ucb.edu.bo.suggestions.data.datasource

import kotlinx.serialization.Serializable
import ucb.edu.bo.core.sync.FirestoreCollectionStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.suggestions.data.entity.SuggestionEntity
import ucb.edu.bo.suggestions.data.mapper.toDocument
import ucb.edu.bo.suggestions.data.mapper.toEntity

@Serializable
data class SuggestionDocument(
    val id: Int,
    val title: String,
    val description: String,
    val place: String,
    val minutes: Int,
    val category: String,
    val updatedAt: Long,
)

class SuggestionsFirestoreDataSource : RemoteStore<SuggestionEntity> {
    private val store = FirestoreCollectionStore(
        name = "suggestions",
        serializer = SuggestionDocument.serializer(),
        idOf = { it.id },
    )

    override suspend fun getAll(): List<SuggestionEntity> = store.getAll().map { it.toEntity() }

    override suspend fun upsert(items: List<SuggestionEntity>) = store.save(items.map { it.toDocument() })
}
