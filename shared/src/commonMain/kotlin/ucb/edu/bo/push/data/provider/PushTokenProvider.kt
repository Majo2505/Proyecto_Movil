package ucb.edu.bo.push.data.provider

expect open class PushTokenProvider() {
    open suspend fun getToken(): String?

    open suspend fun deleteToken()
}
