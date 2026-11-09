package ucb.edu.bo.discover.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import ucb.edu.bo.core.sync.SyncEntity

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey override val id: Int,
    val title: String,
    val time: String,
    val place: String,
    val category: String,
    val tab: String,
    override val updatedAt: Long,
    @ColumnInfo(defaultValue = "") val description: String = "",
    @ColumnInfo(defaultValue = "") val imageUrl: String = "",
) : SyncEntity
