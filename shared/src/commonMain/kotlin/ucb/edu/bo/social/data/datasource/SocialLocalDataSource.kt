package ucb.edu.bo.social.data.datasource

import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.social.data.dao.ActivityDao
import ucb.edu.bo.social.data.entity.ActivityEntity

class SocialLocalDataSource(private val dao: ActivityDao) : LocalStore<ActivityEntity> {
    override suspend fun getAll(): List<ActivityEntity> = dao.getAll()

    override suspend fun upsert(items: List<ActivityEntity>) = dao.upsertAll(items)
}
