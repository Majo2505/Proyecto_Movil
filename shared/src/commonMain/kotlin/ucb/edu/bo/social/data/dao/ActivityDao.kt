package ucb.edu.bo.social.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import ucb.edu.bo.social.data.entity.ActivityEntity

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY id")
    suspend fun getAll(): List<ActivityEntity>

    @Upsert
    suspend fun upsertAll(items: List<ActivityEntity>)
}
