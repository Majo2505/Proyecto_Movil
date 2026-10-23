package ucb.edu.bo.discover.data.repository

import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.core.sync.SyncEngine
import ucb.edu.bo.discover.data.entity.EventEntity
import ucb.edu.bo.discover.data.mapper.toModel
import ucb.edu.bo.discover.data.seed.EventsSeed
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent
import ucb.edu.bo.discover.domain.repository.DiscoverRepository

class DiscoverRepositoryImpl(
    local: LocalStore<EventEntity>,
    remote: RemoteStore<EventEntity>,
) : DiscoverRepository {

    private val engine = SyncEngine(local, remote, EventsSeed.entities)

    override suspend fun getEvents(tab: EventTab): Result<List<UniversityEvent>> =
        safeCall { engine.readAll().map { it.toModel() }.filter { it.tab == tab } }

    override suspend fun sync(): Result<Unit> = engine.sync()
}
