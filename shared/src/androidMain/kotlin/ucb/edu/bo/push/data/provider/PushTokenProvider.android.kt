package ucb.edu.bo.push.data.provider

import com.google.firebase.messaging.FirebaseMessaging
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

@Suppress("DEPRECATION")
actual open class PushTokenProvider actual constructor() {

    actual open suspend fun getToken(): String? = suspendCancellableCoroutine { continuation ->
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            continuation.resume(if (task.isSuccessful) task.result else null)
        }
    }

    actual open suspend fun deleteToken() = suspendCancellableCoroutine { continuation ->
        FirebaseMessaging.getInstance().deleteToken().addOnCompleteListener {
            continuation.resume(Unit)
        }
    }
}
