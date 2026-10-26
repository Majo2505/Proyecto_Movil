package ucb.edu.bo.schedule.domain.model

data class ClassSession(
    val id: Long,
    val name: String,
    val room: String,
    val dayOfWeek: Int,
    val startMinute: Int,
    val endMinute: Int,
)
