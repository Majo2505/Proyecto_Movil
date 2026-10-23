package ucb.edu.bo.places.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import ucb.edu.bo.core.sync.SyncEntity

@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey override val id: Int,
    val name: String,
    val place: String,
    val minutes: Int,
    val category: String,
    override val updatedAt: Long,
) : SyncEntity
