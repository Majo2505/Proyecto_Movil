package ucb.edu.bo.schedule.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.schedule.data.entity.ClassSessionEntity

@Dao
interface ClassSessionDao {
    @Query("SELECT * FROM class_sessions WHERE userId = :userId ORDER BY dayOfWeek, startMinute")
    fun observe(userId: String): Flow<List<ClassSessionEntity>>

    @Query("SELECT * FROM class_sessions WHERE userId = :userId ORDER BY dayOfWeek, startMinute")
    suspend fun getAll(userId: String): List<ClassSessionEntity>

    @Insert
    suspend fun insertAll(items: List<ClassSessionEntity>)

    @Query("DELETE FROM class_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
