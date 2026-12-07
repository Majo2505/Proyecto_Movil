package ucb.edu.bo.core.sync

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore
import kotlinx.serialization.KSerializer
import ucb.edu.bo.core.domain.safeCall

class FirestoreCollectionStore<D : Any>(
    private val name: String,
    private val serializer: KSerializer<D>,
    private val idOf: (D) -> Int,
) {
    private val firestore by lazy { Firebase.firestore }

    suspend fun getAll(): List<D> =
        firestore.collection(name).get().documents.mapNotNull { snapshot ->
            runCatching { snapshot.data(serializer) }.getOrNull()
        }

    suspend fun save(items: List<D>) {
        val collection = firestore.collection(name)
        val failures = items.mapNotNull { item ->
            safeCall { collection.document(idOf(item).toString()).set(serializer, item) }.exceptionOrNull()
        }
        failures.firstOrNull()?.let { throw it }
    }
}
