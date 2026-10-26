package ucb.edu.bo.schedule.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import ucb.edu.bo.core.time.LocalTimeProvider
import ucb.edu.bo.schedule.domain.model.ClassSession
import ucb.edu.bo.schedule.domain.model.SampleSchedule
import ucb.edu.bo.schedule.domain.model.ScheduleStatus
import ucb.edu.bo.schedule.domain.model.computeStatus
import ucb.edu.bo.schedule.domain.model.overlaps
import ucb.edu.bo.schedule.domain.model.parseTime
import ucb.edu.bo.schedule.domain.repository.ScheduleRepository
import ucb.edu.bo.signin.domain.repository.SessionRepository

class ObserveScheduleUseCase(
    private val repository: ScheduleRepository,
    private val sessionRepository: SessionRepository,
) {
    operator fun invoke(): Flow<List<ClassSession>> {
        val userId = sessionRepository.currentUser.value?.id ?: return flowOf(emptyList())
        return repository.observe(userId)
    }
}

class GetScheduleStatusUseCase(private val timeProvider: LocalTimeProvider) {
    operator fun invoke(classes: List<ClassSession>): ScheduleStatus = computeStatus(classes, timeProvider.now())
}

class GetCurrentDayUseCase(private val timeProvider: LocalTimeProvider) {
    operator fun invoke(): Int = timeProvider.now().dayOfWeek
}

class AddClassUseCase(
    private val repository: ScheduleRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(
        name: String,
        room: String,
        dayOfWeek: Int,
        start: String,
        end: String,
    ): Result<Unit> {
        val userId = sessionRepository.currentUser.value?.id
            ?: return Result.failure(IllegalStateException("Inicia sesión para guardar tu horario"))
        if (name.isBlank()) return Result.failure(IllegalArgumentException("Escribe el nombre de la materia"))
        if (dayOfWeek !in 1..7) return Result.failure(IllegalArgumentException("Día inválido"))
        val startMinute = parseTime(start)
            ?: return Result.failure(IllegalArgumentException("Hora de inicio inválida (usa HH:MM)"))
        val endMinute = parseTime(end)
            ?: return Result.failure(IllegalArgumentException("Hora de fin inválida (usa HH:MM)"))
        if (endMinute <= startMinute) {
            return Result.failure(IllegalArgumentException("La hora de fin debe ser posterior a la de inicio"))
        }
        val candidate = ClassSession(
            id = 0,
            name = name.trim(),
            room = room.trim(),
            dayOfWeek = dayOfWeek,
            startMinute = startMinute,
            endMinute = endMinute,
        )
        val existing = repository.getAll(userId).getOrElse { return Result.failure(it) }
        if (overlaps(candidate, existing)) {
            return Result.failure(IllegalArgumentException("Se cruza con otra clase de ese día"))
        }
        return repository.add(userId, listOf(candidate))
    }
}

class DeleteClassUseCase(private val repository: ScheduleRepository) {
    suspend operator fun invoke(id: Long): Result<Unit> = repository.delete(id)
}

class LoadSampleScheduleUseCase(
    private val repository: ScheduleRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(): Result<Unit> {
        val userId = sessionRepository.currentUser.value?.id
            ?: return Result.failure(IllegalStateException("Inicia sesión para guardar tu horario"))
        val existing = repository.getAll(userId).getOrElse { return Result.failure(it) }
        val missing = SampleSchedule.items.filterNot { overlaps(it, existing) }
        return repository.add(userId, missing)
    }
}
