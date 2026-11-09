package ucb.edu.bo.discover.data.datasource

import kotlinx.serialization.Serializable
import ucb.edu.bo.core.sync.FirestoreCollectionStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.discover.data.entity.EventEntity
import ucb.edu.bo.discover.data.mapper.toDocument
import ucb.edu.bo.discover.data.mapper.toEntity

@Serializable
data class EventDocument(
    val id: Int = 0,
    val title: String = "",
    val time: String = "",
    val place: String = "",
    val category: String = "ESTUDIO",
    val tab: String = "HOY",
    val updatedAt: Long = 0,
    val description: String = "",
    val imageUrl: String = "",
) {
    val isValid: Boolean
        get() = id != 0 && title.isNotBlank()
}

class DiscoverFirestoreDataSource : RemoteStore<EventEntity> {
    private val store = FirestoreCollectionStore(
        name = "events",
        serializer = EventDocument.serializer(),
        idOf = { it.id },
    )

    override suspend fun getAll(): List<EventEntity> = store.getAll().filter { it.isValid }.map { it.toEntity() }

    override suspend fun upsert(items: List<EventEntity>) = store.save(items.map { it.toDocument() })
}
