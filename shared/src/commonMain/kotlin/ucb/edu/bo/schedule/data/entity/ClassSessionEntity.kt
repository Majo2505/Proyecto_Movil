package ucb.edu.bo.schedule.data.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "class_sessions")
data class ClassSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val name: String,
    val room: String,
    val dayOfWeek: Int,
    val startMinute: Int,
    val endMinute: Int,
)
