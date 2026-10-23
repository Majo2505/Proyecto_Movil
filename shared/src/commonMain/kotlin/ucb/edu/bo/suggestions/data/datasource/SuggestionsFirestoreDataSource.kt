package ucb.edu.bo.suggestions.data.datasource

import kotlinx.serialization.Serializable
import ucb.edu.bo.core.sync.FirestoreCollectionStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.suggestions.data.entity.SuggestionEntity
import ucb.edu.bo.suggestions.data.mapper.toDocument
import ucb.edu.bo.suggestions.data.mapper.toEntity

@Serializable
data class SuggestionDocument(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val place: String = "",
    val minutes: Int = 0,
    val category: String = "ESTUDIO",
    val updatedAt: Long = 0,
) {
    val isValid: Boolean
        get() = id != 0 && title.isNotBlank()
}

class SuggestionsFirestoreDataSource : RemoteStore<SuggestionEntity> {
    private val store = FirestoreCollectionStore(
        name = "suggestions",
        serializer = SuggestionDocument.serializer(),
        idOf = { it.id },
    )

    override suspend fun getAll(): List<SuggestionEntity> = store.getAll().filter { it.isValid }.map { it.toEntity() }

    override suspend fun upsert(items: List<SuggestionEntity>) = store.save(items.map { it.toDocument() })
}
