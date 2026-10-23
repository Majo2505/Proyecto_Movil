package ucb.edu.bo.push.data.datasource

interface PushTokenDataSource {
    suspend fun save(token: String, userId: String, email: String)

    suspend fun remove(token: String)
}
