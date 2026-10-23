package ucb.edu.bo.push.data.provider

actual open class PushTokenProvider actual constructor() {

    actual open suspend fun getToken(): String? = null

    actual open suspend fun deleteToken() = Unit
}
