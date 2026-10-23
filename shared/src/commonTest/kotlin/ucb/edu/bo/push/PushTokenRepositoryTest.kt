package ucb.edu.bo.push

import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import ucb.edu.bo.push.data.datasource.PushTokenDataSource
import ucb.edu.bo.push.data.provider.PushTokenProvider
import ucb.edu.bo.push.data.repository.PushTokenRepositoryImpl
import ucb.edu.bo.push.domain.usecase.RefreshPushTokenUseCase
import ucb.edu.bo.push.domain.usecase.RegisterPushTokenUseCase
import ucb.edu.bo.push.domain.usecase.UnregisterPushTokenUseCase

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

private fun <T> runSuspending(block: suspend () -> T): T {
    var outcome: Result<T>? = null
    block.startCoroutine(Continuation(EmptyCoroutineContext) { outcome = it })
    return checkNotNull(outcome) { "La corrutina no termino" }.getOrThrow()
}

class PushTokenRepositoryTest {

    private val provider = FakeProvider()
    private val dataSource = FakeDataSource()
    private val repository = PushTokenRepositoryImpl(provider, dataSource)
    private val register = RegisterPushTokenUseCase(repository)
    private val unregister = UnregisterPushTokenUseCase(repository)
    private val refresh = RefreshPushTokenUseCase(repository)

    @Test
    fun registerGuardaElTokenConElUsuario() {
        val result = runSuspending { register("ana@ucb.edu.bo", "ana@ucb.edu.bo") }

        assertTrue(result.isSuccess)
        assertEquals(StoredToken("ana@ucb.edu.bo", "ana@ucb.edu.bo"), dataSource.tokens["token-1"])
    }

    @Test
    fun registerFallaSiNoHayTokenYNoGuardaNada() {
        provider.token = null

        val result = runSuspending { register("ana", "ana@ucb.edu.bo") }

        assertTrue(result.isFailure)
        assertTrue(dataSource.tokens.isEmpty())
    }

    @Test
    fun unregisterBorraElTokenDeLaBaseYDeFirebase() {
        runSuspending { register("ana", "ana@ucb.edu.bo") }

        val result = runSuspending { unregister() }

        assertTrue(result.isSuccess)
        assertNull(dataSource.tokens["token-1"])
        assertTrue(provider.deleted)
    }

    @Test
    fun refreshReemplazaElTokenViejoPorElNuevoConElMismoUsuario() {
        runSuspending { register("ana", "ana@ucb.edu.bo") }

        val result = runSuspending { refresh("token-2") }

        assertTrue(result.isSuccess)
        assertNull(dataSource.tokens["token-1"])
        assertEquals(StoredToken("ana", "ana@ucb.edu.bo"), dataSource.tokens["token-2"])
    }

    @Test
    fun refreshSinSesionNoGuardaNada() {
        val result = runSuspending { refresh("token-2") }

        assertTrue(result.isSuccess)
        assertTrue(dataSource.tokens.isEmpty())
    }

    @Test
    fun unregisterDespuesDeRefreshBorraElTokenNuevo() {
        runSuspending { register("ana", "ana@ucb.edu.bo") }
        runSuspending { refresh("token-2") }

        runSuspending { unregister() }

        assertTrue(dataSource.tokens.isEmpty())
    }
}
