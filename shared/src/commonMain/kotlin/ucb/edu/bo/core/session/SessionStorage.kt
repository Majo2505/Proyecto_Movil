package ucb.edu.bo.core.session

data class StoredSession(val userId: String, val email: String)

interface SessionStorage {
    fun save(userId: String, email: String)

    fun read(): StoredSession?

    fun clear()

    fun savePushToken(token: String?)

    fun readPushToken(): String?
}
