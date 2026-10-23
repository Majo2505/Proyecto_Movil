package ucb.edu.bo.suggestions.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import ucb.edu.bo.core.sync.SyncEntity

@Entity(tableName = "suggestions")
data class SuggestionEntity(
    @PrimaryKey override val id: Int,
    val title: String,
    val description: String,
    val place: String,
    val minutes: Int,
    val category: String,
    override val updatedAt: Long,
) : SyncEntity
