package ucb.edu.bo.social

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.social.data.datasource.ActivityLiveDataSource
import ucb.edu.bo.social.data.repository.ParticipationRepositoryImpl
import ucb.edu.bo.social.domain.model.LiveParticipants
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.model.applyParticipants
import ucb.edu.bo.social.domain.model.participantKey
import ucb.edu.bo.social.domain.usecase.JoinActivityUseCase
import ucb.edu.bo.social.domain.usecase.LeaveActivityUseCase
import ucb.edu.bo.social.domain.usecase.ObserveActivityParticipantsUseCase
import ucb.edu.bo.testing.runSuspending

private class FakeLiveDataSource : ActivityLiveDataSource {
    val state = MutableStateFlow<LiveParticipants>(emptyMap())

    override fun observe(): Flow<LiveParticipants> = state

    override suspend fun join(activityId: Int, participantKey: String) {
        val current = state.value[activityId].orEmpty()
        state.value = state.value + (activityId to (current + participantKey))
    }

    override suspend fun leave(activityId: Int, participantKey: String) {
        val current = state.value[activityId].orEmpty()
        state.value = state.value + (activityId to (current - participantKey))
    }
}

private class FailingLiveDataSource : ActivityLiveDataSource {
    override fun observe(): Flow<LiveParticipants> = flow { error("sin permisos") }

    override suspend fun join(activityId: Int, participantKey: String) = error("sin red")

    override suspend fun leave(activityId: Int, participantKey: String) = error("sin red")
}

private fun activity(id: Int, people: Int) = SocialActivity(
    id = id,
    title = "Actividad $id",
    description = "Descripcion",
    place = "Cancha",
    minutes = 30,
    people = people,
    category = Category.SOCIAL,
)

class ParticipationTest {

    private val dataSource = FakeLiveDataSource()
    private val repository = ParticipationRepositoryImpl(dataSource)
    private val observe = ObserveActivityParticipantsUseCase(repository)
    private val join = JoinActivityUseCase(repository)
    private val leave = LeaveActivityUseCase(repository)

    @Test
    fun observeEmiteLosCambiosDeParticipantes() {
        assertTrue(runSuspending { observe().first() }.isEmpty())

        runSuspending { join(1, "ana@ucb.edu.bo") }
        val afterJoin = runSuspending { observe().first() }
        assertEquals(setOf(participantKey("ana@ucb.edu.bo")), afterJoin[1])

        runSuspending { join(1, "luis@ucb.edu.bo") }
        val afterSecond = runSuspending { observe().first() }
        assertEquals(2, afterSecond[1]?.size)
    }

    @Test
    fun joinAgregaAlUsuarioYSubeElContador() {
        runSuspending { join(1, "ana@ucb.edu.bo") }
        val live = runSuspending { observe().first() }

        val result = applyParticipants(listOf(activity(1, people = 5)), live, "ana@ucb.edu.bo").single()

        assertEquals(6, result.people)
        assertTrue(result.joined)
    }

    @Test
    fun joinRepetidoNoDuplicaAlUsuario() {
        runSuspending { join(1, "ana@ucb.edu.bo") }
        runSuspending { join(1, "ana@ucb.edu.bo") }
        val live = runSuspending { observe().first() }

        val result = applyParticipants(listOf(activity(1, people = 5)), live, "ana@ucb.edu.bo").single()

        assertEquals(1, live[1]?.size)
        assertEquals(6, result.people)
    }

    @Test
    fun leaveQuitaAlUsuarioYBajaElContador() {
        runSuspending { join(1, "ana@ucb.edu.bo") }
        runSuspending { join(1, "luis@ucb.edu.bo") }
        runSuspending { leave(1, "ana@ucb.edu.bo") }
        val live = runSuspending { observe().first() }

        val result = applyParticipants(listOf(activity(1, people = 5)), live, "ana@ucb.edu.bo").single()

        assertEquals(6, result.people)
        assertFalse(result.joined)
    }

    @Test
    fun dosUsuariosDistintosSeVenUnidosCadaUnoPorSeparado() {
        runSuspending { join(1, "ana@ucb.edu.bo") }
        val live = runSuspending { observe().first() }
        val activities = listOf(activity(1, people = 5))

        assertTrue(applyParticipants(activities, live, "ana@ucb.edu.bo").single().joined)
        assertFalse(applyParticipants(activities, live, "luis@ucb.edu.bo").single().joined)
        assertFalse(applyParticipants(activities, live, null).single().joined)
    }

    @Test
    fun laLlaveDelParticipanteNoTieneCaracteresInvalidosParaRealtimeDatabase() {
        val key = participantKey("ana.perez@ucb.edu.bo")

        assertTrue(key.none { it in listOf('.', '#', '$', '[', ']', '/') })
        assertFalse(participantKey("a.b@x") == participantKey("a_b@x"))
    }

    @Test
    fun unaActividadSinParticipantesConservaSuContadorBase() {
        val result = applyParticipants(listOf(activity(2, people = 3)), emptyMap(), "ana@ucb.edu.bo").single()

        assertEquals(3, result.people)
        assertFalse(result.joined)
    }

    @Test
    fun siElDatasourceFallaObserveNoLanzaYTerminaVacio() {
        val failing = ParticipationRepositoryImpl(FailingLiveDataSource())

        val emitted = runSuspending { failing.observe().toList() }

        assertTrue(emitted.isEmpty())
    }

    @Test
    fun siElDatasourceFallaJoinYLeaveDevuelvenFalloSinLanzar() {
        val failing = ParticipationRepositoryImpl(FailingLiveDataSource())

        assertTrue(runSuspending { failing.join(1, "ana@ucb.edu.bo") }.isFailure)
        assertTrue(runSuspending { failing.leave(1, "ana@ucb.edu.bo") }.isFailure)
    }
}
