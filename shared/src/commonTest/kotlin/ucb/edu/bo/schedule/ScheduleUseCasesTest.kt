package ucb.edu.bo.schedule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import ucb.edu.bo.core.time.LocalMoment
import ucb.edu.bo.core.time.LocalTimeProvider
import ucb.edu.bo.schedule.domain.model.ClassSession
import ucb.edu.bo.schedule.domain.model.SampleSchedule
import ucb.edu.bo.schedule.domain.model.ScheduleError
import ucb.edu.bo.schedule.domain.model.ScheduleException
import ucb.edu.bo.schedule.domain.model.ScheduleStatus
import ucb.edu.bo.schedule.domain.repository.ScheduleRepository
import ucb.edu.bo.schedule.domain.usecase.AddClassUseCase
import ucb.edu.bo.schedule.domain.usecase.GetScheduleStatusUseCase
import ucb.edu.bo.schedule.domain.usecase.LoadSampleScheduleUseCase
import ucb.edu.bo.schedule.domain.usecase.ObserveScheduleUseCase
import ucb.edu.bo.signin.data.repository.SessionRepositoryImpl
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.testing.FakeSessionStorage
import ucb.edu.bo.testing.runSuspending

private class MemoryScheduleRepository : ScheduleRepository {
    private var nextId = 1L
    val rows = MutableStateFlow<List<Pair<String, ClassSession>>>(emptyList())

    override fun observe(userId: String): Flow<List<ClassSession>> =
        rows.map { list -> list.filter { it.first == userId }.map { it.second } }

    override suspend fun getAll(userId: String): Result<List<ClassSession>> =
        Result.success(rows.value.filter { it.first == userId }.map { it.second })

    override suspend fun add(userId: String, sessions: List<ClassSession>): Result<Unit> {
        rows.value = rows.value + sessions.map { userId to it.copy(id = nextId++) }
        return Result.success(Unit)
    }

    override suspend fun delete(id: Long): Result<Unit> {
        rows.value = rows.value.filterNot { it.second.id == id }
        return Result.success(Unit)
    }
}

private class FixedTime(var moment: LocalMoment) : LocalTimeProvider {
    override fun now(): LocalMoment = moment
}

class ScheduleUseCasesTest {

    private val repository = MemoryScheduleRepository()
    private val session = SessionRepositoryImpl(FakeSessionStorage()).apply {
        save(UserModel(id = "ana@ucb.edu.bo", email = "ana@ucb.edu.bo", token = ""))
    }
    private val addClass = AddClassUseCase(repository, session)

    @Test
    fun agregaUnaClaseValidaParaElUsuarioActual() {
        val result = runSuspending { addClass("Cálculo", "A1-2", 1, "08:00", "09:30") }

        assertTrue(result.isSuccess)
        val saved = runSuspending { ObserveScheduleUseCase(repository, session)().first() }
        assertEquals(listOf("Cálculo"), saved.map { it.name })
        assertEquals(480, saved.first().startMinute)
    }

    @Test
    fun rechazaNombreVacioHorasInvalidasYCruces() {
        runSuspending { addClass("Cálculo", "", 1, "08:00", "09:30") }

        assertEquals(ScheduleError.EMPTY_NAME, runSuspending { addClass(" ", "", 1, "10:00", "11:00") }.scheduleError())
        assertEquals(ScheduleError.INVALID_START, runSuspending { addClass("Física", "", 1, "25:00", "11:00") }.scheduleError())
        assertEquals(ScheduleError.END_BEFORE_START, runSuspending { addClass("Física", "", 1, "11:00", "10:00") }.scheduleError())
        assertEquals(ScheduleError.OVERLAP, runSuspending { addClass("Física", "", 1, "09:00", "10:00") }.scheduleError())
        assertEquals(1, repository.rows.value.size)
    }

    private fun Result<*>.scheduleError() = (exceptionOrNull() as? ScheduleException)?.error

    @Test
    fun sinSesionNoGuardaNada() {
        val noSession = SessionRepositoryImpl(FakeSessionStorage())

        val result = runSuspending { AddClassUseCase(repository, noSession)("Cálculo", "", 1, "08:00", "09:00") }

        assertTrue(result.isFailure)
        assertTrue(repository.rows.value.isEmpty())
    }

    @Test
    fun elHorarioDeEjemploNoDuplicaClasesAlCargarseDosVeces() {
        val loadSample = LoadSampleScheduleUseCase(repository, session)

        runSuspending { loadSample() }
        runSuspending { loadSample() }

        assertEquals(SampleSchedule.items.size, repository.rows.value.size)
    }

    @Test
    fun elEstadoUsaLaHoraDelProveedor() {
        runSuspending { addClass("Cálculo", "", 3, "08:00", "09:00") }
        val classes = runSuspending { repository.getAll("ana@ucb.edu.bo") }.getOrThrow()
        val time = FixedTime(LocalMoment(3, 7 * 60 + 30))
        val getStatus = GetScheduleStatusUseCase(time)

        assertEquals(30, (getStatus(classes) as ScheduleStatus.Gap).freeMinutes)
        time.moment = LocalMoment(3, 8 * 60 + 15)
        assertTrue(getStatus(classes) is ScheduleStatus.InClass)
    }
}
