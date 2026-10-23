package ucb.edu.bo.testing

import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import ucb.edu.bo.core.session.SessionStorage
import ucb.edu.bo.core.session.StoredSession

class FakeSessionStorage(
    var session: StoredSession? = null,
    var pushToken: String? = null,
) : SessionStorage {

    override fun save(userId: String, email: String) {
        session = StoredSession(userId, email)
    }

    override fun read(): StoredSession? = session

    override fun clear() {
        session = null
        pushToken = null
    }

    override fun savePushToken(token: String?) {
        pushToken = token
    }

    override fun readPushToken(): String? = pushToken
}

class FailingSessionStorage : SessionStorage {
    override fun save(userId: String, email: String) = error("fallo")

    override fun read(): StoredSession? = error("fallo")

    override fun clear() = error("fallo")

    override fun savePushToken(token: String?) = error("fallo")

    override fun readPushToken(): String? = error("fallo")
}

fun <T> runSuspending(block: suspend () -> T): T {
    var outcome: Result<T>? = null
    block.startCoroutine(Continuation(EmptyCoroutineContext) { outcome = it })
    return checkNotNull(outcome) { "La corrutina no termino" }.getOrThrow()
}
