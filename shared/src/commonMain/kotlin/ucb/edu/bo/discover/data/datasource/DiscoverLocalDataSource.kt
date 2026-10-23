package ucb.edu.bo.discover.data.datasource

import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.discover.data.dao.EventDao
import ucb.edu.bo.discover.data.entity.EventEntity

class DiscoverLocalDataSource(private val dao: EventDao) : LocalStore<EventEntity> {
    override suspend fun getAll(): List<EventEntity> = dao.getAll()

    override suspend fun upsert(items: List<EventEntity>) = dao.upsertAll(items)
}
