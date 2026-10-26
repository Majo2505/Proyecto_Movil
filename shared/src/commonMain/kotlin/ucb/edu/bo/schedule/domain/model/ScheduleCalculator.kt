package ucb.edu.bo.schedule.domain.model

import ucb.edu.bo.core.time.LocalMoment

const val MIN_GAP_MINUTES = 10

fun formatTime(minuteOfDay: Int): String {
    val hours = (minuteOfDay / 60).toString().padStart(2, '0')
    val minutes = (minuteOfDay % 60).toString().padStart(2, '0')
    return "$hours:$minutes"
}

fun parseTime(text: String): Int? {
    val parts = text.trim().split(":")
    if (parts.size != 2) return null
    val hours = parts[0].toIntOrNull() ?: return null
    val minutes = parts[1].toIntOrNull() ?: return null
    if (hours !in 0..23 || minutes !in 0..59) return null
    return hours * 60 + minutes
}

fun computeStatus(classes: List<ClassSession>, now: LocalMoment): ScheduleStatus {
    if (classes.isEmpty()) return ScheduleStatus.NoClasses
    val today = classes.filter { it.dayOfWeek == now.dayOfWeek }.sortedBy { it.startMinute }
    val minute = now.minuteOfDay

    val current = today.firstOrNull { minute >= it.startMinute && minute < it.endMinute }
    if (current != null) {
        return ScheduleStatus.InClass(
            className = current.name,
            room = current.room,
            endsAt = formatTime(current.endMinute),
            minutesLeft = current.endMinute - minute,
        )
    }

    val next = today.firstOrNull { it.startMinute > minute } ?: return ScheduleStatus.DayFinished
    val gapStart = today.filter { it.endMinute <= minute }.maxOfOrNull { it.endMinute }
    val progress = if (gapStart == null) {
        0f
    } else {
        ((minute - gapStart).toFloat() / (next.startMinute - gapStart)).coerceIn(0f, 1f)
    }
    return ScheduleStatus.Gap(
        freeMinutes = next.startMinute - minute,
        nextClass = next.name,
        nextClassTime = formatTime(next.startMinute),
        progress = progress,
    )
}

fun dayTimeline(classes: List<ClassSession>, dayOfWeek: Int): List<TimelineItem> {
    val day = classes.filter { it.dayOfWeek == dayOfWeek }.sortedBy { it.startMinute }
    val items = mutableListOf<TimelineItem>()
    day.forEachIndexed { index, session ->
        if (index > 0) {
            val previousEnd = day[index - 1].endMinute
            if (session.startMinute - previousEnd >= MIN_GAP_MINUTES) {
                items += TimelineItem.Free(previousEnd, session.startMinute)
            }
        }
        items += TimelineItem.Lesson(session)
    }
    return items
}

fun overlaps(candidate: ClassSession, existing: List<ClassSession>): Boolean =
    existing.any { other ->
        other.id != candidate.id &&
            other.dayOfWeek == candidate.dayOfWeek &&
            candidate.startMinute < other.endMinute &&
            other.startMinute < candidate.endMinute
    }
