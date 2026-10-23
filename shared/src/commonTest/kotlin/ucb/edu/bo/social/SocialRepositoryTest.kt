package ucb.edu.bo.social

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.social.data.entity.ActivityEntity
import ucb.edu.bo.social.data.repository.SocialRepositoryImpl
import ucb.edu.bo.testing.runSuspending

private class MemoryStore(
    initial: List<ActivityEntity> = emptyList(),
    var failing: Boolean = false,
) : LocalStore<ActivityEntity>, RemoteStore<ActivityEntity> {
    val items = initial.associateBy { it.id }.toMutableMap()

    override suspend fun getAll(): List<ActivityEntity> {
        if (failing) error("sin red")
        return items.values.sortedBy { it.id }
    }

    override suspend fun upsert(items: List<ActivityEntity>) {
        if (failing) error("sin red")
        items.forEach { this.items[it.id] = it }
    }
}

private fun activity(id: Int, people: Int, joined: Boolean, updatedAt: Long) = ActivityEntity(
    id = id,
    title = "Actividad $id",
    description = "Descripcion",
    place = "Cancha",
    minutes = 30,
    people = people,
    category = "SOCIAL",
    joined = joined,
    updatedAt = updatedAt,
)

class SocialRepositoryTest {

    @Test
    fun getActivitiesLeeDesdeLocal() {
        val local = MemoryStore(listOf(activity(7, people = 4, joined = false, updatedAt = 10)))
        val repository = SocialRepositoryImpl(local, MemoryStore(), now = { 100 })

        val result = runSuspending { repository.getActivities() }

        assertEquals(listOf(7), result.getOrThrow().map { it.id })
    }

    @Test
    fun joinSumaUnaPersonaYLaGuardaEnLocalYRemoto() {
        val local = MemoryStore(listOf(activity(1, people = 5, joined = false, updatedAt = 10)))
        val remote = MemoryStore(listOf(activity(1, people = 5, joined = false, updatedAt = 10)))
        val repository = SocialRepositoryImpl(local, remote, now = { 100 })

        val result = runSuspending { repository.join(1) }

        assertEquals(6, result.getOrThrow().single().people)
        assertTrue(result.getOrThrow().single().joined)
        assertEquals(6, local.items[1]?.people)
        assertEquals(100L, local.items[1]?.updatedAt)
        assertEquals(6, remote.items[1]?.people)
    }

    @Test
    fun joinSoloSumaUnaVez() {
        val local = MemoryStore(listOf(activity(1, people = 5, joined = false, updatedAt = 10)))
        val repository = SocialRepositoryImpl(local, MemoryStore(), now = { 100 })

        runSuspending { repository.join(1) }
        val result = runSuspending { repository.join(1) }

        assertEquals(6, result.getOrThrow().single().people)
    }

    @Test
    fun joinFuncionaSinRedYQuedaPersistidoEnLocal() {
        val local = MemoryStore(listOf(activity(1, people = 5, joined = false, updatedAt = 10)))
        val remote = MemoryStore(failing = true)
        val repository = SocialRepositoryImpl(local, remote, now = { 100 })

        val result = runSuspending { repository.join(1) }

        assertTrue(result.isSuccess)
        assertEquals(6, local.items[1]?.people)
        assertTrue(remote.items.isEmpty())
    }

    @Test
    fun syncBajaElContadorMasNuevoSinPerderQueYaTeUniste() {
        val local = MemoryStore(listOf(activity(1, people = 6, joined = true, updatedAt = 50)))
        val remote = MemoryStore(listOf(activity(1, people = 9, joined = false, updatedAt = 80)))
        val repository = SocialRepositoryImpl(local, remote, now = { 100 })

        runSuspending { repository.sync() }

        assertEquals(9, local.items[1]?.people)
        assertTrue(local.items[1]?.joined == true)
    }

    @Test
    fun syncSinRedNoLanzaYConservaLosDatosLocales() {
        val local = MemoryStore(listOf(activity(1, people = 6, joined = true, updatedAt = 50)))
        val repository = SocialRepositoryImpl(local, MemoryStore(failing = true), now = { 100 })

        val result = runSuspending { repository.sync() }

        assertTrue(result.isFailure)
        assertEquals(6, local.items[1]?.people)
        assertFalse(local.items.isEmpty())
    }
}
