package ucb.edu.bo.core.sync

import kotlin.time.Clock
import kotlinx.coroutines.withTimeoutOrNull
import ucb.edu.bo.core.domain.safeCall

const val SEED_UPDATED_AT = 1L

private const val WRITE_TIMEOUT_MS = 5_000L
private const val SYNC_TIMEOUT_MS = 15_000L

fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()

interface SyncEntity {
    val id: Int
    val updatedAt: Long
}

interface LocalStore<E : SyncEntity> {
    suspend fun getAll(): List<E>

    suspend fun upsert(items: List<E>)
}

interface RemoteStore<E : SyncEntity> {
    suspend fun getAll(): List<E>

    suspend fun upsert(items: List<E>)
}

class SyncEngine<E : SyncEntity>(
    private val local: LocalStore<E>,
    private val remote: RemoteStore<E>,
    private val seed: List<E> = emptyList(),
    private val mergeRemote: (local: E?, remote: E) -> E = { _, remoteItem -> remoteItem },
) {

    suspend fun readAll(): List<E> {
        val stored = local.getAll()
        if (stored.isNotEmpty() || seed.isEmpty()) return stored
        local.upsert(seed)
        return local.getAll()
    }

    suspend fun write(item: E) {
        local.upsert(listOf(item))
        safeCall { withTimeoutOrNull(WRITE_TIMEOUT_MS) { remote.upsert(listOf(item)) } }
    }

    suspend fun sync(): Result<Unit> = safeCall {
        val finished = withTimeoutOrNull(SYNC_TIMEOUT_MS) { reconcile() }
        if (finished == null) error("La sincronizacion excedio el tiempo limite")
    }

    private suspend fun reconcile() {
        val remoteItems = remote.getAll()
        val localItems = readAll()
        val localById = localItems.associateBy { it.id }
        val remoteById = remoteItems.associateBy { it.id }

        val toLocal = remoteItems
            .filter { item -> localById[item.id]?.let { it.updatedAt < item.updatedAt } ?: true }
            .map { item -> mergeRemote(localById[item.id], item) }
        val toRemote = localItems
            .filter { item -> remoteById[item.id]?.let { it.updatedAt < item.updatedAt } ?: true }

        if (toLocal.isNotEmpty()) local.upsert(toLocal)
        if (toRemote.isNotEmpty()) remote.upsert(toRemote)
    }
}
