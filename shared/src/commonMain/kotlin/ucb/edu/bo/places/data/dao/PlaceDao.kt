package ucb.edu.bo.places.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import ucb.edu.bo.places.data.entity.PlaceEntity

@Dao
interface PlaceDao {
    @Query("SELECT * FROM places ORDER BY id")
    suspend fun getAll(): List<PlaceEntity>

    @Upsert
    suspend fun upsertAll(items: List<PlaceEntity>)
}
