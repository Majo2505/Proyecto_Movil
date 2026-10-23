package ucb.edu.bo.push.data.datasource

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.database

class PushTokenDataBase : PushTokenDataSource {
    private val database by lazy { Firebase.database }

    override suspend fun save(token: String, userId: String, email: String) {
        database.reference("device_tokens/$token").setValue(
            mapOf(
                "userId" to userId,
                "email" to email,
                "platform" to "android",
            ),
        )
    }

    override suspend fun remove(token: String) {
        database.reference("device_tokens/$token").removeValue()
    }
}
