package ucb.edu.bo.mood.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.mood.data.entity.MoodEntryEntity

@Dao
interface MoodEntryDao {
    @Query("SELECT * FROM mood_entries WHERE userId = :userId ORDER BY timestamp DESC")
    fun observe(userId: String): Flow<List<MoodEntryEntity>>

    @Query("SELECT * FROM mood_entries WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getAll(userId: String): List<MoodEntryEntity>

    @Upsert
    suspend fun upsertAll(items: List<MoodEntryEntity>)
}
