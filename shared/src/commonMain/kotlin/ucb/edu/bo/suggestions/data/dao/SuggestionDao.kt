package ucb.edu.bo.suggestions.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import ucb.edu.bo.suggestions.data.entity.SuggestionEntity

@Dao
interface SuggestionDao {
    @Query("SELECT * FROM suggestions ORDER BY id")
    suspend fun getAll(): List<SuggestionEntity>

    @Upsert
    suspend fun upsertAll(items: List<SuggestionEntity>)
}
