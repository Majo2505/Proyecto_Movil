package ucb.edu.bo.mood.domain.repository

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.model.MoodEntry

interface MoodHistoryRepository {
    fun observe(userId: String): Flow<List<MoodEntry>>

    suspend fun save(userId: String, mood: Mood): Result<MoodEntry>

    suspend fun sync(userId: String): Result<Unit>
}
