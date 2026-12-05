package ucb.edu.bo.mood.data.datasource

import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.mood.data.dao.MoodEntryDao
import ucb.edu.bo.mood.data.entity.MoodEntryEntity

class MoodLocalDataSource(
    private val dao: MoodEntryDao,
    private val userId: String,
) : LocalStore<MoodEntryEntity> {
    override suspend fun getAll(): List<MoodEntryEntity> = dao.getAll(userId)

    override suspend fun upsert(items: List<MoodEntryEntity>) = dao.upsertAll(items)
}
