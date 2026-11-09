package ucb.edu.bo.push

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import ucb.edu.bo.core.session.StoredSession
import ucb.edu.bo.push.data.datasource.PushTokenDataSource
import ucb.edu.bo.push.data.provider.PushTokenProvider
import ucb.edu.bo.push.data.repository.PushTokenRepositoryImpl
import ucb.edu.bo.push.domain.usecase.RefreshPushTokenUseCase
import ucb.edu.bo.push.domain.usecase.RegisterPushTokenUseCase
import ucb.edu.bo.push.domain.usecase.UnregisterPushTokenUseCase
import ucb.edu.bo.testing.FakeSessionStorage
import ucb.edu.bo.testing.FailingSessionStorage
import ucb.edu.bo.testing.runSuspending

private data class StoredToken(val userId: String, val email: String)

private class FakeProvider(var token: String? = "token-1") : PushTokenProvider() {
    var deleted = false

    override suspend fun getToken(): String? = token

    override suspend fun deleteToken() {
        deleted = true
    }
}

private class FakeDataSource : PushTokenDataSource {
    val tokens = mutableMapOf<String, StoredToken>()

    override suspend fun save(token: String, userId: String, email: String) {
        tokens[token] = StoredToken(userId, email)
    }

    override suspend fun remove(token: String) {
        tokens.remove(token)
    }
}

class PushTokenRepositoryTest {

    private val provider = FakeProvider()
    private val dataSource = FakeDataSource()
    private val storage = FakeSessionStorage()
    private val repository = PushTokenRepositoryImpl(provider, dataSource, storage)
    private val register = RegisterPushTokenUseCase(repository)
    private val unregister = UnregisterPushTokenUseCase(repository)
    private val refresh = RefreshPushTokenUseCase(repository)

    private fun login(userId: String = "ana", email: String = "ana@ucb.edu.bo") {
        storage.save(userId, email)
        runSuspending { register(userId, email) }
    }

    @Test
    fun registerGuardaElTokenConElUsuario() {
        val result = runSuspending { register("ana@ucb.edu.bo", "ana@ucb.edu.bo") }

        assertTrue(result.isSuccess)
        assertEquals(StoredToken("ana@ucb.edu.bo", "ana@ucb.edu.bo"), dataSource.tokens["token-1"])
        assertEquals("token-1", storage.pushToken)
    }

    @Test
    fun registerFallaSiNoHayTokenYNoGuardaNada() {
        provider.token = null

        val result = runSuspending { register("ana", "ana@ucb.edu.bo") }

        assertTrue(result.isFailure)
        assertTrue(dataSource.tokens.isEmpty())
    }

    @Test
    fun registerNoFallaSiElAlmacenamientoFalla() {
        val failing = PushTokenRepositoryImpl(provider, dataSource, FailingSessionStorage())

        val result = runSuspending { failing.register("ana", "ana@ucb.edu.bo") }

        assertTrue(result.isSuccess)
        assertEquals(StoredToken("ana", "ana@ucb.edu.bo"), dataSource.tokens["token-1"])
    }

    @Test
    fun unregisterBorraElTokenDeLaBaseYDeFirebase() {
        login()

        val result = runSuspending { unregister() }

        assertTrue(result.isSuccess)
        assertNull(dataSource.tokens["token-1"])
        assertTrue(provider.deleted)
        assertNull(storage.pushToken)
    }

    @Test
    fun refreshReemplazaElTokenViejoPorElNuevoConElMismoUsuario() {
        login()

        val result = runSuspending { refresh("token-2") }

        assertTrue(result.isSuccess)
        assertNull(dataSource.tokens["token-1"])
        assertEquals(StoredToken("ana", "ana@ucb.edu.bo"), dataSource.tokens["token-2"])
        assertEquals("token-2", storage.pushToken)
    }

    @Test
    fun refreshSinSesionNoHaceNadaYNoFalla() {
        val result = runSuspending { refresh("token-2") }

        assertTrue(result.isSuccess)
        assertTrue(dataSource.tokens.isEmpty())
        assertNull(storage.pushToken)
    }

    @Test
    fun refreshFuncionaConLaSesionRecuperadaEnUnProcesoNuevo() {
        val persisted = FakeSessionStorage(StoredSession("ana", "ana@ucb.edu.bo"), "token-1")
        val remote = FakeDataSource().apply { tokens["token-1"] = StoredToken("ana", "ana@ucb.edu.bo") }
        val newProcess = PushTokenRepositoryImpl(FakeProvider(), remote, persisted)

        val result = runSuspending { RefreshPushTokenUseCase(newProcess)("token-2") }

        assertTrue(result.isSuccess)
        assertNull(remote.tokens["token-1"])
        assertEquals(StoredToken("ana", "ana@ucb.edu.bo"), remote.tokens["token-2"])
        assertEquals("token-2", persisted.pushToken)
    }

    @Test
    fun unregisterEnUnProcesoNuevoBorraElTokenPersistido() {
        val persisted = FakeSessionStorage(StoredSession("ana", "ana@ucb.edu.bo"), "token-1")
        val remote = FakeDataSource().apply { tokens["token-1"] = StoredToken("ana", "ana@ucb.edu.bo") }
        val newProcess = PushTokenRepositoryImpl(FakeProvider(token = null), remote, persisted)

        val result = runSuspending { UnregisterPushTokenUseCase(newProcess)() }

        assertTrue(result.isSuccess)
        assertTrue(remote.tokens.isEmpty())
    }

    @Test
    fun refreshNoFallaSiElAlmacenamientoFalla() {
        val failing = PushTokenRepositoryImpl(provider, dataSource, FailingSessionStorage())

        val result = runSuspending { failing.refresh("token-2") }

        assertTrue(result.isSuccess)
        assertTrue(dataSource.tokens.isEmpty())
    }

    @Test
    fun refreshConNotificacionesDesactivadasNoVuelveARegistrar() {
        login()
        runSuspending { unregister() }

        val result = runSuspending { refresh("token-2") }

        assertTrue(result.isSuccess)
        assertTrue(dataSource.tokens.isEmpty())
        assertNull(storage.pushToken)
    }

    @Test
    fun isRegisteredSigueAlTokenGuardado() {
        assertFalse(repository.isRegistered())
        login()
        assertTrue(repository.isRegistered())
        runSuspending { unregister() }
        assertFalse(repository.isRegistered())
    }
}
