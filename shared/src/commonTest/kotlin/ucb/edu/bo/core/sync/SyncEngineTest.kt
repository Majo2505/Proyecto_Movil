package ucb.edu.bo.core.sync

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import ucb.edu.bo.testing.runSuspending

data class TestEntity(override val id: Int, val value: String, override val updatedAt: Long) : SyncEntity

class FakeStore(
    private val name: String,
    private val log: MutableList<String>,
    initial: List<TestEntity> = emptyList(),
    var failing: Boolean = false,
) : LocalStore<TestEntity>, RemoteStore<TestEntity> {
    val items = initial.associateBy { it.id }.toMutableMap()

    override suspend fun getAll(): List<TestEntity> {
        if (failing) error("sin red")
        return items.values.sortedBy { it.id }
    }

    override suspend fun upsert(items: List<TestEntity>) {
        log += "$name.upsert"
        if (failing) error("sin red")
        items.forEach { this.items[it.id] = it }
    }
}

class SyncEngineTest {

    private val log = mutableListOf<String>()

    private fun engine(local: FakeStore, remote: FakeStore, seed: List<TestEntity> = emptyList()) =
        SyncEngine(local, remote, seed)

    @Test
    fun readAllLeeDesdeLocalSinTocarElRemoto() {
        val local = FakeStore("local", log, listOf(TestEntity(1, "a", 10)))
        val remote = FakeStore("remote", log, listOf(TestEntity(2, "b", 10)))

        val result = runSuspending { engine(local, remote).readAll() }

        assertEquals(listOf(TestEntity(1, "a", 10)), result)
        assertTrue(log.isEmpty())
    }

    @Test
    fun readAllSiembraLosDatosIniciales() {
        val local = FakeStore("local", log)
        val remote = FakeStore("remote", log)
        val seed = listOf(TestEntity(1, "semilla", SEED_UPDATED_AT))

        val result = runSuspending { engine(local, remote, seed).readAll() }

        assertEquals(seed, result)
        assertEquals(seed, local.items.values.toList())
        assertTrue(remote.items.isEmpty())
    }

    @Test
    fun writeEscribeEnLocalYLuegoEnRemoto() {
        val local = FakeStore("local", log)
        val remote = FakeStore("remote", log)

        runSuspending { engine(local, remote).write(TestEntity(1, "a", 10)) }

        assertEquals(listOf("local.upsert", "remote.upsert"), log)
        assertEquals(TestEntity(1, "a", 10), local.items[1])
        assertEquals(TestEntity(1, "a", 10), remote.items[1])
    }

    @Test
    fun siElRemotoFallaWriteConservaElDatoLocalYNoLanza() {
        val local = FakeStore("local", log)
        val remote = FakeStore("remote", log, failing = true)

        runSuspending { engine(local, remote).write(TestEntity(1, "a", 10)) }

        assertEquals(TestEntity(1, "a", 10), local.items[1])
        assertTrue(remote.items.isEmpty())
    }

    @Test
    fun syncBajaLoQueFaltaEnLocal() {
        val local = FakeStore("local", log, listOf(TestEntity(1, "a", 10)))
        val remote = FakeStore("remote", log, listOf(TestEntity(1, "a", 10), TestEntity(2, "b", 20)))

        val result = runSuspending { engine(local, remote).sync() }

        assertTrue(result.isSuccess)
        assertEquals(TestEntity(2, "b", 20), local.items[2])
    }

    @Test
    fun syncSubeLoQueFaltaEnRemoto() {
        val local = FakeStore("local", log, listOf(TestEntity(1, "a", 10), TestEntity(3, "c", 30)))
        val remote = FakeStore("remote", log, listOf(TestEntity(1, "a", 10)))

        val result = runSuspending { engine(local, remote).sync() }

        assertTrue(result.isSuccess)
        assertEquals(TestEntity(3, "c", 30), remote.items[3])
    }

    @Test
    fun enConflictoGanaElUpdatedAtMasReciente() {
        val local = FakeStore("local", log, listOf(TestEntity(1, "local nuevo", 50), TestEntity(2, "local viejo", 10)))
        val remote = FakeStore("remote", log, listOf(TestEntity(1, "remoto viejo", 20), TestEntity(2, "remoto nuevo", 40)))

        runSuspending { engine(local, remote).sync() }

        assertEquals("local nuevo", remote.items[1]?.value)
        assertEquals("local nuevo", local.items[1]?.value)
        assertEquals("remoto nuevo", local.items[2]?.value)
        assertEquals("remoto nuevo", remote.items[2]?.value)
    }

    @Test
    fun conUpdatedAtIgualNoEscribeNada() {
        val local = FakeStore("local", log, listOf(TestEntity(1, "a", 10)))
        val remote = FakeStore("remote", log, listOf(TestEntity(1, "a", 10)))

        val result = runSuspending { engine(local, remote).sync() }

        assertTrue(result.isSuccess)
        assertTrue(log.isEmpty())
    }

    @Test
    fun syncSinRedNoLanzaYDejaLosDatosLocales() {
        val local = FakeStore("local", log, listOf(TestEntity(1, "a", 10)))
        val remote = FakeStore("remote", log, failing = true)

        val result = runSuspending { engine(local, remote).sync() }

        assertTrue(result.isFailure)
        assertEquals(listOf(TestEntity(1, "a", 10)), local.items.values.toList())
        assertNull(remote.items[1])
    }

    @Test
    fun syncSubeLaSemillaCuandoElRemotoEstaVacio() {
        val local = FakeStore("local", log)
        val remote = FakeStore("remote", log)
        val seed = listOf(TestEntity(1, "semilla", SEED_UPDATED_AT))

        runSuspending { engine(local, remote, seed).sync() }

        assertEquals(seed, remote.items.values.toList())
    }
}
