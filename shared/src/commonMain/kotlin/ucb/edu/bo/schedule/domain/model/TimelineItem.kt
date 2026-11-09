package ucb.edu.bo.schedule.domain.model

sealed interface TimelineItem {
    data class Lesson(val session: ClassSession) : TimelineItem

    data class Free(val startMinute: Int, val endMinute: Int) : TimelineItem {
        val minutes: Int
            get() = endMinute - startMinute
    }
}
