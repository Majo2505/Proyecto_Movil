package ucb.edu.bo.schedule.domain.model

sealed interface ScheduleStatus {
    data object NoClasses : ScheduleStatus

    data object DayFinished : ScheduleStatus

    data class InClass(
        val className: String,
        val room: String,
        val endsAt: String,
        val minutesLeft: Int,
    ) : ScheduleStatus

    data class Gap(
        val freeMinutes: Int,
        val nextClass: String,
        val nextClassTime: String,
        val progress: Float,
    ) : ScheduleStatus
}
