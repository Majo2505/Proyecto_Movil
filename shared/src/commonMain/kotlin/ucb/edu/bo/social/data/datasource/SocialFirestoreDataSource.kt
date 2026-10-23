package ucb.edu.bo.social.data.datasource

import kotlinx.serialization.Serializable
import ucb.edu.bo.core.sync.FirestoreCollectionStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.social.data.entity.ActivityEntity
import ucb.edu.bo.social.data.mapper.toDocument
import ucb.edu.bo.social.data.mapper.toEntity

@Serializable
data class ActivityDocument(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val place: String = "",
    val minutes: Int = 0,
    val people: Int = 0,
    val category: String = "ESTUDIO",
    val updatedAt: Long = 0,
) {
    val isValid: Boolean
        get() = id != 0 && title.isNotBlank()
}

class SocialFirestoreDataSource : RemoteStore<ActivityEntity> {
    private val store = FirestoreCollectionStore(
        name = "activities",
        serializer = ActivityDocument.serializer(),
        idOf = { it.id },
    )

    override suspend fun getAll(): List<ActivityEntity> = store.getAll().filter { it.isValid }.map { it.toEntity() }

    override suspend fun upsert(items: List<ActivityEntity>) = store.save(items.map { it.toDocument() })
}
