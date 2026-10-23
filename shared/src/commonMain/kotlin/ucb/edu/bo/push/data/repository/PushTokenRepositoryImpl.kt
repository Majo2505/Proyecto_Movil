package ucb.edu.bo.push.data.repository

import kotlinx.coroutines.withTimeoutOrNull
import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.push.data.datasource.PushTokenDataSource
import ucb.edu.bo.push.data.provider.PushTokenProvider
import ucb.edu.bo.push.domain.repository.PushTokenRepository

class PushTokenRepositoryImpl(
    private val provider: PushTokenProvider,
    private val dataSource: PushTokenDataSource,
) : PushTokenRepository {

    private data class Session(val userId: String, val email: String, val token: String)

    private var session: Session? = null

    override suspend fun register(userId: String, email: String): Result<Unit> = safeCall {
        val token = withTimeoutOrNull(NETWORK_TIMEOUT_MS) { provider.getToken() }
            ?: error("No se pudo obtener el token FCM")
        session = Session(userId, email, token)
        withTimeoutOrNull(NETWORK_TIMEOUT_MS) { dataSource.save(token, userId, email) }
    }

    override suspend fun unregister(): Result<Unit> = safeCall {
        val token = session?.token ?: withTimeoutOrNull(NETWORK_TIMEOUT_MS) { provider.getToken() }
        session = null
        if (token != null) {
            withTimeoutOrNull(NETWORK_TIMEOUT_MS) { dataSource.remove(token) }
        }
        withTimeoutOrNull(NETWORK_TIMEOUT_MS) { provider.deleteToken() }
    }

    override suspend fun refresh(newToken: String): Result<Unit> = safeCall {
        val current = session ?: return@safeCall
        session = current.copy(token = newToken)
        withTimeoutOrNull(NETWORK_TIMEOUT_MS) {
            dataSource.remove(current.token)
            dataSource.save(newToken, current.userId, current.email)
        }
    }

    private companion object {
        const val NETWORK_TIMEOUT_MS = 8_000L
    }
}
