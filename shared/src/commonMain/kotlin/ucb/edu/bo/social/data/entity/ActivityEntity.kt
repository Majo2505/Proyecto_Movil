package ucb.edu.bo.social.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import ucb.edu.bo.core.sync.SyncEntity

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey override val id: Int,
    val title: String,
    val description: String,
    val place: String,
    val minutes: Int,
    val people: Int,
    val category: String,
    val joined: Boolean,
    override val updatedAt: Long,
) : SyncEntity
