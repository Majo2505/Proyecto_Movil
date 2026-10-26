package ucb.edu.bo.schedule.data.mapper

import ucb.edu.bo.schedule.data.entity.ClassSessionEntity
import ucb.edu.bo.schedule.domain.model.ClassSession

fun ClassSessionEntity.toModel() = ClassSession(
    id = id,
    name = name,
    room = room,
    dayOfWeek = dayOfWeek,
    startMinute = startMinute,
    endMinute = endMinute,
)

fun ClassSession.toEntity(userId: String) = ClassSessionEntity(
    id = 0,
    userId = userId,
    name = name,
    room = room,
    dayOfWeek = dayOfWeek,
    startMinute = startMinute,
    endMinute = endMinute,
)
