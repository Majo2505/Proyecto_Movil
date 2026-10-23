package ucb.edu.bo.discover.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import ucb.edu.bo.discover.data.entity.EventEntity

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY id")
    suspend fun getAll(): List<EventEntity>

    @Upsert
    suspend fun upsertAll(items: List<EventEntity>)
}
