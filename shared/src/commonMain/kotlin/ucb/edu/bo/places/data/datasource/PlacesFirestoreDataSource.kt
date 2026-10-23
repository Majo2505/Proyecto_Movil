package ucb.edu.bo.places.data.datasource

import kotlinx.serialization.Serializable
import ucb.edu.bo.core.sync.FirestoreCollectionStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.places.data.entity.PlaceEntity
import ucb.edu.bo.places.data.mapper.toDocument
import ucb.edu.bo.places.data.mapper.toEntity

@Serializable
data class PlaceDocument(
    val id: Int = 0,
    val name: String = "",
    val place: String = "",
    val minutes: Int = 0,
    val category: String = "ESTUDIO",
    val updatedAt: Long = 0,
) {
    val isValid: Boolean
        get() = id != 0 && name.isNotBlank()
}

class PlacesFirestoreDataSource : RemoteStore<PlaceEntity> {
    private val store = FirestoreCollectionStore(
        name = "places",
        serializer = PlaceDocument.serializer(),
        idOf = { it.id },
    )

    override suspend fun getAll(): List<PlaceEntity> = store.getAll().filter { it.isValid }.map { it.toEntity() }

    override suspend fun upsert(items: List<PlaceEntity>) = store.save(items.map { it.toDocument() })
}
