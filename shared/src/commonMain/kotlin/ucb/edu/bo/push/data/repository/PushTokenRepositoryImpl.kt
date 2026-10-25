package ucb.edu.bo.push.data.repository

import kotlinx.coroutines.withTimeoutOrNull
import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.core.session.SessionStorage
import ucb.edu.bo.push.data.datasource.PushTokenDataSource
import ucb.edu.bo.push.data.provider.PushTokenProvider
import ucb.edu.bo.push.domain.repository.PushTokenRepository

class PushTokenRepositoryImpl(
    private val provider: PushTokenProvider,
    private val dataSource: PushTokenDataSource,
    private val storage: SessionStorage,
) : PushTokenRepository {

    override suspend fun register(userId: String, email: String): Result<Unit> = safeCall {
        val token = withTimeoutOrNull(NETWORK_TIMEOUT_MS) { provider.getToken() }
            ?: error("No se pudo obtener el token FCM")
        runCatching { storage.savePushToken(token) }
        withTimeoutOrNull(NETWORK_TIMEOUT_MS) { dataSource.save(token, userId, email) }
    }

    override suspend fun unregister(): Result<Unit> = safeCall {
        val token = runCatching { storage.readPushToken() }.getOrNull()
            ?: withTimeoutOrNull(NETWORK_TIMEOUT_MS) { provider.getToken() }
        runCatching { storage.savePushToken(null) }
        if (token != null) {
            withTimeoutOrNull(NETWORK_TIMEOUT_MS) { dataSource.remove(token) }
        }
        withTimeoutOrNull(NETWORK_TIMEOUT_MS) { provider.deleteToken() }
    }

    override suspend fun refresh(newToken: String): Result<Unit> = safeCall {
        val session = runCatching { storage.read() }.getOrNull() ?: return@safeCall
        val oldToken = runCatching { storage.readPushToken() }.getOrNull() ?: return@safeCall
        runCatching { storage.savePushToken(newToken) }
        withTimeoutOrNull(NETWORK_TIMEOUT_MS) {
            if (oldToken != newToken) dataSource.remove(oldToken)
            dataSource.save(newToken, session.userId, session.email)
        }
    }

    override fun isRegistered(): Boolean = runCatching { storage.readPushToken() }.getOrNull() != null

    private companion object {
        const val NETWORK_TIMEOUT_MS = 8_000L
    }
}
