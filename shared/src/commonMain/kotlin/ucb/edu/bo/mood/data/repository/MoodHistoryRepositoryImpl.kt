package ucb.edu.bo.mood.data.repository

import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.core.sync.SyncEngine
import ucb.edu.bo.core.sync.currentTimeMillis
import ucb.edu.bo.mood.data.dao.MoodEntryDao
import ucb.edu.bo.mood.data.datasource.MoodLocalDataSource
import ucb.edu.bo.mood.data.entity.MoodEntryEntity
import ucb.edu.bo.mood.data.mapper.toEntity
import ucb.edu.bo.mood.data.mapper.toModel
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.model.MoodEntry
import ucb.edu.bo.mood.domain.repository.MoodHistoryRepository

class MoodHistoryRepositoryImpl(
    private val dao: MoodEntryDao,
    private val remote: (userId: String) -> RemoteStore<MoodEntryEntity>,
    private val now: () -> Long = ::currentTimeMillis,
    private val newId: () -> Int = { Random.nextInt(1, Int.MAX_VALUE) },
) : MoodHistoryRepository {

    override fun observe(userId: String): Flow<List<MoodEntry>> =
        dao.observe(userId).map { list -> list.mapNotNull { it.toModel() } }

    override suspend fun save(userId: String, mood: Mood): Result<MoodEntry> = safeCall {
        val entry = MoodEntry(id = newId(), mood = mood, timestamp = now())
        engine(userId).write(entry.toEntity(userId))
        entry
    }

    override suspend fun sync(userId: String): Result<Unit> = engine(userId).sync()

    private fun engine(userId: String) = SyncEngine(MoodLocalDataSource(dao, userId), remote(userId))
}
