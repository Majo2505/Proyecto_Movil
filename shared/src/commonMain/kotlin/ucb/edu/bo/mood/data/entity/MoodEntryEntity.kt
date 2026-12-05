package ucb.edu.bo.mood.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import ucb.edu.bo.core.sync.SyncEntity

@Entity(tableName = "mood_entries")
data class MoodEntryEntity(
    @PrimaryKey override val id: Int,
    val userId: String,
    val mood: String,
    val timestamp: Long,
    override val updatedAt: Long,
) : SyncEntity
