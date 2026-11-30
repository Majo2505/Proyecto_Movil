package ucb.edu.bo.social

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.social.data.entity.ActivityEntity
import ucb.edu.bo.social.data.repository.SocialRepositoryImpl
import ucb.edu.bo.social.domain.model.LiveParticipants
import ucb.edu.bo.social.domain.model.SocialError
import ucb.edu.bo.social.domain.model.SocialException
import ucb.edu.bo.social.domain.repository.ParticipationRepository
import ucb.edu.bo.social.domain.usecase.CreateActivityUseCase
import ucb.edu.bo.testing.runSuspending

private class ActivityMemoryStore(var failing: Boolean = false) : LocalStore<ActivityEntity>, RemoteStore<ActivityEntity> {
    val items = mutableMapOf<Int, ActivityEntity>()

    override suspend fun getAll(): List<ActivityEntity> {
        if (failing) error("sin red")
        return items.values.sortedBy { it.id }
    }

    override suspend fun upsert(items: List<ActivityEntity>) {
        if (failing) error("sin red")
        items.forEach { this.items[it.id] = it }
    }
}

private class RecordingParticipation : ParticipationRepository {
    val joined = mutableListOf<Pair<Int, String>>()

    override fun observe(): Flow<LiveParticipants> = MutableStateFlow(emptyMap())

    override suspend fun join(activityId: Int, userId: String): Result<Unit> {
        joined += activityId to userId
        return Result.success(Unit)
    }

    override suspend fun leave(activityId: Int, userId: String): Result<Unit> = Result.success(Unit)
}

class CreateActivityTest {

    private val local = ActivityMemoryStore()
    private val remote = ActivityMemoryStore()
    private val participation = RecordingParticipation()
    private val repository = SocialRepositoryImpl(local, remote, newId = { 4242 })
    private val create = CreateActivityUseCase(repository, participation)

    @Test
    fun creaLaActividadEnLocalYEnLaNubeYUneAlCreador() {
        val result = runSuspending { create("Estudio de cálculo", "", "Biblioteca", "45", Category.ESTUDIO, "ana") }

        assertEquals(4242, result.getOrThrow().id)
        assertEquals("Estudio de cálculo", local.items[4242]?.title)
        assertEquals(45, remote.items[4242]?.minutes)
        assertEquals(listOf(4242 to "ana"), participation.joined)
    }

    @Test
    fun sinInternetLaActividadQuedaGuardadaEnLocal() {
        remote.failing = true

        val result = runSuspending { create("Café", "", "Cafetería", "15", Category.SOCIAL, "ana") }

        assertTrue(result.isSuccess)
        assertTrue(local.items.containsKey(4242))
    }

    @Test
    fun validaTituloLugarYDuracion() {
        assertEquals(SocialError.EMPTY_TITLE, runSuspending { create(" ", "", "Cancha", "30", Category.SOCIAL, "ana") }.socialError())
        assertEquals(SocialError.EMPTY_PLACE, runSuspending { create("Partido", "", "", "30", Category.SOCIAL, "ana") }.socialError())
        assertTrue(runSuspending { create("Partido", "", "Cancha", "abc", Category.SOCIAL, "ana") }.isFailure)
        assertTrue(runSuspending { create("Partido", "", "Cancha", "500", Category.SOCIAL, "ana") }.isFailure)
        assertTrue(local.items.isEmpty())
        assertTrue(participation.joined.isEmpty())
    }

    private fun Result<*>.socialError() = (exceptionOrNull() as? SocialException)?.error
}
