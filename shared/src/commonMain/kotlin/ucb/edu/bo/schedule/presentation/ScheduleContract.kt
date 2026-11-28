package ucb.edu.bo.schedule.presentation

import ucb.edu.bo.schedule.domain.model.ClassSession
import ucb.edu.bo.schedule.domain.model.TimelineItem
import ucb.edu.bo.schedule.domain.model.dayTimeline
import ucb.edu.bo.schedule.domain.model.parseTime

val WeekDays = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")

val WeekDayNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

data class ScheduleState(
    val classes: List<ClassSession> = emptyList(),
    val selectedDay: Int = 1,
    val isLoading: Boolean = true,
    val error: String? = null,
    val form: ClassForm? = null,
) {
    val timeline: List<TimelineItem>
        get() = dayTimeline(classes, selectedDay)

    val selectedDayName: String
        get() = WeekDayNames[selectedDay - 1]
}

data class ClassForm(
    val name: String = "",
    val room: String = "",
    val start: String = "",
    val end: String = "",
    val error: String? = null,
    val isSaving: Boolean = false,
) {
    val errorField: ClassField?
        get() {
            if (error == null) return null
            val startMinute = parseTime(start)
            val endMinute = parseTime(end)
            return when {
                name.isBlank() -> ClassField.NAME
                startMinute == null -> ClassField.START
                endMinute == null || endMinute <= startMinute -> ClassField.END
                else -> null
            }
        }
}

enum class ClassField { NAME, START, END }

sealed interface ScheduleEvent {
    data class OnDaySelected(val day: Int) : ScheduleEvent

    data object OnAddClick : ScheduleEvent

    data class OnFormChange(val form: ClassForm) : ScheduleEvent

    data object OnFormDismiss : ScheduleEvent

    data object OnFormSave : ScheduleEvent

    data class OnDeleteClick(val id: Long) : ScheduleEvent

    data object OnLoadSampleClick : ScheduleEvent

    data object OnBackClick : ScheduleEvent

    data object OnRetry : ScheduleEvent
}

sealed interface ScheduleEffect {
    data object NavigateBack : ScheduleEffect
}
