package ucb.edu.bo.mood.data.datasource

import kotlinx.serialization.Serializable
import ucb.edu.bo.core.sync.FirestoreCollectionStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.mood.data.entity.MoodEntryEntity
import ucb.edu.bo.mood.data.mapper.toDocument
import ucb.edu.bo.mood.data.mapper.toEntity

@Serializable
data class MoodEntryDocument(
    val id: Int = 0,
    val userId: String = "",
    val mood: String = "",
    val timestamp: Long = 0,
    val updatedAt: Long = 0,
) {
    val isValid: Boolean
        get() = id != 0 && mood.isNotBlank()
}

class MoodFirestoreDataSource(private val userId: String) : RemoteStore<MoodEntryEntity> {
    private val store = FirestoreCollectionStore(
        name = "moods",
        serializer = MoodEntryDocument.serializer(),
        idOf = { it.id },
    )

    override suspend fun getAll(): List<MoodEntryEntity> =
        store.getAll().filter { it.isValid && it.userId == userId }.map { it.toEntity() }

    override suspend fun upsert(items: List<MoodEntryEntity>) = store.save(items.map { it.toDocument() })
}
