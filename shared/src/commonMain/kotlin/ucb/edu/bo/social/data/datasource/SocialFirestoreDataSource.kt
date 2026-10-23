package ucb.edu.bo.social.data.datasource

import kotlinx.serialization.Serializable
import ucb.edu.bo.core.sync.FirestoreCollectionStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.social.data.entity.ActivityEntity
import ucb.edu.bo.social.data.mapper.toDocument
import ucb.edu.bo.social.data.mapper.toEntity

@Serializable
data class ActivityDocument(
    val id: Int,
    val title: String,
    val description: String,
    val place: String,
    val minutes: Int,
    val people: Int,
    val category: String,
    val updatedAt: Long,
)

class SocialFirestoreDataSource : RemoteStore<ActivityEntity> {
    private val store = FirestoreCollectionStore(
        name = "activities",
        serializer = ActivityDocument.serializer(),
        idOf = { it.id },
    )

    override suspend fun getAll(): List<ActivityEntity> = store.getAll().map { it.toEntity() }

    override suspend fun upsert(items: List<ActivityEntity>) = store.save(items.map { it.toDocument() })
}
